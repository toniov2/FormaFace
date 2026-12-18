const PALETTES = {
  sage: {
    name: 'Pixel Шалфей',
    primary: '#B8F1C2',
    onPrimary: '#0A3218',
    primaryContainer: '#1F4229',
    onPrimaryContainer: '#D9F9DF',
    tertiary: '#CAE6FF',
    tertiaryContainer: '#1E374B',
    surfaceCard: '#141816',
  },
  indigo: {
    name: 'Pixel Индиго',
    primary: '#C2C9FF',
    onPrimary: '#17236E',
    primaryContainer: '#262F66',
    onPrimaryContainer: '#E6E9FF',
    tertiary: '#F4BED0',
    tertiaryContainer: '#3E222E',
    surfaceCard: '#141620',
  },
  coral: {
    name: 'Pixel Коралл',
    primary: '#FFB5AA',
    onPrimary: '#5D130E',
    primaryContainer: '#4B1E1B',
    onPrimaryContainer: '#FFE5E1',
    tertiary: '#FFDF99',
    tertiaryContainer: '#403112',
    surfaceCard: '#1A1414',
  },
  sky: {
    name: 'Pixel Небо',
    primary: '#9AD5FF',
    onPrimary: '#00344F',
    primaryContainer: '#17364B',
    onPrimaryContainer: '#D9EEFF',
    tertiary: '#9BF0CB',
    tertiaryContainer: '#143A2A',
    surfaceCard: '#12181E',
  },
  lavender: {
    name: 'Лаванда Soft',
    primary: '#D9C4FF',
    onPrimary: '#391D72',
    primaryContainer: '#352659',
    onPrimaryContainer: '#F0E6FF',
    tertiary: '#FFBFD6',
    tertiaryContainer: '#462231',
    surfaceCard: '#17141E',
  },
};

const LAYOUT_NAMES = {
  KINETIC_RING: 'Pixel Concentric',
  STACKED_EXPRESSIVE: 'Pixel Big Time',
  PILL_SPLIT: 'Pixel Shapes M3',
  ANALOG_CAPSULE: 'Pixel Pilot Аналог',
  EDITORIAL_MINIMAL: 'Pixel Minimal',
};

const SHAPE_NAMES = {
  CIRCLE: 'Круг',
  CLOVER: 'Клевер 4',
  SCALLOP_STAR: 'Звезда M3',
  COOKIE_9: 'Печенье 9',
  ARCH: 'Арка M3',
  GEM: 'Кристалл',
  SHIELD: 'Щит M3',
};

const SHORTCUTS = {
  WORKOUT: {
    title: 'Шорткат: Тренировка',
    desc: 'Нажатие на счётчик шагов на циферблате мгновенно открывает быстрый старт тренировки (Бег / Ходьба / Велосипед / Силовая).',
    stat: 'Бег • 00:14:28 • 138 уд/мин • 142 ккал',
  },
  HEART_RATE: {
    title: 'Шорткат: Пульс',
    desc: 'Открывает кардиозоны и живую телеметрию пульса с Redmi Watch 6 Active.',
    stat: '72 уд/мин • Спокойная зона',
  },
  TIMER: {
    title: 'Шорткат: Таймер',
    desc: 'Быстрый обратный отсчёт (1 / 3 / 5 / 10 мин) прямо из виджета или системных часов Android.',
    stat: '03:00 • Готов к запуску',
  },
  ALARM: {
    title: 'Шорткат: Будильник',
    desc: 'Быстрый переход к системным будильникам или установка будильника в один тап.',
    stat: '07:00 • 08:30 • 09:00',
  },
  CALENDAR: {
    title: 'Шорткат: Календарь',
    desc: 'Отображает полную дату и запускает приложение Календарь.',
    stat: new Date().toLocaleDateString('ru-RU', { weekday: 'long', day: 'numeric', month: 'long' }),
  },
};

const state = {
  layout: 'KINETIC_RING',
  shape: 'CIRCLE',
  palette: 'sage',
  aod: false,
};

function polarLobePath(cx, cy, r, lobes, amp) {
  const pts = [];
  const steps = 72;
  const base = 1 - amp;
  for (let i = 0; i <= steps; i++) {
    const a = (i / steps) * Math.PI * 2;
    const modR = r * (base + amp * Math.cos(lobes * a));
    pts.push(`${i === 0 ? 'M' : 'L'} ${(cx + Math.cos(a) * modR).toFixed(1)} ${(cy + Math.sin(a) * modR).toFixed(1)}`);
  }
  return pts.join(' ') + ' Z';
}

