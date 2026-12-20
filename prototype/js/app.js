/* AERIX — state, router, interactions */

const S = {
  route: 'home', dialog: null, index: false, history: [],
  instance: 0, sortVersions: 'Last played', libQuery: '',
  worldQuery: '', worldSort: 'Last Played', worldInstance: 'AERIX (1.20.4)',
  modQuery: '', modTab: 'popular', installedMods: ['sodium', 'iris'],
  modFilters: { loaders: ['Fabric'], version: '1.21.4', sort: 'Relevance (Default)' },
  modpackQuery: '', packTab: 'featured', packLoader: 'All Loaders', packSort: 'Sort: Most Popular',
  rpQuery: '',
  versionQuery: '', versionOpen: ['1.21', '1.20'], pickedVersion: '1.21.4',
  createType: 'fabric', createVersion: '1.21.4', createName: 'My Instance',
  editInstance: 0, editMem: 4, editJvm: '-Xmx4G -XX:+UseG1GC',
  loader: 'fabric', fabricVersion: '1.21.4', fabricChannel: 'Stable', fabricLoader: DATA.fabricLoaders[0],
  forgeVersion: '1.20.1', forgeBuild: DATA.forgeBuilds[0], forgeName: 'AERIX Forge 1.20.1',
  video: { resolution: '1280 x 720', renderer: 'Vulkan (Recommended)', fullscreen: true, fps: 60, quality: 'High', distance: 12 },
  java: { runtime: 'AERIX Runtime (Java 21 LTS)', custom: false, mem: 4, auto: false,
    args: '-XX:+UseG1GC\n-XX:MaxGCPauseMillis=100\n-Dfile.encoding=UTF-8' },
  general: { lang: 'English (US)', notifications: true, storage: 'On This Device' },
  experimental: { multimodal: false, reasoning: true },
  controls: { preset: 'Classic', speed: 1.0 },
  speed: 1.25, presetName: 'Compact Touch',
  cropZoom: 100, cropRotate: 0,
  colorHex: '#D9D7D2', colorHue: 38, colorX: 32, colorY: 24, colorAlpha: 78,
  controlAction: 'Jump', controlKey: 'Space', controlHold: false,
  quick: { resolution: '1280 x 720', renderer: 'GL4ES', pointer: '1.0x', touch: 'On' },
  brightness: 70, volume: 60, focus: false,
  offlineName: 'Player', progress: 68, fileSelected: 3,
  selects: {},
};

/* ---------------- route table ---------------- */
const ROUTES = [
  { id: 'home', label: 'Dashboard', screen: 'home' },
  { id: 'accounts', label: 'Choose account', screen: 'accounts' },
  { id: 'quickSettings', label: 'Quick settings', dialog: 'quickSettings', base: 'home' },
  { id: 'modFilters', label: 'Filter mods', dialog: 'modFilters', base: 'mods' },
  { id: 'speed', label: 'Pointer speed', dialog: 'speed', base: 'controls' },
  { id: 'deleteconfirm', label: 'Delete instance', dialog: 'deleteconfirm', base: 'library' },
  { id: 'versions', label: 'Version picker', dialog: 'versions', base: 'home' },
  { id: 'controlButton', label: 'Edit control', dialog: 'controlButton', base: 'controls' },
  { id: 'cropper', label: 'Crop image', dialog: 'cropper', base: 'local' },
  { id: 'create', label: 'Create instance', screen: 'create' },
  { id: 'colorpicker', label: 'Colour picker', dialog: 'colorpicker', base: 'appearance' },
  { id: 'library', label: 'Library', screen: 'library' },
  { id: 'controls', label: 'Controls settings', screen: 'controls' },
  { id: 'controlPreset', label: 'Control preset', dialog: 'controlPreset', base: 'controls' },
  { id: 'elyby', label: 'Ely.by sign in', screen: 'elyby' },
  { id: 'gamepad', label: 'Gamepad mapping', screen: 'gamepad' },
  { id: 'sidePanel', label: 'Quick panel', dialog: 'sidePanel', base: 'home' },
  { id: 'filebrowser', label: 'File browser', screen: 'filebrowser' },
  { id: 'forge', label: 'Forge installer', screen: 'forge' },
  { id: 'experimental', label: 'Experimental + general', screen: 'experimental' },
  { id: 'video', label: 'Video settings', screen: 'video' },
  { id: 'worlds', label: 'Worlds', screen: 'worlds' },
  { id: 'modloader', label: 'Mod loader installer', screen: 'modloader' },
  { id: 'modpacks', label: 'Modpacks', screen: 'modpacks' },
  { id: 'editor', label: 'Edit instance', screen: 'editor' },
  { id: 'resourcepacks', label: 'Resource packs', screen: 'resourcepacks' },
  { id: 'settings', label: 'Settings', screen: 'settings' },
  { id: 'java', label: 'Java & memory', screen: 'java' },
  { id: 'local', label: 'Offline profile', screen: 'local' },
  { id: 'microsoft', label: 'Microsoft connect', screen: 'microsoft' },
  { id: 'oauth', label: 'Microsoft sign-in', screen: 'oauth' },
  { id: 'general', label: 'General settings', screen: 'general' },
  { id: 'mods', label: 'Mod browser', screen: 'mods' },
  { id: 'modversions', label: 'Mod versions', screen: 'modversions' },
  { id: 'installprogress', label: 'Install progress', screen: 'installprogress' },
  { id: 'installversion', label: 'Install version', screen: 'installversion' },
  { id: 'appearance', label: 'Appearance', screen: 'appearance' },
  { id: 'instances', label: 'Game instances', screen: 'instances' },
  { id: 'downloads', label: 'Downloads', screen: 'downloads' },
  { id: 'advanced', label: 'Advanced', screen: 'advanced' },
];

