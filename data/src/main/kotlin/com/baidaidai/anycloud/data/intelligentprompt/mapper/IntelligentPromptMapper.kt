package com.baidaidai.anycloud.data.intelligentprompt.mapper

import com.baidaidai.anycloud.data.intelligentprompt.model.DrinkDto
import com.baidaidai.anycloud.data.intelligentprompt.model.IllegalDto
import com.baidaidai.anycloud.data.intelligentprompt.model.IntelligentPromptDto
import com.baidaidai.anycloud.data.intelligentprompt.model.MeetingDto
import com.baidaidai.anycloud.data.intelligentprompt.model.MovieDto
import com.baidaidai.anycloud.data.intelligentprompt.model.ParcelDto
import com.baidaidai.anycloud.data.intelligentprompt.model.PlaneDto
import com.baidaidai.anycloud.data.intelligentprompt.model.TrainDto
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkBrand
import com.baidaidai.anycloud.domain.intelligentlife.model.DrinkPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IllegalPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.IntelligentPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MeetingPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.MoviePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.ParcelPrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.PlanePrompt
import com.baidaidai.anycloud.domain.intelligentlife.model.TrainPrompt

object IntelligentPromptMapper {

    /** 契约 DTO → 领域模型，when 穷尽密封层级，字段语义一一对齐。 */
    fun IntelligentPromptDto.toIntelligentPrompt(): IntelligentPrompt = when (this) {
        is IllegalDto -> IllegalPrompt
        is MovieDto -> MoviePrompt(
            cinemaName = cinemaName,
            seats = seats,
            showTime = showTime
        )
        is TrainDto -> TrainPrompt(
            trainNumber = number,
            seatAndTime = content
        )
        is PlaneDto -> PlanePrompt(
            airline = brand,
            flightNumber = number,
            seatAndTime = content
        )
        is MeetingDto -> MeetingPrompt(
            meetingName = brand,
            meetingCode = number,
            agendaAndTime = content
        )
        is DrinkDto -> DrinkPrompt(
            // 候选池命中 ?: 保底池兜底，brand 永不为 null
            brand = brand?.let { DrinkBrand.Known(it) }
                ?: DrinkBrand.Generic(brandFallback),
            pickupCode = pickupCode,
            content = content
        )
        is ParcelDto -> ParcelPrompt(
            brand = brand,
            stage = stage,
            number = number
        )
    }

}