function buildShapeSvg(shape, cx, cy, r, fill, opacity = 0.34) {
  switch (shape) {
    case 'CLOVER': {
      const d = r * 0.42;
      const lr = r * 0.54;
      return `<g fill="${fill}" fill-opacity="${opacity}">
        <circle cx="${cx - d}" cy="${cy - d}" r="${lr}"/>
        <circle cx="${cx + d}" cy="${cy - d}" r="${lr}"/>
        <circle cx="${cx - d}" cy="${cy + d}" r="${lr}"/>
        <circle cx="${cx + d}" cy="${cy + d}" r="${lr}"/>
        <circle cx="${cx}" cy="${cy}" r="${r * 0.6}"/>
      </g>`;
    }
    case 'SCALLOP_STAR':
      return `<path d="${polarLobePath(cx, cy, r, 12, 0.12)}" fill="${fill}" fill-opacity="${opacity}"/>`;
    case 'COOKIE_9':
      return `<path d="${polarLobePath(cx, cy, r, 9, 0.11)}" fill="${fill}" fill-opacity="${opacity}"/>`;
    case 'ARCH':
      return `<path d="M ${cx - r * 0.88} ${cy + r * 0.78} L ${cx - r * 0.88} ${cy - r * 0.1} A ${r * 0.88} ${r * 0.88} 0 0 1 ${cx + r * 0.88} ${cy - r * 0.1} L ${cx + r * 0.88} ${cy + r * 0.78} Q ${cx + r * 0.88} ${cy + r * 0.94} ${cx + r * 0.68} ${cy + r * 0.94} L ${cx - r * 0.68} ${cy + r * 0.94} Q ${cx - r * 0.88} ${cy + r * 0.94} ${cx - r * 0.88} ${cy + r * 0.78} Z" fill="${fill}" fill-opacity="${opacity}"/>`;
    case 'GEM':
      return `<rect x="${cx - r * 0.76}" y="${cy - r * 0.76}" width="${r * 1.52}" height="${r * 1.52}" rx="${r * 0.24}" transform="rotate(45 ${cx} ${cy})" fill="${fill}" fill-opacity="${opacity}"/>`;
    case 'SHIELD':
      return `<path d="M ${cx} ${cy - r} L ${cx + r * 0.9} ${cy - r * 0.64} Q ${cx + r * 0.95} ${cy + r * 0.45} ${cx} ${cy + r} Q ${cx - r * 0.95} ${cy + r * 0.45} ${cx - r * 0.9} ${cy - r * 0.64} Z" fill="${fill}" fill-opacity="${opacity}"/>`;
    case 'CIRCLE':
    default:
      return `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${fill}" fill-opacity="${opacity}"/>`;
  }
}

function getTimeParts() {
  const now = new Date();
  const hh = String(now.getHours()).padStart(2, '0');
  const mm = String(now.getMinutes()).padStart(2, '0');
  const days = ['ВС', 'ПН', 'ВТ', 'СР', 'ЧТ', 'ПТ', 'СБ'];
  return {
    hh,
    mm,
    hours24: now.getHours(),
    minutes: now.getMinutes(),
    dateShort: `${days[now.getDay()]} ${now.getDate()}`,
  };
}

