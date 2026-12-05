const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_alice_123";
const CLIENT_UID = "client_bob_456";
const OTHER_UID = "other_charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validPastDate() {
  return new Date(Date.now() - 5000);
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

async function seedSalonOwner() {
  const ownerDb = testEnv.authenticatedContext(OWNER_UID).firestore();
  const ts = validPastDate();
  await assertSucceeds(
    ownerDb.collection("salon_settings").doc("default").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      salonName: "Sundar Hair Salon",
      address: "Kota Road, Mandalgarh, Bhilwara (Raj.)",
      mobile: "9829054321",
      openTime: "09:00",
      closeTime: "21:00",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  return { ownerDb, ts };
}

test("Unauthenticated users cannot read or write any salon collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("salon_settings").where("salonId", "==", "sundar_hair_salon").get());
  await assertFails(unauthDb.collection("offers").where("salonId", "==", "sundar_hair_salon").get());
  await assertFails(
    unauthDb.collection("salon_settings").doc("default").set({
      salonId: "sundar_hair_salon",
      ownerId: "unauth",
      salonName: "Hack",
      address: "Hack",
      mobile: "9999999999",
      openTime: "09:00",
      closeTime: "21:00",
      createdAt: validPastDate(),
      updatedAt: validPastDate(),
    })
  );
});

