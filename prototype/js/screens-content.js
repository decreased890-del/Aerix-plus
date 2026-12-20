/* AERIX — content screens: mods, modpacks, packs, files, installers */

SCREENS.mods = () => {
  const filters = S.modFilters;
  let mods = DATA.mods.filter(m => m.name.toLowerCase().includes(S.modQuery.toLowerCase()) ||
    m.desc.toLowerCase().includes(S.modQuery.toLowerCase()));
  if (S.modTab === 'installed') mods = mods.filter(m => S.installedMods.includes(m.id));
  if (filters.loaders.length) mods = mods.filter(m => filters.loaders.includes(m.loader));
  const count = filters.loaders.length ? mods.length : DATA.mods.length;
  return shell({
    active: 'mods',
    topbar: `${brandTopbar('MODS', {
      back: true,
      right: `<button class="icon-btn" data-nav="home" title="Home">${icon('home')}</button>
        <div class="topbar-divider"></div>
        ${select({ id: 'modInstance', options: ['Survival 1.21.4', 'Vanilla 1.21.4', 'Creative'], value: 'Survival 1.21.4', width: 200, action: 'setSimple' })}
        <span class="kicker" style="line-height:1.9;letter-spacing:.26em;text-align:right">PLAY<br>EXPLORE<br>MODIFY</span>` })}`,
    content: `<div class="browser-tools">
        <label class="search">${icon('search')}<input placeholder="Search mods, authors, or keywords..." value="${S.modQuery}" oninput="setModQuery(this.value)" /></label>
        <button class="btn btn--ghost" style="height:50px" onclick="openDialog('modFilters')">${icon('sliders')}<span>Filters</span></button>
      </div>
      <div class="segmented">
        ${[['popular', 'Popular'], ['recent', 'Recent'], ['installed', 'Installed']].map(([id, label]) =>
          `<button class="seg ${S.modTab === id ? 'is-active' : ''}" onclick="setModTab('${id}')">${label}</button>`).join('')}
        <span class="seg-count">${count.toLocaleString()} mods available</span>
      </div>
      <div style="flex:1;overflow:auto">
      ${mods.length ? mods.map(m => `<div class="mod-row">
        <span class="mod-icon">${icon(m.icon)}</span>
        <div class="mod-main">
          <span class="mod-name">${m.name}</span>
          <span class="mod-desc">${m.desc}</span>
        </div>
        <div class="mod-meta">
          <span class="mod-meta-line">${icon('cube')}${m.version}</span>
          <span class="mod-meta-line">${icon('download')}${m.downloads} downloads</span>
        </div>
        ${S.installedMods.includes(m.id)
          ? `<button class="btn btn--ghost mod-install" onclick="toggleMod('${m.id}')">Installed ${icon('check')}</button>`
          : `<button class="btn btn--primary mod-install" onclick="toggleMod('${m.id}')">Install</button>`}
      </div>`).join('') : `<div class="empty"><span class="empty-title">No mods match these filters</span><span class="empty-sub">Try clearing a loader or search term.</span></div>`}
      </div>
      <button class="import-strip" onclick="go('filebrowser')">${icon('upload')}<span>Import local modpack</span></button>`,
  });
};

