/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.wear.tile

import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DeviceParametersBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.protolayout.material.Button
import androidx.wear.protolayout.material.ButtonColors
import androidx.wear.protolayout.material.CircularProgressIndicator
import androidx.wear.protolayout.material.ProgressIndicatorColors
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import androidx.wear.protolayout.material.layouts.EdgeContentLayout
import androidx.wear.protolayout.material.layouts.MultiButtonLayout
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.ListenableFuture
import com.ivoxavier.kaltracker.wear.MainActivity
import com.ivoxavier.kaltracker.wear.R
import com.ivoxavier.kaltracker.wear.data.WatchLocalStore
import com.ivoxavier.kaltracker.wear.data.WatchSyncRepository
import com.ivoxavier.kaltracker.wear.ui.WatchRoutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.guava.future

class KalTrackerTileService : TileService() {

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest
    ): ListenableFuture<TileBuilders.Tile> = tileScope.future {
        val repo = WatchSyncRepository(applicationContext)

        if (requestParams.currentState.lastClickableId == ACTION_ADD_WATER) {
            repo.queueWaterCup(1)
        } else {
            repo.refreshFromDataLayer()
        }

        val state = WatchLocalStore.getInstance(applicationContext).state.value
        val summary = state.effectiveSummary()
        val deviceParams = requestParams.deviceConfiguration

        val layout = buildTileLayout(
            context = applicationContext,
            deviceParameters = deviceParams,
            consumed = summary.caloriesConsumed,
            remaining = summary.caloriesRemaining,
            recommended = summary.recommendedCalories,
            waterCups = summary.waterCups
        )

        TileBuilders.Tile.Builder()
            .setResourcesVersion(RESOURCES_VERSION)
            .setFreshnessIntervalMillis(15 * 60 * 1000L)
            .setTileTimeline(TimelineBuilders.Timeline.fromLayoutElement(layout))
            .build()
    }

    override fun onTileResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest
    ): ListenableFuture<ResourceBuilders.Resources> = tileScope.future {
        ResourceBuilders.Resources.Builder()
            .setVersion(RESOURCES_VERSION)
            .addIdToImageMapping(
                ID_ICON_FOODS,
                ResourceBuilders.ImageResource.Builder()
                    .setAndroidResourceByResId(
                        ResourceBuilders.AndroidImageResourceByResId.Builder()
                            .setResourceId(R.drawable.ic_tile_foods)
                            .build()
                    )
                    .build()
            )
            .addIdToImageMapping(
                ID_ICON_ADD,
                ResourceBuilders.ImageResource.Builder()
                    .setAndroidResourceByResId(
                        ResourceBuilders.AndroidImageResourceByResId.Builder()
                            .setResourceId(R.drawable.ic_tile_add)
                            .build()
                    )
                    .build()
            )
            .addIdToImageMapping(
                ID_ICON_WATER,
                ResourceBuilders.ImageResource.Builder()
                    .setAndroidResourceByResId(
                        ResourceBuilders.AndroidImageResourceByResId.Builder()
                            .setResourceId(R.drawable.ic_tile_water)
                            .build()
                    )
                    .build()
            )
            .build()
    }

    private fun buildTileLayout(
        context: Context,
        deviceParameters: DeviceParametersBuilders.DeviceParameters,
        consumed: Int,
        remaining: Int,
        recommended: Int,
        waterCups: Int
    ): LayoutElementBuilders.LayoutElement {
        val hasGoal = recommended > 0
        val progress = if (hasGoal) {
            (consumed.toFloat() / recommended.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val isOverGoal = hasGoal && remaining < 0
        val ringColor = if (isOverGoal) COLOR_RED else COLOR_EMERALD

        val primaryText = if (hasGoal) {
            if (isOverGoal) "+${-remaining} kcal" else "$remaining left"
        } else {
            "$consumed kcal"
        }
        val secondaryText = if (hasGoal) {
            "$consumed / $recommended • $waterCups cups"
        } else {
            "$waterCups water cups"
        }

        val foodsButton = Button.Builder(
            context,
            launchAppClickable(ID_CLICK_FOODS, WatchRoutes.SAVED_FOODS)
        )
            .setIconContent(ID_ICON_FOODS)
            .setButtonColors(ButtonColors(argb(COLOR_EMERALD), argb(COLOR_BLACK)))
            .setContentDescription("My Foods")
            .build()

        val quickAddButton = Button.Builder(
            context,
            launchAppClickable(ID_CLICK_ADD, WatchRoutes.QUICK_ADD)
        )
            .setIconContent(ID_ICON_ADD)
            .setButtonColors(ButtonColors(argb(COLOR_SURFACE), argb(COLOR_WHITE)))
            .setContentDescription("Quick Add")
            .build()

        val waterButton = Button.Builder(
            context,
            ModifiersBuilders.Clickable.Builder()
                .setId(ACTION_ADD_WATER)
                .setOnClick(ActionBuilders.LoadAction.Builder().build())
                .build()
        )
            .setIconContent(ID_ICON_WATER)
            .setButtonColors(ButtonColors(argb(COLOR_WATER_BG), argb(COLOR_WATER)))
            .setContentDescription("Add 1 cup of water")
            .build()

        val buttonsRow = MultiButtonLayout.Builder()
            .addButtonContent(foodsButton)
            .addButtonContent(quickAddButton)
            .addButtonContent(waterButton)
            .build()

        return EdgeContentLayout.Builder(deviceParameters)
            .setResponsiveContentInsetEnabled(true)
            .setEdgeContent(
                CircularProgressIndicator.Builder()
                    .setProgress(progress)
                    .setCircularProgressIndicatorColors(
                        ProgressIndicatorColors(argb(ringColor), argb(COLOR_TRACK))
                    )
                    .build()
            )
            .setPrimaryLabelTextContent(
                Text.Builder(context, primaryText)
                    .setTypography(Typography.TYPOGRAPHY_TITLE3)
                    .setColor(argb(if (isOverGoal) COLOR_RED else COLOR_WHITE))
                    .build()
            )
            .setContent(buttonsRow)
            .setSecondaryLabelTextContent(
                Text.Builder(context, secondaryText)
                    .setTypography(Typography.TYPOGRAPHY_CAPTION2)
                    .setColor(argb(COLOR_SECONDARY_TEXT))
                    .build()
            )
            .build()
    }

    private fun launchAppClickable(clickableId: String, startRoute: String): ModifiersBuilders.Clickable {
        val activity = ActionBuilders.AndroidActivity.Builder()
            .setPackageName(packageName)
            .setClassName(MainActivity::class.java.name)
            .addKeyToExtraMapping(
                MainActivity.EXTRA_START_ROUTE,
                ActionBuilders.AndroidStringExtra.Builder().setValue(startRoute).build()
            )
            .build()

        return ModifiersBuilders.Clickable.Builder()
            .setId(clickableId)
            .setOnClick(
                ActionBuilders.LaunchAction.Builder()
                    .setAndroidActivity(activity)
                    .build()
            )
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        tileScope.cancel()
    }

    companion object {
        private const val RESOURCES_VERSION = "1"
        private const val ID_ICON_FOODS = "ic_tile_foods"
        private const val ID_ICON_ADD = "ic_tile_add"
        private const val ID_ICON_WATER = "ic_tile_water"
        private const val ID_CLICK_FOODS = "click_foods"
        private const val ID_CLICK_ADD = "click_add"
        private const val ACTION_ADD_WATER = "action_add_water"

        private const val COLOR_EMERALD = 0xFF10B981.toInt()
        private const val COLOR_RED = 0xFFEF4444.toInt()
        private const val COLOR_TRACK = 0xFF27272A.toInt()
        private const val COLOR_SURFACE = 0xFF27272A.toInt()
        private const val COLOR_WATER = 0xFF38BDF8.toInt()
        private const val COLOR_WATER_BG = 0xFF0C2D48.toInt()
        private const val COLOR_WHITE = 0xFFF4F4F5.toInt()
        private const val COLOR_SECONDARY_TEXT = 0xFFA1A1AA.toInt()
        private const val COLOR_BLACK = 0xFF000000.toInt()

        fun requestTileUpdate(context: Context) {
            runCatching {
                getUpdater(context.applicationContext).requestUpdate(KalTrackerTileService::class.java)
            }
        }
    }
}
