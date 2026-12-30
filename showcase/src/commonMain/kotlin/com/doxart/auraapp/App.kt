package com.doxart.auraapp

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doxart.auraapp.data.AuraTab
import com.doxart.auraapp.data.rememberAuraGramState
import com.doxart.auraapp.ui.components.AuraToastBanner
import com.doxart.auraapp.ui.icons.SocialIcons
import com.doxart.auraapp.ui.screens.ExploreScreen
import com.doxart.auraapp.ui.screens.FeedScreen
import com.doxart.auraapp.ui.screens.ProfileScreen
import com.doxart.auraapp.ui.screens.ReelsScreen
import com.doxart.auraapp.ui.sheets.CommentsSheet
import com.doxart.auraapp.ui.sheets.CreatePostSheet
import com.doxart.auraapp.ui.sheets.DirectMessagesSheet
import com.doxart.auraapp.ui.sheets.EditProfileSheet
import com.doxart.auraapp.ui.sheets.NotificationsSheet
import com.doxart.auraapp.ui.sheets.PostDetailSheet
import com.doxart.auraapp.ui.sheets.SettingsSheet
import com.doxart.auraapp.ui.sheets.SharePostSheet
import com.doxart.auraapp.ui.sheets.StoryViewerOverlay
import com.doxart.auraapp.ui.theme.AuraMonochromeDarkColors
import com.doxart.auraapp.ui.theme.AuraMonochromeLightColors
import com.doxart.aurakit.components.modal.AuraBottomBarSheetOverlay
import com.doxart.aurakit.components.modal.AuraConfirmDialog
import com.doxart.aurakit.components.navigation.AuraBottomBarItem
import com.doxart.aurakit.components.navigation.AuraExpandableBottomBar
import com.doxart.aurakit.components.navigation.rememberAuraBottomBarState
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

