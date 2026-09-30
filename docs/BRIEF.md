# Build brief: AI study notes app (working name: `[AppName]`)

Paste this whole file as your first message in Claude Code, from an empty project folder.
Keep this file in the repo as `docs/BRIEF.md`. The folder `design-reference/` holds the
source markup of each designed screen (`.dc.html`). They need a design-tool runtime to
render, so read them as a spec: exact colours, sizes, spacing, copy and structure.
PNG exports of the same screens sit in `design-reference/png/` when provided.

---

## 0. How to work

- Read this whole brief first. Then create `CLAUDE.md` in the repo root that condenses the
  rules in sections 1, 4, 5 and 12 so every later session follows them.
- Build **one milestone at a time** (section 13). At the end of each milestone: run the
  build and tests, list what works, list what is stubbed, and **stop and wait for me**.
- Before writing code for a milestone, post a short plan: files to create, libraries with
  versions, open questions. Check current library versions and docs; do not rely on memory
  for versions or APIs.
- When something in this brief is unclear or turns out wrong in practice, ask. Do not
  silently change a decision.
- Commit after each working step with clear messages. Never commit secrets.

## 1. What the app is

A study notes app for students. The user gives the AI a source (typed text, PDF, PPT/PPTX,
or photos). The AI turns it into a **note page that looks handwritten on real paper**:
lined or blank pages, coloured pens, marker, doodles, sticky notes. Every part of the page
stays **editable** by the user: tap text to type, drag blocks, draw with a pen, erase.

Core rule: **a page is data, not a picture.** The AI returns structured elements (JSON).
The app lays them out and draws them in handwriting. The AI never produces page images.

## 2. Decisions already made

| Topic | Decision |
|---|---|
| Platforms | Android and iOS together, one codebase |
| Devices | Phones and tablets, with stylus support |
| AI inputs in v1 | Typed/pasted text, PDF (text and scanned), PPT/PPTX, photos |
| AI cost model | Free for users: on-device AI plus the user's own AI account. Our paid plan is built behind a feature flag, off, and ships only after it beats the free setup in a test (section 8.6) |
| Notes privacy | Notes are stored with standard cloud security (TLS + encryption at rest + strict per-user access rules). This is disclosed in the privacy policy |
| Secrets privacy | AI keys, OAuth tokens and credentials are end-to-end private: they never reach our servers |
| App name | Placeholder `[AppName]` everywhere, from one constant so it is easy to swap |

## 3. Tech stack

Verify each choice against current docs before use. Propose an alternative only with a reason.

| Area | Choice |
|---|---|
| Language / UI | Kotlin Multiplatform + Compose Multiplatform (shared UI on Android and iOS) |
| Architecture | Shared `commonMain` for UI, domain, data. Platform code only through `expect/actual` or interfaces |
| DI | Koin |
| Navigation | Compose Multiplatform navigation |
| Local DB | Room (KMP) with SQLite |
| Serialization | kotlinx.serialization |
| Networking | Ktor client |
| Backend | Firebase: Auth, Firestore, Cloud Storage, Cloud Functions (TypeScript), App Check, Remote Config, Cloud Messaging. Use a KMP Firebase wrapper (for example GitLive firebase-kotlin-sdk) or platform SDKs behind interfaces |
| Pen input | Shared Compose pointer input with pressure and stylus detection. Platform-tuned where needed (Android Jetpack Ink, iOS PencilKit) behind a `StrokeInput` interface |
| Handwriting search | ML Kit Digital Ink Recognition (on device) |
| OCR | ML Kit Text Recognition (Android and iOS), or Apple Vision on iOS |
| PDF | Android PdfRenderer / pdfium, iOS PDFKit, behind `PdfExtractor` |
| PPTX / DOCX | Parse the zip + XML ourselves in common code (slide text, speaker notes, images). Old `.ppt`: ask the user to convert |
| On-device AI | Android: Gemini Nano via ML Kit GenAI Prompt API (supported devices). iOS: Apple Foundation Models framework (supported devices) |
| Cloud AI | From the device directly: OpenRouter (OAuth PKCE sign-in, user-owned key) or a pasted Google AI Studio (Gemini) key |
| Secret storage | Android Keystore, iOS Keychain, behind `SecretStore` |
| Background work | Android WorkManager, iOS BGTaskScheduler, behind `BackgroundSync` |
| Tests | kotlin.test, Turbine for flows, Compose UI tests, screenshot tests for the page renderer, Firebase Emulator Suite for rules and functions |
| CI | GitHub Actions: build both platforms, run tests, lint (ktlint or detekt) |

