/* AERIX — account flows, create/edit instance, installers, gamepad */

/* ---------------- account chooser ---------------- */
SCREENS.accounts = () => `<div class="auth-split">
  <div class="auth-hero">
    <div class="auth-hero-bg"></div>
    <div class="auth-hero-city"></div>
    <div class="auth-hero-glow"></div>
    <div class="auth-hero-inner">
      ${mark('auth-mark')}
      <div class="auth-wordmark">AERIX</div>
      <div class="auth-kicker">MINECRAFT LAUNCHER</div>
      <div class="auth-rule"></div>
      <h1 class="auth-title">Choose your account</h1>
      <p class="auth-sub">Sign in with your preferred account to continue and start playing on AERIX.</p>
    </div>
    <div class="auth-hero-foot">A BETTER MINECRAFT EXPERIENCE</div>
  </div>
  <div class="auth-body">
    <div class="auth-body-top">
      <button class="topbar-back" data-nav="home">${icon('arrowLeft')}</button>
      <span style="font-size:12.5px">Back</span>
      <div class="right">AERIX LAUNCHER<br>PLAY · EXPLORE · BELONG</div>
    </div>
    <button class="auth-option is-featured" onclick="go('microsoft')">
      <span class="auth-option-ico"><span class="ms-logo"><i></i><i></i><i></i><i></i></span></span>
      <span class="auth-option-copy"><span class="auth-option-title">Microsoft account</span>
        <span class="auth-option-desc">Play with your official Minecraft account</span></span>
      ${icon('chevronRight')}
    </button>
    <button class="auth-option" onclick="go('elyby')">
      <span class="auth-option-ico">${icon('shield')}</span>
      <span class="auth-option-copy"><span class="auth-option-title">Ely.by account</span>
        <span class="auth-option-desc">Use your Ely.by account</span></span>
      ${icon('chevronRight')}
    </button>
    <button class="auth-option" onclick="go('local')">
      <span class="auth-option-ico">${icon('user')}</span>
      <span class="auth-option-copy"><span class="auth-option-title">Offline profile</span>
        <span class="auth-option-desc">Play locally, no account required</span></span>
      ${icon('chevronRight')}
    </button>
    <div class="auth-divider">Different ways to play. The same great experience.</div>
    <div class="auth-note">${icon('shield')}<span>Your data is safe with us. We never store your Microsoft credentials.</span></div>
  </div>
</div>`;

/* ---------------- ely.by ---------------- */
SCREENS.elyby = () => `<div class="auth-page">
  <div class="auth-page-bg"></div>
  <div class="auth-page-top">
    <button class="back-circle" data-nav="back">${icon('arrowLeft')}</button>
    <div class="right">AERIX<br>PEOPLE · IDEAS · TOMORROW</div>
  </div>
  <div class="auth-side auth-side--left">PEOPLE<br>IDEAS<br>A BRIGHTER<br>TOMORROW<br>—</div>
  <div class="auth-side auth-side--right">INTELLIGENCE<br>FOR A KINDER WORLD<br>—</div>
  <div class="auth-form">
    ${mark()}
    <h1 class="auth-form-title">Sign in with Ely.by</h1>
    <p class="auth-form-sub">One account. A more intelligent tomorrow.</p>
    <label class="icon-input">${icon('user')}<input placeholder="Username or email" value="NotSteve" />${icon('check', 'tail')}</label>
    <label class="icon-input">${icon('lock')}<input type="password" placeholder="Password" value="••••••••••" />
      <span class="tail" onclick="toast('Password visibility')">${icon('eye')}</span></label>
    <div class="auth-form-row">
      <span class="checkbox is-on">${icon('check')}</span>
      <span>Remember this account</span>
      <button class="right" onclick="go('accounts')">Switch account</button>
    </div>
    ${btn('Sign in', { iconRight: 'arrowRight', wide: true, size: 'lg', action: "signIn('Ely.by')" })}
    <div class="auth-form-foot">
      <div class="auth-divider">New to ELY.BY?</div>
      <div style="text-align:center"><button class="auth-small" onclick="toast('Create an ELY.BY account')" style="color:var(--text);font-size:12.5px">Create an account</button></div>
      <div class="auth-small">By continuing, you agree to the ELY.BY <b>Privacy Policy</b>.</div>
    </div>
  </div>
</div>`;

