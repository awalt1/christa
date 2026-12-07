// Copyright (C) 2026 awalt1
// SPDX-License-Identifier: GPL-3.0-or-later
//
// Prüft, ob es für jedes Emoji in einer content.yaml (Felder "emoji:") eine OpenMoji-Grafik gibt.
// Gesucht wird wie in der App: zuerst der Hexcode ohne FE0F, dann mit FE0F.
// Jeder Codepunkt hat mindestens vier Stellen (OpenMoji schreibt z. B. 0031-FE0F-20E3 für die Taste 1).
//
// Aufruf:
//   node check-content.mjs <content.yaml> <openmoji-Ordner>

import { existsSync, readFileSync } from "node:fs";
import { join } from "node:path";

const [contentPath, openmojiDir] = process.argv.slice(2);
if (!openmojiDir) {
  console.error("Aufruf: node check-content.mjs <content.yaml> <openmoji-Ordner>");
  process.exit(1);
}

const hex = (s) => [...s].map((c) => c.codePointAt(0).toString(16).toUpperCase().padStart(4, "0")).join("-");
const segmenter = new Intl.Segmenter("de", { granularity: "grapheme" });

const emojis = new Set();
for (const line of readFileSync(contentPath, "utf8").split(/\r?\n/)) {
  const m = line.match(/^\s*-?\s*emoji:\s*["']?(.*?)["']?\s*$/);
  if (!m) continue;
  for (const { segment } of segmenter.segment(m[1])) {
    if (segment.trim()) emojis.add(segment);
  }
}

const missing = [];
for (const e of emojis) {
  const withFe0f = hex(e);
  const withoutFe0f = hex(e.replace(/️/g, ""));
  const found = [withoutFe0f, withFe0f].some((h) => existsSync(join(openmojiDir, h + ".png")));
  if (!found) missing.push(`${e} (${withFe0f})`);
}

console.log(`${emojis.size} verschiedene Emojis geprüft, ${missing.length} ohne Grafik.`);
for (const m of missing) console.log("  fehlt: " + m);
process.exit(missing.length ? 2 : 0);
