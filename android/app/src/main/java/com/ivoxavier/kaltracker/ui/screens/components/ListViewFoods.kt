/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.ui.screens.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivoxavier.kaltracker.repository.models.UserFoodModel
import com.ivoxavier.kaltracker.ui.theme.LocalAppStyle
import com.ivoxavier.kaltracker.ui.theme.getGradeColor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListViewFoods(
    foods: List<UserFoodModel>,
    isSelectMode: Boolean,
    selectedIds: Set<Int>,
    onFoodClick: (UserFoodModel) -> Unit,
    onFoodLongClick: (UserFoodModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAppStyle.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 140.dp, start = 12.dp, end = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(foods, key = { it.id }) { food ->
            val isSelected = food.id in selectedIds
            val grade = food.nutriscore_grade.lowercase()
            val summary = when (grade) {
                "a" -> "Very good nutritional quality"
                "b" -> "Good nutritional quality"
                "c" -> "Average nutritional quality"
                "d" -> "Poor nutritional quality"
                else -> "Bad nutritional quality"
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .combinedClickable(
                        onClick = { onFoodClick(food) },
                        onLongClick = { onFoodLongClick(food) }
                    ),
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) style.confirmButtonColor.copy(alpha = 0.14f) else style.shapeColor,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(getGradeColor(grade)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = grade.uppercase().ifBlank { "?" },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = food.product_name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = style.labelColor
                        )
                        Text(
                            text = "${food.energy_kcal_100g} calories",
                            fontSize = 13.sp,
                            color = style.secondaryLabelColor
                        )
                        Text(
                            text = summary,
                            fontSize = 12.sp,
                            color = style.secondaryLabelColor
                        )
                    }

                    if (isSelectMode && isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = style.confirmButtonColor
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = style.secondaryLabelColor
                        )
                    }
                }
            }
        }
    }
}
