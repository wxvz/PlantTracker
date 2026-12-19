# PlantTracker

An Android app for looking after houseplants. It helps you see which plants need water, check whether a spot is bright enough, keep photos of how your plants grow, and get a reminder when one needs water.

**Status:** all the features below are built and tested on an emulator. The clickable prototype is linked below.

## Prototype

The clickable prototype was made in Penpot and opens without signing in: [view the prototype](https://design.penpot.app/?screen=viewer&file-id=250bbed6-231d-8173-8009-1eda1624b7fd&page-id=250bbed6-231d-8173-8009-1eda1624b7fe&section=interactions&index=10&share-id=a1fe25e0-c4f3-4457-a14e-6eece6852038)

## Features

- [x] Navigation between all seven screens
- [x] Room database for plants and care entries
- [x] Plant list that shows when each plant needs water
- [x] Add, view, edit and delete plants
- [x] Care log for each plant
- [x] Plant photos taken with CameraX, shown with their dates on the plant page
- [x] Light sensor check for a plant's spot
- [x] Shake the phone to log a watering
- [x] Settings for reminders, a light or dark theme, and to see the introduction again
- [x] Daily reminder for plants that need water, with WorkManager
- [x] Weekly cleanup of photos that are no longer used

## Built with

- Kotlin and Jetpack Compose
- Material 3
- Navigation Compose
- Room
- CameraX
- WorkManager

## Permissions

The app asks for these only when they are needed, and everything else still works if you say no.

- **Camera:** to take a photo of a plant
- **Notifications:** to show watering reminders on Android 13 or newer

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
| `PlantFormViewModelTest` | The form shows errors when the name and location are empty |
| `LightLevelTest` | A light reading is compared correctly with what a plant needs |
| `ShakeDetectorTest` | One shake only counts once |
| `NavigationTest` | The care log opens from a plant, and Back returns to that plant |
| `PlantCrudTest` | A plant can be added, changed and deleted through the screens |
| `PlantDatabaseTest` | Plants can be added, read, changed and deleted, and their care entries are deleted with them |

### Checked by hand

Some things are hard to test automatically, so they were checked on a Pixel 9 Pro emulator (Android 17):

- Every screen in portrait and landscape, and in the light and dark themes
- Form errors, and that typed text stays after the phone is turned
- Adding, changing and deleting care entries, and that Cancel changes nothing
- Plants and entries are still there after the app is closed and opened again
- The light sensor and the shake, using the emulator's virtual sensors
- Taking a photo, and what the app shows when the camera or notifications are not allowed
- The reminder and photo cleanup jobs running, seen in Logcat

To run a background job straight away while the app is installed, find its job number with `adb shell dumpsys jobscheduler` and then:

```bash
adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler com.example.planttracker <job number>
```

The photo cleanup runs this way. The daily reminder does not, because WorkManager will not run it before its time; turning Care reminders on in Settings runs one check straight away instead.

## Project structure

All paths are inside `app/src/main/java/com/example/planttracker/`.

| Folder | Contents |
|---|---|
| `data/` | Room entities, DAOs, database, repository, settings, photo files, and the watering and light rules |
| `ui/` | Navigation, the top app bar, ViewModels and sensors |
| `ui/screens/` | The screens and the larger parts they use |
| `ui/theme/` | Material 3 colours and text styles |
| `work/` | The daily reminder and the weekly photo cleanup |
