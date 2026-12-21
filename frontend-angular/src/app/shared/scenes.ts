/**
 * Petites scènes illustrées (SVG) pour la page de connexion.
 * Les personnages sont dessinés avec des formes simples : aucune photo externe.
 */
interface Perso {
  x: number; y: number; s?: number;
  peau: string; cheveux: string; haut: string;
  coiffure: 'court' | 'long' | 'chignon' | 'boucle';
  lunettes?: boolean; veste?: boolean;
}

function personne(p: Perso): string {
  const s = p.s ?? 1;
  const arriere = p.coiffure === 'long'
    ? `<path d="M34 60 Q30 24 60 25 Q90 24 86 60 L91 104 Q76 96 80 66 Q76 44 60 42 Q44 44 40 66 Q44 96 29 104 Z" fill="${p.cheveux}"/>`
    : '';
  const devant = {
    court: `<path d="M35 58 Q33 26 60 27 Q88 27 85 58 Q80 40 60 40 Q42 40 35 58Z" fill="${p.cheveux}"/>`,
    long: `<path d="M36 56 Q36 28 60 28 Q86 28 84 56 Q76 38 58 40 Q44 42 36 56Z" fill="${p.cheveux}"/>`,
    chignon: `<circle cx="60" cy="22" r="11" fill="${p.cheveux}"/><path d="M36 56 Q36 28 60 29 Q85 29 84 56 Q78 40 60 41 Q42 41 36 56Z" fill="${p.cheveux}"/>`,
    boucle: `<g fill="${p.cheveux}"><circle cx="42" cy="40" r="11"/><circle cx="56" cy="31" r="12"/><circle cx="72" cy="33" r="12"/><circle cx="82" cy="45" r="9"/><circle cx="38" cy="52" r="8"/></g>`,
  }[p.coiffure];
  const col = p.veste
    ? `<path d="M48 100 L60 118 L72 100 Z" fill="#fff"/><path d="M60 104 l-4 22 l4 8 l4 -8 z" fill="#8bc34a"/>`
    : `<path d="M50 99 Q60 110 70 99" fill="none" stroke="rgba(255,255,255,.55)" stroke-width="3"/>`;
  const lunettes = p.lunettes
    ? `<g fill="none" stroke="#2a1e6e" stroke-width="2.4"><circle cx="51" cy="60" r="6.5"/><circle cx="69" cy="60" r="6.5"/><line x1="57.5" y1="60" x2="62.5" y2="60"/></g>`
    : `<circle cx="51" cy="60" r="2.6" fill="#2a1e6e"/><circle cx="69" cy="60" r="2.6" fill="#2a1e6e"/>`;
  return `<g transform="translate(${p.x} ${p.y}) scale(${s})">
    ${arriere}
    <path d="M8 150 Q10 102 60 97 Q110 102 112 150 Z" fill="${p.haut}"/>
    ${col}
    <rect x="52" y="78" width="16" height="22" rx="6" fill="${p.peau}"/>
    <ellipse cx="60" cy="58" rx="24" ry="27" fill="${p.peau}"/>
    ${devant}
    ${lunettes}
    <path d="M52 71 Q60 78 68 71" fill="none" stroke="#2a1e6e" stroke-width="2.4" stroke-linecap="round"/>
  </g>`;
}

const fond = (c: string) => `<rect x="0" y="0" width="240" height="170" rx="16" fill="${c}"/>`;

/** Administration : deux personnes devant un ordinateur portable. */
export const SCENE_ADMIN = `<svg viewBox="0 0 240 170" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
  ${fond('#efeafd')}
  <circle cx="200" cy="34" r="18" fill="#fff"/>
  ${personne({ x: 18, y: 26, s: 0.95, peau: '#e9b48f', cheveux: '#4a2c1d', haut: '#5b3fd1', coiffure: 'chignon' })}
  ${personne({ x: 112, y: 14, s: 1.02, peau: '#8d5a3b', cheveux: '#1d1a2b', haut: '#2a1e6e', coiffure: 'court', veste: true })}
  <path d="M62 170 L78 128 H170 L184 170 Z" fill="#c9cde0"/>
  <rect x="82" y="104" width="84" height="26" rx="4" fill="#d9dcea"/>
  <rect x="88" y="109" width="72" height="16" rx="2" fill="#fff"/>
  <rect x="92" y="113" width="26" height="8" rx="2" fill="#8bc34a"/>
</svg>`;

