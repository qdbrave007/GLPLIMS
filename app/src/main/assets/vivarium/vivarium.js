import * as THREE from 'three';
import { OrbitControls } from 'three/addons/controls/OrbitControls.js';
import { RoomEnvironment } from 'three/addons/environments/RoomEnvironment.js';

const rootEl = document.getElementById('vivarium-root');
const fallbackEl = document.getElementById('webgl-fallback');

// Pre-allocated scratch objects for 60fps zero-GC loop
const _scratchV1 = new THREE.Vector3();
const _scratchV2 = new THREE.Vector3();
const _pointerNdc = new THREE.Vector2();

const RACK_SPECS = [
  { key: 'RACK-A', labelZh: 'RACK-A · G1 对照组', labelEn: 'RACK-A · G1 Control', pos: [-4.6, 0, -2.5], rotY: 0.16, accent: 0x0ea5e9, isQuar: false },
  { key: 'RACK-B', labelZh: 'RACK-B · G2 低剂量', labelEn: 'RACK-B · G2 Low Dose', pos: [-1.55, 0, -2.9], rotY: 0.05, accent: 0x10b981, isQuar: false },
  { key: 'RACK-C', labelZh: 'RACK-C · G3 中剂量', labelEn: 'RACK-C · G3 Mid Dose', pos: [1.55, 0, -2.9], rotY: -0.05, accent: 0xf59e0b, isQuar: false },
  { key: 'RACK-D', labelZh: 'RACK-D · G4 高剂量', labelEn: 'RACK-D · G4 High Dose', pos: [4.6, 0, -2.5], rotY: -0.16, accent: 0xef4444, isQuar: false },
  { key: 'QUAR', labelZh: 'QUAR · 隔离检疫架', labelEn: 'QUAR · Quarantine', pos: [4.4, 0, 2.3], rotY: -Math.PI * 0.65, accent: 0xf97316, isQuar: true },
];

const SLOTS_PER_RACK = 6; // 2 cols x 3 tiers (01..06)
const OVERVIEW_CAM = new THREE.Vector3(0, 4.9, 8.8);
const OVERVIEW_TARGET = new THREE.Vector3(0, 1.35, -1.0);

let renderer, scene, camera, controls, dirLight, hemiLight;
let roomFloorMat, wallMat;
let isDarkTheme = true;
let isEnglish = false;
let selectedCageId = null;

// Dynamic registries
const cageUnits = new Map(); // cageId -> { group, hitMesh, tubMat, cardTex, cardCtx, cardCanvas, animalGroup, bodyMat, earMat, pelletMesh, statusRingMat, pulseTime, pulseColor, rackKey, worldPos, worldNormal, animalData }
const rackHeaders = new Map(); // rackKey -> { ctx, canvas, tex, spec }
const hitMeshes = [];
const activePulses = []; // { cageId, startTime, color }

// Smooth damped camera transition target
const camGoalPos = OVERVIEW_CAM.clone();
const camGoalTarget = OVERVIEW_TARGET.clone();
let isCameraAutoTween = false;

function isSoftwareWebGL(gl) {
  try {
    const ext = gl.getExtension('WEBGL_debug_renderer_info');
    const rendererStr = ext ? String(gl.getParameter(ext.UNMASKED_RENDERER_WEBGL) || '') : String(gl.getParameter(gl.RENDERER) || '');
    const lower = rendererStr.toLowerCase();
    return lower.includes('swiftshader') || lower.includes('llvmpipe') || lower.includes('software') || lower.includes('emulator');
  } catch (e) {
    return false;
  }
}

