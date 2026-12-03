package com.goldencrust.app.data.local

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        schemaDirectoryPath = Path.of("schemas"),
        databasePath = Files.createTempDirectory("migration-test").resolve("test.db"),
        driver = BundledSQLiteDriver(),
        databaseClass = GoldenCrustDatabase::class,
        databaseFactory = { GoldenCrustDatabaseConstructor.initialize() },
    )

    @Test
    fun version1_canBeCreatedFromSchema() = runTest {
        helper.createDatabase(1).useConnection { connection ->
            connection.execSQL(
                "INSERT INTO favorite_menu_items (id, categoryId, name, price, isAvailable) " +
                        "VALUES (1, 10, 'Margherita', 199.0, 1)"
            )
            connection.prepare("SELECT COUNT(*) FROM favorite_menu_items").use { st ->
                assertTrue(st.step())
                assertEquals(1L, st.getLong(0))
            }
        }
    }

    @Test
    fun migrate1To2_oldRowsGetDefaultAddedAt() = runTest {
        helper.createDatabase(1).useConnection { connection ->
            connection.execSQL(
                "INSERT INTO favorite_menu_items (id, categoryId, name, price, isAvailable) " +
                        "VALUES (1, 10, 'Margherita', 199.0, 1)"
            )
        }

        helper.runMigrationsAndValidate(2, emptyList()).useConnection { connection ->
            connection.prepare("SELECT name, addedAt FROM favorite_menu_items WHERE id = 1").use { st ->
                assertTrue(st.step())
                assertEquals("Margherita", st.getText(0))
                assertEquals(0L, st.getLong(1))
            }
        }
    }

    @Test
    fun migrate2To3_dataKeptInRenamedColumn() = runTest {
        helper.createDatabase(2).useConnection { connection ->
            connection.execSQL(
                "INSERT INTO favorite_menu_items (id, categoryId, name, price, isAvailable, addedAt) " +
                        "VALUES (1, 10, 'Margherita', 199.0, 1, 12345)"
            )
            connection.execSQL(
                "INSERT INTO favorite_menu_items (id, categoryId, name, price, isAvailable, addedAt) " +
                        "VALUES (2, 10, 'Pepperoni', 229.0, 0, 12346)"
            )
            connection.execSQL(
                "INSERT INTO favorite_details (menuItemId, categoryName, description, ingredients, weightGrams) " +
                        "VALUES (1, 'Pizza', 'Classic', 'tomato, mozzarella', 450)"
            )
            connection.execSQL(
                "INSERT INTO favorite_images (id, menuItemId, url, isPrimary, sortOrder) " +
                        "VALUES (100, 1, 'http://img/1.png', 1, 0)"
            )
        }

        helper.runMigrationsAndValidate(3, emptyList()).useConnection { connection ->
            connection.prepare("SELECT inStock, addedAt FROM favorite_menu_items ORDER BY id").use { st ->
                assertTrue(st.step())
                assertEquals(1L, st.getLong(0))
                assertEquals(12345L, st.getLong(1))
                assertTrue(st.step())
                assertEquals(0L, st.getLong(0))
                assertEquals(12346L, st.getLong(1))
            }
            connection.prepare("SELECT COUNT(*) FROM favorite_details").use { st ->
                assertTrue(st.step())
                assertEquals(1L, st.getLong(0))
            }
            connection.prepare("SELECT COUNT(*) FROM favorite_images").use { st ->
                assertTrue(st.step())
                assertEquals(1L, st.getLong(0))
            }
        }
    }

}

private inline fun <T> SQLiteConnection.useConnection(
    block: (SQLiteConnection) -> T
): T {
    try {
        return block(this)
    } finally {
        close()
    }
}
