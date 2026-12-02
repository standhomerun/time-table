package com.pranoy.weddingcheck.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pranoy.weddingcheck.data.Ceremony
import com.pranoy.weddingcheck.data.DaySchedule
import com.pranoy.weddingcheck.data.PhotoFiles
import com.pranoy.weddingcheck.data.VenueCatalog
import com.pranoy.weddingcheck.data.checkpointsFor
import com.pranoy.weddingcheck.data.formatClock
import com.pranoy.weddingcheck.data.formatOffset
import com.pranoy.weddingcheck.data.gapMinutesToNextShoot
import com.pranoy.weddingcheck.data.gapTermText
import com.pranoy.weddingcheck.data.nextCeremony
import com.pranoy.weddingcheck.ui.theme.CardWhite
import com.pranoy.weddingcheck.ui.theme.ChipBorder
import com.pranoy.weddingcheck.ui.theme.Cream
import com.pranoy.weddingcheck.ui.theme.Ink
import com.pranoy.weddingcheck.ui.theme.InkSoft
import com.pranoy.weddingcheck.ui.theme.Line
import com.pranoy.weddingcheck.ui.theme.Muted
import com.pranoy.weddingcheck.ui.theme.Orange
import com.pranoy.weddingcheck.ui.theme.Pink
import com.pranoy.weddingcheck.ui.theme.Red
import com.pranoy.weddingcheck.ui.theme.Warning
import com.pranoy.weddingcheck.ui.theme.WeddingCheckTheme
import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

private val CardShape = RoundedCornerShape(24.dp)

@Composable
fun HomeRoute(viewModel: HomeViewModel) {
    val state = viewModel.state
    var optionsTarget by remember { mutableStateOf<Pair<Int, String>?>(null) }

    HomeScreen(
        state = state,
        refreshing = viewModel.refreshing,
        onRefresh = viewModel::refresh,
        onToggleSlot = viewModel::toggleSlot,
        onOpenOptions = { floor, time -> optionsTarget = floor to time },
        onFocus = viewModel::focus,
        onTogglePicker = viewModel::togglePicker,
        onSaveInfo = viewModel::saveInfo,
        onResetAll = viewModel::resetAll,
    )

    optionsTarget?.let { (floor, time) ->
        val key = "$floor@$time"
        Dialog(
            onDismissRequest = { optionsTarget = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Card(
                modifier = Modifier.width(240.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
            ) {
                Box(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 12.dp),
                    ) {
                        Text(
                            text = "${floor}층 $time",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            textAlign = TextAlign.Center,
                            color = Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        OptionCheck("원판만", key in state.markedKeys, Orange) { viewModel.setPlate(floor, time, it) }
                        OptionCheck("선원판", key in state.lineKeys, Red) { viewModel.setLine(floor, time, it) }
                    }
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { optionsTarget = null },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "닫기",
                            tint = Muted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionCheck(
    label: String,
    checked: Boolean,
    color: Color,
    onChecked: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            modifier = Modifier
                .weight(1f)
                .clickable { onChecked(!checked) }
                .padding(vertical = 6.dp),
            color = Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Switch(
            checked = checked,
            onCheckedChange = onChecked,
            colors = SwitchDefaults.colors(
                checkedTrackColor = color,
                uncheckedTrackColor = Line,
                checkedThumbColor = CardWhite,
                uncheckedThumbColor = CardWhite,
                checkedBorderColor = color,
                uncheckedBorderColor = Line,
            ),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: DaySchedule,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onToggleSlot: (Int, String) -> Unit,
    onOpenOptions: (Int, String) -> Unit,
    onFocus: (String) -> Unit,
    onTogglePicker: () -> Unit,
    onSaveInfo: (key: String, memo: String, photos: List<String>) -> Unit,
    onResetAll: () -> Unit,
) {
    val focused = state.focused
    var gearOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var resetAllAsk by remember { mutableStateOf(false) }
    var deleteAsk by remember { mutableStateOf<Pair<Int, String>?>(null) }
    val pullState = rememberPullToRefreshState()
    Scaffold(containerColor = Cream) { padding ->
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = refreshing,
                    modifier = Modifier.align(Alignment.TopCenter),
                    color = Orange,
                    containerColor = CardWhite,
                )
            },
        ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.fillMaxWidth()) {
                Text(
                    text = "금일 촬영일정",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { gearOpen = true }
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    textAlign = TextAlign.Center,
                    color = Ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Box(Modifier.align(Alignment.CenterEnd)) {
                    IconButton(onClick = { settingsOpen = true }) {
                        Icon(
                            Icons.Filled.Settings,
                            contentDescription = "설정",
                            tint = Ink,
                        )
                    }
                    DropdownMenu(
                        expanded = settingsOpen,
                        onDismissRequest = { settingsOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "전체초기화",
                                    color = Ink,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            },
                            onClick = {
                                settingsOpen = false
                                resetAllAsk = true
                            },
                        )
                    }
                }
            }
            TodayScheduleCard(
                selected = state.selected,
                focusedKey = focused?.key,
                markedKeys = state.markedKeys,
                lineKeys = state.lineKeys,
                onFocus = onFocus,
                onOpenOptions = onOpenOptions,
                onAskDelete = { floor, time -> deleteAsk = floor to time },
            )
            TimePickerSection(
                expanded = state.pickerExpanded,
                selected = state.selected,
                markedKeys = state.markedKeys,
                lineKeys = state.lineKeys,
                onToggleExpanded = onTogglePicker,
                onToggleSlot = onToggleSlot,
                onOpenOptions = onOpenOptions,
                onFocus = onFocus,
                onAskDelete = { floor, time -> deleteAsk = floor to time },
            )
            if (focused != null) {
                CeremonyInfoCard(
                    ceremony = focused,
                    onSave = { memo, photos -> onSaveInfo(focused.key, memo, photos) },
                )
                TimelineCard(
                    ceremony = focused,
                    day = state.selected,
                    marked = focused.key in state.markedKeys,
                    line = focused.key in state.lineKeys,
                )
            }
        }
        }
    }
    if (gearOpen) GearDialog(onDismiss = { gearOpen = false })
    if (resetAllAsk) {
        AlertDialog(
            onDismissRequest = { resetAllAsk = false },
            containerColor = CardWhite,
            text = {
                Text(
                    "정말 전체 초기화 할까요?",
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetAll()
                        resetAllAsk = false
                    },
                ) { Text("초기화", color = Red) }
            },
            dismissButton = {
                TextButton(onClick = { resetAllAsk = false }) { Text("취소", color = InkSoft) }
            },
        )
    }
    deleteAsk?.let { (floor, time) ->
        AlertDialog(
            onDismissRequest = { deleteAsk = null },
            containerColor = CardWhite,
            text = {
                Text(
                    "${floor}층 ${time}의 일정을 삭제하시겠습니까?",
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onToggleSlot(floor, time)
                        deleteAsk = null
                    },
                ) { Text("삭제", color = Red) }
            },
            dismissButton = {
                TextButton(onClick = { deleteAsk = null }) { Text("취소", color = InkSoft) }
            },
        )
    }
}