function initScene() {
  try {
    renderer = new THREE.WebGLRenderer({
      antialias: false,
      powerPreference: 'default',
      alpha: false,
      preserveDrawingBuffer: false,
    });
  } catch (e) {
    if (fallbackEl) fallbackEl.style.display = 'flex';
    if (window.AndroidBridge && window.AndroidBridge.onRendererFallback) {
      window.AndroidBridge.onRendererFallback();
    }
    return;
  }

  const gl = renderer.getContext();
  const softwareGl = isSoftwareWebGL(gl);
  renderer.setPixelRatio(softwareGl ? 1 : Math.min(window.devicePixelRatio || 1, 1.5));
  renderer.setSize(window.innerWidth, window.innerHeight);
  renderer.toneMapping = THREE.ACESFilmicToneMapping;
  renderer.toneMappingExposure = 1.08;
  renderer.shadowMap.enabled = !softwareGl;
  if (!softwareGl) {
    renderer.shadowMap.type = THREE.PCFShadowMap;
  }
  rootEl.appendChild(renderer.domElement);

  renderer.domElement.addEventListener('webglcontextlost', (ev) => {
    ev.preventDefault();
    if (fallbackEl) fallbackEl.style.display = 'flex';
    if (window.AndroidBridge && window.AndroidBridge.onRendererFallback) {
      window.AndroidBridge.onRendererFallback();
    }
  }, false);

  scene = new THREE.Scene();
  scene.background = new THREE.Color(0x0c1524);
  scene.fog = new THREE.FogExp2(0x0c1524, 0.032);

  if (!softwareGl) {
    try {
      const pmrem = new THREE.PMREMGenerator(renderer);
      scene.environment = pmrem.fromScene(new RoomEnvironment(), 0.04).texture;
      pmrem.dispose();
    } catch (e) {
      // Fallback safely to studio directional + hemisphere lights
    }
  }

  camera = new THREE.PerspectiveCamera(44, window.innerWidth / window.innerHeight, 0.1, 60);
  camera.position.copy(OVERVIEW_CAM);

  controls = new OrbitControls(camera, renderer.domElement);
  controls.target.copy(OVERVIEW_TARGET);
  controls.enableDamping = true;
  controls.dampingFactor = 0.08;
  controls.minDistance = 1.6;
  controls.maxDistance = 15.5;
  controls.maxPolarAngle = Math.PI * 0.48;
  controls.minPolarAngle = 0.22;
  controls.update();

  controls.addEventListener('start', () => {
    isCameraAutoTween = false;
  });

  // Studio PBR cleanroom lighting (enriched ambient for zero-PMREM fallback compatibility)
  hemiLight = new THREE.HemisphereLight(0xe0f2fe, 0x334155, softwareGl ? 1.18 : 0.85);
  scene.add(hemiLight);

  dirLight = new THREE.DirectionalLight(0xfff7ed, 1.75);
  dirLight.position.set(4.5, 9.5, 6.0);
  if (!softwareGl) {
    dirLight.castShadow = true;
    dirLight.shadow.mapSize.set(512, 512);
    dirLight.shadow.camera.near = 1.0;
    dirLight.shadow.camera.far = 26.0;
    dirLight.shadow.camera.left = -8.5;
    dirLight.shadow.camera.right = 8.5;
    dirLight.shadow.camera.top = 7.5;
    dirLight.shadow.camera.bottom = -7.5;
    dirLight.shadow.bias = -0.0008;
  }
  scene.add(dirLight);

  const fillLight = new THREE.DirectionalLight(0x38bdf8, 0.52);
  fillLight.position.set(-6, 5, -4);
  scene.add(fillLight);

  buildRoomArchitecture();
  buildMobileWorkstationCart();
  buildAllRacks();
  bindPointerEvents();

  window.addEventListener('resize', onResize);
  if (window.AndroidBridge && window.AndroidBridge.onSceneReady) {
    window.AndroidBridge.onSceneReady();
  }
  animate();
}

function createFloorTextures() {
  const c = document.createElement('canvas');
  c.width = 512;
  c.height = 512;
  const ctx = c.getContext('2d');
  ctx.fillStyle = '#1e293b';
  ctx.fillRect(0, 0, 512, 512);
  ctx.strokeStyle = '#334155';
  ctx.lineWidth = 4;
  for (let i = 0; i <= 512; i += 128) {
    ctx.beginPath(); ctx.moveTo(i, 0); ctx.lineTo(i, 512); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(0, i); ctx.lineTo(512, i); ctx.stroke();
  }
  // Micro epoxy speckles
  for (let i = 0; i < 650; i++) {
    const x = (i * 73) % 512;
    const y = (i * 137) % 512;
    ctx.fillStyle = i % 2 === 0 ? 'rgba(148,163,184,0.09)' : 'rgba(15,23,42,0.12)';
    ctx.fillRect(x, y, 2, 2);
  }
  const tex = new THREE.CanvasTexture(c);
  tex.wrapS = THREE.RepeatWrapping;
  tex.wrapT = THREE.RepeatWrapping;
  tex.repeat.set(9, 9);
  tex.colorSpace = THREE.SRGBColorSpace;
  return tex;
}

function createBeddingTexture() {
  const c = document.createElement('canvas');
  c.width = 128;
  c.height = 128;
  const ctx = c.getContext('2d');
  ctx.fillStyle = '#d6be8e';
  ctx.fillRect(0, 0, 128, 128);
  for (let i = 0; i < 320; i++) {
    const x = (i * 41) % 128;
    const y = (i * 89) % 128;
    ctx.fillStyle = i % 3 === 0 ? '#c3a46d' : '#e5d4ae';
    ctx.fillRect(x, y, 4, 3);
  }
  const tex = new THREE.CanvasTexture(c);
  tex.colorSpace = THREE.SRGBColorSpace;
  return tex;
}

