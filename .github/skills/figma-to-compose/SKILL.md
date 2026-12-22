---
name: figma-to-compose
description: Implement or update a Jetpack Compose screen in this repository from saved Figma node JSON and the Android reference map. Use for Compose implementation requests backed by a Figma frame or implementation plan.
---

# Figma to Compose

## Prepare the implementation plan

Run from the repository root. For `NotificationScreen`, the frame ID is `1:59` and the saved REST response is `figma-nodes.json`. Use a different local export or frame ID when the developer supplies one. A saved response at `artifacts/figma-nodes.fallback.json` also works. If no usable export is available, ask for one. Keep this workflow offline with respect to Figma.

```bash
python3 .github/scripts/normalize-figma-nodes.py figma-nodes.json \
  --node-id 1:59 \
  --reference-map .github/figma/android-reference.json \
  --output artifacts/notification-screen.implementation-plan.json
```

Read `screen` and `warnings` in the generated plan. Use `layoutHint` as a starting point for the Compose layout. Use mapped token names for visual properties and `componentCall` for reusable composables. Consult the saved tree when a warning or a missing detail needs inspection.

## Implement the screen

- For the first generation trial, work in a scratch copy of the current checkout so the hand-built screen remains available for comparison. Include the local Android source, planner, map, and saved export even if they are untracked. Apply changes to the main checkout when the developer asks for an in-place update.
- Inspect the Android module under `android/` before editing. For `NotificationScreen`, preserve the activity-facing function signature and reuse `NotificationTokens`, Android string resources, and the existing `NotificationRow` helper. The row is private in `NotificationScreen.kt`, so it stays callable when regenerating the screen body in that file.
- In a generation trial, build the screen body from the plan. Use each mapped row's arguments, including its label, description, and checked default. Wire callbacks to the app's existing state and Save behavior. For an update request, edit the requested scope and preserve the rest of the screen.
- Resolve warnings against local code and resources. For this frame, inspect the existing back icon and inline Save button. Report any unresolved visual or behavioral details.

## Validate and report

Build the modified Android project with its Gradle wrapper.

```bash
cd android
./gradlew :app:assembleDebug
```

If an emulator is available, launch the generated screen and check its layout and interactions. For `NotificationScreen`, verify email and push default to On and SMS defaults to Off on clean app state. Report the modified Kotlin files, build and emulator results, and any unresolved plan warnings.
