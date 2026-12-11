package com.emreuyar.pattern.data.local.db

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks the exported schemas against the database. Once the app is released, every new version
 * adds a test here that creates the database in the version before, fills it, migrates it with
 * [MigrationTestHelper.runMigrationsAndValidate] and checks that no data was lost.
 */
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDataBase::class.java)

    @After
    fun deleteDatabase() {
        context.deleteDatabase(TestDatabase)
    }

    @Test
    fun theExportedSchemaMatchesTheDatabase() {
        helper.createDatabase(TestDatabase, LatestVersion).close()

        // Room refuses to open a database whose schema differs from the one it was built for.
        Room.databaseBuilder(context, AppDataBase::class.java, TestDatabase).build().apply {
            openHelper.writableDatabase
            close()
        }
    }

    private companion object {
        const val TestDatabase = "migration-test"
        const val LatestVersion = 1
    }
}
