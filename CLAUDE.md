# CLAUDE.md

Full spec: `docs/BRIEF.md`. Design values: `design-reference/*.dc.html` (markup is the
spec — exact colours, sizes, spacing, copy, structure). This file condenses the rules that
must hold in every session.

## How to work

- Build **one milestone at a time** (see the table in `docs/BRIEF.md` section 13). At the
  end of each: run the build and tests, list what works, list what's stubbed, **stop and
  wait for sign-off** before starting the next milestone.
- Before writing code for a milestone, post a short plan: files to create, libraries with
  versions, open questions. Check current library versions/docs — do not rely on memory.
- If something in the brief is unclear or wrong in practice, ask — do not silently change
  a decision.
- Commit after each working step with clear messages. Never commit secrets.
- **Commits/PRs in this repo carry no Claude/Anthropic attribution line — hard rule.**

## Core product rule

**A page is data, not a picture.** The AI returns structured `Element` JSON (see Data
model below); the app lays it out and draws it in handwriting. The AI never produces page
images.

## Security and privacy (non-negotiable)

1. AI keys and OAuth tokens live **only** in `SecretStore` on-device (Android Keystore /
   iOS Keychain). Never sent to our backend, never in Firestore, never logged, never in
   crash reports, never synced across devices.
2. Keys shown masked in UI (`sk-or-••••a91f`). "Disconnect" deletes the key from device.
3. Passwords only through Firebase Auth — we never see or store them.
4. AI calls go **device → AI provider directly**. Source content never passes through our
   servers (except the paid plan, when enabled — off by default).
5. Firestore/Storage rules: a user can read/write only their own data
   (`request.auth.uid == userId` on every path). Emulator-test the rules, including that
   another user is denied.
6. **Never log note content, source text, prompts, or AI responses** — not even in debug
   builds or analytics. Log IDs, sizes, durations, error codes only.
7. Collect only name and email. No phone, college, birth date.
8. Firebase App Check on all backend calls.
9. No secrets in the repo. Config/keys from git-ignored local files, with `*.example`
   templates committed.
10. Account deletion removes Firestore data, Storage files, and the Auth user.

## Data model (see brief section 5 for full detail)

```
User, Subject, Page { elements: List<Element>, ruling, source, provenance },
Element { type, x, y, w, rotation, pen, marker?, text?, latex?, diagram?, src?, added, flagged },
Stroke { tool, color, width, points: List<Point(x,y,pressure,t)> }
```

- Coordinates are page units (fixed logical page width) so pages scale identically across
  devices.
- Soft deletes (`deleted = true`) everywhere, for sync.
- Every `Element` must carry `src` (source citation) unless `added = true`. Elements the
  source check can't verify get `flagged = true`.

## Privacy policy — key points (draft, review against India's DPDP Act before launch)

1. Notes stored encrypted on Google Cloud; only the user's account opens them in-app. Team
   access is logged and exceptional only (user-reported issue or legal requirement).
2. AI keys/tokens never leave the device.
3. Generating a page sends source content from device straight to the user's chosen AI
   provider — their terms apply.
4. On-device AI sends nothing anywhere.
5. Users can export all notes or delete their account any time.

## Stack (verify exact versions against current docs before use — see milestone plans for
what's pinned so far)

Kotlin Multiplatform + Compose Multiplatform · Koin (DI) · Compose Multiplatform navigation
· Room (KMP) · kotlinx.serialization · Ktor client · Firebase (Auth/Firestore/Storage/
Functions/App Check/Remote Config/FCM) via GitLive firebase-kotlin-sdk · ML Kit (OCR,
Digital Ink) · platform PDF/stylus APIs behind shared interfaces (`PdfExtractor`,
`StrokeInput`, `SecretStore`, `BackgroundSync`).

**Currently deferred:** iOS target (no Mac available on this dev machine — shared code
stays platform-agnostic so it's additive later) and Firebase (no project created yet;
starts at M3). Dependencies for anything not yet built are added when that milestone
starts, not scaffolded ahead of time.

## Design tokens

Colours, type scale, grid/spacing, shadows, motion timings: see brief section 10 — these
are the literal values already implemented in `design-reference/System-*.dc.html`, use
those files as ground truth if the two ever disagree. No pink, no gradient backgrounds, no
emoji anywhere in the UI.