function buildRoomArchitecture() {
  const floorTex = createFloorTextures();
  roomFloorMat = new THREE.MeshStandardMaterial({
    map: floorTex,
    roughness: 0.42,
    metalness: 0.08,
  });
  const floor = new THREE.Mesh(new THREE.PlaneGeometry(22, 18), roomFloorMat);
  floor.rotation.x = -Math.PI / 2;
  floor.receiveShadow = true;
  scene.add(floor);

  // Cleanroom back wall & side panel
  wallMat = new THREE.MeshStandardMaterial({ color: 0x162235, roughness: 0.72, metalness: 0.06 });
  const backWall = new THREE.Mesh(new THREE.BoxGeometry(20, 4.8, 0.2), wallMat);
  backWall.position.set(0, 2.4, -5.2);
  backWall.receiveShadow = true;
  scene.add(backWall);

  // Cleanroom observation window frame
  const frameMat = new THREE.MeshStandardMaterial({ color: 0x64748b, roughness: 0.3, metalness: 0.8 });
  const winFrame = new THREE.Mesh(new THREE.BoxGeometry(6.8, 1.5, 0.26), frameMat);
  winFrame.position.set(0, 2.6, -5.18);
  scene.add(winFrame);

  const winGlass = new THREE.Mesh(
    new THREE.PlaneGeometry(6.5, 1.24),
    new THREE.MeshPhysicalMaterial({ color: 0x38bdf8, transparent: true, opacity: 0.22, roughness: 0.08, metalness: 0.1 })
  );
  winGlass.position.set(0, 2.6, -5.03);
  scene.add(winGlass);

  // Quarantine zone floor marking (amber hazard perimeter)
  const quarZoneMat = new THREE.MeshStandardMaterial({ color: 0xf97316, roughness: 0.5, emissive: 0x9a3412, emissiveIntensity: 0.25 });
  const qBorderF = new THREE.Mesh(new THREE.BoxGeometry(2.6, 0.015, 0.08), quarZoneMat);
  qBorderF.position.set(4.4, 0.008, 3.15);
  scene.add(qBorderF);
  const qBorderL = new THREE.Mesh(new THREE.BoxGeometry(0.08, 0.015, 1.9), quarZoneMat);
  qBorderL.position.set(3.14, 0.008, 2.24);
  scene.add(qBorderL);

  // Environmental ceiling HEPA vents
  const hepaMat = new THREE.MeshStandardMaterial({ color: 0x94a3b8, roughness: 0.35, metalness: 0.75 });
  for (let x = -4; x <= 4; x += 4) {
    const diffuser = new THREE.Mesh(new THREE.BoxGeometry(1.8, 0.12, 1.1), hepaMat);
    diffuser.position.set(x, 4.4, -1.5);
    scene.add(diffuser);
  }
}

function buildMobileWorkstationCart() {
  // Composite 7-part stainless steel cage-side weighing & dosing trolley
  const cart = new THREE.Group();
  cart.position.set(-3.9, 0, 2.1);
  cart.rotation.y = 0.42;

  const steelMat = new THREE.MeshStandardMaterial({ color: 0xcbd5e1, roughness: 0.25, metalness: 0.85 });
  const darkMat = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.55, metalness: 0.2 });
  const cyanScreenMat = new THREE.MeshStandardMaterial({ color: 0x06b6d4, emissive: 0x0891b2, emissiveIntensity: 0.6, roughness: 0.2 });

  // 4 legs + lower & upper trays
  const legGeo = new THREE.CylinderGeometry(0.024, 0.024, 0.82, 12);
  [[-0.36, -0.22], [0.36, -0.22], [-0.36, 0.22], [0.36, 0.22]].forEach(([lx, lz]) => {
    const leg = new THREE.Mesh(legGeo, steelMat);
    leg.position.set(lx, 0.43, lz);
    leg.castShadow = true;
    cart.add(leg);
    const wheel = new THREE.Mesh(new THREE.CylinderGeometry(0.042, 0.042, 0.03, 12), darkMat);
    wheel.rotation.z = Math.PI / 2;
    wheel.position.set(lx, 0.042, lz);
    cart.add(wheel);
  });

  const lowerTray = new THREE.Mesh(new THREE.BoxGeometry(0.82, 0.04, 0.52), steelMat);
  lowerTray.position.y = 0.26;
  lowerTray.castShadow = true;
  cart.add(lowerTray);

  const topTray = new THREE.Mesh(new THREE.BoxGeometry(0.84, 0.045, 0.54), steelMat);
  topTray.position.y = 0.84;
  topTray.castShadow = true;
  cart.add(topTray);

  // Electronic precision balance on top tray
  const scaleBase = new THREE.Mesh(new THREE.BoxGeometry(0.28, 0.055, 0.30), darkMat);
  scaleBase.position.set(-0.18, 0.89, 0.02);
  cart.add(scaleBase);
  const scalePan = new THREE.Mesh(new THREE.CylinderGeometry(0.095, 0.095, 0.015, 20), steelMat);
  scalePan.position.set(-0.18, 0.925, 0.02);
  cart.add(scalePan);

  // Dosing syringe caddy & LIMS tablet screen
  const tabletStand = new THREE.Mesh(new THREE.BoxGeometry(0.26, 0.18, 0.02), darkMat);
  tabletStand.position.set(0.20, 0.96, -0.08);
  tabletStand.rotation.x = -0.35;
  cart.add(tabletStand);
  const tabletScreen = new THREE.Mesh(new THREE.PlaneGeometry(0.23, 0.15), cyanScreenMat);
  tabletScreen.position.set(0.20, 0.965, -0.068);
  tabletScreen.rotation.x = -0.35;
  cart.add(tabletScreen);

  scene.add(cart);
}

