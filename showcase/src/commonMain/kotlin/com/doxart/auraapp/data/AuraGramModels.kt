package com.doxart.auraapp.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import auraapp.shared.generated.resources.Res
import auraapp.shared.generated.resources.post_alpine
import auraapp.shared.generated.resources.post_architecture
import auraapp.shared.generated.resources.post_bosphorus
import auraapp.shared.generated.resources.post_coffee
import auraapp.shared.generated.resources.post_golden_water
import auraapp.shared.generated.resources.post_minimal_table
import auraapp.shared.generated.resources.post_mist_peaks
import auraapp.shared.generated.resources.post_mono_gallery
import org.jetbrains.compose.resources.DrawableResource

enum class AuraTab(val id: String, val label: String) {
    FEED("feed", "Feed"),
    EXPLORE("explore", "Explore"),
    REELS("reels", "Reels"),
    PROFILE("profile", "Profile")
}

enum class PhotoFilter(val label: String) {
    ORIGINAL("Original"),
    WARM_FILM("Warm Film"),
    NOIR("Noir"),
    COOL_MIST("Cool Mist"),
    VIVID("Vivid");

    fun toColorFilter(): ColorFilter? = when (this) {
        ORIGINAL -> null
        WARM_FILM -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.08f, 0f, 0f, 0f, 8f,
                    0f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 0.90f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        NOIR -> ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(0f) }
        )
        COOL_MIST -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.92f, 0f, 0f, 0f, -4f,
                    0f, 1.01f, 0f, 0f, 4f,
                    0f, 0f, 1.12f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        VIVID -> ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(1.32f) }
        )
    }
}

enum class AuraPhoto(
    val resource: DrawableResource,
    val title: String,
    val category: String
) {
    BOSPHORUS(Res.drawable.post_bosphorus, "Golden Hour Harbor", "City"),
    COFFEE(Res.drawable.post_coffee, "Morning Flat White", "Coffee"),
    ALPINE(Res.drawable.post_alpine, "Alpine Dawn", "Nature"),
    ARCHITECTURE(Res.drawable.post_architecture, "Brutalist Atrium", "Architecture"),
    MONO_GALLERY(Res.drawable.post_mono_gallery, "Light & Concrete", "Architecture"),
    GOLDEN_WATER(Res.drawable.post_golden_water, "Amber Reflections", "City"),
    MINIMAL_TABLE(Res.drawable.post_minimal_table, "Travertine & Shadows", "Coffee"),
    MIST_PEAKS(Res.drawable.post_mist_peaks, "Misty Ridges", "Nature")
}

@Immutable
data class AuraPhotoSlide(
    val photo: AuraPhoto,
    val filter: PhotoFilter = PhotoFilter.ORIGINAL
)

@Immutable
data class AuraUser(
    val id: String,
    val handle: String,
    val displayName: String,
    val bio: String,
    val website: String = "",
    val initials: String,
    val avatarPhoto: AuraPhoto? = null,
    val ringAccentStart: Color,
    val ringAccentEnd: Color,
    val isVerified: Boolean = false,
    val isCloseFriend: Boolean = false,
    val followersCount: Int = 1240,
    val followingCount: Int = 312,
    val isFollowing: Boolean = true
)

@Immutable
data class AuraStorySlide(
    val id: String,
    val photo: AuraPhoto,
    val filter: PhotoFilter = PhotoFilter.ORIGINAL,
    val caption: String,
    val timeAgo: String,
    val locationTag: String? = null
)

@Immutable
data class AuraStory(
    val user: AuraUser,
    val slides: List<AuraStorySlide>,
    val isSeen: Boolean = false
)

@Immutable
data class AuraComment(
    val id: String,
    val author: AuraUser,
    val text: String,
    val timeAgo: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)

@Immutable
data class AuraPost(
    val id: String,
    val author: AuraUser,
    val location: String,
    val slides: List<AuraPhotoSlide>,
    val caption: String,
    val tags: List<String>,
    val timeAgo: String,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val comments: List<AuraComment> = emptyList(),
    val hideLikeCount: Boolean = false,
    val commentsDisabled: Boolean = false,
    val category: String = "City"
)

@Immutable
data class AuraReel(
    val id: String,
    val author: AuraUser,
    val photo: AuraPhoto,
    val filter: PhotoFilter = PhotoFilter.ORIGINAL,
    val caption: String,
    val audioName: String,
    val likesCount: Int,
    val commentsCount: Int,
    val sharesCount: Int,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false
)

enum class NotificationType {
    LIKE, COMMENT, FOLLOW, MENTION
}

@Immutable
data class AuraNotification(
    val id: String,
    val actor: AuraUser,
    val type: NotificationType,
    val message: String,
    val timeAgo: String,
    val previewPhoto: AuraPhoto? = null,
    val isUnread: Boolean = true
)

@Immutable
data class AuraDirectMessage(
    val id: String,
    val fromMe: Boolean,
    val text: String,
    val timeAgo: String
)

@Immutable
data class AuraConversation(
    val id: String,
    val peer: AuraUser,
    val lastTime: String,
    val unreadCount: Int = 0,
    val isMuted: Boolean = false,
    val messages: List<AuraDirectMessage>
)

@Immutable
data class StoryHighlight(
    val id: String,
    val title: String,
    val coverPhoto: AuraPhoto,
    val filter: PhotoFilter = PhotoFilter.ORIGINAL
)

fun formatCompactCount(value: Int): String {
    return when {
        value >= 1_000_000 -> "${(value / 100_000) / 10.0}M"
        value >= 10_000 -> "${value / 1000}K"
        value >= 1_000 -> {
            val thousands = value / 1000
            val remainder = (value % 1000) / 100
            if (remainder == 0) "${thousands}K" else "${thousands}.${remainder}K"
        }
        else -> value.toString()
    }
}
