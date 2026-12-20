package com.baidaidai.anycloud.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.baidaidai.anycloud.data.clipboard.database.GroupDao
import com.baidaidai.anycloud.data.clipboard.database.GroupEntity
import com.baidaidai.anycloud.data.clipboard.database.LogDao
import com.baidaidai.anycloud.data.clipboard.database.LogEntity
import com.baidaidai.anycloud.data.clipboard.database.PolicyDao
import com.baidaidai.anycloud.data.clipboard.database.PolicyEntity
import com.baidaidai.anycloud.data.dailycount.database.DailyCountDao
import com.baidaidai.anycloud.data.dailycount.database.DailyCountEntity
import com.baidaidai.anycloud.data.dailytrack.database.DailyTrackDao
import com.baidaidai.anycloud.data.dailytrack.database.DailyTrackEntity
import com.baidaidai.anycloud.data.intelligentprompt.database.AssistantProviderDao
import com.baidaidai.anycloud.data.intelligentprompt.database.AssistantProviderEntity
import com.baidaidai.anycloud.data.intelligentprompt.database.IntelligentPromptDao
import com.baidaidai.anycloud.data.intelligentprompt.database.IntelligentPromptEntity
import com.baidaidai.anycloud.data.notification.liveupdate.database.LiveUpdateNotificationDAO
import com.baidaidai.anycloud.data.notification.liveupdate.database.LiveUpdateNotificationEntity
import com.baidaidai.anycloud.data.notification.liveupdate.database.LiveUpdateNotificationPositionEntity
import com.baidaidai.anycloud.data.notification.ongoing.database.OngoingNotificationDAO
import com.baidaidai.anycloud.data.notification.ongoing.database.OngoingNotificationEntity

@Database(
    entities = [
        OngoingNotificationEntity::class,
        LiveUpdateNotificationEntity::class,
        LiveUpdateNotificationPositionEntity::class,
        DailyTrackEntity::class,
        DailyCountEntity::class,
        PolicyEntity::class,
        GroupEntity::class,
        LogEntity::class,
        IntelligentPromptEntity::class,
        AssistantProviderEntity::class

        // 其他表
    ],
    version = 3
)
abstract class AnyCloudDataBase: RoomDatabase() {
    abstract fun ongoingNotificationDao(): OngoingNotificationDAO
    abstract fun liveUpdateNotificationDao(): LiveUpdateNotificationDAO
    abstract fun dailyTrackDao(): DailyTrackDao
    abstract fun dailyCountDao(): DailyCountDao
    abstract fun policyDao(): PolicyDao
    abstract fun groupDao(): GroupDao
    abstract fun logDao(): LogDao
    abstract fun intelligentPromptDao(): IntelligentPromptDao
    abstract fun assistantProviderDao(): AssistantProviderDao

    //其他DAO
}