function renderWatchface() {
  const svg = document.getElementById('watch-svg');
  const pal = PALETTES[state.palette];
  const t = getTimeParts();

  document.getElementById('stage-layout-badge').textContent = LAYOUT_NAMES[state.layout];
  document.getElementById('stage-preset-title').textContent =
    `${pal.name} • ${SHAPE_NAMES[state.shape]} • ${state.aod ? 'AOD Ч/Б' : '390×450'}`;

  if (state.aod) {
    if (state.layout === 'ANALOG_CAPSULE') {
      const hAng = (((t.hours24 % 12) + t.minutes / 60) * 30 - 90) * (Math.PI / 180);
      const mAng = (t.minutes * 6 - 90) * (Math.PI / 180);
      let ticks = '';
      for (let i = 0; i < 12; i++) {
        const a = (i * 30 - 90) * (Math.PI / 180);
        const r = 165;
        ticks += `<line x1="${195 + Math.cos(a) * r * 0.87}" y1="${225 + Math.sin(a) * r * 0.87}" x2="${195 + Math.cos(a) * r * 0.96}" y2="${225 + Math.sin(a) * r * 0.96}" stroke="${i % 3 === 0 ? '#8C8C92' : '#3A3A40'}" stroke-width="${i % 3 === 0 ? 5 : 3}" stroke-linecap="round"/>`;
      }
      svg.innerHTML = `
        <rect width="390" height="450" fill="#000"/>
        ${ticks}
        <line x1="195" y1="225" x2="${195 + Math.cos(hAng) * 80}" y2="${225 + Math.sin(hAng) * 80}" stroke="#EDEDED" stroke-width="15" stroke-linecap="round"/>
        <line x1="195" y1="225" x2="${195 + Math.cos(mAng) * 124}" y2="${225 + Math.sin(mAng) * 124}" stroke="#EDEDED" stroke-width="9" stroke-linecap="round"/>
        <circle cx="195" cy="225" r="9" fill="#000" stroke="#EDEDED" stroke-width="4"/>
        <text x="195" y="410" text-anchor="middle" fill="#8C8C92" font-family="Plus Jakarta Sans, sans-serif" font-weight="600" font-size="22">${t.dateShort}</text>
      `;
      return;
    }

    svg.innerHTML = `
      <rect width="390" height="450" fill="#000"/>
      <text x="195" y="102" text-anchor="middle" fill="#8C8C92" font-family="Plus Jakarta Sans, sans-serif" font-weight="600" font-size="22" letter-spacing="1.5">${t.dateShort}</text>
      <text x="195" y="218" text-anchor="middle" fill="#EDEDED" font-family="Plus Jakarta Sans, sans-serif" font-weight="700" font-size="112" letter-spacing="-4">${t.hh}</text>
      <text x="195" y="318" text-anchor="middle" fill="#8C8C92" font-family="Plus Jakarta Sans, sans-serif" font-weight="500" font-size="112" letter-spacing="-4">${t.mm}</text>
      <text x="195" y="392" text-anchor="middle" fill="#8C8C92" font-family="Plus Jakarta Sans, sans-serif" font-weight="500" font-size="20">86%</text>
    `;
    return;
  }

  // Active Mode Rendering
  const bgShape = state.shape !== 'CIRCLE' ? buildShapeSvg(state.shape, 195, 225, 134, pal.primaryContainer, 0.34) : '';
  const complications = `
    <g font-family="Plus Jakarta Sans, sans-serif" font-weight="700" font-size="20">
      <text x="195" y="54" text-anchor="middle" fill="${pal.tertiary}">${t.dateShort}</text>
      <g transform="translate(94, 400)">
        <circle cx="-30" cy="-6" r="14" fill="none" stroke="rgba(255,255,255,0.16)" stroke-width="3.5"/>
        <circle cx="-30" cy="-6" r="14" fill="none" stroke="${pal.primary}" stroke-width="3.5" stroke-dasharray="70 88" stroke-linecap="round"/>
        <text x="-4" y="1" fill="#F0F4F2">8420</text>
      </g>
      <g transform="translate(296, 400)">
        <circle cx="-26" cy="-6" r="14" fill="none" stroke="rgba(255,255,255,0.16)" stroke-width="3.5"/>
        <circle cx="-26" cy="-6" r="14" fill="none" stroke="${pal.tertiary}" stroke-width="3.5" stroke-dasharray="58 88" stroke-linecap="round"/>
        <text x="0" y="1" fill="#F0F4F2">72</text>
      </g>
    </g>
  `;

  if (state.layout === 'KINETIC_RING') {
    let ticks = '';
    for (let i = 0; i < 60; i++) {
      const a = ((i * 6 - t.minutes * 6 - 90) * Math.PI) / 180;
      const major = i % 5 === 0;
      const highlight = i % 15 === 0;
      const rOuter = 172;
      const rInner = major ? 152 : 161;
      ticks += `<line x1="${195 + Math.cos(a) * rInner}" y1="${225 + Math.sin(a) * rInner}" x2="${195 + Math.cos(a) * rOuter}" y2="${225 + Math.sin(a) * rOuter}" stroke="${highlight ? pal.primary : major ? 'rgba(255,255,255,0.65)' : 'rgba(255,255,255,0.22)'}" stroke-width="${major ? 3.5 : 1.8}" stroke-linecap="round"/>`;
    }
    svg.innerHTML = `
      <rect width="390" height="450" fill="#000"/>
      ${bgShape}
      ${ticks}
      <circle cx="195" cy="225" r="142" fill="none" stroke="${pal.primaryContainer}" stroke-opacity="0.55" stroke-width="11"/>
      <circle cx="195" cy="225" r="142" fill="none" stroke="${pal.primary}" stroke-width="11" stroke-dasharray="620 900" stroke-linecap="round" transform="rotate(-110 195 225)"/>
      <circle cx="195" cy="225" r="118" fill="none" stroke="${pal.tertiaryContainer}" stroke-opacity="0.5" stroke-width="8"/>
      <circle cx="195" cy="225" r="118" fill="none" stroke="${pal.tertiary}" stroke-width="8" stroke-dasharray="480 800" stroke-linecap="round" transform="rotate(110 195 225)"/>
      <rect x="102" y="182" width="186" height="86" rx="43" fill="${pal.surfaceCard}" stroke="${pal.primary}" stroke-opacity="0.55" stroke-width="2.5"/>
      <text x="195" y="241" text-anchor="middle" fill="#F2F4F8" font-family="Plus Jakarta Sans, sans-serif" font-weight="800" font-size="52" letter-spacing="-2">${t.hh}:${t.mm}</text>
      <text x="195" y="132" text-anchor="middle" fill="${pal.tertiary}" font-family="Plus Jakarta Sans, sans-serif" font-weight="700" font-size="18">${t.dateShort}</text>
      <text x="195" y="328" text-anchor="middle" fill="${pal.primary}" font-family="Plus Jakarta Sans, sans-serif" font-weight="700" font-size="18">8420 • 86%</text>
    `;
  } else if (state.layout === 'STACKED_EXPRESSIVE') {
    svg.innerHTML = `
      <rect width="390" height="450" fill="#000"/>
      ${buildShapeSvg(state.shape, 195, 224, 145, pal.primaryContainer, 0.36)}
      <text x="195" y="210" text-anchor="middle" fill="${pal.primary}" font-family="Plus Jakarta Sans, sans-serif" font-weight="800" font-size="122" letter-spacing="-4">${t.hh}</text>
      <text x="195" y="320" text-anchor="middle" fill="#F4F6F9" font-family="Plus Jakarta Sans, sans-serif" font-weight="700" font-size="122" letter-spacing="-4">${t.mm}</text>
      ${complications}
    `;
  } else if (state.layout === 'PILL_SPLIT') {
    svg.innerHTML = `
      <rect width="390" height="450" fill="#000"/>
      ${buildShapeSvg(state.shape, 108, 225, 84, pal.primaryContainer, 0.85)}
      ${buildShapeSvg(state.shape, 282, 225, 84, pal.surfaceCard, 0.96)}
      <text x="108" y="254" text-anchor="middle" fill="${pal.primary}" font-family="Plus Jakarta Sans, sans-serif" font-weight="800" font-size="82" letter-spacing="-3">${t.hh}</text>
      <text x="282" y="254" text-anchor="middle" fill="#F4F6F9" font-family="Plus Jakarta Sans, sans-serif" font-weight="700" font-size="82" letter-spacing="-3">${t.mm}</text>
      ${complications}
    `;
  } else if (state.layout === 'ANALOG_CAPSULE') {
    const hAng = (((t.hours24 % 12) + t.minutes / 60) * 30 - 90) * (Math.PI / 180);
    const mAng = (t.minutes * 6 - 90) * (Math.PI / 180);
    let markers = '';
    for (let i = 0; i < 12; i++) {
      const a = (i * 30 - 90) * (Math.PI / 180);
      const card = i % 3 === 0;
      markers += `<line x1="${195 + Math.cos(a) * (card ? 132 : 142)}" y1="${225 + Math.sin(a) * (card ? 132 : 142)}" x2="${195 + Math.cos(a) * 160}" y2="${225 + Math.sin(a) * 160}" stroke="${card ? pal.primary : 'rgba(255,255,255,0.55)'}" stroke-width="${card ? 7 : 3.5}" stroke-linecap="round"/>`;
    }
    svg.innerHTML = `
      <rect width="390" height="450" fill="#000"/>
      ${buildShapeSvg(state.shape, 195, 225, 134, pal.primaryContainer, 0.36)}
      ${markers}
      <line x1="195" y1="225" x2="${195 + Math.cos(hAng) * 78}" y2="${225 + Math.sin(hAng) * 78}" stroke="#F4F6F9" stroke-width="18" stroke-linecap="round"/>
      <line x1="195" y1="225" x2="${195 + Math.cos(mAng) * 124}" y2="${225 + Math.sin(mAng) * 124}" stroke="${pal.primary}" stroke-width="11" stroke-linecap="round"/>
      <circle cx="195" cy="225" r="11" fill="${pal.primary}"/>
      <circle cx="195" cy="225" r="5" fill="#000"/>
      ${complications}
    `;
  } else {
    svg.innerHTML = `
      <rect width="390" height="450" fill="#000"/>
      ${buildShapeSvg(state.shape, 286, 225, 80, pal.primaryContainer, 0.34)}
      <rect x="34" y="138" width="8" height="174" rx="4" fill="${pal.primary}"/>
      <text x="64" y="218" fill="#F4F6F9" font-family="Plus Jakarta Sans, sans-serif" font-weight="800" font-size="108" letter-spacing="-3">${t.hh}</text>
      <text x="64" y="314" fill="${pal.primary}" font-family="Plus Jakarta Sans, sans-serif" font-weight="600" font-size="108" letter-spacing="-3">${t.mm}</text>
      ${complications}
    `;
  }
}

