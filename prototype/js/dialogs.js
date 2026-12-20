/* AERIX — modal dialogs */
window.DIALOGS = {};
window.DIALOG_CLASS = {};

function dlg({ title, sub, body, footer, size = '', titleClass = '' }) {
  return `<div class="dialog ${size}">
    <div class="dialog-head">
      <div class="dialog-head-text">
        <h2 class="dialog-title ${titleClass}">${title}</h2>
        ${sub ? `<p class="dialog-sub">${sub}</p>` : ''}
      </div>
      <button class="icon-btn dialog-close" onclick="closeDialog()">${icon('close')}</button>
    </div>
    <div class="dialog-body scroll">${body}</div>
    ${footer ? `<div class="dialog-foot">${footer}</div>` : ''}
  </div>`;
}

/* ---------- version picker ---------- */
DIALOGS.versions = () => dlg({
  title: 'Select game version',
  sub: 'Choose the version you want to play.',
  size: 'dialog--wide',
  body: `<div class="dlg-search"><label class="search">${icon('search')}
      <input placeholder="Search versions..." value="${S.versionQuery}" oninput="setVersionQuery(this.value)" /></label></div>
    <div class="dlg-list" style="padding-bottom:8px">
      ${DATA.versions.map((g, gi) => `<div class="vgroup ${S.versionOpen.includes(g.group) ? 'is-open' : ''}">
        <button class="vgroup-head" onclick="toggleVersionGroup('${g.group}')">
          ${icon('chevronRight')}<b>${g.group}</b><span class="vgroup-count">${g.items.length} versions</span>
        </button>
        <div class="vgroup-body">
          ${g.items.filter(v => !S.versionQuery || v.v.includes(S.versionQuery)).map(v => `<button class="vrow ${S.pickedVersion === v.v ? 'is-selected' : ''}" onclick="pickVersion('${v.v}')">
            <span class="vrow-ver">${v.v}</span>
            <span class="vrow-date">${v.date}</span>
            <span class="vrow-note">${v.note}</span>
            ${S.pickedVersion === v.v ? icon('check') : ''}
          </button>`).join('')}
        </div>
      </div>`).join('')}
    </div>`,
  footer: `${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
    ${btn('Select', { action: "applyVersion()" })}`,
});

/* ---------- generic menus ---------- */
function menuDialog(title, sub, items) {
  return dlg({
    title, sub, size: 'dialog--narrow',
    body: `<div class="list" style="padding-bottom:8px">
      ${items.map(([ic, label, hint]) => `<button class="setting-row" style="width:100%;text-align:left" onclick="closeDialog();toast('${label.replace(/'/g, "\\'")}')">
        <span class="setting-ico">${icon(ic)}</span>
        <span class="setting-copy"><span class="setting-title">${label}</span>${hint ? `<span class="setting-desc">${hint}</span>` : ''}</span>
        ${icon('chevronRight', 'arrow-go')}
      </button>`).join('')}
    </div>`,
    footer: btn('Close', { variant: 'ghost', action: 'closeDialog()' }),
  });
}
DIALOGS.instanceMenu = () => menuDialog('Instance options', DATA.instances[S.instance].name, [
  ['play', 'Launch instance', 'Start Minecraft with this profile'],
  ['edit', 'Edit instance', 'Name, icon, memory and renderer'],
  ['folder', 'Open game directory', DATA.instances[S.instance].name.replace(/ /g, '')],
  ['copy', 'Duplicate instance', 'Create a copy of this profile'],
  ['trash', 'Delete instance', 'Removes local files permanently'],
]);
DIALOGS.worldMenu = () => menuDialog('World options', 'Oak Valley', [
  ['play', 'Play world', 'Launch the selected instance'],
  ['edit', 'Rename world', 'Change the display name'],
  ['copy', 'Duplicate world', 'Copy saves to a new world'],
  ['share', 'Export world', 'Save a .zip archive'],
  ['trash', 'Delete world', 'Removes the world save folder'],
]);
DIALOGS.packMenu = () => menuDialog('Resource pack', 'Classic Textures v1.4.0', [
  ['arrowRight', 'Move to top', 'Highest priority'],
  ['arrowLeft', 'Move to bottom', 'Lowest priority'],
  ['edit', 'Edit pack metadata', 'Name, description, icon'],
  ['share', 'Export pack', 'Save as .zip'],
  ['trash', 'Disable pack', 'Remove from active list'],
]);

