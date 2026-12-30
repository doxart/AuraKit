package com.doxart.auraapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.doxart.auraapp.data.AuraGramState
import com.doxart.auraapp.data.AuraPost
import com.doxart.auraapp.data.formatCompactCount
import com.doxart.auraapp.ui.components.AuraUserAvatar
import com.doxart.auraapp.ui.icons.SocialIcons
import com.doxart.aurakit.components.appbar.AuraTopAppBar
import com.doxart.aurakit.components.appbar.AuraTopBarActionButton
import com.doxart.aurakit.components.appbar.AuraTopBarActionCapsule
import com.doxart.aurakit.components.button.AuraButton
import com.doxart.aurakit.components.button.AuraButtonSize
import com.doxart.aurakit.components.button.AuraButtonVariant
import com.doxart.aurakit.components.button.AuraIconButton
import com.doxart.aurakit.components.chip.AuraActionChip
import com.doxart.aurakit.components.chip.AuraSelectableChip
import com.doxart.aurakit.components.foundation.auraTouchBounce
import com.doxart.aurakit.components.navigation.AuraBottomBarState
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme
import org.jetbrains.compose.resources.painterResource

@Composable
fun ProfileScreen(
    state: AuraGramState,
    bottomBarState: AuraBottomBarState,
    modifier: Modifier = Modifier
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing
    val shapes = AuraTheme.shapes
    val user = state.currentUser

    var selectedSection by remember { mutableIntStateOf(0) } // 0: Gönderiler, 1: Kaydedilenler, 2: Etiketlenenler

    val myPosts = remember(state.posts.toList(), user.id) {
        state.posts.filter { it.author.id == user.id }
    }
    val savedPosts = remember(state.posts.toList()) {
        state.posts.filter { it.isBookmarked }
    }
    val taggedPosts = remember(state.posts.toList(), user.id) {
        state.posts.filter { it.author.id != user.id }.take(3)
    }

    val displayedPosts = when (selectedSection) {
        0 -> myPosts
        1 -> savedPosts
        else -> taggedPosts
    }
    val gridRows = remember(displayedPosts) { displayedPosts.chunked(3) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(bottomBarState.nestedScrollConnection),
            contentPadding = PaddingValues(top = 104.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Editorial Profile Card
            item(key = "profile_header") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.md),
                    shape = shapes.xl,
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.base)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AuraUserAvatar(
                                user = user,
                                size = 82.dp,
                                showStoryRing = true,
                                isStorySeen = state.stories.firstOrNull { it.user.id == user.id }?.isSeen == true,
                                onClick = { state.activeStoryUserId = user.id }
                            )
                            Spacer(modifier = Modifier.width(18.dp))
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ProfileStatColumn(value = myPosts.size.toString(), label = "Posts")
                                ProfileStatColumn(value = formatCompactCount(user.followersCount), label = "Followers")
                                ProfileStatColumn(value = formatCompactCount(user.followingCount), label = "Following")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = user.displayName,
                                style = AuraTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            if (user.isVerified) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = SocialIcons.Verified,
                                    contentDescription = "Verified",
                                    tint = colors.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        if (user.bio.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = user.bio,
                                style = AuraTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }

                        if (user.website.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            AuraActionChip(
                                title = user.website,
                                icon = SocialIcons.Compass,
                                onClick = { state.showToast("Link copied: ${user.website}") }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AuraButton(
                                onClick = { state.showEditProfileSheet = true },
                                text = "Edit Profile",
                                leadingIcon = AuraIcons.Edit,
                                variant = AuraButtonVariant.Primary,
                                size = AuraButtonSize.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            AuraButton(
                                onClick = { state.showToast("Profile link copied") },
                                text = "Share",
                                leadingIcon = SocialIcons.PaperPlane,
                                variant = AuraButtonVariant.Surface,
                                size = AuraButtonSize.Medium,
                                modifier = Modifier.weight(0.75f)
                            )
                        }
                    }
                }
            }

            // Story Highlights Strip
            item(key = "highlights") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.base),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "new_highlight") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(68.dp)
                        ) {
                            AuraIconButton(
                                onClick = { state.showCreatePostSheet = true },
                                icon = AuraIcons.Plus,
                                contentDescription = "New",
                                elevated = false,
                                size = 62.dp,
                                iconPadding = 19.dp,
                                shape = CircleShape,
                                containerColor = colors.surface,
                                contentColor = colors.textPrimary,
                                modifier = Modifier.border(1.5.dp, colors.outlineVariant, CircleShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "New",
                                style = AuraTheme.typography.caption,
                                color = colors.textSecondary
                            )
                        }
                    }
                    items(state.highlights, key = { it.id }) { hl ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(68.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .auraTouchBounce(scaleTarget = 1.07f)
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, colors.outlineVariant, CircleShape)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .clickable { state.activeStoryUserId = user.id }
                            ) {
                                Image(
                                    painter = painterResource(hl.coverPhoto.resource),
                                    contentDescription = hl.title,
                                    contentScale = ContentScale.Crop,
                                    colorFilter = hl.filter.toColorFilter(),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = hl.title,
                                style = AuraTheme.typography.caption,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Segmented Tabs — LazyRow so chip text never wraps onto 2 lines
            item(key = "profile_tabs") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = spacing.base),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "tab_posts") {
                        AuraSelectableChip(
                            title = "Posts",
                            selected = selectedSection == 0,
                            icon = SocialIcons.Grid,
                            onClick = { selectedSection = 0 }
                        )
                    }
                    item(key = "tab_saved") {
                        AuraSelectableChip(
                            title = "Saved",
                            selected = selectedSection == 1,
                            icon = SocialIcons.BookmarkOutline,
                            onClick = { selectedSection = 1 }
                        )
                    }
                    item(key = "tab_tagged") {
                        AuraSelectableChip(
                            title = "Tagged",
                            selected = selectedSection == 2,
                            icon = SocialIcons.Tagged,
                            onClick = { selectedSection = 2 }
                        )
                    }
                }
            }

            if (gridRows.isEmpty()) {
                item(key = "profile_empty_grid") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.base),
                        shape = shapes.xl,
                        color = colors.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (selectedSection == 1) SocialIcons.BookmarkOutline else SocialIcons.Camera,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (selectedSection == 1) "No saved posts yet" else "No posts yet",
                                style = AuraTheme.typography.titleSmall,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            } else {
                items(gridRows.size, key = { idx -> "pgrid_${selectedSection}_$idx" }) { rowIdx ->
                    val rowPosts = gridRows[rowIdx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowPosts.forEach { post ->
                            ProfileGridTile(
                                post = post,
                                onClick = { state.activeDetailPostId = post.id },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                        repeat(3 - rowPosts.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        AuraTopAppBar(
            modifier = Modifier.align(Alignment.TopCenter),
            header = "@${user.handle}",
            actions = {
                AuraTopBarActionCapsule {
                    AuraTopBarActionButton(
                        icon = AuraIcons.Plus,
                        contentDescription = "New Post",
                        onClick = { state.showCreatePostSheet = true }
                    )
                    AuraTopBarActionButton(
                        icon = AuraIcons.Settings,
                        contentDescription = "Settings",
                        onClick = { state.showSettingsSheet = true }
                    )
                }
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = AuraTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AuraTheme.colors.textPrimary
        )
        Text(
            text = label,
            style = AuraTheme.typography.caption,
            color = AuraTheme.colors.textSecondary
        )
    }
}

@Composable
private fun ProfileGridTile(
    post: AuraPost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstSlide = post.slides.firstOrNull() ?: return
    Box(
        modifier = modifier
            .auraTouchBounce(scaleTarget = 1.04f)
            .clip(AuraTheme.shapes.md)
            .background(AuraTheme.colors.surfaceVariant)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(firstSlide.photo.resource),
            contentDescription = firstSlide.photo.title,
            contentScale = ContentScale.Crop,
            colorFilter = firstSlide.filter.toColorFilter(),
            modifier = Modifier.fillMaxSize()
        )
        if (post.slides.size > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${post.slides.size}",
                    style = AuraTheme.typography.caption,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
