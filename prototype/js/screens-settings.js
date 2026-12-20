/* AERIX — settings screens */

const SETTINGS_NAV = [
  ['general', 'General', 'gear'],
  ['instances', 'Game Instances', 'gamepad'],
  ['video', 'Video & Performance', 'monitor'],
  ['java', 'Java & Memory', 'chip'],
  ['controls', 'Controls', 'target'],
  ['appearance', 'Appearance', 'palette'],
  ['downloads', 'Downloads', 'download'],
  ['accountsPage', 'Accounts', 'user'],
  ['experimental', 'Experimental', 'sparkles'],
  ['advanced', 'Advanced', 'sliders'],
];

function settingsSubnav(active) {
  return `<aside class="subnav">
    ${SETTINGS_NAV.map(([id, label, ic]) => `<button class="subnav-item ${active === id ? 'is-active' : ''}" data-nav="${id}">${icon(ic)}<span>${label}</span></button>`).join('')}
  </aside>`;
}

function settingsTopbar(title, { back = false } = {}) {
  return `${back ? `<button class="topbar-back" data-nav="settings">${icon('arrowLeft')}</button>
      <span class="topbar-title--sm">SETTINGS</span><div class="topbar-divider"></div>` : ''}
    ${title ? `<span class="topbar-title">${title}</span>` : ''}
    <div class="topbar-split">
      <span class="kicker" style="letter-spacing:.24em">AERIX</span>
      <span class="topbar-divider"></span>
      <span class="kicker" style="letter-spacing:.22em;max-width:200px;text-align:right;line-height:1.9">IDEAS TODAY. A BRIGHTER TOMORROW.</span>
    </div>`;
}

function settingsPage({ active, title, back = true, content, topbarTitle = '' }) {
  return shell({
    active: 'settings',
    topbar: settingsTopbar('', { back }),
    content: `<div class="settings-body">
      ${settingsSubnav(active)}
      <div class="settings-pane scroll">${content}</div>
    </div>`,
  });
}

/* ---------------- settings hub ---------------- */
SCREENS.settings = () => {
  const prefs = [
    ['video', 'monitor', 'Video', 'Adjust resolution, renderer, and graphics settings'],
    ['java', 'chip', 'Java & Memory', 'Configure Java runtime and memory allocation'],
    ['controls', 'gamepad', 'Controls', 'Customize touch controls, gamepad and input settings'],
    ['experimental', 'sparkles', 'Experimental', 'Access beta features and advanced options'],
    ['general', 'sliders', 'General', 'Language, updates, and other launcher settings'],
  ];
  return shell({
    active: 'settings',
    topbar: `<span class="topbar-title">SETTINGS</span>
      <div class="topbar-split">${accountChip()}</div>`,
    content: `<div style="display:flex;align-items:center;padding:4px 0 16px">
        <span class="kicker" style="letter-spacing:.24em">LAUNCHER PREFERENCES</span>
      </div>
      <div class="pref-list">
        ${prefs.map(([id, ic, label, desc], i) => `<button class="pref-row ${i === 0 ? 'is-active' : ''}" data-nav="${id}">
          <span class="pref-ico">${icon(ic)}</span>
          <span class="pref-copy"><span class="pref-title">${label}</span><span class="pref-desc">${desc}</span></span>
          ${icon('chevronRight', 'arrow-go')}
        </button>`).join('')}
      </div>
      <div class="settings-foot"><span>AERIX Launcher v0.3.1</span><span class="right">PLAY FURTHER</span></div>`,
  });
};