/* ---------------- microsoft connect ---------------- */
SCREENS.microsoft = () => `<div class="ms-connect">
  <div class="ms-connect-top">
    <button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>
    <div class="brand-inline">${mark()}${wordmark()}</div>
    <div class="right">WORK SMARTER<br>GO FURTHER</div>
  </div>
  <div class="ms-connect-head">
    <h1 class="ms-connect-title">Connect Microsoft account</h1>
    <div class="ms-connect-kicker">Secure. Seamless. More together.</div>
  </div>
  <div class="ms-cols">
    <div class="ms-col">
      <div class="ms-signin">
        <span class="ms-logo"><i></i><i></i><i></i><i></i></span>
        <div class="ms-signin-copy">
          <h2>Sign in with Microsoft</h2>
          <p>Connect your Microsoft account to access your Minecraft profile, purchases and Realms — all inside AERIX.</p>
        </div>
      </div>
      <div class="ms-features">
        <div class="ms-feature">${icon('shield')}Your data stays secure</div>
        <div class="ms-feature">${icon('users')}Works with your existing Microsoft account</div>
        <div class="ms-feature">${icon('link')}Quick and easy setup</div>
      </div>
    </div>
    <div class="ms-col ms-col--right">
      <button class="btn btn--primary ms-cta" onclick="go('oauth')">
        <span class="ms-logo"><i></i><i></i><i></i><i></i></span>Continue to Microsoft ${icon('chevronRight')}
      </button>
      <div class="ms-cta-note">${icon('expand')}
        <span>Authentication will open securely in your browser.<br>
          <span style="color:var(--dim)">You'll be returned to AERIX after signing in.</span></span>
      </div>
      <div style="margin-top:auto;padding-bottom:12px" class="hint">By continuing you accept the Microsoft Services Agreement.</div>
    </div>
  </div>
  <div class="ms-connect-foot">${icon('shield')}SECURE ACCOUNT CONNECTION</div>
</div>`;

/* ---------------- microsoft oauth ---------------- */
SCREENS.oauth = () => `<div class="oauth-page">
  <div class="big-a">${mark()}</div>
  <div class="oauth-top">
    <button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>
    <div class="spacer"></div>
    <div class="oauth-brand">${mark()}${wordmark()}</div>
    <div class="spacer"></div>
    <button class="topbar-back" onclick="go('accounts')">${icon('close')}</button>
  </div>
  <div class="oauth-card">
    <div class="oauth-ms"><span class="ms-logo"><i></i><i></i><i></i><i></i></span><span>Microsoft</span></div>
    <h2>Sign in</h2>
    <div class="oauth-field"><input placeholder="Email, phone, or Skype" value="notsteve@outlook.com" /></div>
    <div class="oauth-actions"><button class="oauth-next" onclick="finishSignIn()">Next</button></div>
    <div class="oauth-links">Sign-in options</div>
  </div>
</div>`;

/* ---------------- offline profile ---------------- */
SCREENS.local = () => `<div class="offline">
  <div class="ms-connect-top" style="border:0;padding-bottom:0">
    <button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>
    <div class="brand-inline">${mark()}${wordmark()}</div>
    <div class="right">PLAY ANYWHERE<br>YOUR WAY</div>
  </div>
  <div class="offline-body">
    <div class="offline-left">
      <h1 class="offline-title">Offline Profile</h1>
      <p class="offline-sub">Play AERIX offline using a local username.<br>Your progress will be saved on this device.</p>
      <div class="offline-features">
        <div class="offline-feature"><span class="offline-feature-ico">${icon('monitor')}</span>
          <span class="offline-feature-copy"><span class="offline-feature-title">Same core experience</span>
            <span class="offline-feature-desc">Enjoy the full game offline.</span></span></div>
        <div class="offline-feature"><span class="offline-feature-ico">${icon('layers')}</span>
          <span class="offline-feature-copy"><span class="offline-feature-title">Saved locally</span>
            <span class="offline-feature-desc">Your progress stays on this device.</span></span></div>
        <div class="offline-feature"><span class="offline-feature-ico">${icon('wifi')}</span>
          <span class="offline-feature-copy"><span class="offline-feature-title">No internet required</span>
            <span class="offline-feature-desc">Play anytime, anywhere.</span></span></div>
      </div>
      <div class="offline-left-foot">AERIX<br>WORLDS AWAIT</div>
    </div>
    <div class="offline-card">
      <div class="offline-label">Username</div>
      <div class="offline-input">
        <input class="text-input" value="${S.offlineName}" oninput="setOfflineName(this.value)" />
        <button class="clear">${icon('close')}</button>
      </div>
      <div class="offline-hint">3–16 characters. Letters, numbers and spaces only.</div>
      <div class="offline-label" style="margin-top:22px">Avatar preview</div>
      <div class="offline-avatar">
        <span class="avatar-circle">${headArt()}</span>
        <span class="offline-avatar-copy">
          <span class="offline-avatar-name">${S.offlineName || 'Player'}</span>
          <span class="offline-avatar-tag">Offline player<br>Same game.<br>A different path.</span>
        </span>
      </div>
      <button class="btn btn--primary btn--lg" style="letter-spacing:.26em" onclick="signIn('Offline')">Continue offline ${icon('chevronRight')}</button>
      <div class="offline-note">${icon('info')}<span>Multiplayer, friends and online features are not available in offline mode.</span></div>
    </div>
  </div>
</div>`;