function drawRackHeader(spec) {
  const rec = rackHeaders.get(spec.key);
  if (!rec) return;
  const { ctx, canvas, tex } = rec;
  ctx.fillStyle = '#0f172a';
  ctx.fillRect(0, 0, canvas.width, canvas.height);
  const hex = '#' + spec.accent.toString(16).padStart(6, '0');
  ctx.fillStyle = hex;
  ctx.fillRect(0, 0, 18, canvas.height);
  ctx.fillStyle = '#f8fafc';
  ctx.font = 'bold 34px sans-serif';
  ctx.textAlign = 'left';
  ctx.textBaseline = 'middle';
  ctx.fillText(isEnglish ? spec.labelEn : spec.labelZh, 36, canvas.height / 2);
  tex.needsUpdate = true;
}

function buildAllRacks() {
  const beddingTex = createBeddingTexture();
  const steelMat = new THREE.MeshStandardMaterial({ color: 0xb0bec5, roughness: 0.28, metalness: 0.85 });
  const darkTrimMat = new THREE.MeshStandardMaterial({ color: 0x334155, roughness: 0.55, metalness: 0.35 });
  const wheelMat = new THREE.MeshStandardMaterial({ color: 0x0f172a, roughness: 0.88, metalness: 0.05 });
  const lidMat = new THREE.MeshStandardMaterial({ color: 0xe2e8f0, roughness: 0.45, metalness: 0.15 });
  const filterMat = new THREE.MeshStandardMaterial({ color: 0x38bdf8, roughness: 0.6, metalness: 0.1 });
  const beddingMat = new THREE.MeshStandardMaterial({ map: beddingTex, roughness: 0.92, metalness: 0.0 });
  const hopperMat = new THREE.MeshStandardMaterial({ color: 0xcbd5e1, roughness: 0.25, metalness: 0.88 });
  const bottleMat = new THREE.MeshPhysicalMaterial({ color: 0xdbeafe, transparent: true, opacity: 0.65, roughness: 0.12, metalness: 0.0 });
  const pelletMat = new THREE.MeshStandardMaterial({ color: 0xa17c47, roughness: 0.9, metalness: 0.0 });

  // Bottle lathe profile
  const bottlePts = [
    new THREE.Vector2(0.001, 0),
    new THREE.Vector2(0.042, 0),
    new THREE.Vector2(0.042, 0.11),
    new THREE.Vector2(0.018, 0.135),
    new THREE.Vector2(0.018, 0.155),
    new THREE.Vector2(0.001, 0.155),
  ];
  const sharedBottleGeo = new THREE.LatheGeometry(bottlePts, 14);
  const sharedPostGeo = new THREE.CylinderGeometry(0.032, 0.032, 2.38, 12);
  const sharedWheelGeo = new THREE.CylinderGeometry(0.05, 0.05, 0.035, 12);

  RACK_SPECS.forEach((spec) => {
    const rackGroup = new THREE.Group();
    rackGroup.position.set(spec.pos[0], spec.pos[1], spec.pos[2]);
    rackGroup.rotation.y = spec.rotY;

    const rackW = 1.96;
    const rackD = 0.82;

    // 1. Base chassis & 4 caster wheels
    const base = new THREE.Mesh(new THREE.BoxGeometry(rackW, 0.08, rackD), steelMat);
    base.position.y = 0.13;
    base.castShadow = true;
    base.receiveShadow = true;
    rackGroup.add(base);

    [[-0.86, -0.32], [0.86, -0.32], [-0.86, 0.32], [0.86, 0.32]].forEach(([wx, wz]) => {
      const wheel = new THREE.Mesh(sharedWheelGeo, wheelMat);
      wheel.rotation.z = Math.PI / 2;
      wheel.position.set(wx, 0.05, wz);
      rackGroup.add(wheel);

      const post = new THREE.Mesh(sharedPostGeo, steelMat);
      post.position.set(wx, 1.32, wz);
      post.castShadow = true;
      rackGroup.add(post);
    });

    // 2. Shelf crossbars for 3 tiers
    const tierHeights = [0.24, 0.90, 1.56];
    tierHeights.forEach((ty) => {
      const shelf = new THREE.Mesh(new THREE.BoxGeometry(rackW - 0.06, 0.035, rackD - 0.06), darkTrimMat);
      shelf.position.y = ty;
      shelf.receiveShadow = true;
      rackGroup.add(shelf);
    });

    // 3. Top HEPA ventilation manifold + curved air duct + LED strip
    const topCap = new THREE.Mesh(new THREE.BoxGeometry(rackW + 0.04, 0.24, rackD + 0.02), steelMat);
    topCap.position.y = 2.42;
    topCap.castShadow = true;
    rackGroup.add(topCap);

    const accentMat = new THREE.MeshStandardMaterial({
      color: spec.accent,
      emissive: spec.accent,
      emissiveIntensity: 0.75,
      roughness: 0.25,
    });
    const ledBar = new THREE.Mesh(new THREE.BoxGeometry(rackW - 0.22, 0.035, 0.04), accentMat);
    ledBar.position.set(0, 2.34, rackD / 2 + 0.015);
    rackGroup.add(ledBar);

    const ductCurve = new THREE.CatmullRomCurve3([
      new THREE.Vector3(-0.35, 2.54, 0),
      new THREE.Vector3(-0.35, 2.74, 0),
      new THREE.Vector3(0.35, 2.74, 0),
      new THREE.Vector3(0.35, 2.54, 0),
    ]);
    const ductMesh = new THREE.Mesh(new THREE.TubeGeometry(ductCurve, 16, 0.055, 10, false), steelMat);
    rackGroup.add(ductMesh);

    // 4. Rack Header Signboard
    const hCanvas = document.createElement('canvas');
    hCanvas.width = 512;
    hCanvas.height = 84;
    const hCtx = hCanvas.getContext('2d');
    const hTex = new THREE.CanvasTexture(hCanvas);
    hTex.colorSpace = THREE.SRGBColorSpace;
    rackHeaders.set(spec.key, { ctx: hCtx, canvas: hCanvas, tex: hTex, spec });
    drawRackHeader(spec);

    const headerSign = new THREE.Mesh(
      new THREE.PlaneGeometry(1.56, 0.24),
      new THREE.MeshBasicMaterial({ map: hTex })
    );
    headerSign.position.set(0, 2.52, rackD / 2 + 0.025);
    rackGroup.add(headerSign);

    // 5. Build 6 IVC Cage Slots (2 columns x 3 tiers)
    const colOffsets = [-0.46, 0.46];
    for (let tier = 0; tier < 3; tier++) {
      for (let col = 0; col < 2; col++) {
        const slotIndex = tier * 2 + col + 1;
        const cageId = `${spec.key}-${String(slotIndex).padStart(2, '0')}`;
        const cageGroup = new THREE.Group();
        cageGroup.position.set(colOffsets[col], tierHeights[tier] + 0.02, 0.02);

        const tubMat = new THREE.MeshPhysicalMaterial({
          color: spec.isQuar ? 0xfed7aa : 0xdbeafe,
          transparent: true,
          opacity: 0.44,
          roughness: 0.14,
          metalness: 0.02,
          transmission: 0.2,
        });

        // Part 1: Translucent Polysulfone Cage Tub
        const tubMesh = new THREE.Mesh(new THREE.BoxGeometry(0.76, 0.34, 0.62), tubMat);
        tubMesh.position.y = 0.18;
        tubMesh.castShadow = true;
        tubMesh.userData = { cageId };
        cageGroup.add(tubMesh);
        hitMeshes.push(tubMesh);

        // Part 2: Corncob Bedding Pad inside Cage
        const bedding = new THREE.Mesh(new THREE.BoxGeometry(0.70, 0.032, 0.56), beddingMat);
        bedding.position.y = 0.032;
        cageGroup.add(bedding);

        // Part 3: Micro-Isolator Filter Top Lid + Latch Clips
        const lid = new THREE.Mesh(new THREE.BoxGeometry(0.79, 0.045, 0.65), lidMat);
        lid.position.y = 0.37;
        lid.castShadow = true;
        cageGroup.add(lid);

        const filterPanel = new THREE.Mesh(new THREE.BoxGeometry(0.46, 0.018, 0.36), filterMat);
        filterPanel.position.y = 0.398;
        cageGroup.add(filterPanel);

        // Part 4: Wire Food Hopper + Feed Pellet Mound
        const hopper = new THREE.Mesh(new THREE.BoxGeometry(0.22, 0.11, 0.18), hopperMat);
        hopper.position.set(-0.20, 0.28, -0.15);
        cageGroup.add(hopper);

        const pelletMesh = new THREE.Mesh(new THREE.BoxGeometry(0.18, 0.06, 0.14), pelletMat);
        pelletMesh.position.set(-0.20, 0.29, -0.15);
        cageGroup.add(pelletMesh);

        // Part 5: Water Bottle (LatheGeometry) + Stainless Sipper
        const bottle = new THREE.Mesh(sharedBottleGeo, bottleMat);
        bottle.position.set(0.21, 0.38, -0.15);
        bottle.rotation.x = Math.PI * 0.78;
        cageGroup.add(bottle);

        // Part 6: Front Cage Card Holder (CanvasTexture)
        const cardCanvas = document.createElement('canvas');
        cardCanvas.width = 256;
        cardCanvas.height = 128;
        const cardCtx = cardCanvas.getContext('2d');
        const cardTex = new THREE.CanvasTexture(cardCanvas);
        cardTex.colorSpace = THREE.SRGBColorSpace;

        const cardHolder = new THREE.Mesh(
          new THREE.BoxGeometry(0.36, 0.18, 0.02),
          darkTrimMat
        );
        cardHolder.position.set(0, 0.18, 0.32);
        cageGroup.add(cardHolder);

        const cardFace = new THREE.Mesh(
          new THREE.PlaneGeometry(0.33, 0.155),
          new THREE.MeshBasicMaterial({ map: cardTex })
        );
        cardFace.position.set(0, 0.18, 0.332);
        cardFace.userData = { cageId };
        cageGroup.add(cardFace);
        hitMeshes.push(cardFace);

        // Part 7: Procedural 3D Rodent Subject inside cage (hidden when empty)
        const animalGroup = new THREE.Group();
        animalGroup.position.set(0.02, 0.055, 0.04);
        const bodyMat = new THREE.MeshStandardMaterial({ color: 0xf8fafc, roughness: 0.78, metalness: 0.0 });
        const earMat = new THREE.MeshStandardMaterial({ color: 0xfda4af, roughness: 0.65, metalness: 0.0 });

        const torso = new THREE.Mesh(new THREE.SphereGeometry(0.085, 14, 12), bodyMat);
        torso.scale.set(1.35, 0.82, 0.88);
        torso.position.set(-0.02, 0.06, 0);
        animalGroup.add(torso);

        const head = new THREE.Mesh(new THREE.SphereGeometry(0.052, 12, 10), bodyMat);
        head.scale.set(1.25, 0.88, 0.88);
        head.position.set(0.10, 0.075, 0);
        animalGroup.add(head);

        const earL = new THREE.Mesh(new THREE.SphereGeometry(0.020, 8, 8), earMat);
        earL.scale.set(0.5, 1.0, 0.9);
        earL.position.set(0.08, 0.115, 0.036);
        animalGroup.add(earL);

        const earR = earL.clone();
        earR.position.z = -0.036;
        animalGroup.add(earR);

        const tailCurve = new THREE.CatmullRomCurve3([
          new THREE.Vector3(-0.12, 0.04, 0),
          new THREE.Vector3(-0.20, 0.028, 0.03),
          new THREE.Vector3(-0.27, 0.022, -0.02),
        ]);
        const tail = new THREE.Mesh(new THREE.TubeGeometry(tailCurve, 10, 0.009, 6, false), earMat);
        animalGroup.add(tail);

        animalGroup.visible = false;
        cageGroup.add(animalGroup);

        // Part 8: Selection & Operation Status Halo Ring
        const statusRingMat = new THREE.MeshBasicMaterial({
          color: 0x22d3ee,
          transparent: true,
          opacity: 0.0,
          side: THREE.DoubleSide,
        });
        const statusRing = new THREE.Mesh(new THREE.RingGeometry(0.38, 0.44, 24), statusRingMat);
        statusRing.rotation.x = -Math.PI / 2;
        statusRing.position.y = 0.01;
        cageGroup.add(statusRing);

        rackGroup.add(cageGroup);

        // Compute world position & front normal for smooth camera focus
        rackGroup.updateMatrixWorld(true);
        const worldPos = new THREE.Vector3();
        cageGroup.getWorldPosition(worldPos);
        const worldNormal = new THREE.Vector3(0, 0, 1).applyAxisAngle(new THREE.Vector3(0, 1, 0), spec.rotY);

        const unit = {
          cageId,
          rackKey: spec.key,
          isQuarRack: spec.isQuar,
          group: cageGroup,
          tubMesh,
          tubMat,
          cardCanvas,
          cardCtx,
          cardTex,
          animalGroup,
          bodyMat,
          earMat,
          pelletMesh,
          statusRingMat,
          worldPos,
          worldNormal,
          animalData: null,
          baseRotY: ((slotIndex * 37) % 12 - 6) * 0.08,
        };
        cageUnits.set(cageId, unit);
        drawCageCard(unit);
      }
    }

    scene.add(rackGroup);
  });
}