/* ---------------- video ---------------- */
SCREENS.video = () => settingsPage({
  active: 'video', title: 'VIDEO', topbarTitle: 'VIDEO',
  content: `<div class="pane-head">
      <h2 class="pane-title">Video</h2>
      <p class="pane-sub">Adjust display and graphics settings for the best experience.</p>
    </div>
    <div class="set-card">
      ${settingRow({ iconName: 'monitor', title: 'Resolution', desc: 'Select the display resolution.',
        control: select({ id: 'vRes', options: ['1280 x 720', '1920 x 1080', '2560 x 1440'], value: S.video.resolution, width: 260, action: 'setVideo' }) })}
      ${settingRow({ iconName: 'chip', title: 'Renderer', desc: 'Choose the graphics renderer.',
        control: select({ id: 'vRen', options: ['Vulkan (Recommended)', 'OpenGL', 'GL4ES'], value: S.video.renderer, width: 260, action: 'setVideo' }) })}
      ${settingRow({ iconName: 'expand', title: 'Fullscreen', desc: 'Run the game in fullscreen mode.',
        control: `${S.video.fullscreen ? '<span class="hint">On</span>' : '<span class="hint">Off</span>'}${switchCtl(S.video.fullscreen, 'toggleVideo(\'fullscreen\')')}` })}
      ${settingRow({ iconName: 'bar', title: 'Frame Rate', desc: 'Set the maximum frame rate (FPS).',
        cls: 'setting-row--slider',
        control: `${slider({ id: 'fps', min: 30, max: 144, step: 6, value: S.video.fps, outId: 'fpsOut', suffix: ' FPS',
          ticks: [{ value: 30, label: '30' }, { value: 60, label: '60' }, { value: 90, label: '90' }, { value: 120, label: '120' }, { value: 144, label: '144' }],
          action: 'slideVideo' })}<span class="value-chip" id="fpsOut">${S.video.fps} FPS</span>` })}
      ${settingRow({ iconName: 'image', title: 'Visual Quality', desc: 'Adjust overall visual quality.',
        control: select({ id: 'vQuality', options: ['High', 'Medium', 'Low', 'Ultra'], value: S.video.quality, width: 260, action: 'setVideo' }) })}
      ${settingRow({ iconName: 'cube', title: 'Render Distance', desc: 'Set the world render distance.',
        cls: 'setting-row--slider',
        control: `${slider({ id: 'distance', min: 4, max: 24, step: 2, value: S.video.distance, outId: 'distOut', suffix: ' chunks',
          ticks: [{ value: 4, label: '4' }, { value: 8, label: '8' }, { value: 12, label: '12' }, { value: 16, label: '16' }, { value: 24, label: '24' }],
          action: 'slideVideo' })}<span class="value-chip" id="distOut">${S.video.distance} chunks</span>` })}
    </div>
    <div class="settings-foot"><span class="kicker">PLAY MORE. YOUR WAY.</span><span class="right">A HIGHER PLAYGROUND</span></div>`,
});

/* ---------------- java & memory ---------------- */
SCREENS.java = () => settingsPage({
  active: 'java', title: 'JAVA & MEMORY', topbarTitle: 'JAVA & MEMORY',
  content: `<div class="pane-head">
      <h2 class="pane-title">Java & Memory</h2>
      <p class="pane-sub">Choose the runtime that launches the game and how much memory it may use.</p>
    </div>
    <div class="set-card">
      <div class="card-title-row">${icon('chip')}<span class="set-card-title">Java Runtime</span></div>
      <div class="set-card-desc">Select the Java version to use for launching the game.</div>
      ${settingRow({ title: 'Java Runtime', desc: 'Bundled and system runtimes are detected automatically.',
        control: select({ id: 'javaRuntime', options: ['AERIX Runtime (Java 21 LTS)', 'Java 17 (system)', 'Java 8 (legacy)'], value: S.java.runtime, width: 300, action: 'setJava' }) })}
      ${settingRow({ title: 'Custom Java runtime', desc: 'Specify a custom Java executable instead of the bundled runtime.',
        control: `<label class="checkbox-row ${S.java.custom ? 'is-on' : ''}" style="margin:0;width:280px;height:40px" onclick="toggleJava('custom')">
          <span class="checkbox ${S.java.custom ? 'is-on' : ''}">${icon('check')}</span><span>Use custom runtime</span></label>
          <button class="btn btn--ghost btn--sm" style="height:40px">Browse</button>` })}
    </div>
    <div class="set-card">
      <div class="card-title-row">${icon('chip')}<span class="set-card-title">Memory Allocation</span></div>
      <div class="set-card-desc">Allocate RAM for the game instance.</div>
      <div style="display:flex;align-items:center;gap:20px;padding-top:14px">
        <div style="flex:1">
          ${slider({ id: 'mem', min: 1, max: 16, step: 1, value: S.java.mem, outId: 'memOut', suffix: ' GB', action: 'slideJava', right: '' })}
          <div class="mem-scale"><span>1 GB</span><span>16 GB</span></div>
        </div>
        <span class="value-chip" id="memOut" style="min-width:74px;height:44px;font-size:14px">${S.java.mem} GB</span>
      </div>
      ${settingRow({ title: 'Automatic memory allocation', desc: 'Let AERIX determine the best memory settings based on your system.',
        control: `<label class="checkbox-row ${S.java.auto ? 'is-on' : ''}" style="margin:0;height:40px" onclick="toggleJava('auto')">
          <span class="checkbox ${S.java.auto ? 'is-on' : ''}">${icon('check')}</span><span>Automatic</span></label>` })}
    </div>
    <div class="set-card">
      <div class="card-title-row">${icon('code')}<span class="set-card-title">JVM Arguments</span></div>
      <div class="set-card-desc">Additional arguments passed to the Java Virtual Machine.</div>
      <div style="padding-top:12px">
        <textarea class="textarea" rows="4" oninput="setJavaArgs(this.value)">${S.java.args}</textarea>
        <div class="hint" style="margin-top:8px">One argument per line. Commonly used for performance tuning.</div>
      </div>
    </div>
    <div class="save-bar">${btn('Save Changes', { wide: true, action: "toast('Java & memory settings saved')" })}</div>`,
});

