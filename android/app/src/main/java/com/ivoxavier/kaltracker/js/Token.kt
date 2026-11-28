/*
 * 2023-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.js

import java.time.Instant
import kotlin.random.Random

object Token {
    fun generateToken(): String {
        val letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz1234567890"
        val sb = StringBuilder(80)
        repeat(50) {
            sb.append(letters[Random.nextInt(letters.length)])
        }
        sb.append(Instant.now().toString())
        return sb.toString()
    }
}