## 4. Security and privacy rules (non-negotiable)

1. **AI keys and OAuth tokens live only in `SecretStore` on the device.** Never sent to our
   backend, never in Firestore, never logged, never in crash reports. Keys are not synced
   across devices: on a new device the user reconnects (one OAuth tap or a paste).
2. Show keys masked in the UI (`sk-or-••••a91f`). "Disconnect" deletes the key from the device.
3. Passwords only through Firebase Auth. We never see or store them.
4. AI calls go **device → AI provider directly**. Source content never passes through our
   servers, except for the paid plan when it is enabled.
5. Firestore and Storage rules: a user can read and write only their own data
   (`request.auth.uid == userId` on every path). Write emulator tests for these rules,
   including tests that another user is denied.
6. **Never log note content, source text, prompts or AI responses**, including in debug
   builds and analytics. Log IDs, sizes, durations and error codes only.
7. Collect only name and email. No phone, college or birth date.
8. Firebase App Check on all backend calls.
9. No secrets in the repo. Firebase config and any server keys come from local files that
   are git-ignored, with `*.example` templates committed.
10. Account deletion removes Firestore data, Storage files and the Auth user (Cloud
    Function), within the period stated in the policy.

## 5. Data model

```kotlin
User      { id, name, email, createdAt, plan: "free" }            // plan is informational in v1
Subject   { id, ownerId, name, colorToken, icon, order, updatedAt, deleted }
Page      { id, ownerId, subjectId, title, ruling: "lined"|"blank",
            elements: List<Element>, schemaVersion, source: SourceMeta?,
            provenance: Provenance?, updatedAt, deleted }
Element   { id, type, x, y, w, rotation, pen, marker?, text?, latex?, diagram?,
            src?: SourceRef, added: Boolean, flagged: Boolean, updatedAt, updatedBy }
Stroke    { id, pageId, tool: "pen"|"marker", color, width,
            points: List<Point(x, y, pressure, t)>, updatedAt, deleted }
SourceMeta{ kind: text|pdf|pptx|image, fileHash, fileName, pageOrSlideCount }
SourceRef { unit: "page"|"slide"|"para"|"image", index, span? }
Provenance{ provider, model, promptVersion, generatedAt }
```

- Element `type`: `heading`, `text`, `bullet`, `formula`, `diagram`, `sticky`, `image`, `checkbox`.
- `pen`: `blue` | `red` | `green` | `charcoal`. `marker`: `yellow` | `sage` (with the text span it covers).
- `diagram`: a small DSL, for example `{kind:"curve", points:[...], labels:[...]}`,
  `{kind:"flow", nodes:[...], edges:[...]}`, `{kind:"axes", ...}`, `{kind:"table", rows:[...]}`.
- Coordinates are in page units (a fixed logical page width, for example 1000 units wide),
  so pages look the same on phone and tablet and scale cleanly.
- Soft deletes (`deleted = true`) so sync can propagate deletions.

Firestore layout: `users/{uid}`, `users/{uid}/subjects/{id}`, `users/{uid}/pages/{id}`,
`users/{uid}/pages/{id}/strokes/{id}` (or a Storage blob when strokes grow large).
One document per page. Never put a shared counter or a whole notebook in one document.

## 6. Offline-first sync and weak networks

- Every change writes to Room first. The UI reads only from Room.
- Changes go into an **outbox** table. `BackgroundSync` drains it when the network is
  available, with exponential backoff (2s, 4s, 8s … capped at about 5 minutes).
- Debounce page writes (about 2 seconds after the last edit) to stay well under
  Firestore's per-document write rate.
- Merge rule: per element and per stroke, last `updatedAt` wins. Never overwrite a whole
  page from the server when only some elements changed.
- Uploads to Storage are resumable.
- Before sending anything to an AI: resize photos to about 1600 px on the long side,
  WebP; extract text from PDF/PPTX on the device and send text, not the file.
- Every AI request carries an idempotency key. Long sources are generated **section by
  section**; finished sections are saved immediately so a dropped connection only retries
  the unfinished section.
- Show a per-page status: Saved on device, Syncing, Synced, Sync failed (tap to retry).

## 7. Input extraction (on device, before any AI call)