/* ---------------- controls ---------------- */
SCREENS.controls = () => settingsPage({
  active: 'controls', title: 'CONTROLS', topbarTitle: 'CONTROLS',
  content: `<div class="pane-head" style="display:flex;align-items:flex-end;gap:20px">
      <div><h2 class="pane-title" style="font-size:26px;letter-spacing:.14em;text-transform:uppercase">Controls</h2>
        <div class="kicker" style="margin-top:10px;letter-spacing:.24em">KEYBOARD · MOUSE · CONTROLLER · TOUCH</div></div>
      <div style="margin-left:auto">${btn('Edit bindings', { variant: 'ghost', action: "openDialog('controlButton')" })}</div>
    </div>
    <span class="section-label">Keyboard bindings</span>
    <div class="set-card" style="padding:0 22px">
      ${DATA.controls.map(c => `<div class="setting-row">
        <span class="setting-copy"><span class="setting-title">${c.action}</span></span>
        <div class="setting-control">
          <button class="value-chip" style="min-width:110px;height:38px;justify-content:center" onclick="openDialog('controlButton')">${c.key}</button>
          <button class="icon-btn icon-btn--boxed" onclick="openDialog('controlButton')">${icon('edit')}</button>
        </div>
      </div>`).join('')}
    </div>
    <span class="section-label">Touch controls</span>
    <div class="set-card">
      ${settingRow({ iconName: 'touch', title: 'Touch control preset', desc: 'Optimized layouts for different play styles.',
        control: `<button class="btn btn--ghost" style="height:44px;min-width:170px;justify-content:space-between" onclick="openDialog('controlPreset')">
          ${S.controls.preset}${icon('chevronDown')}</button>` })}
      ${settingRow({ iconName: 'mouse', title: 'Pointer speed', desc: 'Adjust in-game pointer sensitivity.',
        control: `<button class="btn btn--ghost" style="height:44px;min-width:150px;justify-content:space-between" onclick="openDialog('speed')">
          ${S.controls.speed.toFixed(2)}x${icon('chevronRight')}</button>` })}
      ${settingRow({ iconName: 'target', title: 'Invert Y-Axis', desc: 'Reverse vertical look direction.',
        control: `<span class="hint">Off</span>${switchCtl(false, "toast('Invert Y-axis toggled')")}` })}
      ${settingRow({ iconName: 'mouse', title: 'Raw input', desc: 'Use unaccelerated mouse input.',
        control: `${switchCtl(true, "toast('Raw input toggled')")}` })}
    </div>
    <span class="section-label">Controller</span>
    <div class="set-card">
      ${settingRow({ iconName: 'gamepad', title: 'Controller mapping', desc: 'Adjust your controller layout.',
        control: `<button class="btn btn--ghost" style="height:44px;min-width:210px;justify-content:space-between" data-nav="gamepad">
          Default (AERIX)${icon('chevronRight')}</button>` })}
    </div>
    <div class="settings-foot"><span class="kicker">PLAY · EXPLORE · BELONG</span><span class="right">A HIGHER PLAYGROUND</span></div>`,
});

