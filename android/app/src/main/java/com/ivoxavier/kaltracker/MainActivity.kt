/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.ivoxavier.kaltracker.ui.theme.KalTrackerTheme
import com.ivoxavier.kaltracker.ui.viewmodel.AppContainer
import com.ivoxavier.kaltracker.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer
    private lateinit var mainViewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        container = AppContainer(applicationContext)
        mainViewModel = ViewModelProvider(
            this,
            MainViewModel.factory(container)
        )[MainViewModel::class.java]

        setContent {
            KalTrackerTheme {
                MainView(
                    container = container,
                    mainViewModel = mainViewModel
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        mainViewModel.saveLastTimeOpened()
    }
}
