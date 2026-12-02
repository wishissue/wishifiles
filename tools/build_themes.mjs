// Builds assets/themes.bin: every Material 3 colour role for every palette, in Dark / Light / Dusk / AMOLED.
// The default palette is the Wishy Apps website (see wishy() below), followed by the Expressive Kit (see expressive()). The 14 palettes that Orion Store ships are copied value for value from its Palettes.kt (GPL-3.0);
// the rest are generated from their seed with material-color-utilities (baseline Material 3 tonal spot, soft containers).
//   npm i @material/material-color-utilities@0.4.0      (in a scratch dir)
//   npx esbuild <scratch>/node_modules/@material/material-color-utilities/index.js --bundle --format=esm --platform=node --outfile=mcu.mjs
//   node tools/build_themes.mjs mcu.mjs <Orion-Store checkout>
import { readFileSync, writeFileSync } from 'node:fs';
import { pathToFileURL } from 'node:url';
const [lib, orion] = process.argv.slice(2);
const { Hct, DynamicScheme, Variant, TonalPalette, argbFromHex } = await import(pathToFileURL(lib).href);

// ORDER MUST MATCH the role constants in Theme.java
const ROLES = ['primary','onPrimary','primaryContainer','onPrimaryContainer','secondary','onSecondary','secondaryContainer','onSecondaryContainer',
  'tertiary','onTertiary','tertiaryContainer','onTertiaryContainer','error','onError','errorContainer','onErrorContainer',
  'surface','onSurface','surfaceVariant','onSurfaceVariant','surfaceDim','surfaceBright','surfaceContainerLowest','surfaceContainerLow',
  'surfaceContainer','surfaceContainerHigh','surfaceContainerHighest','outline','outlineVariant','inverseSurface','inverseOnSurface','inversePrimary'];

const kt = readFileSync(`${orion}/app/src/main/java/com/orion/store/ui/Palettes.kt`, 'utf8');
const colours = s => Object.fromEntries([...s.matchAll(/(\w+) = (Color\(0x([0-9A-Fa-f]{8})\)|Color\.Black)/g)].map(m => [m[1], m[3] ? parseInt(m[3], 16) >>> 0 : 0xff000000]));
const block = (from, to) => { const a = kt.indexOf(from); const b = kt.indexOf(to, a + from.length); return kt.slice(a, b < 0 ? undefined : b); };
function fromOrion(label) {
  if (!kt.includes(`private val ${label}Light =`)) return null;
  const light = colours(block(`private val ${label}Light =`, 'private val '));
  const dark = colours(block(`private val ${label}Dark =`, 'private val '));
  const rest = block(`private val ${label} = Palette(`, '\nprivate val ');
  const copies = rest.split(`${label}Dark.copy(`).slice(1);
  if (copies.length !== 2) throw new Error('unexpected palette layout: ' + label);
  return [dark, light, { ...dark, ...colours(copies[0]) }, { ...dark, ...colours(copies[1]) }];
}

function generate(seed) {
  const src = Hct.fromInt(argbFromHex(seed));
  const pc = Math.max(6, Math.min(64, src.chroma)), tc = Math.max(6, Math.min(48, pc * 0.8));
  const tp = (c, h = src.hue) => TonalPalette.fromHueAndChroma(h, c);
  const mk = isDark => {
    const s = new DynamicScheme({ sourceColorHct: src, variant: Variant.TONAL_SPOT, contrastLevel: 0, isDark, specVersion: '2021', platform: 'phone',
      primaryPalette: tp(pc), secondaryPalette: tp(Math.min(20, pc)), neutralPalette: tp(Math.min(5, pc)), neutralVariantPalette: tp(Math.min(10, pc)),
      tertiaryPalette: tp(tc, (src.hue + 60) % 360) });
    return Object.fromEntries(ROLES.map(r => [r, s[r] >>> 0]));
  };
  const dark = mk(true), light = mk(false);
  const d = tp(Math.min(14, pc)), nv = tp(Math.min(18, pc)), n = tp(Math.min(5, pc)), t = (p, x) => p.tone(x) >>> 0, k = 0xff000000;
  const dusk = { ...dark, surface: t(d, 12), surfaceDim: t(d, 12), surfaceBright: t(d, 32), surfaceContainerLowest: t(d, 8), surfaceContainerLow: t(d, 15),
    surfaceContainer: t(d, 18), surfaceContainerHigh: t(d, 22), surfaceContainerHighest: t(d, 26), surfaceVariant: t(d, 26), onSurfaceVariant: t(nv, 76), outlineVariant: t(nv, 34) };
  const oled = { ...dark, surface: k, surfaceDim: k, surfaceContainerLowest: k, surfaceContainerLow: t(n, 4), surfaceContainer: t(n, 7),
    surfaceContainerHigh: t(n, 10), surfaceContainerHighest: t(n, 14), surfaceVariant: t(n, 14), surfaceBright: t(n, 20) };
  return [dark, light, dusk, oled];
}

