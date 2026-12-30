package com.doxart.auraapp.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

@Stable
class AuraGramState(initialDarkMode: Boolean) {

    var isDarkMode by mutableStateOf(initialDarkMode)
    var privateAccount by mutableStateOf(false)
    var highResUploads by mutableStateOf(true)
    var activityNotifications by mutableStateOf(true)
    var hapticFeedback by mutableStateOf(true)

    var selectedTab by mutableStateOf(AuraTab.FEED)
    var searchQuery by mutableStateOf("")
    var selectedExploreCategory by mutableStateOf("All")
    var isReelsMuted by mutableStateOf(false)

    // Active sheets / dialogs / overlays
    var activeStoryUserId by mutableStateOf<String?>(null)
    var activeCommentsPostId by mutableStateOf<String?>(null)
    var activeSharePostId by mutableStateOf<String?>(null)
    var activeDetailPostId by mutableStateOf<String?>(null)
    var pendingDeletePostId by mutableStateOf<String?>(null)
    var showCreatePostSheet by mutableStateOf(false)
    var showNotificationsSheet by mutableStateOf(false)
    var showDirectMessagesSheet by mutableStateOf(false)
    var showSettingsSheet by mutableStateOf(false)
    var showEditProfileSheet by mutableStateOf(false)
    var toastMessage by mutableStateOf<String?>(null)

    var currentUser by mutableStateOf(
        AuraUser(
            id = "me",
            handle = "doxart",
            displayName = "Doxart",
            bio = "Digital product design, architectural light, and 35mm frames.\nCrafted with AuraKit.",
            website = "doxart.net/aura",
            initials = "DX",
            avatarPhoto = AuraPhoto.ARCHITECTURE,
            ringAccentStart = Color(0xFF00D4FF),
            ringAccentEnd = Color(0xFF7B61FF),
            isVerified = true,
            followersCount = 14_820,
            followingCount = 284,
            isFollowing = false
        )
    )

    val users = mutableStateListOf(
        AuraUser(
            id = "u_clara",
            handle = "clara.frames",
            displayName = "Clara Vance",
            bio = "Golden-hour harbors and 35mm street diaries.",
            initials = "CV",
            avatarPhoto = AuraPhoto.BOSPHORUS,
            ringAccentStart = Color(0xFFFF6B4A),
            ringAccentEnd = Color(0xFFFFB84D),
            isVerified = true,
            isCloseFriend = true,
            followersCount = 28_400,
            followingCount = 412,
            isFollowing = true
        ),
        AuraUser(
            id = "u_liam",
            handle = "liam.roast",
            displayName = "Liam Sorensen",
            bio = "Specialty coffee rituals & Nordic minimal objects.",
            initials = "LS",
            avatarPhoto = AuraPhoto.COFFEE,
            ringAccentStart = Color(0xFF00D4FF),
            ringAccentEnd = Color(0xFF4ADE80),
            isVerified = false,
            followersCount = 9_140,
            followingCount = 198,
            isFollowing = true
        ),
        AuraUser(
            id = "u_hana",
            handle = "hana.arch",
            displayName = "Hana Takahashi",
            bio = "Brutalism, warm oak, and natural daylight studies.",
            initials = "HT",
            avatarPhoto = AuraPhoto.MONO_GALLERY,
            ringAccentStart = Color(0xFFA855F7),
            ringAccentEnd = Color(0xFFEC4899),
            isVerified = true,
            followersCount = 42_900,
            followingCount = 310,
            isFollowing = true
        ),
        AuraUser(
            id = "u_mateo",
            handle = "mateo.alps",
            displayName = "Mateo Rossi",
            bio = "High-altitude trails and quiet blue-hour peaks.",
            initials = "MR",
            avatarPhoto = AuraPhoto.ALPINE,
            ringAccentStart = Color(0xFF38BDF8),
            ringAccentEnd = Color(0xFF818CF8),
            isVerified = false,
            isCloseFriend = true,
            followersCount = 16_200,
            followingCount = 260,
            isFollowing = false
        ),
        AuraUser(
            id = "u_noa",
            handle = "noa.studio",
            displayName = "Noa Laurent",
            bio = "Handcrafted ceramics, linen, and calm mornings.",
            initials = "NL",
            avatarPhoto = AuraPhoto.MINIMAL_TABLE,
            ringAccentStart = Color(0xFFF97316),
            ringAccentEnd = Color(0xFFF43F5E),
            isVerified = true,
            followersCount = 31_600,
            followingCount = 155,
            isFollowing = true
        )
    )

