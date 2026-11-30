package com.goldencrust.app.data.menu

import co.touchlab.kermit.Logger
import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import com.goldencrust.app.domain.menu.MenuPage
import com.goldencrust.app.domain.menu.MenuRepository
import kotlin.coroutines.cancellation.CancellationException

private val log = Logger.withTag("MenuRepo")

class MenuRepositoryImpl(private val api: MenuApi) : MenuRepository {
    override suspend fun getMenuPage(page: Int, pageSize: Int): Result<MenuPage> = try {
        val dto = api.getMenuItems(page, pageSize)
        log.d { "Loaded page=$page size=${dto.items.size} hasNext=${dto.hasNext}" }
        Result.success(dto.toDomain())
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        log.w { "Menu page $page failed: ${e.error}" }
        Result.failure(e)
    } catch (e: Exception) {
        log.e(e) { "Menu page $page failed unexpectedly" }
        Result.failure(ApiException(ApiError.Unknown, e))
    }
}