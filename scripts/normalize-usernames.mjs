#!/usr/bin/env node
/**
 * Safe @usuario / handle normalization script for Amor Diario (v9.5).
 *
 * SAFETY GUARANTEES:
 * - DRY-RUN BY DEFAULT: performs ZERO writes unless BOTH `--apply` AND `--confirm` are passed.
 * - Strictly touches ONLY handle fields in `users/{uid}`, `usernames/{id}`, and `userHandles/{key}`.
 * - NEVER touches `couples/*` (including `couples/PAREJA-705E156323`), messages, members, or accounts/UIDs.
 * - Uses Firestore REST `PATCH` with `updateMask.fieldPaths` so unrelated fields remain intact.
 * - Detects and skips collisions and empty/corrupt values without overwriting another UID.
 *
 * USAGE:
 *   # Dry-run on emulator (default)
 *   FIRESTORE_EMULATOR_HOST=127.0.0.1:8085 node scripts/normalize-usernames.mjs --project demo-no-project --database '(default)'
 *
 *   # Apply on emulator
 *   FIRESTORE_EMULATOR_HOST=127.0.0.1:8085 node scripts/normalize-usernames.mjs --project demo-no-project --database '(default)' --apply --confirm
 *
 *   # Dry-run on production (with OAuth token)
 *   GOOGLE_ACCESS_TOKEN="$(gcloud auth print-access-token)" node scripts/normalize-usernames.mjs
 *
 *   # Apply on production (explicit confirmation required)
 *   GOOGLE_ACCESS_TOKEN="$(gcloud auth print-access-token)" node scripts/normalize-usernames.mjs --apply --confirm
 */

import fs from "node:fs";
import path from "node:path";

const USERNAME_VALID_RE = /^[a-z0-9._]+$/;
const HANDLE_KEY_VALID_RE = /^[a-z0-9_]+$/;
const DEFAULT_DB_ID = "ai-studio-android-amordiar-1a8c6604-314f-4792-bf00-a9ec158ac92f";

function parseArgs(argv) {
  const args = {
    apply: false,
    confirm: false,
    project: process.env.GOOGLE_CLOUD_PROJECT || process.env.GCP_PROJECT || "",
    database: process.env.FIRESTORE_DATABASE_ID || "",
    token: process.env.GOOGLE_ACCESS_TOKEN || process.env.FIREBASE_ACCESS_TOKEN || "",
    help: false,
  };
  for (let i = 0; i < argv.length; i += 1) {
    const flag = argv[i];
    if (flag === "--apply") args.apply = true;
    else if (flag === "--confirm") args.confirm = true;
    else if (flag === "--help" || flag === "-h") args.help = true;
    else if (flag === "--project" && argv[i + 1]) args.project = argv[++i];
    else if (flag === "--database" && argv[i + 1]) args.database = argv[++i];
    else if (flag === "--token" && argv[i + 1]) args.token = argv[++i];
  }
  return args;
}

function readJsonIfExists(relPath) {
  try {
    const full = path.resolve(process.cwd(), relPath);
    if (!fs.existsSync(full)) return null;
    return JSON.parse(fs.readFileSync(full, "utf8"));
  } catch {
    return null;
  }
}

function resolveDefaults(args) {
  if (!args.project) {
    const gs = readJsonIfExists("app/google-services.json");
    args.project = gs?.project_info?.project_id || "";
  }
  if (!args.database) {
    const fb = readJsonIfExists("firebase.json");
    const entry = Array.isArray(fb?.firestore) ? fb.firestore[0] : fb?.firestore;
    args.database = entry?.database || DEFAULT_DB_ID;
  }
  return args;
}

export function stripDiacritics(raw) {
  return String(raw ?? "")
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "");
}

export function normalizeUsername(raw) {
  return stripDiacritics(raw)
    .trim()
    .replace(/^[@\s]+/, "")
    .replace(/\s+/g, "")
    .toLowerCase();
}

export function sanitizeUsernameFallback(raw) {
  return normalizeUsername(raw)
    .replace(/[^a-z0-9._]/g, "")
    .replace(/^\.+|\.+$/g, "")
    .slice(0, 20);
}

export function isValidUsername(norm) {
  return (
    typeof norm === "string" &&
    norm.length >= 3 &&
    norm.length <= 20 &&
    norm !== "." &&
    norm !== ".." &&
    USERNAME_VALID_RE.test(norm)
  );
}

export function normalizeHandleKey(raw) {
  return stripDiacritics(raw)
    .trim()
    .replace(/^[@\s]+/, "")
    .replace(/\s+/g, "")
    .toLowerCase()
    .replace(/[^a-z0-9_]/g, "")
    .slice(0, 32);
}

export function isValidHandleKey(key) {
  return typeof key === "string" && key.length >= 3 && key.length <= 32 && HANDLE_KEY_VALID_RE.test(key);
}

