package com.vangelnum.wishes.core.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.vangelnum.wishes.features.auth.core.model.User
import com.vangelnum.wishes.features.keylogshistory.data.model.KeyLogsHistory

@Entity(tableName = "key_logs")
data class KeyLogEntity(
    @PrimaryKey
    @ColumnInfo(name = "id") val id: Int,
    @ColumnInfo(name = "key") val key: String,
    @ColumnInfo(name = "viewed_at") val viewedAt: String,
    @ColumnInfo(name = "viewer_id") val viewerId: Int,
    @ColumnInfo(name = "viewer_name") val viewerName: String,
    @ColumnInfo(name = "viewer_email") val viewerEmail: String?,
    @ColumnInfo(name = "viewer_avatar_url") val viewerAvatarUrl: String?
)

fun KeyLogEntity.toDomain(): KeyLogsHistory = KeyLogsHistory(
    id = id,
    key = key,
    viewedAt = viewedAt,
    viewer = User(
        id = viewerId,
        name = viewerName,
        email = viewerEmail,
        avatarUrl = viewerAvatarUrl,
        role = "USER",
        coins = 0,
        isEmailVerified = true
    )
)

fun KeyLogsHistory.toEntity(): KeyLogEntity = KeyLogEntity(
    id = id,
    key = key,
    viewedAt = viewedAt,
    viewerId = viewer.id,
    viewerName = viewer.name,
    viewerEmail = viewer.email,
    viewerAvatarUrl = viewer.avatarUrl
)