SCREENS.modpacks = () => {
  const packs = DATA.modpacks.filter(p => p.name.toLowerCase().includes(S.modpackQuery.toLowerCase()));
  return shell({
    active: 'modpacks',
    topbar: `${brandTopbar('MODPACKS', {
      back: true,
      right: `<span class="kicker" style="letter-spacing:.26em">PLAY</span><span class="kicker" style="letter-spacing:.26em">MOD</span>
        <span class="kicker" style="letter-spacing:.26em">EXPLORE</span><span class="kicker" style="letter-spacing:.26em">TOGETHER</span>
        <div class="topbar-divider"></div>${iconBtn('gear', "go('settings')", '', 'Settings')}` })}`,
    content: `<div class="browser-tools">
        <label class="search">${icon('search')}<input placeholder="Search modpacks..." value="${S.modpackQuery}" oninput="setPackQuery(this.value)" /></label>
        ${select({ id: 'packLoader', options: ['All Loaders', 'Fabric', 'Forge', 'NeoForge'], value: S.packLoader, width: 200, action: 'setSimple' })}
        ${select({ id: 'packSort', options: ['Sort: Most Popular', 'Sort: Recently Updated', 'Sort: Name'], value: S.packSort, width: 216, action: 'setSimple' })}
      </div>
      <div class="segmented" style="gap:0;border:1px solid var(--line-2);border-radius:8px;padding:4px;margin-bottom:16px">
        ${[['featured', 'FEATURED', 'star'], ['popular', 'POPULAR', 'bar'], ['recent', 'RECENT', 'clock']].map(([id, label, ic]) =>
          `<button class="seg ${S.packTab === id ? 'is-active' : ''}" style="flex:1;justify-content:center;border:0;background:${S.packTab === id ? 'var(--cream)' : 'transparent'};height:38px" onclick="setPackTab('${id}')">${icon(ic)}${label}</button>`).join('')}
      </div>
      <div style="flex:1;overflow:auto">
        ${packs.map(p => `<div class="pack-row">
          <span class="pack-thumb">${art(p.art)}</span>
          <div class="pack-main">
            <span class="pack-title">${p.name}</span>
            <span class="pack-desc">${p.desc}</span>
            <div class="pack-tags"><span class="tag">${icon('cube')}${p.version}</span><span class="tag">${icon('gear')}${p.loader}</span></div>
          </div>
          <div class="pack-dl">${icon('download')}<b>${p.downloads}</b><span>Downloads</span></div>
          <button class="btn btn--primary" style="min-width:150px;height:48px" onclick="go('modloader')">Install ${icon('chevronRight')}</button>
        </div>`).join('')}
      </div>
      <button class="import-strip" onclick="go('filebrowser')">${icon('upload')}
        <span><b style="color:var(--text);font-weight:500;display:block">Import Local Pack</b>Select a local modpack file (zip) to add to AERIX</span>
        <span style="margin-left:auto">${icon('chevronRight')}</span></button>`,
  });
};

SCREENS.resourcepacks = () => shell({
  active: 'resourcepacks',
  topbar: `${brandTopbar('RESOURCE PACKS', {
    right: `<span class="kicker" style="letter-spacing:.26em">MANAGE TEXTURES, UI AND VISUALS</span>` })}`,
  content: `<div class="rp-head">
      <span class="mod-icon" style="width:46px;height:46px;border:0">${icon('cube')}</span>
      <div><h1 class="page-title">RESOURCE PACKS</h1>
        <p class="page-sub">Manage textures, UI and visuals for your world</p></div>
      <div class="rp-head-tools">
        ${select({ id: 'rpInstance', options: ['AERIX SMP', 'Survival 1.21.4', 'Creative'], value: 'AERIX SMP', width: 186, action: 'setSimple' })}
        <label class="search" style="width:210px;height:44px">${icon('search')}<input placeholder="Search packs..." value="${S.rpQuery}" oninput="setRpQuery(this.value)" /></label>
        <button class="btn btn--ghost" style="height:44px" onclick="toast('Filter resource packs')">${icon('filter')}Filters</button>
        ${btn('Import pack', { iconLeft: 'upload', action: "go('filebrowser')" })}
      </div>
    </div>
    <div class="rp-cols">
      <div class="rp-col">
        <div class="rp-col-head">
          ${icon('layers')}
          <div class="rp-col-head-copy"><span class="rp-col-title">Active</span>
            <span class="rp-col-sub">Drag to reorder. Higher packs take priority.</span></div>
          <span class="rp-col-count">3/10</span>
        </div>
        <div style="flex:1;overflow:auto">
        ${DATA.activePacks.map(p => `<div class="rp-row">
          <span class="rp-drag">${icon('list')}</span>
          <span class="thumb">${art(p.art)}</span>
          <div class="rp-copy"><span class="rp-name">${p.name}</span><span class="rp-ver">${p.v}</span><span class="rp-desc">${p.desc}</span></div>
          <button class="icon-btn rp-dots" onclick="openDialog('packMenu')">${icon('dots')}</button>
        </div>`).join('')}
        </div>
      </div>
      <div class="rp-col">
        <div class="rp-col-head">
          ${icon('cube')}
          <div class="rp-col-head-copy"><span class="rp-col-title">Available</span>
            <span class="rp-col-sub">Browse and enable additional resource packs.</span></div>
          <span class="rp-col-count">${DATA.availablePacks.length}</span>
        </div>
        <div style="flex:1;overflow:auto">
        ${DATA.availablePacks.map(p => `<div class="rp-row">
          <span class="thumb">${art(p.art)}</span>
          <div class="rp-copy"><span class="rp-name">${p.name}</span><span class="rp-ver">${p.v}</span><span class="rp-desc">${p.desc}</span></div>
          ${switchCtl(p.on, `togglePack('${p.name}')`)}
        </div>`).join('')}
        </div>
      </div>
    </div>`,
});

