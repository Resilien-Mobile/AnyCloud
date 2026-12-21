package com.baidaidai.anycloud.data.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration3To4 : Migration(3, 4) {

    override fun migrate(
        db: SupportSQLiteDatabase
    ) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `AssistantProviderEntity` (
                `assistantProvider` TEXT NOT NULL,
                `apiKey` TEXT,
                `modelName` TEXT NOT NULL,
                PRIMARY KEY(`assistantProvider`)
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            INSERT OR IGNORE INTO `AssistantProviderEntity`
                (`assistantProvider`, `apiKey`, `modelName`)
            VALUES
                ('LOCALLY', NULL, 'Local'),
                ('OPEN_AI', NULL, 'gpt-5.4-mini'),
                ('DEEP_SEEK', NULL, 'deepseek-flash')
            """.trimIndent()
        )
    }
}
