/* AERIX — core screens: home, library, worlds */
window.SCREENS = window.SCREENS || {};

/* ---------------- shared bits ---------------- */
function brandTopbar(title, { back = false, right = '', subtitle = '', nav = true } = {}) {
  return `${back ? `<button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>` : ''}
    ${nav ? `<div class="brand-inline">${mark()}${wordmark()}</div><div class="topbar-divider"></div>` : ''}
    <span class="topbar-title">${title}</span>
    ${subtitle ? `<span class="topbar-title--sm">${subtitle}</span>` : ''}
    <div class="topbar-split">${right}</div>`;
}

function heroFigure() {
  return `<div class="hero">
    <svg viewBox="0 0 430 560" fill="none" aria-hidden="true">
      <defs>
        <linearGradient id="cloth" x1="120" y1="120" x2="320" y2="470" gradientUnits="userSpaceOnUse">
          <stop stop-color="#26262A"/><stop offset=".55" stop-color="#171719"/><stop offset="1" stop-color="#0E0E10"/>
        </linearGradient>
        <linearGradient id="cloth2" x1="300" y1="150" x2="200" y2="440" gradientUnits="userSpaceOnUse">
          <stop stop-color="#2E2E33"/><stop offset="1" stop-color="#141416"/>
        </linearGradient>
        <linearGradient id="skin" x1="190" y1="70" x2="250" y2="130" gradientUnits="userSpaceOnUse">
          <stop stop-color="#E2BE9C"/><stop offset="1" stop-color="#C09272"/>
        </linearGradient>
        <radialGradient id="floor" cx=".5" cy=".5" r=".5">
          <stop stop-color="#EDE3D2" stop-opacity=".22"/><stop offset="1" stop-color="#EDE3D2" stop-opacity="0"/>
        </radialGradient>
        <filter id="soft"><feGaussianBlur stdDeviation="8"/></filter>
      </defs>
      <ellipse cx="215" cy="520" rx="150" ry="26" fill="url(#floor)" filter="url(#soft)"/>

      <!-- sword on back -->
      <g transform="rotate(-32 236 210)">
        <rect x="228" y="60" width="12" height="250" rx="2" fill="#3A3833"/>
        <rect x="228" y="60" width="4" height="250" fill="#55524A"/>
        <rect x="212" y="74" width="44" height="9" rx="2" fill="#6E6A60"/>
        <rect x="230" y="300" width="8" height="34" fill="#2A2825"/>
        <rect x="224" y="332" width="20" height="10" rx="3" fill="#57524A"/>
      </g>

      <!-- back cape -->
      <path d="M258 168 L322 206 L352 372 L330 470 L306 452 L292 372 Z" fill="url(#cloth2)" opacity=".95"/>
      <path d="M262 200 L316 232 L338 380 L322 450" stroke="#35353A" stroke-width="1.5" opacity=".7"/>

      <!-- body / cloak -->
      <path d="M215 118 C 176 119 150 140 141 178 L120 424 L152 448 L168 414 L186 470 L204 470 L206 424
               L224 424 L226 470 L244 470 L262 414 L278 448 L310 424 L289 178 C 280 140 254 119 215 118 Z" fill="url(#cloth)"/>
      <!-- shoulder plates -->
      <path d="M143 172 C 156 140 182 128 215 128 C 248 128 274 140 287 172 L281 196 C 258 180 240 176 215 176
               C 190 176 172 180 149 196 Z" fill="#1E1E21"/>
      <path d="M149 196 L281 196" stroke="#3B3B40" stroke-width="1.4" opacity=".8"/>
      <!-- cloak folds -->
      <path d="M215 190 L210 420" stroke="#2A2A2E" stroke-width="2"/>
      <path d="M178 196 L162 408" stroke="#232326" stroke-width="2"/>
      <path d="M252 196 L272 404" stroke="#232326" stroke-width="2"/>
      <path d="M150 250 L140 400 L146 420" stroke="#3A3A3F" stroke-width="1.6" opacity=".8"/>
      <path d="M282 246 L294 396 L288 418" stroke="#3A3A3F" stroke-width="1.6" opacity=".8"/>

      <!-- chest strap -->
      <path d="M180 208 L262 300 L256 312 L174 220 Z" fill="#8C7E68" opacity=".85"/>
      <rect x="212" y="284" width="34" height="12" rx="2" fill="#B6A88E" opacity=".9"/>

      <!-- belt -->
      <rect x="168" y="336" width="96" height="16" rx="2" fill="#2A2A2E"/>
      <rect x="176" y="340" width="80" height="8" fill="#6E6353" opacity=".8"/>
      <rect x="206" y="334" width="20" height="20" rx="2" fill="#C6B99F"/>

      <!-- arms -->
      <path d="M141 196 L128 292 L144 300 L158 214 Z" fill="#1C1C1F"/>
      <path d="M289 196 L302 292 L286 300 L272 214 Z" fill="#1C1C1F"/>
      <rect x="120" y="292" width="26" height="26" rx="4" fill="url(#skin)"/>
      <rect x="284" y="292" width="26" height="26" rx="4" fill="url(#skin)"/>
      <!-- gauntlet -->
      <rect x="118" y="270" width="30" height="26" rx="3" fill="#26262A"/>
      <rect x="282" y="270" width="30" height="26" rx="3" fill="#26262A"/>

      <!-- hood -->
      <path d="M170 152 C 170 92 186 58 215 52 C 244 58 260 92 260 152 L246 176 L184 176 Z" fill="#212125"/>
      <path d="M180 146 C 180 100 192 72 215 66 C 238 72 250 100 250 146 L240 166 L190 166 Z" fill="#141416"/>

      <!-- face -->
      <rect x="188" y="76" width="54" height="66" rx="5" fill="url(#skin)"/>
      <rect x="188" y="76" width="54" height="10" fill="#1C1C1F" opacity=".55"/>
      <rect x="196" y="98" width="13" height="7" fill="#F6F1E6"/>
      <rect x="221" y="98" width="13" height="7" fill="#F6F1E6"/>
      <rect x="199" y="100" width="6" height="6" fill="#2A2520"/>
      <rect x="225" y="100" width="6" height="6" fill="#2A2520"/>
      <rect x="204" y="122" width="22" height="4" fill="#A77E60"/>
      <rect x="184" y="128" width="62" height="8" fill="#1A1A1C" opacity=".7"/>

      <!-- feet -->
      <rect x="176" y="462" width="34" height="18" rx="3" fill="#131315"/>
      <rect x="222" y="462" width="34" height="18" rx="3" fill="#131315"/>

      <!-- rim light -->
      <path d="M141 178 L120 424" stroke="#5B5850" stroke-width="1.6" opacity=".55"/>
      <path d="M289 178 L310 424" stroke="#494640" stroke-width="1.4" opacity=".45"/>
      <path d="M170 152 C 170 92 186 58 215 52" stroke="#6A665C" stroke-width="1.4" opacity=".5"/>
    </svg>
  </div>`;
}