/* aliases used by navigation targets that map to other screens */
const ALIAS = { accountsPage: 'accounts', instancesPage: 'instances', help: 'general', about: 'general' };

/* ---------------- render ---------------- */
const appEl = document.getElementById('app');
const overlayEl = document.getElementById('overlay');
let hostEl = null;

function routeDef(id) { return ROUTES.find(r => r.id === id); }

function go(id) {
  if (id === 'back') return goBack();
  id = ALIAS[id] || id;
  if (!SCREENS[id]) { toast('Screen “' + id + '” is not part of this build'); return; }
  S.history.push({ route: S.route, dialog: S.dialog });
  S.route = id; S.dialog = null; S.index = false;
  history.replaceState(null, '', '#' + id);
  render(true);
}

function goRoute(id) {
  const def = routeDef(id) || ROUTES.find(r => r.id === (ALIAS[id] || id));
  if (!def) { go(id); return; }
  S.history.push({ route: S.route, dialog: S.dialog });
  if (def.dialog) { S.route = def.base; S.dialog = def.dialog; }
  else { S.route = def.screen; S.dialog = null; }
  S.index = false;
  history.replaceState(null, '', '#' + def.id);
  render(true);
}

function goBack() {
  const prev = S.history.pop();
  if (prev) { S.route = prev.route; S.dialog = prev.dialog; S.index = false; render(true); }
  else { S.route = 'home'; S.dialog = null; render(true); }
}

function render() {
  (hostEl || appEl).innerHTML = SCREENS[S.route]();
  renderOverlay();
  applyScale();
}

function renderOverlay() {
  if (S.index) {
    overlayEl.className = 'is-open is-index';
    overlayEl.innerHTML = renderIndex();
    return;
  }
  const fn = S.dialog && DIALOGS[S.dialog];
  if (!fn) { overlayEl.className = ''; overlayEl.innerHTML = ''; return; }
  overlayEl.className = 'is-open ' + (DIALOG_CLASS[S.dialog] || '');
  overlayEl.innerHTML = fn();
}

function openDialog(id) {
  if (!DIALOGS[id]) { toast('Dialog not available'); return; }
  S.dialog = id; renderOverlay(); applyScale();
}

function closeDialog() {
  S.dialog = null;
  if (S.index) S.index = false;
  renderOverlay();
}

/* ---------------- index of screens ---------------- */
function renderIndex() {
  return `<div class="index-screen">
    <div class="index-head">
      <div class="brand-inline">${mark()}${wordmark()}</div>
      <span class="page-title" style="margin-left:18px">Design Build · ${ROUTES.length} screens</span>
      <span class="hint">Every screen from the AERIX redesign, rebuilt as a working landscape prototype.<br>Click any card, or use ← → to step through the set.</span>
      <button class="icon-btn icon-btn--boxed" onclick="closeIndex()">${icon('close')}</button>
    </div>
    <div class="index-grid scroll">
      ${ROUTES.map((r, i) => `<button class="index-card" onclick="goRoute('${r.id}')">
        <span class="index-num"><i>${String(i + 1).padStart(2, '0')}</i>${r.dialog ? '<span class="kicker" style="font-size:7.5px">DIALOG</span>' : ''}</span>
        <b>${r.label}</b><span>#${r.id}</span>
      </button>`).join('')}
    </div>
    <div class="index-foot">
      <span>AERIX LAUNCHER · LANDSCAPE · 1568 × 882</span>
      <span>Interactive prototype — navigation, dialogs, toggles and lists all respond.</span>
      <button class="btn btn--ghost btn--sm" onclick="closeIndex()">Close</button>
    </div>
  </div>`;
}

