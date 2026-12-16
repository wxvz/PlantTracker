# PlantTracker

An Android app for looking after houseplants. It will help you see which plants need water, check whether a spot is bright enough, and keep photos of how your plants grow.

**Status:** in development. The plant list reads from the database. The other screens are still placeholders that you can move between.

## Prototype

The link will be added when the prototype is published.

## Features

- [x] Navigation between all seven screens
- [x] Room database for plants and care entries
- [x] Plant list that shows when each plant needs water
- [ ] Add, view, edit and delete plants
- [ ] Care log for each plant
- [ ] Plant photos taken with CameraX
- [ ] Light sensor check for a plant's spot
- [ ] Shake the phone to log a watering
- [ ] Reminders for overdue plants with WorkManager

## Built with

- Kotlin and Jetpack Compose
- Material 3
- Navigation Compose
- Room

## Run the app

1. Clone this repository and open the folder in Android Studio.
2. Wait for the Gradle sync to finish.
3. Start an emulator or connect a device with Android 7.0 (API 24) or newer.
4. Press **Run**.

## Run the tests

Unit tests run on your computer:

```bash
./gradlew testDebugUnitTest
```

The other tests need an emulator running first:

```bash
./gradlew connectedDebugAndroidTest
```

| Test file | What it checks |
|---|---|
| `WateringScheduleTest` | The number of days until a plant needs water is worked out correctly |
| `NavigationTest` | The main screens open, and Back and Cancel return to the right place |
| `PlantDatabaseTest` | Plants can be added, read, changed and deleted, and their care entries are deleted with them |

## Project structure

All paths are inside `app/src/main/java/com/example/planttracker/`.

| Folder | Contents |
|---|---|
| `data/` | Room entities, DAOs, database and repository |
| `ui/` | Navigation and the top app bar |
| `ui/screens/` | One file for each screen |
| `ui/theme/` | Material 3 colours and text styles |