/* ---------------- experimental + general (two cards) ---------------- */
SCREENS.experimental = () => shell({
  active: 'settings',
  topbar: settingsTopbar('MORE SETTINGS', { back: false }),
  content: `<div class="two-col" style="flex:1;align-content:start;padding-top:8px">
    <div class="set-card" style="margin:0;padding:24px">
      <div class="card-title-row" style="flex-direction:column;align-items:flex-start;gap:4px;margin-bottom:14px">
        <span class="kicker" style="letter-spacing:.26em">AERIX</span>
        <span style="font-size:20px;letter-spacing:.2em;text-transform:uppercase">Experimental</span>
      </div>
      <p class="set-card-desc" style="font-size:12.5px;margin-bottom:8px">Try emerging features that are still in development. These may change, break, or be removed at any time.</p>
      ${settingRow({ title: 'Multimodal Understanding', desc: 'Enable experimental image and file understanding capabilities.',
        control: switchCtl(S.experimental.multimodal, "toggleExperimental('multimodal')") })}
      ${settingRow({ title: 'Advanced Reasoning (Preview)', desc: 'Use an experimental reasoning model for more complex tasks.',
        control: switchCtl(S.experimental.reasoning, "toggleExperimental('reasoning')") })}
      <div class="offline-note" style="margin-top:16px;align-items:flex-start;padding:16px">
        ${icon('warning')}
        <span><b style="color:var(--text);font-weight:500;display:block;margin-bottom:4px">Experimental features may be unstable</b>
        They can produce unexpected results, may be less reliable, and could affect your experience. Use with caution.</span>
      </div>
    </div>
    <div class="set-card" style="margin:0;padding:24px">
      <div style="font-size:20px;letter-spacing:.2em;text-transform:uppercase;margin-bottom:10px">General</div>
      <p class="set-card-desc" style="font-size:12.5px;margin-bottom:12px">Manage your app preferences and device settings.</p>
      ${settingRow({ iconName: 'globe', title: 'Language', desc: 'Choose your preferred language.',
        control: select({ id: 'lang', options: ['English (US)', 'English (UK)', 'Русский', 'Español', 'हिन्दी'], value: S.general.lang, width: 190, action: 'setGeneral' }) })}
      ${settingRow({ iconName: 'bell', title: 'Notifications', desc: 'Get updates about new features, product news, and important alerts.',
        control: switchCtl(S.general.notifications, "toggleGeneral('notifications')") })}
      ${settingRow({ iconName: 'folder', title: 'Storage Location', desc: 'Choose where app data and downloads are stored.',
        control: select({ id: 'storage', options: ['On This Device', 'SD Card', 'Custom...'], value: S.general.storage, width: 190, action: 'setGeneral' }) })}
      ${settingRow({ iconName: 'info', title: 'App Version', desc: 'You are up to date.',
        control: '<span class="hint">1.2.0 (Build 3187)</span>' })}
    </div>
  </div>
  <div class="settings-foot" style="padding-left:4px"><span class="kicker">AERIX</span><span class="kicker" style="margin-left:auto">IDEAS TODAY. A BRIGHTER TOMORROW.</span></div>`,
});

