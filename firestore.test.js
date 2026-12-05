const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_study_dir";
const BOB_UID = "bob_other_lab";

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

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

function validStudyPayload(overrides = {}) {
  const ts = pastDate(5000);
  return {
    studyCode: "GLP-TOX-2026-001",
    title: "SD大鼠28天重复给药毒性试验",
    studyType: "TOX",
    species: "SD大鼠",
    strain: "SPF级 Sprague-Dawley",
    glpStatus: "GLP",
    studyDirector: "Dr. Alice Chen",
    status: "IN_LIFE",
    startDate: "2026-11-01",
    durationDays: 28,
    doseGroupLabels: [
      "G1: 溶媒对照组 (0 mg/kg)",
      "G2: 低剂量组 (10 mg/kg)",
      "G3: 中剂量组 (30 mg/kg)",
      "G4: 高剂量组 (100 mg/kg)",
    ],
    qaSigned: false,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validAnimalPayload(studyId = "study_1", overrides = {}) {
  const ts = pastDate(4000);
  return {
    studyId,
    studyCode: "GLP-TOX-2026-001",
    animalCode: "1001M",
    species: "SD大鼠",
    strain: "SPF级 Sprague-Dawley",
    sex: "M",
    birthDate: "2026-08-25",
    groupCode: "G1",
    groupLabel: "G1: 溶媒对照组 (0 mg/kg)",
    doseLevelMgKg: 0,
    cageId: "RACK-A-01",
    rfidTag: "RFID-9001",
    baselineWeightG: 215.4,
    latestWeightG: 215.4,
    status: "ACTIVE",
    source: "维通利华 Charles River",
    healthStatus: "HEALTHY",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validInLifePayload(studyId = "study_1", animalId = "animal_1", overrides = {}) {
  const ts = pastDate(3000);
  return {
    studyId,
    studyCode: "GLP-TOX-2026-001",
    animalId,
    animalCode: "1001M",
    groupCode: "G1",
    recordType: "BODY_WEIGHT",
    studyDay: 7,
    bodyWeightG: 232.8,
    bodyTempC: 37.5,
    foodGivenG: 35.0,
    foodRemainingG: 18.5,
    obsCategory: "",
    obsFinding: "",
    obsSeverity: "NONE",
    doseTargetMgKg: 0,
    doseVolumeMl: 0,
    doseRoute: "",
    testArticleLot: "",
    notes: "动物状态正常",
    operatorName: "Dr. Alice Chen",
    qaSigned: false,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validClinPathPayload(studyId = "study_1", animalId = "animal_1", overrides = {}) {
  const ts = pastDate(3000);
  return {
    studyId,
    studyCode: "GLP-TOX-2026-001",
    animalId,
    animalCode: "1001M",
    sampleCode: "CP-2026-001",
    matrix: "Whole Blood EDTA",
    panel: "HEMATOLOGY",
    studyDay: 14,
    status: "VERIFIED",
    wbc: 8.4,
    rbc: 7.9,
    hgb: 152.0,
    plt: 920.0,
    alt: 38.0,
    ast: 92.0,
    bun: 6.1,
    crea: 42.0,
    abnormalFlags: "",
    notes: "血常规结果在历史对照范围内",
    qaSigned: false,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validTestArticlePayload(overrides = {}) {
  const ts = pastDate(3000);
  return {
    compoundCode: "PC-2026-A",
    name: "候选小分子化合物 PC-2026-A",
    lotNumber: "LOT-20261015",
    purityPct: 99.4,
    storageCondition: "2-8°C 避光",
    balanceQty: 450.0,
    unit: "g",
    expiryDate: "2028-10-14",
    coaStatus: "APPROVED",
    notes: "GMP临床前批件",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validAuditLogPayload(uid = ALICE_UID, overrides = {}) {
  return {
    category: "STUDY",
    action: "CREATE",
    entityType: "Study",
    entityId: "study_1",
    entityLabel: "GLP-TOX-2026-001",
    summary: "创建 GLP 毒理学专题 GLP-TOX-2026-001",
    reason: "专题立项与方案录入",
    operatorName: "Dr. Alice Chen",
    operatorUid: uid,
    signatureMeaning: "",
    createdAt: pastDate(1000),
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write any LIMS collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection(`users/${ALICE_UID}/studies`).get());
  await assertFails(
    unauth.collection(`users/${ALICE_UID}/studies`).doc("study_1").set(validStudyPayload())
  );
  await assertFails(unauth.collection(`users/${ALICE_UID}/auditLogs`).get());
});

test("Cross-user isolation: Bob cannot read or write Alice's studies, animals, or logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_1").set(validStudyPayload())
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/studies`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/studies`).doc("study_1").get());
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/studies`).doc("study_1").update({
      title: "Hijacked",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    bobDb.collection(`users/${ALICE_UID}/auditLogs`).doc("log_1").set(validAuditLogPayload(BOB_UID))
  );
});

test("LabProfile: owner create/update works; tampering userId or createdAt fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);
  const ts = pastDate(5000);
  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      displayName: "Dr. Alice Chen",
      email: "alice@preclin.org",
      roleTitle: "专题负责人 (Study Director)",
      department: "非临床毒理研究部",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    profileRef.update({
      roleTitle: "QA 质量保证负责人",
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(
    profileRef.update({
      userId: BOB_UID,
      updatedAt: pastDate(500),
    })
  );
});

test("Study lifecycle: create, status update, E-Sign, and terminal LOCKED state enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const studyRef = aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_1");

  await assertSucceeds(studyRef.set(validStudyPayload()));

  // Ghost field & @DocumentId 'id' rejected
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_2").set({
      ...validStudyPayload(),
      id: "study_2",
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_future").set(
      validStudyPayload({ createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Transition to LOCKED via E-Sign
  await assertSucceeds(
    studyRef.update({
      qaSigned: true,
      status: "LOCKED",
      updatedAt: pastDate(1000),
    })
  );

  // Once LOCKED, further updates must fail
  await assertFails(
    studyRef.update({
      title: "Tampered After Lock",
      updatedAt: pastDate(500),
    })
  );
});

test("Relational integrity & E-Sign lock for Animals, InLifeRecords, and ClinPathSamples", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Orphaned animal (study does not exist) must fail
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/animals`)
      .doc("animal_orphan")
      .set(validAnimalPayload("missing_study"))
  );

  // Create study & animal
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_1").set(validStudyPayload())
  );
  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/animals`)
      .doc("animal_1")
      .set(validAnimalPayload("study_1"))
  );

  // Create InLifeRecord & update animal latestWeightG
  const recRef = aliceDb.collection(`users/${ALICE_UID}/inLifeRecords`).doc("rec_1");
  await assertSucceeds(recRef.set(validInLifePayload("study_1", "animal_1")));
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/animals`).doc("animal_1").update({
      latestWeightG: 232.8,
      updatedAt: pastDate(1000),
    })
  );

  // Sign off InLifeRecord -> locks record against further mutation or deletion
  await assertSucceeds(
    recRef.update({
      qaSigned: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    recRef.update({
      bodyWeightG: 999.0,
      updatedAt: pastDate(100),
    })
  );
  await assertFails(recRef.delete());

  // ClinPath sample create & verify
  const sampleRef = aliceDb.collection(`users/${ALICE_UID}/clinPathSamples`).doc("sample_1");
  await assertSucceeds(sampleRef.set(validClinPathPayload("study_1", "animal_1")));
  await assertSucceeds(
    sampleRef.update({
      qaSigned: true,
      status: "VERIFIED",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    sampleRef.update({
      alt: 120.0,
      updatedAt: pastDate(100),
    })
  );
});

test("TestArticles dispense & AuditLogs immutability (21 CFR Part 11)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  const taRef = aliceDb.collection(`users/${ALICE_UID}/testArticles`).doc("ta_1");
  await assertSucceeds(taRef.set(validTestArticlePayload()));
  await assertSucceeds(
    taRef.update({
      balanceQty: 425.5,
      notes: "专题 GLP-TOX-2026-001 领用 24.5 g",
      updatedAt: pastDate(500),
    })
  );

  const logRef = aliceDb.collection(`users/${ALICE_UID}/auditLogs`).doc("log_1");
  await assertSucceeds(logRef.set(validAuditLogPayload(ALICE_UID)));

  // Audit logs MUST NEVER be updated or deleted
  await assertFails(
    logRef.update({
      reason: "Altered reason",
    })
  );
  await assertFails(logRef.delete());
});

test("Animal entry form validation: species, strain, and birthDate enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_1").set(validStudyPayload())
  );

  // Missing birthDate must fail on create
  const missingDob = validAnimalPayload("study_1");
  delete missingDob.birthDate;
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/animals`).doc("animal_no_dob").set(missingDob)
  );

  // Empty species or strain must fail
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/animals`)
      .doc("animal_empty_species")
      .set(validAnimalPayload("study_1", { species: "" }))
  );
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/animals`)
      .doc("animal_empty_strain")
      .set(validAnimalPayload("study_1", { strain: "" }))
  );

  // Empty source or invalid healthStatus must fail
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/animals`)
      .doc("animal_empty_source")
      .set(validAnimalPayload("study_1", { source: "" }))
  );
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/animals`)
      .doc("animal_bad_health")
      .set(validAnimalPayload("study_1", { healthStatus: "UNKNOWN_STATUS" }))
  );

  // Valid entry with all fields succeeds and can update metadata including source & healthStatus
  const validRef = aliceDb.collection(`users/${ALICE_UID}/animals`).doc("animal_full");
  await assertSucceeds(
    validRef.set(
      validAnimalPayload("study_1", {
        animalCode: "2008F",
        species: "C57BL/6小鼠",
        strain: "SPF级 C57BL/6J",
        sex: "F",
        birthDate: "2026-09-10",
        source: "集萃药康 GemPharmatech",
        healthStatus: "OBSERVATION",
      })
    )
  );
  await assertSucceeds(
    validRef.update({
      strain: "SPF级 C57BL/6N",
      birthDate: "2026-09-12",
      source: "斯贝福 SPF Biotech",
      healthStatus: "HEALTHY",
      updatedAt: pastDate(200),
    })
  );
});

test("Vivarium 3D cage operations: intake to QUARANTINE, release to ACTIVE, FEEDING, and TEMPERATURE bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_1").set(validStudyPayload())
  );

  // Intake into quarantine cage
  const quarRef = aliceDb.collection(`users/${ALICE_UID}/animals`).doc("animal_quar");
  await assertSucceeds(
    quarRef.set(
      validAnimalPayload("study_1", {
        animalCode: "Q001M",
        cageId: "QUAR-01",
        status: "QUARANTINE",
      })
    )
  );

  // Record feeding & temperature
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/inLifeRecords`).doc("rec_feed").set(
      validInLifePayload("study_1", "animal_quar", {
        recordType: "FEEDING",
        bodyWeightG: 0,
        bodyTempC: 0,
        foodGivenG: 40.0,
        foodRemainingG: 12.0,
        notes: "补充标准鼠粮 40g 及无菌饮水",
      })
    )
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/inLifeRecords`).doc("rec_temp").set(
      validInLifePayload("study_1", "animal_quar", {
        recordType: "TEMPERATURE",
        bodyWeightG: 0,
        bodyTempC: 37.8,
        foodGivenG: 0,
        foodRemainingG: 0,
        notes: "红外耳温/直肠测温正常",
      })
    )
  );

  // Out-of-bounds temperature (> 50°C) must fail
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/inLifeRecords`).doc("rec_temp_bad").set(
      validInLifePayload("study_1", "animal_quar", {
        recordType: "TEMPERATURE",
        bodyTempC: 99.0,
      })
    )
  );

  // Quarantine release -> move from QUAR-01 to RACK-A-03 and set ACTIVE
  await assertSucceeds(
    quarRef.update({
      status: "ACTIVE",
      cageId: "RACK-A-03",
      updatedAt: pastDate(100),
    })
  );
});