function openIndex() { S.index = true; renderOverlay(); applyScale(); }
function closeIndex() { S.index = false; renderOverlay(); }

/* ---------------- scaling ---------------- */
function applyScale() {
  const pad = 0.985;
  const s = Math.min(window.innerWidth / 1568, window.innerHeight / 882) * pad;
  appEl.style.transform = `scale(${s})`;
  document.getElementById('stage').style.setProperty('--s', s);
}
window.addEventListener('resize', applyScale);

/* ---------------- toasts ---------------- */
let toastTimer = null;
function toast(message) {
  document.querySelectorAll('.toast').forEach(t => t.remove());
  const el = document.createElement('div');
  el.className = 'toast';
  el.innerHTML = `${icon('checkCircle')}<span>${message}</span>`;
  appEl.appendChild(el);
  requestAnimationFrame(() => el.classList.add('is-in'));
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { el.classList.remove('is-in'); setTimeout(() => el.remove(), 250); }, 2100);
}

/* ---------------- selects ---------------- */
const SELECT_MAP = {
  libGame: () => {}, sortVersions: v => S.sortVersions = v,
  worldInst: v => S.worldInstance = v, worldSort: v => S.worldSort = v,
  modInstance: () => {}, packLoader: v => S.packLoader = v, packSort: v => S.packSort = v,
  rpInstance: () => {},
  vRes: v => S.video.resolution = v, vRen: v => S.video.renderer = v, vQuality: v => S.video.quality = v,
  javaRuntime: v => S.java.runtime = v,
  lang: v => S.general.lang = v, lang2: v => S.general.lang = v, storage: v => S.general.storage = v,
  createVersion: v => S.createVersion = v,
  editVersion: () => {}, editPreset: () => {}, editJava: () => {}, editRenderer: () => {},
  forgeMc: v => S.forgeVersion = v, forgeBuild: v => S.forgeBuild = v,
  fabMc: v => S.fabricVersion = v, fabLoader: v => S.fabricLoader = v,
  density: () => {}, defInst: () => {}, concurrency: () => {},
  qRes: v => S.quick.resolution = v, qRen: v => S.quick.renderer = v,
  qPtr: v => S.quick.pointer = v, qTouch: v => S.quick.touch = v,
  filterVersion: v => S.modFilters.version = v, filterSort: v => S.modFilters.sort = v,
  ctrlAction: v => S.controlAction = v, preset: v => S.presetName = v,
};

function setSimple(id, value) { chooseValue(id, value); }

function toggleSelect(event, id) {
  event.stopPropagation();
  const el = event.currentTarget.closest('.select');
  const wasOpen = el.classList.contains('is-open');
  document.querySelectorAll('.select.is-open').forEach(s => s.classList.remove('is-open'));
  el.classList.remove('up');
  if (!wasOpen) {
    el.classList.add('is-open');
    const menu = el.querySelector('.select-menu');
    const parent = el.closest('.dialog-body') || el.closest('.settings-pane') || el.closest('.screen');
    if (menu && parent) {
      const mr = menu.getBoundingClientRect(), pr = parent.getBoundingClientRect();
      if (mr.bottom > pr.bottom - 8) el.classList.add('up');
    }
  }
}

function chooseOption(event, id, value, action) {
  event.stopPropagation();
  const el = event.currentTarget.closest('.select');
  el.classList.remove('is-open');
  chooseValue(id, value);
}

function chooseValue(id, value) {
  S.selects[id] = value;
  const fn = SELECT_MAP[id];
  if (fn) fn(value);
  render();
  if (S.dialog) { S.dialog === 'versions' ? renderOverlay() : renderOverlay(); }
  applyScale();
}

document.addEventListener('click', () => {
  document.querySelectorAll('.select.is-open').forEach(s => s.classList.remove('is-open'));
});

/* global navigation for [data-nav] */
document.addEventListener('click', e => {
  const target = e.target.closest('[data-nav]');
  if (!target) return;
  e.preventDefault();
  go(target.dataset.nav);
});

