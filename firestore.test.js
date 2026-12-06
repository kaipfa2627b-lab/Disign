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

test("Unauthenticated user cannot read or write tasks or studio preferences", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Unauth",
      notes: "",
      priority: "MEDIUM",
      completed: false,
      assignedCharacterId: "shankzz",
      iconId: "spray",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("preferences").doc("studio").get()
  );
});

test("Authenticated owner: Kotlin task create, query, partial update, and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const tasksCol = aliceDb.collection("users").doc(ALICE_UID).collection("tasks");

  await assertSucceeds(
    tasksCol.doc("task_1").set({
      userId: ALICE_UID,
      title: "Neon Banner exportieren",
      notes: "Transparenter PNG Export",
      priority: "HIGH",
      completed: false,
      assignedCharacterId: "shankzz",
      iconId: "spray",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(tasksCol.orderBy("createdAt", "desc").get());

  await assertSucceeds(
    tasksCol.doc("task_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId "id" key, immutable createdAt edit, ghost key, and future timestamp
  await assertFails(
    tasksCol.doc("task_2").set({
      id: "task_2",
      userId: ALICE_UID,
      title: "Invalid ID",
      notes: "",
      priority: "LOW",
      completed: false,
      assignedCharacterId: "cone",
      iconId: "beats",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    tasksCol.doc("task_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    tasksCol.doc("task_1").update({
      ghostField: "hack",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    tasksCol.doc("task_3").set({
      userId: ALICE_UID,
      title: "Future",
      notes: "",
      priority: "LOW",
      completed: false,
      assignedCharacterId: "cone",
      iconId: "beats",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(tasksCol.doc("task_1").delete());
});

test("Cross-user isolation: Bob cannot access or mutate Alice tasks or preferences", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).collection("tasks").doc("alice_task").set({
      userId: ALICE_UID,
      title: "Geheim",
      notes: "",
      priority: "LOW",
      completed: false,
      assignedCharacterId: "edge",
      iconId: "vault",
      createdAt: new Date(Date.now() - 5000),
      updatedAt: new Date(Date.now() - 5000),
    });
    await db.collection("users").doc(ALICE_UID).collection("preferences").doc("studio").set({
      userId: ALICE_UID,
      featuredCharacterId: "shankzz",
      activeAuraTone: "SPECTRUM",
      smokeIntensity: 0.85,
      neonGlowEnabled: true,
      iconFrameStyle: "NEON_GLASS",
      favoriteCharacterIds: ["shankzz"],
      favoriteIconIds: ["beats"],
      dockIconIds: ["beats", "spray", "snap", "crew"],
      createdAt: new Date(Date.now() - 5000),
      updatedAt: new Date(Date.now() - 5000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("alice_task").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("alice_task").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("preferences").doc("studio").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("preferences").doc("studio").update({
      activeAuraTone: "MAGENTA",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Studio preferences singleton validation and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const prefsRef = aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("studio");

  await assertSucceeds(
    prefsRef.set({
      userId: ALICE_UID,
      featuredCharacterId: "shankzz",
      activeAuraTone: "SPECTRUM",
      smokeIntensity: 0.85,
      neonGlowEnabled: true,
      iconFrameStyle: "NEON_GLASS",
      favoriteCharacterIds: ["shankzz", "blub"],
      favoriteIconIds: ["beats", "spray"],
      dockIconIds: ["beats", "spray", "snap", "crew"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    prefsRef.update({
      activeAuraTone: "CYAN",
      smokeIntensity: 0.65,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject wrong prefId, out-of-range intensity, empty dock, and createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("other").set({
      userId: ALICE_UID,
      featuredCharacterId: "shankzz",
      activeAuraTone: "SPECTRUM",
      smokeIntensity: 0.85,
      neonGlowEnabled: true,
      iconFrameStyle: "NEON_GLASS",
      favoriteCharacterIds: [],
      favoriteIconIds: [],
      dockIconIds: ["beats"],
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    prefsRef.update({
      smokeIntensity: 1.5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    prefsRef.update({
      dockIconIds: [],
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    prefsRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
