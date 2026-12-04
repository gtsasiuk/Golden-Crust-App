package com.goldencrust.app.data.local

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `favorite_categories` " +
                    "(`id` INTEGER NOT NULL, `name` TEXT NOT NULL, PRIMARY KEY(`id`))"
        )

        connection.execSQL(
            """
            INSERT INTO favorite_categories (id, name)
            SELECT i.categoryId, MIN(d.categoryName)
            FROM favorite_menu_items i
            JOIN favorite_details d ON d.menuItemId = i.id
            WHERE d.categoryName <> ''
            GROUP BY i.categoryId
            """.trimIndent()
        )

        connection.execSQL(
            "CREATE TABLE `favorite_details_new` (" +
                    "`menuItemId` INTEGER NOT NULL, " +
                    "`description` TEXT, " +
                    "`ingredients` TEXT, " +
                    "`weightGrams` INTEGER, " +
                    "`calories` INTEGER, " +
                    "PRIMARY KEY(`menuItemId`), " +
                    "FOREIGN KEY(`menuItemId`) REFERENCES `favorite_menu_items`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE)"
        )

        connection.execSQL(
            """
            INSERT INTO favorite_details_new (menuItemId, description, ingredients, weightGrams, calories)
            SELECT menuItemId, description, ingredients, weightGrams, NULL
            FROM favorite_details
            """.trimIndent()
        )
        connection.execSQL("DROP TABLE favorite_details")
        connection.execSQL("ALTER TABLE favorite_details_new RENAME TO favorite_details")
    }
}