# ConflictGlobe

ConflictGlobe is an Android application developed in Kotlin for recording, managing and geographically visualising conflict information.

The application combines personal conflict management with cloud persistence, user authentication, interactive 3D globe rendering and GPS-assisted location selection.

Developed as part of the Mobile Application Development module at SETU.

## GitDiagram

[https://gitdiagram.com/conor-20105865/conflictglobe](https://gitdiagram.com/conor-20105865/conflictglobe)

## Explanation Video (old, requires regeneration)

[![Watch a one-minute video tour of ConflictGlobe](https://gitdiagram.com/video-badge.svg)](https://gitdiagram.com/conor-20105865/conflictglobe/video)

## Features

### Conflict Management

- Create, view, edit and delete conflict records.
- Display records using a RecyclerView.
- Search conflicts by name or region.
- Filter conflicts by status.
- Select dates using a DatePicker.
- Select conflict status and severity using dropdown controls.
- Attach images to conflict records.
- Validate user input before saving.
- Confirm deletion before removing records.

### Interactive 3D Globe

- Spherical globe rendering using MapLibre.
- OpenFreeMap geographical map data.
- Interactive rotation, panning and zooming.
- Severity-based geographical markers.
- Marker information windows.
- Navigation from map markers to conflict details.
- Automatic marker updates following changes to conflict records.
- Conflict statistics showing total, active, ceasefire and ended conflicts.

### Location Selection

- Interactive flat map for precise location selection.
- GPS-assisted current location selection.
- Runtime location permission handling.
- Manual latitude and longitude entry.
- Existing location display when editing records.

### Authentication and Security

- Firebase email and password registration.
- User login and logout.
- Persistent authentication sessions.
- Individual user conflict collections.
- Firestore security rules restricting access to the authenticated user's records.
- Authentication checks before accessing personal conflict data.

### User Interface

- Material Components.
- Navigation drawer.
- Android splash screen.
- Light, dark and system-default appearance modes.
- Persistent appearance preferences.
- Conflict image thumbnails.
- Consistent Up and Back navigation.

## Conflict Data

Each conflict record contains:

- Unique identifier
- Name
- Region
- Start date
- Status
- Severity
- Latitude
- Longitude
- Description
- Optional local image reference

### Severity Classification

| Severity | Marker Colour |
|---|---|
| Low | Green |
| Medium | Yellow |
| High | Orange |
| Critical | Red |

Status and severity classifications are assigned by the user.

## Data Persistence

### Cloud Firestore

Conflict records are stored remotely using Firebase Cloud Firestore.

Each authenticated user has a separate collection using the following structure:

```text
users/
    {userId}/
        conflicts/
            {conflictId}/
```

Records are retrieved and updated through Firestore operations.

The original local JSON persistence implementation remains within the project as part of its development history. Firestore is the primary persistence mechanism in the final application.

### Image Persistence

Conflict images remain on the device rather than being uploaded to Firebase.

Image references are stored using SharedPreferences and associated with both the authenticated user and the conflict identifier.

Persistent URI permissions allow selected images to remain accessible after restarting the application, provided the underlying image remains available.

### Application Preferences

SharedPreferences are also used to persist the selected application appearance mode.

## Architecture

ConflictGlobe uses the Model-View-Presenter (MVP) design pattern to separate presentation logic from the Android interface.

### Model

Responsible for conflict data, validation and persistence.

- Conflict.kt
- ConflictStore.kt
- FirestoreConflictStore.kt
- ConflictImageStore.kt

### View

Activities and View interfaces are responsible for displaying information and receiving user input.

- MainActivity.kt
- AddEditConflictActivity.kt
- ConflictDetailActivity.kt
- GlobeStatsActivity.kt
- LoginActivity.kt
- LocationPickerActivity.kt

### Presenter

Presenters coordinate application logic and communication between the View and Model.

- ConflictListPresenter.kt
- AddEditConflictPresenter.kt
- ConflictDetailPresenter.kt
- GlobeStatsPresenter.kt
- LoginPresenter.kt

This separation improves maintainability and allows presentation logic to be tested independently of the Android interface.

## Validation

Conflict records are validated before persistence.

Validation includes:

- Non-empty conflict names.
- Non-empty regions.
- Latitude within -90 to 90 degrees.
- Longitude within -180 to 180 degrees.
- Valid coordinate input.

Authentication and persistence failures are communicated through interface feedback.

## Mapping Implementation

The application uses MapLibre with OpenFreeMap map resources.

The globe uses the experimental MapLibre SDK:

```text
org.maplibre.gl:android-sdk:2026.11.2-globe
```

A customised map style is stored in:

```text
app/src/main/assets/globe_style.json
```

The style enables spherical projection:

```json
"projection": {
    "type": "globe"
}
```

The globe initially displays a zoomed-out geographical overview, while the separate location picker retains a flat map for accurate coordinate selection.

MapLibre lifecycle methods are connected to the Android Activity lifecycle.

## Testing

### Automated Unit Testing

JUnit tests cover model validation and selected Presenter functionality.

Test classes include:

- ConflictTest.kt
- ConflictListPresenterTest.kt
- GlobeStatsPresenterTest.kt

Test coverage includes:

- Valid conflict records.
- Blank names and regions.
- Invalid coordinates.
- Coordinate boundary values.
- Conflict searching and filtering.
- Conflict statistics calculations.

### Running Unit Tests

Windows:

```powershell
.\gradlew.bat testDebugUnitTest
```

macOS / Linux:

```bash
./gradlew testDebugUnitTest
```

### Manual Testing

Manual testing was performed throughout development on an Android emulator and physical Android hardware.

Tested functionality includes:

- Conflict creation, editing and deletion.
- Authentication and logout.
- Firestore persistence.
- Account isolation.
- Image persistence.
- Search and filtering.
- GPS and map location selection.
- Globe rendering and interaction.
- Conflict marker navigation.
- Navigation drawer.
- Appearance preferences.

The final 3D globe implementation was successfully tested on physical Android hardware.

## Running the Project

### Requirements

- Android Studio.
- Android SDK matching the project's Gradle configuration.
- Android device or emulator running Android 7.0 (API 24) or later.
- Firebase project configuration.
- Internet connectivity for authentication, cloud services and map resources.

### Firebase Setup

The Firebase configuration file is intentionally excluded from version control.

To build the project from source:

1. Create or configure a Firebase project.
2. Register an Android application using the package name `com.example.conflictglobe`.
3. Enable email and password authentication.
4. Configure Cloud Firestore.
5. Configure security rules restricting users to their own conflict records.
6. Download `google-services.json`.
7. Place the file inside the `app/` directory.
8. Open the project in Android Studio and synchronise Gradle.

The Firebase configuration file is not required separately when installing the supplied APK.

### Building the APK

Windows:

```powershell
.\gradlew.bat clean assembleDebug
```

macOS / Linux:

```bash
./gradlew clean assembleDebug
```

The generated APK can be found at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Repository Workflow

Development follows a structured Git branching model:

| Branch | Purpose |
|---|---|
| main | Stable releases |
| develop | Integrated development |
| feature/* | Application features |
| refactor/* | Architectural improvements |
| test/* | Testing and validation |
| docs/* | Documentation |
| unstable | Experimental development |
| experiment/* | Experimental functionality |

GitHub Issues are used to track individual development tasks.

Changes are developed on separate branches, tested and integrated through pull requests.

Stable application versions are merged into the main branch and identified using Git release tags.

## Repository Recovery

The original project repository was accidentally deleted during development.

This repository was recreated from the recovered project files. The current Git history records the reconstruction and subsequent development work.

## Known Limitations

- The 3D globe uses an experimental MapLibre SDK.
- Rendering artefacts were observed when testing spherical projection on the Android emulator.
- Existing MapLibre marker APIs are deprecated but remain functional.
- Conflict images are stored locally and do not synchronise between devices.
- Authentication, remote data synchronisation and map resource retrieval depend on internet connectivity.
- Conflict information is entered and classified manually by users.
- Automated external conflict data integration is not included in the submitted application.
- Compatibility across all Android devices has not been verified.

## Future Development

Potential improvements include:

- External conflict dataset integration.
- Cloud-based image storage.
- Migration to newer MapLibre marker APIs.
- Improved offline mapping.
- Additional geographical and statistical visualisations.
- Expanded automated testing.

Experimental external conflict data integration is maintained separately from the stable application.

## Technologies

- Kotlin
- Android SDK
- AndroidX
- Material Components
- RecyclerView
- Firebase Authentication
- Firebase Cloud Firestore
- SharedPreferences
- MapLibre
- OpenFreeMap
- Android Location Services
- JUnit
- Gradle
- Git
- GitHub

## References

- Android Developers — https://developer.android.com/
- Kotlin Documentation — https://kotlinlang.org/docs/
- Firebase Documentation — https://firebase.google.com/docs
- MapLibre — https://maplibre.org/
- OpenFreeMap — https://openfreemap.org/
- OpenStreetMap contributors — https://www.openstreetmap.org/copyright
- Material Design — https://m3.material.io/
- Git Documentation — https://git-scm.com/doc

## AI Assistance

ChatGPT was used as a development assistance tool throughout the project, including implementation planning, troubleshooting, testing and review of final documentation.

AI-assisted implementation was reviewed, integrated, tweaked, discarded and tested during development. AI assistence was mainly used for documentation, testing and writing issues and not for development.

### Experimental External Data Integration

An experimental implementation of external conflict data integration using the UCDP Candidate Events Dataset was attempted on the `experiment/external-conflict-data` branch.

The CSV parsing implementation was entirely AI-generated, including its associated data models, parsing logic and unit tests.

Due to the extent of AI involvement and the increasing complexity of the feature, development was discontinued for this assignment. The experimental implementation was not merged into `develop` or `main` and is not included in the final submitted application or APK.

The experimental branch has been retained for transparency, development history and potential future work.