/* ---------------- sliders ---------------- */
function updateSliderVisual(input) {
  const wrap = input.closest('.slider');
  if (!wrap) return;
  const pct = ((input.value - input.min) / (input.max - input.min)) * 100;
  const fill = wrap.querySelector('.slider-fill');
  const thumb = wrap.querySelector('.slider-thumb');
  if (fill) fill.style.width = pct + '%';
  if (thumb) thumb.style.left = pct + '%';
  wrap.querySelectorAll('.tick').forEach(t => {
    const left = parseFloat(t.style.left);
    t.classList.toggle('is-on', Math.abs(left - pct) < 0.5);
  });
}

function slideValue(input, id, outId, suffix) {
  updateSliderVisual(input);
  screenSlide(id, Number(input.value));
}

function screenSlide(id, v) {
  switch (id) {
    case 'speed': S.speed = v; setText('speedOut', v.toFixed(2) + 'x'); break;
    case 'mem': S.java.mem = v; setText('memOut', v + ' GB'); break;
    case 'editMem': S.editMem = v; setText('editMemOut', v + ' GB'); break;
    case 'brightness': S.brightness = v; break;
    case 'volume': S.volume = v; break;
    case 'distance': S.video.distance = v; setText('distOut', v + ' chunks'); break;
    case 'fps': S.video.fps = v; setText('fpsOut', v + ' FPS'); break;
    case 'cropZoom': S.cropZoom = v; applyCrop(); break;
    case 'cropRotate': S.cropRotate = v; applyCrop(); break;
    default: break;
  }
}

function setText(id, text) { const el = document.getElementById(id); if (el) el.textContent = text; }

function slideVideo(input, id, outId, suffix) { updateSliderVisual(input); screenSlide(id, Number(input.value)); }
function slideJava(input, id, outId, suffix) { updateSliderVisual(input); screenSlide(id, Number(input.value)); }
function slideEditMem(input, id, outId) { updateSliderVisual(input); screenSlide(id, Number(input.value)); }
function slideSpeed(input, id, outId) { updateSliderVisual(input); screenSlide(id, Number(input.value)); }
function slideCrop(input, id, outId) { updateSliderVisual(input); screenSlide(id, Number(input.value)); }
function slideValueGeneric(input, id) { updateSliderVisual(input); screenSlide(id, Number(input.value)); }

function stepSpeed(delta) {
  S.speed = Math.min(2, Math.max(0.25, +(S.speed + delta).toFixed(2)));
  renderOverlay(); applyScale();
}
function applySpeed() { S.controls.speed = S.speed; closeDialog(); toast('Pointer speed set to ' + S.speed.toFixed(2) + 'x'); }

function stepCropZoom(delta) {
  S.cropZoom = Math.min(250, Math.max(100, S.cropZoom + delta));
  renderOverlay(); applyScale();
}
function rotateCrop(deg) { S.cropRotate = (S.cropRotate + deg) % 360; renderOverlay(); applyScale(); }
function resetCrop() { S.cropZoom = 100; S.cropRotate = 0; renderOverlay(); applyScale(); }
function applyCrop() {
  const frame = overlayEl.querySelector('.crop-frame .art');
  if (frame) frame.style.transform = `rotate(${S.cropRotate}deg) scale(${S.cropZoom / 100})`;
  const label = overlayEl.querySelector('.crop-box-head b');
  if (label) label.textContent = S.cropZoom + '%';
}

/* ---------------- toggles ---------------- */
function toggleVideo(key) { S.video[key] = !S.video[key]; render(); }
function toggleJava(key) { S.java[key] = !S.java[key]; render(); }
function toggleExperimental(key) { S.experimental[key] = !S.experimental[key]; render(); }
function toggleGeneral(key) { S.general[key] = !S.general[key]; render(); }
function toggleControlHold() { S.controlHold = !S.controlHold; renderOverlay(); }
function toggleFocus() { S.focus = !S.focus; renderOverlay(); }
function toggleMod(id) {
  const i = S.installedMods.indexOf(id);
  const mod = DATA.mods.find(m => m.id === id);
  if (!mod) return;
  if (i >= 0) { S.installedMods.splice(i, 1); toast(mod.name + ' removed'); }
  else { S.installedMods.push(id); toast(mod.name + ' installed'); }
  render();
}
function togglePack(name) {
  const p = DATA.availablePacks.find(x => x.name === name);
  p.on = !p.on;
  toast(name + (p.on ? ' enabled' : ' disabled'));
  render();
}

