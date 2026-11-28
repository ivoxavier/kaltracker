/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.services.local.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class LocalStorage private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    private var db: SQLiteDatabase? = null

    fun initialize(): Boolean {
        return try {
            db = writableDatabase
            createTables()
            Log.d(TAG, "LocalStorage: Database opened successfully")
            true
        } catch (e: Exception) {
            Log.e(TAG, "LocalStorage: Failed to initialize database", e)
            false
        }
    }

    fun localstorage(): SQLiteDatabase {
        val current = db
        if (current != null && current.isOpen) {
            return current
        }
        val opened = writableDatabase
        db = opened
        return opened
    }

    fun isOpen(): Boolean = db?.isOpen == true

    override fun onCreate(database: SQLiteDatabase) {
        createTablesOn(database)
    }

    override fun onUpgrade(database: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        createTablesOn(database)
    }

    fun dropTables() {
        val database = localstorage()
        val tablesToDrop = listOf(
            "user",
            "ingestions",
            "user_foods_list",
            "weight_tracker",
            "water_tracker",
            "notes"
        )
        for (table in tablesToDrop) {
            try {
                database.execSQL("DROP TABLE IF EXISTS $table")
            } catch (e: Exception) {
                Log.w(TAG, "Error dropping table $table", e)
            }
        }
        Log.d(TAG, "Storage: dropped Tables")
    }

    fun createTables() {
        createTablesOn(localstorage())
    }

    private fun createTablesOn(database: SQLiteDatabase) {
        val createStatements = listOf(
            """
            CREATE TABLE IF NOT EXISTS user(
                id INTEGER PRIMARY KEY,
                age INTEGER,
                sex_at_birth INTEGER,
                weight DOUBLE,
                height INTEGER,
                activity INTEGER,
                rec_cal INTEGER,
                ap_lo INTEGER,
                ap_hi INTEGER
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS ingestions(
                id INTEGER PRIMARY KEY,
                id_user INTEGER,
                name TEXT,
                nutriscore TEXT,
                cal INTEGER,
                fat DOUBLE,
                carbo DOUBLE,
                protein DOUBLE,
                date TEXT,
                meal INTEGER,
                FOREIGN KEY(id_user) REFERENCES user(id)
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS user_foods_list(
                id INTEGER PRIMARY KEY,
                id_user INTEGER,
                name TEXT,
                nutriscore TEXT,
                cal INTEGER,
                fat DOUBLE,
                carbo DOUBLE,
                protein DOUBLE,
                FOREIGN KEY(id_user) REFERENCES user(id)
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS weight_tracker(
                id INTEGER PRIMARY KEY,
                id_user INTEGER,
                weight DOUBLE,
                date TEXT,
                FOREIGN KEY(id_user) REFERENCES user(id)
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS water_tracker(
                id INTEGER PRIMARY KEY,
                id_user INTEGER,
                cups INTEGER,
                date TEXT,
                FOREIGN KEY(id_user) REFERENCES user(id)
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS notes(
                id INTEGER PRIMARY KEY,
                id_user INTEGER,
                note TEXT,
                date TEXT,
                FOREIGN KEY(id_user) REFERENCES user(id)
            )
            """.trimIndent()
        )

        for (statement in createStatements) {
            try {
                database.execSQL(statement)
            } catch (e: Exception) {
                Log.w(TAG, "Error creating table", e)
            }
        }
        Log.d(TAG, "Storage: Tables Created")
    }

    companion object {
        private const val TAG = "LocalStorage"
        private const val DATABASE_NAME = "kaltracker_db.sqlite"
        private const val DATABASE_VERSION = 1

        @Volatile
        private var INSTANCE: LocalStorage? = null

        fun init(context: Context): LocalStorage {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LocalStorage(context).also { INSTANCE = it }
            }
        }

        fun instance(): LocalStorage {
            return INSTANCE ?: throw IllegalStateException("LocalStorage must be initialized with init(context) first")
        }
    }
}