/* ---------------- file browser ---------------- */
SCREENS.filebrowser = () => {
  const shortcuts = [['Recent', 'clock'], ['Downloads', 'download'], ['Documents', 'file'], ['Minecraft', 'gamepad']];
  return `<div class="fb">
    <div class="fb-top">
      <button class="btn btn--dark btn--sm" style="height:44px;padding:0 24px" data-nav="back">Cancel</button>
      <div class="brand">${wordmark()}</div>
      <span class="fb-title">SELECT FILE</span>
      <button class="btn btn--primary btn--sm" style="height:44px;padding:0 30px" onclick="confirmFile()">Select</button>
    </div>
    <div class="fb-crumb">${icon('folder')}
      <span>Internal storage</span>${icon('chevronRight')}<span>Minecraft</span>${icon('chevronRight')}<b>Modpacks</b>
      <span style="margin-left:auto;color:var(--dim)">7 items</span>
    </div>
    <div class="fb-body">
      <div class="fb-side">
        ${shortcuts.map(([label, ic], i) => `<button class="fb-side-item ${i === 0 ? 'is-active' : ''}">${icon(ic)}<span>${label}</span></button>`).join('')}
      </div>
      <div class="fb-table">
        <div class="fb-thead"><span style="width:18px"></span><span class="fb-name">Name</span><span class="fb-size">Size</span><span class="fb-date">Modified</span><span style="width:26px"></span></div>
        ${DATA.files.map((f, i) => `<button class="fb-row ${S.fileSelected === i ? 'is-selected' : ''}" onclick="setFileSelected(${i},'${f.name}')">
          ${icon(f.type === 'folder' ? 'folder' : 'file')}
          <span class="fb-name">${f.name}</span>
          <span class="fb-size">${f.size}</span>
          <span class="fb-date">${f.date}</span>
          <span class="fb-dots">${icon('dots')}</span>
        </button>`).join('')}
      </div>
    </div>
    <div class="fb-bottom">${icon('file')}<span>${S.fileSelected >= 0 ? DATA.files[S.fileSelected].name : 'Choose a modpack archive'}</span>
      <span style="margin-left:auto" class="hint">${S.fileSelected >= 0 ? DATA.files[S.fileSelected].size : ''}</span></div>
  </div>`;
};

