package com.doxart.auraapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.doxart.auraapp.data.AuraPost
import com.doxart.auraapp.data.AuraStory
import com.doxart.auraapp.data.AuraUser
import com.doxart.auraapp.data.formatCompactCount
import com.doxart.auraapp.ui.icons.SocialIcons
import com.doxart.aurakit.components.button.AuraButton
import com.doxart.aurakit.components.button.AuraButtonSize
import com.doxart.aurakit.components.button.AuraButtonVariant
import com.doxart.aurakit.components.button.AuraIconButton
import com.doxart.aurakit.components.foundation.auraTouchBounce
import com.doxart.aurakit.components.popup.AuraPopupBox
import com.doxart.aurakit.components.popup.AuraPopupHorizontalAlignment
import com.doxart.aurakit.components.popup.AuraPopupMenuItem
import com.doxart.aurakit.components.popup.AuraPopupPlacement
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun AuraUserAvatar(
    user: AuraUser,
    size: Dp = 44.dp,
    showStoryRing: Boolean = false,
    isStorySeen: Boolean = false,
    showAddBadge: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = AuraTheme.colors
    val ringWidth = if (size >= 60.dp) 2.5.dp else 2.dp
    val ringGap = if (size >= 60.dp) 3.dp else 2.dp

    val ringBrush = when {
        !showStoryRing -> null
        isStorySeen -> Brush.linearGradient(
            listOf(colors.outlineVariant, colors.outline)
        )
        else -> Brush.linearGradient(
            listOf(colors.textPrimary, colors.textSecondary, colors.textPrimary)
        )
    }

    val containerModifier = modifier
        .let { if (onClick != null) it.auraTouchBounce(scaleTarget = 1.06f).clickable(onClick = onClick) else it }

    Box(modifier = containerModifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .let {
                    if (ringBrush != null) {
                        it.border(ringWidth, ringBrush, CircleShape).padding(ringWidth + ringGap)
                    } else {
                        it.border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), CircleShape)
                    }
                }
                .clip(CircleShape)
                .background(colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (user.avatarPhoto != null) {
                Image(
                    painter = painterResource(user.avatarPhoto.resource),
                    contentDescription = user.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = user.initials,
                    style = AuraTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
        }

        if (showAddBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(colors.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AuraIcons.Plus,
                    contentDescription = "Add story",
                    tint = colors.onPrimary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun AuraStoriesStrip(
    stories: List<AuraStory>,
    currentUserId: String,
    onStoryClick: (AuraStory) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = spacing.base, vertical = spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(stories, key = { it.user.id }) { story ->
            val isMe = story.user.id == currentUserId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(72.dp)
            ) {
                AuraUserAvatar(
                    user = story.user,
                    size = 68.dp,
                    showStoryRing = true,
                    isStorySeen = story.isSeen,
                    showAddBadge = isMe,
                    onClick = { onStoryClick(story) }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isMe) "Your Story" else story.user.handle.substringBefore('.'),
                    style = AuraTheme.typography.labelSmall,
                    color = if (story.isSeen) colors.textMuted else colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AuraPostCard(
    post: AuraPost,
    isOwnPost: Boolean,
    onLikeToggle: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onFollowToggle: () -> Unit,
    onDeleteRequest: () -> Unit,
    onCopyLink: () -> Unit,
    onAuthorClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing
    val shapes = AuraTheme.shapes
    val scope = rememberCoroutineScope()

    var showMenu by remember { mutableStateOf(false) }
    var expandCaption by remember { mutableStateOf(false) }
    val heartBurstScale = remember { Animatable(0f) }
    val heartBurstAlpha = remember { Animatable(0f) }

    val likeScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.10f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "likeScale"
    )

    val pagerState = rememberPagerState(pageCount = { post.slides.size.coerceAtLeast(1) })

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.md),
        shape = shapes.xl,
        color = colors.surface,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Post Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.md, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuraUserAvatar(
                    user = post.author,
                    size = 38.dp,
                    showStoryRing = true,
                    isStorySeen = false,
                    onClick = onAuthorClick
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onAuthorClick)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.author.handle,
                            style = AuraTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (post.author.isVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = SocialIcons.Verified,
                                contentDescription = "Verified",
                                tint = colors.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    if (post.location.isNotBlank()) {
                        Text(
                            text = post.location,
                            style = AuraTheme.typography.caption,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!isOwnPost && !post.author.isFollowing) {
                    AuraButton(
                        onClick = onFollowToggle,
                        text = "Follow",
                        variant = AuraButtonVariant.Secondary,
                        size = AuraButtonSize.Small,
                        elevated = false
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }

                AuraPopupBox(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    placement = AuraPopupPlacement.Bottom,
                    horizontalAlignment = AuraPopupHorizontalAlignment.End,
                    popupContent = {
                        AuraPopupMenuItem(
                            title = if (post.isBookmarked) "Remove from Saved" else "Save post",
                            icon = if (post.isBookmarked) SocialIcons.BookmarkFilled else SocialIcons.BookmarkOutline,
                            onClick = {
                                showMenu = false
                                onBookmarkToggle()
                            }
                        )
                        AuraPopupMenuItem(
                            title = "Copy link",
                            icon = SocialIcons.PaperPlane,
                            onClick = {
                                showMenu = false
                                onCopyLink()
                            }
                        )
                        if (!isOwnPost) {
                            AuraPopupMenuItem(
                                title = if (post.author.isFollowing) "Unfollow" else "Follow",
                                icon = SocialIcons.Person,
                                onClick = {
                                    showMenu = false
                                    onFollowToggle()
                                }
                            )
                        } else {
                            AuraPopupMenuItem(
                                title = "Delete post",
                                icon = AuraIcons.Trash,
                                iconTint = colors.error,
                                textColor = colors.error,
                                onClick = {
                                    showMenu = false
                                    onDeleteRequest()
                                }
                            )
                        }
                    }
                ) {
                    AuraIconButton(
                        onClick = { showMenu = true },
                        icon = SocialIcons.MoreHorizontal,
                        contentDescription = "Options",
                        elevated = false,
                        size = 36.dp,
                        iconPadding = 8.dp,
                        shape = CircleShape,
                        containerColor = Color.Transparent,
                        contentColor = colors.textSecondary
                    )
                }
            }

            // Photo Carousel Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .aspectRatio(0.96f)
                    .clip(shapes.lg)
                    .background(colors.surfaceVariant)
                    .pointerInput(post.id) {
                        detectTapGestures(
                            onDoubleTap = {
                                onDoubleTapLike()
                                scope.launch {
                                    heartBurstScale.snapTo(0.45f)
                                    heartBurstAlpha.snapTo(1f)
                                    heartBurstScale.animateTo(
                                        targetValue = 1.18f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                    delay(260)
                                    heartBurstAlpha.animateTo(0f, tween(240))
                                }
                            }
                        )
                    }
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val slide = post.slides[page]
                    Image(
                        painter = painterResource(slide.photo.resource),
                        contentDescription = slide.photo.title,
                        contentScale = ContentScale.Crop,
                        colorFilter = slide.filter.toColorFilter(),
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Multi-photo counter badge
                if (post.slides.size > 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(shapes.pill)
                            .background(Color.Black.copy(alpha = 0.56f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1}/${post.slides.size}",
                            style = AuraTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Category chip badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(shapes.pill)
                        .background(Color.Black.copy(alpha = 0.44f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = post.category,
                        style = AuraTheme.typography.caption,
                        color = Color.White.copy(alpha = 0.94f),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Double-tap heart burst overlay
                if (heartBurstAlpha.value > 0.01f) {
                    Icon(
                        imageVector = SocialIcons.HeartFilled,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(94.dp)
                            .graphicsLayer {
                                scaleX = heartBurstScale.value
                                scaleY = heartBurstScale.value
                                alpha = heartBurstAlpha.value
                            }
                    )
                }
            }

            // Carousel Indicator Dots
            if (post.slides.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(post.slides.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(5.dp)
                                .width(if (active) 16.dp else 5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) colors.primary
                                    else colors.outlineVariant
                                )
                        )
                    }
                }
            }

            // Action Row — Clean Flat AuraKit Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!post.hideLikeCount) {
                    AuraButton(
                        onClick = onLikeToggle,
                        text = formatCompactCount(post.likesCount),
                        leadingIcon = if (post.isLiked) SocialIcons.HeartFilled else SocialIcons.HeartOutline,
                        variant = AuraButtonVariant.Ghost,
                        size = AuraButtonSize.Small,
                        shape = shapes.pill,
                        elevated = false,
                        contentColor = if (post.isLiked) Color(0xFFFF3B6B) else colors.textPrimary,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.scale(likeScale)
                    )
                } else {
                    AuraIconButton(
                        onClick = onLikeToggle,
                        icon = if (post.isLiked) SocialIcons.HeartFilled else SocialIcons.HeartOutline,
                        contentDescription = "Like",
                        elevated = false,
                        size = 38.dp,
                        iconPadding = 9.dp,
                        shape = CircleShape,
                        containerColor = Color.Transparent,
                        contentColor = if (post.isLiked) Color(0xFFFF3B6B) else colors.textPrimary,
                        modifier = Modifier.scale(likeScale)
                    )
                }

                if (!post.commentsDisabled) {
                    if (post.comments.isNotEmpty()) {
                        AuraButton(
                            onClick = onCommentClick,
                            text = post.comments.size.toString(),
                            leadingIcon = SocialIcons.Comment,
                            variant = AuraButtonVariant.Ghost,
                            size = AuraButtonSize.Small,
                            shape = shapes.pill,
                            elevated = false,
                            contentColor = colors.textPrimary,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        )
                    } else {
                        AuraIconButton(
                            onClick = onCommentClick,
                            icon = SocialIcons.Comment,
                            contentDescription = "Comments",
                            elevated = false,
                            size = 38.dp,
                            iconPadding = 9.dp,
                            shape = CircleShape,
                            containerColor = Color.Transparent,
                            contentColor = colors.textPrimary
                        )
                    }
                }

                AuraIconButton(
                    onClick = onShareClick,
                    icon = SocialIcons.PaperPlane,
                    contentDescription = "Share",
                    elevated = false,
                    size = 38.dp,
                    iconPadding = 9.dp,
                    shape = CircleShape,
                    containerColor = Color.Transparent,
                    contentColor = colors.textPrimary
                )

                Spacer(modifier = Modifier.weight(1f))

                AuraIconButton(
                    onClick = onBookmarkToggle,
                    icon = if (post.isBookmarked) SocialIcons.BookmarkFilled else SocialIcons.BookmarkOutline,
                    contentDescription = "Save",
                    elevated = false,
                    size = 38.dp,
                    iconPadding = 9.dp,
                    shape = CircleShape,
                    containerColor = Color.Transparent,
                    contentColor = if (post.isBookmarked) colors.primary else colors.textPrimary
                )
            }

            // Caption + Tags + Comments Hint
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.md)
                    .padding(bottom = spacing.md)
            ) {
                val annotatedCaption = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.textPrimary)) {
                        append(post.author.handle)
                    }
                    append("  ")
                    withStyle(SpanStyle(color = colors.textPrimary)) {
                        append(post.caption)
                    }
                    if (post.tags.isNotEmpty()) {
                        append(" ")
                        withStyle(SpanStyle(color = colors.primary, fontWeight = FontWeight.Medium)) {
                            append(post.tags.joinToString(" "))
                        }
                    }
                }

                Text(
                    text = annotatedCaption,
                    style = AuraTheme.typography.bodyMedium,
                    maxLines = if (expandCaption) 12 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { expandCaption = !expandCaption }
                )

                if (!post.commentsDisabled && post.comments.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (post.comments.size == 1) "View 1 comment" else "View all ${post.comments.size} comments",
                        style = AuraTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.clickable(onClick = onCommentClick)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.timeAgo,
                    style = AuraTheme.typography.caption,
                    color = colors.textMuted
                )
            }
        }
    }
}

@Composable
fun AuraToastBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AuraTheme.colors
    LaunchedEffect(message) {
        if (message != null) {
            delay(2200)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        if (message != null) {
            Surface(
                shape = AuraTheme.shapes.pill,
                color = colors.surfaceElevated,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, colors.outlineVariant.copy(alpha = 0.55f), AuraTheme.shapes.pill)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = AuraIcons.Check,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = message,
                        style = AuraTheme.typography.labelMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
