package com.goldencrust.app.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.goldencrust.app.data.local.dao.FavoriteCategoryDao
import com.goldencrust.app.data.local.dao.FavoriteDetailDao
import com.goldencrust.app.data.local.dao.FavoriteImageDao
import com.goldencrust.app.data.local.dao.FavoriteMenuItemDao
import com.goldencrust.app.data.local.entity.FavoriteCategoryEntity
import com.goldencrust.app.data.local.entity.FavoriteDetailEntity
import com.goldencrust.app.data.local.entity.FavoriteImageEntity
import com.goldencrust.app.data.local.entity.FavoriteMenuItemEntity

@Database(
    entities = [
        FavoriteMenuItemEntity::class,
        FavoriteDetailEntity::class,
        FavoriteImageEntity::class,
        FavoriteCategoryEntity::class,
    ],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
    ],
)
@ConstructedBy(GoldenCrustDatabaseConstructor::class)
abstract class GoldenCrustDatabase : RoomDatabase() {
    abstract fun favoriteMenuItemDao(): FavoriteMenuItemDao
    abstract fun favoriteDetailDao(): FavoriteDetailDao
    abstract fun favoriteImageDao(): FavoriteImageDao
    abstract fun favoriteCategoryDao(): FavoriteCategoryDao
}

@Suppress("KotlinNoActualForExpect")
expect object GoldenCrustDatabaseConstructor : RoomDatabaseConstructor<GoldenCrustDatabase> {
    override fun initialize(): GoldenCrustDatabase
}