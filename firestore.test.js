const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_001";
const BOB_UID = "bob_user_002";
const ADMIN_UID = "admin_user_001";
const ADMIN_EMAIL = "medhealth0909@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("medicines").where("status", "==", "published").get());
  await assertFails(unauth.collection("blogs").where("status", "==", "published").get());
  await assertFails(unauth.collection("categories").where("status", "==", "published").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
});

test("User profile enforces PII isolation, prevents role self-escalation, and allows language updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const created = pastDate(10000);
  // Cannot self-assign admin role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      language: "en",
      role: "admin",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid create with role='user'
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      language: "en",
      role: "user",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot read Alice's profile (PII)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  // Non-admin cannot list users
  await assertFails(aliceDb.collection("users").get());

  // Alice can switch language to Hindi
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "hi",
      updatedAt: pastDate(1000),
    })
  );

  // Alice cannot escalate her own role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(1000),
    })
  );

  // Alice cannot inject a ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastDate(1000),
    })
  );
});

test("User bookmarks are strictly isolated to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("blog_1").set({
      blogId: "blog_1",
      titleEn: "Understanding Body Fat",
      titleHi: "शरीर की चर्बी को समझें",
      categoryEn: "Fat Loss Education",
      categoryHi: "फैट लॉस शिक्षा",
      imageKey: "metabolism",
      readTimeMinutes: 5,
      createdAt: pastDate(2000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("blog_1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("blog_1").delete());
});

test("Email spoofing test: unverified admin email is denied admin writes", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofDb.collection("medicines").doc("med_1").set({
      nameEn: "Paracetamol",
      nameHi: "पैरासिटामोल",
      categoryId: "cat_pain",
      categoryEn: "Pain & Fever",
      categoryHi: "दर्द और बुखार",
      usesEn: "General relief.",
      usesHi: "सामान्य राहत।",
      sideEffectsEn: "Rarely mild nausea.",
      sideEffectsHi: "कभी-कभी हल्की मतली।",
      precautionsEn: "Consult a doctor.",
      precautionsHi: "डॉक्टर से सलाह लें।",
      safeUseEn: "Follow label advice.",
      safeUseHi: "लेबल निर्देश मानें।",
      status: "published",
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    })
  );
});

test("Verified bootstrap admin can manage medicines, blogs, categories, and list users", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const ts = pastDate(5000);
  // Admin creates category
  await assertSucceeds(
    adminDb.collection("categories").doc("cat_metabolism").set({
      nameEn: "Metabolism",
      nameHi: "चयापचय",
      scope: "blog",
      iconKey: "bolt",
      displayOrder: 5,
      status: "published",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin creates published blog & draft blog
  const blogPayload = {
    titleEn: "Understanding Metabolism",
    titleHi: "मेटाबॉलिज्म को समझें",
    summaryEn: "Evidence-based look at daily energy expenditure.",
    summaryHi: "दैनिक ऊर्जा व्यय पर विज्ञान-आधारित जानकारी।",
    contentEn: "Metabolism encompasses all chemical processes that sustain life and energy balance.",
    contentHi: "मेटाबॉलिज्म वे सभी रासायनिक प्रक्रियाएं हैं जो जीवन और ऊर्जा संतुलन बनाए रखती हैं।",
    categoryId: "cat_metabolism",
    categoryEn: "Metabolism",
    categoryHi: "चयापचय",
    authorName: "MedHealth Clinical Team",
    imageKey: "metabolism",
    readTimeMinutes: 6,
    featured: true,
    status: "published",
    createdAt: ts,
    updatedAt: ts,
  };
  await assertSucceeds(adminDb.collection("blogs").doc("blog_meta").set(blogPayload));
  await assertSucceeds(adminDb.collection("blogs").doc("blog_draft").set({ ...blogPayload, status: "draft" }));

  // Normal user can query published blogs, CANNOT query all blogs or read draft
  await assertSucceeds(aliceDb.collection("blogs").where("status", "==", "published").get());
  await assertFails(aliceDb.collection("blogs").get());
  await assertFails(aliceDb.collection("blogs").doc("blog_draft").get());
  // Normal user CANNOT delete or create blogs
  await assertFails(aliceDb.collection("blogs").doc("blog_meta").delete());

  // Admin can list all blogs (including draft) and list users
  await assertSucceeds(adminDb.collection("blogs").get());
  await assertSucceeds(adminDb.collection("users").get());

  // Admin can update blog without changing createdAt
  await assertSucceeds(
    adminDb.collection("blogs").doc("blog_meta").update({
      titleEn: "Understanding Human Metabolism",
      updatedAt: pastDate(1000),
    })
  );
  // Reject future timestamp
  await assertFails(
    adminDb.collection("blogs").doc("blog_meta").update({
      titleEn: "Future Time Attack",
      updatedAt: new Date(Date.now() + 120000),
    })
  );
  // Reject extra @DocumentId 'id' field on create
  await assertFails(
    adminDb.collection("blogs").doc("blog_bad_id").set({
      id: "blog_bad_id",
      ...blogPayload,
    })
  );
});

test("Medicine rules enforce admin-only writes and published-only user reads", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    adminDb.collection("medicines").doc("med_paracetamol").set({
      nameEn: "Paracetamol",
      nameHi: "पैरासिटामोल",
      categoryId: "cat_pain",
      categoryEn: "Pain & Fever",
      categoryHi: "दर्द और बुखार",
      usesEn: "Commonly used for mild to moderate discomfort and fever.",
      usesHi: "हल्के से मध्यम दर्द और बुखार के लिए सामान्य जानकारी।",
      sideEffectsEn: "Generally well tolerated; rare stomach upset.",
      sideEffectsHi: "आमतौर पर सुरक्षित; कभी-कभी पेट में हल्की असुविधा।",
      precautionsEn: "Consult a qualified doctor or pharmacist.",
      precautionsHi: "योग्य डॉक्टर या फार्मासिस्ट से सलाह लें।",
      safeUseEn: "Always follow medical advice and avoid duplicate products.",
      safeUseHi: "हमेशा चिकित्सकीय सलाह मानें और एक जैसी दवाओं के दोहरे उपयोग से बचें।",
      status: "published",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("medicines").where("status", "==", "published").get());
  await assertFails(aliceDb.collection("medicines").get());
  await assertFails(aliceDb.collection("medicines").doc("med_paracetamol").delete());
  await assertSucceeds(adminDb.collection("medicines").doc("med_paracetamol").delete());
});