/* ---------- delete confirm ---------- */
DIALOGS.deleteconfirm = () => `<div class="confirm">
  <div class="dlg-hero-ico">${icon('trash')}</div>
  <h2 class="confirm-title">Delete instance?</h2>
  <p class="confirm-text"><b>“${DATA.instances[S.instance].name}”</b> and its local files will be permanently removed from AERIX.</p>
  <div class="confirm-foot">
    ${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
    ${btn('Delete', { variant: 'danger', action: "closeDialog();toast('Instance deleted')" })}
  </div>
</div>`;

/* ---------- pointer speed ---------- */
DIALOGS.speed = () => dlg({
  title: 'Pointer speed',
  sub: 'Adjust in-game pointer sensitivity',
  size: 'dialog--narrow',
  body: `<div class="speed-value" id="speedOut">${S.speed.toFixed(2)}x</div>
    <div class="speed-row">
      <button class="speed-step" onclick="stepSpeed(-0.25)">${icon('minus')}</button>
      ${slider({ id: 'speed', min: 0.25, max: 2, step: 0.25, value: S.speed, outId: 'speedOut', suffix: 'x', action: 'slideSpeed',
        ticks: [0.25, 0.5, 0.75, 1, 1.25, 1.5, 2].map(v => ({ value: v, label: v.toFixed(2) })) })}
      <button class="speed-step" onclick="stepSpeed(0.25)">${icon('plus')}</button>
    </div>
    <div style="height:10px"></div>`,
  footer: `${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
    ${btn('Apply', { action: "applySpeed()" })}`,
});

/* ---------- edit control button ---------- */
DIALOGS.controlButton = () => dlg({
  title: 'Edit control',
  sub: 'Choose an action and assign your preferred input.',
  size: 'dialog--wide',
  body: `<div style="display:flex;gap:20px">
    <div style="flex:1">
      <span class="kicker" style="color:var(--text);letter-spacing:.06em;font-size:12px">Action</span>
      <div style="margin-top:10px">${select({ id: 'ctrlAction', options: DATA.controls.map(c => c.action), value: S.controlAction, width: 0, action: 'setControlAction' })}</div>
      <div class="hint" style="margin-top:8px">${S.controlAction === 'Jump' ? 'Makes your character jump.' : 'Triggers the ' + S.controlAction.toLowerCase() + ' action in game.'}</div>
    </div>
    <div style="width:150px;flex:none">
      <span class="kicker" style="font-size:11px;letter-spacing:.06em">Icon preview</span>
      <div class="crop-box" style="height:112px;display:grid;place-items:center;margin-top:10px;color:var(--cream)">
        ${icon(S.controlAction === 'Jump' ? 'play' : 'target')}
      </div>
    </div>
  </div>
  <span class="kicker" style="display:block;margin:20px 0 10px;font-size:12px;color:var(--text);letter-spacing:.06em">Button binding</span>
  <div class="radio-cards">
    <div class="radio-card is-on" style="height:60px">
      <span class="glyph glyph--wide" style="border:0">${icon('keyboard')}</span>
      <span class="value-chip" style="min-width:78px">${S.controlKey}</span>
      <span class="radio-card-desc" style="margin-left:auto">Keyboard (Primary)</span>
    </div>
    <div class="radio-card" style="height:60px">
      <span class="glyph" style="border:0;color:var(--dim)">${icon('gamepad')}</span>
      <span class="hint" style="margin-left:auto">Not Bound</span>
    </div>
  </div>
  <div style="display:flex;align-items:center;gap:16px;padding:22px 0 8px">
    <div style="flex:1">
      <div style="font-size:12.5px">Hold behavior</div>
      <div class="hint">Trigger the action only while the input is held down.</div>
    </div>
    ${switchCtl(S.controlHold, "toggleControlHold()")}
    <span class="hint">Hold to perform</span>
  </div>`,
  footer: `${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
    ${btn('Save', { action: "closeDialog();toast('Binding saved')" })}`,
});

