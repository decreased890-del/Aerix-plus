/* AERIX — shell + reusable UI atoms */

const NAV = [
  { id: 'home', label: 'Home', icon: 'home' },
  { id: 'library', label: 'Library', icon: 'cube' },
  { id: 'worlds', label: 'Worlds', icon: 'globe' },
  { id: 'mods', label: 'Mods', icon: 'grid' },
  { id: 'modpacks', label: 'Modpacks', icon: 'layers' },
  { id: 'resourcepacks', label: 'Packs', icon: 'image' },
  { id: 'downloads', label: 'Downloads', icon: 'download' },
  { id: 'accounts', label: 'Accounts', icon: 'user' },
  { id: 'settings', label: 'Settings', icon: 'gear' },
];

function rail(active, variant = 'labels') {
  if (variant === 'icons') {
    return `<aside class="rail rail--icons">
      ${NAV.filter(n => ['home', 'library', 'downloads', 'settings'].includes(n.id)).map(n => `
        <button class="rail-icon ${active === n.id ? 'is-active' : ''}" data-nav="${n.id}" title="${n.label}">${icon(n.icon)}</button>`).join('')}
    </aside>`;
  }
  const top = NAV.slice(0, 7);
  const bottom = NAV.slice(7);
  return `<aside class="rail">
    <div class="rail-head">
      ${mark()}
      <div class="rail-head-text">${wordmark()}<span class="rail-kicker">LAUNCHER</span></div>
    </div>
    <nav class="rail-nav">
      ${top.map(n => `<button class="nav-item ${active === n.id ? 'is-active' : ''}" data-nav="${n.id}">${icon(n.icon)}<span>${n.label}</span></button>`).join('')}
      <div class="rail-sep"></div>
      ${bottom.map(n => `<button class="nav-item ${active === n.id ? 'is-active' : ''}" data-nav="${n.id}">${icon(n.icon)}<span>${n.label}</span></button>`).join('')}
    </nav>
    <div class="rail-foot">
      <span class="kicker">PLAY · EXPLORE · BELONG</span>
      <span class="rail-version">v1.21.4</span>
    </div>
  </aside>`;
}

function accountChip() {
  return `<button class="account-chip" data-nav="accounts">
    <span class="avatar avatar--head">${headArt()}</span>
    <span class="account-name">${DATA.account.name}</span>
    ${icon('chevronDown', 'chev')}
  </button>`;
}

function windowControls() {
  return `<div class="win-controls">
    <button class="win-btn" title="Minimise">${icon('minus')}</button>
    <button class="win-btn" title="Maximise">${icon('grid4')}</button>
    <button class="win-btn win-btn--close" title="Close">${icon('close')}</button>
  </div>`;
}

function shell({ active, railVariant = 'labels', topbar, content, flush = false, className = '' }) {
  return `<div class="app ${className}">
    ${rail(active, railVariant)}
    <div class="workspace">
      <header class="topbar">${topbar || ''}</header>
      <main class="screen ${flush ? 'screen--flush' : ''}">${content}</main>
    </div>
  </div>`;
}

function pageHead({ kicker, title, sub, right, serif = false }) {
  return `<div class="page-head">
    <div class="page-head-main">
      ${kicker ? `<span class="kicker">${kicker}</span>` : ''}
      <h1 class="page-title ${serif ? 'is-serif' : ''}">${title}</h1>
      ${sub ? `<p class="page-sub">${sub}</p>` : ''}
    </div>
    ${right ? `<div class="page-head-right">${right}</div>` : ''}
  </div>`;
}

function micro(text, cls = '') { return `<span class="kicker ${cls}">${text}</span>`; }

function btn(label, o = {}) {
  o = o || {};
  const variant = o.variant || 'primary';
  return `<button class="btn btn--${variant} ${o.size ? 'btn--' + o.size : ''} ${o.wide ? 'btn--wide' : ''} ${o.disabled ? 'is-disabled' : ''}"
    ${o.disabled ? 'disabled' : ''} ${o.action ? `onclick="${o.action}"` : ''} ${o.attrs || ''}>
    ${o.iconLeft ? icon(o.iconLeft) : ''}<span>${label}</span>${o.iconRight ? icon(o.iconRight) : ''}</button>`;
}

function iconBtn(name, action, cls = '', title = '', opts = {}) {
  return `<button class="icon-btn ${cls} ${opts.active ? 'is-active' : ''}" ${action ? `onclick="${action}"` : ''} title="${title}" ${opts.data || ''}>${icon(name)}</button>`;
}

