/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import com.ivoxavier.kaltracker.wear.ui.KalTrackerWatchApp
import com.ivoxavier.kaltracker.wear.ui.KalTrackerWearTheme
import com.ivoxavier.kaltracker.wear.ui.WatchViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: WatchViewModel
    private var requestedRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[WatchViewModel::class.java]
        requestedRoute = intent?.getStringExtra(EXTRA_START_ROUTE)

        setContent {
            KalTrackerWearTheme {
                KalTrackerWatchApp(
                    viewModel = viewModel,
                    requestedRoute = requestedRoute,
                    onRouteConsumed = { requestedRoute = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val route = intent.getStringExtra(EXTRA_START_ROUTE)
        if (!route.isNullOrBlank()) {
            requestedRoute = route
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshAndSync()
    }

    companion object {
        const val EXTRA_START_ROUTE = "start_route"
    }
}