/* ---------- control preset ---------- */
function touchLayoutPreview() {
  return `<svg viewBox="0 0 340 190" fill="none">
    <rect x="10" y="14" width="26" height="26" rx="4" stroke="#6E6A62" stroke-width="1.2"/>
    <path d="M18 27h10M23 22v10" stroke="#8E8A82" stroke-width="1.2"/>
    <rect x="304" y="14" width="26" height="26" rx="4" stroke="#6E6A62" stroke-width="1.2"/>
    <path d="M311 22h12M311 27h12M311 32h12" stroke="#8E8A82" stroke-width="1.2"/>
    <circle cx="76" cy="104" r="46" stroke="#BDB6A8" stroke-width="1.3"/>
    <circle cx="76" cy="104" r="18" fill="#1E1E21" stroke="#6E6A62"/>
    <path d="M76 62l6 10h-12z" fill="#BDB6A8"/><path d="M76 146l6-10h-12z" fill="#BDB6A8"/>
    <path d="M34 104l10-6v12z" fill="#BDB6A8"/><path d="M118 104l-10-6v12z" fill="#BDB6A8"/>
    <circle cx="256" cy="120" r="20" stroke="#BDB6A8" stroke-width="1.3"/>
    <path d="M250 126 262 108" stroke="#BDB6A8" stroke-width="2"/>
    <circle cx="302" cy="120" r="20" stroke="#BDB6A8" stroke-width="1.3"/>
    <circle cx="302" cy="120" r="6" stroke="#BDB6A8"/>
    <circle cx="256" cy="64" r="18" stroke="#BDB6A8" stroke-width="1.3"/><path d="M256 54l5 9h-10z" fill="#BDB6A8"/>
    <circle cx="256" cy="172" r="18" stroke="#BDB6A8" stroke-width="1.3"/><path d="M256 182l5-9h-10z" fill="#BDB6A8"/>
    <g stroke="#6E6A62" stroke-width="1.2">
      <rect x="130" y="150" width="20" height="20" rx="3"/><rect x="154" y="150" width="20" height="20" rx="3"/>
      <rect x="178" y="150" width="20" height="20" rx="3"/><rect x="202" y="150" width="20" height="20" rx="3"/>
      <rect x="226" y="150" width="20" height="20" rx="3"/><rect x="250" y="150" width="12" height="20" rx="3"/>
    </g>
  </svg>`;
}
DIALOGS.controlPreset = () => dlg({
  title: 'Control preset · Survival 1.21.4',
  size: 'dialog--wide',
  body: `<div class="cp-controls">
    <div class="cp-preset-left">
      <span class="kicker" style="font-size:10px">SELECT PRESET</span>
      ${select({ id: 'preset', options: ['Compact Touch', 'Classic', 'Split Touch', 'Gamepad'], value: S.presetName, width: 0, action: 'setPreset' })}
      <span class="kicker" style="font-size:10px;margin-top:6px">PREVIEW</span>
      <div class="cp-preview">${touchLayoutPreview()}</div>
    </div>
    <div class="cp-actions">
      <span class="kicker" style="font-size:10px">ACTIONS</span>
      ${[['edit', 'Edit preset', 'Adjust layout and settings'], ['copy', 'Duplicate preset', 'Create a copy'],
         ['star', 'Set as default', 'Use for new profiles']].map(([ic, t, d]) =>
        `<button class="cp-action" onclick="toast('${t}')">${icon(ic)}
          <span class="cp-action-copy">${t}<span>${d}</span></span>${icon('chevronRight', 'chev')}</button>`).join('')}
      <div class="cp-meta">
        <div class="cp-meta-line"><span>Type</span><b>Touch</b></div>
        <div class="cp-meta-line"><span>Last modified</span><b>Apr 27, 2025, 14:32</b></div>
        <div class="cp-meta-line"><span>Layout size</span><b>Compact</b></div>
        <div class="cp-meta-line"><span>Version</span><b>1.21.4</b></div>
      </div>
    </div>
  </div>`,
  footer: `${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
    ${btn('Save', { action: "closeDialog();toast('Control preset saved')" })}`,
});

/* ---------- cropper ---------- */
DIALOGS.cropper = () => dlg({
  title: 'Crop profile image',
  sub: 'Adjust the image to frame your profile photo',
  size: 'dialog--wide',
  body: `<div class="crop-body">
    <div class="crop-stage">
      <div class="crop-frame">
        <div class="art art--portrait" style="--zoom:${S.cropZoom / 100};transform:rotate(${S.cropRotate}deg) scale(${S.cropZoom / 100})"></div>
        <div class="crop-grid">
          <span class="crop-handle tl"></span><span class="crop-handle tr"></span>
          <span class="crop-handle bl"></span><span class="crop-handle br"></span>
        </div>
      </div>
    </div>
    <div class="crop-side">
      <div class="crop-box">
        <div class="crop-box-head"><span>ZOOM</span><b>${S.cropZoom}%</b></div>
        <div style="display:flex;align-items:center;gap:10px">
          <button class="speed-step" style="width:32px;height:32px" onclick="stepCropZoom(-10)">${icon('minus')}</button>
          ${slider({ id: 'cropZoom', min: 100, max: 250, step: 5, value: S.cropZoom, outId: 'cropZoomOut', suffix: '%', action: 'slideCrop' })}
          <button class="speed-step" style="width:32px;height:32px" onclick="stepCropZoom(10)">${icon('plus')}</button>
        </div>
      </div>
      <div class="crop-box">
        <div class="crop-box-head"><span>ROTATE</span></div>
        <div class="crop-rotate">
          <button class="crop-btn" onclick="rotateCrop(-90)">${icon('rotateLeft')}Rotate left</button>
          <button class="crop-btn" onclick="rotateCrop(90)">${icon('rotateRight')}Rotate right</button>
        </div>
        <button class="crop-reset" onclick="resetCrop()">${icon('refresh')}Reset</button>
      </div>
    </div>
  </div>`,
  footer: `${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
    ${btn('Use image', { iconRight: 'arrowRight', action: "closeDialog();toast('Profile image updated')" })}`,
});

