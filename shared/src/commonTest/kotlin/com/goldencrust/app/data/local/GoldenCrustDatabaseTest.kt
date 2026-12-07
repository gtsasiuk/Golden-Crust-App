package com.goldencrust.app.data.local

import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import app.cash.turbine.test
import com.goldencrust.app.data.local.dao.FavoriteCategoryDao
import com.goldencrust.app.data.local.dao.FavoriteDetailDao
import com.goldencrust.app.data.local.dao.FavoriteImageDao
import com.goldencrust.app.data.local.dao.FavoriteMenuItemDao
import com.goldencrust.app.data.local.entity.FavoriteCategoryEntity
import com.goldencrust.app.data.local.entity.FavoriteDetailEntity
import com.goldencrust.app.data.local.entity.FavoriteImageEntity
import com.goldencrust.app.data.local.entity.FavoriteMenuItemEntity
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

abstract class GoldenCrustDatabaseTest {
    abstract fun createDatabase(): GoldenCrustDatabase

    private lateinit var database: GoldenCrustDatabase
    private lateinit var itemDao: FavoriteMenuItemDao
    private lateinit var detailDao: FavoriteDetailDao
    private lateinit var imageDao: FavoriteImageDao
    private lateinit var categoryDao: FavoriteCategoryDao

    @BeforeTest
    fun setUp() {
        database = createDatabase()
        itemDao = database.favoriteMenuItemDao()
        detailDao = database.favoriteDetailDao()
        imageDao = database.favoriteImageDao()
        categoryDao = database.favoriteCategoryDao()
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    // ---------- Тестові дані ----------
    private fun item(id: Long, name: String = "Dish $id", categoryId: Long = 10, addedAt: Long = 0) =
        FavoriteMenuItemEntity(
            id = id, categoryId = categoryId, name = name, price = 100.0, inStock = true, addedAt = addedAt,
        )

    private fun detail(menuItemId: Long) = FavoriteDetailEntity(
        menuItemId = menuItemId, description = "desc", ingredients = "ingr", weightGrams = 300, calories = 600,
    )

    private fun image(id: Long, menuItemId: Long, sortOrder: Int = 0, isPrimary: Boolean = false) =
        FavoriteImageEntity(
            id = id, menuItemId = menuItemId, url = "http://img/$id.png", isPrimary = isPrimary, sortOrder = sortOrder,
        )

    // ---------- FavoriteMenuItemDao ----------
    @Test
    fun insertedItemExists() = runTest {
        itemDao.insert(item(1))

        assertTrue(itemDao.exists(1))
        assertFalse(itemDao.exists(2))
    }

    @Test
    fun insertWithSameIdReplacesInsteadOfDuplicating() = runTest { // @Upsert
        itemDao.insert(item(1, name = "Old"))
        itemDao.insert(item(1, name = "New"))

        assertEquals(listOf("New"), itemDao.observeAll().first().map { it.name })
    }

    @Test
    fun deleteByIdRemovesOnlyThatItem() = runTest {
        itemDao.insert(item(1))
        itemDao.insert(item(2))

        itemDao.deleteById(1)

        assertEquals(listOf(2L), itemDao.observeAll().first().map { it.id })
    }

    @Test
    fun observeAllIsSortedByName() = runTest {
        itemDao.insert(item(1, name = "Pizza"))
        itemDao.insert(item(2, name = "Cola"))
        itemDao.insert(item(3, name = "Burger"))

        assertEquals(listOf("Burger", "Cola", "Pizza"), itemDao.observeAll().first().map { it.name })
    }

    @Test
    fun observeIdsEmitsOnEveryChange() = runTest {
        // distinctUntilChanged: Room інколи надсилає той самий результат двічі
        itemDao.observeIds().distinctUntilChanged().test {
            assertEquals(emptyList(), awaitItem())

            itemDao.insert(item(1))
            assertEquals(listOf(1L), awaitItem())

            itemDao.deleteById(1)
            assertEquals(emptyList(), awaitItem())
        }
    }

    // ---------- Relations ----------
    @Test
    fun favoritesWithDetailAreSortedByAddedAtDescThenName() = runTest {
        itemDao.insert(item(1, name = "Pizza", addedAt = 100))
        itemDao.insert(item(2, name = "Cola", addedAt = 200))
        itemDao.insert(item(3, name = "Burger", addedAt = 200))

        val names = itemDao.observeFavoriteWithDetail().first().map { it.item.name }

        assertEquals(listOf("Burger", "Cola", "Pizza"), names)
    }

    @Test
    fun relationLoadsDetailAndCategory() = runTest {
        categoryDao.upsert(FavoriteCategoryEntity(id = 10, name = "Pizza"))
        itemDao.insert(item(1, categoryId = 10))
        detailDao.insert(detail(1))

        val row = itemDao.observeFavoriteWithDetail().first().single()

        assertEquals("Pizza", row.category?.name)
        assertEquals(300, row.detail?.weightGrams)
        assertEquals("desc", row.detail?.description)
    }

    @Test
    fun relationHasNullsWhenDetailAndCategoryAreMissing() = runTest {
        itemDao.insert(item(1))

        val row = itemDao.observeFavoriteWithDetail().first().single()

        assertNull(row.detail)
        assertNull(row.category)
    }

    @Test
    fun favoritesWithImagesGroupImagesByItem() = runTest {
        itemDao.insert(item(1, name = "A"))
        itemDao.insert(item(2, name = "B"))
        imageDao.insertAll(listOf(image(100, 1), image(101, 1, sortOrder = 1)))

        val imagesPerItem = itemDao.observeFavoriteWithImages().first()
            .associate { it.item.id to it.images.size }

        assertEquals(mapOf(1L to 2, 2L to 0), imagesPerItem)
    }

    // ---------- FavoriteImageDao ----------
    @Test
    fun imagesAreOrderedByItemThenSortOrder() = runTest {
        itemDao.insert(item(1))
        itemDao.insert(item(2))
        imageDao.insertAll(
            listOf(
                image(1, menuItemId = 2, sortOrder = 0),
                image(2, menuItemId = 1, sortOrder = 1),
                image(3, menuItemId = 1, sortOrder = 0),
            ),
        )

        assertEquals(listOf(3L, 2L, 1L), imageDao.observeAll().first().map { it.id })
    }

    @Test
    fun deleteByMenuItemIdRemovesOnlyItsImages() = runTest {
        itemDao.insert(item(1))
        itemDao.insert(item(2))
        imageDao.insertAll(listOf(image(100, 1), image(101, 1, sortOrder = 1), image(102, 2)))

        imageDao.deleteByMenuItemId(1)

        assertEquals(listOf(102L), imageDao.observeAll().first().map { it.id })
    }

    @Test
    fun insertAllReplacesImageWithSameId() = runTest {
        itemDao.insert(item(1))
        imageDao.insertAll(listOf(image(100, 1, isPrimary = false)))

        imageDao.insertAll(listOf(image(100, 1, isPrimary = true)))

        val images = imageDao.observeAll().first()
        assertEquals(1, images.size)
        assertTrue(images.single().isPrimary)
    }

    // ---------- Foreign keys ----------
    @Test
    fun deletingItemCascadesToDetailAndImages() = runTest {
        itemDao.insert(item(1))
        detailDao.insert(detail(1))
        imageDao.insertAll(listOf(image(100, 1), image(101, 1, sortOrder = 1)))

        itemDao.deleteById(1)

        assertEquals(emptyList(), detailDao.observeAll().first())
        assertEquals(emptyList(), imageDao.observeAll().first())
    }

    @Test
    fun detailForUnknownItemViolatesForeignKey() = runTest {
        assertFails { detailDao.insert(detail(99)) }

        assertEquals(emptyList(), detailDao.observeAll().first())
    }

    @Test
    fun imageForUnknownItemViolatesForeignKey() = runTest {
        assertFails { imageDao.insertAll(listOf(image(1, menuItemId = 99))) }

        assertEquals(emptyList(), imageDao.observeAll().first())
    }

    @Test
    fun categoryOutlivesItsLastItem() = runTest {
        categoryDao.upsert(FavoriteCategoryEntity(id = 10, name = "Pizza"))
        itemDao.insert(item(1, categoryId = 10))
        itemDao.deleteById(1)

        itemDao.insert(item(2, categoryId = 10))

        val row = itemDao.observeFavoriteWithDetail().first().single()
        assertEquals("Pizza", row.category?.name)
    }

    // ---------- Транзакції ----------
    @Test
    fun failedTransactionRollsEverythingBack() = runTest {
        assertFails {
            database.useWriterConnection { transactor ->
                transactor.immediateTransaction {
                    itemDao.insert(item(1))
                    detailDao.insert(detail(1))
                    error("boom")
                }
            }
        }

        assertFalse(itemDao.exists(1))
        assertEquals(emptyList(), detailDao.observeAll().first())
    }
}