/* ---------------- create instance ---------------- */
SCREENS.create = () => {
  const types = [
    ['vanilla', 'cube', 'Vanilla', 'Pure Minecraft experience.<br>No mods, just the game as intended.'],
    ['fabric', 'layers', 'Fabric', 'Lightweight, fast and modern.<br>Ideal for most modpacks and mods.'],
    ['forge', 'gear', 'Forge', 'Stable and widely supported.<br>Great for larger modpacks.'],
    ['other', 'sparkles', 'Other loaders', 'Use alternative loaders like Quilt, NeoForge<br>or custom configurations.'],
  ];
  return `<div class="create-page">
    <div class="create-head">
      <button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>
      <div class="create-head-center">
        <h1 class="create-title">Create Instance</h1>
        <div class="create-sub">Choose a profile type and configure your instance</div>
      </div>
    </div>
    <div class="type-list">
      ${types.map(([id, ic, title, desc]) => `<label class="type-card ${S.createType === id ? 'is-active' : ''}" onclick="setCreateType('${id}')">
        <span class="type-ico">${icon(ic)}</span>
        <span class="type-copy"><span class="type-title">${title}</span><span class="type-desc">${desc}</span></span>
        <span class="radio ${S.createType === id ? 'is-on' : ''}"></span>
      </label>`).join('')}
    </div>
    <div class="create-fields">
      <div class="field">
        <div class="field-label"><span class="kicker">MINECRAFT VERSION</span></div>
        ${select({ id: 'createVersion', options: ['1.21.4', '1.21.3', '1.20.4', '1.20.1', '1.19.4'], value: S.createVersion, width: 0, action: 'setSimple', attrs: 'style="width:100%"' })}
      </div>
      <div class="field">
        <div class="field-label"><span class="kicker">INSTANCE NAME</span></div>
        <input class="text-input" value="${S.createName}" oninput="setCreateName(this.value)" placeholder="My Instance" />
      </div>
    </div>
    <div class="create-foot">
      <button class="btn btn--primary btn--wide" style="height:58px;letter-spacing:.26em" onclick="createInstance()">Create instance ${icon('arrowRight')}</button>
    </div>
  </div>`;
};