test("Owner can manage settings, vault, holidays, seats, staff, credentials, plans, and offers", async () => {
  const { ownerDb, ts } = await seedSalonOwner();

  await assertSucceeds(
    ownerDb.collection("salon_vault").doc("owner_auth").set({
      ownerId: OWNER_UID,
      ownerEmail: "ashish.ashish331@gmail.com",
      ownerPhone: "8824445666",
      ownerPassword: "Ashish@1489",
      ownerPin: "8456",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    ownerDb.collection("shop_holidays").doc("hol-1").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      holidayType: "full_day",
      startDate: "2026-12-10",
      endDate: "2026-12-10",
      reason: "Mandalgarh Local Fair",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    ownerDb.collection("seats").doc("seat-1").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      seatNumber: "Seat 1",
      label: "VIP Gold Chair",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    ownerDb.collection("staff_stylists").doc("stf-1").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      userId: OWNER_UID,
      staffCode: "STF01",
      fullName: "Rajesh Kumawat",
      role: "Senior Stylist",
      specialty: "Haircut & Bridal",
      seatId: "seat-1",
      available: true,
      leaveDates: [],
      blockedWindows: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    ownerDb.collection("staff_credentials").doc("stf-1").set({
      ownerId: OWNER_UID,
      staffId: "stf-1",
      staffCode: "STF01",
      mobile: "9829111222",
      pin: "1234",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    ownerDb.collection("offers").doc("off-1").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      title: "Festive Combo 25% OFF",
      subtitle: "Haircut + Beard + Detan",
      badge: "LIMITED OFFER",
      validTill: "2026-12-31",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update on salon_settings (including appDownloadUrl) succeeds
  await assertSucceeds(
    ownerDb.collection("salon_settings").doc("default").update({
      salonName: "Sundar Luxury Salon",
      appDownloadUrl: "https://ais-pre-qp4wt33re7oq37ce3k2ef7-928046478036.asia-east1.run.app",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Non-owner client can read public catalog via filtered queries but cannot access PII or modify admin collections", async () => {
  const { ownerDb, ts } = await seedSalonOwner();

  await ownerDb.collection("salon_vault").doc("owner_auth").set({
    ownerId: OWNER_UID,
    ownerEmail: "ashish.ashish331@gmail.com",
    ownerPhone: "8824445666",
    ownerPassword: "Ashish@1489",
    ownerPin: "8456",
    createdAt: ts,
    updatedAt: ts,
  });

  await ownerDb.collection("staff_credentials").doc("stf-1").set({
    ownerId: OWNER_UID,
    staffId: "stf-1",
    staffCode: "STF01",
    mobile: "9829111222",
    pin: "1234",
    createdAt: ts,
    updatedAt: ts,
  });

  await ownerDb.collection("clients").doc("cli-alice").set({
    ownerId: OWNER_UID,
    userId: OWNER_UID,
    name: "Aarav Meena",
    mobile: "9828012345",
    totalVisits: 5,
    blocked: false,
    createdAt: ts,
    updatedAt: ts,
  });

  await ownerDb.collection("offers").doc("off-1").set({
    salonId: "sundar_hair_salon",
    ownerId: OWNER_UID,
    title: "Gold Offer",
    subtitle: "20% OFF",
    badge: "DEAL",
    active: true,
    createdAt: ts,
    updatedAt: ts,
  });

  const clientDb = testEnv.authenticatedContext(CLIENT_UID).firestore();

  // Filtered catalog queries succeed
  await assertSucceeds(clientDb.collection("salon_settings").where("salonId", "==", "sundar_hair_salon").get());
  await assertSucceeds(clientDb.collection("offers").where("salonId", "==", "sundar_hair_salon").get());

  // Unfiltered list queries fail
  await assertFails(clientDb.collection("offers").get());
  await assertFails(clientDb.collection("clients").get());

  // PII blanket protection: non-owner cannot read vault, staff_credentials, or another user's client doc
  await assertFails(clientDb.collection("salon_vault").doc("owner_auth").get());
  await assertFails(clientDb.collection("staff_credentials").doc("stf-1").get());
  await assertFails(clientDb.collection("clients").doc("cli-alice").get());

  // Non-owner cannot mutate settings or offers
  await assertFails(
    clientDb.collection("salon_settings").doc("default").update({
      salonName: "Hijacked Salon",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    clientDb.collection("offers").doc("off-2").set({
      salonId: "sundar_hair_salon",
      ownerId: CLIENT_UID,
      title: "Fake Offer",
      subtitle: "Free",
      badge: "FAKE",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Client booking, reschedule, cancel, and terminal-state locking", async () => {
  const { ownerDb, ts } = await seedSalonOwner();
  const clientDb = testEnv.authenticatedContext(CLIENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  // Client creates own profile & appointment
  await assertSucceeds(
    clientDb.collection("clients").doc("cli-bob").set({
      ownerId: OWNER_UID,
      userId: CLIENT_UID,
      name: "Bob Verma",
      mobile: "9828099999",
      totalVisits: 0,
      blocked: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    clientDb.collection("appointments").doc("apt-bob-1").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      userId: CLIENT_UID,
      clientId: "cli-bob",
      clientName: "Bob Verma",
      clientMobile: "9828099999",
      stylistId: "stf-1",
      stylistName: "Rajesh Kumawat",
      seatNumber: "Seat 1",
      planId: "pln-1",
      serviceName: "Executive Haircut",
      appointmentDate: "2026-12-05",
      timeSlot: "10:00",
      status: "booked",
      bookingFee: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Scoped query succeeds; cross-user get fails
  await assertSucceeds(clientDb.collection("appointments").where("userId", "==", CLIENT_UID).get());
  await assertFails(otherDb.collection("appointments").doc("apt-bob-1").get());

  // Client reschedules while booked
  await assertSucceeds(
    clientDb.collection("appointments").doc("apt-bob-1").update({
      appointmentDate: "2026-12-06",
      timeSlot: "12:00",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner marks completed (terminal state)
  await assertSucceeds(
    ownerDb.collection("appointments").doc("apt-bob-1").update({
      status: "completed",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Client cannot cancel or reschedule after terminal state 'completed'
  await assertFails(
    clientDb.collection("appointments").doc("apt-bob-1").update({
      status: "cancelled",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Shadow update ghost fields and future timestamps are rejected", async () => {
  const { ownerDb, ts } = await seedSalonOwner();

  // Ghost field 'id' or 'isVerified' rejected
  await assertFails(
    ownerDb.collection("offers").doc("off-bad").set({
      id: "off-bad",
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      title: "Bad Offer",
      subtitle: "Ghost field",
      badge: "DEAL",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Future timestamp rejected
  await assertFails(
    ownerDb.collection("offers").doc("off-future").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      title: "Future Offer",
      subtitle: "Invalid clock",
      badge: "DEAL",
      active: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Bootstrapped admin signed in via Phone Auth (+918824445666) can access vault and manage settings", async () => {
  const { ownerDb, ts } = await seedSalonOwner();
  await ownerDb.collection("salon_vault").doc("owner_auth").set({
    ownerId: OWNER_UID,
    ownerEmail: "ashish.ashish331@gmail.com",
    ownerPhone: "8824445666",
    ownerPassword: "Ashish@1489",
    ownerPin: "8456",
    createdAt: ts,
    updatedAt: ts,
  });

  const phoneAdminCtx = testEnv.authenticatedContext("phone_admin_uid", {
    phone_number: "+918824445666",
  });
  const phoneAdminDb = phoneAdminCtx.firestore();

  await assertSucceeds(phoneAdminDb.collection("salon_vault").doc("owner_auth").get());
  await assertSucceeds(
    phoneAdminDb.collection("salon_settings").doc("default").update({
      salonName: "Sundar Royal Salon",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("First signed-in user can check missing salon_settings/default before seeding, and bootstrapped Gmail admin can read/seed vault", async () => {
  const firstDb = testEnv.authenticatedContext("first_google_uid").firestore();
  await assertSucceeds(firstDb.collection("salon_settings").doc("default").get());

  // Non-admin cannot read missing owner_auth vault
  await assertFails(firstDb.collection("salon_vault").doc("owner_auth").get());

  // Bootstrapped Gmail admin can check missing vault and create/read it even after another owner seeded settings
  const { ts } = await seedSalonOwner();
  const gmailAdminDb = testEnv.authenticatedContext("ashish_uid", {
    email: "Ashish.ashish331@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(gmailAdminDb.collection("salon_vault").doc("owner_auth").get());
  await assertSucceeds(
    gmailAdminDb.collection("salon_vault").doc("owner_auth").set({
      ownerId: OWNER_UID,
      ownerEmail: "ashish.ashish331@gmail.com",
      ownerPhone: "8824445666",
      ownerPassword: "Ashish@1489",
      ownerPin: "8456",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(gmailAdminDb.collection("salon_vault").doc("owner_auth").get());
});

test("Owner can manage membership plans & services and edit/mark expired member expiry dates", async () => {
  const { ownerDb, ts } = await seedSalonOwner();
  const clientDb = testEnv.authenticatedContext(CLIENT_UID).firestore();

  // Owner creates a membership plan and Hair Cut / Beard Cut services
  await assertSucceeds(
    ownerDb.collection("plans").doc("pln-hair").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      title: "Hair Cut",
      category: "Individual Service",
      durationMins: 30,
      priceLabel: "₹150 at Salon",
      description: "Precision haircut and styling",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Owner updates service item and deletes another
  await assertSucceeds(
    ownerDb.collection("plans").doc("pln-hair").update({
      priceLabel: "₹180 at Salon",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner assigns membership with expiry date & marks expired
  await assertSucceeds(
    ownerDb.collection("clients").doc("cli-member").set({
      ownerId: OWNER_UID,
      userId: CLIENT_UID,
      name: "Aarav Member",
      mobile: "9828012345",
      activePlanId: "pln-1",
      planExpiryDate: "2027-01-15",
      planExpired: false,
      totalVisits: 4,
      blocked: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-owner client cannot tamper with their own plan expiry date
  await assertFails(
    clientDb.collection("clients").doc("cli-member").update({
      planExpiryDate: "2099-12-31",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Owner marks member plan expired & deletes plan
  await assertSucceeds(
    ownerDb.collection("clients").doc("cli-member").update({
      planExpired: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertSucceeds(ownerDb.collection("plans").doc("pln-hair").delete());
});

test("Owner can change Seat and Stylist/Style allocation on staff and appointments", async () => {
  const { ownerDb, ts } = await seedSalonOwner();
  const clientDb = testEnv.authenticatedContext(CLIENT_UID).firestore();

  await assertSucceeds(
    ownerDb.collection("staff_stylists").doc("stf-alloc").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      userId: OWNER_UID,
      staffCode: "STF09",
      fullName: "Rajesh Kumawat",
      role: "Senior Stylist",
      specialty: "Hair Cut & Fade",
      seatId: "seat-1",
      available: true,
      leaveDates: [],
      blockedWindows: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Owner updates stylist seatId, role, and style/specialty
  await assertSucceeds(
    ownerDb.collection("staff_stylists").doc("stf-alloc").update({
      seatId: "seat-2",
      specialty: "Beard Cut & Royal Shave",
      role: "Barber",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    clientDb.collection("appointments").doc("apt-alloc").set({
      salonId: "sundar_hair_salon",
      ownerId: OWNER_UID,
      userId: CLIENT_UID,
      clientId: "cli-bob",
      clientName: "Bob Verma",
      clientMobile: "9828099999",
      stylistId: "stf-alloc",
      stylistName: "Rajesh Kumawat",
      seatNumber: "Seat 1",
      planId: "pln-3",
      serviceName: "Hair Cut",
      appointmentDate: "2026-12-10",
      timeSlot: "10:00",
      status: "booked",
      bookingFee: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Owner updates appointment seatNumber, stylist, and serviceName/planId
  await assertSucceeds(
    ownerDb.collection("appointments").doc("apt-alloc").update({
      seatNumber: "Seat 3",
      stylistId: "stf-2",
      stylistName: "Vikram Rathore",
      planId: "pln-4",
      serviceName: "Beard Cut",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
