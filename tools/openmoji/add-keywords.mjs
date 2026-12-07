// Copyright (C) 2026 awalt1
// SPDX-License-Identifier: GPL-3.0-or-later
//
// Hängt an index.tsv eine weitere Spalte mit Suchbegriffen in einer anderen Sprache an (ADR 0025),
// z. B. die englischen CLDR-Annotationen als sechste Spalte. Gibt es schon so viele Spalten,
// wird die letzte ersetzt, damit das Skript mehrfach laufen kann.
//
// Aufruf:
//   node add-keywords.mjs <index.tsv> <cldr annotations.json> <cldr annotations-derived.json> <Spaltennummer, ab 1>

import { readFileSync, writeFileSync } from "node:fs";

const [indexPath, annotationsPath, derivedPath, columnArg] = process.argv.slice(2);
const column = Number(columnArg);
if (!column || column < 6) {
  console.error("Aufruf: node add-keywords.mjs <index.tsv> <annotations.json> <annotations-derived.json> <Spaltennummer ab 6>");
  process.exit(1);
}

const readJson = (p) => JSON.parse(readFileSync(p, "utf8"));
const annotations = {
  ...readJson(derivedPath).annotationsDerived.annotations,
  ...readJson(annotationsPath).annotations.annotations,
};

// Gleiche Regeln wie build-index.mjs: keine Tabulatoren, Zeilenumbrüche oder " | " in einem Feld.
const clean = (s) => String(s ?? "").replace(/[\t\r\n]+/g, " ").replace(/\|/g, "/").trim();

function keywords(emoji) {
  const a = annotations[emoji] ?? annotations[emoji.replace(/️/g, "")];
  if (!a) return "";
  const terms = [...(a.tts ?? []), ...(a.default ?? [])].map(clean).filter((t) => t.length > 0);
  return [...new Set(terms)].join(" | ");
}

let missing = 0;
const lines = readFileSync(indexPath, "utf8").split("\n").filter((l) => l.length > 0).map((line) => {
  const f = line.split("\t");
  while (f.length < column - 1) f.push("");
  const k = keywords(f[0]);
  if (k === "") missing++;
  f[column - 1] = k;
  return f.slice(0, column).join("\t");
});

writeFileSync(indexPath, lines.join("\n") + "\n", "utf8");
console.log(`${lines.length} Zeilen, Spalte ${column} geschrieben, ${missing} ohne Suchbegriffe.`);