/* ---------------- mod loader chooser ---------------- */
SCREENS.modloader = () => {
  const sel = DATA.modloaders.find(l => l.id === S.loader) || DATA.modloaders[0];
  const iconFor = { fabric: 'layers', forge: 'gear', neoforge: 'gear', quilt: 'grid', optifine: 'eye', bta: 'cube' };
  return `<div class="loader-page">
    <div class="loader-head">
      <button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>
      <div>
        <h1 class="page-title">ADD A MOD LOADER</h1>
        <p class="page-sub">Choose a mod loader to install. You can add more later.</p>
      </div>
      <div class="loader-right">
        <div class="auth-brand" style="justify-content:flex-end">${wordmark()}</div>
        <div class="kicker">MOD LOADER INSTALLER</div>
      </div>
    </div>
    <div class="loader-body">
      <div class="loader-list scroll">
        ${DATA.modloaders.map(l => `<button class="loader-item ${l.id === S.loader ? 'is-active' : ''}" onclick="setLoader('${l.id}')">
          <span class="loader-ico">${icon(iconFor[l.id])}</span>
          <span class="loader-copy"><span class="loader-name">${l.name}</span><span class="loader-desc">${l.desc}</span></span>
          <span class="loader-range">${l.range}</span>
          <span class="radio ${l.id === S.loader ? 'is-on' : ''}"></span>
        </button>`).join('')}
      </div>
      <div class="loader-detail">
        <div class="loader-detail-top">
          <span class="loader-detail-ico">${icon(iconFor[sel.id])}</span>
          <div><div class="loader-detail-name">${sel.name}</div>
            <div class="loader-detail-tag">Lightweight. Modern. Open source.</div></div>
        </div>
        <p class="loader-detail-desc">${sel.name} is a lightweight and modular mod loader for modern Minecraft versions. It focuses on simplicity, performance and a clean API.</p>
        <div class="loader-detail-meta">
          <div class="meta-line"><span>Latest version</span><b>${sel.version}</b></div>
          <div class="meta-line"><span>Compatible with</span><b>Minecraft 1.21.4</b></div>
        </div>
        <div class="loader-features">
          <div class="loader-feature">${icon('zap')}Fast and lightweight</div>
          <div class="loader-feature">${icon('cube')}Large mod ecosystem</div>
          <div class="loader-feature">${icon('users')}Actively maintained</div>
        </div>
        <button class="btn btn--primary" onclick="go('installversion')">Continue ${icon('arrowRight')}</button>
      </div>
    </div>
    <div class="loader-foot"><span>AERIX</span><span>|</span><span>MODS MADE SIMPLE</span>
      <span class="right"><span>DISCOVER</span><span>|</span><span>INSTALL</span><span>|</span><span>PLAY</span></span></div>
  </div>`;
};