/* ---------- colour picker ---------- */
DIALOGS.colorpicker = () => {
  const presets = ['#141414', '#222222', '#3A3A3A', '#5D5D5D', '#8C8C8C', '#B4B4B4', '#D9D7D2', '#EAE3D6', '#F3EEDF', '#5B6C80', '#C4923F'];
  return dlg({
    title: 'Pick a color',
    size: 'dialog--wide',
    body: `<div class="cp-body">
      <div class="cp-top">
        <div class="cp-preview" style="background:${S.colorHex}"></div>
        <div class="cp-sv" style="--hue:${S.colorHue}">
          <span class="cp-sv-cursor" style="left:${S.colorX}%;top:${S.colorY}%"></span>
        </div>
        <div class="cp-hue"><span class="cp-hue-knob" style="top:${(S.colorHue / 360) * 100}%"></span></div>
      </div>
      <div style="display:flex;gap:10px;margin-top:16px">
        <input class="text-input mono" value="${S.colorHex}" oninput="setHex(this.value)" style="width:200px" />
        <button class="icon-btn icon-btn--boxed" onclick="toast('Hex copied')">${icon('copy')}</button>
        <div class="cp-alpha" style="flex:1;margin-left:14px">
          <span class="cp-alpha-knob" style="left:${S.colorAlpha}%"></span>
        </div>
      </div>
      <span class="kicker" style="display:block;margin:22px 0 10px;letter-spacing:.24em">PRESET COLORS</span>
      <div class="cp-presets">
        ${presets.map(p => `<button class="cp-swatch ${p.toLowerCase() === S.colorHex.toLowerCase() ? 'is-active' : ''}" style="background:${p}" onclick="setColor('${p}')"></button>`).join('')}
      </div>
    </div>`,
    footer: `${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
      ${btn('Apply', { action: "closeDialog();toast('Accent colour applied')" })}`,
  });
};

/* ---------- mod filters ---------- */
DIALOGS.modFilters = () => {
  const f = S.modFilters;
  return dlg({
    title: 'Filter mods',
    sub: 'Narrow down mods to find exactly what you need.',
    body: `<div style="display:flex;align-items:baseline;justify-content:space-between;margin:4px 0 10px">
      <span class="kicker" style="color:var(--text);letter-spacing:.2em;font-size:10.5px">MOD LOADER</span>
      <span class="hint">Select one or more loaders.</span>
    </div>
    ${[['Fabric', 'layers'], ['Forge', 'gear'], ['NeoForge', 'gear'], ['Quilt', 'grid']].map(([l, ic]) => `
      <button class="checkbox-row ${f.loaders.includes(l) ? 'is-on' : ''}" onclick="toggleLoader('${l}')">
        <span class="checkbox ${f.loaders.includes(l) ? 'is-on' : ''}">${icon('check')}</span>
        ${icon(ic, 'small')}<span>${l}</span>
      </button>`).join('')}
    <div style="display:flex;align-items:baseline;justify-content:space-between;margin:18px 0 10px">
      <span class="kicker" style="color:var(--text);letter-spacing:.2em;font-size:10.5px">GAME VERSION</span>
      <span class="hint">Choose the game version.</span>
    </div>
    ${select({ id: 'filterVersion', options: ['1.21.4', '1.21.1', '1.20.4', '1.20.1', '1.19.4'], value: f.version, width: 0, action: 'setFilterVersion' })}
    <div style="display:flex;align-items:baseline;justify-content:space-between;margin:18px 0 10px">
      <span class="kicker" style="color:var(--text);letter-spacing:.2em;font-size:10.5px">SORT ORDER</span>
      <span class="hint">How should results be sorted?</span>
    </div>
    ${select({ id: 'filterSort', options: ['Relevance (Default)', 'Most downloaded', 'Recently updated', 'Name (A–Z)'], value: f.sort, width: 0, action: 'setFilterSort' })}`,
    footer: `${btn('Reset', { variant: 'ghost', action: 'resetFilters()' })}
      ${btn('Apply', { action: "closeDialog();toast('Filters applied')" })}`,
  });
};

