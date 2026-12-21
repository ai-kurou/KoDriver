package kurou.kodriver.feature.otherlist

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OtherListSwitchCallbacksTest {
    @Test
    fun `スイッチ付きの項目は現在値と対応する変更先を返し、それ以外の項目はnullを返す`() {
        val changes = mutableListOf<String>()
        val callbacks =
            OtherListSwitchCallbacks(
                onOverlayVisibleChange = { changes += "overlay:$it" },
                onKeepScreenOnChange = { changes += "keepScreenOn:$it" },
                onDynamicColorEnabledChange = { changes += "dynamicColor:$it" },
                onHapticFeedbackEnabledChange = { changes += "haptic:$it" },
                onStartupEnabledChange = { changes += "startup:$it" },
                onAutoSwitchSimulatorEnabledChange = { changes += "autoSwitch:$it" },
            )
        val uiState =
            OtherListUiState(
                overlayVisible = true,
                keepScreenOn = false,
                dynamicColorEnabled = true,
                hapticFeedbackEnabled = false,
                startupStatus = StartupStatus.Enabled,
                autoSwitchSimulatorEnabled = false,
            )
        val switchItems =
            listOf(
                OtherListItemType.OverlayVisible,
                OtherListItemType.KeepScreenOn,
                OtherListItemType.DynamicColor,
                OtherListItemType.HapticFeedback,
                OtherListItemType.Startup,
                OtherListItemType.AutoSwitchSimulator,
            )

        val checked =
            switchItems.map { item ->
                val binding = requireNotNull(callbacks.bindingFor(item, uiState))
                binding.onCheckedChange(!binding.checked)
                binding.checked
            }

        assertEquals(listOf(true, false, true, false, true, false), checked)
        assertEquals(
            listOf(
                "overlay:false",
                "keepScreenOn:true",
                "dynamicColor:false",
                "haptic:true",
                "startup:false",
                "autoSwitch:true",
            ),
            changes,
        )
        (OtherListItemType.entries - switchItems.toSet()).forEach { item ->
            assertNull(callbacks.bindingFor(item, uiState), "$item")
        }
    }
}