private data class NaverSample(val sentAt: Long, val receivedAt: Long, val naverMillis: Long)

private suspend fun naverClockOffsetMillis(): Long = withContext(Dispatchers.IO) {
    val samples = ArrayList<NaverSample>(8)
    val deadline = System.currentTimeMillis() + 2500
    while (System.currentTimeMillis() < deadline) {
        val sample = readNaverDate() ?: continue
        if (sample.receivedAt - sample.sentAt > 120) continue
        val previous = samples.lastOrNull()
        if (previous != null && sample.naverMillis > previous.naverMillis) {
            val gap = sample.sentAt - previous.receivedAt
            if (gap < 80) {
                val localAtBoundary = (previous.receivedAt + sample.sentAt) / 2
                return@withContext sample.naverMillis - localAtBoundary
            }
            samples.clear()
        }
        samples.add(sample)
    }
    val last = samples.lastOrNull() ?: return@withContext 0L
    val mid = (last.sentAt + last.receivedAt) / 2
    last.naverMillis + 500 - mid
}

private fun readNaverDate(): NaverSample? {
    val sentAt = System.currentTimeMillis()
    val connection = (URL("https://www.naver.com/?_=$sentAt").openConnection() as HttpURLConnection).apply {
        requestMethod = "HEAD"
        connectTimeout = 2000
        readTimeout = 2000
        instanceFollowRedirects = false
        useCaches = false
        setRequestProperty("Cache-Control", "no-cache")
        setRequestProperty("User-Agent", "Mozilla/5.0")
    }
    return try {
        connection.connect()
        val naverMillis = connection.getHeaderFieldDate("Date", -1)
        val receivedAt = System.currentTimeMillis()
        if (naverMillis < 0) null else NaverSample(sentAt, receivedAt, naverMillis)
    } catch (_: Exception) {
        null
    } finally {
        connection.disconnect()
    }
}

