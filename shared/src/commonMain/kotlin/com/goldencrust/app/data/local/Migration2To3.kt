package com.goldencrust.app.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

@RenameColumn(
    tableName = "favorite_menu_items",
    fromColumnName = "isAvailable",
    toColumnName = "inStock",
)
class Migration2To3 : AutoMigrationSpec