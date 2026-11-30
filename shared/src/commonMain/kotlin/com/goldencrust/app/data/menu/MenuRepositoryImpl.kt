package com.goldencrust.app.data.menu

import co.touchlab.kermit.Logger
import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import com.goldencrust.app.domain.menu.MenuItemDetail
import com.goldencrust.app.domain.menu.MenuPage
import com.goldencrust.app.domain.menu.MenuRepository
import kotlin.coroutines.cancellation.CancellationException

private val log = Logger.withTag("MenuRepo")

class MenuRepositoryImpl(private val api: MenuApi) : MenuRepository {
    override suspend fun getMenuPage(page: Int, pageSize: Int): Result<MenuPage> =
        apiResult("page=$page") { api.getMenuItems(page, pageSize).toDomain() }
    override suspend fun getMenuItem(id: Long): Result<MenuItemDetail> =
        apiResult("item=$id") { api.getMenuItem(id).toDomain() }

    private suspend inline fun <T> apiResult(label: String, block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        log.w { "Menu request ($label) failed: ${e.error}" }
        Result.failure(e)
    } catch (e: Exception) {
        log.e(e) { "Menu request ($label) failed unexpectedly" }
        Result.failure(ApiException(ApiError.Unknown, e))
    }
}