/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ivoxavier.kaltracker.ui.screens.AdminChatsPage
import com.ivoxavier.kaltracker.ui.screens.AiAgentPage
import com.ivoxavier.kaltracker.ui.screens.AverageCaloriesPage
import com.ivoxavier.kaltracker.ui.screens.BackupRestorePage
import com.ivoxavier.kaltracker.ui.screens.BodyMeasuresPage
import com.ivoxavier.kaltracker.ui.screens.ChatRoomPage
import com.ivoxavier.kaltracker.ui.screens.ChatSupportPage
import com.ivoxavier.kaltracker.ui.screens.CreateAccountPage
import com.ivoxavier.kaltracker.ui.screens.CreateStoragePage
import com.ivoxavier.kaltracker.ui.screens.DataAnalysisPage
import com.ivoxavier.kaltracker.ui.screens.DeleteTodayIngestionPage
import com.ivoxavier.kaltracker.ui.screens.GraphsPage
import com.ivoxavier.kaltracker.ui.screens.HomePage
import com.ivoxavier.kaltracker.ui.screens.ListFoodsIngestedMonthPage
import com.ivoxavier.kaltracker.ui.screens.ManageDataPage
import com.ivoxavier.kaltracker.ui.screens.ManageSubscriptionPage
import com.ivoxavier.kaltracker.ui.screens.ManageUserFoodsListPage
import com.ivoxavier.kaltracker.ui.screens.MenuPage
import com.ivoxavier.kaltracker.ui.screens.NotesPage
import com.ivoxavier.kaltracker.ui.screens.OnlineSourcesPage
import com.ivoxavier.kaltracker.ui.screens.QuickAdditionPage
import com.ivoxavier.kaltracker.ui.screens.QuickListFoodsPage
import com.ivoxavier.kaltracker.ui.screens.ScanPage
import com.ivoxavier.kaltracker.ui.screens.SetFoodPage
import com.ivoxavier.kaltracker.ui.screens.SettingsPage
import com.ivoxavier.kaltracker.ui.screens.ThirdPartySoftwarePage
import com.ivoxavier.kaltracker.ui.screens.UserProfileConfigPage
import com.ivoxavier.kaltracker.ui.screens.components.NotificationPop
import com.ivoxavier.kaltracker.ui.theme.BackgroundStyle
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.viewmodel.AppContainer
import com.ivoxavier.kaltracker.ui.viewmodel.ChatSupportViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.DataAnalysisViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.FoodFlowViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.HomeViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.ManageDataViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.ScanViewModel
import com.ivoxavier.kaltracker.ui.viewmodel.UserProfileConfigViewModel

object Routes {
    const val HOME_PAGE = "home_page"
    const val USER_PROFILE_CONFIG_PAGE = "user_profile_config_page/{isUpdateMode}"
    const val CREATE_STORAGE_PAGE = "create_storage_page"
    const val QUICK_LIST_FOODS_PAGE = "quick_list_foods_page"
    const val QUICK_ADDITION_PAGE = "quick_addition_page"
    const val SET_FOOD_PAGE = "set_food_page"
    const val MENU_PAGE = "menu_page"
    const val SETTINGS_PAGE = "settings_page"
    const val ONLINE_SOURCES_PAGE = "online_sources_page"
    const val MANAGE_DATA_PAGE = "manage_data_page"
    const val MANAGE_USER_FOODS_LIST_PAGE = "manage_user_foods_list_page"
    const val DELETE_TODAY_INGESTION_PAGE = "delete_today_ingestion_page"
    const val BACKUP_RESTORE_PAGE = "backup_restore_page"
    const val DATA_ANALYSIS_PAGE = "data_analysis_page"
    const val AVERAGE_CALORIES_PAGE = "average_calories_page"
    const val LIST_FOODS_INGESTED_MONTH_PAGE = "list_foods_ingested_month_page/{month}"
    const val GRAPHS_PAGE = "graphs_page"
    const val BODY_MEASURES_PAGE = "body_measures_page"
    const val NOTES_PAGE = "notes_page"
    const val THIRD_PARTY_SOFTWARE_PAGE = "third_party_software_page"
    const val SCAN_PAGE = "scan_page"
    const val AI_AGENT_PAGE = "ai_agent_page"
    const val CHAT_SUPPORT_PAGE = "chat_support_page"
    const val MANAGE_SUBSCRIPTION_PAGE = "manage_subscription_page"
    const val CREATE_ACCOUNT_PAGE = "create_account_page"
    const val ADMIN_CHATS_PAGE = "admin_chats_page"
    const val CHAT_ROOM_PAGE = "chat_room_page?targetEmail={targetEmail}&targetUsername={targetUsername}&myEmail={myEmail}"
}

