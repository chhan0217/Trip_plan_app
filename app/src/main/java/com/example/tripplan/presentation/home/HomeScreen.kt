package com.example.tripplan.presentation.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Surface
import com.example.tripplan.presentation.carousel.CarouselConfig
import com.example.tripplan.presentation.carousel.ThreeDCardCarousel
import com.example.tripplan.presentation.carousel.rememberCarouselState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tripplan.R
import com.example.tripplan.BuildConfig
import com.example.tripplan.domain.repository.TicketDesign

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onAddTripClick: () -> Unit = {},
    onTripClick: (Long) -> Unit = {},
    onDraftTripClick: (Long) -> Unit = {},
    onImportFileSelected: (String) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    ticketDesign: TicketDesign = TicketDesign.CLASSIC,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.toString()?.let(onImportFileSelected)
    }
    HomeScreenContent(
        uiState = uiState,
        modifier = modifier,
        onAddTripClick = onAddTripClick,
        onTripClick = onTripClick,
        onDraftTripClick = onDraftTripClick,
        onImportClick = { importLauncher.launch(arrayOf("application/json", "text/json")) },
        onSettingsClick = onSettingsClick,
        ticketDesign = ticketDesign,
        onExchangeRateSelectClick = viewModel::showCurrencySelector,
        onExchangeRateRefreshClick = viewModel::refreshExchangeRates,
        onCurrencySelectionChanged = viewModel::setCurrencySelected,
        onCurrencySelectorDismiss = viewModel::hideCurrencySelector,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenContent(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
    onAddTripClick: () -> Unit = {},
    onTripClick: (Long) -> Unit = {},
    onDraftTripClick: (Long) -> Unit = {},
    onImportClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onExchangeRateSelectClick: () -> Unit = {},
    onExchangeRateRefreshClick: () -> Unit = {},
    onCurrencySelectionChanged: (String, Boolean) -> Unit = { _, _ -> },
    onCurrencySelectorDismiss: () -> Unit = {},
    initialTabIndex: Int = 0,
    ticketDesign: TicketDesign = TicketDesign.CLASSIC,
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(initialTabIndex) }
    val selectedTicketStyle = TicketStyle.entries[ticketDesign.ordinal]
    var isTravelToolsVisible by rememberSaveable { mutableStateOf(false) }
    var showAlbumSample by rememberSaveable { mutableStateOf(false) }
    if (uiState.isCurrencySelectorVisible) {
        CurrencySelectorDialog(
            currencies = uiState.availableCurrencies,
            selectedCurrencyUnits = uiState.selectedCurrencyUnits,
            onSelectionChanged = onCurrencySelectionChanged,
            onDismiss = onCurrencySelectorDismiss,
        )
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Trip Plan") },
                actions = {
                    IconButton(onClick = { isTravelToolsVisible = true }) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_travel_tools_24),
                            contentDescription = "여행 도구",
                        )
                    }
                    IconButton(onClick = onImportClick) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_file_open_24),
                            contentDescription = "여행 파일 가져오기",
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_settings_24),
                            contentDescription = "설정",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTripClick,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_add_24),
                    contentDescription = "새 여행 추가",
                )
            }
        },
    ) { innerPadding ->
        val allTrips = uiState.trips.ifEmpty {
            uiState.ongoingTrips + uiState.upcomingTrips + uiState.pastTrips
        }
        val tabs = HomeTripTab.entries
        val selectedTab = tabs[selectedTabIndex]
        val displayedTrips = if (selectedTab == HomeTripTab.Past && showAlbumSample) previewPastTrips else allTrips.filter { it.section == selectedTab.section }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                    tabs.forEachIndexed { index, tab ->
                        val count = allTrips.count { it.section == tab.section }
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = { Text(if (count == 0) tab.label else "${tab.label} $count") },
                        )
                    }
                }
            }
            if (selectedTab == HomeTripTab.Past && !uiState.isLoading && !uiState.isLoadFailed) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (BuildConfig.DEBUG) {
                            TextButton(onClick = { showAlbumSample = !showAlbumSample }) {
                                Text(if (showAlbumSample) "실제 여행 보기" else "앨범 샘플 보기")
                            }
                        }
                    }
                }
            }
            when {
                uiState.isLoading -> item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.isLoadFailed -> item {
                    Text(
                        text = "여행 목록을 불러오지 못했습니다. 앱을 다시 실행해 주세요.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                else -> {
                    if (displayedTrips.isEmpty()) {
                        item { HomeEmptyState(message = selectedTab.emptyMessage) }
                    } else {
                        if (selectedTab == HomeTripTab.Past) {
                            pastTripAlbum(displayedTrips, if (showAlbumSample) ({ _: Long -> }) else onTripClick)
                        } else tripSection(
                            trips = displayedTrips,
                            onTripClick = onTripClick,
                            onDraftTripClick = onDraftTripClick,
                            ticketStyle = selectedTicketStyle,
                        )
                    }
                }
            }

        }
    }
    if (isTravelToolsVisible) {
        AlertDialog(
            onDismissRequest = { isTravelToolsVisible = false },
            title = { Text("여행 도구") },
            text = {
                ExchangeRateCard(
                    uiState = uiState,
                    onSelectClick = onExchangeRateSelectClick,
                    onRefreshClick = onExchangeRateRefreshClick,
                )
            },
            confirmButton = {
                TextButton(onClick = { isTravelToolsVisible = false }) { Text("닫기") }
            },
        )
    }
}