/* ---------------- HOME ---------------- */
SCREENS.home = () => {
  const inst = DATA.instances[S.instance];
  const cubes = [[210, 160], [1180, 190], [980, 96], [640, 110], [1260, 640], [300, 660], [1080, 520]]
    .map(([x, y], i) => `<span class="home-cube" style="left:${x}px;top:${y}px;opacity:${0.35 + (i % 3) * 0.15};transform:rotate(${i * 23}deg) scale(${0.7 + (i % 3) * 0.35})"></span>`).join('');
  return `<div class="home">
    ${rail('home', 'icons')}
    <div class="home-main">
      <div class="home-bg"></div>
      <div class="home-vignette"></div>
      ${cubes}
      <header class="home-top">
        <div class="home-brand">${mark()}<span class="wordmark">AERIX</span></div>
        <div class="home-account">${accountChip()}${windowControls()}</div>
      </header>

      <button class="home-card home-panel home-panel--left" data-nav="library" title="Open last played world">
        <span class="home-card-thumb">${art(inst.art)}</span>
        <span class="home-card-copy">
          <span class="kicker">LAST PLAYED</span>
          <span class="home-card-title">${inst.name}</span>
          <span class="home-card-meta">${inst.last}</span>
        </span>
      </button>

      <button class="home-card home-panel home-panel--right" data-nav="library">
        <span class="home-card-badge">${icon('cube')}</span>
        <span class="home-card-body">
          <span class="kicker">INSTANCES</span>
          <span class="home-card-count">${DATA.instances.length} installed</span>
        </span>
        <span class="home-card-arrow">${icon('chevronRight')}</span>
      </button>

      ${heroFigure()}

      <div class="home-stage">
        <div class="home-play-wrap">
          <button class="play-btn" onclick="playGame()">${icon('play')}<span>PLAY</span></button>
          <button class="version-pill" onclick="openDialog('versions')">
            <span>${inst.loader === 'Vanilla' ? 'VANILLA' : inst.loader.toUpperCase()} ${inst.version}</span>${icon('chevronDown')}
          </button>
        </div>
      </div>
      <div class="home-foot"><span class="kicker">PLAY · EXPLORE · BELONG</span></div>
    </div>
  </div>`;
};

/* ---------------- LIBRARY ---------------- */
const LIBRARY = [
  { name: 'Vanilla 1.21.4', mc: 'Minecraft 1.21.4', extra: '', desc: 'The original experience.', last: 'Last played 2 days ago', art: 'plains', icon: 'grass' },
  { name: 'Fabric 1.21.4', mc: 'Minecraft 1.21.4', extra: 'Fabric Loader 0.16.10', desc: 'Lightweight modding, maximum freedom.', last: 'Last played 5 days ago', art: 'fabric', icon: 'fabric' },
  { name: 'Forge 1.20.1', mc: 'Minecraft 1.20.1', extra: 'Forge 47.3.0', desc: 'A powerful foundation for your mods.', last: 'Last played 12 days ago', art: 'forge', icon: 'forge' },
];

