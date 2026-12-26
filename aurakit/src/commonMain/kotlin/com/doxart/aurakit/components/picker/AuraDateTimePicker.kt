package com.doxart.aurakit.components.picker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doxart.aurakit.components.appbar.AuraPopTopBar
import com.doxart.aurakit.components.modal.AuraSheetDialog
import com.doxart.aurakit.components.popup.AuraPopupBox
import com.doxart.aurakit.components.popup.AuraPopupHorizontalAlignment
import com.doxart.aurakit.components.popup.AuraPopupPlacement
import com.doxart.aurakit.components.popup.LocalAuraPopupContainerColor
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.math.absoluteValue
import kotlin.math.ceil
import kotlin.time.Clock
import kotlin.time.Instant

enum class AuraDateTimePickerMode {
    PastOrPresent,
    FutureOnly,
    Any
}

@Immutable
data class AuraDateTimePickerStrings(
    val title: String = "Select Date",
    val timeTitle: String = "Time",
    val quickNow: String = "Now",
    val quickYesterday: String = "Yesterday",
    val quickLastWeek: String = "Last Week",
    val quickPlusOneHour: String = "In 1 Hour",
    val quickTomorrow: String = "Tomorrow",
    val quickNextWeek: String = "Next Week",
    val daySingleLabels: List<String> = listOf("M", "T", "W", "T", "F", "S", "S"),
    val dayShortLabels: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    val monthNames: List<String> = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
) {
    internal fun dayShortLabel(dayOfWeek: DayOfWeek): String {
        val index = (dayOfWeek.isoDayNumber - 1).coerceIn(0, dayShortLabels.lastIndex)
        return dayShortLabels.getOrElse(index) { "" }
    }

    internal fun monthName(monthNumber: Int): String {
        val index = (monthNumber - 1).coerceIn(0, monthNames.lastIndex)
        return monthNames.getOrElse(index) { monthNumber.toString() }
    }
}

internal data class AuraCalendarMonthData(
    val year: Int,
    val monthNumber: Int,
    val daysInMonth: Int,
    val leadingEmptyDays: Int
)

internal fun getAuraDaysInMonth(year: Int, month: Int): Int {
    return when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
        else -> 30
    }
}

/**
 * Reusable Date & Time Picker sheet dialog ported 1-to-1 from EasyWalletKMP's DateTimePickerPop
 * and adapted to AuraTheme.
 *
 * Features:
 * - Quick selection presets (Now / Yesterday / Last Week or In 1 Hour / Tomorrow / Next Week)
 * - Vertically scrolling multi-month calendar
 * - Anchored time tumbler popup powered by [AuraPopupBox]
 */
@Composable
fun AuraDateTimePickerDialog(
    onConfirm: (epochMillis: Long) -> Unit,
    onDismiss: () -> Unit,
    initialEpochMillis: Long = Clock.System.now().toEpochMilliseconds(),
    title: String? = null,
    mode: AuraDateTimePickerMode = AuraDateTimePickerMode.PastOrPresent,
    strings: AuraDateTimePickerStrings = AuraDateTimePickerStrings(),
    showQuickPresets: Boolean = true,
    showTimePicker: Boolean = true,
    enableDrag: Boolean = true,
    containerColor: Color = if (AuraTheme.colors.isDark) AuraTheme.colors.background else AuraTheme.colors.surfaceVariant,
    cardContainerColor: Color = if (AuraTheme.colors.isDark) AuraTheme.colors.surfaceVariant else AuraTheme.colors.surface,
    popupContainerColor: Color = AuraTheme.colors.surfaceElevated,
    selectedDayColor: Color = AuraTheme.colors.primary,
    selectedDayContentColor: Color = AuraTheme.colors.onPrimary,
    activeTimeColor: Color = AuraTheme.colors.secondary,
    shape: Shape = AuraTheme.shapes.xxl,
    cardShape: Shape = AuraTheme.shapes.xl
) {
    AuraSheetDialog(
        onDismiss = onDismiss,
        alignment = Alignment.BottomCenter,
        enableDrag = enableDrag,
        sheetContainerColor = containerColor
    ) { close ->
        AuraDateTimePickerSheetContent(
            initialEpochMillis = initialEpochMillis,
            title = title ?: strings.title,
            mode = mode,
            strings = strings,
            showQuickPresets = showQuickPresets,
            showTimePicker = showTimePicker,
            containerColor = containerColor,
            cardContainerColor = cardContainerColor,
            popupContainerColor = popupContainerColor,
            selectedDayColor = selectedDayColor,
            selectedDayContentColor = selectedDayContentColor,
            activeTimeColor = activeTimeColor,
            shape = shape,
            cardShape = cardShape,
            onConfirm = { epoch ->
                onConfirm(epoch)
                close()
            },
            onClose = close
        )
    }
}

