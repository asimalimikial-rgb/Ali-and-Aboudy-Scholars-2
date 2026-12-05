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
 * Adds a durable reset generation independent of the legacy import timestamp.
 * Existing installations start at generation zero; every confirmed reset advances it.
 */
internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE `legacy_progress_snapshots` ADD COLUMN `resetGeneration` INTEGER NOT NULL DEFAULT 0"
        )
    }
}