// The "Expressive Kit" colour tokens by Dinoy Raj (MIT), value for value from tokens/tokens.json in
// github.com/dinoy-raj/material-3-expressive-skill. The kit has Light and Dark; surfaceVariant, surfaceDim, surfaceBright,
// Dusk (a lifted dark) and AMOLED (black pages) are this app's additions in the same warm hue.
function expressive() {
  const set = s => Object.fromEntries(s.trim().split(/\s+/).map((v, i) => [ROLES[i], (0xff000000 | parseInt(v, 16)) >>> 0]));
  //            primary / secondary / tertiary / error, each: colour, on, container, onContainer
  const light = set(`a8330f ffffff ffdbcf 3b0900  2c6765 ffffff bdeeea 00201f  7a4e8f ffffff f3daff 2f0a44  ba1a1a ffffff ffdad6 410002
    fbf6ee 1f1a16 e4dacd 54463d  ded4c8 fbf6ee  ffffff f6efe6 f1e9df ebe2d6 e4dacd  85736a d9c7bc 362f2b fbeee8 ffb59c`);
  const dark = set(`ffb59c 5c1900 7c2a0e ffdbcf  97d1ce 003735 1d4e4c bdeeea  e3b6fb 46205a 5b3a6c f3daff  ffb4ab 690005 93000a ffdad6
    1a1210 f0e1d9 3d312c d8c3b8  1a1210 453833  140d0b 221815 271d19 322723 3d312c  a28e85 54453e f0e1d9 362f2b a8330f`);
  const over = (surf, variant, outlineVariant) => ({ ...dark, ...Object.fromEntries(['surface', 'surfaceDim', 'surfaceBright', 'surfaceContainerLowest',
    'surfaceContainerLow', 'surfaceContainer', 'surfaceContainerHigh', 'surfaceContainerHighest']
    .map((r, i) => [r, (0xff000000 | parseInt(surf[i], 16)) >>> 0])), surfaceVariant: (0xff000000 | variant) >>> 0, outlineVariant: (0xff000000 | outlineVariant) >>> 0 });
  const dusk = over(['271d19', '271d19', '51433d', '221815', '2d221e', '322723', '3d312c', '483a35'], 0x483a35, 0x5f4f47);
  const oled = over(['000000', '000000', '3d312c', '000000', '120c0a', '1a1210', '221815', '2c211d'], 0x2c211d, 0x54453e);
  return [dark, light, dusk, oled];
}

