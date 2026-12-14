package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.FocusFirstRowOnEntry
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.core.designsystem.KoDriverVerticalScrollbar
import kurou.kodriver.core.designsystem.KofiSupportButton
import kurou.kodriver.core.designsystem.ListRowFocusState
import kurou.kodriver.core.designsystem.LocalBottomEndOverlayInset
import kurou.kodriver.core.designsystem.RestoreRowFocusOnReturn
import kurou.kodriver.core.designsystem.handleListRowArrowKey

/** アプリバージョン行の項目キー。項目の [OtherListItemType.id] と衝突しない値を使う。 */
internal const val OTHER_APP_VERSION_ROW_KEY = "app_version"

/** Ko-fi 支援ボタンの項目キー。項目の [OtherListItemType.id] と衝突しない値を使う。 */
private const val OTHER_KOFI_SUPPORT_KEY = "kofi_support_banner"
private val OTHER_KOFI_SUPPORT_MAX_WIDTH = 280.dp

/**
 * 一覧の行（項目とアプリバージョン行）の並び順と、LazyColumn 上のインデックス。
 *
 * [itemKeys] は ↑↓ の移動対象を並び順に並べた項目キー、[lazyIndexes] は同じ順の LazyList インデックス。
 */
internal data class OtherListRowLayout(
    val itemKeys: List<String>,
    val lazyIndexes: List<Int>,
)

/**
 * [OtherListPane] の LazyColumn に並べる順序を再現し、行の項目キーと LazyList インデックスを求める。
 *
 * セクションごとに見出し1件を並べ、項目は1件ずつ並べる（区切り線は同じ item の中にあり数えない）。
 * アプリバージョン行は情報セクションの項目の直後に置く。項目のないセクションは並べない。
 */
internal fun otherListRowLayout(
    groupedItems: Map<OtherListSection, List<OtherListItemType>>,
    appVersionVisible: Boolean,
): OtherListRowLayout {
    val itemKeys = mutableListOf<String>()
    val lazyIndexes = mutableListOf<Int>()
    var lazyIndex = 0
    otherListSections.forEach { section ->
        val sectionItems = groupedItems[section].orEmpty()
        if (sectionItems.isNotEmpty()) {
            // セクション見出し
            lazyIndex += 1
            sectionItems.forEach { item ->
                itemKeys += item.id
                lazyIndexes += lazyIndex
                lazyIndex += 1
            }
            if (section == OtherListSection.Information && appVersionVisible) {
                itemKeys += OTHER_APP_VERSION_ROW_KEY
                lazyIndexes += lazyIndex
                lazyIndex += 1
            }
        }
    }
    return OtherListRowLayout(itemKeys = itemKeys, lazyIndexes = lazyIndexes)
}

/**
 * OtherList の画面を表示する Composable。
 */