/* Custom select */
function select({ id, options, value, width = 220, action = 'setSelect', mono = false }) {
  const opts = options.map(o => {
    const v = typeof o === 'string' ? o : o.value;
    const l = typeof o === 'string' ? o : o.label;
    return `<button class="select-option ${v === value ? 'is-selected' : ''}" onclick="chooseOption(event,'${id}','${escAttr(v)}','${action}')">
      <span>${l}</span>${v === value ? icon('check') : ''}</button>`;
  }).join('');
  return `<div class="select ${mono ? 'is-mono' : ''}" style="width:${width ? width + "px" : "100%"}" data-select="${id}">
    <button class="select-trigger" onclick="toggleSelect(event,'${id}')">
      <span class="select-value">${value}</span>${icon('chevronDown', 'select-chev')}
    </button>
    <div class="select-menu">${opts}</div>
  </div>`;
}

function escAttr(s) { return String(s).replace(/'/g, '&#39;').replace(/"/g, '&quot;'); }

/* Slider with ticks */
function slider({ id, min, max, step = 1, value, ticks = [], suffix = '', outId, action = 'slideValue', left, right }) {
  const pct = ((value - min) / (max - min)) * 100;
  const tickHtml = ticks.map(t => `<span class="tick ${t.value === value ? 'is-on' : ''}" style="left:${((t.value - min) / (max - min)) * 100}%">
      <i></i><b>${t.label}</b></span>`).join('');
  return `<div class="slider ${ticks.length ? 'slider--ticks' : ''}" data-slider>
    ${left ? `<span class="slider-end">${left}</span>` : ''}
    <div class="slider-track-wrap">
      <div class="slider-track"><div class="slider-fill" style="width:${pct}%"></div>
        <div class="slider-thumb" style="left:${pct}%"></div>
      </div>
      ${ticks.length ? `<div class="slider-ticks">${tickHtml}</div>` : ''}
    </div>
    <input class="slider-input" type="range" min="${min}" max="${max}" step="${step}" value="${value}"
      oninput="${action}(this,'${id}','${outId || ''}','${suffix}')" aria-label="${id}" />
    ${right ? `<span class="slider-end">${right}</span>` : ''}
  </div>`;
}

function switchCtl(on, action = "toggle('switch')", id = '') {
  return `<button class="switch ${on ? 'is-on' : ''}" role="switch" aria-checked="${on}" ${id ? `data-switch="${id}"` : ''} onclick="${action}"><i></i></button>`;
}

function settingRow({ iconName, title, desc, control, cls = '', action = '' }) {
  return `<div class="setting-row ${cls}" ${action ? `onclick="${action}"` : ''}>
    ${iconName ? `<span class="setting-ico">${icon(iconName)}</span>` : '<span class="setting-ico"></span>'}
    <div class="setting-copy"><span class="setting-title">${title}</span>${desc ? `<span class="setting-desc">${desc}</span>` : ''}</div>
    <div class="setting-control">${control || ''}</div>
  </div>`;
}

function card(content, cls = '') { return `<div class="card ${cls}">${content}</div>`; }

function art(kind = 'plains', cls = '') { return `<div class="art art--${kind} ${cls}"><span class="art-grain"></span></div>`; }

function headArt() {
  return `<svg viewBox="0 0 48 48" class="head-art" aria-hidden="true">
    <rect width="48" height="48" fill="#242424"/>
    <rect x="10" y="8" width="28" height="10" fill="#2f2b26"/>
    <rect x="8" y="18" width="32" height="14" fill="#d9a87f"/>
    <rect x="8" y="18" width="32" height="4" fill="#c79a74"/>
    <rect x="14" y="24" width="6" height="4" fill="#f4efe6"/>
    <rect x="28" y="24" width="6" height="4" fill="#f4efe6"/>
    <rect x="16" y="25" width="3" height="3" fill="#20242c"/>
    <rect x="30" y="25" width="3" height="3" fill="#20242c"/>
    <rect x="20" y="30" width="8" height="2" fill="#a6795c"/>
    <rect x="8" y="32" width="32" height="16" fill="#3a3a3a"/>
  </svg>`;
}

function thumb(kind) { return `<div class="thumb art--${kind}"><span class="art-grain"></span></div>`; }

function statPill(label, value) { return `<span class="stat-pill"><b>${value}</b>${label}</span>`; }

function emptyState(title, sub, actionLabel, action) {
  return `<div class="empty">
    <span class="empty-mark">${mark()}</span>
    <span class="empty-title">${title}</span>
    <span class="empty-sub">${sub}</span>
    ${actionLabel ? btn(actionLabel, { variant: 'ghost', action }) : ''}
  </div>`;
}

function progressBar(pct) {
  return `<div class="progress"><div class="progress-fill" style="width:${pct}%"></div></div>`;
}