@Composable
@Preview
fun App(
    onDarkThemeChanged: (Boolean) -> Unit = {}
) {
    val state = rememberAuraGramState(initialDarkMode = true)

    val effectiveDarkIcons = state.isDarkMode || state.selectedTab == AuraTab.REELS || state.activeStoryUserId != null
    LaunchedEffect(effectiveDarkIcons) {
        onDarkThemeChanged(effectiveDarkIcons)
    }

    AuraTheme(
        darkTheme = state.isDarkMode,
        colors = if (state.isDarkMode) AuraMonochromeDarkColors else AuraMonochromeLightColors
    ) {
        val bottomBarState = rememberAuraBottomBarState()

        val navItems = remember {
            listOf(
                AuraBottomBarItem(AuraTab.FEED.id, AuraTab.FEED.label, AuraIcons.Home),
                AuraBottomBarItem(AuraTab.EXPLORE.id, AuraTab.EXPLORE.label, SocialIcons.Compass),
                AuraBottomBarItem(AuraTab.REELS.id, AuraTab.REELS.label, SocialIcons.ReelsPlay),
                AuraBottomBarItem(AuraTab.PROFILE.id, AuraTab.PROFILE.label, SocialIcons.Person)
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Active Screen Content
            Crossfade(
                targetState = state.selectedTab,
                animationSpec = tween(220),
                label = "mainTabCrossfade"
            ) { tab ->
                when (tab) {
                    AuraTab.FEED -> FeedScreen(state = state, bottomBarState = bottomBarState)
                    AuraTab.EXPLORE -> ExploreScreen(state = state, bottomBarState = bottomBarState)
                    AuraTab.REELS -> ReelsScreen(state = state)
                    AuraTab.PROFILE -> ProfileScreen(state = state, bottomBarState = bottomBarState)
                }
            }

            // Floating Scroll-Driven Expandable Bottom Bar
            AuraExpandableBottomBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                items = navItems,
                selectedIndex = state.selectedTab.ordinal,
                isExpanded = bottomBarState.isExpanded,
                isExtra = bottomBarState.isExtra,
                searchPlaceholder = "Search posts, cities, or people...",
                searchQuery = state.searchQuery,
                actionIcon = AuraIcons.Search,
                actionContentDescription = "Search",
                selectedContentColor = AuraTheme.colors.primary,
                unselectedContentColor = AuraTheme.colors.textSecondary,
                actionCircleColor = AuraTheme.colors.primary,
                actionCircleIconColor = AuraTheme.colors.onPrimary,
                onSearchQueryChange = { query ->
                    state.searchQuery = query
                    if (query.isNotBlank() && state.selectedTab != AuraTab.FEED && state.selectedTab != AuraTab.EXPLORE) {
                        state.selectedTab = AuraTab.EXPLORE
                    }
                },
                onTyping = { bottomBarState.isTyping = it },
                onItemSelected = { index, _ ->
                    val target = AuraTab.entries.getOrElse(index) { AuraTab.FEED }
                    state.selectedTab = target
                    bottomBarState.isExtra = false
                },
                onToggleExpand = { bottomBarState.toggleExpand() },
                onActionClick = { bottomBarState.isExtra = true }
            )

            // Two-Phase Bottom-Bar Morph Sheet Overlay (must sit directly after AuraExpandableBottomBar)
            AuraBottomBarSheetOverlay()

            // Active Morphing Sheets
            if (state.showCreatePostSheet) {
                CreatePostSheet(
                    state = state,
                    onDismiss = { state.showCreatePostSheet = false }
                )
            }

            state.activeCommentsPostId?.let { postId ->
                val post = state.posts.firstOrNull { it.id == postId }
                if (post != null) {
                    CommentsSheet(
                        post = post,
                        state = state,
                        onDismiss = { state.activeCommentsPostId = null }
                    )
                }
            }

            state.activeSharePostId?.let { postId ->
                val post = state.posts.firstOrNull { it.id == postId }
                if (post != null) {
                    SharePostSheet(
                        post = post,
                        state = state,
                        onDismiss = { state.activeSharePostId = null }
                    )
                }
            }

            state.activeDetailPostId?.let { postId ->
                val post = state.posts.firstOrNull { it.id == postId }
                if (post != null) {
                    PostDetailSheet(
                        post = post,
                        state = state,
                        onDismiss = { state.activeDetailPostId = null }
                    )
                }
            }

            if (state.showNotificationsSheet) {
                NotificationsSheet(
                    state = state,
                    onDismiss = { state.showNotificationsSheet = false }
                )
            }

            if (state.showDirectMessagesSheet) {
                DirectMessagesSheet(
                    state = state,
                    onDismiss = { state.showDirectMessagesSheet = false }
                )
            }

            if (state.showSettingsSheet) {
                SettingsSheet(
                    state = state,
                    onDismiss = { state.showSettingsSheet = false }
                )
            }

            if (state.showEditProfileSheet) {
                EditProfileSheet(
                    state = state,
                    onDismiss = { state.showEditProfileSheet = false }
                )
            }

            state.pendingDeletePostId?.let { deleteId ->
                AuraConfirmDialog(
                    title = "Delete Post?",
                    message = "This post will be permanently removed from your profile and feed.",
                    confirmText = "Delete",
                    cancelText = "Cancel",
                    icon = AuraIcons.Trash,
                    isDestructive = true,
                    onConfirm = {
                        state.deletePost(deleteId)
                        state.pendingDeletePostId = null
                    },
                    onDismiss = { state.pendingDeletePostId = null }
                )
            }

            // Full-Screen Story Viewer
            state.activeStoryUserId?.let { userId ->
                StoryViewerOverlay(
                    state = state,
                    initialUserId = userId,
                    onDismiss = { state.activeStoryUserId = null }
                )
            }

            // Floating Feedback Toast
            AuraToastBanner(
                message = state.toastMessage,
                onDismiss = { state.toastMessage = null },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp)
            )
        }
    }
}
