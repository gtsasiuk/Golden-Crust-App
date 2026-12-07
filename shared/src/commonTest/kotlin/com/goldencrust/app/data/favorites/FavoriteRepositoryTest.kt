package com.goldencrust.app.data.favorites

import com.goldencrust.app.data.local.GoldenCrustDatabase
import com.goldencrust.app.data.menu.MenuApi
import com.goldencrust.app.data.network.appJson
import com.goldencrust.app.domain.common.ApiError
import com.goldencrust.app.domain.common.ApiException
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

abstract class FavoriteRepositoryTest {
    abstract fun createDatabase(): GoldenCrustDatabase
    private lateinit var database: GoldenCrustDatabase

    @BeforeTest
    fun setUp() {
        database = createDatabase()
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    // ---------- Допоміжне ----------
    private val detailJson = """
        {
          "id": 1, "categoryId": 10, "categoryName": "Pizza", "name": "Margherita",
          "price": 199.0, "isAvailable": true, "description": "Classic", "ingredients": "tomato",
          "weightGrams": 450, "calories": 800,
          "images": [
            {"id": 100, "url": "http://img/regular.png", "isPrimary": false, "sortOrder": 1},
            {"id": 101, "url": "http://img/primary.png", "isPrimary": true, "sortOrder": 0}
          ],
          "tags": []
        }
    """.trimIndent()

    private fun MockRequestHandleScope.okJson(body: String) = respond(
        content = body,
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )

    private fun repository(engine: MockEngine) = FavoriteRepositoryImpl(
        db = database,
        itemDao = database.favoriteMenuItemDao(),
        detailDao = database.favoriteDetailDao(),
        imageDao = database.favoriteImageDao(),
        categoryDao = database.favoriteCategoryDao(),
        api = MenuApi(HttpClient(engine) { install(ContentNegotiation) { json(appJson) } }),
        nowMillis = { 777L },
    )

    // ---------- Додавання ----------
    @Test
    fun toggleOfNewItemFetchesDetailAndSavesEverything() = runTest {
        val paths = mutableListOf<String>()
        val repository = repository(MockEngine { request ->
            paths += request.url.encodedPath
            okJson(detailJson)
        })

        val result = repository.toggle(1)

        assertEquals(true, result.getOrNull())
        assertEquals(listOf("/api/menu-items/1"), paths)

        val saved = repository.observeFavorites().first().single()
        assertEquals("Margherita", saved.name)
        assertEquals("Pizza", saved.categoryName)
        assertEquals("Classic", saved.description)
        assertEquals(450, saved.weightGrams)
        assertEquals(800, saved.calories)
        assertEquals("http://img/primary.png", saved.imageUrl)

        val entity = database.favoriteMenuItemDao().observeAll().first().single()
        assertEquals(777L, entity.addedAt)
        assertTrue(entity.inStock)
    }

    @Test
    fun toggleSavesAllImages() = runTest {
        val repository = repository(MockEngine { okJson(detailJson) })

        repository.toggle(1)

        assertEquals(2, database.favoriteImageDao().observeAll().first().size)
    }

    @Test
    fun blankCategoryNameDoesNotCreateCategoryRow() = runTest {
        val repository = repository(MockEngine {
            okJson(detailJson.replace("\"categoryName\": \"Pizza\"", "\"categoryName\": \"\""))
        })

        repository.toggle(1)

        val row = database.favoriteMenuItemDao().observeFavoriteWithDetail().first().single()
        assertNull(row.category)
        assertEquals("", repository.observeFavorites().first().single().categoryName)
    }

    // ---------- Видалення ----------
    @Test
    fun secondToggleRemovesItWithoutNetworkCall() = runTest {
        var requests = 0
        val repository = repository(MockEngine {
            requests++
            okJson(detailJson)
        })
        repository.toggle(1)

        val result = repository.toggle(1)

        assertEquals(false, result.getOrNull())
        assertEquals(1, requests)
        assertFalse(database.favoriteMenuItemDao().exists(1))

        assertEquals(emptyList(), database.favoriteDetailDao().observeAll().first())
        assertEquals(emptyList(), database.favoriteImageDao().observeAll().first())
    }

    @Test
    fun observeFavoriteIdsReflectsToggles() = runTest {
        val repository = repository(MockEngine { okJson(detailJson) })
        assertEquals(emptySet(), repository.observeFavoriteIds().first())

        repository.toggle(1)
        assertEquals(setOf(1L), repository.observeFavoriteIds().first())

        repository.toggle(1)
        assertEquals(emptySet(), repository.observeFavoriteIds().first())
    }

    // ---------- Помилки: нічого не зберігається ----------
    @Test
    fun serverErrorFailsWithServerAndSavesNothing() = runTest {
        val repository = repository(MockEngine { respondError(HttpStatusCode.InternalServerError) })

        val result = repository.toggle(1)

        val error = assertIs<ApiException>(result.exceptionOrNull())
        assertEquals(ApiError.Server, error.error)
        assertFalse(database.favoriteMenuItemDao().exists(1))
    }

    @Test
    fun notFoundFailsWithNotFound() = runTest {
        val repository = repository(MockEngine { respondError(HttpStatusCode.NotFound) })

        val error = assertIs<ApiException>(repository.toggle(1).exceptionOrNull())

        assertEquals(ApiError.NotFound, error.error)
    }

    @Test
    fun networkFailureFailsWithNetwork() = runTest {
        val repository = repository(MockEngine { throw RuntimeException("no internet") })

        val error = assertIs<ApiException>(repository.toggle(1).exceptionOrNull())

        assertEquals(ApiError.Network, error.error)
        assertFalse(database.favoriteMenuItemDao().exists(1))
    }
}