export function normalizePartnerHandle(raw) {
  if (typeof raw !== "string") return null;
  const trimmed = raw.trim();
  if (!trimmed) return "";
  if (/^uid:/i.test(trimmed)) {
    return `uid:${trimmed.slice(4).trim().slice(0, 28)}`;
  }
  const clean = sanitizeUsernameFallback(trimmed);
  if (isValidUsername(clean)) return clean;
  const legacy = normalizeHandleKey(trimmed);
  return isValidHandleKey(legacy) ? legacy : null;
}

function getStringField(doc, field) {
  const value = doc?.fields?.[field]?.stringValue;
  return typeof value === "string" ? value : null;
}

function hasField(doc, field) {
  return Boolean(doc?.fields && Object.prototype.hasOwnProperty.call(doc.fields, field));
}

function docIdFromName(name) {
  const parts = String(name || "").split("/");
  return decodeURIComponent(parts[parts.length - 1] || "");
}

function makeBaseUrl(project, database) {
  const emulatorHost = process.env.FIRESTORE_EMULATOR_HOST?.trim();
  const encodedDb = encodeURIComponent(database);
  const encodedProject = encodeURIComponent(project);
  if (emulatorHost) {
    const host = emulatorHost.startsWith("http") ? emulatorHost : `http://${emulatorHost}`;
    return `${host}/v1/projects/${encodedProject}/databases/${encodedDb}/documents`;
  }
  return `https://firestore.googleapis.com/v1/projects/${encodedProject}/databases/${encodedDb}/documents`;
}

function makeHeaders(isEmulator, token) {
  const headers = { "Content-Type": "application/json" };
  if (isEmulator) {
    headers.Authorization = "Bearer owner";
  } else if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  return headers;
}

async function listCollectionDocs(baseUrl, headers, collection) {
  const docs = [];
  let pageToken = "";
  do {
    const qs = new URLSearchParams({ pageSize: "300" });
    if (pageToken) qs.set("pageToken", pageToken);
    const res = await fetch(`${baseUrl}/${encodeURIComponent(collection)}?${qs.toString()}`, {
      method: "GET",
      headers,
    });
    if (res.status === 404) {
      return [];
    }
    if (!res.ok) {
      const body = await res.text();
      throw new Error(`GET ${collection} failed (${res.status}): ${body.slice(0, 240)}`);
    }
    const json = await res.json();
    if (Array.isArray(json.documents)) {
      docs.push(...json.documents);
    }
    pageToken = json.nextPageToken || "";
  } while (pageToken);
  return docs;
}

async function patchDocFields(baseUrl, headers, collection, docId, updates) {
  const fieldPaths = Object.keys(updates);
  const qs = new URLSearchParams();
  for (const fp of fieldPaths) {
    qs.append("updateMask.fieldPaths", fp);
  }
  const fields = {};
  for (const [k, v] of Object.entries(updates)) {
    fields[k] = { stringValue: String(v) };
  }
  const url = `${baseUrl}/${encodeURIComponent(collection)}/${encodeURIComponent(docId)}?${qs.toString()}`;
  const res = await fetch(url, {
    method: "PATCH",
    headers,
    body: JSON.stringify({ fields }),
  });
  if (!res.ok) {
    const body = await res.text();
    throw new Error(`PATCH ${collection}/${docId} failed (${res.status}): ${body.slice(0, 240)}`);
  }
}

