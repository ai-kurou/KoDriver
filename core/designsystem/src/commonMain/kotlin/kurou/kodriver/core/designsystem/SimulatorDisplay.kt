package kurou.kodriver.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import kurou.kodriver.core.designsystem.generated.resources.Res
import kurou.kodriver.core.designsystem.generated.resources.ace
import kurou.kodriver.core.designsystem.generated.resources.ace_large
import kurou.kodriver.core.designsystem.generated.resources.acr
import kurou.kodriver.core.designsystem.generated.resources.acr_large
import kurou.kodriver.core.designsystem.generated.resources.gt7
import kurou.kodriver.core.designsystem.generated.resources.gt7_large
import kurou.kodriver.core.designsystem.generated.resources.gt7_logo
import kurou.kodriver.core.designsystem.generated.resources.lmu
import kurou.kodriver.core.designsystem.generated.resources.lmu_large
import kurou.kodriver.core.designsystem.generated.resources.lmu_logo
import kurou.kodriver.core.designsystem.generated.resources.platform_label_windows
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_ace_windows
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_acr_windows
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_gt7_ps5
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_lmu_windows
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal const val LMU_WINDOWS_ID = "lmu_windows"
internal const val GT7_PS5_ID = "gt7_ps5"
internal const val ACE_WINDOWS_ID = "ace_windows"
internal const val ACR_WINDOWS_ID = "acr_windows"

/**
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 * このモジュールは core:domain に依存しないため、型ではなく文字列IDを引数にとる。
 */
@Composable
public fun simulatorDisplayName(simulatorId: String): String =
    when (simulatorId) {
        LMU_WINDOWS_ID -> stringResource(Res.string.simulator_name_lmu_windows)
        GT7_PS5_ID -> stringResource(Res.string.simulator_name_gt7_ps5)
        ACE_WINDOWS_ID -> stringResource(Res.string.simulator_name_ace_windows)
        ACR_WINDOWS_ID -> stringResource(Res.string.simulator_name_acr_windows)
        else -> error("未対応のsimulatorId: $simulatorId")
    }

/** [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。 */
@Composable
public fun simulatorIcon(simulatorId: String): Painter =
    when (simulatorId) {
        GT7_PS5_ID -> painterResource(Res.drawable.gt7)
        LMU_WINDOWS_ID -> painterResource(Res.drawable.lmu)
        ACE_WINDOWS_ID -> painterResource(Res.drawable.ace)
        ACR_WINDOWS_ID -> painterResource(Res.drawable.acr)
        else -> error("未対応のsimulatorId: $simulatorId")
    }

/**
 * カード全体に敷き詰めるような、より大きな表示領域向けのシミュレーター画像を返す。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun simulatorLargeImage(simulatorId: String): Painter =
    when (simulatorId) {
        GT7_PS5_ID -> painterResource(Res.drawable.gt7_large)
        LMU_WINDOWS_ID -> painterResource(Res.drawable.lmu_large)
        ACE_WINDOWS_ID -> painterResource(Res.drawable.ace_large)
        ACR_WINDOWS_ID -> painterResource(Res.drawable.acr_large)
        else -> error("未対応のsimulatorId: $simulatorId")
    }

/**
 * シミュレーターのロゴ画像を返す。ロゴを用意していないシミュレーターは `null` を返す（その場合は大きな背景画像自体にロゴが含まれているものとして、ぼかしや暗幕を掛けずにそのまま表示する）。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun simulatorLogoImage(simulatorId: String): Painter? =
    when (simulatorId) {
        GT7_PS5_ID -> painterResource(Res.drawable.gt7_logo)
        LMU_WINDOWS_ID -> painterResource(Res.drawable.lmu_logo)
        ACE_WINDOWS_ID, ACR_WINDOWS_ID -> null
        else -> error("未対応のsimulatorId: $simulatorId")
    }

/**
 * ロゴ画像（ロゴがなければ背景画像）の下に添えるプラットフォーム名（「Windows版」）を返す。添える必要のないシミュレーターは `null` を返す。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun simulatorPlatformLabel(simulatorId: String): String? =
    when (simulatorId) {
        LMU_WINDOWS_ID, ACE_WINDOWS_ID, ACR_WINDOWS_ID -> stringResource(Res.string.platform_label_windows)
        GT7_PS5_ID -> null
        else -> error("未対応のsimulatorId: $simulatorId")
    }

/**
 * ナビゲーション項目など表示幅が限られる場所向けの短縮名（"LMU (Win)"・"GT7"・"ACE (Win)"・"ACR (Win)"）を返す。
 * これらは略称であり翻訳対象ではないため文字列リソース化しない。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
public fun simulatorShortName(simulatorId: String): String =
    when (simulatorId) {
        LMU_WINDOWS_ID -> "LMU (Win)"
        GT7_PS5_ID -> "GT7"
        ACE_WINDOWS_ID -> "ACE (Win)"
        ACR_WINDOWS_ID -> "ACR (Win)"
        else -> error("未対応のsimulatorId: $simulatorId")
    }