test("ClinPath pre-ESign editing & AuditLog operatorId/beforeData/afterData enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_1").set(validStudyPayload())
  );
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/animals`).doc("animal_1").set(validAnimalPayload("study_1"))
  );

  // Create ClinPath sample (unsigned) -> edit matrix, panel, studyDay & lab values -> allowed before E-Sign
  const cpRef = aliceDb.collection(`users/${ALICE_UID}/clinPathSamples`).doc("cp_edit_1");
  await assertSucceeds(cpRef.set(validClinPathPayload("study_1", "animal_1", { status: "IN_ANALYSIS" })));
  await assertSucceeds(
    cpRef.update({
      panel: "BIOCHEMISTRY",
      matrix: "Serum",
      studyDay: 28,
      alt: 112.0,
      ast: 210.0,
      abnormalFlags: "ALT ↑ (H), AST ↑ (H)",
      notes: "复测生化指标",
      updatedAt: pastDate(500),
    })
  );

  // Verify & E-Sign -> subsequent lab edits must fail
  await assertSucceeds(
    cpRef.update({
      qaSigned: true,
      status: "VERIFIED",
      updatedAt: pastDate(300),
    })
  );
  await assertFails(
    cpRef.update({
      alt: 35.0,
      updatedAt: pastDate(100),
    })
  );

  // AuditLog with operatorId, beforeData, afterData succeeds when operatorId == ALICE_UID
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/auditLogs`).doc("log_diff_1").set(
      validAuditLogPayload(ALICE_UID, {
        category: "CLINPATH",
        action: "UPDATE",
        entityType: "ClinPathSample",
        entityId: "cp_edit_1",
        operatorId: ALICE_UID,
        beforeData: "Panel=HEMATOLOGY, Day=14, WBC=8.4",
        afterData: "Panel=BIOCHEMISTRY, Day=28, ALT=112.0, AST=210.0",
      })
    )
  );

  // Mismatched operatorId or oversized afterData (>600 chars) must fail
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/auditLogs`).doc("log_diff_bad_op").set(
      validAuditLogPayload(ALICE_UID, {
        operatorId: BOB_UID,
      })
    )
  );
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/auditLogs`).doc("log_diff_too_long").set(
      validAuditLogPayload(ALICE_UID, {
        operatorId: ALICE_UID,
        beforeData: "x",
        afterData: "a".repeat(605),
      })
    )
  );
});