private data class GearItem(val title: String, val note: String = "")

private val gearItems = listOf(
    GearItem("Z6 + 24-70 / Z6 + 85", "캡, 배터리, 플레이트, 메모리, 포맷, 시간"),
    GearItem("z14-30"),
    GearItem("더블스트랩"),
    GearItem("V100 + 배터리"),
    GearItem("AD300 + 배터리 2개"),
    GearItem("X3 Pro"),
    GearItem("EN-EL15c × 4"),
    GearItem("치약칫솔"),
    GearItem("여분 메모리, 렌즈 클리너, 풀, 비판톨"),
    GearItem("바지,양말,신발 / 시계,차키,폰", "나가기전 체크"),
)

@Composable
private fun GearDialog(onDismiss: () -> Unit) {
    var offsetMillis by remember { mutableLongStateOf(0L) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        launch {
            offsetMillis = naverClockOffsetMillis()
            val corrected = System.currentTimeMillis() + offsetMillis
            now = LocalDateTime.ofInstant(Instant.ofEpochMilli(corrected), ZoneId.systemDefault())
        }
        while (true) {
            val corrected = System.currentTimeMillis() + offsetMillis
            now = LocalDateTime.ofInstant(Instant.ofEpochMilli(corrected), ZoneId.systemDefault())
            val remain = 1000 - (corrected % 1000)
            delay(remain.coerceAtLeast(20))
        }
    }
    val clock = "%04d.%02d.%02d %02d:%02d:%02d".format(
        now.year,
        now.monthValue,
        now.dayOfMonth,
        now.hour,
        now.minute,
        now.second,
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("장비체크", color = Color(0xFF1A1A1A), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Text(clock, color = Color(0xFF1A1A1A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(14.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFE8E2DC), RoundedCornerShape(16.dp)),
                ) {
                    gearItems.forEachIndexed { index, item ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                        ) {
                            Text(item.title, color = Color(0xFF1A1A1A), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            if (item.note.isNotEmpty()) {
                                Text(
                                    item.note,
                                    color = Color(0xFFB5AEA6),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 3.dp),
                                )
                            }
                        }
                        if (index != gearItems.lastIndex) {
                            HorizontalDivider(color = Color(0xFFEFEAE4))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayScheduleCard(
    selected: List<Ceremony>,
    focusedKey: String?,
    markedKeys: Set<String>,
    lineKeys: Set<String>,
    onFocus: (String) -> Unit,
    onOpenOptions: (Int, String) -> Unit,
    onAskDelete: (Int, String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Pink)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (selected.isEmpty()) {
            Text(
                text = "아래에서 예식시간을 골라 주세요.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                textAlign = TextAlign.Center,
                color = Warning,
                fontSize = 13.sp,
            )
        } else {
            TodayCards(
                selected = selected,
                focusedKey = focusedKey,
                markedKeys = markedKeys,
                lineKeys = lineKeys,
                onFocus = onFocus,
                onOpenOptions = onOpenOptions,
                onAskDelete = onAskDelete,
            )
        }
    }
}

@Composable
private fun TodayCards(
    selected: List<Ceremony>,
    focusedKey: String?,
    markedKeys: Set<String>,
    lineKeys: Set<String>,
    onFocus: (String) -> Unit,
    onOpenOptions: (Int, String) -> Unit,
    onAskDelete: (Int, String) -> Unit,
) {
    val focused = selected.firstOrNull { it.key == focusedKey } ?: selected.firstOrNull()
    val next = focused?.let { nextCeremony(it, selected) }
    val gapMinutes = if (focused != null && next != null) {
        gapMinutesToNextShoot(
            current = focused,
            next = next,
            nextMarked = next.key in markedKeys,
            nextLine = next.key in lineKeys,
        )
    } else {
        null
    }
    val focusedIndex = focused?.let { item -> selected.indexOfFirst { it.key == item.key } } ?: -1
    val nextIndex = if (focusedIndex >= 0 && next != null) focusedIndex + 1 else -1
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cardWidth = (maxWidth - 8.dp * 3) / 4
        val showGap = gapMinutes != null && focusedIndex >= 0 && nextIndex in selected.indices
        val multiRow = selected.size > 4
        Column(
            modifier = Modifier
                .padding(top = 44.dp)
                .padding(bottom = if (multiRow) 44.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            selected.chunked(4).forEachIndexed { rowIndex, row ->
                Box(Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { ceremony ->
                            TodayCard(
                                ceremony = ceremony,
                                focused = ceremony.key == focusedKey,
                                marked = ceremony.key in markedKeys,
                                line = ceremony.key in lineKeys,
                                onClick = { onFocus(ceremony.key) },
                                onLongClick = { onOpenOptions(ceremony.floor, ceremony.time) },
                                onDoubleClick = { onAskDelete(ceremony.floor, ceremony.time) },
                                modifier = Modifier.width(cardWidth),
                            )
                        }
                        repeat(4 - row.size) {
                            Spacer(Modifier.width(cardWidth))
                        }
                    }
                    if (showGap && gapMinutes != null) {
                        val fRow = focusedIndex / 4
                        val nRow = nextIndex / 4
                        val fCol = focusedIndex % 4
                        val nCol = nextIndex % 4
                        if (fRow == nRow && rowIndex == fRow) {
                            val below = fRow > 0
                            val start = cardWidth / 2 + (cardWidth + 8.dp) * fCol
                            val end = cardWidth / 2 + (cardWidth + 8.dp) * nCol
                            val tieWidth = (end - start).coerceAtLeast(48.dp)
                            CeremonyGapTie(
                                minutes = gapMinutes,
                                below = below,
                                modifier = Modifier
                                    .align(if (below) Alignment.BottomStart else Alignment.TopStart)
                                    .offset(x = start, y = if (below) 8.dp else (-44).dp)
                                    .width(tieWidth),
                            )
                        } else if (fRow != nRow && rowIndex == fRow) {
                            CeremonyGapTie(
                                minutes = gapMinutes,
                                below = true,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = 8.dp)
                                    .width(cardWidth * 1.4f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.ceremonyTouch(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDoubleClick: () -> Unit,
): Modifier {
    val context = LocalContext.current
    val click by rememberUpdatedState(onClick)
    val longClick by rememberUpdatedState(onLongClick)
    val doubleClick by rememberUpdatedState(onDoubleClick)
    return this.pointerInput(Unit) {
        detectTapGestures(
            onPress = {
                context.playTouchHaptic()
                click()
                tryAwaitRelease()
            },
            onLongPress = { longClick() },
            onDoubleTap = { doubleClick() },
        )
    }
}

@Composable
private fun TodayCard(
    ceremony: Ceremony,
    focused: Boolean,
    marked: Boolean,
    line: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDoubleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(modifier) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (marked) Orange else Red)
            .ceremonyTouch(onClick, onLongClick, onDoubleClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "${ceremony.floor}층",
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 11.sp,
            lineHeight = 13.sp,
            maxLines = 1,
        )
        Text(
            text = ceremony.time,
            color = Color.White,
            fontSize = 16.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
        if (line) {
            LineBadge(
                Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 5.dp, y = 5.dp),
            )
        }
        if (focused) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .size(3.dp)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

@Composable
private fun TimePickerSection(
    expanded: Boolean,
    selected: List<Ceremony>,
    onToggleExpanded: () -> Unit,
    onToggleSlot: (Int, String) -> Unit,
    onOpenOptions: (Int, String) -> Unit,
    markedKeys: Set<String>,
    lineKeys: Set<String>,
    onFocus: (String) -> Unit,
    onAskDelete: (Int, String) -> Unit,
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("예식시간 선택", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Box(
                Modifier
                    .padding(start = 2.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleExpanded),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "접기" else "펼치기",
                    tint = Ink,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            SoftCard(modifier = Modifier.padding(top = 8.dp)) {
                VenueCatalog.floors.forEachIndexed { index, floor ->
                    if (index > 0) Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(floorDot(floor.number)),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${floor.number}층 예식시간",
                            color = InkSoft,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    floor.times.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { time ->
                                val picked = selected.any { it.floor == floor.number && it.time == time }
                                val marked = "${floor.number}@$time" in markedKeys
                                val line = "${floor.number}@$time" in lineKeys
                                TimeChip(
                                    time = time,
                                    selected = picked,
                                    marked = marked,
                                    line = line,
                                    onClick = {
                                        if (picked) onFocus("${floor.number}@$time")
                                    },
                                    onLongClick = { onOpenOptions(floor.number, time) },
                                    onDoubleClick = {
                                        if (picked) onAskDelete(floor.number, time)
                                        else onToggleSlot(floor.number, time)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(bottom = 8.dp),
                                )
                            }
                            repeat(4 - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeChip(
    time: String,
    selected: Boolean,
    marked: Boolean,
    line: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDoubleClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val fill = when {
        marked -> Orange
        selected -> Red
        else -> Color.White
    }
    val border = when {
        marked -> Orange
        selected -> Red
        else -> ChipBorder
    }
    Box(modifier) {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .ceremonyTouch(onClick, onLongClick, onDoubleClick)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = time,
            color = if (marked || selected) Color.White else Ink,
            fontSize = 14.sp,
            fontWeight = if (marked || selected) FontWeight.Bold else FontWeight.Medium,
            lineHeight = 16.sp,
        )
    }
        if (line) {
            LineBadge(
                Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 5.dp, y = 5.dp),
            )
        }
    }
}

private fun Context.playTouchHaptic() {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    } ?: return
    if (!vibrator.hasVibrator()) return
    val effect = VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(effect)
    }
}

@Composable
private fun LineBadge(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(12.dp)
            .shadow(2.dp, CircleShape)
            .background(Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "선",
            color = Color(0xFFC26B8A),
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 7.sp,
        )
    }
}

private fun memoCursorIndex(
    tap: Offset,
    card: LayoutCoordinates?,
    memo: LayoutCoordinates?,
    layout: TextLayoutResult?,
    text: String,
): Int {
    if (text.isEmpty()) return 0
    if (card == null || memo == null || !card.isAttached || !memo.isAttached || layout == null) {
        return text.length
    }
    val inMemo = memo.windowToLocal(card.localToWindow(tap))
    return layout.getOffsetForPosition(inMemo).coerceIn(0, text.length)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CeremonyInfoCard(
    ceremony: Ceremony,
    onSave: (memo: String, photos: List<String>) -> Unit,
) {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val bringIntoView = remember { BringIntoViewRequester() }
    var editing by remember(ceremony.key) { mutableStateOf(false) }
    var field by remember(ceremony.key) { mutableStateOf(TextFieldValue(ceremony.memo)) }
    var photos by remember(ceremony.key) { mutableStateOf(ceremony.photoUris) }
    var error by remember(ceremony.key) { mutableStateOf<String?>(null) }
    var viewing by remember(ceremony.key) { mutableStateOf<Int?>(null) }
    var focusToken by remember(ceremony.key) { mutableIntStateOf(0) }
    var cardCoords by remember(ceremony.key) { mutableStateOf<LayoutCoordinates?>(null) }
    var memoCoords by remember(ceremony.key) { mutableStateOf<LayoutCoordinates?>(null) }
    var memoLayout by remember(ceremony.key) { mutableStateOf<TextLayoutResult?>(null) }
    val lastDown = remember(ceremony.key) { mutableStateOf(Offset.Zero) }
    val added = remember(ceremony.key) { mutableStateListOf<String>() }

    DisposableEffect(ceremony.key) {
        onDispose { PhotoFiles.delete(added.toList()) }
    }

    LaunchedEffect(ceremony.memo, ceremony.photoUris) {
        if (editing && ceremony.memo.isEmpty() && ceremony.photoUris.isEmpty()) {
            PhotoFiles.delete(added.toList())
            added.clear()
            field = TextFieldValue("")
            photos = emptyList()
            editing = false
        }
    }

    LaunchedEffect(focusToken) {
        if (focusToken == 0) return@LaunchedEffect
        repeat(5) {
            delay(16)
            if (runCatching { focusRequester.requestFocus() }.isSuccess) {
                keyboard?.show()
                delay(80)
                bringIntoView.bringIntoView()
                return@LaunchedEffect
            }
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(6)) { uris ->
        uris.take(6 - photos.size).forEach { uri ->
            runCatching { PhotoFiles.import(context, uri) }
                .onSuccess { path ->
                    added.add(path)
                    photos = photos + path
                    error = null
                }
                .onFailure { error = "사진을 가져오지 못했습니다." }
        }
    }

    val enterEdit = { cursor: Int ->
        val text = ceremony.memo
        val index = cursor.coerceIn(0, text.length)
        field = TextFieldValue(text, TextRange(index))
        photos = ceremony.photoUris
        error = null
        editing = true
        focusToken += 1
    }
    SoftCard(
        modifier = if (editing) {
            Modifier
        } else {
            Modifier
                .onGloballyPositioned { cardCoords = it }
                .pointerInput(ceremony.key) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val down = event.changes.firstOrNull { it.pressed && !it.previousPressed }
                            if (down != null) lastDown.value = down.position
                        }
                    }
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onDoubleClick = {
                        enterEdit(
                            memoCursorIndex(
                                lastDown.value,
                                cardCoords,
                                memoCoords,
                                memoLayout,
                                ceremony.memo,
                            ),
                        )
                    },
                )
        },
    ) {
        BottomActionFrame(
            minHeight = 222.dp,
            action = {
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (editing) {
                        if (photos.size < 6) {
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("사진추가", color = Muted, fontSize = 13.sp)
                            }
                            Spacer(Modifier.width(10.dp))
                        }
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onSave(field.text.trim(), photos)
                                    added.clear()
                                    editing = false
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("완료", color = Red, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { enterEdit(ceremony.memo.length) }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("수정", color = Muted, fontSize = 13.sp)
                        }
                    }
                }
            },
        ) {
        CardHeader(title = "예식정보", ceremony = ceremony)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().onGloballyPositioned { memoCoords = it }) {
            if (editing) {
                BasicTextField(
                    value = field,
                    onValueChange = { field = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp)
                        .focusRequester(focusRequester)
                        .bringIntoViewRequester(bringIntoView),
                    textStyle = TextStyle(
                        color = InkSoft,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                    ),
                    cursorBrush = SolidColor(InkSoft),
                    singleLine = false,
                    maxLines = Int.MAX_VALUE,
                )
            } else if (ceremony.memo.isNotBlank()) {
                Text(
                    text = ceremony.memo,
                    color = InkSoft,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    onTextLayout = { memoLayout = it },
                )
            }
        }
        if (error != null) {
            Text(error!!, color = Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
        val shownPhotos = if (editing) photos else ceremony.photoUris
        if (shownPhotos.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            PhotoStrip(
                photos = shownPhotos,
                editing = editing,
                onOpen = { viewing = it },
                onRemove = { path ->
                    if (added.remove(path)) PhotoFiles.delete(listOf(path))
                    photos = photos.filterNot { it == path }
                },
            )
        }
        val viewingIndex = viewing
        if (viewingIndex != null && shownPhotos.isNotEmpty()) {
            PhotoViewer(
                photos = shownPhotos,
                start = viewingIndex.coerceIn(0, shownPhotos.lastIndex),
                onClose = { viewing = null },
            )
        }
        }
    }
}

@Composable
private fun PhotoStrip(
    photos: List<String>,
    editing: Boolean,
    onOpen: (Int) -> Unit,
    onRemove: (String) -> Unit,
) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        photos.forEachIndexed { index, path ->
            Box(Modifier.size(width = 86.dp, height = 112.dp)) {
                AsyncImage(
                    model = PhotoFiles.imageModel(path),
                    contentDescription = "예식 사진",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpen(index) },
                )
                if (editing) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC2C2622))
                            .clickable { onRemove(path) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "사진 삭제",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoViewer(photos: List<String>, start: Int, onClose: () -> Unit) {
    val pagerState = rememberPagerState(initialPage = start) { photos.size }
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0xF014100E)),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                AsyncImage(
                    model = PhotoFiles.imageModel(photos[page]),
                    contentDescription = "예식 사진",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0x29FFFFFF))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Close, contentDescription = "닫기", tint = Color.White)
            }
            Text(
                text = "${pagerState.currentPage + 1} / ${photos.size}",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp),
                color = Color.White,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun TimelineCard(
    ceremony: Ceremony,
    day: List<Ceremony>,
    marked: Boolean,
    line: Boolean,
) {
    val start = LocalTime.parse(ceremony.time)
    val steps = checkpointsFor(ceremony, day, marked, line)
    SoftCard {
        CardHeader(title = "시간체크", ceremony = ceremony)
        Spacer(Modifier.height(6.dp))
        steps.forEachIndexed { index, step ->
            val offset = step.offsetMinutes(ceremony.floor)
            val at = start.plusMinutes(offset.toLong())
            val anchor = step.id == "ceremony"
            TimelineRow(
                label = step.label(ceremony.floor),
                offset = if (offset == 0) null else formatOffset(offset),
                clock = formatClock(at),
                dot = dotColor(step.id),
                anchor = anchor,
            )
            if (index != steps.lastIndex) {
                HorizontalDivider(color = Line, modifier = Modifier.padding(start = 22.dp))
            }
        }
    }
}

@Composable
private fun CeremonyGapTie(
    minutes: Long,
    modifier: Modifier = Modifier,
    below: Boolean = false,
) {
    val accent = Warning
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (below) Arrangement.Top else Arrangement.Bottom,
    ) {
        if (!below) {
            GapTieBadge(text = gapTermText(minutes), accent = accent, below = false)
        }
        Canvas(Modifier.fillMaxWidth().height(18.dp)) {
            val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            val near = if (below) 4.dp.toPx() else size.height - 4.dp.toPx()
            val far = if (below) size.height - 2.dp.toPx() else 2.dp.toPx()
            val left = 4.dp.toPx()
            val right = size.width - 4.dp.toPx()
            val path = Path().apply {
                moveTo(left, near)
                quadraticBezierTo(size.width / 2f, far, right, near)
            }
            drawPath(path = path, color = accent.copy(alpha = 0.9f), style = stroke)
            drawCircle(color = accent, radius = 2.4.dp.toPx(), center = Offset(left, near))
            drawCircle(color = accent, radius = 2.4.dp.toPx(), center = Offset(right, near))
        }
        if (below) {
            GapTieBadge(text = gapTermText(minutes), accent = accent, below = true)
        }
    }
}

@Composable
private fun GapTieBadge(text: String, accent: Color, below: Boolean) {
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(CardWhite.copy(alpha = 0.94f))
            .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp)
            .offset(y = if (below) (-2).dp else 2.dp),
        color = accent,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

private fun timelineLabel(label: String) = buildAnnotatedString {
    val suffix = " (촬영시작)"
    if (label.endsWith(suffix)) {
        append(label.removeSuffix(suffix))
        withStyle(SpanStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)) {
            append(suffix)
        }
    } else {
        append(label)
    }
}

@Composable
private fun TimelineRow(
    label: String,
    offset: String?,
    clock: String,
    dot: Color,
    anchor: Boolean,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (anchor) Pink else Color.Transparent)
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dot),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = timelineLabel(label),
            modifier = Modifier.weight(1f),
            color = Ink,
            fontSize = 14.sp,
            fontWeight = if (anchor) FontWeight.SemiBold else FontWeight.Normal,
        )
        if (offset != null) {
            Text(text = offset, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = clock,
            color = if (anchor) Red else Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun CardHeader(
    title: String,
    ceremony: Ceremony,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${ceremony.floor}층 ${ceremony.time}",
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Pink)
                .padding(horizontal = 8.dp, vertical = 3.dp),
            color = Red,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
private fun BottomActionFrame(
    minHeight: Dp,
    action: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Column(Modifier.fillMaxWidth()) { content() }
            Column(Modifier.fillMaxWidth()) { action() }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        val body = measurables[0].measure(loose)
        val bar = measurables[1].measure(loose)
        val height = maxOf(body.height + bar.height, minHeight.roundToPx())
        layout(constraints.maxWidth, height) {
            body.placeRelative(0, 0)
            bar.placeRelative(0, height - bar.height)
        }
    }
}

@Composable
private fun SoftCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardWhite)
            .border(1.dp, Color(0xFFF0E6DC), CardShape)
            .padding(16.dp),
    ) {
        content()
    }
}

private fun floorDot(floor: Int): Color = when (floor) {
    5 -> Color(0xFF7C6AD8)
    else -> Color(0xFF4C86E8)
}

private fun dotColor(id: String): Color = when (id) {
    "wake" -> Color(0xFF7C6AD8)
    "leave" -> Color(0xFF3CB371)
    "arrive" -> Color(0xFF4C86E8)
    "styling" -> Color(0xFFE39A3C)
    "preShoot" -> Color(0xFFC26B8A)
    "ceremony" -> Red
    else -> Color(0xFF5B7FD6)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 1400)
@Composable
private fun HomePreview() {
    WeddingCheckTheme {
        HomeScreen(
            state = DaySchedule.sample(),
            refreshing = false,
            onRefresh = {},
            onToggleSlot = { _, _ -> },
            onOpenOptions = { _, _ -> },
            onFocus = {},
            onTogglePicker = {},
            onSaveInfo = { _, _, _ -> },
            onResetAll = {},
        )
    }
}
