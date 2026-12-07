package com.bodnar.carpathians.database

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@RenameColumn(
    tableName = "favorite_peaks",
    fromColumnName = "difficulty",
    toColumnName = "difficultyLevel",
)
class RenameDifficultySpec : AutoMigrationSpec

val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "ALTER TABLE `favorite_peaks` ADD COLUMN `heightCategory` TEXT NOT NULL DEFAULT 'unknown'"
        )
        connection.execSQL(
            """
            UPDATE `favorite_peaks` SET `heightCategory` = CASE
                WHEN `heightMeters` >= 2000 THEN 'high'
                WHEN `heightMeters` >= 1500 THEN 'mid'
                ELSE 'low'
            END
            """.trimIndent()
        )
    }
}
