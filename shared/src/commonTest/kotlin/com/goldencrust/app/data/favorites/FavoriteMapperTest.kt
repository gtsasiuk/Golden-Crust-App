package com.goldencrust.app.data.favorites

import com.goldencrust.app.data.local.entity.FavoriteCategoryEntity
import com.goldencrust.app.data.local.entity.FavoriteDetailEntity
import com.goldencrust.app.data.local.entity.FavoriteImageEntity
import com.goldencrust.app.data.local.entity.FavoriteMenuItemEntity
import com.goldencrust.app.data.local.relation.FavoriteWithDetail
import com.goldencrust.app.data.local.relation.FavoriteWithImages
import com.goldencrust.app.data.menu.dto.ImageDto
import com.goldencrust.app.data.menu.dto.MenuItemDetailDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FavoriteMapperTest {
    private fun dto(
        categoryName: String = "Pizza",
        images: List<ImageDto> = emptyList(),
    ) = MenuItemDetailDto(
        id = 1, categoryId = 10, categoryName = categoryName, name = "Margherita", price = 199.0,
        isAvailable = true, description = "Classic", ingredients = "tomato", weightGrams = 450,
        calories = 800, images = images,
    )

    // ---------- DTO -> Entity ----------
    @Test
    fun itemEntityCopiesFieldsAndMapsIsAvailableToInStock() {
        val entity = dto().toItemEntity(addedAt = 12345)

        assertEquals(
            FavoriteMenuItemEntity(
                id = 1, categoryId = 10, name = "Margherita", price = 199.0,
                inStock = true, addedAt = 12345,
            ),
            entity,
        )
    }

    @Test
    fun unavailableDtoGivesInStockFalse() {
        val entity = dto().copy(isAvailable = false).toItemEntity(addedAt = 0)

        assertEquals(false, entity.inStock)
    }

    @Test
    fun categoryEntityUsesCategoryIdAndName() {
        assertEquals(FavoriteCategoryEntity(id = 10, name = "Pizza"), dto().toCategoryEntity())
    }

    @Test
    fun detailEntityIsLinkedToItemId() {
        assertEquals(
            FavoriteDetailEntity(
                menuItemId = 1, description = "Classic", ingredients = "tomato",
                weightGrams = 450, calories = 800,
            ),
            dto().toDetailEntity(),
        )
    }

    @Test
    fun imageEntitiesPointToTheItemAndKeepFlags() {
        val entities = dto(
            images = listOf(
                ImageDto(100, "a", isPrimary = true, sortOrder = 0),
                ImageDto(101, "b", isPrimary = false, sortOrder = 1),
            ),
        ).toImageEntities()

        assertEquals(
            listOf(
                FavoriteImageEntity(100, menuItemId = 1, url = "a", isPrimary = true, sortOrder = 0),
                FavoriteImageEntity(101, menuItemId = 1, url = "b", isPrimary = false, sortOrder = 1),
            ),
            entities,
        )
    }

    @Test
    fun noImagesGiveEmptyEntityList() {
        assertEquals(emptyList(), dto().toImageEntities())
    }

    // ---------- Relations -> FavoriteItem ----------
    private fun item(id: Long, name: String = "Item $id", categoryId: Long = 10) =
        FavoriteMenuItemEntity(id = id, categoryId = categoryId, name = name, price = 100.0, inStock = true)

    private fun detail(id: Long) = FavoriteDetailEntity(
        menuItemId = id, description = "desc", ingredients = "ingr", weightGrams = 300, calories = 600,
    )

    @Test
    fun combineMergesItemDetailCategoryAndPrimaryImage() {
        val withDetail = listOf(
            FavoriteWithDetail(item(1), detail(1), FavoriteCategoryEntity(10, "Pizza")),
        )
        val withImages = listOf(
            FavoriteWithImages(
                item(1),
                listOf(
                    FavoriteImageEntity(100, 1, "regular", isPrimary = false, sortOrder = 0),
                    FavoriteImageEntity(101, 1, "primary", isPrimary = true, sortOrder = 3),
                ),
            ),
        )

        val result = combineFavorites(withDetail, withImages).single()

        assertEquals(1, result.id)
        assertEquals(10, result.categoryId)
        assertEquals("Pizza", result.categoryName)
        assertEquals("Item 1", result.name)
        assertEquals(100.0, result.price)
        assertEquals(true, result.isAvailable)
        assertEquals("desc", result.description)
        assertEquals("ingr", result.ingredients)
        assertEquals(300, result.weightGrams)
        assertEquals(600, result.calories)
        assertEquals("primary", result.imageUrl)
    }

    @Test
    fun missingDetailAndCategoryGiveNullsAndEmptyCategoryName() {
        val withDetail = listOf(FavoriteWithDetail(item(1), detail = null, category = null))
        val withImages = listOf(FavoriteWithImages(item(1), emptyList()))

        val result = combineFavorites(withDetail, withImages).single()

        assertEquals("", result.categoryName)
        assertNull(result.description)
        assertNull(result.ingredients)
        assertNull(result.weightGrams)
        assertNull(result.calories)
    }

    @Test
    fun itemWithoutImagesRowHasNullImageUrl() {
        val withDetail = listOf(FavoriteWithDetail(item(1), detail(1), null))

        val result = combineFavorites(withDetail, withImages = emptyList()).single()

        assertNull(result.imageUrl)
    }

    @Test
    fun withoutPrimaryImageTheLowestSortOrderIsUsed() {
        val withDetail = listOf(FavoriteWithDetail(item(1), detail(1), null))
        val withImages = listOf(
            FavoriteWithImages(
                item(1),
                listOf(
                    FavoriteImageEntity(1, 1, "late", isPrimary = false, sortOrder = 5),
                    FavoriteImageEntity(2, 1, "early", isPrimary = false, sortOrder = 1),
                ),
            ),
        )

        assertEquals("early", combineFavorites(withDetail, withImages).single().imageUrl)
    }

    @Test
    fun resultOrderFollowsTheDetailList() {
        val withDetail = listOf(
            FavoriteWithDetail(item(2), detail(2), null),
            FavoriteWithDetail(item(1), detail(1), null),
        )
        val withImages = listOf(
            FavoriteWithImages(item(1), listOf(FavoriteImageEntity(1, 1, "one", true, 0))),
            FavoriteWithImages(item(2), listOf(FavoriteImageEntity(2, 2, "two", true, 0))),
        )

        val result = combineFavorites(withDetail, withImages)

        assertEquals(listOf(2L, 1L), result.map { it.id })
        assertEquals(listOf("two", "one"), result.map { it.imageUrl })
    }
}