test("GLP electronic signature credentials on LabProfile and signedAt server timestamps on submissions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const futureDate = (msOffset) => new Date(Date.now() + msOffset);

  // 1. LabProfile accepts eSignSalt + eSignPasswordHash updates and blocks oversized hashes
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);
  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      displayName: "Dr. Alice",
      email: "alice@lab.org",
      roleTitle: "Study Director",
      department: "Toxicology",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    profileRef.update({
      eSignSalt: "a1b2c3d4e5f60718293a4b5c6d7e8f90",
      eSignPasswordHash: "f".repeat(64),
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    profileRef.update({
      eSignPasswordHash: "f".repeat(200),
      updatedAt: pastDate(200),
    })
  );

  // 2. Experimental submissions (InLife & ClinPath) + AuditLog accept signedByUsername + signedAt
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_es").set(validStudyPayload())
  );
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/animals`).doc("animal_es").set(validAnimalPayload("study_es"))
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/inLifeRecords`).doc("rec_signed").set(
      validInLifePayload("study_es", "animal_es", {
        signedByUsername: "alice@lab.org",
        signatureMeaning: "实验数据录入与核对",
        signedAt: pastDate(500),
      })
    )
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/clinPathSamples`).doc("cp_signed").set(
      validClinPathPayload("study_es", "animal_es", {
        signedByUsername: "alice@lab.org",
        signatureMeaning: "实验数据录入与核对",
        signedAt: pastDate(400),
      })
    )
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/auditLogs`).doc("log_signed").set(
      validAuditLogPayload(ALICE_UID, {
        action: "E_SIGN",
        signedByUsername: "alice@lab.org",
        signatureMeaning: "实验数据录入与核对",
        signedAt: pastDate(300),
      })
    )
  );

  // 3. Future signedAt timestamps (> request.time) must be rejected
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/auditLogs`).doc("log_future_sign").set(
      validAuditLogPayload(ALICE_UID, {
        action: "E_SIGN",
        signedByUsername: "alice@lab.org",
        signatureMeaning: "实验数据录入与核对",
        signedAt: futureDate(600000),
      })
    )
  );
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/clinPathSamples`).doc("cp_future_sign").set(
      validClinPathPayload("study_es", "animal_es", {
        sampleCode: "CP-FUT-01",
        signedByUsername: "alice@lab.org",
        signatureMeaning: "实验数据录入与核对",
        signedAt: futureDate(600000),
      })
    )
  );
});

