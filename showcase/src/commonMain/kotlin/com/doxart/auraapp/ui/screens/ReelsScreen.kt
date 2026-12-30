package com.doxart.auraapp.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.doxart.auraapp.data.AuraGramState
import com.doxart.auraapp.data.AuraReel
import com.doxart.auraapp.data.formatCompactCount
import com.doxart.auraapp.ui.components.AuraUserAvatar
import com.doxart.auraapp.ui.icons.SocialIcons
import com.doxart.aurakit.components.button.AuraButton
import com.doxart.aurakit.components.button.AuraButtonSize
import com.doxart.aurakit.components.button.AuraButtonVariant
import com.doxart.aurakit.components.button.AuraGlassButton
import com.doxart.aurakit.theme.AuraTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun ReelsScreen(
    state: AuraGramState,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { state.reels.size.coerceAtLeast(1) })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val reel = state.reels[page]
            ReelPageCard(
                reel = reel,
                isMuted = state.isReelsMuted,
                isActive = pagerState.currentPage == page,
                onToggleLike = { state.toggleReelLike(reel.id) },
                onDoubleTapLike = { state.toggleReelLike(reel.id, forceLikeOnly = true) },
                onToggleBookmark = { state.toggleReelBookmark(reel.id) },
                onToggleMute = { state.isReelsMuted = !state.isReelsMuted },
                onFollowToggle = { state.toggleFollowUser(reel.author.id) },
                onCommentClick = {
                    val linkedPost = state.posts.firstOrNull { it.author.id == reel.author.id }
                        ?: state.posts.firstOrNull()
                    if (linkedPost != null) {
                        state.activeCommentsPostId = linkedPost.id
                    }
                },
                onShareClick = {
                    val linkedPost = state.posts.firstOrNull { it.author.id == reel.author.id }
                        ?: state.posts.firstOrNull()
                    if (linkedPost != null) {
                        state.activeSharePostId = linkedPost.id
                    }
                }
            )
        }

        // Top Reels Header Overlay
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Reels",
                style = AuraTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            AuraGlassButton(
                onClick = { state.showCreatePostSheet = true },
                shape = CircleShape,
                backgroundColor = Color.Black.copy(alpha = 0.35f),
                contentColor = Color.White,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = SocialIcons.Camera,
                    contentDescription = "Create Reel",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ReelPageCard(
    reel: AuraReel,
    isMuted: Boolean,
    isActive: Boolean,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleMute: () -> Unit,
    onFollowToggle: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val heartScale = remember { Animatable(0f) }
    val heartAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "reelMotion")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.02f,
        targetValue = 1.13f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenBurns"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(reel.id) {
                detectTapGestures(
                    onTap = { onToggleMute() },
                    onDoubleTap = {
                        onDoubleTapLike()
                        scope.launch {
                            heartScale.snapTo(0.4f)
                            heartAlpha.snapTo(1f)
                            heartScale.animateTo(
                                1.2f,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                            delay(240)
                            heartAlpha.animateTo(0f, tween(220))
                        }
                    }
                )
            }
    ) {
        Image(
            painter = painterResource(reel.photo.resource),
            contentDescription = reel.caption,
            contentScale = ContentScale.Crop,
            colorFilter = reel.filter.toColorFilter(),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = if (isActive) kenBurnsScale else 1.02f
                    scaleX = s
                    scaleY = s
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.42f),
                        0.28f to Color.Transparent,
                        0.58f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.84f)
                    )
                )
        )

        if (heartAlpha.value > 0.01f) {
            Icon(
                imageVector = SocialIcons.HeartFilled,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(102.dp)
                    .graphicsLayer {
                        scaleX = heartScale.value
                        scaleY = heartScale.value
                        alpha = heartAlpha.value
                    }
            )
        }

        // Right-side AuraGlassButton Action Rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 122.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ReelGlassAction(
                icon = if (reel.isLiked) SocialIcons.HeartFilled else SocialIcons.HeartOutline,
                label = formatCompactCount(reel.likesCount),
                tint = if (reel.isLiked) Color(0xFFFF3B6B) else Color.White,
                onClick = onToggleLike
            )
            ReelGlassAction(
                icon = SocialIcons.Comment,
                label = formatCompactCount(reel.commentsCount),
                tint = Color.White,
                onClick = onCommentClick
            )
            ReelGlassAction(
                icon = SocialIcons.PaperPlane,
                label = formatCompactCount(reel.sharesCount),
                tint = Color.White,
                onClick = onShareClick
            )
            ReelGlassAction(
                icon = if (reel.isBookmarked) SocialIcons.BookmarkFilled else SocialIcons.BookmarkOutline,
                label = "Save",
                tint = if (reel.isBookmarked) AuraTheme.colors.primary else Color.White,
                onClick = onToggleBookmark
            )
            ReelGlassAction(
                icon = if (isMuted) SocialIcons.VolumeOff else SocialIcons.VolumeOn,
                label = if (isMuted) "Muted" else "Sound",
                tint = Color.White,
                onClick = onToggleMute
            )
        }

        // Bottom-left Creator + Caption + Audio Pill
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.76f)
                .padding(start = 18.dp, bottom = 122.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AuraUserAvatar(
                    user = reel.author,
                    size = 38.dp,
                    showStoryRing = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = reel.author.handle,
                    style = AuraTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (reel.author.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = SocialIcons.Verified,
                        contentDescription = null,
                        tint = AuraTheme.colors.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                AuraButton(
                    onClick = onFollowToggle,
                    text = if (reel.author.isFollowing) "Following" else "Follow",
                    variant = if (reel.author.isFollowing) AuraButtonVariant.Glass else AuraButtonVariant.Primary,
                    size = AuraButtonSize.Small
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = reel.caption,
                style = AuraTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.94f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .clip(AuraTheme.shapes.pill)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.20f), AuraTheme.shapes.pill)
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = SocialIcons.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = reel.audioName,
                    style = AuraTheme.typography.caption,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ReelGlassAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AuraGlassButton(
            onClick = onClick,
            shape = CircleShape,
            backgroundColor = Color.Black.copy(alpha = 0.36f),
            contentColor = tint,
            modifier = Modifier.size(46.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = AuraTheme.typography.caption,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
    }
}
