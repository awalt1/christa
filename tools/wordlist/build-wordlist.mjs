// Erzeugt die Häufigkeitsliste für die Wortvorschläge der Tastatur (ADR 0028).
//
// Häufigkeit und Reihenfolge: FrequencyWords 2018 (OpenSubtitles), CC BY-SA 4.0, durchgehend kleingeschrieben.
// Schreibung: Leipzig Corpora Collection (Nachrichten 2023, 1 Mio. Sätze), CC BY. Gezählt werden nur Wörter, die
// nicht am Satzanfang stehen, damit „Das“ am Satzanfang nicht als Schreibweise von „das“ gilt.
//
// Aufruf:  node tools/wordlist/build-wordlist.mjs [--lang de|en] [--max 40000] [--cache <ordner>]
// Ergebnis: shared/src/commonMain/resources/wordlist/<lang>.txt
// Die Rohdaten landen im Cache-Ordner (Standard: Temp), nie im Repository.

import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import readline from 'node:readline';
import { execFileSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const SOURCES = {
  de: { subtitles: 'de', corpus: 'deu_news_2023_1M' },
  en: { subtitles: 'en', corpus: 'eng_news_2023_1M' },
};

/** Eine Schreibweise bleibt, wenn sie mindestens diesen Anteil hat („Essen“ und „essen“). */
const MIN_VARIANT_SHARE = 0.2;
/**
 * Höfliche Anrede: In Nachrichten selten, im Gespräch häufig. Die großgeschriebene Form bekommt diesen Anteil,
 * auch wenn das Korpus sie seltener zeigt.
 */
const FORMAL = {
  de: { sie: 'Sie', ihnen: 'Ihnen', ihr: 'Ihr', ihre: 'Ihre', ihren: 'Ihren', ihrem: 'Ihrem', ihrer: 'Ihrer', ihres: 'Ihres' },
  en: {},
};
const FORMAL_SHARE = 0.3;
/** Einzelne Buchstaben, die Wörter sind; alle anderen sind Bruchstücke („s“ aus „it's“). */
const SINGLE_LETTERS = { de: [], en: ['a', 'i'] };
/**
 * Die Untertitel trennen englische Kurzformen am Apostroph („don“ + „'t“). Die Stämme mit eindeutiger Kurzform werden
 * wieder zusammengesetzt, andere Bruchstücke fallen weg.
 */
const CONTRACTIONS = {
  de: {},
  en: Object.fromEntries(
    ['don', 'didn', 'doesn', 'isn', 'wasn', 'aren', 'weren', 'couldn', 'wouldn', 'shouldn', 'haven', 'hasn', 'hadn', 'ain']
      .map((w) => [w, w + "'t"]),
  ),
};
const FRAGMENTS = { de: [], en: ['ll', 're', 've', 'won'] };
/** Wörter, die im Korpus nur am Satzanfang vorkommen, bleiben kleingeschrieben, wenn sie so oft vorkommen. */
const MIN_INITIAL_ONLY = 3;

const args = Object.fromEntries(
  process.argv.slice(2).reduce((acc, a, i, all) => (a.startsWith('--') ? [...acc, [a.slice(2), all[i + 1]]] : acc), []),
);
const lang = args.lang ?? 'de';
const max = Number(args.max ?? 40000);
const src = SOURCES[lang];
if (!src) throw new Error(`Unbekannte Sprache: ${lang}`);
const cache = args.cache ?? path.join(os.tmpdir(), 'christa-wordlist');
const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const outDir = path.join(root, 'shared', 'src', 'commonMain', 'resources', 'wordlist');

fs.mkdirSync(cache, { recursive: true });

async function download(url, file) {
  if (fs.existsSync(file)) return file;
  console.log(`Lade ${url}`);
  const res = await fetch(url);
  if (!res.ok) throw new Error(`${url}: HTTP ${res.status}`);
  const tmp = file + '.part';
  fs.writeFileSync(tmp, Buffer.from(await res.arrayBuffer()));
  fs.renameSync(tmp, file);
  return file;
}

const subtitlesUrl =
  `https://raw.githubusercontent.com/hermitdave/FrequencyWords/master/content/2018/${src.subtitles}/${src.subtitles}_50k.txt`;
const corpusUrl = `https://downloads.wortschatz-leipzig.de/corpora/${src.corpus}.tar.gz`;

const subtitlesFile = await download(subtitlesUrl, path.join(cache, `${src.subtitles}_50k.txt`));
const tarFile = await download(corpusUrl, path.join(cache, `${src.corpus}.tar.gz`));
const sentencesName = `${src.corpus}/${src.corpus}-sentences.txt`;
const sentencesFile = path.join(cache, sentencesName);
if (!fs.existsSync(sentencesFile)) {
  console.log(`Entpacke ${sentencesName}`);
  // Relative Pfade, damit GNU tar unter Windows „C:“ nicht als entfernten Rechner liest.
  execFileSync('tar', ['-xzf', path.basename(tarFile), sentencesName], { cwd: cache, stdio: 'inherit' });
}

// ---- Schreibweisen aus dem Korpus zählen ----

const WORD = /\p{L}+/gu;
const SENTENCE_BREAK = /[.!?:;"„“”»«‚‘’()\[\]–—]/u;
const noninitial = new Map(); // klein -> Map(Schreibweise -> Anzahl)
const anyCount = new Map(); // klein -> Anzahl (auch am Satzanfang)

const rl = readline.createInterface({ input: fs.createReadStream(sentencesFile, 'utf8'), crlfDelay: Infinity });
let lines = 0;
for await (const line of rl) {
  const tab = line.indexOf('\t');
  const sentence = tab >= 0 ? line.slice(tab + 1) : line;
  let prevEnd = 0;
  let first = true;
  for (const m of sentence.matchAll(WORD)) {
    const w = m[0];
    const key = w.toLowerCase();
    anyCount.set(key, (anyCount.get(key) ?? 0) + 1);
    const initial = first || SENTENCE_BREAK.test(sentence.slice(prevEnd, m.index));
    if (!initial) {
      let v = noninitial.get(key);
      if (!v) noninitial.set(key, (v = new Map()));
      v.set(w, (v.get(w) ?? 0) + 1);
    }
    first = false;
    prevEnd = m.index + w.length;
  }
  if (++lines % 200000 === 0) console.log(`  ${lines} Sätze`);
}

// ---- Mit den Untertitel-Häufigkeiten verbinden ----

const LOWER_WORD = /^\p{Ll}+$/u;
const entries = new Map(); // Schreibweise -> Anzahl
let dropped = 0;
for (const line of fs.readFileSync(subtitlesFile, 'utf8').split(/\r?\n/)) {
  const [word, n] = line.trim().split(' ');
  const count = Number(n);
  if (!word || !count) continue;
  const key = word.toLowerCase();
  if (!LOWER_WORD.test(key) || FRAGMENTS[lang].includes(key)) { dropped++; continue; }
  if (key.length < 2 && !SINGLE_LETTERS[lang].includes(key)) { dropped++; continue; }
  const contraction = CONTRACTIONS[lang][key];
  if (contraction) { add(contraction, count); continue; }
  const variants = noninitial.get(key);
  if (!variants) {
    if ((anyCount.get(key) ?? 0) >= MIN_INITIAL_ONLY) add(key, count);
    else dropped++;
    continue;
  }
  const total = [...variants.values()].reduce((a, b) => a + b, 0);
  // Nur Schreibweisen aus Kleinbuchstaben oder mit großem Anfangsbuchstaben (keine „USA“-Formen für „usa“ usw.).
  const kept = [...variants.entries()]
    .filter(([v, c]) => c / total >= MIN_VARIANT_SHARE && (v === key || v.slice(1) === key.slice(1)))
    .sort((a, b) => b[1] - a[1]);
  if (kept.length === 0) { dropped++; continue; }
  const formal = FORMAL[lang][key];
  if (formal) {
    // Fester Anteil für die Anrede, der Rest nach dem Korpus auf die übrigen Schreibweisen.
    add(formal, Math.round(count * FORMAL_SHARE));
    const rest = kept.filter(([v]) => v !== formal);
    const restTotal = rest.reduce((a, [, c]) => a + c, 0);
    for (const [v, c] of rest) add(v, Math.max(1, Math.round((count * (1 - FORMAL_SHARE) * c) / restTotal)));
    continue;
  }
  const keptTotal = kept.reduce((a, [, c]) => a + c, 0);
  for (const [v, c] of kept) add(v, Math.max(1, Math.round((count * c) / keptTotal)));
}

function add(word, count) {
  entries.set(word, (entries.get(word) ?? 0) + count);
}

const sorted = [...entries.entries()].sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0])).slice(0, max);

const header = [
  `# Häufigkeitsliste für die Wortvorschläge von christa (${lang}), erzeugt mit tools/wordlist/build-wordlist.mjs.`,
  '# Format: Wort<TAB>Anzahl, häufigste zuerst. Lizenz: CC BY-SA 4.0 (siehe LICENSE.txt in diesem Ordner).',
  `# Häufigkeiten: FrequencyWords 2018 (${src.subtitles}_50k), Hermit Dave, aus OpenSubtitles, CC BY-SA 4.0.`,
  `# Schreibung: Leipzig Corpora Collection, ${src.corpus}, CC BY.`,
];
fs.mkdirSync(outDir, { recursive: true });
const outFile = path.join(outDir, `${lang}.txt`);
fs.writeFileSync(outFile, header.join('\n') + '\n' + sorted.map(([w, c]) => `${w}\t${c}`).join('\n') + '\n', 'utf8');
console.log(`${sorted.length} Wörter nach ${path.relative(root, outFile)} (verworfen: ${dropped})`);