function applyPaletteTokens(key) {
  const pal = PALETTES[key];
  const root = document.documentElement.style;
  root.setProperty('--md-sys-color-primary', pal.primary);
  root.setProperty('--md-sys-color-on-primary', pal.onPrimary);
  root.setProperty('--md-sys-color-primary-container', pal.primaryContainer);
  root.setProperty('--md-sys-color-on-primary-container', pal.onPrimaryContainer);
  root.setProperty('--md-sys-color-tertiary', pal.tertiary);
  root.setProperty('--md-sys-color-tertiary-container', pal.tertiaryContainer);
}

function openShortcutDialog(shortcutKey) {
  const info = SHORTCUTS[shortcutKey] || SHORTCUTS.WORKOUT;
  document.getElementById('dialog-title').textContent = info.title;
  document.getElementById('dialog-desc').textContent = info.desc;
  document.getElementById('dialog-widget-box').textContent = info.stat;
  document.getElementById('shortcut-dialog').show();
}

function bindChipGroup(containerId, attr, onSelect) {
  const group = document.getElementById(containerId);
  const chips = Array.from(group.querySelectorAll('md-filter-chip'));
  chips.forEach((chip) => {
    chip.addEventListener('click', () => {
      queueMicrotask(() => {
        chips.forEach((c) => { c.selected = c === chip; });
      });
      onSelect(chip.getAttribute(attr));
    });
  });
}

