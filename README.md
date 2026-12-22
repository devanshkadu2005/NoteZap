# NoteZap

An Android app for study notes that look handwritten on real paper. Work in progress.

https://github.com/user-attachments/assets/fb818438-54ef-4acd-8e5a-5cff066d830a

![Log in, subjects and a sample note page](docs/screens.png)

## What it does

You sign in, sort your notes into subjects, and create lined or blank pages that are saved on your phone.
A page is stored as data and drawn as handwriting, so it stays sharp when you zoom in.
Typing on a page, drawing, sync and AI-written notes are planned but not built yet. The note in the video and screenshot is a built-in sample, and the login is made up.

## How it works

```mermaid
flowchart TD
    UI[Compose screens] --> Auth[AuthRepository]
    Auth --> Firebase[Firebase Auth]
    UI --> Repo[SubjectRepository and PageRepository]
    Repo --> DB[(Room database on the phone)]
    Repo -->|page elements| Layout[LayoutEngine]
    Layout -->|positions| Canvas[PageCanvas]
```

1. Firebase checks the sign-in. New email accounts must verify their email before they reach the home screen.
2. Subjects and pages go into a Room database on the phone, marked with the user's ID.
3. A page is a list of elements such as a heading, a bullet, a formula or a sticky note, saved as JSON.
4. `LayoutEngine` gives each element a place, lines it up with the ruled lines and tilts it slightly. The tilt comes from the element's ID, so a page looks the same every time.
5. `PageCanvas` draws the result with text and shapes instead of an image.

## Tech stack

| Tool | Why |
|---|---|
| Kotlin Multiplatform | Most of the code is shared, so an iPhone version can be added later. Only Android exists today |
| Compose Multiplatform | One set of screens for both platforms, and a canvas for drawing the pages |
| Room | Notes stay on the phone and open without a network |
| Firebase Auth | Handles passwords, verification emails and Google sign-in |
| Koin | Passes the database and sign-in code to the screens, so tests can swap in fakes |
| ktlint and GitHub Actions | Check the code style, tests and build on every push to `main` and every pull request |

## Run it locally

You need JDK 17 or newer (tested with 21) and the Android SDK with platform 37. Set `ANDROID_HOME` to the SDK folder, or open the project in Android Studio.

```bash
git clone https://github.com/devanshkadu2005/NoteZap.git
cd NoteZap
cp androidApp/google-services.json.example androidApp/google-services.json
./gradlew :shared:allTests
./gradlew :androidApp:assembleDebug
```

The app file is then in `androidApp/build/outputs/apk/debug`.

The example Firebase file is enough to build, but not to sign in. For that, create a Firebase project with an Android app named `com.notezap.app`, turn on email and Google sign-in, and replace `androidApp/google-services.json` with the file Firebase gives you. Google sign-in also needs your debug key's SHA-1 in the Firebase settings.

## My role

This is a solo project.

## Credits

Fonts: Caveat, DM Mono, Newsreader, Playpen Sans and Young Serif, all under the SIL Open Font License. Code under the [MIT license](LICENSE).