// The default palette: the website's own tokens, value for value from style.css in github.com/wishissue/wishy-apps (:root and its
// dark theme: --bg, --s1..--s4, --pri*, --sec*, --ter*, --on, --on-v, --ol, --er, --ink, --on-ink). The site has Light and Dark and no
// container roles for errors, so errorContainer is the Material 3 baseline; surfaceContainerLowest, Dusk (a lifted dark), AMOLED
// (black pages) and the light outlineVariant (the site's --line, 12% ink on the page) are this app's additions.
function wishy() {
  const set = s => Object.fromEntries(s.trim().split(/\s+/).map((v, i) => [ROLES[i], (0xff000000 | parseInt(v, 16)) >>> 0]));
  //            primary / secondary / tertiary / error, each: colour, on, container, onContainer
  const light = set(`4a6b8f ffffff dfe9f3 17334d  2c6765 ffffff bdeeea 00201f  7a4e8f ffffff f3daff 2e0a42  ba1a1a ffffff ffdad6 410002
    f6f8fa 1f1a16 d7e0ea 5c6672  d7e0ea f6f8fa  ffffff f3f6fa eaf0f6 e1e8f0 d7e0ea  7f8a96 dcdddf 1f1a16 f2f5f8 97b9da`);
  const dark = set(`97b9da 0e2436 20364c c8dcee  97d1ce 003736 1d4e4c bdeeea  e3b6fb 44235a 5b3a6c f3daff  ffb4ab 690005 93000a ffdad6
    141110 eef1f5 3a434f a3adb9  141110 3a434f  0f0d0c 1b1e22 232830 2f3640 3a434f  8a96a3 3a434f eef1f5 141110 4a6b8f`);
  const over = (surf, variant, outlineVariant, onVariant) => ({ ...dark, ...Object.fromEntries(['surface', 'surfaceDim', 'surfaceBright', 'surfaceContainerLowest',
    'surfaceContainerLow', 'surfaceContainer', 'surfaceContainerHigh', 'surfaceContainerHighest']
    .map((r, i) => [r, (0xff000000 | parseInt(surf[i], 16)) >>> 0])), surfaceVariant: (0xff000000 | variant) >>> 0, outlineVariant: (0xff000000 | outlineVariant) >>> 0,
    onSurfaceVariant: (0xff000000 | onVariant) >>> 0 });
  const dusk = over(['1b1e22', '1b1e22', '444e5b', '16191d', '21262d', '262c35', '313945', '3a434f'], 0x3a434f, 0x47525f, 0xb4bec9);
  const oled = over(['000000', '000000', '2f3640', '000000', '0f1114', '171a1f', '1f242b', '2a3038'], 0x2a3038, 0x3a434f, 0xa3adb9);
  return [dark, light, dusk, oled];
}

// id, label, seed. The default sits at index 0. The app remembers the chosen palette by id (Theme.savedPalette).
const LIST = `wishyapps:Wishy Apps:4a6b8f expressive:Expressive:a8330f orion:Orion:6366f1 ocean:Ocean:0ea5e9 forest:Forest:16a34a sunset:Sunset:f97316 rose:Rose:ec4899 mono:Mono:64748b grape:Grape:8b5cf6 mint:Mint:10b981 ember:Ember:ef4444 amber:Amber:f59e0b cyber:Cyber:06b6d4 midnight:Midnight:3b82f6 lime:Lime:84cc16 cocoa:Cocoa:92400e sky:Sky:38bdf8 azure:Azure:2563eb indigo:Indigo:4f46e5 violet:Violet:7c3aed orchid:Orchid:c026d3 magenta:Magenta:db2777 crimson:Crimson:dc2626 coral:Coral:fb7185 peach:Peach:fdba74 tangerine:Tangerine:ea580c gold:Gold:eab308 banana:Banana:facc15 olive:Olive:65a30d jade:Jade:059669 emerald:Emerald:22c55e teal:Teal:0d9488 aqua:Aqua:22d3ee glacier:Glacier:7dd3fc arctic:Arctic:67e8f9 lavender:Lavender:a78bfa lilac:Lilac:d8b4fe bubblegum:Bubblegum:f9a8d4 blush:Blush:fda4af sand:Sand:d6bc8e clay:Clay:b45309 espresso:Espresso:78350f slate:Slate:475569 graphite:Graphite:374151 steel:Steel:94a3b8 neon:Neon:10f5a0 wishy:WishIssue Blue:1560d4`;
const items = [...LIST.matchAll(/(\w+):([A-Za-z ]+?):([0-9a-f]{6})/g)].map(m => ({ id: m[1], label: m[2], seed: m[3] }));

const out = [];
const u16 = v => out.push((v >> 8) & 255, v & 255);
const i32 = v => out.push((v >>> 24) & 255, (v >>> 16) & 255, (v >>> 8) & 255, v & 255);
const str = s => { const b = Buffer.from(s); out.push(b.length, ...b); };
let copied = 0;
u16(items.length);
for (const it of items) {
  const own = { wishyapps: wishy, expressive }[it.id];
  let modes = own ? own() : fromOrion(it.label);
  if (!modes) modes = generate('#' + it.seed); else if (!own) copied++;
  str(it.id); str(it.label); i32(argbFromHex('#' + it.seed));
  for (const m of modes) for (const r of ROLES) { if (m[r] === undefined) throw new Error(`${it.id}: missing ${r}`); i32(m[r]); }
}
writeFileSync(new URL('../assets/themes.bin', import.meta.url), Buffer.from(out));
console.log(`${items.length} palettes (${copied} copied from Orion), ${ROLES.length} roles, ${out.length} bytes`);
