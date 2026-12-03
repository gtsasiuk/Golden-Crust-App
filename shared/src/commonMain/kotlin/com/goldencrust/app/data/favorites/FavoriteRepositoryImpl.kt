package com.goldencrust.app.data.favorites

import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import co.touchlab.kermit.Logger
import com.goldencrust.app.data.local.GoldenCrustDatabase
import com.goldencrust.app.data.local.dao.FavoriteCategoryDao
import com.goldencrust.app.data.local.dao.FavoriteDetailDao
import com.goldencrust.app.data.local.dao.FavoriteImageDao
import com.goldencrust.app.data.local.dao.FavoriteMenuItemDao
import com.goldencrust.app.data.menu.MenuApi
import com.goldencrust.app.data.menu.dto.MenuItemDetailDto
import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import com.goldencrust.app.domain.favorites.FavoriteItem
import com.goldencrust.app.domain.favorites.FavoriteRepository
import io.ktor.util.date.GMTDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlin.coroutines.cancellation.CancellationException

private val log = Logger.withTag("FavoriteRepo")

class FavoriteRepositoryImpl(
    private val db: GoldenCrustDatabase,
    private val itemDao: FavoriteMenuItemDao,
    private val detailDao: FavoriteDetailDao,
    private val imageDao: FavoriteImageDao,
    private val categoryDao: FavoriteCategoryDao,
    private val api: MenuApi,
    private val nowMillis: () -> Long = { GMTDate().timestamp },
) : FavoriteRepository {
    override fun observeFavorites(): Flow<List<FavoriteItem>> = combine(
        itemDao.observeFavoriteWithDetail(),   // 1:1
        itemDao.observeFavoriteWithImages(),   // 1:N
        ::combineFavorites,
    )

    override fun observeFavoriteIds(): Flow<Set<Long>> =
        itemDao.observeIds().map { it.toSet() }

    override suspend fun toggle(id: Long): Result<Boolean> = try {
        if (itemDao.exists(id)) {
            itemDao.deleteById(id)
            log.i { "Removed from favorites: $id" }
            Result.success(false)
        } else {
            val dto = api.getMenuItem(id)
            save(dto)
            log.i { "Saved to favorites: $id" }
            Result.success(true)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        log.w { "Toggle favorite $id failed: ${e.error}" }
        Result.failure(e)
    } catch (e: Exception) {
        log.e(e) { "Toggle favorite $id failed unexpectedly" }
        Result.failure(ApiException(ApiError.Unknown, e))
    }

    private suspend fun save(dto: MenuItemDetailDto) {
        db.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                if (dto.categoryName.isNotBlank()) categoryDao.upsert(dto.toCategoryEntity())
                itemDao.insert(dto.toItemEntity(addedAt = nowMillis()))
                detailDao.insert(dto.toDetailEntity())
                imageDao.deleteByMenuItemId(dto.id)
                imageDao.insertAll(dto.toImageEntities())
            }
        }
    }
}