/* ---------------- general / miscellaneous ---------------- */
SCREENS.general = () => shell({
  active: 'settings',
  topbar: settingsTopbar('SETTINGS', { back: false }),
  content: `<div class="settings-body">
    ${`<aside class="subnav">
      ${[['general', 'General', 'gear'], ['accountsPage', 'Account', 'user'], ['appearance', 'Appearance', 'monitor'],
         ['advanced', 'Data & Sync', 'folder'], ['advanced', 'Security', 'lock'], ['experimental', 'Notifications', 'bell'],
         ['advanced', 'About', 'info']].map(([id, label, ic], i) =>
        `<button class="subnav-item ${i === 0 ? 'is-active' : ''}" data-nav="${id}">${icon(ic)}<span>${label}</span></button>`).join('')}
    </aside>`}
    <div class="settings-pane scroll">
      <div class="pane-head">
        <h2 class="pane-title">General / Miscellaneous</h2>
        <p class="pane-sub">Language, preferences, storage, and other app settings.</p>
      </div>
      <span class="section-label" style="margin-top:0">Language</span>
      <div class="set-card" style="padding:0 22px">
        ${settingRow({ iconName: 'globe', title: 'Language', desc: 'Select your preferred app language.',
          control: select({ id: 'lang2', options: ['English (US)', 'English (UK)', 'Русский', 'Español'], value: S.general.lang, width: 230, action: 'setGeneral' }) })}
      </div>
      <span class="section-label">Notifications</span>
      <div class="set-card" style="padding:0 22px">
        ${settingRow({ iconName: 'bell', title: 'Notification preferences', desc: "Choose what you'd like to be notified about.",
          control: `<button class="pill" onclick="toast('Notification settings')">Manage ${icon('chevronRight')}</button>` })}
      </div>
      <span class="section-label">Storage</span>
      <div class="set-card" style="padding:0 22px">
        ${settingRow({ iconName: 'folder', title: 'Storage location', desc: 'Set where app data and files are stored.',
          control: `<div style="display:flex;gap:10px;align-items:center"><span class="value-chip" style="min-width:220px;height:40px;justify-content:flex-start;color:var(--muted)">/Users/AERIX/Data</span>
            <button class="btn btn--ghost btn--sm" style="height:40px" onclick="go('filebrowser')">Browse</button></div>` })}
        ${settingRow({ iconName: 'trash', title: 'Clear cache', desc: 'Remove temporary files to free up space.',
          control: `<button class="btn btn--dark btn--sm" style="height:40px" onclick="toast('Cache cleared')">Clear Cache</button>` })}
      </div>
      <span class="section-label">Migration</span>
      <div class="set-card" style="padding:0 22px">
        ${settingRow({ iconName: 'swap', title: 'Migration info', desc: 'Learn about importing data from other apps.',
          control: `<button class="pill" onclick="toast('Migration details')">View Details ${icon('chevronRight')}</button>` })}
      </div>
      <span class="section-label">App information</span>
      <div class="set-card" style="padding:0 22px">
        ${settingRow({ iconName: 'info', title: 'App version', desc: "You're using the latest version.",
          control: '<span class="hint">1.4.2 (Build 3187)</span>' })}
        ${settingRow({ iconName: 'file', title: 'Privacy policy', desc: 'Read how we protect your data.',
          control: `<button class="pill" onclick="toast('Privacy policy')">View Policy ${icon('chevronRight')}</button>` })}
      </div>
      <div class="settings-foot"><span class="kicker">SIMPLE TOOLS. A BRIGHTER TOMORROW.</span></div>
    </div>
  </div>`,
});

