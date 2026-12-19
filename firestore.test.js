const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_driver_123";
const BOB_UID = "bob_driver_456";
const ADMIN_UID = "admin_root_999";
const ADMIN_EMAIL = "kolasanigunasai@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Ravi Kumar",
    email: `${uid}@example.com`,
    phone: "+919876543210",
    role: "user",
    status: "active",
    vehicleRegNo: "TG 16 ET 9208",
    coins: 50,
    dailyLimitCo2: 120.0,
    alertsEnabled: true,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validVehiclePayload(ownerId, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    ownerId,
    ownerName: "Ravi Kumar",
    regNumber: "TG 16 ET 9208",
    manufacturer: "Hyundai",
    model: "Creta",
    fuelType: "Petrol",
    manufacturingYear: 2023,
    deviceId: "ECU-TG-9208",
    deviceVerified: true,
    deviceStatus: "online",
    lat: 17.385,
    lng: 78.4867,
    lastCo2: 112.4,
    lastStatus: "normal",
    simulatedData: true,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("vehicles").get());
  await assertFails(unauthDb.collection("system_settings").doc("thresholds").get());
  await assertFails(
    unauthDb.collection("vehicles").doc("veh_1").set(validVehiclePayload(ALICE_UID))
  );
});

test("Driver profile creation blocks self-assigned admin role and allows valid user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, { role: "admin" }))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "+919000011111",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Verified admin can list users and update system thresholds", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID));
  });
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  await assertFails(aliceDb.collection("users").get());

  // Unverified spoofed admin email must fail
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  await assertFails(spoofDb.collection("users").get());

  // Verified admin succeeds
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("system_settings").doc("thresholds").set({
      co2Limit: 120.0,
      coLimit: 4.5,
      noxLimit: 2.0,
      hcLimit: 100.0,
      pm25Limit: 35.0,
      pollingIntervalSec: 5,
      strictHandshake: true,
      criticalNotifications: true,
      dailyDigest: true,
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Vehicle queries align strictly with ownerId isolation and admin override", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("vehicles").doc("veh_bob").set(validVehiclePayload(BOB_UID));
    await ctx.firestore().collection("vehicles").doc("veh_alice").set(validVehiclePayload(ALICE_UID));
  });
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("vehicles").where("ownerId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("vehicles").get());
  await assertFails(aliceDb.collection("vehicles").doc("veh_bob").get());

  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(adminDb.collection("vehicles").get());
});

test("Future timestamps and extra shadow fields are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("vehicles").doc("veh_bad_ts").set(
      validVehiclePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );
  await assertFails(
    aliceDb.collection("vehicles").doc("veh_shadow").set(
      validVehiclePayload(ALICE_UID, { id: "veh_shadow" })
    )
  );
});
