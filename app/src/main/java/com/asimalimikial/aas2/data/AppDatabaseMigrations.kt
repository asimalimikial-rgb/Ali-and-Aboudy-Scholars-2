package com.asimalimikial.aas2.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Additive migration: legacy attempts remain intact and receive null snapshot
 * fields because their original answer/content metadata was not persisted.
 */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `learning_attempts` ADD COLUMN `contentPackId` TEXT")
        db.execSQL("ALTER TABLE `learning_attempts` ADD COLUMN `contentPackVersion` TEXT")
        db.execSQL("ALTER TABLE `learning_attempts` ADD COLUMN `selectedOptionId` TEXT")
        db.execSQL("ALTER TABLE `learning_attempts` ADD COLUMN `feedbackText` TEXT")
    }
}


/**
 * Stores the former WebView aggregate in a dedicated Room row. No old attempts
 * are deleted or rewritten; their IDs are captured in the snapshot baseline.
 */
internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `legacy_progress_snapshots` (" +
                "`learnerId` TEXT NOT NULL, " +
                "`answered` INTEGER NOT NULL, " +
                "`correct` INTEGER NOT NULL, " +
                "`bestStreak` INTEGER NOT NULL, " +
                "`attempts` INTEGER NOT NULL, " +
                "`seenJson` TEXT NOT NULL, " +
                "`needsReviewJson` TEXT NOT NULL, " +
                "`baselineAttemptIdsJson` TEXT NOT NULL, " +
                "`importedAtEpochMillis` INTEGER NOT NULL, " +
                "PRIMARY KEY(`learnerId`), " +
                "FOREIGN KEY(`learnerId`) REFERENCES `learner_profiles`(`learnerId`) " +
                "ON UPDATE NO ACTION ON DELETE RESTRICT)"
        )
        db.execSQL(
            "ALTER TABLE `learning_attempts` ADD COLUMN `isFinalAttempt` INTEGER NOT NULL DEFAULT 1"
        )
    }
}

/**
 * Downgrade for a separately built v2 recovery binary that explicitly registers
 * this migration. The already-released v2 binary does not contain this migration,
 * so reinstalling that binary over a v3 database is not a supported rollback.
 * The v3-only aggregate table is dropped so a later 2→3 upgrade can re-import it.
 */
internal val MIGRATION_3_2 = object : Migration(3, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS `legacy_progress_snapshots`")
        db.execSQL(
            "CREATE TABLE `learning_attempts_v2` (" +
                "`attemptId` TEXT NOT NULL, " +
                "`learnerId` TEXT NOT NULL, " +
                "`activityId` TEXT NOT NULL, " +
                "`skillId` TEXT NOT NULL, " +
                "`isCorrect` INTEGER, " +
                "`usedHint` INTEGER NOT NULL, " +
                "`createdAtEpochMillis` INTEGER NOT NULL, " +
                "`contentPackId` TEXT, " +
                "`contentPackVersion` TEXT, " +
                "`selectedOptionId` TEXT, " +
                "`feedbackText` TEXT, " +
                "PRIMARY KEY(`attemptId`), " +
                "FOREIGN KEY(`learnerId`) REFERENCES `learner_profiles`(`learnerId`) " +
                "ON UPDATE NO ACTION ON DELETE RESTRICT)"
        )
        db.execSQL(
            "INSERT INTO `learning_attempts_v2` (" +
                "`attemptId`, `learnerId`, `activityId`, `skillId`, `isCorrect`, " +
                "`usedHint`, `createdAtEpochMillis`, `contentPackId`, " +
                "`contentPackVersion`, `selectedOptionId`, `feedbackText`) " +
                "SELECT `attemptId`, `learnerId`, `activityId`, `skillId`, `isCorrect`, " +
                "`usedHint`, `createdAtEpochMillis`, `contentPackId`, " +
                "`contentPackVersion`, `selectedOptionId`, `feedbackText` " +
                "FROM `learning_attempts`"
        )
        db.execSQL("DROP TABLE `learning_attempts`")
        db.execSQL("ALTER TABLE `learning_attempts_v2` RENAME TO `learning_attempts`")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learning_attempts_learnerId` ON `learning_attempts` (`learnerId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learning_attempts_skillId` ON `learning_attempts` (`skillId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_learning_attempts_learnerId_createdAtEpochMillis` ON `learning_attempts` (`learnerId`, `createdAtEpochMillis`)")
    }
}
