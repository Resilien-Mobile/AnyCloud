package com.baidaidai.anycloud.data.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migration2To3 : Migration(2, 3) {

    override fun migrate(
        db: SupportSQLiteDatabase
    ) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `IntelligentPromptEntity` (
                `unixTimeStamp` INTEGER NOT NULL,
                `promptType` TEXT NOT NULL,
                `cinemaName` TEXT,
                `seats` TEXT,
                `showTime` TEXT,
                `trainNumber` TEXT,
                `airline` TEXT,
                `flightNumber` TEXT,
                `seatAndTime` TEXT,
                `meetingName` TEXT,
                `meetingCode` TEXT,
                `agendaAndTime` TEXT,
                `knownDrinkBrand` TEXT,
                `drinkCategory` TEXT,
                `pickupCode` TEXT,
                `drinkContent` TEXT,
                `parcelBrand` TEXT,
                `parcelStage` TEXT,
                `parcelPickupCode` TEXT,
                `parcelTrackingNo` TEXT,
                PRIMARY KEY(`unixTimeStamp`)
            )
            """.trimIndent()
        )

    }

}
