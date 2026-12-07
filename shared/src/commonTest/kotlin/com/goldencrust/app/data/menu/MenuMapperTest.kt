package com.goldencrust.app.data.menu

import com.goldencrust.app.data.menu.dto.ImageDto
import com.goldencrust.app.data.menu.dto.MenuItemDetailDto
import com.goldencrust.app.data.menu.dto.MenuItemDto
import com.goldencrust.app.data.menu.dto.PagedDto
import com.goldencrust.app.data.menu.dto.TagDto
import com.goldencrust.app.domain.menu.MenuItem
import com.goldencrust.app.domain.menu.MenuItemDetail
import com.goldencrust.app.domain.menu.MenuPage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MenuMapperTest {
    // ---------- MenuItemDto -> MenuItem ----------
    @Test
    fun menuItemDtoIsMappedToDomain() {
        val dto = MenuItemDto(
            id = 1, categoryId = 10, name = "Margherita", price = 199.0,
            isAvailable = true, primaryImageUrl = "http://img/1.png",
        )

        assertEquals(
            MenuItem(1, 10, "Margherita", 199.0, true, "http://img/1.png"),
            dto.toDomain(),
        )
    }

    @Test
    fun menuItemWithoutImageHasNullImageUrl() {
        val dto = MenuItemDto(id = 1, categoryId = 10, name = "Cola", price = 49.0, isAvailable = false)

        val item = dto.toDomain()

        assertNull(item.imageUrl)
        assertEquals(false, item.isAvailable)
    }

    // ---------- PagedDto -> MenuPage ----------
    @Test
    fun pagedDtoKeepsPageAndHasNextAndMapsEveryItem() {
        val paged = PagedDto(
            items = listOf(
                MenuItemDto(1, 10, "A", 10.0, true),
                MenuItemDto(2, 10, "B", 20.0, true),
            ),
            totalCount = 5, page = 2, pageSize = 2, hasNext = true,
        )

        val page = paged.toDomain()

        assertEquals(2, page.page)
        assertEquals(true, page.hasNext)
        assertEquals(listOf(1L, 2L), page.items.map { it.id })
    }

    @Test
    fun emptyPagedDtoGivesEmptyPage() {
        val paged = PagedDto<MenuItemDto>(
            items = emptyList(), totalCount = 0, page = 1, pageSize = 3, hasNext = false,
        )

        assertEquals(MenuPage(emptyList(), page = 1, hasNext = false), paged.toDomain())
    }

    // ---------- MenuItemDetailDto -> MenuItemDetail ----------
    private fun detailDto(
        images: List<ImageDto> = emptyList(),
        tags: List<TagDto> = emptyList(),
    ) = MenuItemDetailDto(
        id = 1, categoryId = 10, categoryName = "Pizza", name = "Margherita", price = 199.0,
        isAvailable = true, description = "Classic", ingredients = "tomato, mozzarella",
        weightGrams = 450, calories = 800, images = images, tags = tags,
    )

    @Test
    fun detailDtoIsMappedToDomain() {
        val dto = detailDto(
            images = listOf(ImageDto(100, "http://img/1.png", isPrimary = true, sortOrder = 0)),
            tags = listOf(TagDto(1, "Vegetarian"), TagDto(2, "Spicy")),
        )

        assertEquals(
            MenuItemDetail(
                id = 1, categoryName = "Pizza", name = "Margherita", price = 199.0,
                isAvailable = true, description = "Classic", ingredients = "tomato, mozzarella",
                weightGrams = 450, calories = 800, imageUrl = "http://img/1.png",
                tags = listOf("Vegetarian", "Spicy"),
            ),
            dto.toDomain(),
        )
    }

    @Test
    fun primaryImageWinsOverLowerSortOrder() {
        val dto = detailDto(
            images = listOf(
                ImageDto(1, "first", isPrimary = false, sortOrder = 0),
                ImageDto(2, "primary", isPrimary = true, sortOrder = 5),
            ),
        )

        assertEquals("primary", dto.toDomain().imageUrl)
    }

    @Test
    fun withoutPrimaryTheLowestSortOrderIsChosen() {
        val dto = detailDto(
            images = listOf(
                ImageDto(1, "second", isPrimary = false, sortOrder = 2),
                ImageDto(2, "first", isPrimary = false, sortOrder = 1),
            ),
        )

        assertEquals("first", dto.toDomain().imageUrl)
    }

    @Test
    fun detailWithoutImagesOrTagsHasNullImageAndEmptyTags() {
        val detail = detailDto().toDomain()

        assertNull(detail.imageUrl)
        assertEquals(emptyList(), detail.tags)
    }
}