function drawCageCard(unit) {
  const { cardCtx: ctx, cardCanvas: cv, cardTex: tex, cageId, animalData } = unit;
  const isSelected = selectedCageId === cageId;
  const status = animalData ? animalData.status : 'EMPTY';

  // Background
  ctx.fillStyle = isSelected ? '#082f49' : '#0f172a';
  ctx.fillRect(0, 0, cv.width, cv.height);

  // Top status strip
  let stripColor = '#475569';
  if (status === 'QUARANTINE') stripColor = '#f97316';
  else if (status === 'ACTIVE') stripColor = '#10b981';
  else if (status === 'RECOVERY') stripColor = '#06b6d4';
  else if (status !== 'EMPTY') stripColor = '#ef4444';

  ctx.fillStyle = stripColor;
  ctx.fillRect(0, 0, cv.width, 28);

  if (isSelected) {
    ctx.strokeStyle = '#22d3ee';
    ctx.lineWidth = 8;
    ctx.strokeRect(4, 4, cv.width - 8, cv.height - 8);
  }

  ctx.fillStyle = '#ffffff';
  ctx.font = 'bold 18px monospace';
  ctx.textAlign = 'left';
  ctx.textBaseline = 'middle';
  ctx.fillText(cageId, 12, 15);

  ctx.textAlign = 'right';
  const badge = status === 'EMPTY'
    ? (isEnglish ? 'EMPTY' : '空闲')
    : (status === 'QUARANTINE' ? (isEnglish ? 'QUAR' : '检疫') : animalData.groupCode);
  ctx.fillText(badge, cv.width - 12, 15);

  ctx.textAlign = 'left';
  if (animalData) {
    ctx.fillStyle = '#f8fafc';
    ctx.font = 'bold 28px monospace';
    const sexSym = animalData.sex === 'F' ? '♀' : '♂';
    ctx.fillText(`${animalData.animalCode} ${sexSym}`, 14, 62);

    ctx.fillStyle = '#94a3b8';
    ctx.font = '18px sans-serif';
    const tempPart = animalData.latestTempC > 0 ? ` · ${animalData.latestTempC.toFixed(1)}°C` : '';
    ctx.fillText(`${animalData.latestWeightG.toFixed(0)}g${tempPart}`, 14, 100);
  } else {
    ctx.fillStyle = '#64748b';
    ctx.font = '20px sans-serif';
    ctx.fillText(isEnglish ? 'Tap to Intake' : '点击入库动物', 14, 78);
  }

  tex.needsUpdate = true;
}

