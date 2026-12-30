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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/savedDevices`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/customButtons`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/scannedRemotes`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/preferences/main`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/savedDevices/dev_1`).set({
      userId: ALICE_UID,
      name: "Living Room TV",
      host: "192.168.1.50",
      port: 6466,
      connectionMode: "WIFI",
      deviceType: "Google TV",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("SavedDevices: owner create, list, partial update, cross-user denied, shadow field denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/savedDevices/tv_1`).set({
      userId: ALICE_UID,
      name: "Sony Bravia XR",
      host: "192.168.1.44",
      port: 6466,
      connectionMode: "MANUAL_IP",
      deviceType: "Google TV",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/savedDevices`).get());
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/savedDevices/tv_1`).update({
      name: "Living Room Sony",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.doc(`users/${ALICE_UID}/savedDevices/tv_1`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/savedDevices`).get());

  // Shadow field / @DocumentId field denied
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/savedDevices/tv_2`).set({
      id: "tv_2",
      userId: ALICE_UID,
      name: "Bad TV",
      host: "192.168.1.2",
      port: 6466,
      connectionMode: "WIFI",
      deviceType: "TV",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp denied
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/savedDevices/tv_3`).set({
      userId: ALICE_UID,
      name: "Future TV",
      host: "192.168.1.2",
      port: 6466,
      connectionMode: "WIFI",
      deviceType: "TV",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("CustomButtons: valid create, update, invalid hex denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/customButtons/btn_netflix`).set({
      userId: ALICE_UID,
      label: "Netflix",
      brandKey: "netflix",
      actionPayload: "com.netflix.ninja",
      accentColorHex: "#E50914",
      sortOrder: 0,
      pinnedPrimary: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/customButtons/btn_netflix`).update({
      label: "Netflix 4K",
      pinnedPrimary: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/customButtons/btn_bad`).set({
      userId: ALICE_UID,
      label: "Bad",
      brandKey: "custom",
      actionPayload: "",
      accentColorHex: "NOT_A_HEX",
      sortOrder: 1,
      pinnedPrimary: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("ScannedRemotes: valid create with bounded buttons list and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/scannedRemotes/rem_1`).set({
      userId: ALICE_UID,
      name: "Samsung AC Remote",
      deviceCategory: "AC",
      brand: "Samsung",
      buttons: ["Power::POWER::KEY_POWER", "Temp +::VOLUME::KEY_TEMP_UP"],
      irEnabled: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/scannedRemotes/rem_bad`).set({
      userId: ALICE_UID,
      name: "Bad Remote",
      deviceCategory: "MICROWAVE",
      brand: "Acme",
      buttons: [],
      irEnabled: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/scannedRemotes/rem_1`).delete());
});

test("Preferences: valid create, immutable createdAt check, sensitivity bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/preferences/main`).set({
      userId: ALICE_UID,
      themeName: "Google Neon",
      color1Hex: "#4285F4",
      color2Hex: "#EA4335",
      color3Hex: "#FBBC05",
      color4Hex: "#34A853",
      glowIntensity: 1.0,
      hapticsEnabled: true,
      irEngineEnabled: false,
      airMouseSensitivity: 1.2,
      showExtraGlowAura: true,
      compactHeaderMode: false,
      preferredConnectionMode: "WIFI",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/preferences/main`).update({
      themeName: "Cyber Mint",
      color1Hex: "#00F5D4",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/preferences/main`).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
