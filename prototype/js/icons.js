/* AERIX — minimal line icon set (24px grid, 1.5 stroke) */
const ICONS = {
  home: '<path d="M4 10.6 12 4l8 6.6V19a1 1 0 0 1-1 1h-4.6v-5.4H9.6V20H5a1 1 0 0 1-1-1z"/>',
  grid: '<rect x="4" y="4" width="6.4" height="6.4" rx="1"/><rect x="13.6" y="4" width="6.4" height="6.4" rx="1"/><rect x="4" y="13.6" width="6.4" height="6.4" rx="1"/><rect x="13.6" y="13.6" width="6.4" height="6.4" rx="1"/>',
  cube: '<path d="M12 3.2 20 7.4v9.2L12 20.8 4 16.6V7.4z"/><path d="M4 7.4 12 11.8l8-4.4M12 11.8V20.8"/>',
  download: '<path d="M12 4v10.4M8 10.8l4 4 4-4"/><path d="M4.8 17.2v1.4a1.4 1.4 0 0 0 1.4 1.4h11.6a1.4 1.4 0 0 0 1.4-1.4v-1.4"/>',
  upload: '<path d="M12 20V9.6M8 13.2l4-4 4 4"/><path d="M4.8 6.8V5.4A1.4 1.4 0 0 1 6.2 4h11.6a1.4 1.4 0 0 1 1.4 1.4v1.4"/>',
  gear: '<circle cx="12" cy="12" r="3.1"/><path d="M12 3.6v2.2M12 18.2v2.2M4.6 12H6.8M17.2 12h2.2M6.7 6.7l1.6 1.6M15.7 15.7l1.6 1.6M17.3 6.7l-1.6 1.6M8.3 15.7l-1.6 1.6"/>',
  sliders: '<path d="M4 7h9M17 7h3M4 17h4M12 17h8"/><circle cx="15" cy="7" r="2"/><circle cx="10" cy="17" r="2"/>',
  search: '<circle cx="11" cy="11" r="6.2"/><path d="m15.6 15.6 4 4"/>',
  user: '<circle cx="12" cy="8.4" r="3.6"/><path d="M5.2 20c.6-3.6 3.4-5.6 6.8-5.6s6.2 2 6.8 5.6"/>',
  users: '<circle cx="9.4" cy="8.6" r="3"/><path d="M3.6 19c.5-3 2.9-4.7 5.8-4.7s5.3 1.7 5.8 4.7"/><path d="M16 5.9a3 3 0 0 1 0 5.6M17.4 14.7c2 .5 3.3 2 3.7 4.3"/>',
  bell: '<path d="M6.6 10.2a5.4 5.4 0 0 1 10.8 0c0 3.4.8 4.6 2 5.8H4.6c1.2-1.2 2-2.4 2-5.8z"/><path d="M10 19a2.2 2.2 0 0 0 4 0"/>',
  chevronDown: '<path d="m6.4 9.6 5.6 5.4 5.6-5.4"/>',
  chevronUp: '<path d="m6.4 14.4 5.6-5.4 5.6 5.4"/>',
  chevronRight: '<path d="m9.6 6.4 5.4 5.6-5.4 5.6"/>',
  arrowRight: '<path d="M4.6 12h14.2M13.4 6.6 18.8 12l-5.4 5.4"/>',
  arrowLeft: '<path d="M19.4 12H5.2M10.6 17.4 5.2 12l5.4-5.4"/>',
  close: '<path d="m6.4 6.4 11.2 11.2M17.6 6.4 6.4 17.6"/>',
  check: '<path d="m5.4 12.6 4.4 4.4 8.8-9.6"/>',
  checkCircle: '<circle cx="12" cy="12" r="8"/><path d="m8.4 12.2 2.4 2.4 4.8-5"/>',
  circle: '<circle cx="12" cy="12" r="7.6"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  minus: '<path d="M5 12h14"/>',
  play: '<path d="M8 5.4 18.4 12 8 18.6z" fill="currentColor" stroke="none"/>',
  monitor: '<rect x="3.2" y="4.6" width="17.6" height="11.4" rx="1.4"/><path d="M8.4 20h7.2M12 16v4"/>',
  image: '<rect x="3.6" y="4.6" width="16.8" height="14.8" rx="1.6"/><circle cx="8.6" cy="9.4" r="1.5"/><path d="m4.6 16.4 4.6-4.2 3.4 3 2.6-2.2 4.2 3.6"/>',
  globe: '<circle cx="12" cy="12" r="8"/><path d="M4 12h16M12 4c4 4.4 4 11.6 0 16M12 4c-4 4.4-4 11.6 0 16"/>',
  folder: '<path d="M3.6 7.4a1.6 1.6 0 0 1 1.6-1.6h3.6l2 2.4h8.6a1.6 1.6 0 0 1 1.6 1.6v8.4a1.6 1.6 0 0 1-1.6 1.6H5.2a1.6 1.6 0 0 1-1.6-1.6z"/>',
  file: '<path d="M6.4 3.8h6.8l4.4 4.4v12H6.4z"/><path d="M13.2 3.8v4.6h4.4"/>',
  trash: '<path d="M4.6 6.6h14.8M9.4 6.6V4.4h5.2v2.2M6.6 6.6l.9 13.4h9l.9-13.4M10.4 10v6.4M13.6 10v6.4"/>',
  copy: '<rect x="8.4" y="8.4" width="11.2" height="11.2" rx="1.6"/><path d="M15.6 8.4V6.2a1.8 1.8 0 0 0-1.8-1.8H6.2a1.8 1.8 0 0 0-1.8 1.8v7.6a1.8 1.8 0 0 0 1.8 1.8h2.2"/>',
  refresh: '<path d="M19.2 12a7.2 7.2 0 1 1-2.4-5.3"/><path d="M19.6 4.4v4.2h-4.2"/>',
  rotateLeft: '<path d="M4.8 12a7.2 7.2 0 1 0 2.4-5.3"/><path d="M4.4 4.4v4.2h4.2"/>',
  rotateRight: '<path d="M19.2 12a7.2 7.2 0 1 1-2.4-5.3"/><path d="M19.6 4.4v4.2h-4.2"/>',
  star: '<path d="m12 4 2.4 5 5.4.7-4 3.9 1 5.4-4.8-2.6-4.8 2.6 1-5.4-4-3.9 5.4-.7z"/>',
  filter: '<path d="M4.4 6.4h15.2L14 13v6.2l-4-2V13z"/>',
  sort: '<path d="M8 5v14M5 8l3-3 3 3"/><path d="M16 19V5M13 16l3 3 3-3"/>',
  swap: '<path d="M4.6 8.6h13M14 5.4l3.4 3.2-3.4 3.2M19.4 15.4h-13M10 12.2 6.6 15.4 10 18.6"/>',
  keyboard: '<rect x="2.8" y="6.4" width="18.4" height="11.2" rx="1.6"/><path d="M6.4 10h1.2M9.8 10h1.2M13.2 10h1.2M16.6 10h1.2M8 13.6h8"/>',
  mouse: '<rect x="7.6" y="3.4" width="8.8" height="17.2" rx="4.4"/><path d="M12 7v3.4"/>',
  touch: '<path d="M10.4 11V6.4a2 2 0 0 1 4 0V13"/><path d="M14.4 12.2V10a1.8 1.8 0 0 1 3.6 0v4.4c0 3.4-2 6-5.6 6-2.6 0-4.4-1.4-5.6-3.6L5 13.4a1.7 1.7 0 0 1 2.9-1.7l1.5 2.3"/>',
  layers: '<path d="m12 3.4 8.4 4.4L12 12.2 3.6 7.8z"/><path d="m4.6 12 7.4 3.9 7.4-3.9M4.6 16.2l7.4 3.9 7.4-3.9"/>',
  palette: '<path d="M12 3.6a8.4 8.4 0 0 0 0 16.8c1.4 0 2-1 2-2 0-1.8 2.2-2.2 3.4-2.2 1.8 0 3-1 3-2.6C20.4 7.2 16.6 3.6 12 3.6z"/><circle cx="8" cy="10" r="1.2" fill="currentColor" stroke="none"/><circle cx="12" cy="7.6" r="1.2" fill="currentColor" stroke="none"/><circle cx="15.8" cy="9.6" r="1.2" fill="currentColor" stroke="none"/>',
  java: '<path d="M5.6 15.4h12.8v2.2a2 2 0 0 1-2 2H7.6a2 2 0 0 1-2-2z"/><path d="M8 15.4V9.6a1 1 0 0 1 1-1h1.4M12.6 8.6 14.4 4M9.6 8.6 11.4 4"/>',
  chip: '<rect x="6.4" y="6.4" width="11.2" height="11.2" rx="1.6"/><path d="M9.6 3.4v3M14.4 3.4v3M9.6 17.6v3M14.4 17.6v3M3.4 9.6h3M3.4 14.4h3M17.6 9.6h3M17.6 14.4h3"/>',
  shield: '<path d="M12 3.4 19 6v6c0 4.4-3 7-7 8.6C8 19 5 16.4 5 12V6z"/><path d="m9 12 2.2 2.2L15.4 10"/>',
  info: '<circle cx="12" cy="12" r="8.2"/><path d="M12 11v5.4M12 8.2v.4"/>',
  warning: '<path d="M12 4.4 21 19.6H3z"/><path d="M12 10v4.2M12 17.2v.2"/>',
  eye: '<path d="M2.8 12S6.4 6.4 12 6.4 21.2 12 21.2 12 17.6 17.6 12 17.6 2.8 12 2.8 12z"/><circle cx="12" cy="12" r="2.6"/>',
  lock: '<rect x="5.4" y="10.6" width="13.2" height="9.4" rx="1.8"/><path d="M8.4 10.6V8a3.6 3.6 0 0 1 7.2 0v2.6"/><path d="M12 14.4v2"/>',
  wifi: '<path d="M4 9.4a12 12 0 0 1 16 0M7 13a8 8 0 0 1 10 0M10 16.4a3.4 3.4 0 0 1 4 0"/><circle cx="12" cy="19.2" r=".9" fill="currentColor" stroke="none"/>',
  battery: '<rect x="3" y="8" width="16.4" height="8" rx="1.6"/><path d="M21.4 11v2"/>',
  sun: '<circle cx="12" cy="12" r="3.6"/><path d="M12 3.4v2M12 18.6v2M3.4 12h2M18.6 12h2M6 6l1.4 1.4M16.6 16.6 18 18M18 6l-1.4 1.4M7.4 16.6 6 18"/>',
  volume: '<path d="M4.4 9.4h3L12 5.6v12.8l-4.6-3.8h-3z"/><path d="M15.4 9a4.2 4.2 0 0 1 0 6M17.8 6.6a7.4 7.4 0 0 1 0 10.8"/>',
  moon: '<path d="M19 14.6A7.8 7.8 0 0 1 9.4 5a7.8 7.8 0 1 0 9.6 9.6z"/>',
  zap: '<path d="M13.4 3.4 6 13.4h4.8l-1 7.2 7.6-10.2h-5z"/>',
  scissors: '<circle cx="6.4" cy="18" r="2.6"/><circle cx="6.4" cy="6" r="2.6"/><path d="M8.4 7.6 19.6 18M8.4 16.4 19.6 6"/>',
  code: '<path d="m8.6 8-4.6 4 4.6 4M15.4 8l4.6 4-4.6 4"/>',
  edit: '<path d="m5 19 .9-4.2L16.2 4.6a1.6 1.6 0 0 1 2.3 0l1 1a1.6 1.6 0 0 1 0 2.3L9.2 18.1z"/><path d="m14.6 6.2 3.2 3.2"/>',
  dots: '<circle cx="12" cy="5.6" r="1.5" fill="currentColor" stroke="none"/><circle cx="12" cy="12" r="1.5" fill="currentColor" stroke="none"/><circle cx="12" cy="18.4" r="1.5" fill="currentColor" stroke="none"/>',
  heart: '<path d="M12 19.6S4.4 15.2 4.4 9.8A4.2 4.2 0 0 1 12 7a4.2 4.2 0 0 1 7.6 2.8c0 5.4-7.6 9.8-7.6 9.8z"/>',
  clock: '<circle cx="12" cy="12" r="8.2"/><path d="M12 7.6V12l3.2 2"/>',
  bar: '<path d="M5.4 19.4v-6M12 19.4V6.4M18.6 19.4v-9.4"/>',
  list: '<path d="M8.4 6.6h11.2M8.4 12h11.2M8.4 17.4h11.2M4.4 6.6h.2M4.4 12h.2M4.4 17.4h.2"/>',
  share: '<path d="M12 15.4V4.6M8.4 8.2 12 4.6l3.6 3.6"/><path d="M5 13.4v5a1.6 1.6 0 0 0 1.6 1.6h10.8a1.6 1.6 0 0 0 1.6-1.6v-5"/>',
  link: '<path d="M10.2 13.8a3.4 3.4 0 0 0 4.8 0l2.4-2.4a3.4 3.4 0 0 0-4.8-4.8l-1.2 1.2"/><path d="M13.8 10.2a3.4 3.4 0 0 0-4.8 0l-2.4 2.4a3.4 3.4 0 0 0 4.8 4.8l1.2-1.2"/>',
  crop: '<path d="M7 3.4v13.6h13.6"/><path d="M3.4 7H17v13.6"/>',
  tag: '<path d="M4.4 11.2V4.4h6.8l8.4 8.4-6.8 6.8z"/><circle cx="8.6" cy="8.6" r="1.2" fill="currentColor" stroke="none"/>',
  calendar: '<rect x="4" y="5.6" width="16" height="14.4" rx="1.6"/><path d="M4 10.2h16M8.4 3.4v4.2M15.6 3.4v4.2"/>',
  target: '<circle cx="12" cy="12" r="8"/><circle cx="12" cy="12" r="3.4"/>',
  leaf: '<path d="M5 19c0-8 5-13 15-13 0 10-5 14-12 14H5z"/><path d="M8 16c2-3 5-5 8-6"/>',
  save: '<path d="M5 4.6h11l3.4 3.4v11.4H5z"/><path d="M8.6 4.6v5.2h6.8V4.6M8.6 19.4v-5.6h6.8v5.6"/>',
  terminal: '<rect x="3.4" y="4.6" width="17.2" height="14.8" rx="1.6"/><path d="m7 9.4 3 2.6-3 2.6M12.4 15h4.2"/>',
  ram: '<rect x="3.4" y="7.4" width="17.2" height="9.2" rx="1.4"/><path d="M7 16.6v2M11 16.6v2M13 16.6v2M17 16.6v2M7 7.4V5.4M17 7.4V5.4"/>',
  dot: '<circle cx="12" cy="12" r="3" fill="currentColor" stroke="none"/>',
  grid4: '<rect x="3.6" y="3.6" width="7" height="7"/><rect x="13.4" y="3.6" width="7" height="7"/><rect x="3.6" y="13.4" width="7" height="7"/><rect x="13.4" y="13.4" width="7" height="7"/>',
  expand: '<path d="M9.4 4.4H4.4v5M14.6 4.4h5v5M19.6 14.6v5h-5M4.4 14.6v5h5"/>',
  map: '<path d="m3.6 6.4 5.4-2.4 6 2.4 5.4-2.4v13.6L15 20l-6-2.4-5.4 2.4z"/><path d="M9 4v13.6M15 6.4V20"/>',
  sparkles: '<path d="M12 4.4 13.6 9l4.6 1.6-4.6 1.6L12 16.8l-1.6-4.6L5.8 10.6 10.4 9z"/><path d="M18 16.4l.7 2 2 .7-2 .7-.7 2-.7-2-2-.7 2-.7z"/>',
};

function icon(name, cls = '') {
  const body = ICONS[name] || ICONS.dot;
  return `<svg class="ico ${cls}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${body}</svg>`;
}

/* Wordmark: AERIX with the characteristic open "A" */
function wordmark(cls = '') {
  return `<span class="wordmark ${cls}">A<span class="wordmark-e">E</span>RIX</span>`;
}

function mark(cls = '') {
  return `<span class="mark ${cls}"><svg viewBox="0 0 64 64" fill="none" aria-hidden="true">
    <path d="M32 6 58 56H43.5L32 34.4 20.5 56H6z" fill="url(#mk)"/>
    <path d="M32 30 41 49H23z" fill="#0d0d0e" opacity=".85"/>
    <defs><linearGradient id="mk" x1="10" y1="8" x2="54" y2="52" gradientUnits="userSpaceOnUse">
      <stop stop-color="#F3ECDF"/><stop offset=".5" stop-color="#CFC6B4"/><stop offset="1" stop-color="#8F887C"/>
    </linearGradient></defs></svg></span>`;
}