@Composable
private fun ExchangeRateCard(
    uiState: HomeUiState,
    onSelectClick: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("오늘의 환율", style = MaterialTheme.typography.titleMedium)
                    if (uiState.exchangeRateDateText.isNotBlank()) {
                        Text(
                            uiState.exchangeRateDateText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(onClick = onSelectClick) { Text("통화 선택") }
            }

            if (uiState.exchangeRates.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.isExchangeRateRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        if (uiState.isExchangeRateRefreshing) "최신 환율을 확인하고 있습니다."
                        else "표시할 환율 정보가 없습니다.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                uiState.exchangeRates.forEach { rate ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            rate.currencyName,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            "${rate.displayUnit} ${rate.currencyCode} = ${rate.displayRateText}원",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            uiState.exchangeRateMessage?.let { message ->
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(
                onClick = onRefreshClick,
                enabled = !uiState.isExchangeRateRefreshing,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(if (uiState.isExchangeRateRefreshing) "갱신 중" else "새로고침")
            }
        }
    }
}

@Composable
private fun CurrencySelectorDialog(
    currencies: List<HomeExchangeRateUiModel>,
    selectedCurrencyUnits: Set<String>,
    onSelectionChanged: (String, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("메인에 표시할 통화") },
        text = {
            if (currencies.isEmpty()) {
                Text("환율을 먼저 불러온 뒤 통화를 선택할 수 있습니다.")
            } else {
                LazyColumn {
                    items(currencies, key = { it.currencyCode }) { currency ->
                        val selected = currency.currencyCode in selectedCurrencyUnits
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (selectedCurrencyUnits.size > 1 || !selected) {
                                    onSelectionChanged(currency.currencyCode, !selected)
                                }
                            }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = selected,
                                onCheckedChange = { checked ->
                                    if (selectedCurrencyUnits.size > 1 || checked) {
                                        onSelectionChanged(currency.currencyCode, checked)
                                    }
                                },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${currency.currencyName} (${currency.currencyCode})")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("완료") }
        },
    )
}

internal fun groupPastTripsByYear(trips: List<HomeTripUiModel>): List<Pair<Int?, List<HomeTripUiModel>>> =
    trips.groupBy { it.startYear }.entries.sortedWith(compareByDescending { it.key ?: Int.MIN_VALUE })
        .map { it.key to it.value }

private fun LazyListScope.pastTripAlbum(trips: List<HomeTripUiModel>, onTripClick: (Long) -> Unit) {
    groupPastTripsByYear(trips).forEach { (year, yearTrips) ->
        item(key = "album-${year ?: "unknown"}") {
            PastTripYearAlbum(year, yearTrips, onTripClick)
        }
    }
}

@Composable
private fun PastTripYearAlbum(year: Int?, trips: List<HomeTripUiModel>, onTripClick: (Long) -> Unit) {
    val state = rememberCarouselState()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(year?.let { "${it}년" } ?: "연도 미상", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("${(state.settledIndex + 1).coerceAtMost(trips.size)} / ${trips.size}", style = MaterialTheme.typography.labelLarge)
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cardWidth = minOf(180.dp, (maxWidth * 0.53f).coerceAtLeast(100.dp))
            ThreeDCardCarousel(
                items = trips,
                state = state,
                key = { it.id },
                config = CarouselConfig(cardWidth = cardWidth, cardHeight = 300.dp, previousPosition = -cardWidth * .66f, nextPosition = cardWidth * .66f, spacing = 25.dp, backRotationY = -78f, backScale = .94f),
                onCardClick = { _, trip -> onTripClick(trip.id) },
                spineContent = { trip -> AlbumSpine(trip) },
            ) { trip ->
                Surface(modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFFE1E1E1)), color = Color(0xFFFFFCF5)) {
                    Box(Modifier.fillMaxSize()) {
                        AlbumCover(trip)
                        Box(Modifier.fillMaxHeight().width(8.dp).background(Color(0xFF5D7564).copy(alpha = 0.55f)))
                    }
                }
            }
        }
        if (trips.size > 1) Text("좌우로 넘겨 여행 보기", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AlbumSpine(trip: HomeTripUiModel) {
    val colors = listOf(Color(0xFF506C63), Color(0xFFBD8169), Color(0xFF55708A), Color(0xFF8D7996), Color(0xFF9A8156))
    val color = colors[Math.floorMod(trip.id, colors.size.toLong()).toInt()]
    Box(
        modifier = Modifier.fillMaxHeight().width(26.dp).background(
            Brush.horizontalGradient(listOf(color.copy(alpha = .65f), color, color.copy(alpha = .75f))),
            RoundedCornerShape(4.dp),
        ).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            trip.title.filterNot { it.isWhitespace() }.take(10).forEach { character ->
                Text(character.toString(), style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
            }
        }
    }
}

private fun LazyListScope.tripSection(
    trips: List<HomeTripUiModel>,
    onTripClick: (Long) -> Unit,
    onDraftTripClick: (Long) -> Unit,
    ticketStyle: TicketStyle,
) {
    items(trips, key = { it.id }) { trip ->
        TripCard(
            trip = trip,
            ticketStyle = ticketStyle,
            onClick = {
                if (trip.section == HomeTripSection.Draft) onDraftTripClick(trip.id)
                else onTripClick(trip.id)
            },
        )
    }
}

@Composable
private fun HomeEmptyState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private enum class HomeTripTab(
    val label: String,
    val section: HomeTripSection,
    val emptyMessage: String,
) {
    Current("내 여행", HomeTripSection.Current, "예정되었거나 진행 중인 여행이 없습니다."),
    Draft("작성 중", HomeTripSection.Draft, "작성 중인 여행 계획이 없습니다."),
    Past("지난 여행", HomeTripSection.Past, "지난 여행이 없습니다."),
}

@Composable
private fun TripCard(
    trip: HomeTripUiModel,
    ticketStyle: TicketStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (trip.section == HomeTripSection.Past || trip.isUpcoming) {
        PastTripCard(trip = trip, onClick = onClick, modifier = modifier, style = ticketStyle)
        return
    }
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(trip.title, style = MaterialTheme.typography.titleSmall)
            if (trip.statusText.isNotBlank()) {
                Text(
                    trip.statusText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                trip.dateText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (trip.placeText.isNotBlank()) {
                Text(
                    trip.placeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private enum class TicketStyle(val label: String, val accent: Color) {
    CLASSIC("클래식", Color(0xFFFF5A00)),
    SUNSET("선셋", Color(0xFF0041B5)),
    NIGHT("나이트", Color(0xFF980C2B)),
    ALBUM("앨범 시안", Color(0xFF657967)),
}

private val TicketInk = Color(0xFF151515)

@Composable
private fun PastTripCard(
    trip: HomeTripUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: TicketStyle = TicketStyle.CLASSIC,
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE1E1E1)),
        colors = CardDefaults.outlinedCardColors(containerColor = Color(0xFFFAFAFA)),
    ) {
        when (style) {
            TicketStyle.CLASSIC -> OrangeTicket(trip, style.accent)
            TicketStyle.SUNSET -> BlueTicket(trip, style.accent)
            TicketStyle.NIGHT -> RedTicket(trip, style.accent)
            TicketStyle.ALBUM -> AlbumCover(trip)
        }
    }
}

@Composable
private fun AlbumCover(trip: HomeTripUiModel) {
    Column(modifier = Modifier.fillMaxWidth().background(Color(0xFFFFFCF5)).padding(12.dp)) {
        Box(modifier = Modifier.fillMaxWidth().height(180.dp).background(
            Brush.linearGradient(listOf(Color(0xFFD8DFCF), Color(0xFF9BAF9B), Color(0xFF526F64))),
            RoundedCornerShape(6.dp),
        )) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Color(0xFFFFE7B0).copy(alpha = 0.75f), radius = size.minDimension * 0.14f, center = androidx.compose.ui.geometry.Offset(size.width * 0.74f, size.height * 0.27f))
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, size.height * 0.75f)
                    quadraticTo(size.width * 0.25f, size.height * 0.42f, size.width * 0.52f, size.height * 0.7f)
                    quadraticTo(size.width * 0.78f, size.height * 0.42f, size.width, size.height * 0.61f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path, Color(0xFF49675C).copy(alpha = 0.65f))
            }
            Text("TRAVEL JOURNAL", modifier = Modifier.align(Alignment.TopStart).padding(14.dp), color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(trip.placeText.ifBlank { "우리의 여행" }, modifier = Modifier.align(Alignment.BottomStart).padding(14.dp), color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(14.dp))
        Text(trip.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF263A32), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(6.dp))
        Text(trip.dateText, style = MaterialTheme.typography.bodySmall, color = Color(0xFF66766C), maxLines = 2)
        Spacer(Modifier.height(10.dp))
        Text("✦  우리의 여행 기록", style = MaterialTheme.typography.labelSmall, color = Color(0xFF748B79))
    }
}