    val stories = mutableStateListOf<AuraStory>()
    val posts = mutableStateListOf<AuraPost>()
    val reels = mutableStateListOf<AuraReel>()
    val notifications = mutableStateListOf<AuraNotification>()
    val conversations = mutableStateListOf<AuraConversation>()
    val highlights = mutableStateListOf(
        StoryHighlight("h1", "Harbor", AuraPhoto.BOSPHORUS, PhotoFilter.WARM_FILM),
        StoryHighlight("h2", "Spaces", AuraPhoto.ARCHITECTURE, PhotoFilter.ORIGINAL),
        StoryHighlight("h3", "Coffee", AuraPhoto.COFFEE, PhotoFilter.WARM_FILM),
        StoryHighlight("h4", "Alps", AuraPhoto.ALPINE, PhotoFilter.COOL_MIST),
        StoryHighlight("h5", "Mono", AuraPhoto.MONO_GALLERY, PhotoFilter.NOIR)
    )

    private var idCounter = 100

    init {
        val clara = users[0]
        val liam = users[1]
        val hana = users[2]
        val mateo = users[3]
        val noa = users[4]

        stories.addAll(
            listOf(
                AuraStory(
                    user = currentUser,
                    slides = listOf(
                        AuraStorySlide(
                            id = "s_me_1",
                            photo = AuraPhoto.ARCHITECTURE,
                            caption = "Testing new Frost Glass surfaces with AuraKit Compose",
                            timeAgo = "22m",
                            locationTag = "Doxart Studio"
                        )
                    ),
                    isSeen = false
                ),
                AuraStory(
                    user = clara,
                    slides = listOf(
                        AuraStorySlide(
                            id = "s_clara_1",
                            photo = AuraPhoto.BOSPHORUS,
                            filter = PhotoFilter.WARM_FILM,
                            caption = "Calmest golden hour tones along the ferry crossing.",
                            timeAgo = "1h",
                            locationTag = "Bosphorus Strait"
                        ),
                        AuraStorySlide(
                            id = "s_clara_2",
                            photo = AuraPhoto.GOLDEN_WATER,
                            filter = PhotoFilter.VIVID,
                            caption = "Last amber reflections across the water.",
                            timeAgo = "48m",
                            locationTag = "Waterfront Pier"
                        )
                    ),
                    isSeen = false
                ),
                AuraStory(
                    user = liam,
                    slides = listOf(
                        AuraStorySlide(
                            id = "s_liam_1",
                            photo = AuraPhoto.COFFEE,
                            caption = "08:15 AM — first pour-over and flat white ready.",
                            timeAgo = "2h",
                            locationTag = "Copenhagen, Denmark"
                        )
                    ),
                    isSeen = false
                ),
                AuraStory(
                    user = hana,
                    slides = listOf(
                        AuraStorySlide(
                            id = "s_hana_1",
                            photo = AuraPhoto.MONO_GALLERY,
                            filter = PhotoFilter.NOIR,
                            caption = "Diagonal skylight beams carving through raw concrete.",
                            timeAgo = "3h",
                            locationTag = "Kunsthaus Atrium"
                        ),
                        AuraStorySlide(
                            id = "s_hana_2",
                            photo = AuraPhoto.ARCHITECTURE,
                            caption = "Warm slatted oak balancing brutalist geometry.",
                            timeAgo = "3h",
                            locationTag = "Gallery Level 2"
                        )
                    ),
                    isSeen = false
                ),
                AuraStory(
                    user = mateo,
                    slides = listOf(
                        AuraStorySlide(
                            id = "s_mateo_1",
                            photo = AuraPhoto.ALPINE,
                            filter = PhotoFilter.COOL_MIST,
                            caption = "Blue-hour stillness at 2,400 meters.",
                            timeAgo = "5h",
                            locationTag = "Dolomites, Italy"
                        )
                    ),
                    isSeen = true
                ),
                AuraStory(
                    user = noa,
                    slides = listOf(
                        AuraStorySlide(
                            id = "s_noa_1",
                            photo = AuraPhoto.MINIMAL_TABLE,
                            filter = PhotoFilter.WARM_FILM,
                            caption = "Linen curtain shadows over honed travertine.",
                            timeAgo = "6h",
                            locationTag = "Le Marais, Paris"
                        )
                    ),
                    isSeen = true
                )
            )
        )

        posts.addAll(
            listOf(
                AuraPost(
                    id = "p1",
                    author = clara,
                    location = "Bosphorus, Istanbul",
                    slides = listOf(
                        AuraPhotoSlide(AuraPhoto.BOSPHORUS, PhotoFilter.ORIGINAL),
                        AuraPhotoSlide(AuraPhoto.GOLDEN_WATER, PhotoFilter.WARM_FILM)
                    ),
                    caption = "As the evening ferry crossed the channel, sky and sea melted into one warm amber gradient. Favorite 35mm frame of the week.",
                    tags = listOf("#goldenhour", "#35mm", "#waterfront"),
                    timeAgo = "24 minutes ago",
                    likesCount = 1_842,
                    isLiked = true,
                    comments = listOf(
                        AuraComment("c1", hana, "The haze gradient and horizon balance look unreal.", "18m", 14),
                        AuraComment("c2", liam, "Which lens did you shoot this on? Super filmic tone.", "9m", 5)
                    ),
                    category = "City"
                ),
                AuraPost(
                    id = "p2",
                    author = liam,
                    location = "Nørrebro, Copenhagen",
                    slides = listOf(
                        AuraPhotoSlide(AuraPhoto.COFFEE, PhotoFilter.ORIGINAL),
                        AuraPhotoSlide(AuraPhoto.MINIMAL_TABLE, PhotoFilter.WARM_FILM)
                    ),
                    caption = "Morning shadows drifting across linen curtains and a fresh Ethiopian flat white in handmade speckled ceramic.",
                    tags = listOf("#coffee", "#minimalism", "#morningritual"),
                    timeAgo = "2 hours ago",
                    likesCount = 964,
                    isBookmarked = true,
                    comments = listOf(
                        AuraComment("c3", noa, "That travertine table texture is gorgeous.", "1h", 8)
                    ),
                    category = "Coffee"
                ),
                AuraPost(
                    id = "p3",
                    author = hana,
                    location = "Kunsthaus, Zurich",
                    slides = listOf(
                        AuraPhotoSlide(AuraPhoto.ARCHITECTURE, PhotoFilter.ORIGINAL),
                        AuraPhotoSlide(AuraPhoto.MONO_GALLERY, PhotoFilter.NOIR)
                    ),
                    caption = "Geometric skylights redraw the concrete atrium every single hour. Swipe for the monochrome study.",
                    tags = listOf("#architecture", "#brutalism", "#daylight"),
                    timeAgo = "5 hours ago",
                    likesCount = 3_415,
                    comments = listOf(
                        AuraComment("c4", clara, "That second black-and-white frame belongs on a gallery wall.", "4h", 27),
                        AuraComment("c5", currentUser, "Pure form and light — fits the AuraKit aesthetic.", "2h", 19)
                    ),
                    category = "Architecture"
                ),
                AuraPost(
                    id = "p4",
                    author = mateo,
                    location = "Lago di Braies, Dolomites",
                    slides = listOf(
                        AuraPhotoSlide(AuraPhoto.ALPINE, PhotoFilter.ORIGINAL),
                        AuraPhotoSlide(AuraPhoto.MIST_PEAKS, PhotoFilter.COOL_MIST)
                    ),
                    caption = "Ten minutes before sunrise hits the ridge. When the wind stops completely, the alpine lake turns into glass.",
                    tags = listOf("#nature", "#dolomites", "#sunrise"),
                    timeAgo = "9 hours ago",
                    likesCount = 2_690,
                    comments = listOf(
                        AuraComment("c6", liam, "Those blue-hour tones are incredible.", "7h", 11)
                    ),
                    category = "Nature"
                ),
                AuraPost(
                    id = "p5",
                    author = currentUser,
                    location = "Doxart Studio",
                    slides = listOf(
                        AuraPhotoSlide(AuraPhoto.MONO_GALLERY, PhotoFilter.NOIR),
                        AuraPhotoSlide(AuraPhoto.ARCHITECTURE, PhotoFilter.COOL_MIST)
                    ),
                    caption = "Light and geometry study ahead of the next mobile interface release. Quiet structure always ages well.",
                    tags = listOf("#aurakit", "#design", "#monochrome"),
                    timeAgo = "1 day ago",
                    likesCount = 1_520,
                    isLiked = true,
                    comments = listOf(
                        AuraComment("c7", hana, "Framing and contrast balance feel super refined.", "20h", 16)
                    ),
                    category = "Architecture"
                ),
                AuraPost(
                    id = "p6",
                    author = currentUser,
                    location = "Harbor Promenade",
                    slides = listOf(
                        AuraPhotoSlide(AuraPhoto.GOLDEN_WATER, PhotoFilter.WARM_FILM)
                    ),
                    caption = "A warm frame left over from weekend sunset.",
                    tags = listOf("#sunset", "#film"),
                    timeAgo = "3 days ago",
                    likesCount = 1_190,
                    comments = emptyList(),
                    category = "City"
                )
            )
        )

        reels.addAll(
            listOf(
                AuraReel(
                    id = "r1",
                    author = clara,
                    photo = AuraPhoto.BOSPHORUS,
                    filter = PhotoFilter.WARM_FILM,
                    caption = "The 6:45 PM ferry crossing during golden hour #cinematic #harbor",
                    audioName = "Original Audio · clara.frames (Ambient Tape)",
                    likesCount = 18_400,
                    commentsCount = 342,
                    sharesCount = 1_210,
                    isLiked = true
                ),
                AuraReel(
                    id = "r2",
                    author = hana,
                    photo = AuraPhoto.ARCHITECTURE,
                    filter = PhotoFilter.ORIGINAL,
                    caption = "Four hours of daylight moving across brutalist concrete #architecture #timelapse",
                    audioName = "Nils Frahm · Says (Edit)",
                    likesCount = 24_900,
                    commentsCount = 518,
                    sharesCount = 2_890
                ),
                AuraReel(
                    id = "r3",
                    author = mateo,
                    photo = AuraPhoto.ALPINE,
                    filter = PhotoFilter.COOL_MIST,
                    caption = "05:30 AM mist lifting across the alpine valley #nature #dolomites",
                    audioName = "Original Audio · Alpine Morning Wind",
                    likesCount = 31_200,
                    commentsCount = 612,
                    sharesCount = 4_120,
                    isBookmarked = true
                ),
                AuraReel(
                    id = "r4",
                    author = liam,
                    photo = AuraPhoto.COFFEE,
                    filter = PhotoFilter.WARM_FILM,
                    caption = "One-take microfoam and crisp flat white pour #barista #coffee",
                    audioName = "Lo-Fi Espresso · Morning Keys",
                    likesCount = 12_750,
                    commentsCount = 189,
                    sharesCount = 870
                )
            )
        )

        notifications.addAll(
            listOf(
                AuraNotification(
                    id = "n1",
                    actor = clara,
                    type = NotificationType.LIKE,
                    message = "liked your post.",
                    timeAgo = "4m",
                    previewPhoto = AuraPhoto.MONO_GALLERY,
                    isUnread = true
                ),
                AuraNotification(
                    id = "n2",
                    actor = hana,
                    type = NotificationType.COMMENT,
                    message = "commented: \"Framing and contrast balance feel super refined.\"",
                    timeAgo = "22m",
                    previewPhoto = AuraPhoto.MONO_GALLERY,
                    isUnread = true
                ),
                AuraNotification(
                    id = "n3",
                    actor = mateo,
                    type = NotificationType.FOLLOW,
                    message = "started following you.",
                    timeAgo = "1h",
                    isUnread = true
                ),
                AuraNotification(
                    id = "n4",
                    actor = liam,
                    type = NotificationType.MENTION,
                    message = "mentioned you in a story.",
                    timeAgo = "3h",
                    previewPhoto = AuraPhoto.COFFEE,
                    isUnread = false
                ),
                AuraNotification(
                    id = "n5",
                    actor = noa,
                    type = NotificationType.LIKE,
                    message = "and 48 others liked your post.",
                    timeAgo = "5h",
                    previewPhoto = AuraPhoto.GOLDEN_WATER,
                    isUnread = false
                )
            )
        )

        conversations.addAll(
            listOf(
                AuraConversation(
                    id = "dm1",
                    peer = clara,
                    lastTime = "12m",
                    unreadCount = 2,
                    messages = listOf(
                        AuraDirectMessage("m1", false, "Hey! Your new monochrome architectural series looks super clean.", "24m"),
                        AuraDirectMessage("m2", true, "Thanks Clara! Your golden-hour ferry shot is stunning too.", "18m"),
                        AuraDirectMessage("m3", false, "Want to do a weekend photo walk by the harbor?", "12m")
                    )
                ),
                AuraConversation(
                    id = "dm2",
                    peer = hana,
                    lastTime = "2h",
                    unreadCount = 0,
                    messages = listOf(
                        AuraDirectMessage("m4", false, "You have to see the museum atrium around 10 AM light.", "3h"),
                        AuraDirectMessage("m5", true, "Added to my list — stopping by next week!", "2h")
                    )
                ),
                AuraConversation(
                    id = "dm3",
                    peer = liam,
                    lastTime = "5h",
                    unreadCount = 1,
                    messages = listOf(
                        AuraDirectMessage("m6", false, "Fresh Ethiopian roast just landed, drop by to try it.", "5h")
                    )
                ),
                AuraConversation(
                    id = "dm4",
                    peer = mateo,
                    lastTime = "1d",
                    unreadCount = 0,
                    isMuted = true,
                    messages = listOf(
                        AuraDirectMessage("m7", false, "Shared the alpine trail GPX route with you.", "1d")
                    )
                )
            )
        )
    }