function updateCageVisualState(unit) {
  const an = unit.animalData;
  const isSelected = selectedCageId === unit.cageId;
  if (an) {
    unit.animalGroup.visible = true;
    const sp = (an.species || '').toLowerCase();
    if (sp.includes('c57') || sp.includes('黑')) {
      unit.bodyMat.color.setHex(0x1e293b);
      unit.earMat.color.setHex(0x475569);
    } else if (sp.includes('比格') || sp.includes('beagle')) {
      unit.bodyMat.color.setHex(0xd97706);
      unit.earMat.color.setHex(0x78350f);
    } else {
      unit.bodyMat.color.setHex(0xf8fafc);
      unit.earMat.color.setHex(0xfda4af);
    }

    if (an.status === 'QUARANTINE') {
      unit.tubMat.color.setHex(0xfb923c);
      unit.tubMat.opacity = 0.56;
    } else if (an.status === 'MORIBUND' || an.status === 'FOUND_DEAD') {
      unit.tubMat.color.setHex(0xf87171);
      unit.tubMat.opacity = 0.54;
    } else {
      unit.tubMat.color.setHex(0xdbeafe);
      unit.tubMat.opacity = 0.44;
    }
    unit.pelletMesh.visible = true;
    unit.pelletMesh.scale.y = an.recentlyFed ? 1.35 : 0.9;
  } else {
    unit.animalGroup.visible = false;
    unit.pelletMesh.visible = false;
    unit.tubMat.color.setHex(unit.isQuarRack ? 0xfed7aa : 0xcbd5e1);
    unit.tubMat.opacity = 0.28;
  }

  if (isSelected) {
    unit.statusRingMat.color.setHex(0x22d3ee);
    unit.statusRingMat.opacity = 0.85;
  } else if (an && an.status === 'QUARANTINE') {
    unit.statusRingMat.color.setHex(0xf97316);
    unit.statusRingMat.opacity = 0.48;
  } else {
    unit.statusRingMat.opacity = 0.0;
  }

  drawCageCard(unit);
}

