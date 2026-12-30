package com.doxart.auraapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.doxart.auraapp.data.AuraGramState
import com.doxart.auraapp.data.AuraTab
import com.doxart.auraapp.ui.components.AuraPostCard
import com.doxart.auraapp.ui.components.AuraStoriesStrip
import com.doxart.auraapp.ui.icons.SocialIcons
import com.doxart.aurakit.components.appbar.AuraTopAppBar
import com.doxart.aurakit.components.appbar.AuraTopBarActionButton
import com.doxart.aurakit.components.appbar.AuraTopBarActionCapsule
import com.doxart.aurakit.components.chip.AuraActionChip
import com.doxart.aurakit.components.navigation.AuraBottomBarState
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

@Composable
fun FeedScreen(
    state: AuraGramState,
    bottomBarState: AuraBottomBarState,
    modifier: Modifier = Modifier
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing

    val query = state.searchQuery.trim()
    val visiblePosts = remember(state.posts.toList(), query) {
        if (query.isEmpty()) {
            state.posts.toList()
        } else {
            state.posts.filter { post ->
                post.author.handle.contains(query, ignoreCase = true) ||
                    post.author.displayName.contains(query, ignoreCase = true) ||
                    post.caption.contains(query, ignoreCase = true) ||
                    post.location.contains(query, ignoreCase = true) ||
                    post.category.contains(query, ignoreCase = true) ||
                    post.tags.any { it.contains(query, ignoreCase = true) }
            }
        }
    }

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
            if (query.isEmpty()) {
                item(key = "stories_strip") {
                    AuraStoriesStrip(
                        stories = state.stories,
                        currentUserId = state.currentUser.id,
                        onStoryClick = { story ->
                            state.activeStoryUserId = story.user.id
                        }
                    )
                }
            } else {
                item(key = "search_banner") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.base),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${visiblePosts.size} posts for \"$query\"",
                            style = AuraTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        AuraActionChip(
                            title = "Clear",
                            icon = AuraIcons.Close,
                            onClick = { state.searchQuery = "" }
                        )
                    }
                }
            }

            if (visiblePosts.isEmpty()) {
                item(key = "empty_feed") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.base, vertical = spacing.lg),
                        shape = AuraTheme.shapes.xl,
                        color = colors.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = AuraIcons.Search,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching posts found",
                                style = AuraTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try a different hashtag, city, or username.",
                                style = AuraTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(visiblePosts, key = { it.id }) { post ->
                    AuraPostCard(
                        post = post,
                        isOwnPost = post.author.id == state.currentUser.id,
                        onLikeToggle = { state.togglePostLike(post.id) },
                        onDoubleTapLike = { state.togglePostLike(post.id, forceLikeOnly = true) },
                        onCommentClick = { state.activeCommentsPostId = post.id },
                        onShareClick = { state.activeSharePostId = post.id },
                        onBookmarkToggle = { state.togglePostBookmark(post.id) },
                        onFollowToggle = { state.toggleFollowUser(post.author.id) },
                        onDeleteRequest = { state.pendingDeletePostId = post.id },
                        onCopyLink = { state.showToast("Post link copied") },
                        onAuthorClick = {
                            if (post.author.id == state.currentUser.id) {
                                state.selectedTab = AuraTab.PROFILE
                            } else {
                                val hasStory = state.stories.any { it.user.id == post.author.id }
                                if (hasStory) {
                                    state.activeStoryUserId = post.author.id
                                }
                            }
                        }
                    )
                }
            }
        }

        // Floating Frost Glass AuraTopAppBar
        AuraTopAppBar(
            modifier = Modifier.align(Alignment.TopCenter),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Aura",
                        style = AuraTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                    )
                }
            },
            actions = {
                AuraTopBarActionCapsule {
                    AuraTopBarActionButton(
                        icon = AuraIcons.Plus,
                        contentDescription = "New Post",
                        onClick = { state.showCreatePostSheet = true }
                    )
                    AuraTopBarActionButton(
                        icon = AuraIcons.Bell,
                        contentDescription = "Notifications",
                        onClick = {
                            state.showNotificationsSheet = true
                            state.markAllNotificationsRead()
                        }
                    )
                    AuraTopBarActionButton(
                        icon = SocialIcons.PaperPlane,
                        contentDescription = "Messages",
                        onClick = { state.showDirectMessagesSheet = true }
                    )
                }
            }
        )
    }
}