test("GLP Audit Trail & InLifeRecord pre-ESign amendments for weight, food consumption, and dosage", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/studies`).doc("study_il").set(validStudyPayload())
  );
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/animals`).doc("animal_il").set(validAnimalPayload("study_il"))
  );

  // 1. Un-signed BODY_WEIGHT amendment + E-Sign attestation metadata allowed
  const bwRef = aliceDb.collection(`users/${ALICE_UID}/inLifeRecords`).doc("bw_1");
  await assertSucceeds(bwRef.set(validInLifePayload("study_il", "animal_il")));
  await assertSucceeds(
    bwRef.update({
      bodyWeightG: 236.4,
      foodRemainingG: 16.5,
      notes: "复核称重校正",
      signedByUsername: "alice@lab.org",
      signatureMeaning: "数据复核确认",
      signedAt: pastDate(200),
      updatedAt: pastDate(100),
    })
  );

  // 2. Un-signed FEEDING food consumption amendment allowed
  const feedRef = aliceDb.collection(`users/${ALICE_UID}/inLifeRecords`).doc("feed_1");
  await assertSucceeds(
    feedRef.set(
      validInLifePayload("study_il", "animal_il", {
        recordType: "FEEDING",
        bodyWeightG: 0,
        foodGivenG: 45.0,
        foodRemainingG: 20.0,
      })
    )
  );
  await assertSucceeds(
    feedRef.update({
      foodGivenG: 48.0,
      foodRemainingG: 18.0,
      notes: "投喂量复核",
      updatedAt: pastDate(100),
    })
  );

  // 3. Un-signed DOSING amendment (doseTargetMgKg, doseVolumeMl, doseRoute, testArticleLot) allowed
  const doseRef = aliceDb.collection(`users/${ALICE_UID}/inLifeRecords`).doc("dose_1");
  await assertSucceeds(
    doseRef.set(
      validInLifePayload("study_il", "animal_il", {
        recordType: "DOSING",
        bodyWeightG: 0,
        foodGivenG: 0,
        foodRemainingG: 0,
        doseTargetMgKg: 15.0,
        doseVolumeMl: 1.5,
        doseRoute: "PO",
        testArticleLot: "LOT-20261015",
      })
    )
  );
  await assertSucceeds(
    doseRef.update({
      doseTargetMgKg: 20.0,
      doseVolumeMl: 2.0,
      doseRoute: "IV",
      testArticleLot: "LOT-20261020",
      updatedAt: pastDate(100),
    })
  );

  // 4. Changing recordType or editing after QA sign-off must fail
  await assertFails(
    doseRef.update({
      recordType: "BODY_WEIGHT",
      updatedAt: pastDate(50),
    })
  );
  await assertSucceeds(
    doseRef.update({
      qaSigned: true,
      signedByUsername: "alice@lab.org",
      signatureMeaning: "QA锁定",
      signedAt: pastDate(40),
      updatedAt: pastDate(40),
    })
  );
  await assertFails(
    doseRef.update({
      doseVolumeMl: 9.9,
      updatedAt: pastDate(10),
    })
  );
});