| Input | Steps |
|---|---|
| Text | Normalize whitespace, split into sections by headings or blank lines |
| PDF | Extract the text layer per page. If a page has almost no text, render it and run OCR |
| PPTX | Unzip, read slide XML in order: titles, body text, speaker notes, image refs. One section per slide |
| Photos | Fix orientation, resize, run OCR. Send image + OCR text to image-capable providers; OCR text only to text-only providers |

Each extracted unit keeps an index (page, slide, paragraph, image) so the AI can cite it.
Cache extraction results by file hash.

## 8. AI pipeline

### 8.1 Provider interface

```kotlin
interface AiProvider {
  val id: String
  val capabilities: Set<Capability>   // TEXT, IMAGES, LONG_CONTEXT, STRUCTURED_OUTPUT
  suspend fun available(): Boolean
  fun generateSection(req: SectionRequest): Flow<SectionEvent>   // streaming
  suspend fun rewriteElement(req: RewriteRequest): Element       // for "Ask AI" on one block
}
```

Implementations: `OnDeviceAndroidProvider` (Gemini Nano), `OnDeviceIosProvider` (Apple
Foundation Models), `OpenRouterProvider`, `GeminiKeyProvider`, `HostedPaidProvider`
(Remote Config flag, off by default). A `ProviderRouter` picks the provider based on the
user's setting, capabilities and task size (on-device for small edits; the user's cloud
account for full pages), and falls back cleanly with a clear message.

### 8.2 Output format

The model must return JSON matching a strict schema of the Element types in section 5,
**without coordinates**. Validate every response against the schema; on failure, retry
once with the validation error, then show an error. Low temperature (about 0.2).

### 8.3 Layout engine (on device)

Turns the element list into positioned elements: snaps text baselines to the ruled lines
(32 page-units line pitch on lined pages), wraps text to page width, places diagrams and
stickies without overlap, adds small deterministic rotation and baseline jitter seeded by
element ID, so the page looks handwritten but does not jump between renders.

### 8.4 Staying faithful to the source

1. Every element must carry `src` (which page, slide, paragraph or image it came from),
   unless `added = true`.
2. The prompt says: use only the provided source; anything not in the source (examples,
   explanations) must set `added = true`.
3. `added` elements render with a small "AI added" tag in a distinct pen, so the user
   always sees what came from their material.
4. After generation, a **source check** runs: each element with `src` is compared with the
   cited passage (normalized text match first; optionally a cheap second model call).
   Unsupported elements get `flagged = true` and show a small "?" mark.
5. Formulas: parse the LaTeX; if it fails to parse, flag it.
6. Every element has "Show source": tapping opens the cited passage.
7. Each page stores `Provenance` (provider, model, prompt version) and the source file hash.
8. Keep prompts in versioned files (`prompts/page_v1.md`), not scattered strings.

### 8.5 Rate limits and failures

Detect 429 and quota errors from providers. Show "Queued, retrying" with backoff, and offer
"switch to on-device" when available. Never lose already generated sections.

### 8.6 Paid plan gate (build later, flag off)

Build a small evaluation harness: 40 to 50 real sources, generate with the best free setup
and the paid setup, score unsupported-line count, coverage, layout errors, time and
failure rate. The paid plan is enabled only if it beats free by a margin agreed in advance
(for example 30% fewer unsupported lines, and not slower).

## 9. Page rendering (sharp at any zoom)

- Everything is vector: text from fonts, strokes as smoothed paths from points, diagrams as
  shapes, formulas as vector LaTeX. Redraw at the current zoom level; never scale a bitmap.
- Hand-drawn look for boxes, underlines, arrows: slightly wobbly paths (rough.js style),
  deterministic per element.
- Photos: store full resolution, load a small preview first, full image on zoom.
- Lined page: rule lines every 32 units, colour `rgba(58,56,47,0.16)`. Blank: none.
  Switching between them animates the lines' opacity.
- Pinch zoom and pan, 1x to 6x, with the page staying sharp.
- PDF export keeps vectors.

## 10. Design system

Match the screens in `design-reference/` (markup for exact values, PNGs for the look).

### 10.1 Colour tokens