    val unreadNotificationsCount: Int
        get() = notifications.count { it.isUnread }

    val unreadMessagesCount: Int
        get() = conversations.sumOf { it.unreadCount }

    fun showToast(message: String) {
        toastMessage = message
    }

    fun togglePostLike(postId: String, forceLikeOnly: Boolean = false) {
        val index = posts.indexOfFirst { it.id == postId }
        if (index == -1) return
        val post = posts[index]
        if (forceLikeOnly && post.isLiked) return
        val nowLiked = if (forceLikeOnly) true else !post.isLiked
        posts[index] = post.copy(
            isLiked = nowLiked,
            likesCount = if (nowLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
        )
    }

    fun togglePostBookmark(postId: String) {
        val index = posts.indexOfFirst { it.id == postId }
        if (index == -1) return
        val post = posts[index]
        val nowSaved = !post.isBookmarked
        posts[index] = post.copy(isBookmarked = nowSaved)
        showToast(if (nowSaved) "Saved to collection" else "Removed from saved")
    }

    fun addComment(postId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val index = posts.indexOfFirst { it.id == postId }
        if (index == -1) return
        val post = posts[index]
        val newComment = AuraComment(
            id = "c_${++idCounter}",
            author = currentUser,
            text = clean,
            timeAgo = "Now"
        )
        posts[index] = post.copy(comments = post.comments + newComment)
    }

    fun toggleCommentLike(postId: String, commentId: String) {
        val index = posts.indexOfFirst { it.id == postId }
        if (index == -1) return
        val post = posts[index]
        val updated = post.comments.map { comment ->
            if (comment.id == commentId) {
                val liked = !comment.isLiked
                comment.copy(
                    isLiked = liked,
                    likesCount = if (liked) comment.likesCount + 1 else (comment.likesCount - 1).coerceAtLeast(0)
                )
            } else comment
        }
        posts[index] = post.copy(comments = updated)
    }

    fun deletePost(postId: String) {
        posts.removeAll { it.id == postId }
        if (activeDetailPostId == postId) activeDetailPostId = null
        showToast("Post deleted")
    }

    fun publishPost(
        photo: AuraPhoto,
        filter: PhotoFilter,
        caption: String,
        location: String,
        hideLikeCount: Boolean,
        commentsDisabled: Boolean
    ) {
        val newPost = AuraPost(
            id = "p_${++idCounter}",
            author = currentUser,
            location = location.trim().ifEmpty { "Doxart Studio" },
            slides = listOf(AuraPhotoSlide(photo, filter)),
            caption = caption.trim().ifEmpty { photo.title },
            tags = listOf("#aura", "#${photo.category.lowercase()}"),
            timeAgo = "Just now",
            likesCount = 1,
            isLiked = true,
            hideLikeCount = hideLikeCount,
            commentsDisabled = commentsDisabled,
            category = photo.category
        )
        posts.add(0, newPost)
        selectedTab = AuraTab.FEED
        showToast("Post published")
    }

    fun markStorySeen(userId: String) {
        val index = stories.indexOfFirst { it.user.id == userId }
        if (index != -1 && !stories[index].isSeen) {
            stories[index] = stories[index].copy(isSeen = true)
        }
    }

    fun toggleFollowUser(userId: String) {
        val index = users.indexOfFirst { it.id == userId }
        if (index == -1) return
        val u = users[index]
        val nowFollowing = !u.isFollowing
        users[index] = u.copy(
            isFollowing = nowFollowing,
            followersCount = if (nowFollowing) u.followersCount + 1 else (u.followersCount - 1).coerceAtLeast(0)
        )
        currentUser = currentUser.copy(
            followingCount = if (nowFollowing) currentUser.followingCount + 1 else (currentUser.followingCount - 1).coerceAtLeast(0)
        )
        for (i in posts.indices) {
            if (posts[i].author.id == userId) {
                posts[i] = posts[i].copy(author = users[index])
            }
        }
        for (i in reels.indices) {
            if (reels[i].author.id == userId) {
                reels[i] = reels[i].copy(author = users[index])
            }
        }
        for (i in notifications.indices) {
            if (notifications[i].actor.id == userId) {
                notifications[i] = notifications[i].copy(actor = users[index])
            }
        }
    }

    fun toggleReelLike(reelId: String, forceLikeOnly: Boolean = false) {
        val index = reels.indexOfFirst { it.id == reelId }
        if (index == -1) return
        val reel = reels[index]
        if (forceLikeOnly && reel.isLiked) return
        val nowLiked = if (forceLikeOnly) true else !reel.isLiked
        reels[index] = reel.copy(
            isLiked = nowLiked,
            likesCount = if (nowLiked) reel.likesCount + 1 else (reel.likesCount - 1).coerceAtLeast(0)
        )
    }

    fun toggleReelBookmark(reelId: String) {
        val index = reels.indexOfFirst { it.id == reelId }
        if (index == -1) return
        val reel = reels[index]
        val saved = !reel.isBookmarked
        reels[index] = reel.copy(isBookmarked = saved)
        showToast(if (saved) "Reel saved" else "Removed from saved")
    }

    fun markAllNotificationsRead() {
        for (i in notifications.indices) {
            if (notifications[i].isUnread) {
                notifications[i] = notifications[i].copy(isUnread = false)
            }
        }
    }

    fun sendDirectMessage(conversationId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val index = conversations.indexOfFirst { it.id == conversationId }
        if (index == -1) return
        val conv = conversations[index]
        val msg = AuraDirectMessage(
            id = "m_${++idCounter}",
            fromMe = true,
            text = clean,
            timeAgo = "Now"
        )
        conversations[index] = conv.copy(
            lastTime = "Now",
            unreadCount = 0,
            messages = conv.messages + msg
        )
    }

    fun markConversationRead(conversationId: String) {
        val index = conversations.indexOfFirst { it.id == conversationId }
        if (index != -1 && conversations[index].unreadCount > 0) {
            conversations[index] = conversations[index].copy(unreadCount = 0)
        }
    }

    fun toggleConversationMute(conversationId: String) {
        val index = conversations.indexOfFirst { it.id == conversationId }
        if (index == -1) return
        val conv = conversations[index]
        val muted = !conv.isMuted
        conversations[index] = conv.copy(isMuted = muted)
        showToast(if (muted) "Muted ${conv.peer.displayName}" else "Unmuted ${conv.peer.displayName}")
    }

    fun deleteConversation(conversationId: String) {
        conversations.removeAll { it.id == conversationId }
        showToast("Conversation deleted")
    }

    fun sendPostToUser(postId: String, user: AuraUser) {
        val post = posts.firstOrNull { it.id == postId } ?: return
        val existingIdx = conversations.indexOfFirst { it.peer.id == user.id }
        val shareText = "Shared a post: \"${post.caption.take(44)}...\""
        if (existingIdx != -1) {
            sendDirectMessage(conversations[existingIdx].id, shareText)
        } else {
            conversations.add(
                0,
                AuraConversation(
                    id = "dm_${++idCounter}",
                    peer = user,
                    lastTime = "Now",
                    unreadCount = 0,
                    messages = listOf(
                        AuraDirectMessage("m_${++idCounter}", true, shareText, "Now")
                    )
                )
            )
        }
        showToast("Sent to ${user.displayName}")
    }

    fun updateProfile(displayName: String, handle: String, bio: String, website: String) {
        val updated = currentUser.copy(
            displayName = displayName.trim().ifEmpty { currentUser.displayName },
            handle = handle.trim().removePrefix("@").ifEmpty { currentUser.handle },
            bio = bio.trim(),
            website = website.trim()
        )
        currentUser = updated
        for (i in posts.indices) {
            if (posts[i].author.id == "me") {
                posts[i] = posts[i].copy(author = updated)
            }
        }
        for (i in stories.indices) {
            if (stories[i].user.id == "me") {
                stories[i] = stories[i].copy(user = updated)
            }
        }
        showToast("Profile updated")
    }
}

@Composable
fun rememberAuraGramState(initialDarkMode: Boolean): AuraGramState {
    return remember { AuraGramState(initialDarkMode) }
}