function libraryTabs(active) {
  const tabs = [
    ['versions', 'cube', 'Versions'], ['modpacks', 'layers', 'Modpacks'],
    ['resourcepacks', 'image', 'Resource packs'], ['worlds', 'globe', 'Worlds'],
  ];
  return `<div class="lib-tabs">
    ${tabs.map(([id, ic, label]) => `<button class="lib-tab ${active === id ? 'is-active' : ''}" data-nav="${id}">${icon(ic)}<span>${label}</span></button>`).join('')}
    <span class="lib-tab-spacer"></span>
    <div class="lib-search"><label class="search">${icon('search')}<input placeholder="Search versions..." value="${S.libQuery}" oninput="setLibQuery(this.value)" /></label></div>
  </div>`;
}

SCREENS.library = () => shell({
  active: 'library',
  railVariant: 'labels',
  topbar: `${brandTopbar('LIBRARY', {
    right: `${select({ id: 'libGame', options: ['Minecraft Java Edition', 'Bedrock (soon)'], value: 'Minecraft Java Edition', width: 236, action: 'setSimple' })}
      ${btn('New Instance', { iconLeft: 'plus', action: "go('create')" })}`})}`,
  content: `${libraryTabs('versions')}
    <div class="list-head">
      <span class="list-head-title">Installed versions <span class="badge">3</span></span>
      <span class="list-head-right">Sort by: ${select({ id: 'sortVersions', options: ['Last played', 'Name', 'Version'], value: S.sortVersions, width: 150, action: 'setSimple' })}</span>
    </div>
    <div class="list" style="flex:1;overflow:auto">
      ${LIBRARY.filter(v => v.name.toLowerCase().includes(S.libQuery.toLowerCase())).map((v, i) => `<div class="lib-row">
        <span class="lib-thumb">${art(v.art)}</span>
        <div class="lib-main">
          <span class="lib-name">${v.name}</span>
          <span class="lib-meta">${v.mc}${v.extra ? '<span class="dot-sep"></span>' + v.extra : ''}</span>
          <span class="lib-desc">${v.desc}</span>
        </div>
        <div class="lib-status">
          ${icon('checkCircle')}
          <span class="lib-status-copy"><span class="lib-status-title">Ready to play</span><span class="lib-status-sub">${v.last}</span></span>
        </div>
        <button class="btn btn--ghost lib-play" onclick="playGame()">Play</button>
        <button class="icon-btn icon-btn--boxed" onclick="openDialog('instanceMenu')">${icon('dots')}</button>
      </div>`).join('')}
    </div>
    <div class="lib-foot">
      <span class="kicker">AERIX LAUNCHER · PLAY FURTHER</span>
      <span class="lib-foot-links"><button data-nav="settings">Settings</button><button data-nav="help">Help</button><button data-nav="about">About</button></span>
    </div>`,
});

/* ---------------- WORLDS ---------------- */
SCREENS.worlds = () => {
  const worlds = DATA.worlds;
  return shell({
    active: 'worlds',
    topbar: `${brandTopbar('WORLDS', {
      right: `<span class="kicker" style="letter-spacing:.24em">EXPLORE</span><span class="topbar-divider"></span>
        <span class="kicker" style="letter-spacing:.24em">BUILD</span><span class="topbar-divider"></span>
        <span class="kicker" style="letter-spacing:.24em">BELONG</span>` })}`,
    content: `<div class="worlds-tools">
        <span class="kicker">Instance</span>
        ${select({ id: 'worldInst', options: ['AERIX (1.20.4)', 'Survival 1.21.4', 'Creative 1.21.4'], value: S.worldInstance, width: 240, action: 'setSimple' })}
        <div style="flex:1"></div>
        <label class="search">${icon('search')}<input placeholder="Search worlds..." value="${S.worldQuery}" oninput="setWorldQuery(this.value)" /></label>
        <span class="hint">Sort by</span>
        ${select({ id: 'worldSort', options: ['Last Played', 'Name', 'Game mode'], value: S.worldSort, width: 160, action: 'setSimple' })}
      </div>
      <div style="flex:1;overflow:auto">
        ${worlds.filter(w => w.name.toLowerCase().includes(S.worldQuery.toLowerCase())).map(w => `<div class="world-row">
          <span class="world-thumb">${art(w.art)}</span>
          <div class="world-main">
            <span class="world-name">${w.name}</span>
            <span class="world-desc">${w.desc}</span>
          </div>
          <div class="world-meta">
            <span class="meta-col"><span class="kicker">LAST PLAYED</span><b>${w.played}</b></span>
            <span class="meta-col"><span class="kicker">GAME MODE</span><b>${w.mode}</b></span>
          </div>
          <div class="world-actions">
            <button class="icon-btn icon-btn--boxed" onclick="openDialog('worldMenu')">${icon('dots')}</button>
          </div>
        </div>`).join('')}
      </div>
      <div class="world-foot">
        ${btn('New World', { iconLeft: 'plus', action: "toast('Creating a new world')", size: 'lg' })}
        <span class="kicker">SAME WORLD. HIGHER HORIZONS.</span>
      </div>`,
  });
};