function bindPointerEvents() {
  const dom = renderer.domElement;
  let downX = 0;
  let downY = 0;
  let isDown = false;

  dom.addEventListener('pointerdown', (e) => {
    isDown = true;
    downX = e.clientX;
    downY = e.clientY;
  });

  dom.addEventListener('pointerup', (e) => {
    if (!isDown) return;
    isDown = false;
    const dist = Math.hypot(e.clientX - downX, e.clientY - downY);
    if (dist > 12) return; // Dragging / orbiting, ignore click

    const rect = dom.getBoundingClientRect();
    _pointerNdc.x = ((e.clientX - rect.left) / rect.width) * 2 - 1;
    _pointerNdc.y = -((e.clientY - rect.top) / rect.height) * 2 + 1;

    const raycaster = new THREE.Raycaster();
    raycaster.setFromCamera(_pointerNdc, camera);
    const hits = raycaster.intersectObjects(hitMeshes, false);
    if (hits.length > 0) {
      const cageId = hits[0].object.userData.cageId;
      if (cageId) {
        selectCage(cageId, true);
        if (window.AndroidBridge && window.AndroidBridge.onCageSelected) {
          window.AndroidBridge.onCageSelected(cageId);
        }
      }
    }
  });
}

function selectCage(cageId, focusCam) {
  const prev = selectedCageId;
  selectedCageId = cageId;
  if (prev && cageUnits.has(prev)) updateCageVisualState(cageUnits.get(prev));
  if (cageId && cageUnits.has(cageId)) {
    const unit = cageUnits.get(cageId);
    updateCageVisualState(unit);
    if (focusCam) {
      camGoalTarget.copy(unit.worldPos).add(new THREE.Vector3(0, 0.18, 0));
      camGoalPos.copy(unit.worldPos).addScaledVector(unit.worldNormal, 1.95).add(new THREE.Vector3(0, 0.42, 0));
      isCameraAutoTween = true;
    }
  }
}