@Composable
private fun OrangeTicket(trip: HomeTripUiModel, accent: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().background(accent).padding(horizontal = 14.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TicketBrand(Color.White)
            Text("TRIP PASS", color = Color.White, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, style = MaterialTheme.typography.titleSmall, modifier = Modifier.clearAndSetSemantics { })
        }
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 150.dp)) {
            TicketBarcode(Modifier.width(29.dp).fillMaxHeight().padding(start = 10.dp, top = 13.dp, bottom = 13.dp))
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp, top = 11.dp, bottom = 13.dp, end = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) { TicketField("TRIP", trip.title, true) }
                    TicketField("STATUS", trip.statusText.ifBlank { "지난 여행" })
                }
                TicketField("DESTINATION / 목적지", trip.placeText.ifBlank { "목적지 미정" }, true)
                TicketField("여행 기간", trip.dateText)
            }
            TicketPerforation()
            Column(modifier = Modifier.width(68.dp).padding(horizontal = 8.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("TRIP_PLAN", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TicketInk, modifier = Modifier.clearAndSetSemantics { })
                Text(trip.placeText.ifBlank { "목적지 미정" }, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TicketInk, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.clearAndSetSemantics { })
            }
        }
    }
}

@Composable
private fun BlueTicket(trip: HomeTripUiModel, accent: Color) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 180.dp)) {
        Column(modifier = Modifier.width(42.dp).fillMaxHeight().background(accent).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Text("✈", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.clearAndSetSemantics { })
            Text("T\nR\nI\nP", color = Color.White, fontWeight = FontWeight.Black, style = MaterialTheme.typography.labelMedium, modifier = Modifier.clearAndSetSemantics { })
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            TicketField("DESTINATION / 목적지", trip.placeText.ifBlank { "목적지 미정" }, true)
            TicketField("TRIP", trip.title, true)
            TicketField("여행 기간", trip.dateText)
        }
        TicketPerforation()
        Column(modifier = Modifier.width(85.dp).fillMaxHeight().background(Color(0xFFE1EEFC)).padding(horizontal = 10.dp, vertical = 14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text("TRIP_PLAN", style = MaterialTheme.typography.labelSmall, color = TicketInk, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics { })
            TicketField("STATUS", trip.statusText.ifBlank { "지난 여행" }, true)
        }
    }
}