/* ---------------- fabric install ---------------- */
SCREENS.installversion = () => {
  const loaders = [['vanilla', 'Vanilla', 'cube'], ['forge', 'Forge', 'gear'], ['fabric', 'Fabric', 'layers'],
    ['neoforge', 'NeoForge', 'gear'], ['quilt', 'Quilt', 'grid']];
  return `<div class="installer">
    <div class="installer-head">
      <button class="btn btn--dark btn--sm" style="height:42px;padding:0 16px" data-nav="back">${icon('arrowLeft')} Back</button>
      <div class="center"><h1>INSTALL FABRIC</h1><div class="kicker">AERIX GAME VERSION / LOADER INSTALLER</div></div>
      <div class="right">AERIX<br>PLAY BEYOND</div>
    </div>
    <div class="installer-main">
      <div class="installer-aside">
        <div class="aside-head"><b>Minecraft Java Edition</b><span>Install and manage game versions</span></div>
        <div class="aside-list">
          ${loaders.map(([id, label, ic]) => `<button class="aside-item ${id === 'fabric' ? 'is-active' : ''}" onclick="${id === 'fabric' ? '' : `toast('${label} installer')`}">${icon(ic)}<span>${label}</span></button>`).join('')}
        </div>
        <div class="aside-foot">SIMPLE SETUP<br>GREATER WORLDS</div>
      </div>
      <div class="installer-panel">
        <div class="install-row">
          ${icon('cube')}<span class="install-row-label">Minecraft Version</span>
          <div class="install-row-control">
            ${select({ id: 'fabMc', options: ['1.21.4', '1.21.3', '1.21.1', '1.20.4', '1.20.1'], value: S.fabricVersion, width: 560, action: 'setSimple' })}
            <div class="install-row-hint">Choose the Minecraft version you want to install with Fabric.</div>
          </div>
        </div>
        <div class="install-row">
          ${icon('layers')}<span class="install-row-label">Install Channel</span>
          <div class="install-row-control"><div class="radio-cards">
            <button class="radio-card ${S.fabricChannel === 'Stable' ? 'is-on' : ''}" onclick="setChannel('Stable')">
              <span class="radio ${S.fabricChannel === 'Stable' ? 'is-on' : ''}"></span>
              <span class="radio-card-copy"><span class="radio-card-title">Stable</span><span class="radio-card-desc">Recommended for most players</span></span></button>
            <button class="radio-card ${S.fabricChannel === 'Experimental' ? 'is-on' : ''}" onclick="setChannel('Experimental')">
              <span class="radio ${S.fabricChannel === 'Experimental' ? 'is-on' : ''}"></span>
              <span class="radio-card-copy"><span class="radio-card-title">Experimental</span><span class="radio-card-desc">Latest features, may be unstable</span></span></button>
          </div></div>
        </div>
        <div class="install-row">
          ${icon('gear')}<span class="install-row-label">Loader Version</span>
          <div class="install-row-control">
            ${select({ id: 'fabLoader', options: DATA.fabricLoaders, value: S.fabricLoader, width: 560, action: 'setSimple' })}
            <div class="install-row-hint">The latest stable loader for Minecraft ${S.fabricVersion}.</div>
          </div>
        </div>
        <div class="advanced-row" onclick="toast('Advanced settings')">${icon('sliders')}<span>Advanced Settings (Optional)</span>
          <span class="right">Game directory, JVM arguments, and more ${icon('chevronDown')}</span></div>
        <div class="ready-bar">
          <span class="ring"></span>
          <span class="ready-copy"><span class="ready-title">Ready to install</span>
            <span class="ready-sub">Fabric Loader 0.16.10 for Minecraft ${S.fabricVersion}</span></span>
          <button class="btn btn--primary" onclick="startInstall()">${icon('download')} Install</button>
        </div>
      </div>
    </div>
    <div class="installer-foot">${icon('info')}<span>This will install Fabric for Minecraft ${S.fabricVersion} in your AERIX game directory.</span>
      <span class="right"><span>VERSIONS</span><span>|</span><span>MODS</span><span>|</span><span>A BRIGHTER TOMORROW</span></span></div>
  </div>`;
};

/* ---------------- install progress ---------------- */
SCREENS.installprogress = () => {
  const stages = [
    { title: 'Prepare installation', desc: 'Checking environment and version files', status: 'Completed', time: '4s', state: 'done' },
    { title: 'Download libraries', desc: 'Fetching Fabric and mod dependencies', status: 'In progress', time: `${S.progress}%`, state: 'active' },
    { title: 'Install and configure', desc: 'Extracting files and setting up profiles', status: 'Queued', time: '···', state: 'wait' },
  ];
  return `<div class="progress-page">
    <div class="progress-head">
      <div><h1 class="progress-title">INSTALLING <span>FABRIC 1.21.4</span></h1>
        <div class="progress-sub">Setting up your modded experience...</div></div>
      <div class="progress-meta">SAME GAME<br>BIGGER<br>POSSIBILITIES<br>—</div>
    </div>
    <div class="progress-line">
      <div class="progress"><div class="progress-fill" style="width:${S.progress}%"></div></div>
      <span class="progress-pct">${S.progress}%</span>
    </div>
    <div class="progress-status">
      <div><b style="color:var(--text);font-weight:500">Downloading libraries</b></div>
      <div class="right">52.3 MB / 76.8 MB (68%)<br><span style="color:var(--dim)">12.4 MB/s · 9 seconds remaining</span></div>
    </div>
    <div class="progress-status" style="margin-top:2px;font-family:ui-monospace,Menlo,monospace;font-size:11px">
      <div>com.google.guava:guava:32.1.3-jre.jar</div>
    </div>
    <div class="stage-list">
      ${stages.map(s => `<div class="stage-row is-${s.state}">
        <span class="stage-ring">${s.state === 'done' ? icon('check') : s.state === 'active' ? icon('refresh') : ''}</span>
        <span class="stage-copy"><span class="stage-title">${s.title}</span><span class="stage-desc">${s.desc}</span></span>
        <span class="stage-status">${s.status}</span><span class="stage-time">${s.time}</span>
      </div>`).join('')}
    </div>
    <div class="progress-foot">
      <span class="note"><b>${icon('shield')} Everything looks good.</b>You can safely keep this window open.</span>
      <button class="btn btn--ghost" onclick="go('library')">Cancel</button>
    </div>
  </div>`;
};

