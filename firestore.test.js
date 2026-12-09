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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write profiles, friends, rooms, or messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("rooms").where("visibility", "==", "public").get());
  await assertFails(
    unauthDb.collection("rooms").doc("room_1").set({
      hostId: ALICE_UID,
      hostName: "أسد العرب",
      title: "غرفة الأصدقاء",
      subtitle: "أهلاً وسهلاً بكم",
      visibility: "public",
      verified: true,
      level: 5,
      listenersCount: 112,
      viewsCount: 1200,
      hostMicMuted: false,
      memberUids: [ALICE_UID],
      seatNames: ["محمود", "علي", "أسد العرب", "سارة", "أحمد"],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner create, partial update, cross-user isolation, and shadow-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "مستخدم مميز",
      shortId: "10248",
      avatarKey: "crown_mic",
      verified: true,
      points: 8500,
      trophies: 12,
      giftsReceived: 125,
      giftsSent: 18,
      coins: 2400,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      points: 8600,
      coins: 2300,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost / @DocumentId `id` field rejected
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      displayName: "Hijack",
      shortId: "99999",
      avatarKey: "crown_mic",
      verified: true,
      points: 0,
      trophies: 0,
      giftsReceived: 0,
      giftsSent: 0,
      coins: 100,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot read or modify Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      points: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Friends & Direct Messages: owner-scoped queries succeed, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc("friend_ahmed").set({
      userId: ALICE_UID,
      friendUid: "friend_ahmed",
      displayName: "أحمد كريم",
      avatarKey: "avatar_man_1",
      status: "friend",
      presence: "online",
      lastSeenLabel: "متصل الآن",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("friends")
      .doc("friend_ahmed")
      .collection("messages")
      .doc("msg_1")
      .set({
        senderId: ALICE_UID,
        senderName: "مستخدم مميز",
        fromSelf: true,
        text: "أهلاً يا أحمد! هل نلعب لودو؟",
        createdAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").get()
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("friends").get()
  );
});

test("Voice rooms & live messages/gifts: filtered queries succeed, unfiltered fail, private rooms isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_friends").set({
      hostId: ALICE_UID,
      hostName: "أسد العرب",
      title: "غرفة الأصدقاء",
      subtitle: "أهلاً وسهلاً بكم",
      visibility: "public",
      verified: true,
      level: 5,
      listenersCount: 112,
      viewsCount: 1200,
      hostMicMuted: false,
      memberUids: [ALICE_UID],
      seatNames: ["محمود", "علي", "أسد العرب", "سارة", "أحمد"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Private room owned by Alice
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_private").set({
      hostId: ALICE_UID,
      hostName: "أسد العرب",
      title: "غرفة خاصة",
      subtitle: "دعوة فقط",
      visibility: "private",
      verified: false,
      level: 1,
      listenersCount: 1,
      viewsCount: 5,
      hostMicMuted: false,
      memberUids: [ALICE_UID],
      seatNames: ["أسد العرب"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Public filtered query succeeds for Bob
  await assertSucceeds(
    bobDb.collection("rooms").where("visibility", "==", "public").get()
  );

  // Unfiltered query on rooms fails
  await assertFails(bobDb.collection("rooms").get());

  // Bob cannot read Alice's private room
  await assertFails(bobDb.collection("rooms").doc("room_private").get());

  // Bob can send a gift message in the public room
  await assertSucceeds(
    bobDb
      .collection("rooms")
      .doc("room_friends")
      .collection("messages")
      .doc("msg_gift_1")
      .set({
        roomId: "room_friends",
        roomVisibility: "public",
        senderId: BOB_UID,
        senderName: "أحمد",
        senderAvatar: "avatar_lion",
        senderCrown: false,
        messageType: "gift",
        text: "أرسل وردة لـ أسد العرب",
        giftKey: "rose",
        giftTitle: "وردة",
        giftRecipient: "أسد العرب",
        giftCoins: 25,
        createdAt: new Date(Date.now() - 1000),
      })
  );

  // Bob can update public room gift banner fields
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_friends").update({
      lastGiftSender: "أحمد",
      lastGiftName: "وردة",
      lastGiftReceiver: "أسد العرب",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot hijack hostId
  await assertFails(
    bobDb.collection("rooms").doc("room_friends").update({
      hostId: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered room messages query succeeds
  await assertSucceeds(
    bobDb
      .collection("rooms")
      .doc("room_friends")
      .collection("messages")
      .where("roomVisibility", "==", "public")
      .get()
  );

  // Unfiltered room messages query fails
  await assertFails(
    bobDb.collection("rooms").doc("room_friends").collection("messages").get()
  );
});

test("Game records: owner-scoped creation and read succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gameRecords").doc("rec_1").set({
      userId: ALICE_UID,
      gameType: "ludo",
      result: "win",
      pointsEarned: 150,
      opponentName: "أحمد كريم",
      createdAt: created,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("gameRecords").get()
  );
});