/* ---------------- instance editor ---------------- */
SCREENS.editor = () => {
  const inst = DATA.instances[S.editInstance];
  return `<div class="editor">
    <div class="editor-head">
      <button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>
      <span class="editor-title">Edit Instance</span>
      <div class="right"><div class="brand-inline">${wordmark()}</div></div>
    </div>
    <div class="editor-body">
      <div class="editor-col">
        <span class="kicker">INSTANCE ICON</span>
        <div class="editor-icon-row">
          <span class="instance-icon">${art(inst.art)}<span class="edit-badge">${icon('edit')}</span></span>
          <div class="field" style="flex:1">
            <span class="kicker">INSTANCE NAME</span>
            <input class="text-input" value="${inst.name}" style="margin-top:8px" />
          </div>
        </div>
        <div class="field">
          <span class="kicker">MINECRAFT VERSION</span>
          ${select({ id: 'editVersion', options: ['1.21.4', '1.21.3', '1.20.4', '1.20.1'], value: inst.version, width: 0, action: 'setSimple' })}
        </div>
        <div class="field">
          <span class="kicker">DEFAULT CONTROL PRESET</span>
          ${select({ id: 'editPreset', options: ['Touch', 'Classic', 'Compact Touch', 'Gamepad'], value: 'Touch', width: 0, action: 'setSimple' })}
          <span class="hint">Sets the default control layout for this instance.</span>
        </div>
        <div class="editor-col-foot"><span>AERIX INSTANCE</span><span>1.21.4</span></div>
      </div>
      <div class="editor-col editor-col--right">
        <div class="field">
          <span class="kicker">JAVA RUNTIME</span>
          ${select({ id: 'editJava', options: ['Bundled Java 21 (Recommended)', 'Java 17 (system)'], value: 'Bundled Java 21 (Recommended)', width: 0, action: 'setSimple' })}
        </div>
        <div class="field">
          <div class="field-label"><span class="kicker">MEMORY ALLOCATION</span><span style="font-size:13px" id="editMemOut">${S.editMem} GB</span></div>
          ${slider({ id: 'editMem', min: 1, max: 8, step: 1, value: S.editMem, outId: 'editMemOut', suffix: ' GB', action: 'slideEditMem' })}
          <div class="mem-scale"><span>1 GB</span><span>8 GB</span></div>
        </div>
        <div class="field">
          <span class="kicker">JVM ARGUMENTS</span>
          <div class="jvm-wrap">
            <textarea class="textarea" rows="2" style="min-height:64px" oninput="setJvm(this.value)">${S.editJvm}</textarea>
            <button class="jvm-expand">${icon('expand')}</button>
          </div>
        </div>
        <div class="field">
          <span class="kicker">RENDERER</span>
          ${select({ id: 'editRenderer', options: ['Default (Auto)', 'Vulkan', 'OpenGL', 'GL4ES'], value: 'Default (Auto)', width: 0, action: 'setSimple' })}
        </div>
        <div class="setting-row" style="border:0;padding:6px 0">
          <div class="setting-copy"><span class="setting-title" style="font-size:11px;letter-spacing:.2em">SHARED GAME DATA</span>
            <span class="setting-desc">Share saves, resource packs and other game data with other instances.</span></div>
          <div class="setting-control">${switchCtl(false, "toast('Shared game data toggled')")}</div>
        </div>
        <div class="editor-col-foot"><span>AERIX INSTANCE</span><span>SAVE CHANGES BELOW</span></div>
      </div>
    </div>
    <div class="editor-foot">
      <button class="btn-delete" onclick="go('deleteconfirm')">${icon('trash')}<span>Delete</span></button>
      <button class="btn btn--primary btn-save" onclick="toast('Instance saved')">${icon('save')} Save</button>
    </div>
  </div>`;
};

/* ---------------- forge installer ---------------- */
SCREENS.forge = () => `<div class="forge">
  <div class="ms-connect-top" style="padding:16px 30px">
    <button class="topbar-back" data-nav="back">${icon('arrowLeft')}</button>
    <div class="brand-inline">${mark()}<span class="wordmark" style="font-size:15px">AERIX</span>
      <span class="kicker" style="letter-spacing:.3em;margin-left:6px">FORGE</span></div>
    <div class="right">MODS POWER GREATER WORLDS —</div>
  </div>
  <div class="forge-body">
    <h1 class="forge-title">Install Forge</h1>
    <p class="forge-sub">Set your version, choose a Forge build, and install with AERIX.</p>

    <div class="forge-row">
      <div class="forge-field field">
        <span class="kicker">MINECRAFT VERSION</span>
        <div class="forge-select" style="margin-top:8px">${icon('cube')}
          ${select({ id: 'forgeMc', options: ['1.20.1', '1.20.4', '1.19.4', '1.12.2'], value: S.forgeVersion, width: 0, action: 'setSimple' })}</div>
      </div>
      <div class="forge-hint">Forge versions are tied to a specific Minecraft version.</div>
    </div>

    <div class="forge-row">
      <div class="forge-field field">
        <span class="kicker">FORGE BUILD</span>
        <div class="forge-select" style="margin-top:8px">${icon('gear')}
          ${select({ id: 'forgeBuild', options: DATA.forgeBuilds, value: S.forgeBuild, width: 0, action: 'setSimple' })}</div>
      </div>
      <div class="forge-hint">Stable build for ${S.forgeVersion}.<br>Recommended for most players.</div>
    </div>

    <div class="forge-row">
      <div class="forge-field field">
        <span class="kicker">INSTALL PATH / PROFILE NAME</span>
        <div class="browse-field" style="margin-top:8px">
          <input class="text-input" value="${S.forgeName}" oninput="setForgeName(this.value)" />
          <button class="btn btn--ghost" style="height:56px" onclick="go('filebrowser')">Browse</button>
        </div>
      </div>
      <div class="forge-hint">Installs to your .minecraft directory<br>as a new profile.</div>
    </div>

    <div class="advanced-toggle">${icon('gear')}<span style="letter-spacing:.16em;text-transform:uppercase;font-size:11px">Advanced options</span>
      ${icon('chevronDown')}<span class="right">JVM arguments, game directory, additional configuration. ${icon('chevronDown')}</span></div>

    <div class="info-strip">${icon('info')}
      <span><b>Forge 47.3.10 is compatible with Minecraft 1.20.1.</b>You can add mods after installation from the Mods page.</span></div>

    <div class="forge-foot">
      <span class="ring--lg">${icon('check')}</span>
      <span class="ready-copy"><span class="ready-title" style="font-size:16px;letter-spacing:.14em;text-transform:uppercase">Ready to install</span>
        <span class="ready-sub" style="font-size:12px">Everything looks good. Click install to continue.</span></span>
      <button class="btn btn--primary" onclick="startInstall()">${icon('download')} Install</button>
    </div>
  </div>
</div>`;

