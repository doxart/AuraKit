package com.doxart.auraapp.ui.sheets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.doxart.auraapp.data.AuraGramState
import com.doxart.auraapp.data.AuraPhoto
import com.doxart.auraapp.data.AuraPost
import com.doxart.auraapp.data.NotificationType
import com.doxart.auraapp.data.PhotoFilter
import com.doxart.auraapp.ui.components.AuraPostCard
import com.doxart.auraapp.ui.components.AuraUserAvatar
import com.doxart.auraapp.ui.icons.SocialIcons
import com.doxart.aurakit.components.appbar.AuraPopTopBar
import com.doxart.aurakit.components.button.AuraBarIconButton
import com.doxart.aurakit.components.button.AuraButton
import com.doxart.aurakit.components.button.AuraButtonSize
import com.doxart.aurakit.components.button.AuraButtonVariant
import com.doxart.aurakit.components.button.AuraIconButton
import com.doxart.aurakit.components.chip.AuraSelectableChip
import com.doxart.aurakit.components.foundation.auraTouchBounce
import com.doxart.aurakit.components.input.AuraSearchField
import com.doxart.aurakit.components.input.AuraTextField
import com.doxart.aurakit.components.list.AuraDetailRow
import com.doxart.aurakit.components.list.AuraSettingsItem
import com.doxart.aurakit.components.modal.AuraSheetDialog
import com.doxart.aurakit.components.swipe.AuraSwipeAction
import com.doxart.aurakit.components.swipe.AuraSwipeableCard
import com.doxart.aurakit.components.swipe.AuraSwipeableItem
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme
import org.jetbrains.compose.resources.painterResource

@Composable
private fun AuraSheetCard(
    modifier: Modifier = Modifier,
    containerColor: Color = AuraTheme.colors.surfaceVariant,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = AuraTheme.shapes.xxl,
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = AuraTheme.colors.outlineVariant.copy(alpha = 0.35f),
                    shape = AuraTheme.shapes.xxl
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(AuraTheme.colors.outline.copy(alpha = 0.45f))
                )
            }
            content()
        }
    }
}