async function main() {
  const args = resolveDefaults(parseArgs(process.argv.slice(2)));
  if (args.help) {
    console.log("Uso: node scripts/normalize-usernames.mjs [--project ID] [--database ID] [--apply --confirm]");
    process.exit(0);
  }
  if (!args.project) {
    console.error("Error: falta --project <projectId> (o app/google-services.json).");
    process.exit(1);
  }
  if (args.apply && !args.confirm) {
    console.error("Abortado por seguridad: para escribir cambios debes pasar AMBOS flags: --apply --confirm");
    process.exit(1);
  }

  const isEmulator = Boolean(process.env.FIRESTORE_EMULATOR_HOST?.trim());
  if (!isEmulator && !args.token) {
    console.error("Error: para producción define GOOGLE_ACCESS_TOKEN o FIREBASE_ACCESS_TOKEN (o usa FIRESTORE_EMULATOR_HOST).");
    process.exit(1);
  }

  const baseUrl = makeBaseUrl(args.project, args.database);
  const headers = makeHeaders(isEmulator, args.token);
  const modeLabel = args.apply ? "APPLY (escribiendo cambios)" : "DRY-RUN (solo lectura, 0 escrituras)";

  console.log("=== Amor Diario v9.5 — Limpieza segura de @usuario ===");
  console.log(`Modo     : ${modeLabel}`);
  console.log(`Entorno  : ${isEmulator ? `EMULADOR (${process.env.FIRESTORE_EMULATOR_HOST})` : "PRODUCCIÓN"}`);
  console.log(`Proyecto : ${args.project}`);
  console.log(`Base DB  : ${args.database}`);
  console.log("Nota     : NO toca couples/*, mensajes, miembros ni borra cuentas/UIDs.\n");

  const stats = {
    users: { scanned: 0, unchanged: 0, updated: 0, skippedCollisions: 0, skippedInvalid: 0, errors: 0 },
    usernames: { scanned: 0, unchanged: 0, updated: 0, skippedCollisions: 0, skippedInvalid: 0, errors: 0 },
    userHandles: { scanned: 0, unchanged: 0, updated: 0, skippedCollisions: 0, skippedInvalid: 0, errors: 0 },
  };

  // 1. Load all three handle-related collections (read-only first)
  const [userDocs, usernameDocs, handleDocs] = await Promise.all([
    listCollectionDocs(baseUrl, headers, "users"),
    listCollectionDocs(baseUrl, headers, "usernames"),
    listCollectionDocs(baseUrl, headers, "userHandles"),
  ]);

  // 2. Build authoritative owner map from existing valid `usernames/{docId}` docs
  const usernameOwners = new Map(); // norm -> Set(uid)
  for (const doc of usernameDocs) {
    const id = docIdFromName(doc.name);
    const normId = normalizeUsername(id);
    const uid = getStringField(doc, "uid");
    if (isValidUsername(normId) && uid) {
      if (!usernameOwners.has(normId)) usernameOwners.set(normId, new Set());
      usernameOwners.get(normId).add(uid);
    }
  }

  // 3. Plan `users/{uid}` updates & detect collisions before touching anything
  const userPlans = [];
  const proposedOwners = new Map(); // norm -> Set(uid)

  for (const doc of userDocs) {
    stats.users.scanned += 1;
    const uid = docIdFromName(doc.name);
    const rawUsername = getStringField(doc, "username");
    const rawUsernameLower = getStringField(doc, "usernameLower");
    const rawHandle = getStringField(doc, "handle");
    const rawHandleKey = getStringField(doc, "handleKey");
    const rawPartnerHandle = getStringField(doc, "partnerHandle");

    const candidates = [rawUsername, rawUsernameLower, rawHandle, rawHandleKey]
      .filter((v) => typeof v === "string" && v.trim().length > 0);

    let clean = "";
    for (const c of candidates) {
      const n = normalizeUsername(c);
      if (isValidUsername(n)) {
        clean = n;
        break;
      }
    }
    if (!clean) {
      for (const c of candidates) {
        const fb = sanitizeUsernameFallback(c);
        if (isValidUsername(fb)) {
          clean = fb;
          break;
        }
      }
    }

    const updates = {};
    if (clean) {
      if (!proposedOwners.has(clean)) proposedOwners.set(clean, new Set());
      proposedOwners.get(clean).add(uid);
    } else if (candidates.length > 0) {
      stats.users.skippedInvalid += 1;
      console.warn(
        `[SKIP-INVALID] users/${uid}: valor corrupto/vacío (username=${JSON.stringify(rawUsername)}, handle=${JSON.stringify(rawHandle)}, handleKey=${JSON.stringify(rawHandleKey)})`
      );
    }

    if (hasField(doc, "partnerHandle") && rawPartnerHandle !== null) {
      const cleanPartner = normalizePartnerHandle(rawPartnerHandle);
      if (cleanPartner === null) {
        console.warn(`[WARN] users/${uid}: partnerHandle inválido omitido (${JSON.stringify(rawPartnerHandle)})`);
      } else if (cleanPartner !== rawPartnerHandle) {
        updates.partnerHandle = cleanPartner;
      }
    }

    userPlans.push({ doc, uid, rawUsername, rawUsernameLower, rawHandle, rawHandleKey, clean, updates });
  }

  for (const plan of userPlans) {
    const { uid, rawUsername, rawUsernameLower, rawHandle, rawHandleKey, clean, updates } = plan;
    if (clean) {
      const allOwners = new Set([
        ...(proposedOwners.get(clean) || []),
        ...(usernameOwners.get(clean) || []),
      ]);
      if (allOwners.size > 1) {
        stats.users.skippedCollisions += 1;
        console.warn(
          `[SKIP-COLLISION] users/${uid}: "${clean}" colisiona entre UIDs [${Array.from(allOwners).join(", ")}]. Se omite cambio de handle.`
        );
      } else {
        const cleanKey = normalizeHandleKey(clean);
        if (rawUsername !== clean) updates.username = clean;
        if (rawUsernameLower !== clean) updates.usernameLower = clean;
        if (rawHandle !== clean) updates.handle = clean;
        if (isValidHandleKey(cleanKey) && rawHandleKey !== cleanKey) updates.handleKey = cleanKey;
      }
    }

    const keys = Object.keys(updates);
    if (keys.length === 0) {
      stats.users.unchanged += 1;
      continue;
    }

    console.log(
      `[${args.apply ? "UPDATE" : "WOULD-UPDATE"}] users/${uid}: ` +
        keys.map((k) => `${k}: ${JSON.stringify(getStringField(plan.doc, k))} -> ${JSON.stringify(updates[k])}`).join(", ")
    );
    if (args.apply) {
      try {
        await patchDocFields(baseUrl, headers, "users", uid, updates);
        stats.users.updated += 1;
      } catch (err) {
        stats.users.errors += 1;
        console.error(`[ERROR] users/${uid}: ${err.message}`);
      }
    } else {
      stats.users.updated += 1;
    }
  }

  // 4. Inspect & normalize `usernames/{docId}` field (never deletes or rewrites docId)
  for (const doc of usernameDocs) {
    stats.usernames.scanned += 1;
    const docId = docIdFromName(doc.name);
    const rawUsername = getStringField(doc, "username");
    const normDocId = normalizeUsername(docId);

    if (!isValidUsername(docId)) {
      stats.usernames.skippedInvalid += 1;
      console.warn(
        `[SKIP-INVALID] usernames/${docId}: docId no cumple ^[a-z0-9._]{3,20}$ (sugerencia: "${normDocId}"). Revisar manualmente.`
      );
      continue;
    }

    if (rawUsername === docId) {
      stats.usernames.unchanged += 1;
      continue;
    }

    const updates = { username: docId };
    console.log(
      `[${args.apply ? "UPDATE" : "WOULD-UPDATE"}] usernames/${docId}: username: ${JSON.stringify(rawUsername)} -> ${JSON.stringify(docId)}`
    );
    if (args.apply) {
      try {
        await patchDocFields(baseUrl, headers, "usernames", docId, updates);
        stats.usernames.updated += 1;
      } catch (err) {
        stats.usernames.errors += 1;
        console.error(`[ERROR] usernames/${docId}: ${err.message}`);
      }
    } else {
      stats.usernames.updated += 1;
    }
  }

  // 5. Inspect & normalize legacy `userHandles/{handleKey}` docs
  for (const doc of handleDocs) {
    stats.userHandles.scanned += 1;
    const docId = docIdFromName(doc.name);
    const rawHandle = getStringField(doc, "handle");
    const rawHandleKey = getStringField(doc, "handleKey");
    const updates = {};

    if (!isValidHandleKey(docId)) {
      stats.userHandles.skippedInvalid += 1;
      console.warn(`[SKIP-INVALID] userHandles/${docId}: docId inválido. Revisar manualmente.`);
      continue;
    }

    const cleanHandle = sanitizeUsernameFallback(rawHandle || docId) || normalizeHandleKey(rawHandle || docId);
    if (cleanHandle && cleanHandle.length >= 3) {
      if (rawHandle !== cleanHandle) updates.handle = cleanHandle;
    } else {
      stats.userHandles.skippedInvalid += 1;
      console.warn(`[SKIP-INVALID] userHandles/${docId}: handle corrupto (${JSON.stringify(rawHandle)}).`);
      continue;
    }

    if (rawHandleKey !== docId) {
      updates.handleKey = docId;
    }

    const keys = Object.keys(updates);
    if (keys.length === 0) {
      stats.userHandles.unchanged += 1;
      continue;
    }

    console.log(
      `[${args.apply ? "UPDATE" : "WOULD-UPDATE"}] userHandles/${docId}: ` +
        keys.map((k) => `${k}: ${JSON.stringify(getStringField(doc, k))} -> ${JSON.stringify(updates[k])}`).join(", ")
    );
    if (args.apply) {
      try {
        await patchDocFields(baseUrl, headers, "userHandles", docId, updates);
        stats.userHandles.updated += 1;
      } catch (err) {
        stats.userHandles.errors += 1;
        console.error(`[ERROR] userHandles/${docId}: ${err.message}`);
      }
    } else {
      stats.userHandles.updated += 1;
    }
  }

  console.log("\n=== Resumen ===");
  for (const [col, s] of Object.entries(stats)) {
    const verb = args.apply ? "updated" : "wouldUpdate";
    console.log(
      `${col.padEnd(12)} scanned=${s.scanned} unchanged=${s.unchanged} ${verb}=${s.updated} skippedCollisions=${s.skippedCollisions} skippedInvalid=${s.skippedInvalid} errors=${s.errors}`
    );
  }
  if (!args.apply) {
    console.log("\n(Dry-run completado: NO se escribió ningún documento. Usa --apply --confirm para aplicar.)");
  }
}

main().catch((err) => {
  console.error("Fatal:", err);
  process.exit(1);
});
