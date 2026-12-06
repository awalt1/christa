# christa

**An offline AAC (Augmentative and Alternative Communication) app for Android tablets: large tiles, text-to-speech, and no account, no cloud, no tracking.**

christa helps people who can no longer speak reliably, and who have limited fine motor control, to communicate quickly and with dignity.
The user picks a statement from a shallow grid of large picture-and-text tiles, and the tablet speaks it aloud.
As a rule, a complete sentence is reachable within 2–3 taps (more in rare, special cases).

> **Status: early development.** The concept is settled in the architecture decision records; the app itself is being
> built now and is not usable yet. See [Documentation](#documentation) for the current state.

## Goals

- **Built for limited motor control:** large, configurable tiles (about 6–8 per page), activation tuned against
  tremor and accidental double taps, and explicit page buttons instead of swipe scrolling.
- **Fast to a full sentence:** a flat hierarchy, as a rule 2–3 levels deep. Yes/No, an attention signal (bell) and an
  emergency signal are always within reach.
- **100 % offline:** content, images, settings and speech output stay on the device. No backend, no account, no tracking.
- **Customizable on the device:** an admin mode for caregivers to add and edit tiles directly on the tablet.
  Family members, friends and pets are set up once and appear automatically wherever a sentence needs them.
  YAML export/import (English keys) for backup and editing on a PC.
- **Simple distribution:** install the APK directly (USB/ADB or a local file). The app can optionally check
  GitHub Releases for updates. No app store required.
- **German first:** the user interface and the default vocabulary are in German.

## Target platform

- Android 10 (API 29) and later, optimized for 10" tablets. The reference device is a Lenovo Yoga Smart Tab (YT-X705F).
- Speech output uses Android's built-in text-to-speech engine with an offline German voice.
- Planned tech stack: Kotlin Multiplatform with Compose Multiplatform (Android and Desktop targets, iOS possible later;
  decided in an ADR).

## Documentation

The project documentation is written in German:

- [`CLAUDE.md`](CLAUDE.md): project overview, constraints and open questions
- [`docs/projektbeschreibung.md`](docs/projektbeschreibung.md): the original project description
- [`docs/standardinhalt.md`](docs/standardinhalt.md): structure and vocabulary of the default content (draft)
- [`docs/adr/`](docs/adr/README.md): architecture decision records

## License

Copyright (C) 2026 awalt1

christa is free software, licensed under the [GNU General Public License v3.0](LICENSE).

---

*Keywords: AAC, augmentative and alternative communication, Unterstützte Kommunikation, UK, talker,
communication board, Kommunikationstafel, speech-generating device, text-to-speech, accessibility, assistive technology,
motor impairment, Android, tablet, offline, German.*
