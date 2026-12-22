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

test("Real-time Couple Calls & ICE signaling enforce memberUids, valid transitions, terminal lock, and outsider isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const coupleId = "COUPLE-CALL-1";
  const callId = "call_123456";

  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).set({
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      relationshipMode: "distance",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-call is rejected
  await assertFails(
    aliceDb.collection("couples").doc(coupleId).collection("calls").doc("call_self").set({
      coupleId,
      callerId: ALICE_UID,
      callerName: "Alice",
      calleeId: ALICE_UID,
      calleeName: "Alice",
      memberUids: [ALICE_UID, BOB_UID],
      callType: "voice",
      status: "RINGING",
      createdAtMillis: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice creates a RINGING video call
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("calls").doc(callId).set({
      coupleId,
      callerId: ALICE_UID,
      callerName: "Alice",
      calleeId: BOB_UID,
      calleeName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      callType: "video",
      status: "RINGING",
      createdAtMillis: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Caller attaches offerSdp while RINGING
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("calls").doc(callId).update({
      offerSdp: "v=0\r\no=- 123 2 IN IP4 127.0.0.1\r\n",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Outsider Eve cannot read, list, update, or add ICE candidates
  await assertFails(eveDb.collection("couples").doc(coupleId).collection("calls").doc(callId).get());
  await assertFails(eveDb.collection("couples").doc(coupleId).collection("calls").get());
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("calls").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("calls").doc(callId).update({
      status: "ENDED",
      endedByUid: EVE_UID,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Callee Bob queries calls and accepts RINGING -> CONNECTING, then supplies answerSdp
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("calls").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("calls").doc(callId).update({
      status: "CONNECTING",
      updatedAt: new Date(Date.now() - 350),
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("calls").doc(callId).update({
      status: "CONNECTING",
      answerSdp: "v=0\r\no=- 456 2 IN IP4 127.0.0.1\r\n",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Both exchange ICE candidates
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("calls").doc(callId).collection("iceCandidates").doc("ice_a1").set({
      coupleId,
      callId,
      senderUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      sdpMid: "0",
      sdpMLineIndex: 0,
      sdpCandidate: "candidate:1 1 UDP 2122252543 192.168.1.2 54321 typ host",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("calls").doc(callId).collection("iceCandidates")
      .where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("calls").doc(callId).collection("iceCandidates").doc("ice_eve").set({
      coupleId,
      callId,
      senderUid: EVE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      sdpMid: "0",
      sdpMLineIndex: 0,
      sdpCandidate: "candidate:99",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Transition CONNECTING -> CONNECTED, then ENDED
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("calls").doc(callId).update({
      status: "CONNECTED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("calls").doc(callId).update({
      status: "ENDED",
      endedByUid: BOB_UID,
      endedReason: "hangup",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Terminal state lock: once ENDED, nobody can revert or mutate status
  await assertFails(
    aliceDb.collection("couples").doc(coupleId).collection("calls").doc(callId).update({
      status: "RINGING",
      endedByUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 50),
    })
  );
});

test("Couple Sleep Logs allow couple reads/own writes while blocking outsider and partner overwrites", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const coupleId = "COUPLE-SLEEP-1";
  const logId = `2026-12-08_${ALICE_UID}`;

  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).set({
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      relationshipMode: "distance",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice logs overnight sleep (23:30 -> 07:15 = 465 mins)
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("sleepLogs").doc(logId).set({
      coupleId,
      userId: ALICE_UID,
      authorName: "Alice",
      memberUids: [ALICE_UID, BOB_UID],
      dayKey: "2026-12-08",
      bedTimeMinutes: 1410,
      wakeTimeMinutes: 435,
      durationMinutes: 465,
      qualityKey: "full",
      note: "Dormí súper tranquila",
      loggedAtMillis: Date.now() - 1500,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can query and view Alice's sleep log
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("sleepLogs")
      .where("memberUids", "array-contains", BOB_UID).get()
  );

  // Alice can update her own sleep log
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("sleepLogs").doc(logId).update({
      durationMinutes: 480,
      wakeTimeMinutes: 450,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot overwrite or delete Alice's sleep log
  await assertFails(
    bobDb.collection("couples").doc(coupleId).collection("sleepLogs").doc(logId).update({
      durationMinutes: 300,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    bobDb.collection("couples").doc(coupleId).collection("sleepLogs").doc(logId).delete()
  );

  // Outsider Eve cannot read or write sleep logs
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("sleepLogs").doc(logId).get()
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("sleepLogs").doc("eve_log").set({
      coupleId,
      userId: EVE_UID,
      authorName: "Eve",
      memberUids: [ALICE_UID, BOB_UID, EVE_UID],
      dayKey: "2026-12-08",
      bedTimeMinutes: 1380,
      wakeTimeMinutes: 420,
      durationMinutes: 480,
      qualityKey: "full",
      loggedAtMillis: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid duration (< 15 mins or > 1440 mins) rejected
  await assertFails(
    bobDb.collection("couples").doc(coupleId).collection("sleepLogs").doc("bad_sleep").set({
      coupleId,
      userId: BOB_UID,
      authorName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      dayKey: "2026-12-08",
      bedTimeMinutes: 1380,
      wakeTimeMinutes: 420,
      durationMinutes: 1500,
      qualityKey: "full",
      loggedAtMillis: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Lightweight Friends Space supports solo/linked friends, notes, and strict outsider isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const soloConnId = "friend_solo_1";
  const linkedConnId = "friend_linked_1";

  // Solo local friend contact (memberUids size 1)
  await assertSucceeds(
    aliceDb.collection("friendConnections").doc(soloConnId).set({
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID],
      friendName: "Sofía",
      emoji: "☕",
      lastInteractionMillis: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Linked friend connection between Alice and Bob
  await assertSucceeds(
    aliceDb.collection("friendConnections").doc(linkedConnId).set({
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      friendUid: BOB_UID,
      friendHandle: "@bob26",
      friendName: "Bob",
      emoji: "🤝",
      lastInteractionMillis: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice sends quick greeting note to Bob
  await assertSucceeds(
    aliceDb.collection("friendConnections").doc(linkedConnId).collection("notes").doc("note_1").set({
      connectionId: linkedConnId,
      senderUid: ALICE_UID,
      senderName: "Alice",
      memberUids: [ALICE_UID, BOB_UID],
      noteType: "greeting",
      emoji: "👋",
      text: "¡Hola Bob! ¿Cómo va tu día?",
      createdAtMillis: Date.now() - 800,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob reads friend connection and replies with reaction
  await assertSucceeds(
    bobDb.collection("friendConnections").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("friendConnections").doc(linkedConnId).collection("notes").doc("note_2").set({
      connectionId: linkedConnId,
      senderUid: BOB_UID,
      senderName: "Bob",
      memberUids: [ALICE_UID, BOB_UID],
      noteType: "reaction",
      emoji: "⚡",
      text: "¡Todo súper bien! Ánimo hoy",
      createdAtMillis: Date.now() - 500,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Outsider Eve cannot read, list, or inject notes
  await assertFails(eveDb.collection("friendConnections").doc(linkedConnId).get());
  await assertFails(eveDb.collection("friendConnections").doc(soloConnId).get());
  await assertFails(
    eveDb.collection("friendConnections").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    eveDb.collection("friendConnections").doc(linkedConnId).collection("notes").doc("note_eve").set({
      connectionId: linkedConnId,
      senderUid: EVE_UID,
      senderName: "Eve",
      memberUids: [ALICE_UID, BOB_UID],
      noteType: "note",
      emoji: "👀",
      text: "Intrusa",
      createdAtMillis: Date.now() - 300,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Sender can delete own note, cannot edit note
  await assertFails(
    aliceDb.collection("friendConnections").doc(linkedConnId).collection("notes").doc("note_1").update({
      text: "Edited",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    aliceDb.collection("friendConnections").doc(linkedConnId).collection("notes").doc("note_1").delete()
  );
});

test("Usernames index enforces format (a-z0-9._, 3..20), uniqueness, atomic swap, and forbids scraping", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Unauthenticated access denied
  await assertFails(unauthDb.collection("usernames").doc("alice.26").get());

  // Invalid usernames (too short, uppercase, spaces, >20 chars) denied
  await assertFails(
    aliceDb.collection("usernames").doc("ab").set({ uid: ALICE_UID, updatedAt: now })
  );
  await assertFails(
    aliceDb.collection("usernames").doc("Alice.26").set({ uid: ALICE_UID, updatedAt: now })
  );
  await assertFails(
    aliceDb.collection("usernames").doc("a".repeat(21)).set({ uid: ALICE_UID, updatedAt: now })
  );

  // Valid normalized username with dot & underscore succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      myLoveId: "AMOR-1001",
      handle: "@alice.26_ok",
      handleKey: "alice26_ok",
      username: "alice.26_ok",
      boyfriendName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("usernames").doc("alice.26_ok").set({
      uid: ALICE_UID,
      username: "alice.26_ok",
      displayName: "Alice",
      updatedAt: now,
    })
  );

  // Bob can look up exact username, cannot list/scrape, cannot hijack or delete Alice's username
  await assertSucceeds(bobDb.collection("usernames").doc("alice.26_ok").get());
  await assertFails(bobDb.collection("usernames").get());
  await assertFails(
    bobDb.collection("usernames").doc("alice.26_ok").set({
      uid: BOB_UID,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("usernames").doc("alice.26_ok").delete());

  // Alice performs atomic swap via runTransaction from alice.26_ok -> alice_new.27
  await assertSucceeds(
    aliceDb.runTransaction(async (tx) => {
      const userRef = aliceDb.collection("users").doc(ALICE_UID);
      const oldRef = aliceDb.collection("usernames").doc("alice.26_ok");
      const newRef = aliceDb.collection("usernames").doc("alice_new.27");

      const userSnap = await tx.get(userRef);
      const newSnap = await tx.get(newRef);
      const oldSnap = await tx.get(oldRef);
      if (newSnap.exists) throw new Error("Already exists");
      if (!userSnap.exists) throw new Error("Missing profile");

      const ts = new Date(Date.now() - 500);
      tx.set(newRef, { uid: ALICE_UID, username: "alice_new.27", displayName: "Alice", updatedAt: ts });
      tx.update(userRef, { username: "alice_new.27", handle: "@alice_new.27", updatedAt: ts });
      if (oldSnap.exists) tx.delete(oldRef);
    })
  );

  // Old username is freed so Bob can now claim it
  await assertSucceeds(
    bobDb.collection("usernames").doc("alice.26_ok").set({
      uid: BOB_UID,
      username: "alice.26_ok",
      displayName: "Bob",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Atomic @username change supports brand-new users without prior handle and legacy users migrating from handle field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // 1. User with NO prior username/handle claims first @username atomically
  await assertSucceeds(
    eveDb.collection("users").doc(EVE_UID).set({
      userId: EVE_UID,
      myLoveId: "AMOR-3003",
      boyfriendName: "Eve",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    eveDb.runTransaction(async (tx) => {
      const userRef = eveDb.collection("users").doc(EVE_UID);
      const newRef = eveDb.collection("usernames").doc("eve.primera");
      const userSnap = await tx.get(userRef);
      const newSnap = await tx.get(newRef);
      if (!userSnap.exists || newSnap.exists) throw new Error("Precondition failed");
      const ts = new Date(Date.now() - 1000);
      tx.set(newRef, { uid: EVE_UID, username: "eve.primera", displayName: "Eve", updatedAt: ts });
      tx.update(userRef, {
        username: "eve.primera",
        handle: "@eve.primera",
        handleKey: "eveprimera",
        updatedAt: ts,
      });
    })
  );

  // 2. Legacy user with blank username and @Juan26 handle swaps cleanly and releases juan26
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      myLoveId: "AMOR-4004",
      username: "",
      handle: "@Juan26",
      handleKey: "juan26",
      boyfriendName: "Juan",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("usernames").doc("juan26").set({
      uid: ALICE_UID,
      username: "juan26",
      displayName: "Juan",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.runTransaction(async (tx) => {
      const userRef = aliceDb.collection("users").doc(ALICE_UID);
      const oldRef = aliceDb.collection("usernames").doc("juan26");
      const newRef = aliceDb.collection("usernames").doc("juan.nuevo_27");
      const userSnap = await tx.get(userRef);
      const newSnap = await tx.get(newRef);
      const oldSnap = await tx.get(oldRef);
      if (!userSnap.exists || newSnap.exists) throw new Error("Precondition failed");
      const ts = new Date(Date.now() - 500);
      tx.set(newRef, { uid: ALICE_UID, username: "juan.nuevo_27", displayName: "Juan", updatedAt: ts });
      tx.update(userRef, {
        username: "juan.nuevo_27",
        handle: "@juan.nuevo_27",
        handleKey: "juannuevo_27",
        updatedAt: ts,
      });
      if (oldSnap.exists) tx.delete(oldRef);
    })
  );

  // Bob can now claim juan26
  await assertSucceeds(
    bobDb.collection("usernames").doc("juan26").set({
      uid: BOB_UID,
      username: "juan26",
      displayName: "Bob",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("PairCodes enforce auth, 6-digit format with leading zeros, owner-scoped list, expiry, and single-use redeem", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();

  const createdAt = new Date(Date.now() - 2000);
  const expiresAt = new Date(createdAt.getTime() + 5 * 60 * 1000);
  const validCode = "004821";

  // Unauthenticated denied
  await assertFails(unauthDb.collection("pairCodes").doc(validCode).get());

  // Invalid formats denied
  await assertFails(
    aliceDb.collection("pairCodes").doc("12345").set({
      code: "12345",
      ownerUid: ALICE_UID,
      ownerHandle: "@alice26",
      coupleId: "PAREJA-ALICE1",
      createdAt,
      expiresAt,
      used: false,
    })
  );
  await assertFails(
    aliceDb.collection("pairCodes").doc("12A456").set({
      code: "12A456",
      ownerUid: ALICE_UID,
      ownerHandle: "@alice26",
      coupleId: "PAREJA-ALICE1",
      createdAt,
      expiresAt,
      used: false,
    })
  );
  // Shadow field denied
  await assertFails(
    aliceDb.collection("pairCodes").doc(validCode).set({
      code: validCode,
      ownerUid: ALICE_UID,
      ownerHandle: "@alice26",
      coupleId: "PAREJA-ALICE1",
      createdAt,
      expiresAt,
      used: false,
      extraSecret: "nope",
    })
  );
  // TTL > 6 min denied
  await assertFails(
    aliceDb.collection("pairCodes").doc("009999").set({
      code: "009999",
      ownerUid: ALICE_UID,
      ownerHandle: "@alice26",
      coupleId: "PAREJA-ALICE1",
      createdAt,
      expiresAt: new Date(createdAt.getTime() + 10 * 60 * 1000),
      used: false,
    })
  );

  // Alice creates valid 6-digit code with leading zeros
  await assertSucceeds(
    aliceDb.collection("pairCodes").doc(validCode).set({
      code: validCode,
      ownerUid: ALICE_UID,
      ownerHandle: "@alice26",
      coupleId: "PAREJA-ALICE1",
      createdAt,
      expiresAt,
      used: false,
    })
  );

  // Owner can list own codes; others cannot scrape list
  await assertSucceeds(
    aliceDb.collection("pairCodes").where("ownerUid", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("pairCodes").get());

  // Exact lookup allowed for authenticated Bob
  await assertSucceeds(bobDb.collection("pairCodes").doc(validCode).get());

  // Owner cannot redeem own code
  await assertFails(
    aliceDb.collection("pairCodes").doc(validCode).update({
      used: true,
      usedByUid: ALICE_UID,
      usedAt: new Date(Date.now() - 200),
    })
  );

  // Bob redeems valid code once
  await assertSucceeds(
    bobDb.collection("pairCodes").doc(validCode).update({
      used: true,
      usedByUid: BOB_UID,
      usedAt: new Date(Date.now() - 200),
    })
  );

  // Replay / second redeem by Eve denied
  await assertFails(
    eveDb.collection("pairCodes").doc(validCode).update({
      used: true,
      usedByUid: EVE_UID,
      usedAt: new Date(Date.now() - 100),
    })
  );

  // Expired code cannot be redeemed
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const pastCreated = new Date(Date.now() - 10 * 60 * 1000);
    const pastExpired = new Date(Date.now() - 5 * 60 * 1000);
    await adminDb.collection("pairCodes").doc("654321").set({
      code: "654321",
      ownerUid: ALICE_UID,
      ownerHandle: "@alice26",
      coupleId: "PAREJA-ALICE2",
      createdAt: pastCreated,
      expiresAt: pastExpired,
      used: false,
    });
  });

  await assertFails(
    bobDb.collection("pairCodes").doc("654321").update({
      used: true,
      usedByUid: BOB_UID,
      usedAt: new Date(Date.now() - 100),
    })
  );
});



