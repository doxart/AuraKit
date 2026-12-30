package com.doxart.auraapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.doxart.auraapp.data.AuraGramState
import com.doxart.auraapp.data.AuraPost
import com.doxart.auraapp.data.formatCompactCount
import com.doxart.auraapp.ui.icons.SocialIcons
import com.doxart.aurakit.components.appbar.AuraTopAppBar
import com.doxart.aurakit.components.appbar.AuraTopBarActionButton
import com.doxart.aurakit.components.appbar.AuraTopBarActionCapsule
import com.doxart.aurakit.components.chip.AuraSelectableChip
import com.doxart.aurakit.components.foundation.auraTouchBounce
import com.doxart.aurakit.components.input.AuraSearchField
import com.doxart.aurakit.components.navigation.AuraBottomBarState
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme
import org.jetbrains.compose.resources.painterResource

private val exploreCategories = listOf("All", "City", "Architecture", "Coffee", "Nature")

@Composable
fun ExploreScreen(
    state: AuraGramState,
    bottomBarState: AuraBottomBarState,
    modifier: Modifier = Modifier
) {
    val colors = AuraTheme.colors
    val spacing = AuraTheme.spacing

    val query = state.searchQuery.trim()
    val filteredPosts = remember(state.posts.toList(), state.selectedExploreCategory, query) {
        state.posts.filter { post ->
            val categoryMatch = state.selectedExploreCategory == "All" ||
                post.category.equals(state.selectedExploreCategory, ignoreCase = true)
            val queryMatch = query.isEmpty() ||
                post.caption.contains(query, ignoreCase = true) ||
                post.location.contains(query, ignoreCase = true) ||
                post.author.handle.contains(query, ignoreCase = true) ||
                post.tags.any { it.contains(query, ignoreCase = true) }
            categoryMatch && queryMatch
        }
    }

    // Build mosaic chunks of 3 posts each so Explore has Instagram's editorial bento rhythm
    val mosaicRows = remember(filteredPosts) {
        if (filteredPosts.isEmpty()) emptyList() else filteredPosts.chunked(3)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "explore_search") {
                AuraSearchField(
                    value = state.searchQuery,
                    onValueChange = { state.searchQuery = it },
                    placeholder = "Explore: architecture, coffee, people...",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.base)
                )
            }

            item(key = "explore_chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = spacing.base),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(exploreCategories, key = { it }) { category ->
                        AuraSelectableChip(
                            title = category,
                            selected = state.selectedExploreCategory == category,
                            onClick = { state.selectedExploreCategory = category }
                        )
                    }
                }
            }

            if (mosaicRows.isEmpty()) {
                item(key = "explore_empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = spacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = SocialIcons.Compass,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No posts in this category",
                            style = AuraTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                    }
                }
            } else {
                items(mosaicRows.size, key = { idx -> "mosaic_$idx" }) { rowIdx ->
                    val chunk = mosaicRows[rowIdx]
                    if (chunk.size == 3) {
                        val featureOnLeft = rowIdx % 2 == 0
                        ExploreBentoTripleRow(
                            featured = chunk[0],
                            secondaryTop = chunk[1],
                            secondaryBottom = chunk[2],
                            featureOnLeft = featureOnLeft,
                            onPostClick = { state.activeDetailPostId = it.id },
                            modifier = Modifier.padding(horizontal = spacing.md)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chunk.forEach { post ->
                                ExplorePhotoTile(
                                    post = post,
                                    isLarge = false,
                                    onClick = { state.activeDetailPostId = post.id },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            }
                            if (chunk.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Extra discovery row of all 8 curated photos when browsing "All" with no query
            if (state.selectedExploreCategory == "All" && query.isEmpty() && state.posts.size >= 3) {
                item(key = "explore_curated_header") {
                    Text(
                        text = "Editor's Picks",
                        style = AuraTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = spacing.base, vertical = 4.dp)
                    )
                }
                item(key = "explore_curated_strip") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = spacing.base),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.posts.reversed(), key = { "cur_${it.id}" }) { post ->
                            ExplorePhotoTile(
                                post = post,
                                isLarge = true,
                                onClick = { state.activeDetailPostId = post.id },
                                modifier = Modifier
                                    .width(210.dp)
                                    .height(260.dp)
                            )
                        }
                    }
                }
            }
        }

        AuraTopAppBar(
            modifier = Modifier.align(Alignment.TopCenter),
            header = "Explore",
            actions = {
                AuraTopBarActionCapsule {
                    AuraTopBarActionButton(
                        icon = if (state.isDarkMode) AuraIcons.Sun else SocialIcons.Moon,
                        contentDescription = "Toggle Theme",
                        onClick = { state.isDarkMode = !state.isDarkMode }
                    )
                    AuraTopBarActionButton(
                        icon = AuraIcons.Plus,
                        contentDescription = "New Post",
                        onClick = { state.showCreatePostSheet = true }
                    )
                }
            }
        )
    }
}

@Composable
private fun ExploreBentoTripleRow(
    featured: AuraPost,
    secondaryTop: AuraPost,
    secondaryBottom: AuraPost,
    featureOnLeft: Boolean,
    onPostClick: (AuraPost) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(256.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (featureOnLeft) {
            ExplorePhotoTile(
                post = featured,
                isLarge = true,
                onClick = { onPostClick(featured) },
                modifier = Modifier
                    .weight(1.45f)
                    .fillMaxHeight()
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExplorePhotoTile(
                    post = secondaryTop,
                    isLarge = false,
                    onClick = { onPostClick(secondaryTop) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                ExplorePhotoTile(
                    post = secondaryBottom,
                    isLarge = false,
                    onClick = { onPostClick(secondaryBottom) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExplorePhotoTile(
                    post = secondaryTop,
                    isLarge = false,
                    onClick = { onPostClick(secondaryTop) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                ExplorePhotoTile(
                    post = secondaryBottom,
                    isLarge = false,
                    onClick = { onPostClick(secondaryBottom) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
            ExplorePhotoTile(
                post = featured,
                isLarge = true,
                onClick = { onPostClick(featured) },
                modifier = Modifier
                    .weight(1.45f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun ExplorePhotoTile(
    post: AuraPost,
    isLarge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstSlide = post.slides.firstOrNull() ?: return
    val shapes = AuraTheme.shapes

    Box(
        modifier = modifier
            .auraTouchBounce(scaleTarget = 1.03f)
            .clip(shapes.lg)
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = if (isLarge) 0.62f else 0.45f)
                        )
                    )
                )
        )

        if (post.slides.size > 1) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.50f))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${post.slides.size}",
                    style = AuraTheme.typography.caption,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            if (isLarge) {
                Text(
                    text = post.author.handle,
                    style = AuraTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = SocialIcons.HeartFilled,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatCompactCount(post.likesCount),
                    style = AuraTheme.typography.caption,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}