test("Multi-tenant Organizations, Invites, Built-in Roles & Cross-Tenant Isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  // 1. Alice atomically creates Organization + Owner Member + Invite Code + User Membership
  const orgId = "org_bio_001";
  const inviteCode = "BIO-JOIN01";
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("organizations").doc(orgId), {
    orgCode: "BIOPHA",
    name: "BioPharms GLP Center",
    planTier: "PRO_GLP",
    ownerUid: ALICE_UID,
    ownerName: "Dr. Alice Chen",
    inviteCode,
    status: "ACTIVE",
    memberCount: 1,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection(`organizations/${orgId}/members`).doc(ALICE_UID), {
    orgId,
    orgName: "BioPharms GLP Center",
    userId: ALICE_UID,
    displayName: "Dr. Alice Chen",
    email: "alice@biopharms.com",
    role: "ORG_OWNER",
    department: "Toxicology",
    status: "ACTIVE",
    invitedByUid: ALICE_UID,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection("orgInvites").doc(inviteCode), {
    inviteCode,
    orgId,
    orgName: "BioPharms GLP Center",
    orgCode: "BIOPHA",
    planTier: "PRO_GLP",
    defaultRole: "RESEARCHER",
    createdByUid: ALICE_UID,
    active: true,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection(`users/${ALICE_UID}/orgMemberships`).doc(orgId), {
    orgId,
    orgCode: "BIOPHA",
    orgName: "BioPharms GLP Center",
    planTier: "PRO_GLP",
    role: "ORG_OWNER",
    status: "ACTIVE",
    inviteCode,
    joinedAt: ts,
    updatedAt: ts,
  });
  await assertSucceeds(batch.commit());

  // 2. Non-member Bob cannot list /organizations or read Alice's organization before joining
  await assertFails(bobDb.collection("organizations").get());
  await assertFails(bobDb.collection("organizations").doc(orgId).get());
  await assertFails(bobDb.collection(`organizations/${orgId}/members`).get());

  // 3. Bob looks up exact invite code and cannot escalate himself to ORG_OWNER while joining
  await assertSucceeds(bobDb.collection("orgInvites").doc(inviteCode).get());
  await assertFails(bobDb.collection("orgInvites").get());

  await assertFails(
    bobDb.collection(`organizations/${orgId}/members`).doc(BOB_UID).set({
      orgId,
      orgName: "BioPharms GLP Center",
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@biopharms.com",
      role: "ORG_OWNER",
      department: "In-Life",
      status: "ACTIVE",
      invitedByUid: ALICE_UID,
      inviteCode,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 4. Bob joins cleanly with invite's defaultRole RESEARCHER and increments memberCount
  const joinBatch = bobDb.batch();
  joinBatch.set(bobDb.collection(`organizations/${orgId}/members`).doc(BOB_UID), {
    orgId,
    orgName: "BioPharms GLP Center",
    userId: BOB_UID,
    displayName: "Bob",
    email: "bob@biopharms.com",
    role: "RESEARCHER",
    department: "In-Life",
    status: "ACTIVE",
    invitedByUid: ALICE_UID,
    inviteCode,
    createdAt: ts,
    updatedAt: ts,
  });
  joinBatch.update(bobDb.collection("organizations").doc(orgId), {
    memberCount: 2,
    updatedAt: pastDate(100),
  });
  await assertSucceeds(joinBatch.commit());

  // 5. Bob (RESEARCHER) cannot promote himself to ORG_OWNER; Alice (ORG_OWNER) can update Bob to QA_AUDITOR
  await assertFails(
    bobDb.collection(`organizations/${orgId}/members`).doc(BOB_UID).update({
      role: "ORG_OWNER",
      updatedAt: pastDate(50),
    })
  );
  await assertSucceeds(
    aliceDb.collection(`organizations/${orgId}/members`).doc(BOB_UID).update({
      role: "QA_AUDITOR",
      updatedAt: pastDate(50),
    })
  );
});



