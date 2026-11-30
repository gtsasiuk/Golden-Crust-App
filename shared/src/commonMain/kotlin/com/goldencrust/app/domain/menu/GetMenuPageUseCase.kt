package com.goldencrust.app.domain.menu

class GetMenuPageUseCase(private val repository: MenuRepository) {
    suspend operator fun invoke(page: Int, pageSize: Int): Result<MenuPage> =
        repository.getMenuPage(page, pageSize)
}