/* ---------------- gamepad mapping ---------------- */
function controllerArt(active) {
  return `<svg viewBox="0 0 660 430" fill="none" aria-hidden="true">
    <defs>
      <linearGradient id="pad" x1="330" y1="70" x2="330" y2="380" gradientUnits="userSpaceOnUse">
        <stop stop-color="#242428"/><stop offset="1" stop-color="#121214"/>
      </linearGradient>
      <linearGradient id="grip" x1="330" y1="200" x2="330" y2="400" gradientUnits="userSpaceOnUse">
        <stop stop-color="#1B1B1E"/><stop offset="1" stop-color="#0C0C0D"/>
      </linearGradient>
    </defs>
    <path d="M196 96 C 246 66 414 66 464 96 C 510 124 534 186 560 258 C 588 336 552 392 506 392 C 470 392 452 356 430 330 C 412 308 386 300 330 300 C 274 300 248 308 230 330 C 208 356 190 392 154 392 C 108 392 72 336 100 258 C 126 186 150 124 196 96 Z"
      fill="url(#pad)" stroke="#3B3B42" stroke-width="1.6"/>
    <path d="M190 120 C 240 100 420 100 470 120" stroke="#3A3A40" stroke-width="1.2" opacity=".7"/>
    <rect x="150" y="88" width="74" height="26" rx="12" transform="rotate(-14 187 101)" fill="#1E1E22" stroke="#3E3E45"/>
    <rect x="436" y="88" width="74" height="26" rx="12" transform="rotate(14 473 101)" fill="#1E1E22" stroke="#3E3E45"/>
    <text x="187" y="107" transform="rotate(-14 187 107)" fill="#9C978E" font-size="11" text-anchor="middle" letter-spacing="1">LT</text>
    <text x="473" y="107" transform="rotate(14 473 107)" fill="#9C978E" font-size="11" text-anchor="middle" letter-spacing="1">RT</text>
    <rect x="146" y="120" width="78" height="26" rx="12" transform="rotate(-14 185 133)" fill="#1A1A1E" stroke="#3A3A41"/>
    <rect x="436" y="120" width="78" height="26" rx="12" transform="rotate(14 475 133)" fill="#1A1A1E" stroke="#3A3A41"/>
    <text x="185" y="139" transform="rotate(-14 185 139)" fill="#7E7A73" font-size="10" text-anchor="middle">LB</text>
    <text x="475" y="139" transform="rotate(14 475 139)" fill="#7E7A73" font-size="10" text-anchor="middle">RB</text>

    <!-- left stick -->
    <circle cx="236" cy="196" r="44" fill="#1A1A1D" stroke="#46464D" stroke-width="1.4"/>
    <circle cx="236" cy="196" r="30" fill="#26262B" stroke="#55555E"/>
    <circle cx="236" cy="196" r="22" fill="url(#grip)" stroke="#3A3A42"/>
    <!-- dpad -->
    <path d="M212 286h18v-18h18v18h18v18h-18v18h-18v-18h-18z" fill="#26262B" stroke="#4A4A52" stroke-width="1.2"/>
    <!-- right stick -->
    <circle cx="424" cy="256" r="38" fill="#1A1A1D" stroke="#46464D" stroke-width="1.4"/>
    <circle cx="424" cy="256" r="26" fill="#26262B" stroke="#55555E"/>
    <circle cx="424" cy="256" r="19" fill="url(#grip)" stroke="#3A3A42"/>
    <!-- face buttons -->
    <circle cx="470" cy="164" r="16" fill="#1E1E22" stroke="#4E4E57"/><text x="470" y="169" fill="#BDB8AE" font-size="12" text-anchor="middle">Y</text>
    <circle cx="508" cy="196" r="16" fill="#1E1E22" stroke="#4E4E57"/><text x="508" y="201" fill="#BDB8AE" font-size="12" text-anchor="middle">B</text>
    <circle cx="432" cy="196" r="16" fill="#1E1E22" stroke="#4E4E57"/><text x="432" y="201" fill="#BDB8AE" font-size="12" text-anchor="middle">X</text>
    <circle cx="470" cy="228" r="16" fill="#1E1E22" stroke="#4E4E57"/><text x="470" y="233" fill="#BDB8AE" font-size="12" text-anchor="middle">A</text>
    <!-- centre buttons -->
    <rect x="296" y="176" width="22" height="16" rx="4" fill="#222226" stroke="#44444B"/>
    <rect x="346" y="176" width="22" height="16" rx="4" fill="#222226" stroke="#44444B"/>
    <path d="M330 148l14 24h-28z" fill="#2A2A2F" stroke="#4B4B52"/>
    <path d="M330 132c-26 0-44 16-52 34" stroke="#4A4A52" stroke-width="1" opacity=".5"/>
    <text x="330" y="352" fill="#7E7A73" font-size="18" text-anchor="middle" letter-spacing="8">AERIX</text>
    <text x="330" y="374" fill="#57544E" font-size="9" text-anchor="middle" letter-spacing="4">PLAY YOUR WAY</text>
  </svg>`;
}