/* ---------------- text inputs ---------------- */
function refocus(matcher) {
  const el = [...document.querySelectorAll('input, textarea')].find(i => (i.getAttribute('oninput') || '').includes(matcher));
  if (el) { el.focus(); const v = el.value; el.setSelectionRange(v.length, v.length); }
}

function setLibQuery(v) { S.libQuery = v; render(); refocus('setLibQuery'); }
function setModQuery(v) { S.modQuery = v; render(); refocus('setModQuery'); }
function setPackQuery(v) { S.modpackQuery = v; render(); refocus('setPackQuery'); }
function setRpQuery(v) { S.rpQuery = v; render(); refocus('setRpQuery'); }
function setWorldQuery(v) { S.worldQuery = v; render(); refocus('setWorldQuery'); }
function setVersionQuery(v) {
  S.versionQuery = v; renderOverlay(); applyScale();
  refocus('setVersionQuery');
}
function setOfflineName(v) {
  S.offlineName = v;
  const nameEl = document.querySelector('.offline-avatar-name');
  if (nameEl) nameEl.textContent = v || 'Player';
}
function setCreateName(v) { S.createName = v; }
function setForgeName(v) { S.forgeName = v; }
function setJvm(v) { S.editJvm = v; }
function setJavaArgs(v) { S.java.args = v; }