@Composable
fun CreatePostSheet(
    state: AuraGramState,
    onDismiss: () -> Unit
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing
    val shapes = AuraTheme.shapes

    var selectedPhoto by remember { mutableStateOf(AuraPhoto.BOSPHORUS) }
    var selectedFilter by remember { mutableStateOf(PhotoFilter.ORIGINAL) }
    var caption by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Doxart Studio") }
    var hideLikes by remember { mutableStateOf(false) }
    var disableComments by remember { mutableStateOf(false) }

    AuraSheetDialog(
        onDismiss = onDismiss,
        maxHeightFraction = 0.92f,
        sheetContainerColor = colors.surfaceVariant
    ) { close ->
        AuraSheetCard(containerColor = colors.surfaceVariant) {
            AuraPopTopBar(
                title = "New Post",
                onBack = close,
                onContinue = {
                    state.publishPost(
                        photo = selectedPhoto,
                        filter = selectedFilter,
                        caption = caption,
                        location = location,
                        hideLikeCount = hideLikes,
                        commentsDisabled = disableComments
                    )
                    close()
                },
                modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 4.dp, bottom = 20.dp)
            ) {
                // Live Photo Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.base)
                        .aspectRatio(1.18f)
                        .clip(shapes.xl)
                        .background(colors.surface)
                ) {
                    Image(
                        painter = painterResource(selectedPhoto.resource),
                        contentDescription = selectedPhoto.title,
                        contentScale = ContentScale.Crop,
                        colorFilter = selectedFilter.toColorFilter(),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(shapes.pill)
                            .background(Color.Black.copy(alpha = 0.56f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${selectedPhoto.title} · ${selectedFilter.label}",
                            style = AuraTheme.typography.caption,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "CHOOSE FROM GALLERY",
                    style = AuraTheme.typography.labelSmall,
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = spacing.base)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.base),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AuraPhoto.entries, key = { it.name }) { photo ->
                        val isSelected = photo == selectedPhoto
                        Box(
                            modifier = Modifier
                                .auraTouchBounce(scaleTarget = 1.06f)
                                .size(64.dp)
                                .clip(shapes.md)
                                .let {
                                    if (isSelected) it.border(2.5.dp, colors.primary, shapes.md)
                                    else it
                                }
                                .clickable { selectedPhoto = photo }
                        ) {
                            Image(
                                painter = painterResource(photo.resource),
                                contentDescription = photo.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "COLOR FILTER",
                    style = AuraTheme.typography.labelSmall,
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = spacing.base)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.base),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PhotoFilter.entries, key = { it.name }) { filter ->
                        AuraSelectableChip(
                            title = filter.label,
                            selected = selectedFilter == filter,
                            icon = SocialIcons.Sparkles,
                            onClick = { selectedFilter = filter }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.padding(horizontal = spacing.base),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AuraTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = "CAPTION",
                        placeholder = "Write a note about this frame...",
                        singleLine = false,
                        maxLines = 4,
                        leadingIcon = AuraIcons.Edit
                    )
                    AuraTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = "LOCATION",
                        placeholder = "Add a city or place",
                        leadingIcon = SocialIcons.MapPin
                    )

                    Surface(
                        shape = shapes.xl,
                        color = colors.surface
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            AuraSettingsItem(
                                text = "Hide Like Count",
                                description = "Only you will see the total",
                                icon = SocialIcons.HeartOutline,
                                hasSwitch = true,
                                checked = hideLikes,
                                onCheckedChange = { hideLikes = it }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = spacing.base),
                                color = colors.outlineVariant.copy(alpha = 0.35f)
                            )
                            AuraSettingsItem(
                                text = "Turn Off Comments",
                                description = "Disable comments on this post",
                                icon = SocialIcons.Comment,
                                hasSwitch = true,
                                checked = disableComments,
                                onCheckedChange = { disableComments = it }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommentsSheet(
    post: AuraPost,
    state: AuraGramState,
    onDismiss: () -> Unit
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing
    val shapes = AuraTheme.shapes
    var commentText by remember { mutableStateOf("") }

    AuraSheetDialog(
        onDismiss = onDismiss,
        maxHeightFraction = 0.78f,
        sheetContainerColor = colors.surfaceVariant
    ) { close ->
        AuraSheetCard(containerColor = colors.surfaceVariant) {
            AuraPopTopBar(
                title = "Comments (${post.comments.size})",
                onBack = close,
                modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 420.dp),
                contentPadding = PaddingValues(horizontal = spacing.base, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (post.comments.isEmpty()) {
                    item {
                        Surface(
                            shape = shapes.xl,
                            color = colors.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp, horizontal = spacing.base),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = SocialIcons.Comment,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Be the first to comment",
                                    style = AuraTheme.typography.titleSmall,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                } else {
                    items(post.comments, key = { it.id }) { comment ->
                        Surface(
                            shape = shapes.lg,
                            color = colors.surface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                AuraUserAvatar(user = comment.author, size = 36.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = comment.author.handle,
                                            style = AuraTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = comment.timeAgo,
                                            style = AuraTheme.typography.caption,
                                            color = colors.textMuted
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = comment.text,
                                        style = AuraTheme.typography.bodyMedium,
                                        color = colors.textPrimary
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(start = 4.dp)
                                ) {
                                    AuraIconButton(
                                        onClick = { state.toggleCommentLike(post.id, comment.id) },
                                        icon = if (comment.isLiked) SocialIcons.HeartFilled else SocialIcons.HeartOutline,
                                        contentDescription = "Like",
                                        elevated = false,
                                        size = 32.dp,
                                        iconPadding = 7.dp,
                                        shape = CircleShape,
                                        containerColor = Color.Transparent,
                                        contentColor = if (comment.isLiked) Color(0xFFFF3B6B) else colors.textMuted
                                    )
                                    if (comment.likesCount > 0) {
                                        Text(
                                            text = comment.likesCount.toString(),
                                            style = AuraTheme.typography.caption,
                                            color = colors.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.base, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuraTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = "Add a comment...",
                    modifier = Modifier.weight(1f)
                )
                AuraBarIconButton(
                    icon = SocialIcons.PaperPlane,
                    contentDescription = "Send",
                    isPrimary = true,
                    enabled = commentText.isNotBlank(),
                    onClick = {
                        state.addComment(post.id, commentText)
                        commentText = ""
                    }
                )
            }
        }
    }
}

@Composable
fun SharePostSheet(
    post: AuraPost,
    state: AuraGramState,
    onDismiss: () -> Unit
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing
    val shapes = AuraTheme.shapes

    AuraSheetDialog(
        onDismiss = onDismiss,
        maxHeightFraction = 0.65f,
        sheetContainerColor = colors.surfaceVariant
    ) { close ->
        AuraSheetCard(containerColor = colors.surfaceVariant) {
            AuraPopTopBar(
                title = "Share",
                onBack = close,
                modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
            )

            Surface(
                shape = shapes.xl,
                color = colors.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.base)
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.users, key = { it.id }) { user ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(66.dp)
                                .auraTouchBounce(scaleTarget = 1.06f)
                                .clickable {
                                    state.sendPostToUser(post.id, user)
                                    close()
                                }
                        ) {
                            AuraUserAvatar(user = user, size = 54.dp, showStoryRing = true)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = user.displayName.substringBefore(' '),
                                style = AuraTheme.typography.caption,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.base)
                    .padding(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AuraButton(
                    onClick = {
                        state.showToast("Post link copied")
                        close()
                    },
                    text = "Copy Link",
                    leadingIcon = SocialIcons.PaperPlane,
                    variant = AuraButtonVariant.Surface,
                    size = AuraButtonSize.Medium,
                    modifier = Modifier.fillMaxWidth()
                )
                AuraButton(
                    onClick = {
                        state.togglePostBookmark(post.id)
                        close()
                    },
                    text = if (post.isBookmarked) "Remove from Saved" else "Save to Collection",
                    leadingIcon = if (post.isBookmarked) SocialIcons.BookmarkFilled else SocialIcons.BookmarkOutline,
                    variant = AuraButtonVariant.Primary,
                    size = AuraButtonSize.Medium,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun NotificationsSheet(
    state: AuraGramState,
    onDismiss: () -> Unit
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing
    val shapes = AuraTheme.shapes

    AuraSheetDialog(
        onDismiss = onDismiss,
        maxHeightFraction = 0.84f,
        sheetContainerColor = colors.surfaceVariant
    ) { close ->
        AuraSheetCard(containerColor = colors.surfaceVariant) {
            AuraPopTopBar(
                title = "Notifications",
                onBack = close,
                modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 320.dp, max = 520.dp),
                contentPadding = PaddingValues(start = spacing.base, end = spacing.base, top = 4.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.notifications, key = { it.id }) { item ->
                    Surface(
                        shape = shapes.lg,
                        color = colors.surface
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AuraUserAvatar(user = item.actor, size = 42.dp, showStoryRing = true)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.textPrimary)) {
                                            append(item.actor.handle)
                                        }
                                        append(" ")
                                        withStyle(SpanStyle(color = colors.textSecondary)) {
                                            append(item.message)
                                        }
                                    },
                                    style = AuraTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.timeAgo,
                                    style = AuraTheme.typography.caption,
                                    color = colors.textMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            if (item.type == NotificationType.FOLLOW) {
                                AuraButton(
                                    onClick = { state.toggleFollowUser(item.actor.id) },
                                    text = if (item.actor.isFollowing) "Following" else "Follow",
                                    variant = if (item.actor.isFollowing) AuraButtonVariant.Surface else AuraButtonVariant.Primary,
                                    size = AuraButtonSize.Small,
                                    elevated = false
                                )
                            } else if (item.previewPhoto != null) {
                                Image(
                                    painter = painterResource(item.previewPhoto.resource),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(shapes.sm)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectMessagesSheet(
    state: AuraGramState,
    onDismiss: () -> Unit
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing
    val shapes = AuraTheme.shapes

    var selectedConversationId by remember { mutableStateOf<String?>(null) }
    var dmSearch by remember { mutableStateOf("") }
    var draftMessage by remember { mutableStateOf("") }
    var swipedId by remember { mutableStateOf<String?>(null) }

    val activeConversation = state.conversations.firstOrNull { it.id == selectedConversationId }

    AuraSheetDialog(
        onDismiss = onDismiss,
        maxHeightFraction = 0.88f,
        sheetContainerColor = colors.surfaceVariant
    ) { close ->
        AuraSheetCard(containerColor = colors.surfaceVariant) {
            if (activeConversation == null) {
                AuraPopTopBar(
                    title = "Messages",
                    onBack = close,
                    modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
                )

                AuraSearchField(
                    value = dmSearch,
                    onValueChange = { dmSearch = it },
                    placeholder = "Search conversations...",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.base, vertical = 6.dp)
                )

                val filtered = state.conversations.filter { conv ->
                    dmSearch.isBlank() ||
                        conv.peer.displayName.contains(dmSearch, ignoreCase = true) ||
                        conv.peer.handle.contains(dmSearch, ignoreCase = true)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 320.dp, max = 500.dp),
                    contentPadding = PaddingValues(start = spacing.base, end = spacing.base, top = 6.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { conv ->
                        AuraSwipeableItem(
                            actions = listOf(
                                AuraSwipeAction(
                                    id = "mute",
                                    icon = AuraIcons.Bell,
                                    contentDescription = "Mute",
                                    containerColor = colors.warning,
                                    contentColor = Color.White,
                                    onClick = {
                                        state.toggleConversationMute(conv.id)
                                        swipedId = null
                                    }
                                ),
                                AuraSwipeAction(
                                    id = "delete",
                                    icon = AuraIcons.Trash,
                                    contentDescription = "Delete",
                                    containerColor = colors.error,
                                    contentColor = Color.White,
                                    onClick = {
                                        state.deleteConversation(conv.id)
                                        swipedId = null
                                    }
                                )
                            ),
                            isOtherSwiped = swipedId != null && swipedId != conv.id,
                            onSwipeStarted = { swipedId = conv.id },
                            onSwipeClosed = { if (swipedId == conv.id) swipedId = null }
                        ) { isRevealed, closeSwipe ->
                            AuraSwipeableCard(
                                isRevealed = isRevealed,
                                onClick = {
                                    if (isRevealed) {
                                        closeSwipe()
                                    } else {
                                        state.markConversationRead(conv.id)
                                        selectedConversationId = conv.id
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AuraUserAvatar(user = conv.peer, size = 46.dp, showStoryRing = true)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = conv.peer.displayName,
                                                style = AuraTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (conv.isMuted) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Muted",
                                                    style = AuraTheme.typography.caption,
                                                    color = colors.textMuted
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = conv.messages.lastOrNull()?.text.orEmpty(),
                                            style = AuraTheme.typography.bodySmall,
                                            color = if (conv.unreadCount > 0) colors.textPrimary else colors.textSecondary,
                                            fontWeight = if (conv.unreadCount > 0) FontWeight.Medium else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = conv.lastTime,
                                            style = AuraTheme.typography.caption,
                                            color = colors.textMuted
                                        )
                                        if (conv.unreadCount > 0) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = conv.unreadCount.toString(),
                                                    style = AuraTheme.typography.caption,
                                                    color = colors.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                AuraPopTopBar(
                    title = activeConversation.peer.displayName,
                    backIcon = AuraIcons.ArrowBack,
                    onBack = { selectedConversationId = null },
                    modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 280.dp, max = 440.dp),
                    contentPadding = PaddingValues(horizontal = spacing.base, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activeConversation.messages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = shapes.lg,
                                color = if (msg.fromMe) colors.primary else colors.surface,
                                modifier = Modifier.fillMaxWidth(0.78f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = msg.text,
                                        style = AuraTheme.typography.bodyMedium,
                                        color = if (msg.fromMe) colors.onPrimary else colors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = msg.timeAgo,
                                        style = AuraTheme.typography.caption,
                                        color = if (msg.fromMe) colors.onPrimary.copy(alpha = 0.72f) else colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.base, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AuraTextField(
                        value = draftMessage,
                        onValueChange = { draftMessage = it },
                        placeholder = "Write a message...",
                        modifier = Modifier.weight(1f)
                    )
                    AuraBarIconButton(
                        icon = SocialIcons.PaperPlane,
                        contentDescription = "Send",
                        isPrimary = true,
                        enabled = draftMessage.isNotBlank(),
                        onClick = {
                            state.sendDirectMessage(activeConversation.id, draftMessage)
                            draftMessage = ""
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSheet(
    state: AuraGramState,
    onDismiss: () -> Unit
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing
    val shapes = AuraTheme.shapes

    AuraSheetDialog(
        onDismiss = onDismiss,
        maxHeightFraction = 0.86f,
        sheetContainerColor = colors.surfaceVariant
    ) { close ->
        AuraSheetCard(containerColor = colors.surfaceVariant) {
            AuraPopTopBar(
                title = "Settings",
                onBack = close,
                modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.base)
                    .padding(top = 4.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(shape = shapes.xl, color = colors.surface) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        AuraSettingsItem(
                            text = "Dark Mode",
                            description = "AuraKit Frost Glass dark appearance",
                            icon = if (state.isDarkMode) SocialIcons.Moon else AuraIcons.Sun,
                            isHighlighted = true,
                            hasSwitch = true,
                            checked = state.isDarkMode,
                            onCheckedChange = { state.isDarkMode = it }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = spacing.base),
                            color = colors.outlineVariant.copy(alpha = 0.35f)
                        )
                        AuraSettingsItem(
                            text = "Private Account",
                            description = "Only approved followers can see your posts",
                            icon = SocialIcons.Lock,
                            hasSwitch = true,
                            checked = state.privateAccount,
                            onCheckedChange = { state.privateAccount = it }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = spacing.base),
                            color = colors.outlineVariant.copy(alpha = 0.35f)
                        )
                        AuraSettingsItem(
                            text = "High-Resolution Uploads",
                            description = "Upload photos at maximum quality",
                            icon = SocialIcons.Sparkles,
                            hasSwitch = true,
                            checked = state.highResUploads,
                            onCheckedChange = { state.highResUploads = it }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = spacing.base),
                            color = colors.outlineVariant.copy(alpha = 0.35f)
                        )
                        AuraSettingsItem(
                            text = "Push Notifications",
                            description = "Likes, comments, and message alerts",
                            icon = AuraIcons.Bell,
                            hasSwitch = true,
                            checked = state.activityNotifications,
                            onCheckedChange = { state.activityNotifications = it }
                        )
                    }
                }

                // Clean, uncrowded Design System & Account Details Card
                Surface(shape = shapes.xl, color = colors.surface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.base, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AuraDetailRow(
                            label = "Design System",
                            value = "AuraKit",
                            icon = SocialIcons.Sparkles
                        )
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                        AuraDetailRow(
                            label = "Version",
                            value = "0.0.1-alpha09"
                        )
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                        AuraDetailRow(
                            label = "Account",
                            value = "@${state.currentUser.handle}",
                            icon = SocialIcons.Person
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditProfileSheet(
    state: AuraGramState,
    onDismiss: () -> Unit
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing

    var displayName by remember { mutableStateOf(state.currentUser.displayName) }
    var handle by remember { mutableStateOf(state.currentUser.handle) }
    var bio by remember { mutableStateOf(state.currentUser.bio) }
    var website by remember { mutableStateOf(state.currentUser.website) }

    AuraSheetDialog(
        onDismiss = onDismiss,
        maxHeightFraction = 0.86f,
        sheetContainerColor = colors.surfaceVariant
    ) { close ->
        AuraSheetCard(containerColor = colors.surfaceVariant) {
            AuraPopTopBar(
                title = "Edit Profile",
                onBack = close,
                onContinue = {
                    state.updateProfile(displayName, handle, bio, website)
                    close()
                },
                modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.base)
                    .padding(top = 6.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AuraUserAvatar(
                    user = state.currentUser,
                    size = 84.dp,
                    showStoryRing = true
                )
                Spacer(modifier = Modifier.height(4.dp))
                AuraTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = "DISPLAY NAME",
                    leadingIcon = SocialIcons.Person
                )
                AuraTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = "USERNAME",
                    leadingIcon = AuraIcons.Edit
                )
                AuraTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = "BIO",
                    singleLine = false,
                    maxLines = 4
                )
                AuraTextField(
                    value = website,
                    onValueChange = { website = it },
                    label = "WEBSITE",
                    leadingIcon = SocialIcons.Compass
                )
            }
        }
    }
}

@Composable
fun PostDetailSheet(
    post: AuraPost,
    state: AuraGramState,
    onDismiss: () -> Unit
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing

    AuraSheetDialog(
        onDismiss = onDismiss,
        maxHeightFraction = 0.90f,
        sheetContainerColor = colors.surfaceVariant
    ) { close ->
        AuraSheetCard(containerColor = colors.surfaceVariant) {
            AuraPopTopBar(
                title = "Post",
                onBack = close,
                modifier = Modifier.padding(horizontal = spacing.base, vertical = 10.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 18.dp)
            ) {
                AuraPostCard(
                    post = post,
                    isOwnPost = post.author.id == state.currentUser.id,
                    onLikeToggle = { state.togglePostLike(post.id) },
                    onDoubleTapLike = { state.togglePostLike(post.id, forceLikeOnly = true) },
                    onCommentClick = {
                        close()
                        state.activeCommentsPostId = post.id
                    },
                    onShareClick = {
                        close()
                        state.activeSharePostId = post.id
                    },
                    onBookmarkToggle = { state.togglePostBookmark(post.id) },
                    onFollowToggle = { state.toggleFollowUser(post.author.id) },
                    onDeleteRequest = {
                        close()
                        state.pendingDeletePostId = post.id
                    },
                    onCopyLink = { state.showToast("Post link copied") },
                    onAuthorClick = {}
                )
            }
        }
    }
}
