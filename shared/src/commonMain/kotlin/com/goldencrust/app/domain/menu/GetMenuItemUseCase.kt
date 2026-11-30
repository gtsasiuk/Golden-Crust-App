package com.goldencrust.app.domain.menu

class GetMenuItemUseCase(private val repository: MenuRepository) {
    suspend operator fun invoke(id: Long): Result<MenuItemDetail> = repository.getMenuItem(id)
}