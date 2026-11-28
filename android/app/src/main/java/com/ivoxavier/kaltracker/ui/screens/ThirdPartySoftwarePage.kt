/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.ui.screens.components.ListItemHeader
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThirdPartySoftwarePage(
    onBack: () -> Unit
) {
    val style = LocalAppStyle.current
    val context = LocalContext.current

    fun openUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    val libraries = listOf(
        "Android & Google Libraries" to listOf(
            "Jetpack Compose & DataStore. Licensed under Apache License 2.0" to "https://developer.android.com/jetpack",
            "Google Code Scanner (ML Kit Barcode UI)" to "https://developers.google.com/ml-kit/vision/barcode-scanning/code-scanner",
            "Retrofit & OkHttp. Licensed under Apache License 2.0" to "https://square.github.io/retrofit/",
            "Coil Image & SVG Loader. Licensed under Apache License 2.0" to "https://coil-kt.github.io/coil/"
        ),
        "Icons" to listOf(
            "cycling-svgrepo-com" to "https://www.svgrepo.com/svg/104554/cycling",
            "swimming-svgrepo-com" to "https://www.svgrepo.com/svg/51280/swimming",
            "running-svgrepo-com" to "https://www.svgrepo.com/svg/352414/running",
            "walking-svgrepo-com" to "https://www.svgrepo.com/svg/352679/walking",
            "gym-svgrepo-com" to "https://www.svgrepo.com/svg/73588/gym",
            "people-svgrepo-com" to "https://www.svgrepo.com/svg/335242/people",
            "apple-fruit-svg-repo-com" to "https://www.svgrepo.com/svg/162563/apple-fruit",
            "olive-oil-fruit-svgrepo-com" to "https://www.svgrepo.com/svg/285053/olive-oil",
            "breakfast-svgrepo-com" to "https://www.svgrepo.com/svg/235691/breakfast",
            "bread-svgrepo-com" to "https://www.svgrepo.com/svg/56092/bread",
            "cheese-svgrepo-com" to "https://www.svgrepo.com/svg/75606/cheese",
            "meal-svgrepo-com" to "https://www.svgrepo.com/svg/161399/meal",
            "dinner-svgrepo-com" to "https://www.svgrepo.com/svg/98954/dinner",
            "cycling-color-svgrepo-com" to "https://www.svgrepo.com/svg/5082/cycling",
            "dumbbell-gym-svgrepo-com" to "https://www.svgrepo.com/svg/184605/dumbbell-gym",
            "female-gender-svgrepo-com" to "https://www.svgrepo.com/svg/257877/female-gender",
            "fried-chicken-meal-svgrepo-com" to "https://www.svgrepo.com/svg/282198/fried-chicken-meal",
            "glass-water-svgrepo-com" to "https://www.svgrepo.com/svg/227392/glass-of-water",
            "goal-svgrepo-com" to "https://www.svgrepo.com/svg/227086/goal",
            "kilograms-justice-svgrepo-com" to "https://www.svgrepo.com/svg/282312/kilograms-justice",
            "male-svgrepo-com" to "https://www.svgrepo.com/svg/144365/male",
            "snack-snacks-svgrepo-com" to "https://www.svgrepo.com/svg/219539/shoe",
            "soccer-svgrepo-com" to "https://www.svgrepo.com/svg/168852/soccer",
            "walking-the-dog-svgrepo-com" to "https://www.svgrepo.com/svg/79753/walking-the-dog"
        )
    )

    Scaffold(
        containerColor = style.mainViewBackgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Third Party Software", color = style.labelColor, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = style.labelColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = style.mainViewBackgroundColor)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            libraries.forEach { (section, entries) ->
                ListItemHeader(title = section)
                entries.forEach { (title, url) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openUrl(url) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, fontWeight = FontWeight.Medium, color = style.labelColor, fontSize = 14.sp)
                            Text(url, fontSize = 12.sp, color = style.secondaryLabelColor)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = style.secondaryLabelColor)
                    }
                }
            }
        }
    }
}