@Composable
private fun RedTicket(trip: HomeTripUiModel, accent: Color) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 180.dp)) {
        Column(modifier = Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            TicketField("TRIP", trip.title, true)
            TicketField("DESTINATION / 목적지", trip.placeText.ifBlank { "목적지 미정" }, true)
            TicketField("여행 기간", trip.dateText)
        }
        TicketBarcode(Modifier.width(22.dp).fillMaxHeight().padding(vertical = 20.dp))
        TicketPerforation()
        Column(modifier = Modifier.width(92.dp).fillMaxHeight().background(accent).padding(horizontal = 10.dp, vertical = 14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            TicketBrand(Color.White)
            Column {
                Text("STATUS", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text(trip.statusText.ifBlank { "지난 여행" }, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Black, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun TicketBrand(color: Color) {
    Text("Trip_plan ✈", color = color, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, style = MaterialTheme.typography.labelLarge, maxLines = 1, modifier = Modifier.clearAndSetSemantics { })
}

@Composable
private fun TicketPerforation() {
    Canvas(modifier = Modifier.width(1.dp).fillMaxHeight().clearAndSetSemantics { }) {
        drawLine(color = Color(0xFFAAAAAA), start = androidx.compose.ui.geometry.Offset(size.width / 2, 0f), end = androidx.compose.ui.geometry.Offset(size.width / 2, size.height), strokeWidth = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())))
    }
}

@Composable
private fun TicketField(label: String, value: String, prominent: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = TicketInk, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        Text(value, color = TicketInk, style = if (prominent) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun TicketBarcode(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.clearAndSetSemantics { }) {
        val pattern = intArrayOf(2, 1, 3, 1, 1, 2, 2, 1, 4, 1, 2, 2, 1, 1, 3, 2)
        var y = 0f
        var index = 0
        while (y < size.height) {
            val thickness = pattern[index % pattern.size].dp.toPx()
            if (index % 2 == 0) drawRect(color = TicketInk, topLeft = androidx.compose.ui.geometry.Offset(0f, y), size = androidx.compose.ui.geometry.Size(size.width, minOf(thickness, size.height - y)))
            y += thickness
            index++
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun PastTripCardPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TicketStyle.entries.forEach { style ->
                PastTripCard(previewTrip.copy(section = HomeTripSection.Past, statusText = "여행 종료"), onClick = {}, style = style)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f)
@Composable
private fun PastTripCardLargeTextPreview() {
    MaterialTheme {
        PastTripCard(previewTrip.copy(title = "오래 기억하고 싶은 아주 긴 여행 이름", placeText = "", section = HomeTripSection.Past, statusText = "여행 완료"), onClick = {})
    }
}

private val previewTrip = HomeTripUiModel(
    id = 1L,
    title = "제주 여름 여행",
    dateText = "2026.07.21 - 2026.07.25",
    placeText = "제주",
)

private val previewPastTrips = listOf(
    HomeTripUiModel(101L, "다낭 여행", "2026.03.15 - 2026.03.19", "다낭", "여행 완료", HomeTripSection.Past),
    HomeTripUiModel(102L, "제주 여행", "2026.03.08 - 2026.03.10", "제주", "여행 완료", HomeTripSection.Past),
    HomeTripUiModel(104L, "봄날의 교토", "2026.02.15 - 2026.02.19", "교토", "여행 종료", HomeTripSection.Past),
    HomeTripUiModel(105L, "바다를 보러 부산으로", "2026.01.10 - 2026.01.12", "부산", "여행 완료", HomeTripSection.Past),
    HomeTripUiModel(103L, "오래 기억하고 싶은 가족과 함께한 도쿄 여행", "2025.10.03 - 2025.10.07", "도쿄", "여행 종료", HomeTripSection.Past),
)

@Composable
private fun PastTripListPreview() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(isLoading = false, trips = previewPastTrips),
            initialTabIndex = 2,
        )
    }
}

@Preview(name = "지난 여행 목록 - 앨범 시안", showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun PastTripListAlbumPreview() = PastTripListPreview()

private val previewExchangeRates = listOf(
    HomeExchangeRateUiModel("USD", "미국 달러", 1, "1,466.8"),
    HomeExchangeRateUiModel("JPY", "일본 엔", 100, "952.3"),
    HomeExchangeRateUiModel("EUR", "유로", 1, "1,692.4"),
    HomeExchangeRateUiModel("VND", "베트남 동", 1_000, "52.7"),
)

@Preview(showBackground = true)
@Composable
private fun HomeScreenEmptyPreview() {
    MaterialTheme { HomeScreenContent(uiState = HomeUiState(isLoading = false)) }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenWithTripsPreview() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                ongoingTrips = listOf(previewTrip),
                upcomingTrips = listOf(previewTrip.copy(id = 2L, title = "부산 주말 여행")),
                pastTrips = listOf(
                    previewTrip.copy(
                        id = 3L,
                        title = "지난 서울 여행",
                        section = HomeTripSection.Past,
                    )
                ),
                exchangeRates = previewExchangeRates,
                availableCurrencies = previewExchangeRates,
                selectedCurrencyUnits = previewExchangeRates.mapTo(linkedSetOf()) { it.currencyCode },
                exchangeRateDateText = "2026.11.10 기준",
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeCurrencySelectorPreview() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                exchangeRates = previewExchangeRates,
                availableCurrencies = previewExchangeRates,
                selectedCurrencyUnits = setOf("USD", "EUR"),
                exchangeRateDateText = "2026.11.10 기준",
                isCurrencySelectorVisible = true,
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenErrorPreview() {
    MaterialTheme {
        HomeScreenContent(uiState = HomeUiState(isLoading = false, isLoadFailed = true))
    }
}