/**
 * Embeddable Date & Time Picker sheet content ported 1-to-1 from EasyWalletKMP's
 * DateTimePickerSheetContent and adapted to AuraTheme.
 */
@Composable
fun AuraDateTimePickerSheetContent(
    initialEpochMillis: Long,
    onConfirm: (epochMillis: Long) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Select Date",
    mode: AuraDateTimePickerMode = AuraDateTimePickerMode.PastOrPresent,
    strings: AuraDateTimePickerStrings = AuraDateTimePickerStrings(),
    showQuickPresets: Boolean = true,
    showTimePicker: Boolean = true,
    containerColor: Color = if (AuraTheme.colors.isDark) AuraTheme.colors.background else AuraTheme.colors.surfaceVariant,
    cardContainerColor: Color = if (AuraTheme.colors.isDark) AuraTheme.colors.surfaceVariant else AuraTheme.colors.surface,
    popupContainerColor: Color = AuraTheme.colors.surfaceElevated,
    selectedDayColor: Color = AuraTheme.colors.primary,
    selectedDayContentColor: Color = AuraTheme.colors.onPrimary,
    activeTimeColor: Color = AuraTheme.colors.secondary,
    shape: Shape = AuraTheme.shapes.xxl,
    cardShape: Shape = AuraTheme.shapes.xl
) {
    val colors = AuraTheme.colors
    val coroutineScope = rememberCoroutineScope()
    val zone = remember { TimeZone.currentSystemDefault() }

    val todayDate = remember { Clock.System.now().toLocalDateTime(zone).date }
    val yesterdayDate = remember(todayDate) { todayDate.minus(DatePeriod(days = 1)) }
    val lastWeekDate = remember(todayDate) { todayDate.minus(DatePeriod(days = 7)) }
    val tomorrowDate = remember(todayDate) { todayDate.plus(DatePeriod(days = 1)) }
    val nextWeekDate = remember(todayDate) { todayDate.plus(DatePeriod(days = 7)) }
    val maxFutureDate = remember(todayDate) { todayDate.plus(DatePeriod(years = 1)) }

    val initialDt = remember(initialEpochMillis, mode) {
        val nowMs = Clock.System.now().toEpochMilliseconds()
        val epochToUse = if (mode == AuraDateTimePickerMode.FutureOnly && initialEpochMillis <= nowMs) {
            nowMs + 3600_000L
        } else {
            initialEpochMillis
        }
        val dt = Instant.fromEpochMilliseconds(epochToUse).toLocalDateTime(zone)
        val clampedDate = when (mode) {
            AuraDateTimePickerMode.FutureOnly -> when {
                dt.date < todayDate -> todayDate
                dt.date > maxFutureDate -> maxFutureDate
                else -> dt.date
            }
            AuraDateTimePickerMode.PastOrPresent -> if (dt.date > todayDate) todayDate else dt.date
            AuraDateTimePickerMode.Any -> dt.date
        }
        LocalDateTime(clampedDate, dt.time)
    }

    var selectedDate by remember(initialDt) { mutableStateOf(initialDt.date) }
    var selectedHour by remember(initialDt) { mutableIntStateOf(initialDt.hour) }
    var selectedMinute by remember(initialDt) { mutableIntStateOf(initialDt.minute) }

    var isTimePopupOpen by remember { mutableStateOf(false) }

    // Multi-month vertical scroll dataset
    val months = remember(mode, todayDate) {
        val list = mutableListOf<AuraCalendarMonthData>()
        val offsetRange = when (mode) {
            AuraDateTimePickerMode.FutureOnly -> 0..12
            AuraDateTimePickerMode.PastOrPresent -> -24..0
            AuraDateTimePickerMode.Any -> -12..12
        }
        for (offset in offsetRange) {
            val totalMonths = (todayDate.year * 12 + todayDate.month.ordinal) + offset
            val y = totalMonths / 12
            val m = (totalMonths % 12) + 1
            val firstOfMonth = LocalDate(y, m, 1)
            val leadingDays = firstOfMonth.dayOfWeek.isoDayNumber - 1
            val daysCount = getAuraDaysInMonth(y, m)
            list.add(
                AuraCalendarMonthData(
                    year = y,
                    monthNumber = m,
                    daysInMonth = daysCount,
                    leadingEmptyDays = leadingDays
                )
            )
        }
        list
    }

    val calendarListState = rememberLazyListState()

    val initialMonthIndex = remember(months, selectedDate, mode) {
        val idx = months.indexOfFirst { it.year == selectedDate.year && it.monthNumber == selectedDate.month.ordinal + 1 }
        if (idx >= 0) {
            idx
        } else {
            when (mode) {
                AuraDateTimePickerMode.FutureOnly -> 0
                AuraDateTimePickerMode.PastOrPresent -> months.lastIndex
                AuraDateTimePickerMode.Any -> months.size / 2
            }
        }
    }

    LaunchedEffect(Unit) {
        calendarListState.scrollToItem(initialMonthIndex)
    }

    val currentEpoch = remember(selectedDate, selectedHour, selectedMinute) {
        try {
            LocalDateTime(
                date = selectedDate,
                time = LocalTime(selectedHour, selectedMinute)
            ).toInstant(zone).toEpochMilliseconds()
        } catch (_: Exception) {
            null
        }
    }

    val nowEpoch = Clock.System.now().toEpochMilliseconds()
    val isConfirmEnabled = remember(currentEpoch, mode, nowEpoch, showTimePicker) {
        if (currentEpoch == null) return@remember false
        when (mode) {
            AuraDateTimePickerMode.FutureOnly -> {
                if (!showTimePicker) {
                    selectedDate in todayDate..maxFutureDate
                } else {
                    val minBoundary = nowEpoch + 3 * 60 * 1000L
                    val maxBoundary = nowEpoch + 366L * 86_400_000L
                    currentEpoch in minBoundary..maxBoundary
                }
            }
            AuraDateTimePickerMode.PastOrPresent -> {
                if (!showTimePicker) {
                    selectedDate <= todayDate
                } else {
                    currentEpoch <= nowEpoch + 60_000L
                }
            }
            AuraDateTimePickerMode.Any -> true
        }
    }

    val dividerColor = colors.outline.copy(alpha = if (colors.isDark) 0.75f else 0.9f)

    fun scrollToMonth(date: LocalDate) {
        val targetIdx = months.indexOfFirst { it.year == date.year && it.monthNumber == date.month.ordinal + 1 }
        if (targetIdx >= 0) {
            coroutineScope.launch { calendarListState.animateScrollToItem(targetIdx) }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        color = containerColor,
        shape = shape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Top Bar
            AuraPopTopBar(
                modifier = Modifier.padding(horizontal = 24.dp),
                title = title,
                continueEnabled = isConfirmEnabled,
                onContinue = {
                    currentEpoch?.let { onConfirm(it) }
                },
                onBack = onClose
            )

            // 1. Quick Presets
            if (showQuickPresets) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = cardShape,
                    color = cardContainerColor
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        if (mode == AuraDateTimePickerMode.FutureOnly) {
                            // +1 Hour
                            QuickOptionRow(
                                icon = AuraIcons.Clock,
                                iconTint = colors.warning,
                                title = strings.quickPlusOneHour,
                                trailingText = "",
                                onClick = {
                                    val plus1h = Instant.fromEpochMilliseconds(
                                        Clock.System.now().toEpochMilliseconds() + 3600_000L
                                    ).toLocalDateTime(zone)
                                    selectedDate = plus1h.date
                                    selectedHour = plus1h.hour
                                    selectedMinute = plus1h.minute
                                    scrollToMonth(plus1h.date)
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp, end = 16.dp),
                                color = dividerColor,
                                thickness = 0.75.dp
                            )

                            // Tomorrow
                            QuickOptionRow(
                                icon = AuraIcons.Calendar,
                                iconTint = colors.accent,
                                title = strings.quickTomorrow,
                                trailingText = strings.dayShortLabel(tomorrowDate.dayOfWeek),
                                onClick = {
                                    selectedDate = tomorrowDate
                                    selectedHour = 9
                                    selectedMinute = 0
                                    scrollToMonth(tomorrowDate)
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp, end = 16.dp),
                                color = dividerColor,
                                thickness = 0.75.dp
                            )

                            // Next Week
                            QuickOptionRow(
                                icon = AuraIcons.Armchair,
                                iconTint = colors.info,
                                title = strings.quickNextWeek,
                                trailingText = strings.dayShortLabel(nextWeekDate.dayOfWeek),
                                onClick = {
                                    selectedDate = nextWeekDate
                                    selectedHour = 9
                                    selectedMinute = 0
                                    scrollToMonth(nextWeekDate)
                                }
                            )
                        } else if (mode == AuraDateTimePickerMode.PastOrPresent) {
                            // Now
                            QuickOptionRow(
                                icon = AuraIcons.Sun,
                                iconTint = colors.warning,
                                title = strings.quickNow,
                                trailingText = strings.dayShortLabel(todayDate.dayOfWeek),
                                onClick = {
                                    val now = Clock.System.now().toLocalDateTime(zone)
                                    selectedDate = now.date
                                    selectedHour = now.hour
                                    selectedMinute = now.minute
                                    scrollToMonth(now.date)
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp, end = 16.dp),
                                color = dividerColor,
                                thickness = 0.75.dp
                            )

                            // Yesterday
                            QuickOptionRow(
                                icon = AuraIcons.Calendar,
                                iconTint = colors.accent,
                                title = strings.quickYesterday,
                                trailingText = strings.dayShortLabel(yesterdayDate.dayOfWeek),
                                onClick = {
                                    selectedDate = yesterdayDate
                                    scrollToMonth(yesterdayDate)
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp, end = 16.dp),
                                color = dividerColor,
                                thickness = 0.75.dp
                            )

                            // Last Week
                            QuickOptionRow(
                                icon = AuraIcons.Armchair,
                                iconTint = colors.info,
                                title = strings.quickLastWeek,
                                trailingText = strings.dayShortLabel(lastWeekDate.dayOfWeek),
                                onClick = {
                                    selectedDate = lastWeekDate
                                    scrollToMonth(lastWeekDate)
                                }
                            )
                        } else {
                            // Any mode: Now, Tomorrow, Next Week
                            QuickOptionRow(
                                icon = AuraIcons.Sun,
                                iconTint = colors.warning,
                                title = strings.quickNow,
                                trailingText = strings.dayShortLabel(todayDate.dayOfWeek),
                                onClick = {
                                    val now = Clock.System.now().toLocalDateTime(zone)
                                    selectedDate = now.date
                                    selectedHour = now.hour
                                    selectedMinute = now.minute
                                    scrollToMonth(now.date)
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp, end = 16.dp),
                                color = dividerColor,
                                thickness = 0.75.dp
                            )

                            QuickOptionRow(
                                icon = AuraIcons.Calendar,
                                iconTint = colors.accent,
                                title = strings.quickTomorrow,
                                trailingText = strings.dayShortLabel(tomorrowDate.dayOfWeek),
                                onClick = {
                                    selectedDate = tomorrowDate
                                    scrollToMonth(tomorrowDate)
                                }
                            )

                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 50.dp, end = 16.dp),
                                color = dividerColor,
                                thickness = 0.75.dp
                            )

                            QuickOptionRow(
                                icon = AuraIcons.Armchair,
                                iconTint = colors.info,
                                title = strings.quickNextWeek,
                                trailingText = strings.dayShortLabel(nextWeekDate.dayOfWeek),
                                onClick = {
                                    selectedDate = nextWeekDate
                                    scrollToMonth(nextWeekDate)
                                }
                            )
                        }
                    }
                }
            }

            // 2. Vertically Scrolling Calendar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Fixed Day of Week Header above the scrolling calendar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    strings.daySingleLabels.forEach { label ->
                        Text(
                            text = label,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textMuted
                        )
                    }
                }

                // Scrollable Month List (Downward continuous scroll)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    shape = cardShape,
                    color = cardContainerColor
                ) {
                    LazyColumn(
                        state = calendarListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        itemsIndexed(
                            items = months,
                            key = { _, m -> "${m.year}_${m.monthNumber}" }
                        ) { _, monthData ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Month Title
                                Text(
                                    text = "${strings.monthName(monthData.monthNumber)} ${monthData.year}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )

                                // Month Days Grid
                                val totalCells = monthData.leadingEmptyDays + monthData.daysInMonth
                                val rowsCount = ceil(totalCells / 7f).toInt()

                                for (r in 0 until rowsCount) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        for (col in 0 until 7) {
                                            val cellIndex = r * 7 + col
                                            val dayNumber = cellIndex - monthData.leadingEmptyDays + 1

                                            if (dayNumber !in 1..monthData.daysInMonth) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            } else {
                                                val dayDate = LocalDate(monthData.year, monthData.monthNumber, dayNumber)
                                                val isDisabled = when (mode) {
                                                    AuraDateTimePickerMode.FutureOnly -> dayDate < todayDate || dayDate > maxFutureDate
                                                    AuraDateTimePickerMode.PastOrPresent -> dayDate > todayDate
                                                    AuraDateTimePickerMode.Any -> false
                                                }
                                                val isSelected = dayDate == selectedDate
                                                val isToday = dayDate == todayDate

                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(34.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(32.dp)
                                                            .then(
                                                                when {
                                                                    isSelected -> Modifier.background(selectedDayColor, CircleShape)
                                                                    isToday -> Modifier.border(
                                                                        1.dp,
                                                                        selectedDayColor.copy(alpha = 0.65f),
                                                                        CircleShape
                                                                    )
                                                                    else -> Modifier
                                                                }
                                                            )
                                                            .then(
                                                                if (!isDisabled) {
                                                                    Modifier.clickable(
                                                                        interactionSource = remember { MutableInteractionSource() },
                                                                        indication = null
                                                                    ) {
                                                                        selectedDate = dayDate
                                                                    }
                                                                } else Modifier
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = dayNumber.toString(),
                                                            fontSize = 14.sp,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                            color = when {
                                                                isDisabled -> colors.textPrimary.copy(alpha = 0.22f)
                                                                isSelected -> selectedDayContentColor
                                                                isToday -> selectedDayColor
                                                                else -> colors.textPrimary.copy(alpha = 0.9f)
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Time Selector Row with AuraPopupBox Dropdown
            if (showTimePicker) {
                AuraPopupBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    expanded = isTimePopupOpen,
                    onDismissRequest = { isTimePopupOpen = false },
                    placement = AuraPopupPlacement.Top,
                    horizontalAlignment = AuraPopupHorizontalAlignment.End,
                    popupWidth = 180.dp,
                    shape = RoundedCornerShape(22.dp),
                    containerColor = popupContainerColor,
                    elevation = 16.dp,
                    popupContent = {
                        AuraTimeTumblerPopupContent(
                            selectedHour = selectedHour,
                            selectedMinute = selectedMinute,
                            onHourSelect = { selectedHour = it },
                            onMinuteSelect = { selectedMinute = it }
                        )
                    },
                    anchorContent = {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = cardShape,
                            color = cardContainerColor,
                            onClick = { isTimePopupOpen = !isTimePopupOpen }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = AuraIcons.Clock,
                                        contentDescription = strings.timeTitle,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = strings.timeTitle,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val formattedTime =
                                        "${selectedHour.toString().padStart(2, '0')}:${selectedMinute.toString().padStart(2, '0')}"
                                    Text(
                                        text = formattedTime,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isTimePopupOpen) activeTimeColor else colors.textPrimary
                                    )
                                    Icon(
                                        imageVector = if (isTimePopupOpen) AuraIcons.ChevronUp else AuraIcons.ChevronDown,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickOptionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailingText: String,
    onClick: () -> Unit
) {
    val colors = AuraTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                )
            }

            if (trailingText.isNotEmpty()) {
                Text(
                    text = trailingText,
                    fontSize = 14.sp,
                    color = colors.textMuted,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun AuraTimeTumblerPopupContent(
    selectedHour: Int,
    selectedMinute: Int,
    onHourSelect: (Int) -> Unit,
    onMinuteSelect: (Int) -> Unit
) {
    val colors = AuraTheme.colors
    val coroutineScope = rememberCoroutineScope()
    val hourPagerState = rememberPagerState(initialPage = selectedHour.coerceIn(0, 23)) { 24 }
    val minutePagerState = rememberPagerState(initialPage = selectedMinute.coerceIn(0, 59)) { 60 }

    LaunchedEffect(hourPagerState.currentPage) {
        onHourSelect(hourPagerState.currentPage)
    }

    LaunchedEffect(minutePagerState.currentPage) {
        onMinuteSelect(minutePagerState.currentPage)
    }

    LaunchedEffect(selectedHour) {
        if (hourPagerState.currentPage != selectedHour && selectedHour in 0..23) {
            hourPagerState.scrollToPage(selectedHour)
        }
    }
    LaunchedEffect(selectedMinute) {
        if (minutePagerState.currentPage != selectedMinute && selectedMinute in 0..59) {
            minutePagerState.scrollToPage(selectedMinute)
        }
    }

    val itemHeight = 36.dp
    val totalHeight = 150.dp
    val vPadding = (totalHeight - itemHeight) / 2

    val highlightColor = colors.textPrimary.copy(alpha = if (colors.isDark) 0.12f else 0.08f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(totalHeight),
        contentAlignment = Alignment.Center
    ) {
        // Center selection highlight pill across both columns
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(itemHeight)
                .background(highlightColor, RoundedCornerShape(8.dp))
        )

        // Two vertical pagers side-by-side
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Hours (00..23)
            VerticalPager(
                state = hourPagerState,
                contentPadding = PaddingValues(vertical = vPadding),
                pageSize = PageSize.Fixed(itemHeight),
                modifier = Modifier
                    .weight(1f)
                    .height(totalHeight)
            ) { page ->
                val pageOffset = ((hourPagerState.currentPage - page) + hourPagerState.currentPageOffsetFraction).absoluteValue
                val isSelected = pageOffset < 0.5f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .graphicsLayer {
                            alpha = (1f - (0.6f * pageOffset.coerceIn(0f, 1f))).coerceIn(0.25f, 1f)
                            scaleX = 1f - (0.1f * pageOffset.coerceIn(0f, 1f))
                            scaleY = 1f - (0.1f * pageOffset.coerceIn(0f, 1f))
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            coroutineScope.launch { hourPagerState.animateScrollToPage(page) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = page.toString().padStart(2, '0'),
                        fontSize = if (isSelected) 20.sp else 16.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) colors.textPrimary else colors.textPrimary.copy(alpha = 0.45f)
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Minutes (00..59)
            VerticalPager(
                state = minutePagerState,
                contentPadding = PaddingValues(vertical = vPadding),
                pageSize = PageSize.Fixed(itemHeight),
                modifier = Modifier
                    .weight(1f)
                    .height(totalHeight)
            ) { page ->
                val pageOffset = ((minutePagerState.currentPage - page) + minutePagerState.currentPageOffsetFraction).absoluteValue
                val isSelected = pageOffset < 0.5f

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .graphicsLayer {
                            alpha = (1f - (0.6f * pageOffset.coerceIn(0f, 1f))).coerceIn(0.25f, 1f)
                            scaleX = 1f - (0.1f * pageOffset.coerceIn(0f, 1f))
                            scaleY = 1f - (0.1f * pageOffset.coerceIn(0f, 1f))
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            coroutineScope.launch { minutePagerState.animateScrollToPage(page) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = page.toString().padStart(2, '0'),
                        fontSize = if (isSelected) 20.sp else 16.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) colors.textPrimary else colors.textPrimary.copy(alpha = 0.45f)
                    )
                }
            }
        }

        // Top & bottom fading gradients for smooth tumbler roll
        val popupBg = LocalAuraPopupContainerColor.current
        val fadeColor = if (popupBg != Color.Unspecified) popupBg else colors.surfaceElevated
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(fadeColor, fadeColor.copy(alpha = 0f))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(fadeColor.copy(alpha = 0f), fadeColor)
                    )
                )
        )
    }
}