document.addEventListener('DOMContentLoaded', () => {
  bindChipGroup('layout-chips', 'data-layout', (val) => {
    state.layout = val;
    renderWatchface();
  });

  bindChipGroup('shape-chips', 'data-shape', (val) => {
    state.shape = val;
    renderWatchface();
  });

  bindChipGroup('palette-chips', 'data-palette', (val) => {
    state.palette = val;
    applyPaletteTokens(val);
    renderWatchface();
  });

  const aodSwitch = document.getElementById('aod-switch');
  aodSwitch.addEventListener('change', () => {
    state.aod = aodSwitch.selected;
    renderWatchface();
  });

  document.getElementById('watch-crown-btn').addEventListener('click', () => {
    state.aod = !state.aod;
    aodSwitch.selected = state.aod;
    renderWatchface();
  });

  document.querySelectorAll('[data-shortcut]').forEach((el) => {
    el.addEventListener('click', () => openShortcutDialog(el.getAttribute('data-shortcut')));
  });

  document.getElementById('hero-shortcut-demo-btn').addEventListener('click', () => {
    openShortcutDialog('WORKOUT');
  });

  document.getElementById('dialog-action-btn').addEventListener('click', () => {
    document.getElementById('shortcut-dialog').close();
  });

  const tabs = document.getElementById('guide-tabs');
  const panels = Array.from(document.querySelectorAll('.tab-panel'));
  tabs.addEventListener('change', () => {
    const idx = tabs.activeTabIndex;
    panels.forEach((p, i) => p.classList.toggle('active', i === idx));
  });

  const themeBtn = document.getElementById('theme-mode-btn');
  const themeIcon = document.getElementById('theme-mode-icon');
  themeBtn.addEventListener('click', () => {
    const html = document.documentElement;
    const next = html.getAttribute('data-theme') === 'light' ? 'dark' : 'light';
    html.setAttribute('data-theme', next);
    themeIcon.textContent = next === 'light' ? 'dark_mode' : 'light_mode';
  });

  const repoBtn = document.getElementById('github-repo-btn');
  if (repoBtn && window.location.hostname.endsWith('.github.io')) {
    const owner = window.location.hostname.split('.')[0];
    const repo = window.location.pathname.split('/').filter(Boolean)[0];
    if (owner && repo) {
      repoBtn.setAttribute('href', `https://github.com/${owner}/${repo}`);
      repoBtn.setAttribute('target', '_blank');
      repoBtn.setAttribute('rel', 'noopener');
    }
  }

  document.getElementById('copy-gradle-btn').addEventListener('click', () => {
    navigator.clipboard?.writeText('./gradlew assembleDebug');
    const label = document.getElementById('copy-gradle-label');
    if (label) {
      label.textContent = 'Скопировано!';
      setTimeout(() => { label.textContent = './gradlew assembleDebug'; }, 1800);
    }
  });

  renderWatchface();
  setInterval(renderWatchface, 30000);
});
