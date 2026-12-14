package com.baidaidai.anycloud.data.intelligentprompt.mapper

import com.baidaidai.anycloud.data.intelligentprompt.database.IntelligentPromptEntity
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkBrand
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkCategory
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IllegalPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPromptRecord
import com.baidaidai.anycloud.domain.intelligentlife.model.KnownDrinkBrand
import com.baidaidai.anycloud.domain.intelligentlife.model.LifeStyle
import com.baidaidai.anycloud.domain.intelligentlife.model.MeetingPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MoviePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelNumber
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.PlanePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.TrainPrompt

object IntelligentPromptEntityMapper {

    fun IntelligentPromptEntity.toIntelligentPromptRecord(): IntelligentPromptRecord {

        val intelligentPrompt = toIntelligentPrompt()
        val record = IntelligentPromptRecord(
            id = unixTimeStamp,
            prompt = intelligentPrompt
        )

        return record

    }

    fun IntelligentPrompt.toIntelligentPromptEntity(
        unixTimeStamp: Long
    ): IntelligentPromptEntity {

        val entity = when (this) {
            IllegalPrompt -> IntelligentPromptEntity(
                unixTimeStamp = unixTimeStamp,
                promptType = "ILLEGAL"
            )
            is MoviePrompt -> IntelligentPromptEntity(
                unixTimeStamp = unixTimeStamp,
                promptType = LifeStyle.MOVIE.name,
                cinemaName = cinemaName,
                seats = seats?.joinToString(separator = ","),
                showTime = showTime
            )
            is TrainPrompt -> IntelligentPromptEntity(
                unixTimeStamp = unixTimeStamp,
                promptType = LifeStyle.TRAIN.name,
                trainNumber = trainNumber,
                seatAndTime = seatAndTime
            )
            is PlanePrompt -> IntelligentPromptEntity(
                unixTimeStamp = unixTimeStamp,
                promptType = LifeStyle.PLANE.name,
                airline = airline,
                flightNumber = flightNumber,
                seatAndTime = seatAndTime
            )
            is MeetingPrompt -> IntelligentPromptEntity(
                unixTimeStamp = unixTimeStamp,
                promptType = LifeStyle.MEETING.name,
                meetingName = meetingName,
                meetingCode = meetingCode,
                agendaAndTime = agendaAndTime
            )
            is DrinkPrompt -> IntelligentPromptEntity(
                unixTimeStamp = unixTimeStamp,
                promptType = LifeStyle.DRINK.name,
                knownDrinkBrand = (brand as? DrinkBrand.Known)?.name?.name,
                drinkCategory = (brand as? DrinkBrand.Generic)?.category?.name,
                pickupCode = pickupCode,
                drinkContent = content
            )
            is ParcelPrompt -> IntelligentPromptEntity(
                unixTimeStamp = unixTimeStamp,
                promptType = LifeStyle.PARCEL.name,
                parcelBrand = brand,
                parcelStage = stage,
                parcelPickupCode = (number as? ParcelNumber.PickupCode)?.raw,
                parcelTrackingNo = (number as? ParcelNumber.TrackingNo)?.raw
            )
        }

        return entity

    }

    fun IntelligentPromptEntity.toIntelligentPrompt(): IntelligentPrompt {

        val intelligentPrompt = when (promptType) {
            "ILLEGAL" -> IllegalPrompt
            LifeStyle.MOVIE.name -> MoviePrompt(
                cinemaName = cinemaName,
                seats = seats?.let { seatText ->
                    if (seatText.isEmpty()) {
                        emptyList()
                    } else {
                        seatText.split(delimiters = charArrayOf(','))
                    }
                },
                showTime = showTime
            )
            LifeStyle.TRAIN.name -> TrainPrompt(
                trainNumber = trainNumber,
                seatAndTime = seatAndTime
            )
            LifeStyle.PLANE.name -> PlanePrompt(
                airline = airline,
                flightNumber = flightNumber,
                seatAndTime = seatAndTime
            )
            LifeStyle.MEETING.name -> MeetingPrompt(
                meetingName = meetingName,
                meetingCode = meetingCode,
                agendaAndTime = agendaAndTime
            )
            LifeStyle.DRINK.name -> {

                val brand = if (knownDrinkBrand != null) {
                    DrinkBrand.Known(
                        name = enumValueOf<KnownDrinkBrand>(name = knownDrinkBrand)
                    )
                } else {
                    DrinkBrand.Generic(
                        category = enumValueOf<DrinkCategory>(
                            name = requireNotNull(value = drinkCategory)
                        )
                    )
                }

                DrinkPrompt(
                    brand = brand,
                    pickupCode = pickupCode,
                    content = drinkContent
                )

            }
            LifeStyle.PARCEL.name -> {

                val number = when {
                    parcelPickupCode != null -> ParcelNumber.PickupCode(raw = parcelPickupCode)
                    parcelTrackingNo != null -> ParcelNumber.TrackingNo(raw = parcelTrackingNo)
                    else -> null
                }

                ParcelPrompt(
                    brand = parcelBrand,
                    stage = parcelStage,
                    number = number
                )

            }
            else -> error(message = "Unknown Intelligent Prompt type: $promptType")
        }

        return intelligentPrompt

    }

}
