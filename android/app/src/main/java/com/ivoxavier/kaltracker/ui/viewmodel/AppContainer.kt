/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.viewmodel

import android.content.Context
import com.ivoxavier.kaltracker.repository.AppSettings
import com.ivoxavier.kaltracker.repository.DataAnalysisRepository
import com.ivoxavier.kaltracker.repository.IngestionRepository
import com.ivoxavier.kaltracker.repository.NotesRepository
import com.ivoxavier.kaltracker.repository.UserRepository
import com.ivoxavier.kaltracker.repository.services.local.backup.BackupRestoreService
import com.ivoxavier.kaltracker.repository.services.local.database.LocalStorage
import com.ivoxavier.kaltracker.repository.services.local.internetchecker.InternetChecker
import com.ivoxavier.kaltracker.repository.services.local.streams.StreamsService
import com.ivoxavier.kaltracker.repository.services.remote.aiagent.AskYourAgent
import com.ivoxavier.kaltracker.repository.services.remote.chatsupport.ChatSupport
import com.ivoxavier.kaltracker.repository.services.remote.openfoodfacts.OpenFoodFactsService
import com.ivoxavier.kaltracker.ui.screens.pushNotifications.PushNotifications
import com.ivoxavier.kaltracker.wear.PhoneWearSyncManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val localStorage: LocalStorage = LocalStorage.init(appContext).apply { initialize() }
    val appSettings: AppSettings = AppSettings(appContext)

    val userRepository: UserRepository = UserRepository(localStorage)
    val ingestionRepository: IngestionRepository = IngestionRepository(localStorage)
    val notesRepository: NotesRepository = NotesRepository(localStorage)
    val dataAnalysisRepository: DataAnalysisRepository = DataAnalysisRepository(localStorage)

    val openFoodFactsService: OpenFoodFactsService = OpenFoodFactsService()
    val backupRestoreService: BackupRestoreService = BackupRestoreService(appContext, localStorage)
    val streamsService: StreamsService = StreamsService(localStorage)
    val internetChecker: InternetChecker = InternetChecker(appContext)
    val askYourAgent: AskYourAgent = AskYourAgent()
    val chatSupport: ChatSupport = ChatSupport(appContext, appSettings)
    val pushNotifications: PushNotifications = PushNotifications(appContext)
    val wearSyncManager: PhoneWearSyncManager = PhoneWearSyncManager(
        context = appContext,
        appSettings = appSettings,
        ingestionRepository = ingestionRepository,
        userRepository = userRepository,
        dataAnalysisRepository = dataAnalysisRepository
    )
}
