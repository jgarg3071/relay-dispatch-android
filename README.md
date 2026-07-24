# Relay Dispatch

Native Android operations app built with Kotlin and Jetpack Compose.

![Relay Dispatch](docs/preview.png)

## Highlights

- Operations dashboard with active-work visibility
- Team availability and assignment reassignment
- Incident creation, tracking, and resolution
- Shift-summary and handoff workflows
- Persistent operational state across related views

## Tech

- Kotlin
- Jetpack Compose
- Material 3
- Android SDK 36
- Minimum Android SDK 26
- Java 17

## Run locally

1. Open the repository in Android Studio.
2. Allow Gradle sync to finish.
3. Run the `app` configuration on an emulator or device.

Command-line build:

```bash
./gradlew :app:assembleDebug
```

More details: [jatingarg.dev/work/relay-dispatch](https://jatingarg.dev/work/relay-dispatch)
