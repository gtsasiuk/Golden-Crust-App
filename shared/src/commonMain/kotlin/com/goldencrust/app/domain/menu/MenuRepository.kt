package com.goldencrust.app.domain.menu

interface MenuRepository {
    suspend fun getMenuPage(page: Int, pageSize: Int): Result<MenuPage>
    suspend fun getMenuItem(id: Long): Result<MenuItemDetail>
}