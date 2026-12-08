# christa

**An offline AAC (Augmentative and Alternative Communication) app for Android tablets: large tiles, text-to-speech, and no account, no cloud, no tracking.**

christa helps people who can no longer speak reliably, and who have limited fine motor control, to communicate quickly and with dignity.
The user picks a statement from a shallow grid of large picture-and-text tiles, and the tablet speaks it aloud.
As a rule, a complete sentence is reachable within 2–3 taps (more in rare, special cases).

> **Status: early testing.** The first release (`v0.1.0`) is available and is now being tested on the target device.
> Expect changes. See [Documentation](#documentation) for the current state.

## Screenshots

<p>
  <img src="docs/screenshots/home.png" alt="Home page with eight topic tiles and the side panel (Home, History, Bell, Emergency, Yes, No)" width="49%">
  <img src="docs/screenshots/conversation.png" alt="Conversation topic with sub-tiles and the page bar showing a preview of the next row" width="49%">
</p>
<p>
  <img src="docs/screenshots/sentence.png" alt="Building a sentence: 'Please give me …' with object tiles and the upper page bar showing the previous row" width="49%">
  <img src="docs/screenshots/options-people.png" alt="Options: managing people and animals used in sentences" width="49%">
</p>

## Goals

- **Built for limited motor control:** large, configurable tiles (about 6–8 per page), activation tuned against
  tremor and accidental double taps, and explicit page buttons instead of swipe scrolling.
- **Fast to a full sentence:** a flat hierarchy, as a rule 2–3 levels deep. Yes/No, an attention signal (bell) and an
  emergency signal are always within reach.
- **Rich default vocabulary:** about 5,000 tiles in eleven topics, about 4,500 of them complete statements, in German
  and English. Own changes survive when an improved default content is loaded later.
- **100 % offline:** content, images, settings and speech output stay on the device. No backend, no account, no tracking.
- **Customizable on the device:** an admin mode for caregivers to add and edit tiles directly on the tablet.
  Family members, friends and pets are set up once and appear automatically wherever a sentence needs them.
  ZIP export/import (YAML with English keys, plus images) for backup and editing on a PC
  ([guide, German](docs/inhalt-pflegen.md)).
- **Simple distribution:** install the APK directly from GitHub Releases. The app can check GitHub Releases for
  updates on request. No app store required.
- **German and English:** the language is chosen on first start (and can be changed in the options). It covers the
  user interface, the fixed sentences and the speech output. The default vocabulary is maintained in German and
  comes with an English translation.

## Target platform

- Android 10 (API 29) and later, optimized for 10" tablets. The reference device is a Lenovo Yoga Smart Tab (YT-X705F).
- Speech output uses Android's built-in text-to-speech engine with an offline voice for the chosen language
  (German or English).
- Tech stack: Kotlin Multiplatform with Compose Multiplatform (Android and Desktop targets, iOS possible later;
  decided in an ADR).

## Installation

christa is not in an app store. It is installed directly from an APK file.

1. On the tablet, open [github.com/awalt1/christa/releases](https://github.com/awalt1/christa/releases) in the browser.
2. Under **Assets** of the latest release, tap `christa-X.Y.Z.apk` to download it.
   (Alternatively, download it on a PC and copy it to the tablet's `Download` folder via USB cable.)
3. Open the downloaded file. On the first install, Android asks whether the browser (or file manager) may
   **install unknown apps**: allow it, go back and tap **Install**.
4. Start christa and choose the language. The app comes with a generic default vocabulary and works fully offline.
5. Make sure an offline voice for the chosen language is installed (Android settings, *Text-to-speech output*;
   the exact path depends on the device).

**Options (admin mode):** press and hold the gear icon for about 3 seconds. There you can adjust the tile size and
touch settings, set up people and pets, edit tiles, and import or export the content.

**Updates:** in the options, open *About* > *Check for updates* (needs Wi-Fi briefly). The app downloads the new APK
and hands it to Android's install dialog; content and settings are kept. On the first update, Android asks once
whether christa may install apps: allow it. Exporting the content beforehand is still a good idea.

**Editing content on a PC:** export the content as a ZIP package, edit `content.yaml` and the images, and import the
package again. Step-by-step guide and format reference (German): [`docs/inhalt-pflegen.md`](docs/inhalt-pflegen.md).

## Documentation

The project documentation is written in German:

- [`CLAUDE.md`](CLAUDE.md): project overview, constraints and open questions
- [`docs/projektbeschreibung.md`](docs/projektbeschreibung.md): the original project description
- [`docs/inhalt-pflegen.md`](docs/inhalt-pflegen.md): editing content on a PC (export, YAML format, import)
- [`docs/standardinhalt.md`](docs/standardinhalt.md): structure and vocabulary of the default content
- [`docs/adr/`](docs/adr/README.md): architecture decision records

## License

Copyright (C) 2026 awalt1

christa is free software, licensed under the [GNU General Public License v3.0](LICENSE).

## Third-party assets

- **Emoji graphics:** [OpenMoji](https://openmoji.org) 17.0.0, the open-source emoji and icon project,
  licensed under [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
  The graphics were resized to 160 × 160 px; only emojis from the Unicode standard are included.
  See [`shared/src/commonMain/resources/openmoji/LICENSE.txt`](shared/src/commonMain/resources/openmoji/LICENSE.txt).
- **German and English emoji search terms:** [Unicode CLDR](https://cldr.unicode.org) annotations (CLDR 49),
  licensed under the [Unicode License v3](https://www.unicode.org/license.txt).
  See [`shared/src/commonMain/resources/openmoji/CLDR-LICENSE.txt`](shared/src/commonMain/resources/openmoji/CLDR-LICENSE.txt).

- **Word frequency lists for keyboard suggestions:** derived from
  [FrequencyWords](https://github.com/hermitdave/FrequencyWords) by Hermit Dave (2018 lists, based on OpenSubtitles,
  CC BY-SA 4.0) and the [Leipzig Corpora Collection](https://wortschatz.uni-leipzig.de/en/download)
  (news 2023 corpora, CC BY; Goldhahn, Eckart & Quasthoff, LREC 2012), licensed under
  [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
  See [`shared/src/commonMain/resources/wordlist/LICENSE.txt`](shared/src/commonMain/resources/wordlist/LICENSE.txt).

The scripts used to generate these resources are in [`tools/openmoji/`](tools/openmoji/README.md) and
[`tools/wordlist/`](tools/wordlist/README.md).

---

*Keywords: AAC, augmentative and alternative communication, Unterstützte Kommunikation, UK, talker,
communication board, Kommunikationstafel, speech-generating device, text-to-speech, accessibility, assistive technology,
motor impairment, Android, tablet, offline, German, English.*