SCREENS.gamepad = () => shell({
  active: 'controls',
  topbar: `<div class="brand-inline">${mark()}${wordmark()}</div><div class="topbar-divider"></div>
    <div><div class="topbar-title" style="font-size:14px">CONTROL MAPPING</div>
      <div class="kicker" style="margin-top:6px;letter-spacing:.26em">CUSTOMIZE YOUR CONTROLS</div></div>
    <div class="topbar-split">
      <button class="gp-select" onclick="toast('Select controller')">
        ${icon('gamepad')}<span class="gp-copy"><b>AERIX Pad</b><span>Connected</span></span>${icon('chevronDown', 'chev')}
      </button>
    </div>`,
  content: `<div class="gp-body">
    <div class="gp-art">${controllerArt()}
      <div class="gp-art-foot"><div class="auth-wordmark" style="font-size:14px">AERIX</div>
        <span class="kicker">PLAY YOUR WAY</span></div>
    </div>
    <div class="gp-map">
      <div class="gp-map-head"><span class="kicker">ACTION MAPPING</span><span class="right">TAP A ROW TO CHANGE</span></div>
      ${DATA.gamepadActions.map((a, i) => `<button class="gp-row ${i === 0 ? 'is-active' : ''}" onclick="setGamepadRow(${i})">
        <span class="glyph ${a.glyph === 'stick' ? 'glyph--stick' : a.glyph.length > 1 ? 'glyph--wide' : ''}">${a.glyph === 'stick' ? '' : a.glyph}</span>
        <span class="gp-row-title">${a.action}</span>
        <span class="gp-row-map">${a.map}</span>${icon('chevronRight', 'chev')}
      </button>`).join('')}
    </div>
  </div>
  <div class="gp-foot">
    <button class="btn btn--ghost" onclick="toast('Mapping reset to defaults')">${icon('refresh')} Reset to defaults</button>
    <button class="btn btn--primary btn-save" onclick="toast('Mapping saved')">${icon('download')} Save mapping</button>
    <span class="kicker">PRECISION<br>BUILDS BETTER PLAY</span>
  </div>`,
});