/* ---------------- mod versions ---------------- */
SCREENS.modversions = () => shell({
  active: 'mods',
  topbar: `<button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>
    <div class="brand-inline">${mark()}${wordmark()}</div><div class="topbar-divider"></div>
    <span class="topbar-title--sm" style="font-size:12px;letter-spacing:.24em">MOD VERSIONS</span>
    <div class="topbar-split"><span class="kicker" style="letter-spacing:.26em">VERSIONS · SODIUM</span></div>`,
  content: `<div style="display:flex;align-items:flex-start;gap:20px;padding:10px 0 16px">
      <div><h1 class="page-title" style="font-size:40px;letter-spacing:.02em">Survival 1.21.4</h1>
        <p class="page-sub" style="font-size:13px">Choose a version of Sodium compatible with this instance.</p></div>
      <div style="margin-left:auto;padding-top:8px">${select({ id: 'buildFilter', options: ['All builds', 'Stable only', 'Beta only'], value: 'All builds', width: 160, action: 'setSimple' })}</div>
    </div>
    <div class="card card--tight" style="display:flex;align-items:center;gap:14px;padding:14px 18px;margin-bottom:16px;color:var(--muted);font-size:12px">
      ${icon('info')}<span>Only versions compatible with Minecraft 1.21.4 are shown.</span>
      <button class="pill" style="margin-left:auto;height:30px" onclick="toast('Compatibility help')">Not sure which to choose? ${icon('chevronDown')}</button>
    </div>
    <div style="display:flex;align-items:center;gap:20px;padding:0 20px 10px">
      <span class="kicker" style="width:150px">VERSION</span><span class="kicker" style="width:150px">MINECRAFT</span>
      <span class="kicker" style="width:160px">RELEASE DATE</span><span class="kicker" style="width:130px">STABILITY</span>
      <span class="kicker" style="margin-left:auto">ACTION</span>
    </div>
    <div style="flex:1;overflow:auto;display:flex;flex-direction:column;gap:8px">
      ${DATA.modVersions.map(v => `<div class="card card--tight" style="display:flex;align-items:center;gap:20px;padding:13px 20px">
        <span style="width:150px;display:flex;align-items:center;gap:10px;font-size:14.5px;font-weight:600">${v.v}
          ${v.latest ? '<span class="badge">Latest</span>' : ''}</span>
        <span style="width:150px;font-size:12.5px;color:var(--muted)">${v.mc}</span>
        <span style="width:160px;font-size:12.5px;color:var(--muted)">${v.date}</span>
        <span style="width:130px"><span class="badge" style="background:rgba(255,255,255,.12)">${v.stability}</span></span>
        <button class="btn btn--primary" style="margin-left:auto;min-width:158px;height:40px" onclick="toast('Downloading Sodium ${v.v}')">
          ${icon('download')} Download</button>
      </div>`).join('')}
    </div>
    <div class="lib-foot"><span class="kicker">SODIUM · 4,312 VERSIONS</span>
      <span class="lib-foot-links"><button data-nav="mods">Back to mods</button></span></div>`,
});
