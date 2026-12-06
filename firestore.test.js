const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const EVE_UID = "eve_uid_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users are denied everywhere", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("userHandles").doc("alice26").get());
  await assertFails(unauthDb.collection("friendshipRequests").doc("req_1").get());
  await assertFails(unauthDb.collection("couples").doc("COUPLE-1").get());
});

test("Users can manage only their own profile including handle and fcmToken", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      myLoveId: "AMOR-1001",
      handle: "@Alice26",
      handleKey: "alice26",
      coupleId: "COUPLE-1001",
      boyfriendName: "Alice",
      girlfriendNickname: "Mi Amor",
      fcmToken: "sample_fcm_token_123",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or overwrite Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      boyfriendName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("UserHandles allow exact handle get lookup, enforce uniqueness, and forbid list scraping", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("userHandles").doc("alice26").set({
      ownerUid: ALICE_UID,
      handle: "@Alice26",
      handleKey: "alice26",
      displayName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can search exact handle, cannot scrape entire list, cannot hijack handle
  await assertSucceeds(bobDb.collection("userHandles").doc("alice26").get());
  await assertFails(bobDb.collection("userHandles").get());
  await assertFails(
    bobDb.collection("userHandles").doc("alice26").set({
      ownerUid: BOB_UID,
      handle: "@Alice26",
      handleKey: "alice26",
      displayName: "Bob",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("FriendshipRequests flow: send, filter list, reject/accept, link couple room, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Self-invite is forbidden
  await assertFails(
    aliceDb.collection("friendshipRequests").doc("req_self").set({
      fromUid: ALICE_UID,
      fromHandle: "@Alice26",
      fromName: "Alice",
      toUid: ALICE_UID,
      toHandle: "@Alice26",
      toName: "Alice",
      relationshipMode: "distance",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice sends invitation to Bob
  await assertSucceeds(
    aliceDb.collection("friendshipRequests").doc("req_1").set({
      fromUid: ALICE_UID,
      fromHandle: "@Alice26",
      fromName: "Alice",
      toUid: BOB_UID,
      toHandle: "@Bob99",
      toName: "Bob",
      relationshipMode: "distance",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob queries incoming invitations (matches Kotlin query)
  await assertSucceeds(
    bobDb.collection("friendshipRequests").where("toUid", "==", BOB_UID).get()
  );
  // Alice queries outgoing invitations (matches Kotlin query)
  await assertSucceeds(
    aliceDb.collection("friendshipRequests").where("fromUid", "==", ALICE_UID).get()
  );

  // Eve cannot read, list, or accept req_1
  await assertFails(eveDb.collection("friendshipRequests").doc("req_1").get());
  await assertFails(eveDb.collection("friendshipRequests").get());
  await assertFails(
    eveDb.collection("friendshipRequests").doc("req_1").update({
      status: "accepted",
      coupleId: "COUPLE-EVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob accepts invitation, creates shared couple room with both UIDs, and transitions request to accepted
  const sharedCoupleId = "COUPLE-SHARED-1";
  await assertSucceeds(
    bobDb.collection("couples").doc(sharedCoupleId).set({
      ownerUid: BOB_UID,
      memberUids: [BOB_UID, ALICE_UID],
      relationshipMode: "nearby",
      petSpecies: "fox",
      petName: "Zorrito",
      petOutfit: "crown",
      petHappiness: 90,
      petEnergy: 90,
      petHunger: 90,
      petLastFedAtMillis: Date.now() - 1000,
      petLastCaredAtMillis: Date.now() - 1000,
      petStageBonusXp: 0,
      petStatus: "active",
      coupleTastes: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("friendshipRequests").doc("req_1").update({
      status: "accepted",
      coupleId: sharedCoupleId,
      relationshipMode: "nearby",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice sees accepted request and marks it as linked, then creates her member doc in shared room
  await assertSucceeds(
    aliceDb.collection("friendshipRequests").doc("req_1").update({
      status: "linked",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(sharedCoupleId).collection("members").doc(ALICE_UID).set({
      userId: ALICE_UID,
      memberUids: [BOB_UID, ALICE_UID],
      displayName: "Alice",
      moodEmoji: "🥰",
      moodLabel: "Conectados",
      locationShared: false,
      batteryPercent: 86,
      charging: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Couple room relationshipMode, member battery, messages, memories, recipes, and wishlist enforce memberUids", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const coupleId = "COUPLE-1001";

  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).set({
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      relationshipMode: "distance",
      petSpecies: "chick",
      petName: "Pío",
      petOutfit: "crown",
      petHappiness: 90,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Switch relationshipMode to nearby
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).update({
      relationshipMode: "nearby",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("couples").doc(coupleId).update({
      relationshipMode: "invalid_mode",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Member battery + mood + GPS sync
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).set({
      userId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      displayName: "Alice",
      moodEmoji: "🥺",
      moodLabel: "Extrañándote",
      latitude: 19.4326,
      longitude: -99.1332,
      cityLabel: "CDMX",
      locationShared: true,
      batteryPercent: 72,
      charging: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).update({
      batteryPercent: 75,
      charging: true,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Shared Recipes subcollection
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("recipes").doc("rec_1").set({
      coupleId,
      authorUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      title: "Pasta al Pesto Casera",
      ingredients: "Albahaca, piñones, ajo, parmesano, pasta",
      notes: "Cocinar juntos el viernes",
      emoji: "🍝",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("recipes").doc("rec_1").update({
      status: "completed",
      completedByUid: BOB_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("recipes")
      .where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("recipes")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Shared Wishlist subcollection
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("wishlist").doc("wish_1").set({
      coupleId,
      authorUid: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      title: "Ver auroras boreales juntos",
      details: "Viaje de invierno",
      category: "Viajes",
      emoji: "🌌",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("wishlist").doc("wish_1").update({
      status: "completed",
      completedByUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("wishlist")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("wishlist").doc("wish_1").get()
  );
});

test("Pet clothing store, voice whispers, capsules, home_date, and blindQuestions enforce couple access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const coupleId = "COUPLE-NEW-FEATURES";

  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).set({
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      relationshipMode: "nearby",
      petSpecies: "kitty",
      petName: "Miel",
      petOutfit: "crown",
      petCoins: 120,
      petUnlockedOutfits: "crown,bow",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Buying/equipping outfit updates petCoins, petUnlockedOutfits, petOutfit
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).update({
      petCoins: 70,
      petUnlockedOutfits: "crown,bow,angel_wings",
      petOutfit: "angel_wings",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Negative coins rejected
  await assertFails(
    bobDb.collection("couples").doc(coupleId).update({
      petCoins: -10,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Voice whisper (up to 15s) & Support capsule in memories
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("memories").doc("whisper_1").set({
      coupleId,
      authorUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      memoryType: "whisper",
      title: "Susurro antes de dormir",
      body: "Te extraño mucho",
      audioBase64: "AAAA",
      audioDurationSec: 12,
      emoji: "🎙️",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("memories").doc("capsule_1").set({
      coupleId,
      authorUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      memoryType: "capsule",
      title: "Para cuando estés cansado",
      body: "Respira hondo, estoy orgullosa de ti.",
      emoji: "💊",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob opens Alice's capsule
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("memories").doc("capsule_1").update({
      openedByUid: BOB_UID,
      openedAtMillis: Date.now() - 100,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Home date memory
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("memories").doc("date_1").set({
      coupleId,
      authorUid: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      memoryType: "home_date",
      title: "Cita en Casa: Pasta + Estudio Ghibli",
      body: "Velas cálidas y música acústica",
      emoji: "🕯️",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Blind daily Q&A: Alice and Bob each write only their own doc
  const qAliceId = `2026-12-05_q1_${ALICE_UID}`;
  const qBobId = `2026-12-05_q1_${BOB_UID}`;
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("blindQuestions").doc(qAliceId).set({
      coupleId,
      authorUid: ALICE_UID,
      authorName: "Alice",
      memberUids: [ALICE_UID, BOB_UID],
      dayKey: "2026-12-05",
      questionId: "q1",
      questionText: "¿Qué momento repetirías hoy?",
      answerText: "Nuestro café de lluvia",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("blindQuestions").doc(qBobId).set({
      coupleId,
      authorUid: BOB_UID,
      authorName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      dayKey: "2026-12-05",
      questionId: "q1",
      questionText: "¿Qué momento repetirías hoy?",
      answerText: "Caminar de la mano",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot overwrite Alice's blind answer, and Eve cannot read/query
  await assertFails(
    bobDb.collection("couples").doc(coupleId).collection("blindQuestions").doc(qAliceId).update({
      answerText: "Hacked",
      updatedAt: new Date(Date.now() - 50),
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("blindQuestions")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("blindQuestions").doc(qAliceId).get()
  );

  // Member avatar fields & chat reactionEmoji parity checks
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).set({
      userId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      displayName: "Alice",
      moodEmoji: "🥰",
      moodLabel: "Feliz",
      locationShared: false,
      photoUrl: "https://example.com/alice.jpg",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).update({
      avatarBase64: "AAAA_AVATAR",
      updatedAt: new Date(Date.now() - 40),
    })
  );
  // Bob cannot overwrite Alice's avatar
  await assertFails(
    bobDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).update({
      avatarBase64: "HACKED",
      updatedAt: new Date(Date.now() - 30),
    })
  );

  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("messages").doc("msg_react_1").set({
      coupleId,
      senderUid: ALICE_UID,
      senderName: "Alice",
      memberUids: [ALICE_UID, BOB_UID],
      messageText: "Te quiero",
      msgType: "text",
      heartReaction: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("messages").doc("msg_react_1").update({
      heartReaction: true,
      reactionEmoji: "🥰",
      updatedAt: new Date(Date.now() - 20),
    })
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("messages").doc("msg_react_1").update({
      heartReaction: true,
      reactionEmoji: "🔥",
      updatedAt: new Date(Date.now() - 10),
    })
  );

  // Reading a non-existent member doc by an outsider fails cleanly without rule evaluation errors
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("members").doc("missing_member_uid").get()
  );

  // Updating own blindQuestion without mutating memberUids succeeds
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("blindQuestions").doc(qAliceId).update({
      answerText: "Nuestro café de lluvia y un abrazo",
      authorName: "Alice",
      updatedAt: new Date(Date.now() - 5),
    })
  );

  // Presence, typing, read receipts & locationUpdatedAtMillis parity
  const nowMs = Date.now();
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).update({
      onlineNow: true,
      lastActiveAtMillis: nowMs,
      typingUntilMillis: nowMs + 5000,
      lastReadChatMillis: nowMs,
      readReceiptsEnabled: true,
      locationUpdatedAtMillis: nowMs,
      updatedAt: new Date(Date.now() - 5),
    })
  );

  // Partner cannot spoof Alice's presence or typing status
  await assertFails(
    bobDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).update({
      onlineNow: false,
      typingUntilMillis: nowMs + 10000,
      updatedAt: new Date(Date.now() - 2),
    })
  );

  // Chat message with reply/quote fields allowed, oversized replyToPreview denied
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("messages").doc("msg_reply_1").set({
      coupleId,
      senderUid: BOB_UID,
      senderName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      messageText: "¡Yo también te quiero muchísimo!",
      msgType: "text",
      replyToId: "msg_react_1",
      replyToSenderName: "Alice",
      replyToPreview: "Te quiero",
      heartReaction: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("couples").doc(coupleId).collection("messages").doc("msg_reply_bad").set({
      coupleId,
      senderUid: BOB_UID,
      senderName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      messageText: "Too long reply",
      msgType: "text",
      replyToId: "msg_react_1",
      replyToSenderName: "Alice",
      replyToPreview: "x".repeat(200),
      heartReaction: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});
