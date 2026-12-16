package com.example.planttracker.ui

import android.hardware.Sensor
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.planttracker.R
import com.example.planttracker.data.UserSettings
import com.example.planttracker.ui.screens.CameraScreen
import com.example.planttracker.ui.screens.CareEntryDialog
import com.example.planttracker.ui.screens.CareLogScreen
import com.example.planttracker.ui.screens.DeleteDialog
import com.example.planttracker.ui.screens.OnboardingScreen
import com.example.planttracker.ui.screens.PlantDetailScreen
import com.example.planttracker.ui.screens.PlantFormScreen
import com.example.planttracker.ui.screens.PlantListScreen
import com.example.planttracker.ui.screens.SettingsScreen
import com.example.planttracker.work.startReminders
import com.example.planttracker.work.stopReminders

/** Every screen in the app, with the title shown in the top app bar. */
enum class PlantScreen(@StringRes val title: Int) {
    Onboarding(title = R.string.app_name),
    PlantList(title = R.string.plant_list_title),
    PlantDetail(title = R.string.plant_detail_title),
    PlantForm(title = R.string.edit_plant),
    CareLog(title = R.string.care_log_title),
    Settings(title = R.string.settings_title),
    Camera(title = R.string.camera_title)
}

/** Name of the plant id in routes such as "PlantDetail/3". */
private const val PLANT_ID = "plantId"

/** Id passed to the form when the plant is new. Room ids start at 1, so 0 is never a real plant. */
const val NEW_PLANT_ID = 0