/** Enseignant : un encadrant devant un tableau et un étudiant. */
export const SCENE_ENSEIGNANT = `<svg viewBox="0 0 240 170" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
  ${fond('#eef6e2')}
  <rect x="14" y="16" width="104" height="66" rx="6" fill="#fff" stroke="#2a1e6e" stroke-width="2"/>
  <polyline points="24,68 44,56 62,60 82,40 106,30" fill="none" stroke="#5b3fd1" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
  <circle cx="106" cy="30" r="4" fill="#8bc34a"/>
  ${personne({ x: 110, y: 6, s: 1.06, peau: '#f1c7a5', cheveux: '#6b4a2f', haut: '#2a1e6e', coiffure: 'court', lunettes: true, veste: true })}
  ${personne({ x: 8, y: 66, s: 0.72, peau: '#c68e6a', cheveux: '#1d1a2b', haut: '#8bc34a', coiffure: 'boucle' })}
</svg>`;

/** Étudiants : deux étudiants avec une tablette. */
export const SCENE_ETUDIANT = `<svg viewBox="0 0 240 170" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
  ${fond('#efeafd')}
  ${personne({ x: 14, y: 22, s: 0.98, peau: '#f1c7a5', cheveux: '#2b1d16', haut: '#8bc34a', coiffure: 'long' })}
  ${personne({ x: 112, y: 16, s: 1.0, peau: '#a86f4c', cheveux: '#1d1a2b', haut: '#5b3fd1', coiffure: 'court', lunettes: true })}
  <rect x="88" y="116" width="62" height="42" rx="6" fill="#2a1e6e" transform="rotate(-8 119 137)"/>
  <rect x="94" y="121" width="50" height="32" rx="3" fill="#fff" transform="rotate(-8 119 137)"/>
  <rect x="100" y="128" width="20" height="5" rx="2" fill="#8bc34a" transform="rotate(-8 119 137)"/>
  <rect x="100" y="137" width="34" height="4" rx="2" fill="#c9bff3" transform="rotate(-8 119 137)"/>
</svg>`;

/** Ordinateur portable affichant un aperçu de tableau de bord. */
export const PORTABLE = `<svg viewBox="0 0 420 250" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
  <rect x="40" y="6" width="340" height="214" rx="12" fill="#1d1640"/>
  <rect x="50" y="16" width="320" height="194" rx="4" fill="#f6f5fc"/>
  <rect x="50" y="16" width="64" height="194" fill="#2a1e6e"/>
  <rect x="60" y="28" width="40" height="6" rx="3" fill="#fff" opacity=".9"/>
  ${[48, 62, 76, 90, 104, 118].map((y, i) => `<rect x="60" y="${y}" width="${i === 0 ? 44 : 34}" height="6" rx="3" fill="${i === 0 ? '#8bc34a' : '#fff'}" opacity="${i === 0 ? 1 : 0.35}"/>`).join('')}
  <rect x="124" y="26" width="90" height="8" rx="3" fill="#2a1e6e"/>
  ${[0, 1, 2, 3].map((i) => `<rect x="${124 + i * 60}" y="44" width="52" height="40" rx="6" fill="#fff" stroke="#e4e1f3"/>
    <rect x="${132 + i * 60}" y="52" width="26" height="5" rx="2" fill="#c9bff3"/>
    <text x="${132 + i * 60}" y="76" font-family="Bricolage Grotesque, sans-serif" font-weight="700" font-size="15" fill="#2a1e6e">${['12', '8', '27', '92%'][i]}</text>`).join('')}
  <rect x="124" y="94" width="104" height="104" rx="6" fill="#fff" stroke="#e4e1f3"/>
  <circle cx="176" cy="146" r="30" fill="none" stroke="#e4e1f3" stroke-width="12"/>
  <circle cx="176" cy="146" r="30" fill="none" stroke="#5b3fd1" stroke-width="12" stroke-dasharray="120 189" transform="rotate(-90 176 146)"/>
  <circle cx="176" cy="146" r="30" fill="none" stroke="#8bc34a" stroke-width="12" stroke-dasharray="45 189" stroke-dashoffset="-120" transform="rotate(-90 176 146)"/>
  <rect x="236" y="94" width="124" height="104" rx="6" fill="#fff" stroke="#e4e1f3"/>
  <polyline points="246,180 266,168 286,172 306,150 326,146 350,118" fill="none" stroke="#5b3fd1" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
  <circle cx="350" cy="118" r="4" fill="#8bc34a"/>
  <path d="M0 222 H420 L404 240 Q400 244 392 244 H28 Q20 244 16 240 Z" fill="#cfcbe6"/>
  <rect x="176" y="222" width="68" height="6" rx="3" fill="#b5b0d6"/>
</svg>`;
