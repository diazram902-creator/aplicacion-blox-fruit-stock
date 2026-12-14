const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CHARLIE_UID = "charlie_789";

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

test("Unauthenticated user cannot read or write any user or community collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("stock_history").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("custom_values").get()
  );
  await assertFails(
    unauthDb.collection("trade_posts").where("status", "==", "open").get()
  );
  await assertFails(
    unauthDb.collection("trade_chats").where("participantUids", "array-contains", ALICE_UID).get()
  );
});

test("Owner can create and update preferences with valid Kotlin-aligned payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const prefRef = aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings");

  await assertSucceeds(
    prefRef.set({
      userId: ALICE_UID,
      language: "es",
      notificationsEnabled: true,
      alarmSoundEnabled: true,
      notifyAllUpdates: false,
      alertEmail: "player@example.com",
      normalIntervalHours: 4,
      mirageIntervalHours: 2,
      eventLabel: "Full Moon",
      eventTargetEpochMs: 0,
      stockApiUrl: "",
      allFruitsApiUrl: "",
      tradingValuesUrl: "",
      favoriteFruits: ["Leopard", "Dough"],
      alertFruits: ["Kitsune"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    prefRef.update({
      language: "en",
      favoriteFruits: ["Leopard", "Dough", "Portal"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    prefRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    prefRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or writing Alice private data", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stock_history").doc("hist_1").set({
      userId: ALICE_UID,
      sourceStatus: "live",
      normalFruits: ["Rocket", "Light"],
      mirageFruits: ["Buddha"],
      apiUpdatedAt: "09/12/2026 02:20:00",
      recordedAt: now,
      createdAt: now,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("stock_history").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("custom_values").doc("dough").set({
      userId: BOB_UID,
      fruitName: "Dough",
      tradeValue: 25000000,
      demand: "High",
      trend: "Rising",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Public trade_posts allow signed-in open queries, author updates/closes, and block cross-user tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  const postRef = aliceDb.collection("trade_posts").doc("post_1");
  await assertSucceeds(
    postRef.set({
      authorUid: ALICE_UID,
      authorName: "Alice",
      offeredFruits: ["Kitsune"],
      wantedFruits: ["Dragon", "Leopard"],
      note: "Solo ofertas serias",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can read open posts
  await assertSucceeds(bobDb.collection("trade_posts").where("status", "==", "open").get());
  // Bob cannot list unfiltered without matching allow rule condition
  await assertFails(bobDb.collection("trade_posts").get());
  // Bob cannot close or delete Alice's trade post
  await assertFails(
    bobDb.collection("trade_posts").doc("post_1").update({
      status: "closed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("trade_posts").doc("post_1").delete());

  // Alice can close her post, and once closed cannot reopen/edit (terminal state)
  await assertSucceeds(
    postRef.update({
      status: "closed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    postRef.update({
      status: "open",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Private trade_chats and messages enforce strict participant isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 4000);
  const chatId = `${ALICE_UID}_${BOB_UID}`;

  const chatDoc = aliceDb.collection("trade_chats").doc(chatId);
  const msgDoc = chatDoc.collection("messages").doc("msg_1");

  // Atomic batch creating chat + first message succeeds
  const batch = aliceDb.batch();
  batch.set(chatDoc, {
    participantUids: [ALICE_UID, BOB_UID],
    participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
    lastMessage: "Hola, me interesa tu Kitsune",
    lastSenderUid: ALICE_UID,
    tradeSummary: "Kitsune -> Dragon",
    createdAt: now,
    updatedAt: now,
  });
  batch.set(msgDoc, {
    chatId,
    senderUid: ALICE_UID,
    senderName: "Alice",
    participantUids: [ALICE_UID, BOB_UID],
    text: "Hola, me interesa tu Kitsune",
    createdAt: now,
  });
  await assertSucceeds(batch.commit());

  // Bob can list his chats and messages in this room
  await assertSucceeds(
    bobDb.collection("trade_chats").where("participantUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("trade_chats").doc(chatId).collection("messages")
      .where("participantUids", "array-contains", BOB_UID)
      .get()
  );

  // Charlie (non-participant) cannot read or write to Alice-Bob chat or messages
  await assertFails(charlieDb.collection("trade_chats").doc(chatId).get());
  await assertFails(
    charlieDb.collection("trade_chats").doc(chatId).collection("messages")
      .where("participantUids", "array-contains", CHARLIE_UID)
      .get()
  );
  await assertFails(
    charlieDb.collection("trade_chats").doc(chatId).collection("messages").doc("msg_hack").set({
      chatId,
      senderUid: CHARLIE_UID,
      senderName: "Charlie",
      participantUids: [ALICE_UID, BOB_UID],
      text: "Spying",
      createdAt: now,
    })
  );
});
