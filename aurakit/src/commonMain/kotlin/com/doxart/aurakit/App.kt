package com.doxart.aurakit

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.doxart.aurakit.components.appbar.AuraPopTopBar
import com.doxart.aurakit.components.appbar.AuraTopAppBar
import com.doxart.aurakit.components.appbar.AuraTopBarActionButton
import com.doxart.aurakit.components.appbar.AuraTopBarActionCapsule
import com.doxart.aurakit.components.appbar.AuraTopBarProgressActionButton
import com.doxart.aurakit.components.button.AuraBarIconButton
import com.doxart.aurakit.components.button.AuraButton
import com.doxart.aurakit.components.button.AuraButtonLoaderStyle
import com.doxart.aurakit.components.button.AuraButtonSize
import com.doxart.aurakit.components.button.AuraButtonVariant
import com.doxart.aurakit.components.button.AuraConfirmButton
import com.doxart.aurakit.components.button.AuraDotIconButton
import com.doxart.aurakit.components.button.AuraIconButton
import com.doxart.aurakit.components.button.AuraLoadingButton
import com.doxart.aurakit.components.button.AuraVerticalButton
import com.doxart.aurakit.components.chip.AuraActionChip
import com.doxart.aurakit.components.chip.AuraSelectableChip
import com.doxart.aurakit.components.input.AuraSearchField
import com.doxart.aurakit.components.input.AuraTextField
import com.doxart.aurakit.components.list.AuraDetailRow
import com.doxart.aurakit.components.list.AuraSettingsItem
import com.doxart.aurakit.components.modal.AuraBottomBarSheetOverlay
import com.doxart.aurakit.components.modal.AuraConfirmDialog
import com.doxart.aurakit.components.modal.AuraSheetDialog
import com.doxart.aurakit.components.navigation.AuraBottomBarItem
import com.doxart.aurakit.components.navigation.AuraExpandableBottomBar
import com.doxart.aurakit.components.navigation.rememberAuraBottomBarState
import com.doxart.aurakit.components.picker.AuraDateTimePickerDialog
import com.doxart.aurakit.components.picker.AuraDateTimePickerMode
import com.doxart.aurakit.components.popup.AuraPopupBox
import com.doxart.aurakit.components.popup.AuraPopupMenuItem
import com.doxart.aurakit.components.swipe.AuraSwipeAction
import com.doxart.aurakit.components.swipe.AuraSwipeableCard
import com.doxart.aurakit.components.swipe.AuraSwipeableItem
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraDarkColors
import com.doxart.aurakit.theme.AuraLightColors
import com.doxart.aurakit.theme.AuraTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

