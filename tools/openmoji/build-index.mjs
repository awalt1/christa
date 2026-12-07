// Copyright (C) 2026 awalt1
// SPDX-License-Identifier: GPL-3.0-or-later
//
// Erzeugt aus openmoji.json und den deutschen CLDR-Annotationen
//  - index.tsv:     eine Zeile je Emoji: Emoji, Hexcode, Gruppe, Untergruppe, deutsche Suchbegriffe
//  - hexcodes.txt:  die Liste der Hexcodes, die ResizeOpenMoji.java verkleinern soll
//
// Aufgenommen werden nur Emojis aus dem Unicode-Standard. Weggelassen werden die OpenMoji-Zusatzmotive
// (Gruppen "extras-openmoji" und "extras-unicode") und alles mit Codepunkten im Privatbereich (E000–F8FF).
//
// Aufruf:
//   node build-index.mjs <openmoji.json> <cldr annotations.json> <cldr annotations-derived.json> <Zielordner> <hexcodes.txt>

import { readFileSync, writeFileSync } from "node:fs";
import { join } from "node:path";

const [openmojiPath, annotationsPath, derivedPath, outDir, hexcodesPath] = process.argv.slice(2);
if (!hexcodesPath) {
  console.error("Aufruf: node build-index.mjs <openmoji.json> <annotations.json> <annotations-derived.json> <Zielordner> <hexcodes.txt>");
  process.exit(1);
}

const readJson = (p) => JSON.parse(readFileSync(p, "utf8"));

const openmoji = readJson(openmojiPath);
// CLDR: Schlüssel ist das Emoji als Text, Werte "default" (Stichwörter) und "tts" (Name).
const annotations = {
  ...readJson(derivedPath).annotationsDerived.annotations,
  ...readJson(annotationsPath).annotations.annotations,
};

const isPrivateUse = (hexcode) =>
  hexcode.split("-").some((h) => {
    const c = parseInt(h, 16);
    return c >= 0xe000 && c <= 0xf8ff;
  });

const isUnicodeEmoji = (e) => !e.group.startsWith("extras-") && !isPrivateUse(e.hexcode);

// Tabulatoren, Zeilenumbrüche und das Trennzeichen " | " dürfen in einem Feld nicht vorkommen.
const clean = (s) => String(s ?? "").replace(/[\t\r\n]+/g, " ").replace(/\|/g, "/").trim();

function keywords(emoji) {
  const a = annotations[emoji] ?? annotations[emoji.replace(/️/g, "")];
  if (!a) return "";
  const terms = [...(a.tts ?? []), ...(a.default ?? [])].map(clean).filter((t) => t.length > 0);
  // Doppelte Begriffe entfernen, Reihenfolge behalten (tts-Name zuerst).
  return [...new Set(terms)].join(" | ");
}

const selected = openmoji.filter(isUnicodeEmoji);
const lines = selected.map((e) =>
  [clean(e.emoji), e.hexcode, clean(e.group), clean(e.subgroups), keywords(e.emoji)].join("\t"),
);

writeFileSync(join(outDir, "index.tsv"), lines.join("\n") + "\n", "utf8");
writeFileSync(hexcodesPath, selected.map((e) => e.hexcode).join("\n") + "\n", "utf8");

const missing = selected.filter((e) => keywords(e.emoji) === "").length;
console.log(`${selected.length} Emojis aufgenommen, ${openmoji.length - selected.length} Zusatzmotive weggelassen, ${missing} ohne deutsche Suchbegriffe.`);
