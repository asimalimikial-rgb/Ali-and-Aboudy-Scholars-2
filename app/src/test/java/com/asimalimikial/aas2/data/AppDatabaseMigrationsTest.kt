package com.asimalimikial.aas2.data

import androidx.sqlite.db.SupportSQLiteDatabase
import java.lang.reflect.Proxy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppDatabaseMigrationsTest {
    @Test
    fun migrationAddsOnlyNullableSnapshotColumnsWithoutDroppingLegacyRows() {
        val executedSql = mutableListOf<String>()
        val database = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args?.firstOrNull() is String) {
                executedSql += args[0] as String
            }
            null
        } as SupportSQLiteDatabase

        assertEquals(1, MIGRATION_1_2.startVersion)
        assertEquals(2, MIGRATION_1_2.endVersion)

        MIGRATION_1_2.migrate(database)

        assertEquals(
            listOf(
                "ALTER TABLE `learning_attempts` ADD COLUMN `contentPackId` TEXT",
                "ALTER TABLE `learning_attempts` ADD COLUMN `contentPackVersion` TEXT",
                "ALTER TABLE `learning_attempts` ADD COLUMN `selectedOptionId` TEXT",
                "ALTER TABLE `learning_attempts` ADD COLUMN `feedbackText` TEXT"
            ),
            executedSql
        )
        assertTrue(executedSql.all { it.startsWith("ALTER TABLE") })
        assertTrue(executedSql.all { it.endsWith(" TEXT") })
        assertTrue(executedSql.none { it.contains("DROP TABLE", ignoreCase = true) })
    }    
    @Test
    fun migration2To3AddsDedicatedLegacySnapshotWithoutDroppingAttempts() {
        val executedSql = mutableListOf<String>()
        val database = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args?.firstOrNull() is String) {
                executedSql += args[0] as String
            }
            null
        } as SupportSQLiteDatabase

        assertEquals(2, MIGRATION_2_3.startVersion)
        assertEquals(3, MIGRATION_2_3.endVersion)
        MIGRATION_2_3.migrate(database)

        assertEquals(2, executedSql.size)
        assertTrue(executedSql[0].contains("CREATE TABLE IF NOT EXISTS `legacy_progress_snapshots`"))
        assertTrue(executedSql[0].contains("`baselineAttemptIdsJson` TEXT NOT NULL"))
        assertTrue(executedSql[0].contains("ON DELETE RESTRICT"))
        assertEquals("ALTER TABLE `learning_attempts` ADD COLUMN `isFinalAttempt` INTEGER NOT NULL DEFAULT 1", executedSql[1])
        assertTrue(executedSql.none { it.contains("DROP TABLE", ignoreCase = true) })
        assertTrue(executedSql.none { it.contains("DELETE FROM learning_attempts", ignoreCase = true) })
    }


    @Test
    fun migration3To2PreservesAttemptRowsAndRemovesOnlyV3SnapshotState() {
        val executedSql = mutableListOf<String>()
        val database = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args?.firstOrNull() is String) {
                executedSql += args[0] as String
            }
            null
        } as SupportSQLiteDatabase

        assertEquals(3, MIGRATION_3_2.startVersion)
        assertEquals(2, MIGRATION_3_2.endVersion)
        MIGRATION_3_2.migrate(database)

        assertTrue(executedSql.first().contains("DROP TABLE IF EXISTS `legacy_progress_snapshots`"))
        assertTrue(executedSql.any { it.contains("CREATE TABLE `learning_attempts_v2`") })
        val copySql = executedSql.first { it.startsWith("INSERT INTO `learning_attempts_v2`") }
        assertTrue(copySql.contains("SELECT `attemptId`"))
        assertTrue(copySql.contains("`feedbackText`"))
        assertTrue(!copySql.contains("`isFinalAttempt`"))
        assertTrue(executedSql.any { it.contains("ALTER TABLE `learning_attempts_v2` RENAME TO `learning_attempts`") })
        assertEquals(3, executedSql.count { it.startsWith("CREATE INDEX IF NOT EXISTS") })
    }

}
