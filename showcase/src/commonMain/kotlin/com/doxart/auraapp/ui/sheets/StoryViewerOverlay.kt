package com.doxart.auraapp.ui.sheets

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.doxart.auraapp.data.AuraGramState
import com.doxart.auraapp.ui.components.AuraUserAvatar
import com.doxart.auraapp.ui.icons.SocialIcons
import com.doxart.aurakit.components.button.AuraGlassButton
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme
import org.jetbrains.compose.resources.painterResource

@Composable
fun StoryViewerOverlay(
    state: AuraGramState,
    initialUserId: String,
    onDismiss: () -> Unit
) {
    val startIndex = remember(initialUserId) {
        state.stories.indexOfFirst { it.user.id == initialUserId }.coerceAtLeast(0)
    }
    var storyIndex by remember { mutableIntStateOf(startIndex) }
    var slideIndex by remember { mutableIntStateOf(0) }
    var isLiked by remember(storyIndex, slideIndex) { mutableStateOf(false) }

    val currentStory = state.stories.getOrNull(storyIndex) ?: run {
        onDismiss()
        return
    }
    val currentSlide = currentStory.slides.getOrNull(slideIndex) ?: currentStory.slides.first()

    val progress = remember { Animatable(0f) }

    fun goNext() {
        if (slideIndex < currentStory.slides.lastIndex) {
            slideIndex++
        } else if (storyIndex < state.stories.lastIndex) {
            storyIndex++
            slideIndex = 0
        } else {
            onDismiss()
        }
    }

    fun goPrev() {
        if (slideIndex > 0) {
            slideIndex--
        } else if (storyIndex > 0) {
            storyIndex--
            slideIndex = state.stories[storyIndex].slides.lastIndex.coerceAtLeast(0)
        }
    }

    LaunchedEffect(storyIndex, slideIndex) {
        state.markStorySeen(currentStory.user.id)
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 4800, easing = LinearEasing)
        )
        goNext()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(storyIndex, slideIndex) {
                detectTapGestures { offset ->
                    if (offset.x < size.width * 0.34f) {
                        goPrev()
                    } else {
                        goNext()
                    }
                }
            }
    ) {
        Image(
            painter = painterResource(currentSlide.photo.resource),
            contentDescription = currentSlide.caption,
            contentScale = ContentScale.Crop,
            colorFilter = currentSlide.filter.toColorFilter(),
            modifier = Modifier.fillMaxSize()
        )

        // Top & Bottom readability scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.62f),
                        0.24f to Color.Transparent,
                        0.68f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.80f)
                    )
                )
        )

        // Top Progress Bars + Author Header
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                currentStory.slides.forEachIndexed { idx, _ ->
                    val fillFraction = when {
                        idx < slideIndex -> 1f
                        idx == slideIndex -> progress.value
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.32f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fillFraction)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuraUserAvatar(user = currentStory.user, size = 36.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentStory.user.handle,
                            style = AuraTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentSlide.timeAgo,
                            style = AuraTheme.typography.caption,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    if (!currentSlide.locationTag.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = SocialIcons.MapPin,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = currentSlide.locationTag,
                                style = AuraTheme.typography.caption,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                        }
                    }
                }

                AuraGlassButton(
                    onClick = onDismiss,
                    shape = CircleShape,
                    backgroundColor = Color.Black.copy(alpha = 0.35f),
                    contentColor = Color.White,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = AuraIcons.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Bottom Caption + Quick Reactions
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Text(
                text = currentSlide.caption,
                style = AuraTheme.typography.bodyLarge,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(AuraTheme.shapes.pill)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), AuraTheme.shapes.pill)
                        .clickable {
                            state.showToast("Replied to ${currentStory.user.displayName}'s story")
                            onDismiss()
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Reply to ${currentStory.user.displayName.substringBefore(' ')}...",
                        style = AuraTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }

                AuraGlassButton(
                    onClick = {
                        isLiked = !isLiked
                        if (isLiked) state.showToast("Liked story")
                    },
                    shape = CircleShape,
                    backgroundColor = Color.Black.copy(alpha = 0.35f),
                    contentColor = if (isLiked) Color(0xFFFF3B6B) else Color.White,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (isLiked) SocialIcons.HeartFilled else SocialIcons.HeartOutline,
                        contentDescription = "Like",
                        tint = if (isLiked) Color(0xFFFF3B6B) else Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }

                AuraGlassButton(
                    onClick = {
                        state.showToast("Story shared")
                    },
                    shape = CircleShape,
                    backgroundColor = Color.Black.copy(alpha = 0.35f),
                    contentColor = Color.White,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = SocialIcons.PaperPlane,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
