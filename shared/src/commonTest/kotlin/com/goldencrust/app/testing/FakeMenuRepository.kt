package com.goldencrust.app.testing

import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import com.goldencrust.app.domain.menu.MenuItem
import com.goldencrust.app.domain.menu.MenuItemDetail
import com.goldencrust.app.domain.menu.MenuPage
import com.goldencrust.app.domain.menu.MenuRepository
import kotlinx.coroutines.CompletableDeferred

fun testMenuItem(id: Long = 1) =
    MenuItem(id = id, categoryId = 10, name = "Dish $id", price = 100.0, isAvailable = true, imageUrl = null)

fun testMenuItemDetail(id: Long = 1) = MenuItemDetail(
    id = id, categoryName = "Pizza", name = "Dish $id", price = 199.0, isAvailable = true,
    description = "desc", ingredients = "ingr", weightGrams = 450, calories = 800,
    imageUrl = null, tags = listOf("Spicy"),
)

class FakeMenuRepository : MenuRepository {
    var menuPage: Result<MenuPage> = Result.success(MenuPage(emptyList(), page = 1, hasNext = false))

    val details = mutableMapOf<Long, Result<MenuItemDetail>>()

    val detailGates = mutableMapOf<Long, CompletableDeferred<Unit>>()

    val pageCalls = mutableListOf<Pair<Int, Int>>()
    val detailCalls = mutableListOf<Long>()

    override suspend fun getMenuPage(page: Int, pageSize: Int): Result<MenuPage> {
        pageCalls += page to pageSize
        return menuPage
    }

    override suspend fun getMenuItem(id: Long): Result<MenuItemDetail> {
        detailCalls += id
        detailGates[id]?.await()
        return details[id] ?: Result.failure(ApiException(ApiError.NotFound))
    }
}