/**
 * Top app bar that shows the screen title, and a back arrow when there is a previous screen.
 * The plant list also gets a button that opens the settings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantTrackerAppBar(
    currentScreen: PlantScreen,
    title: String,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    onSettingsClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        },
        actions = {
            if (currentScreen == PlantScreen.PlantList) {
                IconButton(onClick = onSettingsClicked) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.settings_title)
                    )
                }
            }
        },
        modifier = modifier
    )
}

/** Holds the app bar and the NavHost. Screens get callbacks, never the NavController itself. */
@Composable
fun PlantTrackerApp(
    settings: UserSettings,
    navController: NavHostController = rememberNavController()
) {
    // The introduction only opens by itself the first time. remember keeps this from changing
    // while the app is open.
    val startScreen = remember {
        if (settings.isIntroductionSeen()) PlantScreen.PlantList else PlantScreen.Onboarding
    }

    // Work out the current screen from the route. "PlantDetail/{plantId}" becomes "PlantDetail".
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: startScreen.name
    val currentScreen = PlantScreen.valueOf(route.substringBefore("/"))

    // The form is used for new plants and for editing, so its title depends on the plant id.
    val openPlantId = backStackEntry?.arguments?.getInt(PLANT_ID)
    val title = if (currentScreen == PlantScreen.PlantForm && openPlantId == NEW_PLANT_ID) {
        R.string.add_plant
    } else {
        currentScreen.title
    }

    // The plant id is the only value passed between screens.
    val plantIdArgument = listOf(navArgument(PLANT_ID) { type = NavType.IntType })

    Scaffold(
        topBar = {
            // Onboarding fills the whole screen, so it has no app bar.
            if (currentScreen != PlantScreen.Onboarding) {
                PlantTrackerAppBar(
                    currentScreen = currentScreen,
                    title = stringResource(title),
                    canNavigateBack = navController.previousBackStackEntry != null,
                    navigateUp = { navController.navigateUp() },
                    onSettingsClicked = { navController.navigate(PlantScreen.Settings.name) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startScreen.name,
            modifier = Modifier
                .padding(innerPadding)
                // Tells the screens that this space is already used, so it is not added twice.
                .consumeWindowInsets(innerPadding)
        ) {
            composable(route = PlantScreen.Onboarding.name) {
                OnboardingScreen(
                    onGetStartedClicked = {
                        settings.setIntroductionSeen()
                        // Clear the back stack so that Back on the plant list leaves the app.
                        navController.navigate(PlantScreen.PlantList.name) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
            composable(route = PlantScreen.PlantList.name) {
                val viewModel: PlantListViewModel = viewModel(factory = PlantListViewModel.Factory)
                val uiState by viewModel.uiState.collectAsState()
                PlantListScreen(
                    uiState = uiState,
                    onPlantClicked = { plantId ->
                        navController.navigate("${PlantScreen.PlantDetail.name}/$plantId")
                    },
                    onAddPlantClicked = {
                        navController.navigate("${PlantScreen.PlantForm.name}/$NEW_PLANT_ID")
                    }
                )
            }
            composable(
                route = "${PlantScreen.PlantDetail.name}/{$PLANT_ID}",
                arguments = plantIdArgument
            ) { entry ->
                val plantId = entry.arguments?.getInt(PLANT_ID) ?: NEW_PLANT_ID
                val viewModel: PlantDetailViewModel =
                    viewModel(factory = PlantDetailViewModel.factory(plantId))
                val uiState by viewModel.uiState.collectAsState()

                // Shaking the phone does the same as the Mark watered button.
                val shakeDetector = remember { ShakeDetector() }
                SensorReadings(Sensor.TYPE_ACCELEROMETER) { values ->
                    if (shakeDetector.isShake(values, System.currentTimeMillis())) {
                        viewModel.markWatered()
                    }
                }

                // Go back to the list once the plant has been deleted.
                LaunchedEffect(uiState.isDeleted) {
                    if (uiState.isDeleted) navController.popBackStack()
                }

                PlantDetailScreen(
                    uiState = uiState,
                    onMarkWateredClicked = viewModel::markWatered,
                    onEditClicked = {
                        navController.navigate("${PlantScreen.PlantForm.name}/$plantId")
                    },
                    onCareLogClicked = {
                        navController.navigate("${PlantScreen.CareLog.name}/$plantId")
                    },
                    onTakePhotoClicked = {
                        navController.navigate("${PlantScreen.Camera.name}/$plantId")
                    },
                    onDeleteConfirmed = viewModel::deletePlant
                )
            }
            composable(
                route = "${PlantScreen.PlantForm.name}/{$PLANT_ID}",
                arguments = plantIdArgument
            ) { entry ->
                val plantId = entry.arguments?.getInt(PLANT_ID) ?: NEW_PLANT_ID
                val viewModel: PlantFormViewModel =
                    viewModel(factory = PlantFormViewModel.factory(plantId))
                val uiState by viewModel.uiState.collectAsState()

                // Close the form only after the plant is safely in the database.
                LaunchedEffect(uiState.isSaved) {
                    if (uiState.isSaved) navController.popBackStack()
                }

                PlantFormScreen(
                    uiState = uiState,
                    onNameChanged = viewModel::onNameChanged,
                    onLocationChanged = viewModel::onLocationChanged,
                    onLightNeedChanged = viewModel::onLightNeedChanged,
                    onWaterEveryDaysChanged = viewModel::onWaterEveryDaysChanged,
                    onSaveClicked = viewModel::save,
                    onCancelClicked = { navController.popBackStack() }
                )
            }
            composable(
                route = "${PlantScreen.CareLog.name}/{$PLANT_ID}",
                arguments = plantIdArgument
            ) { entry ->
                val plantId = entry.arguments?.getInt(PLANT_ID) ?: NEW_PLANT_ID
                val viewModel: CareLogViewModel =
                    viewModel(factory = CareLogViewModel.factory(plantId))
                val uiState by viewModel.uiState.collectAsState()

                CareLogScreen(
                    uiState = uiState,
                    onAddClicked = viewModel::addEntry,
                    onEditClicked = viewModel::editEntry,
                    onDeleteClicked = viewModel::askToDelete
                )
                uiState.openEntry?.let { openEntry ->
                    CareEntryDialog(
                        entry = openEntry,
                        onTypeChanged = viewModel::onTypeChanged,
                        onNoteChanged = viewModel::onNoteChanged,
                        onSaveClicked = viewModel::saveEntry,
                        onDismissed = viewModel::closeEntry
                    )
                }
                if (uiState.entryToDelete != null) {
                    DeleteDialog(
                        title = stringResource(R.string.delete_entry_question),
                        message = stringResource(R.string.delete_entry_message),
                        onConfirmed = viewModel::confirmDelete,
                        onDismissed = viewModel::cancelDelete
                    )
                }
            }
            composable(route = PlantScreen.Settings.name) {
                val context = LocalContext.current
                val theme by settings.theme.collectAsState()
                val areRemindersOn by settings.areRemindersOn.collectAsState()
                SettingsScreen(
                    areRemindersOn = areRemindersOn,
                    onRemindersChanged = { isOn ->
                        settings.setRemindersOn(isOn)
                        if (isOn) startReminders(context) else stopReminders(context)
                    },
                    theme = theme,
                    onThemeChanged = settings::setTheme,
                    onShowIntroductionClicked = {
                        navController.navigate(PlantScreen.Onboarding.name)
                    }
                )
            }
            composable(
                route = "${PlantScreen.Camera.name}/{$PLANT_ID}",
                arguments = plantIdArgument
            ) { entry ->
                val plantId = entry.arguments?.getInt(PLANT_ID) ?: NEW_PLANT_ID
                val viewModel: CameraViewModel =
                    viewModel(factory = CameraViewModel.factory(plantId))
                val uiState by viewModel.uiState.collectAsState()

                // Go back to the plant once the photo is saved.
                LaunchedEffect(uiState.isSaved) {
                    if (uiState.isSaved) navController.popBackStack()
                }

                CameraScreen(
                    uiState = uiState,
                    onCaptureStarted = viewModel::onCaptureStarted,
                    onPhotoTaken = viewModel::onPhotoTaken,
                    onCaptureFailed = viewModel::onCaptureFailed,
                    onCancelClicked = { navController.popBackStack() }
                )
            }
        }
    }
}