| Token | Hex | Use |
|---|---|---|
| paper0 | `#E6E1D2` | Cards, inputs, note sheet |
| paper1 | `#D8D3C3` | Screen background |
| paper2 | `#C9C3AF` | Tints, code chips |
| paper3 | `#B2AC97` | Hairlines, dashed dividers (not for text) |
| paper4 | `#8E8874` | Decoration only |
| ink2 | `#57533F` | Muted text (5.2:1 on paper1) |
| ink1 | `#3A382F` | Body text (7.9:1 on paper1) |
| ink0 | `#2B2A25` | Borders, shadows, titles (9.6:1 on paper1) |
| sage | `#A9C4A2` | Subject colour |
| blue | `#A7BFD6` | Subject colour |
| butter | `#E6D48E` | Subject colour, sticky notes |
| lavender | `#BDB3D9` | Subject colour |
| teal | `#9FC9C1` | Subject colour |
| amber | `#DDB877` | Subject colour |
| penBlue | `#2E4C86` | Headings on note pages |
| penRed | `#A8392F` | Warnings, exam notes |
| penGreen | `#35704D` | Tips, answers |
| marker | `rgba(230,212,142,0.75)` | Marker behind text |

No pink anywhere. No gradients as backgrounds. No emoji.

### 10.2 Typography

Bundle the fonts (all from Google Fonts, SIL Open Font License):

| Role | Font |
|---|---|
| Display: titles, subject names, buttons | Young Serif |
| Body: UI text, inputs | Newsreader |
| Mono: counts, tags, labels | DM Mono |
| Handwriting: note page content | Caveat |

Caveat has no Greek letters. Find an OFL handwriting font with Greek and math symbol
coverage and use it as the fallback for formulas and Greek text. Report the choice.

Fluid type scale: size interpolates linearly between a 320 dp and a 768 dp window width,
clamped outside that range.

| Step | At 320 | At 768 | Use |
|---|---|---|---|
| s6 | 47.8 | 68.7 | Large display |
| s5 | 39.8 | 54.9 | Note page title (handwriting) |
| s4 | 33.2 | 43.9 | Screen titles |
| s3 | 27.6 | 35.2 | Large headings, formulas |
| s2 | 23.0 | 28.1 | Headings, handwritten body |
| s1 | 19.2 | 22.5 | Section titles |
| s0 | 16.0 | 18.0 | Body, card titles |
| s-1 | 13.3 | 14.4 | Meta, counts |

### 10.3 Grid, spacing, shape, motion

- Columns: 4 below 600 dp, 8 from 600 to 1023 dp, 12 from 1024 dp.
- Margin: fluid 16 → 40 dp. Gutter: fluid 10 → 24 dp (same 320 → 768 interpolation).
- Spacing: sp1 4, sp2 8 fixed; sp3 12→16, sp4 16→24, sp5 24→36, sp6 32→52, sp7 48→80.
- Baseline: 4 dp.
- Subject grid: auto-fill, minimum 148 dp per card, 12 dp row gap.
- Borders: 2 dp ink0. Radius: 10 (small), 12 (icon buttons), 14 (cards, inputs).
- Shadow: hard offset, no blur, ink0. Rest 4,4. Hover 6,6 while moving -2,-2.
  Press: shadow 0 while moving +3,+3. Small elements 2,2.
- Focus ring: 3 dp dashed ink0, 3 dp offset.
- Touch targets at least 44 dp.
- Motion easing `cubic-bezier(.22,.9,.3,1)`. Durations: 140 ms press, 260 ms state changes,
  480 ms entrance. Entrance: rise 14 dp + fade, staggered 70 ms per item.
  Respect the system reduce-motion setting.

## 11. Screens

### Log in
Two tilted sticky notes at top with handwritten sample notes. App name `[AppName]` in
Caveat, penBlue. Headline "Notes that write themselves." Email and password fields with
visible labels, show/hide password, "Forgot?" link, primary "Log in" button (ink0 fill,
paper0 text). "or" divider. Google and Apple sign-in. "Create an account" link. Terms and
Privacy links at the bottom. Also build: Sign up, Forgot password, email verification.

### Home (subjects)
Top bar: settings (left), new subject and search (right), all 44 dp icon buttons.
Headline "Note now. Revise anytime." Quick-note field with add button. "My Subjects" grid
of subject cards: coloured icon tile, note count, subject name. A faint sage circle
decorates the background. Tap a subject → its page list (design this screen in the same
style: page cards with title, date, sync status). Search covers titles, text and
recognised handwriting.

### Create note (build in the same style; no design yet)
From the add button: pick source (Paste text, PDF, PPT/PPTX, Photos, Blank page), pick
subject, Lined or Blank, then Generate. While generating, the page fills in section by
section with a write-in animation. Show which provider is being used.