/* ---------- quick settings over game ---------- */
DIALOG_CLASS.quickSettings = 'is-game';
DIALOGS.quickSettings = () => dlg({
  title: 'AERIX · Quick settings',
  size: 'dialog--wide',
  body: `<div class="list" style="padding-bottom:4px">
    ${quickRow('monitor', 'Resolution', 'Display resolution', select({ id: 'qRes', options: ['1280 x 720', '1920 x 1080', '2560 x 1440'], value: S.quick.resolution, width: 190, action: 'setQuick' }))}
    ${quickRow('cube', 'Renderer', 'Graphics renderer', select({ id: 'qRen', options: ['GL4ES', 'Vulkan', 'OpenGL'], value: S.quick.renderer, width: 190, action: 'setQuick' }))}
    ${quickRow('mouse', 'Pointer speed', 'Touch pointer sensitivity', select({ id: 'qPtr', options: ['0.75x', '1.0x', '1.25x', '1.5x'], value: S.quick.pointer, width: 190, action: 'setQuick' }))}
    ${quickRow('touch', 'Touch controls', 'On-screen game controls', select({ id: 'qTouch', options: ['On', 'Off', 'Auto'], value: S.quick.touch, width: 190, action: 'setQuick' }))}
  </div>`,
  footer: `${btn('Full settings', { variant: 'ghost', iconLeft: 'gear', iconRight: 'chevronRight', action: "closeDialog();go('video')" })}
    ${btn('Close', { variant: 'ghost', iconLeft: 'close', action: 'closeDialog()' })}`,
});
DIALOG_CLASS.quickSettings = 'is-game';
DIALOGS.sidePanel = () => `<div class="panel">
  <div class="panel-head"><span class="panel-title">Quick settings</span>
    <button class="icon-btn" onclick="closeDialog()">${icon('close')}</button></div>
  <div class="panel-list">
    <div class="panel-tile">
      <div class="panel-tile-head">${icon('sun')}
        <span class="panel-tile-copy"><span class="panel-tile-title">Brightness</span>
          <span class="panel-tile-desc">Adjust screen brightness</span></span></div>
      <div style="display:flex;align-items:center;gap:12px">
        ${slider({ id: 'brightness', min: 0, max: 100, step: 1, value: S.brightness, outId: 'brightOut', suffix: '%', action: 'slidePanel' })}
        <span class="slider-value">${S.brightness}%</span>
      </div>
    </div>
    <div class="panel-tile">
      <div class="panel-tile-head">${icon('volume')}
        <span class="panel-tile-copy"><span class="panel-tile-title">Volume</span>
          <span class="panel-tile-desc">Adjust media volume</span></span></div>
      <div style="display:flex;align-items:center;gap:12px">
        ${slider({ id: 'volume', min: 0, max: 100, step: 1, value: S.volume, outId: 'volOut', suffix: '%', action: 'slidePanel' })}
        <span class="slider-value">${S.volume}%</span>
      </div>
    </div>
    <div class="panel-tile">
      <div class="panel-tile-head">${icon('moon')}
        <span class="panel-tile-copy"><span class="panel-tile-title">Focus mode</span>
          <span class="panel-tile-desc">Reduce distractions</span></span>
        <span style="margin-left:auto">${switchCtl(S.focus, 'toggleFocus()')}</span></div>
    </div>
  </div>
  <div class="panel-foot">
    ${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
    ${btn('Confirm', { action: "closeDialog();toast('Quick settings applied')" })}
  </div>
</div>`;
DIALOG_CLASS.sidePanel = 'is-panel';

function quickRow(ic, title, desc, control) {
  return `<div class="setting-row" style="padding:16px 0">
    <span class="setting-ico">${icon(ic)}</span>
    <span class="setting-copy"><span class="setting-title">${title}</span><span class="setting-desc">${desc}</span></span>
    <span class="setting-control">${control}</span>
  </div>`;
}

/* ---------- confirm (generic) ---------- */
DIALOGS.confirm = () => `<div class="confirm">
  <div class="dlg-hero-ico">${icon('warning')}</div>
  <h2 class="confirm-title">${S.confirmTitle || 'Are you sure?'}</h2>
  <p class="confirm-text">${S.confirmText || ''}</p>
  <div class="confirm-foot">
    ${btn('Cancel', { variant: 'ghost', action: 'closeDialog()' })}
    ${btn('Confirm', { action: "closeDialog();toast('Confirmed')" })}
  </div>
</div>`;