function focusRack(rackKey) {
  if (!rackKey || rackKey === 'ALL') {
    camGoalPos.copy(OVERVIEW_CAM);
    camGoalTarget.copy(OVERVIEW_TARGET);
    isCameraAutoTween = true;
    return;
  }
  const spec = RACK_SPECS.find((r) => r.key === rackKey);
  if (!spec) return;
  const center = new THREE.Vector3(spec.pos[0], 1.25, spec.pos[2]);
  const front = new THREE.Vector3(0, 0, 1).applyAxisAngle(new THREE.Vector3(0, 1, 0), spec.rotY);
  camGoalTarget.copy(center);
  camGoalPos.copy(center).addScaledVector(front, 3.35).add(new THREE.Vector3(0, 0.45, 0));
  isCameraAutoTween = true;
}

function triggerCageEffect(cageId, opType) {
  let color = 0x22d3ee;
  if (opType === 'QUARANTINE') color = 0xf97316;
  else if (opType === 'FEEDING') color = 0x10b981;
  else if (opType === 'DOSING') color = 0x3b82f6;
  else if (opType === 'TEMPERATURE') color = 0xef4444;
  else if (opType === 'BODY_WEIGHT') color = 0xa855f7;
  activePulses.push({ cageId, startTime: performance.now(), color });
}

function applyThemeAndLang(dark, english) {
  const themeChanged = isDarkTheme !== dark;
  const langChanged = isEnglish !== english;
  isDarkTheme = !!dark;
  isEnglish = !!english;

  if (themeChanged && scene) {
    const bgHex = isDarkTheme ? 0x0c1524 : 0xe2ecf5;
    scene.background.setHex(bgHex);
    scene.fog.color.setHex(bgHex);
    if (wallMat) wallMat.color.setHex(isDarkTheme ? 0x162235 : 0xcbd5e1);
    if (hemiLight) hemiLight.intensity = isDarkTheme ? 0.85 : 1.15;
  }
  if (langChanged) {
    RACK_SPECS.forEach((s) => drawRackHeader(s));
    cageUnits.forEach((u) => drawCageCard(u));
  }
}

function updateStateFromKotlin(payload) {
  if (!payload) return;
  applyThemeAndLang(payload.darkTheme, payload.isEnglish);
  if (payload.selectedCageId !== undefined) {
    selectedCageId = payload.selectedCageId || null;
  }

  const byCage = new Map();
  if (Array.isArray(payload.animals)) {
    payload.animals.forEach((a) => {
      if (a && a.cageId && !byCage.has(a.cageId)) {
        byCage.set(a.cageId, a);
      }
    });
  }

  cageUnits.forEach((unit, cageId) => {
    unit.animalData = byCage.get(cageId) || null;
    updateCageVisualState(unit);
  });
}

function onResize() {
  if (!renderer || !camera) return;
  camera.aspect = window.innerWidth / window.innerHeight;
  camera.updateProjectionMatrix();
  renderer.setSize(window.innerWidth, window.innerHeight);
}

let lastTime = performance.now();
function animate() {
  requestAnimationFrame(animate);
  const now = performance.now();
  const dt = Math.min((now - lastTime) / 1000, 0.05);
  lastTime = now;
  const t = now * 0.001;

  // Damped camera focus transition
  if (isCameraAutoTween) {
    const alpha = 1 - Math.exp(-6.5 * dt);
    camera.position.lerp(camGoalPos, alpha);
    controls.target.lerp(camGoalTarget, alpha);
    if (camera.position.distanceTo(camGoalPos) < 0.02 && controls.target.distanceTo(camGoalTarget) < 0.02) {
      isCameraAutoTween = false;
    }
  }
  controls.update();

  // Gentle breathing / idle animation on occupied cages
  let idx = 0;
  cageUnits.forEach((unit) => {
    if (unit.animalGroup.visible) {
      const phase = t * 2.1 + idx * 0.7;
      unit.animalGroup.rotation.y = unit.baseRotY + Math.sin(phase * 0.45) * 0.14;
      const breath = 1.0 + Math.sin(phase) * 0.028;
      unit.animalGroup.scale.set(1, breath, 1);
    }
    idx++;
  });

  // Operation pulse rings
  for (let i = activePulses.length - 1; i >= 0; i--) {
    const p = activePulses[i];
    const elapsed = (now - p.startTime) / 1000;
    const unit = cageUnits.get(p.cageId);
    if (!unit || elapsed > 1.6) {
      if (unit) updateCageVisualState(unit);
      activePulses.splice(i, 1);
    } else {
      unit.statusRingMat.color.setHex(p.color);
      unit.statusRingMat.opacity = 0.55 + 0.45 * Math.sin(elapsed * Math.PI * 4);
    }
  }

  renderer.render(scene, camera);
}

window.VivariumBridge = {
  updateState: updateStateFromKotlin,
  focusRack,
  focusCage: (cageId) => selectCage(cageId, true),
  resetCamera: () => focusRack('ALL'),
  triggerCageEffect,
};

initScene();
