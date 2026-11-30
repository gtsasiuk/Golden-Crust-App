package com.goldencrust.app.domain.menu

interface MenuRepository {
    suspend fun getMenuPage(page: Int, pageSize: Int): Result<MenuPage>
}