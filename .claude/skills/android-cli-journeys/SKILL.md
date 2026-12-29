---
name: android-cli-journeys
description: Project conventions for running journey tests with the Android CLI (`android`). Use whenever running, evaluating, creating or reporting on a journey (`*.journey.xml`) in this project, including where journey files live and where their results must be saved.
---

# Android CLI journeys in this project

Use this together with the `android-cli-journeys` skill, which explains how to drive the
device and evaluate a journey. This skill only defines where files go.

## Folder layout

Journeys are grouped by feature under the project root:

```
<project root>/
└── journeys/
    └── <featureName>/
        ├── <journey_name>.journey.xml
        ├── result/
        │   └── <journey_name>.result.md
        └── screenshots/
            └── <journey_name>_<step>.png
```

For example, `journeys/login/login_rotation.journey.xml` reports to
`journeys/login/result/login_rotation.result.md`.

## Running a journey

1. Find the journey in `journeys/<featureName>/`. If asked to run a feature, run
   every `*.journey.xml` file directly inside that folder.
2. Create `journeys/<featureName>/result/` and
   `journeys/<featureName>/screenshots/` if they do not exist.
3. Evaluate the journey as described in the `android-cli-journeys` skill.
4. Write the Markdown summary to
   `journeys/<featureName>/result/<journey_name>.result.md`, using the report
   format from the `android-cli-journeys` skill. Write it whether the journey passes or
   fails.
5. Save screenshots in `journeys/<featureName>/screenshots/`, next to
   `result/`, not inside it. Save any other evidence in `result/`. Link to them
   from the report with relative paths, for example
   `../screenshots/<journey_name>_<step>.png`.

Never put results in the project root, in `journeys/` itself, or in another
feature's folder.