private data class DemoSwipeRow(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    var isDarkTheme by remember { mutableStateOf(true) }
    val colors = if (isDarkTheme) AuraDarkColors else AuraLightColors

    AuraTheme(
        darkTheme = isDarkTheme,
        colors = colors
    ) {
        val scope = rememberCoroutineScope()
        val listState = rememberLazyListState()
        val bottomBarState = rememberAuraBottomBarState()
        var selectedTab by remember { mutableIntStateOf(0) }
        var searchQuery by remember { mutableStateOf("") }
        var isFilterActive by remember { mutableStateOf(false) }
        var isDotsLoading by remember { mutableStateOf(false) }
        var isSpinnerLoading by remember { mutableStateOf(false) }
        var isIconLoading by remember { mutableStateOf(false) }
        var swipedId by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
            if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0 && !bottomBarState.isExpanded) {
                bottomBarState.expand()
            }
        }

        // New batch states
        var textFieldValue by remember { mutableStateOf("") }
        var searchFieldValue by remember { mutableStateOf("") }
        var selectedChip by remember { mutableStateOf("All") }
        var notificationsEnabled by remember { mutableStateOf(true) }
        var popupExpanded by remember { mutableStateOf(false) }
        var selectedCurrency by remember { mutableStateOf("USD") }
        var showSheetDialog by remember { mutableStateOf(false) }
        var showConfirmDialog by remember { mutableStateOf(false) }
        var showDatePicker by remember { mutableStateOf(false) }
        var datePickerMode by remember { mutableStateOf(AuraDateTimePickerMode.PastOrPresent) }
        var selectedDateEpoch by remember { mutableStateOf(Clock.System.now().toEpochMilliseconds()) }
        val formattedSelectedDate = remember(selectedDateEpoch) {
            val dt = Instant.fromEpochMilliseconds(selectedDateEpoch)
                .toLocalDateTime(TimeZone.currentSystemDefault())
            val d = dt.day.toString().padStart(2, '0')
            val m = (dt.month.ordinal + 1).toString().padStart(2, '0')
            val h = dt.hour.toString().padStart(2, '0')
            val min = dt.minute.toString().padStart(2, '0')
            "$d.$m.${dt.year} $h:$min"
        }

        val navItems = remember {
            listOf(
                AuraBottomBarItem("home", "Home", AuraIcons.Home),
                AuraBottomBarItem("wallet", "Wallet", AuraIcons.Wallet),
                AuraBottomBarItem("calendar", "Events", AuraIcons.Calendar)
            )
        }

        val demoRows = remember {
            mutableStateListOf(
                DemoSwipeRow("1", "Spotify Premium", "Monthly subscription", "-$10.99", AuraIcons.Bell),
                DemoSwipeRow("2", "Cloud Storage", "2 TB Family Plan", "-$9.99", AuraIcons.Wallet),
                DemoSwipeRow("3", "Gym Membership", "Auto-renew active", "-$39.00", AuraIcons.Calendar)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AuraTheme.colors.background)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(bottomBarState.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = 104.dp,
                    bottom = 120.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    SectionLabel("PopTopBar")
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = AuraTheme.colors.surface,
                        shape = AuraTheme.shapes.xl
                    ) {
                        AuraPopTopBar(
                            modifier = Modifier.padding(14.dp),
                            title = "Modal Header",
                            onBack = {},
                            onContinue = {}
                        )
                    }
                }

                item {
                    SectionLabel("Inputs & Search")
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AuraTextField(
                            value = textFieldValue,
                            onValueChange = { textFieldValue = it },
                            label = "CARD HOLDER",
                            placeholder = "Enter full name",
                            leadingIcon = AuraIcons.Wallet
                        )
                        AuraSearchField(
                            value = searchFieldValue,
                            onValueChange = { searchFieldValue = it },
                            placeholder = "Search transactions..."
                        )
                    }
                }

                item {
                    SectionLabel("Chips & Popup Menu")
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("All", "Subscriptions", "Bills").forEach { chip ->
                            AuraSelectableChip(
                                title = chip,
                                selected = selectedChip == chip,
                                icon = AuraIcons.Filter,
                                onClick = { selectedChip = chip }
                            )
                        }
                        AuraPopupBox(
                            expanded = popupExpanded,
                            onDismissRequest = { popupExpanded = false },
                            popupWidth = 170.dp,
                            popupContent = {
                                listOf("USD", "EUR", "TRY").forEach { code ->
                                    AuraPopupMenuItem(
                                        title = code,
                                        icon = AuraIcons.Wallet,
                                        isSelected = selectedCurrency == code,
                                        onClick = {
                                            selectedCurrency = code
                                            popupExpanded = false
                                        }
                                    )
                                }
                            }
                        ) {
                            AuraActionChip(
                                title = "Currency: $selectedCurrency",
                                icon = AuraIcons.Swap,
                                onClick = { popupExpanded = true }
                            )
                        }
                    }
                }

                item {
                    SectionLabel("Settings, Switch & Detail Rows")
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = AuraTheme.colors.surface,
                        shape = AuraTheme.shapes.xl
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            AuraSettingsItem(
                                text = "Smart Notifications",
                                description = "Remind before subscription renewals",
                                icon = AuraIcons.Bell,
                                isHighlighted = true,
                                hasSwitch = true,
                                checked = notificationsEnabled,
                                onCheckedChange = { notificationsEnabled = it }
                            )
                            AuraSettingsItem(
                                text = "Date & Time Picker",
                                description = "Selected: $formattedSelectedDate",
                                icon = AuraIcons.Calendar,
                                onClick = {
                                    datePickerMode = AuraDateTimePickerMode.PastOrPresent
                                    showDatePicker = true
                                }
                            )
                            AuraSettingsItem(
                                text = "Future Reminder Picker",
                                description = "Future-only mode with +1h / Tomorrow / Next Week",
                                icon = AuraIcons.Clock,
                                onClick = {
                                    datePickerMode = AuraDateTimePickerMode.FutureOnly
                                    showDatePicker = true
                                }
                            )
                            AuraSettingsItem(
                                text = "Open Sheet Dialog",
                                description = "Drag-to-dismiss modal sheet",
                                icon = AuraIcons.Calendar,
                                onClick = { showSheetDialog = true }
                            )
                            AuraSettingsItem(
                                text = "Open Confirm Dialog",
                                description = "Destructive confirmation card",
                                icon = AuraIcons.Trash,
                                iconTint = AuraTheme.colors.error,
                                onClick = { showConfirmDialog = true }
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AuraDetailRow(
                                    label = "Currency",
                                    value = selectedCurrency,
                                    subValue = "(Default)",
                                    icon = AuraIcons.Wallet
                                )
                                AuraDetailRow(
                                    label = "Theme",
                                    value = if (isDarkTheme) "Dark" else "Light"
                                )
                            }
                        }
                    }
                }

                item {
                    SectionLabel("Buttons & Loaders")
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AuraLoadingButton(
                            text = "Dots Loader CTA",
                            isLoading = isDotsLoading,
                            loaderStyle = AuraButtonLoaderStyle.Dots,
                            onClick = {
                                scope.launch {
                                    isDotsLoading = true
                                    delay(1800)
                                    isDotsLoading = false
                                }
                            }
                        )
                        AuraLoadingButton(
                            text = "Circular Loader CTA",
                            loadingText = "Processing...",
                            isLoading = isSpinnerLoading,
                            loaderStyle = AuraButtonLoaderStyle.Circular,
                            variant = AuraButtonVariant.Secondary,
                            onClick = {
                                scope.launch {
                                    isSpinnerLoading = true
                                    delay(1800)
                                    isSpinnerLoading = false
                                }
                            }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AuraButton(
                                text = "Surface",
                                variant = AuraButtonVariant.Surface,
                                size = AuraButtonSize.Small,
                                leadingIcon = AuraIcons.Plus,
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                            AuraButton(
                                text = "Outlined",
                                variant = AuraButtonVariant.Outlined,
                                size = AuraButtonSize.Small,
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                            AuraButton(
                                text = "Glass",
                                variant = AuraButtonVariant.Glass,
                                size = AuraButtonSize.Small,
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            )
                        }
                        AuraConfirmButton(
                            text = "Cancel Subscription",
                            confirmText = "Tap Again to Confirm",
                            onConfirm = {}
                        )
                    }
                }

                item {
                    SectionLabel("Icon & Vertical Buttons")
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AuraIconButton(
                            icon = AuraIcons.Plus,
                            isLoading = isIconLoading,
                            onClick = {
                                scope.launch {
                                    isIconLoading = true
                                    delay(1400)
                                    isIconLoading = false
                                }
                            }
                        )
                        AuraDotIconButton(
                            icon = AuraIcons.Bell,
                            showDot = true,
                            onClick = {}
                        )
                        AuraBarIconButton(
                            icon = AuraIcons.Close,
                            isPrimary = false,
                            onClick = {}
                        )
                        AuraBarIconButton(
                            icon = AuraIcons.Check,
                            isPrimary = true,
                            onClick = {}
                        )
                        AuraVerticalButton(
                            icon = AuraIcons.Swap,
                            text = "Transfer",
                            onClick = {}
                        )
                    }
                }

                item {
                    SectionLabel("Swipeable Items (Swipe Left)")
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = AuraTheme.colors.surface,
                        shape = AuraTheme.shapes.xl
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            demoRows.forEachIndexed { index, row ->
                                AuraSwipeableItem(
                                    actions = listOf(
                                        AuraSwipeAction(
                                            id = "edit",
                                            icon = AuraIcons.Edit,
                                            contentDescription = "Edit",
                                            containerColor = AuraTheme.colors.warning,
                                            contentColor = Color.White,
                                            onClick = {}
                                        ),
                                        AuraSwipeAction(
                                            id = "done",
                                            icon = AuraIcons.Check,
                                            contentDescription = "Mark Paid",
                                            containerColor = AuraTheme.colors.success,
                                            contentColor = Color.White,
                                            onClick = {}
                                        ),
                                        AuraSwipeAction(
                                            id = "delete",
                                            icon = AuraIcons.Trash,
                                            contentDescription = "Delete",
                                            containerColor = AuraTheme.colors.error,
                                            contentColor = Color.White,
                                            onClick = {
                                                demoRows.removeAll { it.id == row.id }
                                                if (swipedId == row.id) swipedId = null
                                            }
                                        )
                                    ),
                                    isOtherSwiped = swipedId != null && swipedId != row.id,
                                    showDivider = index < demoRows.lastIndex,
                                    onSwipeStarted = { swipedId = row.id },
                                    onSwipeClosed = { if (swipedId == row.id) swipedId = null }
                                ) { isRevealed, closeSwipe ->
                                    AuraSwipeableCard(
                                        isRevealed = isRevealed,
                                        onClick = { if (isRevealed) closeSwipe() }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .background(
                                                        AuraTheme.colors.primary.copy(alpha = 0.16f),
                                                        RoundedCornerShape(14.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = row.icon,
                                                    contentDescription = null,
                                                    tint = AuraTheme.colors.primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = row.title,
                                                    style = AuraTheme.typography.titleMedium,
                                                    color = AuraTheme.colors.textPrimary
                                                )
                                                Text(
                                                    text = row.subtitle,
                                                    style = AuraTheme.typography.bodySmall,
                                                    color = AuraTheme.colors.textSecondary
                                                )
                                            }
                                            Text(
                                                text = row.amount,
                                                style = AuraTheme.typography.titleMedium,
                                                color = AuraTheme.colors.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AuraTopAppBar(
                modifier = Modifier.align(Alignment.TopCenter),
                header = if (bottomBarState.isExtra) "Search" else navItems[selectedTab].title,
                actions = {
                    AuraTopBarActionCapsule {
                        AuraTopBarProgressActionButton(
                            progress = 0.75f,
                            icon = AuraIcons.Wallet,
                            contentDescription = "Progress",
                            onClick = { bottomBarState.toggleExpand() }
                        )
                        AuraTopBarActionButton(
                            icon = AuraIcons.Filter,
                            contentDescription = "Filter",
                            isActive = isFilterActive,
                            onClick = { isFilterActive = !isFilterActive }
                        )
                        AuraTopBarActionButton(
                            icon = AuraIcons.Settings,
                            contentDescription = "Toggle Theme",
                            onClick = { isDarkTheme = !isDarkTheme }
                        )
                    }
                }
            )

            AuraExpandableBottomBar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .imePadding(),
                items = navItems,
                selectedIndex = selectedTab,
                isExpanded = bottomBarState.isExpanded,
                isExtra = bottomBarState.isExtra,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onTyping = { bottomBarState.isTyping = it },
                onItemSelected = { index, _ -> selectedTab = index },
                onToggleExpand = { bottomBarState.toggleExpand() },
                onActionClick = { bottomBarState.isExtra = true }
            )

            AuraBottomBarSheetOverlay()

            if (showSheetDialog) {
                AuraSheetDialog(
                    onDismiss = { showSheetDialog = false }
                ) { close ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        shape = AuraTheme.shapes.xxl,
                        color = AuraTheme.colors.surfaceVariant
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            AuraPopTopBar(
                                title = "Sheet Dialog",
                                onBack = close,
                                onContinue = close
                            )
                            AuraTextField(
                                value = textFieldValue,
                                onValueChange = { textFieldValue = it },
                                label = "NOTE",
                                placeholder = "Pull down to dismiss..."
                            )
                            AuraDetailRow(label = "Gesture", value = "Drag & Fling Enabled")
                        }
                    }
                }
            }

            if (showConfirmDialog) {
                AuraConfirmDialog(
                    title = "Delete Item?",
                    message = "This action cannot be undone. Are you sure you want to continue?",
                    confirmText = "Delete",
                    icon = AuraIcons.Trash,
                    onConfirm = {},
                    onDismiss = { showConfirmDialog = false }
                )
            }

            if (showDatePicker) {
                AuraDateTimePickerDialog(
                    initialEpochMillis = selectedDateEpoch,
                    title = if (datePickerMode == AuraDateTimePickerMode.FutureOnly) "Schedule Reminder" else "Select Date",
                    mode = datePickerMode,
                    onConfirm = { epoch ->
                        selectedDateEpoch = epoch
                    },
                    onDismiss = { showDatePicker = false }
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = AuraTheme.typography.labelMedium,
        color = AuraTheme.colors.textSecondary
    )
}
