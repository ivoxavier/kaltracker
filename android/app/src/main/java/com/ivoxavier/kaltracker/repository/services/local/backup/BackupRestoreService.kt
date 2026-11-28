/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository.services.local.backup

import android.content.Context
import android.util.Log
import com.ivoxavier.kaltracker.repository.services.local.database.LocalStorage
import java.io.File

class BackupRestoreService(
    private val context: Context,
    private val localStorage: LocalStorage = LocalStorage.instance()
) {

    private data class TableSpec(
        val table: String,
        val columns: List<String>,
        val required: Boolean
    )

    private val tableSpecs = listOf(
        TableSpec("user", listOf("id", "age", "sex_at_birth", "weight", "height", "activity", "rec_cal", "ap_lo", "ap_hi"), true),
        TableSpec("ingestions", listOf("id", "id_user", "name", "nutriscore", "cal", "fat", "carbo", "protein", "date", "meal"), true),
        TableSpec("weight_tracker", listOf("id", "id_user", "weight", "date"), true),
        TableSpec("water_tracker", listOf("id", "id_user", "cups", "date"), true),
        TableSpec("user_foods_list", listOf("id", "id_user", "name", "nutriscore", "cal", "fat", "carbo", "protein"), false),
        TableSpec("notes", listOf("id", "id_user", "note", "date"), false)
    )

    fun getExportPath(): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, "Export")
    }

    fun getImportPath(): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, "Import")
    }

    fun getDisplayExportPath(): String = "Android/data/${context.packageName}/files/Export"
    fun getDisplayImportPath(): String = "Android/data/${context.packageName}/files/Import"

    fun exportData(): Result<Unit> {
        return try {
            val exportDir = getExportPath()
            if (!exportDir.exists()) exportDir.mkdirs()

            var success = true
            for (spec in tableSpecs) {
                val outFile = File(exportDir, "${spec.table}.csv")
                success = success && writeTableToCsv(spec.table, spec.columns, outFile)
            }
            if (success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to write one or more CSV files."))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Export error", e)
            Result.failure(e)
        }
    }

    fun verifyImportFiles(): Boolean {
        val importDir = getImportPath()
        for (spec in tableSpecs) {
            if (spec.required && !File(importDir, "${spec.table}.csv").exists()) {
                return false
            }
        }
        return true
    }

    fun importData(): Result<Unit> {
        val db = localStorage.localstorage()
        val importDir = getImportPath()

        val toImport = mutableListOf<TableSpec>()
        for (spec in tableSpecs) {
            if (File(importDir, "${spec.table}.csv").exists()) {
                toImport.add(spec)
            } else if (spec.required) {
                return Result.failure(Exception("Missing ${spec.table}.csv"))
            }
        }

        db.beginTransaction()
        return try {
            for (spec in toImport) {
                db.execSQL("DELETE FROM ${spec.table}")
            }

            for (spec in toImport) {
                val placeholders = spec.columns.joinToString(", ") { "?" }
                val insertQuery = "INSERT INTO ${spec.table} (${spec.columns.joinToString(", ")}) VALUES ($placeholders)"
                val file = File(importDir, "${spec.table}.csv")
                val imported = importCsvToTable(spec.table, file, insertQuery, spec.columns.size)
                if (!imported) {
                    return Result.failure(Exception("Failed to parse and insert CSV data for ${spec.table}."))
                }
            }

            db.setTransactionSuccessful()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Import error", e)
            Result.failure(e)
        } finally {
            db.endTransaction()
        }
    }

    private fun writeTableToCsv(tableName: String, headers: List<String>, file: File): Boolean {
        return try {
            val db = localStorage.localstorage()
            val sb = StringBuilder()
            sb.append(headers.joinToString(",")).append("\n")

            db.rawQuery("SELECT ${headers.joinToString(", ")} FROM $tableName", null).use { cursor ->
                while (cursor.moveToNext()) {
                    val row = mutableListOf<String>()
                    for (i in headers.indices) {
                        val value = if (cursor.isNull(i)) "" else cursor.getString(i) ?: ""
                        row.add(csvEscape(value))
                    }
                    sb.append(row.joinToString(",")).append("\n")
                }
            }

            file.writeText(sb.toString(), Charsets.UTF_8)
            true
        } catch (e: Exception) {
            Log.w(TAG, "BackupRestoreService: Failed to write $tableName", e)
            false
        }
    }

    private fun importCsvToTable(
        tableName: String,
        file: File,
        insertQuery: String,
        expectedColumns: Int
    ): Boolean {
        return try {
            val content = file.readText(Charsets.UTF_8)
            val rows = parseCsv(content).toMutableList()
            if (rows.isNotEmpty()) rows.removeAt(0) // header

            val db = localStorage.localstorage()
            val stmt = db.compileStatement(insertQuery)
            try {
                for (fields in rows) {
                    if (fields.size < expectedColumns) {
                        Log.w(TAG, "BackupRestoreService: Skipping malformed row in $tableName: $fields")
                        continue
                    }
                    stmt.clearBindings()
                    for (i in 0 until expectedColumns) {
                        stmt.bindString(i + 1, fields[i])
                    }
                    stmt.executeInsert()
                }
            } finally {
                stmt.close()
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "BackupRestoreService: Error importing $tableName", e)
            false
        }
    }

    // RFC 4180 CSV escaping
    private fun csvEscape(value: String): String {
        return if (value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    // RFC 4180 CSV parser
    private fun parseCsv(content: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var rowHasData = false

        var i = 0
        while (i < content.length) {
            val c = content[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < content.length && content[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(c)
                }
            } else if (c == '"') {
                inQuotes = true
                rowHasData = true
            } else if (c == ',') {
                row.add(field.toString())
                field.clear()
                rowHasData = true
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < content.length && content[i + 1] == '\n') {
                    i++
                }
                if (rowHasData || field.isNotEmpty()) {
                    row.add(field.toString())
                    rows.add(row)
                }
                row = mutableListOf()
                field.clear()
                rowHasData = false
            } else {
                field.append(c)
                rowHasData = true
            }
            i++
        }
        if (rowHasData || field.isNotEmpty()) {
            row.add(field.toString())
            rows.add(row)
        }
        return rows
    }

    companion object {
        private const val TAG = "BackupRestoreService"
    }
}