### Note page (canvas)
Header: back, Lined/Blank toggle, more menu. Line: "Drafted by AI · tap any text to edit".
The paper sheet with the handwritten content. Bottom toolbar: Select/move, Pen, Marker,
Eraser, and an "Ask AI" button. Pen colours: blue, red, green, charcoal. Ask AI on a
selected block: explain, shorten, add example, make a diagram, quiz me. Undo/redo.
"AI added" tags and "?" flags as in section 8.4. Stylus draws, finger pans, when a stylus
is present.

### Settings
Profile card, then groups:
- **Account:** Profile, Email and password, Linked sign-in, Plan.
- **AI provider (new):** connected provider, masked key, Disconnect, Connect OpenRouter,
  Paste Gemini key, "On-device AI only" switch.
- **Notebook:** Default page (Lined/Blank), Theme (Paper/Night), Default pen colour,
  Handwriting style, Text size.
- **AI and study:** AI drafts new pages, AI note style, Revision reminders, Exam dates.
- **Storage and sync:** Sync across devices, Keep notebooks offline, storage used, Export
  notes, Import.
- **Privacy and policies:** How AI uses your notes, Data and permissions, Privacy policy,
  Terms of service, Open-source licences.
- **Help:** Help centre, Send feedback, Rate the app.

Then Log out, and Delete account (red, with a confirm step).

### Connect AI provider notice (first time only)
A sheet explaining: your source goes from your phone straight to the chosen provider,
their terms apply, some free tiers may use prompts to improve their models, keys stay on
this device. Buttons: Continue, Use on-device AI instead.

### Tablet layouts
Use the 8/12-column grid: subjects and page list side by side, note page centred at a
comfortable width with toolbar docked, settings in two panes.

## 12. Privacy policy points (write as in-app screens, plain language)

1. Notes are stored encrypted on Google Cloud servers. Only your account can open them in
   the app. Our team can technically access stored notes but does not, except to fix a
   problem you report or when required by law. Every such access is logged.
2. AI keys and sign-in tokens stay on your device. We never receive them.
3. When you generate a page, your source goes from your device straight to the AI provider
   you chose. Their terms apply. Some free tiers may use prompts to improve their models.
4. On-device AI never sends your content anywhere.
5. You can export all notes or delete your account at any time. Deletion removes your data
   within `[N]` days.

Mark the policy as a draft to be reviewed against India's DPDP Act before public launch.

## 13. Milestones (stop after each one)

| # | Milestone | Done when |
|---|---|---|
| M0 | KMP project, Android + iOS apps run, Koin, CI, lint, test setup, `CLAUDE.md` | Both apps launch a blank screen; CI green |
| M1 | Design system: tokens, fonts, fluid type, grid, buttons, cards, inputs, press motion | A "component gallery" screen matches the design reference on phone and tablet |
| M2 | Static screens with fake data: Log in, Home, Settings | Screens match `design-reference/` |
| M3 | Firebase Auth: email, Google, Apple, verification, reset, sign out | Real login works on both platforms |
| M4 | Room data layer, subjects CRUD, page list | Data survives restarts, works offline |
| M5 | **Page renderer**: hard-coded page JSON → handwritten page, lined/blank, zoom 1–6x sharp | Screenshot tests pass; zoom shows no blur |
| M6 | Editing: tap-to-edit text, move blocks, pen/marker/eraser strokes with pressure, undo/redo | Stylus and finger both work; edits persist |
| M7 | Sync: outbox, background sync, merge rules, status icons, Firestore/Storage rules + tests | Two devices converge; rules tests pass |
| M8 | Input extraction: text, PDF (incl. OCR), PPTX, photos | Unit tests on sample files |
| M9 | AI: provider interface, on-device providers, OpenRouter OAuth, Gemini key, SecretStore, generation, layout engine, source check, Ask AI | A 20-slide deck becomes pages with sources and flags |
| M10 | Settings wired up, provider notice, export PDF, delete account, policy screens, reminders | All settings rows do something real |
| M11 | Hardening: App Check, crash reporting without content, performance on low-end devices, accessibility pass | Checklist in `docs/RELEASE_CHECKLIST.md` complete |
| Later | Paid plan harness (8.6), lecture audio, handwriting font from the user's own writing, quizzes | |

Start now with **M0**: post your plan, then build it.