/* ---------------- appearance / instances / downloads / advanced stubs ---------------- */
SCREENS.appearance = () => settingsPage({
  active: 'appearance', title: 'APPEARANCE', topbarTitle: 'APPEARANCE',
  content: `<div class="pane-head"><h2 class="pane-title">Appearance</h2>
      <p class="pane-sub">Make AERIX feel like yours. Accent colour, density and background art.</p></div>
    <div class="set-card">
      ${settingRow({ iconName: 'palette', title: 'Accent colour', desc: 'Used for highlights, focus states and primary actions.',
        control: `<button class="btn btn--ghost" style="height:44px;min-width:170px;justify-content:space-between" onclick="openDialog('colorpicker')">
          <span style="display:flex;align-items:center;gap:10px"><span style="width:16px;height:16px;border-radius:4px;background:#D9D7D2"></span>#D9D7D2</span>${icon('chevronRight')}</button>` })}
      ${settingRow({ iconName: 'grid', title: 'Interface density', desc: 'How much content fits on screen.',
        control: select({ id: 'density', options: ['Comfortable', 'Compact', 'Spacious'], value: 'Comfortable', width: 210, action: 'setSimple' }) })}
      ${settingRow({ iconName: 'image', title: 'Background art', desc: 'Atmospheric art behind the dashboard.',
        control: switchCtl(true, "toast('Background art toggled')") })}
      ${settingRow({ iconName: 'moon', title: 'Reduce motion', desc: 'Limit animations across the launcher.',
        control: switchCtl(false, "toast('Reduced motion toggled')") })}
    </div>
    <div class="settings-foot"><span class="kicker">BUILD BEAUTIFUL FASTER</span><span class="right">AERIX</span></div>`,
});

SCREENS.instances = () => settingsPage({
  active: 'instances', title: 'GAME INSTANCES', topbarTitle: 'GAME INSTANCES',
  content: `<div class="pane-head"><h2 class="pane-title">Game Instances</h2>
      <p class="pane-sub">Which instance AERIX should launch, and how instances share game data.</p></div>
    <div class="set-card" style="padding:0 22px">
      ${settingRow({ iconName: 'cube', title: 'Default instance', desc: 'Launched when you press play on the dashboard.',
        control: select({ id: 'defInst', options: DATA.instances.map(i => i.name), value: DATA.instances[0].name, width: 250, action: 'setSimple' }) })}
      ${settingRow({ iconName: 'layers', title: 'Shared game data', desc: 'Share saves, resource packs and other data between instances.',
        control: switchCtl(false, "toast('Shared game data toggled')") })}
      ${settingRow({ iconName: 'download', title: 'Auto-update loaders', desc: 'Install mod loader updates automatically when available.',
        control: switchCtl(true, "toast('Auto-update toggled')") })}
    </div>
    <div class="save-bar">${btn('Save Changes', { wide: true, action: "toast('Instance preferences saved')" })}</div>`,
});

SCREENS.downloads = () => settingsPage({
  active: 'downloads', title: 'DOWNLOADS', topbarTitle: 'DOWNLOADS',
  content: `<div class="pane-head"><h2 class="pane-title">Downloads</h2>
      <p class="pane-sub">Bandwidth, concurrency and where downloads are cached.</p></div>
    <div class="set-card" style="padding:0 22px">
      ${settingRow({ iconName: 'wifi', title: 'Download over mobile data', desc: 'Allow large game and mod downloads on cellular networks.',
        control: switchCtl(false, "toast('Mobile downloads toggled')") })}
      ${settingRow({ iconName: 'sort', title: 'Concurrent downloads', desc: 'Number of files fetched in parallel.',
        control: select({ id: 'concurrency', options: ['4 files', '8 files', '12 files'], value: '8 files', width: 170, action: 'setSimple' }) })}
      ${settingRow({ iconName: 'folder', title: 'Download folder', desc: 'Where archives are stored before install.',
        control: `<button class="btn btn--ghost btn--sm" style="height:40px" onclick="go('filebrowser')">/AERIX/cache</button>` })}
    </div>
    <div class="settings-foot"><span class="kicker">AERIX LAUNCHER</span><span class="right">PLAY FURTHER</span></div>`,
});

SCREENS.advanced = () => settingsPage({
  active: 'advanced', title: 'ADVANCED', topbarTitle: 'ADVANCED',
  content: `<div class="pane-head"><h2 class="pane-title">Advanced</h2>
      <p class="pane-sub">Diagnostics, logs and experimental environment variables.</p></div>
    <div class="set-card" style="padding:0 22px">
      ${settingRow({ iconName: 'file', title: 'Share logs', desc: 'Package launcher and game logs for support.',
        control: `<button class="btn btn--ghost btn--sm" style="height:40px" onclick="toast('Logs packaged')">Share logs</button>` })}
      ${settingRow({ iconName: 'code', title: 'Debug mode', desc: 'Show verbose output in the launcher console.',
        control: switchCtl(false, "toast('Debug mode toggled')") })}
      ${settingRow({ iconName: 'refresh', title: 'Reset launcher', desc: 'Restore defaults — instances and worlds are kept.',
        control: `<button class="btn btn--dark btn--sm" style="height:40px" onclick="go('deleteconfirm')">Reset…</button>` })}
    </div>
    <div class="settings-foot"><span class="kicker">PRECISION BUILDS BETTER PLAY</span></div>`,
});
