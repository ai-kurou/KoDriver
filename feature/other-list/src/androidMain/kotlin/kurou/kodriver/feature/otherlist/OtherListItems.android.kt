package kurou.kodriver.feature.otherlist

import android.os.Build

/**
 * buildOtherListItems のこのプラットフォーム向け実装。
 */
internal actual fun buildOtherListItems(): List<OtherListItemType> {
    val sdkInt = Build.VERSION.SDK_INT
    return OtherListItemType.entries.filter { it !in excludedItems && isAvailableOnSdk(it, sdkInt) }
}

private val excludedItems =
    setOf(
        OtherListItemType.DebugState,
        // Google Play の決済ポリシーとの関係が不明なため、寄付への導線は出さない。
        OtherListItemType.Support,
        OtherListItemType.WakeWordHotkey,
        OtherListItemType.WindowsSpeechUnavailable,
        OtherListItemType.Startup,
        OtherListItemType.OverlayVisible,
        OtherListItemType.OverlayTextSize,
        OtherListItemType.OverlayTextColor,
        OtherListItemType.OverlayBackgroundOpacity,
    )

private fun isAvailableOnSdk(
    item: OtherListItemType,
    sdkInt: Int,
): Boolean =
    when (item) {
        OtherListItemType.DynamicColor -> sdkInt >= Build.VERSION_CODES.S
        OtherListItemType.AccessLocalNetworkPermission -> sdkInt >= Build.VERSION_CODES.BAKLAVA
        else -> true
    }