@Composable
fun MainView(
    container: AppContainer,
    mainViewModel: MainViewModel
) {
    val hasUserProfile by mainViewModel.hasUserProfile.collectAsState()
    val streamNotification by mainViewModel.activeStreamNotification.collectAsState()

    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(container))
    val profileViewModel: UserProfileConfigViewModel = viewModel(factory = UserProfileConfigViewModel.factory(container))
    val foodFlowViewModel: FoodFlowViewModel = viewModel(factory = FoodFlowViewModel.factory(container))
    val dataAnalysisViewModel: DataAnalysisViewModel = viewModel(factory = DataAnalysisViewModel.factory(container))
    val manageDataViewModel: ManageDataViewModel = viewModel(factory = ManageDataViewModel.factory(container))
    val chatSupportViewModel: ChatSupportViewModel = viewModel(factory = ChatSupportViewModel.factory(container))

    if (hasUserProfile == null) {
        BackgroundStyle {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LocalAppStyle.current.confirmButtonColor)
            }
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = if (hasUserProfile == true) {
        Routes.HOME_PAGE
    } else {
        "user_profile_config_page/false"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(Routes.HOME_PAGE) {
                HomePage(
                    mainViewModel = mainViewModel,
                    homeViewModel = homeViewModel,
                    chatSupportViewModel = chatSupportViewModel,
                    onNavigateMenu = { navController.navigate(Routes.MENU_PAGE) },
                    onNavigateNotes = { navController.navigate(Routes.NOTES_PAGE) },
                    onNavigateQuickListFoods = { mealCategory ->
                        mainViewModel.setMealType(mealCategory)
                        navController.navigate(Routes.QUICK_LIST_FOODS_PAGE)
                    },
                    onNavigateAdminChats = { navController.navigate(Routes.ADMIN_CHATS_PAGE) },
                    onNavigateChatRoom = { targetEmail, targetUsername, myEmail ->
                        navController.navigate(
                            "chat_room_page?targetEmail=${Uri.encode(targetEmail)}&targetUsername=${Uri.encode(targetUsername)}&myEmail=${Uri.encode(myEmail)}"
                        )
                    }
                )
            }

            composable(
                route = Routes.USER_PROFILE_CONFIG_PAGE,
                arguments = listOf(navArgument("isUpdateMode") { type = NavType.BoolType })
            ) { backStackEntry ->
                val isUpdateMode = backStackEntry.arguments?.getBoolean("isUpdateMode") ?: false
                UserProfileConfigPage(
                    isUpdateMode = isUpdateMode,
                    mainViewModel = mainViewModel,
                    profileViewModel = profileViewModel,
                    onBack = if (isUpdateMode) {
                        { navController.popBackStack() }
                    } else null,
                    onNavigateCreateStorage = {
                        navController.navigate(Routes.CREATE_STORAGE_PAGE) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onUpdateFinished = { navController.popBackStack() }
                )
            }

            composable(Routes.CREATE_STORAGE_PAGE) {
                CreateStoragePage(
                    mainViewModel = mainViewModel,
                    profileViewModel = profileViewModel,
                    onSetupComplete = {
                        navController.navigate(Routes.HOME_PAGE) {
                            popUpTo(Routes.CREATE_STORAGE_PAGE) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.QUICK_LIST_FOODS_PAGE) {
                QuickListFoodsPage(
                    mainViewModel = mainViewModel,
                    foodFlowViewModel = foodFlowViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateSetFood = { navController.navigate(Routes.SET_FOOD_PAGE) },
                    onNavigateQuickAddition = { navController.navigate(Routes.QUICK_ADDITION_PAGE) },
                    onNavigateScan = { navController.navigate(Routes.SCAN_PAGE) }
                )
            }

            composable(Routes.QUICK_ADDITION_PAGE) {
                QuickAdditionPage(
                    mainViewModel = mainViewModel,
                    foodFlowViewModel = foodFlowViewModel,
                    onBack = { navController.popBackStack() },
                    onDoneBackToHome = {
                        navController.popBackStack(Routes.HOME_PAGE, inclusive = false)
                    }
                )
            }

            composable(Routes.SET_FOOD_PAGE) {
                SetFoodPage(
                    mainViewModel = mainViewModel,
                    foodFlowViewModel = foodFlowViewModel,
                    onBack = { navController.popBackStack() },
                    onDoneBackToHome = {
                        navController.popBackStack(Routes.HOME_PAGE, inclusive = false)
                    }
                )
            }

            composable(Routes.SCAN_PAGE) {
                val scanViewModel: ScanViewModel = viewModel(factory = ScanViewModel.factory(container))
                ScanPage(
                    mainViewModel = mainViewModel,
                    scanViewModel = scanViewModel,
                    onBack = { navController.popBackStack() },
                    onConfirmNavigateSetFood = {
                        navController.navigate(Routes.SET_FOOD_PAGE) {
                            popUpTo(Routes.SCAN_PAGE) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.MENU_PAGE) {
                MenuPage(
                    onBack = { navController.popBackStack() },
                    onNavigateUserProfile = { navController.navigate("user_profile_config_page/true") },
                    onNavigateDataAnalysis = { navController.navigate(Routes.DATA_ANALYSIS_PAGE) },
                    onNavigateSettings = { navController.navigate(Routes.SETTINGS_PAGE) },
                    onNavigateOnlineSources = { navController.navigate(Routes.ONLINE_SOURCES_PAGE) },
                    onNavigateManageData = { navController.navigate(Routes.MANAGE_DATA_PAGE) },
                    onNavigateBackupRestore = { navController.navigate(Routes.BACKUP_RESTORE_PAGE) },
                    onNavigateThirdParty = { navController.navigate(Routes.THIRD_PARTY_SOFTWARE_PAGE) }
                )
            }

            composable(Routes.SETTINGS_PAGE) {
                SettingsPage(
                    mainViewModel = mainViewModel,
                    manageDataViewModel = manageDataViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ONLINE_SOURCES_PAGE) {
                OnlineSourcesPage(
                    mainViewModel = mainViewModel,
                    manageDataViewModel = manageDataViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateManageSubscription = { navController.navigate(Routes.MANAGE_SUBSCRIPTION_PAGE) }
                )
            }

            composable(Routes.MANAGE_DATA_PAGE) {
                ManageDataPage(
                    mainViewModel = mainViewModel,
                    manageDataViewModel = manageDataViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateDeleteTodayIngestion = { navController.navigate(Routes.DELETE_TODAY_INGESTION_PAGE) },
                    onNavigateManageUserFoods = { navController.navigate(Routes.MANAGE_USER_FOODS_LIST_PAGE) }
                )
            }

            composable(Routes.MANAGE_USER_FOODS_LIST_PAGE) {
                ManageUserFoodsListPage(
                    manageDataViewModel = manageDataViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DELETE_TODAY_INGESTION_PAGE) {
                DeleteTodayIngestionPage(
                    mainViewModel = mainViewModel,
                    manageDataViewModel = manageDataViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.BACKUP_RESTORE_PAGE) {
                BackupRestorePage(
                    mainViewModel = mainViewModel,
                    manageDataViewModel = manageDataViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DATA_ANALYSIS_PAGE) {
                DataAnalysisPage(
                    mainViewModel = mainViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateAverageCalories = { navController.navigate(Routes.AVERAGE_CALORIES_PAGE) },
                    onNavigateGraphs = { navController.navigate(Routes.GRAPHS_PAGE) },
                    onNavigateBodyMeasures = { navController.navigate(Routes.BODY_MEASURES_PAGE) },
                    onNavigateAiAgent = { navController.navigate(Routes.AI_AGENT_PAGE) },
                    onNavigateOnlineSources = { navController.navigate(Routes.ONLINE_SOURCES_PAGE) }
                )
            }

            composable(Routes.AVERAGE_CALORIES_PAGE) {
                AverageCaloriesPage(
                    dataAnalysisViewModel = dataAnalysisViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateMonthFoods = { month ->
                        navController.navigate("list_foods_ingested_month_page/$month")
                    }
                )
            }

            composable(
                route = Routes.LIST_FOODS_INGESTED_MONTH_PAGE,
                arguments = listOf(navArgument("month") { type = NavType.StringType })
            ) { backStackEntry ->
                val month = backStackEntry.arguments?.getString("month") ?: "01"
                ListFoodsIngestedMonthPage(
                    requestedMonth = month,
                    dataAnalysisViewModel = dataAnalysisViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.GRAPHS_PAGE) {
                GraphsPage(
                    mainViewModel = mainViewModel,
                    dataAnalysisViewModel = dataAnalysisViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.BODY_MEASURES_PAGE) {
                BodyMeasuresPage(
                    mainViewModel = mainViewModel,
                    dataAnalysisViewModel = dataAnalysisViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.NOTES_PAGE) {
                NotesPage(
                    manageDataViewModel = manageDataViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.THIRD_PARTY_SOFTWARE_PAGE) {
                ThirdPartySoftwarePage(onBack = { navController.popBackStack() })
            }

            composable(Routes.AI_AGENT_PAGE) {
                AiAgentPage(
                    dataAnalysisViewModel = dataAnalysisViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CHAT_SUPPORT_PAGE) {
                ChatSupportPage(
                    mainViewModel = mainViewModel,
                    chatSupportViewModel = chatSupportViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.MANAGE_SUBSCRIPTION_PAGE) {
                ManageSubscriptionPage(
                    mainViewModel = mainViewModel,
                    chatSupportViewModel = chatSupportViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateCreateAccount = { navController.navigate(Routes.CREATE_ACCOUNT_PAGE) }
                )
            }

            composable(Routes.CREATE_ACCOUNT_PAGE) {
                CreateAccountPage(
                    chatSupportViewModel = chatSupportViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ADMIN_CHATS_PAGE) {
                AdminChatsPage(
                    chatSupportViewModel = chatSupportViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenChatRoom = { targetEmail, targetUsername, myEmail ->
                        navController.navigate(
                            "chat_room_page?targetEmail=${Uri.encode(targetEmail)}&targetUsername=${Uri.encode(targetUsername)}&myEmail=${Uri.encode(myEmail)}"
                        )
                    }
                )
            }

            composable(
                route = Routes.CHAT_ROOM_PAGE,
                arguments = listOf(
                    navArgument("targetEmail") { type = NavType.StringType; defaultValue = "" },
                    navArgument("targetUsername") { type = NavType.StringType; defaultValue = "KalTracker Team" },
                    navArgument("myEmail") { type = NavType.StringType; defaultValue = "" }
                )
            ) { backStackEntry ->
                val targetEmail = backStackEntry.arguments?.getString("targetEmail") ?: ""
                val targetUsername = backStackEntry.arguments?.getString("targetUsername") ?: "KalTracker Team"
                val myEmail = backStackEntry.arguments?.getString("myEmail") ?: ""
                ChatRoomPage(
                    targetUserEmail = targetEmail,
                    targetUsername = targetUsername,
                    myEmail = myEmail,
                    chatSupportViewModel = chatSupportViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Streams Notification Popover overlay (matches MainView.qml)
        streamNotification?.let { notif ->
            NotificationPop(
                title = notif.title,
                subtitle = notif.subtitle,
                onDismiss = { mainViewModel.dismissStreamNotification() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
            )
        }
    }
}
