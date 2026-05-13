package com.vangelnum.wishes.core.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.vangelnum.wishes.features.auth.core.model.User
import com.vangelnum.wishes.features.home.getwish.data.model.Wish

@Entity(tableName = "my_wishes")
data class WishEntity(
    @PrimaryKey
    @ColumnInfo(name = "id") val id: Int,
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "wish_date") val wishDate: String,
    @ColumnInfo(name = "image") val image: String,
    @ColumnInfo(name = "open_date") val openDate: String,
    @ColumnInfo(name = "max_viewers") val maxViewers: Int?,
    @ColumnInfo(name = "is_blurred") val isBlurred: Boolean,
    @ColumnInfo(name = "cost") val cost: Int,
    @ColumnInfo(name = "author_id") val authorId: Int? = null,
    @ColumnInfo(name = "author_name") val authorName: String? = null,
    @ColumnInfo(name = "author_avatar_url") val authorAvatarUrl: String? = null
)

fun WishEntity.toDomain(): Wish = Wish(
    id = id,
    text = text,
    user = User(
        id = authorId ?: 0,
        name = authorName.orEmpty(),
        email = "",
        avatarUrl = authorAvatarUrl,
        role = "USER",
        coins = 0,
        isEmailVerified = true
    ),
    wishDate = wishDate,
    image = image,
    openDate = openDate,
    maxViewers = maxViewers,
    isBlurred = isBlurred,
    cost = cost
)

fun Wish.toEntity(): WishEntity = WishEntity(
    id = id,
    text = text,
    wishDate = wishDate,
    image = image,
    openDate = openDate,
    maxViewers = maxViewers,
    isBlurred = isBlurred,
    cost = cost,
    authorId = user.id,
    authorName = user.name,
    authorAvatarUrl = user.avatarUrl
)
