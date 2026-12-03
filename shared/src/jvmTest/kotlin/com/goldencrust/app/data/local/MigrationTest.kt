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

        // Якщо міграція ручна, замініть emptyList() на listOf(ВАША_МІГРАЦІЯ_1_2)
        helper.runMigrationsAndValidate(2, emptyList()).useConnection { connection ->
            connection.prepare("SELECT name, addedAt FROM favorite_menu_items WHERE id = 1").use { st ->
                assertTrue(st.step())
                assertEquals("Margherita", st.getText(0))
                assertEquals(0L, st.getLong(1))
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