@Composable
internal fun OtherListPane(
    uiState: OtherListUiState,
    onItemClick: (OtherListItemType) -> Unit,
    onOverlayVisibleChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onDynamicColorEnabledChange: (Boolean) -> Unit,
    onHapticFeedbackEnabledChange: (Boolean) -> Unit,
    onStartupEnabledChange: (Boolean) -> Unit,
    onAutoSwitchSimulatorEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onAppVersionTapped: () -> Unit = {},
    onStartAppUpdate: () -> Unit = {},
    restoreFocusItemKey: String? = null,
    onFocusRestored: () -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
) {
    val coroutineScope = rememberCoroutineScope()
    val groupedItems = remember(uiState.items) { uiState.items.groupBy { it.section() } }
    val appVersionVisible = uiState.appVersionLabel.isNotBlank() && uiState.appVersion.isNotBlank()
    val rowLayout = remember(groupedItems, appVersionVisible) { otherListRowLayout(groupedItems, appVersionVisible) }
    val rowFocusState = remember { ListRowFocusState() }
    val switchCallbacks =
        remember(
            onOverlayVisibleChange,
            onKeepScreenOnChange,
            onDynamicColorEnabledChange,
            onHapticFeedbackEnabledChange,
            onStartupEnabledChange,
            onAutoSwitchSimulatorEnabledChange,
        ) {
            OtherListSwitchCallbacks(
                onOverlayVisibleChange = onOverlayVisibleChange,
                onKeepScreenOnChange = onKeepScreenOnChange,
                onDynamicColorEnabledChange = onDynamicColorEnabledChange,
                onHapticFeedbackEnabledChange = onHapticFeedbackEnabledChange,
                onStartupEnabledChange = onStartupEnabledChange,
                onAutoSwitchSimulatorEnabledChange = onAutoSwitchSimulatorEnabledChange,
            )
        }
    FocusFirstRowOnEntry(
        firstItemKey = rowLayout.itemKeys.firstOrNull(),
        enabled = restoreFocusItemKey == null && uiState.selectedItem == null,
        focusState = rowFocusState,
        listState = listState,
        lazyIndexOf = { rowLayout.lazyIndexes.firstOrNull() },
    )
    RestoreRowFocusOnReturn(
        restoreItemKey = restoreFocusItemKey,
        focusState = rowFocusState,
        onRestored = onFocusRestored,
        listState = listState,
        lazyIndexOf = { key ->
            val index = rowLayout.itemKeys.indexOf(key)
            if (index >= 0) rowLayout.lazyIndexes[index] else null
        },
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            // 右下に重なる音声認識のチップに、末尾の項目が隠れないよう下端を空ける
            contentPadding = PaddingValues(bottom = LocalBottomEndOverlayInset.current),
            modifier =
                Modifier
                    .fillMaxSize()
                    .onKeyEvent { event ->
                        handleListRowArrowKey(
                            event = event,
                            focusState = rowFocusState,
                            itemKeys = rowLayout.itemKeys,
                            firstItemLazyIndex = 0,
                            listState = listState,
                            coroutineScope = coroutineScope,
                            lazyIndexOf = { rowLayout.lazyIndexes[it] },
                        )
                    }.padding(vertical = KoDriverSpacing.small),
        ) {
            otherListSections.forEach { section ->
                val sectionItems = groupedItems[section].orEmpty()
                if (sectionItems.isNotEmpty()) {
                    item(key = "section_${section.name}") {
                        OtherListSectionHeader(section)
                        HorizontalDivider()
                    }
                    items(sectionItems, key = { it.id }) { item ->
                        OtherListItem(
                            item = item,
                            uiState = uiState,
                            switchCallbacks = switchCallbacks,
                            onItemClick = onItemClick,
                            onStartAppUpdate = onStartAppUpdate,
                            modifier =
                                Modifier.onFocusChanged {
                                    rowFocusState.onRowFocusChanged(
                                        item.id,
                                        it.hasFocus,
                                    )
                                },
                            rowFocusRequester = rowFocusState.requesterFor(item.id),
                        )
                        HorizontalDivider()
                    }
                    if (section == OtherListSection.Information) {
                        otherAppVersionItem(uiState, appVersionVisible, rowFocusState, onAppVersionTapped)
                    }
                }
            }
            val kofiSupportVisible = OtherListItemType.Support in groupedItems[OtherListSection.Information].orEmpty()
            otherKofiSupportItem(visible = kofiSupportVisible)
        }
        KoDriverVerticalScrollbar(
            listState = listState,
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
        )
    }
}

/** 開発支援の項目があるときだけ、一覧の末尾に Ko-fi の支援ボタンを置く。矢印キーの移動対象には含めない。 */
private fun LazyListScope.otherKofiSupportItem(visible: Boolean) {
    if (!visible) return
    item(key = OTHER_KOFI_SUPPORT_KEY) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(KoDriverSpacing.large),
            contentAlignment = Alignment.Center,
        ) {
            KofiSupportButton(modifier = Modifier.widthIn(max = OTHER_KOFI_SUPPORT_MAX_WIDTH))
        }
    }
}

private fun LazyListScope.otherAppVersionItem(
    uiState: OtherListUiState,
    visible: Boolean,
    rowFocusState: ListRowFocusState,
    onAppVersionTapped: () -> Unit,
) {
    if (!visible) return
    item(key = OTHER_APP_VERSION_ROW_KEY) {
        OtherAppVersionListItem(
            appVersionLabel = uiState.appVersionLabel,
            appVersion = uiState.appVersion,
            onAppVersionTapped = onAppVersionTapped,
            modifier =
                Modifier.onFocusChanged {
                    rowFocusState.onRowFocusChanged(OTHER_APP_VERSION_ROW_KEY, it.hasFocus)
                },
            rowFocusRequester = rowFocusState.requesterFor(OTHER_APP_VERSION_ROW_KEY),
        )
        HorizontalDivider()
    }
}

@Preview(showBackground = true)
@Composable
private fun OtherListPanePreview() {
    KoDriverTheme {
        OtherListPane(
            uiState = OtherListUiState(),
            onItemClick = {},
            onOverlayVisibleChange = {},
            onKeepScreenOnChange = {},
            onDynamicColorEnabledChange = {},
            onHapticFeedbackEnabledChange = {},
            onStartupEnabledChange = {},
            onAutoSwitchSimulatorEnabledChange = {},
        )
    }
}
