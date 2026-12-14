package com.baidaidai.anycloud.data.intelligentprompt.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class IntelligentPromptEntity(
    @PrimaryKey
    val unixTimeStamp: Long,
    val promptType: String,
    val cinemaName: String? = null,
    val seats: String? = null,
    val showTime: String? = null,
    val trainNumber: String? = null,
    val airline: String? = null,
    val flightNumber: String? = null,
    val seatAndTime: String? = null,
    val meetingName: String? = null,
    val meetingCode: String? = null,
    val agendaAndTime: String? = null,
    val knownDrinkBrand: String? = null,
    val drinkCategory: String? = null,
    val pickupCode: String? = null,
    val drinkContent: String? = null,
    val parcelBrand: String? = null,
    val parcelStage: String? = null,
    val parcelPickupCode: String? = null,
    val parcelTrackingNo: String? = null
)