/* ---------------- misc actions ---------------- */
function setModTab(t) { S.modTab = t; render(); }
function setPackTab(t) { S.packTab = t; render(); }
function setLoader(id) { S.loader = id; render(); }
function setChannel(c) { S.fabricChannel = c; render(); }
function setCreateType(t) { S.createType = t; render(); }
function setFileSelected(i, name) { S.fileSelected = i; render(); }
function confirmFile() {
  if (S.fileSelected < 0) return;
  const f = DATA.files[S.fileSelected];
  if (f.type === 'zip') { toast('Importing ' + f.name); go('installprogress'); }
  else toast(f.name + ' selected');
}
function toggleVersionGroup(g) {
  const i = S.versionOpen.indexOf(g);
  i >= 0 ? S.versionOpen.splice(i, 1) : S.versionOpen.push(g);
  renderOverlay(); applyScale();
}
function pickVersion(v) { S.pickedVersion = v; renderOverlay(); applyScale(); }
function applyVersion() { closeDialog(); toast('Game version set to ' + S.pickedVersion); }
function setGamepadRow(i) {
  document.querySelectorAll('.gp-row').forEach((r, idx) => r.classList.toggle('is-active', idx === i));
}
function setControlAction(v) { S.controlAction = v; renderOverlay(); applyScale(); }
function setPreset(v) { S.presetName = v; S.controls.preset = v; renderOverlay(); applyScale(); }
function toggleLoader(l) {
  const arr = S.modFilters.loaders;
  const i = arr.indexOf(l);
  i >= 0 ? arr.splice(i, 1) : arr.push(l);
  renderOverlay(); applyScale();
}
function resetFilters() { S.modFilters = { loaders: [], version: '1.21.4', sort: 'Relevance (Default)' }; renderOverlay(); applyScale(); }
function setColor(hex) {
  S.colorHex = hex;
  const rgb = hexToRgb(hex);
  S.colorHue = rgbToHue(rgb);
  renderOverlay(); applyScale();
}
function setHex(v) {
  if (!/^#[0-9a-fA-F]{6}$/.test(v)) return;
  S.colorHex = v;
  const rgb = hexToRgb(v);
  S.colorHue = rgbToHue(rgb);
  const el = overlayEl.querySelector('.cp-preview');
  if (el) el.style.background = v;
}
function hexToRgb(hex) {
  const n = parseInt(hex.slice(1), 16);
  return { r: (n >> 16) & 255, g: (n >> 8) & 255, b: n & 255 };
}
function rgbToHue({ r, g, b }) {
  const max = Math.max(r, g, b), min = Math.min(r, g, b), d = max - min;
  if (!d) return 0;
  let h = max === r ? ((g - b) / d) % 6 : max === g ? (b - r) / d + 2 : (r - g) / d + 4;
  return Math.round((h * 60 + 360) % 360);
}

/* ---------------- launch simulation ---------------- */
let launchTimer = null;
function playGame() {
  const inst = DATA.instances[S.instance];
  overlayEl.className = 'is-open is-launch';
  overlayEl.innerHTML = `<div class="launch">
    <span class="mark" style="width:44px;height:44px">${mark()}</span>
    <div class="launch-title">${inst.name}</div>
    <div class="launch-sub">Preparing Java runtime...</div>
    <div class="progress" style="width:360px;margin-top:22px"><div class="progress-fill" id="launchFill" style="width:4%"></div></div>
    <div class="launch-pct mono" id="launchPct">4%</div>
    <button class="btn btn--ghost btn--sm" style="margin-top:22px" onclick="endLaunch()">Cancel</button>
  </div>`;
  applyScale();
  let p = 4;
  clearInterval(launchTimer);
  launchTimer = setInterval(() => {
    p = Math.min(100, p + Math.random() * 13 + 5);
    const fill = document.getElementById('launchFill');
    const pct = document.getElementById('launchPct');
    if (fill) fill.style.width = p + '%';
    if (pct) pct.textContent = Math.round(p) + '%';
    if (p >= 100) {
      clearInterval(launchTimer);
      const sub = document.querySelector('.launch-sub');
      if (sub) sub.textContent = 'Launching Minecraft ' + inst.version + ' — enjoy your world.';
      const btn = document.querySelector('.launch .btn');
      if (btn) { btn.textContent = 'Close'; }
    }
  }, 220);
}
function endLaunch() {
  clearInterval(launchTimer);
  overlayEl.className = '';
  overlayEl.innerHTML = '';
  toast('Minecraft closed');
}

function startInstall() {
  S.progress = 0;
  go('installprogress');
  clearInterval(launchTimer);
  launchTimer = setInterval(() => {
    if (S.route !== 'installprogress') { clearInterval(launchTimer); return; }
    S.progress = Math.min(100, S.progress + 4);
    const fill = document.querySelector('.progress-page .progress-fill');
    const pct = document.querySelector('.progress-pct');
    if (fill) fill.style.width = S.progress + '%';
    if (pct) pct.textContent = S.progress + '%';
    if (S.progress >= 100) {
      clearInterval(launchTimer);
      toast('Fabric 1.21.4 installed');
    }
  }, 420);
}

function createInstance() {
  toast(S.createName + ' created · ' + S.createType.charAt(0).toUpperCase() + S.createType.slice(1) + ' ' + S.createVersion);
  go('library');
}

function signIn(kind) {
  DATA.account.name = kind === 'Offline' ? (S.offlineName || 'Player') : 'NotSteve';
  toast('Signed in with ' + (kind === 'Offline' ? 'offline profile' : kind));
  go('home');
}
function finishSignIn() { signIn('Microsoft'); }

/* ---------------- keyboard ---------------- */
document.addEventListener('keydown', e => {
  if (e.key === 'Escape') {
    if (S.index) return closeIndex();
    if (S.dialog) return closeDialog();
  }
  if (['ArrowRight', 'ArrowLeft'].includes(e.key) && (S.index || document.activeElement.tagName !== 'INPUT')) {
    const idx = ROUTES.findIndex(r => (r.dialog ? r.base === S.route && r.dialog === S.dialog : r.screen === S.route));
    const next = e.key === 'ArrowRight' ? (idx + 1) % ROUTES.length : (idx - 1 + ROUTES.length) % ROUTES.length;
    goRoute(ROUTES[next].id);
  }
  if (e.key.toLowerCase() === 'i' && (e.metaKey || e.ctrlKey) === false && document.activeElement.tagName !== 'INPUT') {
    S.index ? closeIndex() : openIndex();
  }
});

/* overlay backdrop click */
document.addEventListener('click', e => {
  if (e.target === overlayEl && S.dialog) closeDialog();
});

/* ---------------- boot ---------------- */
(function boot() {
  appEl.innerHTML = '';
  hostEl = document.createElement('div');
  hostEl.className = 'host';
  appEl.appendChild(hostEl);
  appEl.appendChild(overlayEl);
  const hash = (location.hash || '').replace('#', '');
  const def = routeDef(hash);
  if (hash && SCREENS[hash]) S.route = hash;
  else if (def && def.dialog) { S.route = def.base; S.dialog = def.dialog; }
  render();
  applyScale();
  const fab = document.createElement('button');
  fab.className = 'index-fab';
  fab.innerHTML = `${icon('grid4')}<span>Screens · I</span>`;
  fab.onclick = () => openIndex();
  appEl.appendChild(fab);
  setTimeout(() => toast('AERIX design build loaded · press I for the screen index'), 500);
})();
