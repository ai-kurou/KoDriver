package kurou.kodriver.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import kurou.kodriver.core.designsystem.generated.resources.Res
import kurou.kodriver.core.designsystem.generated.resources.ace
import kurou.kodriver.core.designsystem.generated.resources.ace_large
import kurou.kodriver.core.designsystem.generated.resources.acr
import kurou.kodriver.core.designsystem.generated.resources.acr_card_background
import kurou.kodriver.core.designsystem.generated.resources.acr_large
import kurou.kodriver.core.designsystem.generated.resources.acr_logo
import kurou.kodriver.core.designsystem.generated.resources.gt7
import kurou.kodriver.core.designsystem.generated.resources.gt7_large
import kurou.kodriver.core.designsystem.generated.resources.gt7_logo
import kurou.kodriver.core.designsystem.generated.resources.iracing
import kurou.kodriver.core.designsystem.generated.resources.iracing_large
import kurou.kodriver.core.designsystem.generated.resources.lmu
import kurou.kodriver.core.designsystem.generated.resources.lmu_large
import kurou.kodriver.core.designsystem.generated.resources.lmu_logo
import kurou.kodriver.core.designsystem.generated.resources.platform_label_ps5
import kurou.kodriver.core.designsystem.generated.resources.platform_label_windows
import kurou.kodriver.core.designsystem.generated.resources.platform_playstation
import kurou.kodriver.core.designsystem.generated.resources.platform_windows
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_ace_windows
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_acr_windows
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_gt7_ps5
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_iracing_windows
import kurou.kodriver.core.designsystem.generated.resources.simulator_name_lmu_windows
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val AcrLargeImageAlignment = BiasAlignment(horizontalBias = 1f, verticalBias = -0.6f)

private val LmuAccentColor = Color(0xFFD81B45)
private val Gt7AccentColor = Color(0xFF1565D8)
private val AceAccentColor = Color(0xFFC4161F)
private val AcrAccentColor = Color(0xFFC25100)
private val IracingAccentColor = Color(0xFF2A62C9)

/**
 * このモジュールが画像・表示名を持つシミュレーター。[id] は `Simulator.id` と一致させる。
 * 文字列IDを一度ここへ変換してから `when` で分岐することで、追加時の書き忘れをコンパイルエラーにする。
 */
internal enum class SimulatorUiId(
    val id: String,
) {
    LmuWindows("lmu_windows"),
    Gt7Ps5("gt7_ps5"),
    AceWindows("ace_windows"),
    AcrWindows("acr_windows"),
    IracingWindows("iracing_windows"),
    ;

    companion object {
        fun fromId(id: String): SimulatorUiId? = entries.firstOrNull { it.id == id }

        fun require(id: String): SimulatorUiId = fromId(id) ?: error("未対応のsimulatorId: $id")
    }
}

/**
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 * このモジュールは core:domain に依存しないため、型ではなく文字列IDを引数にとる。
 */
@Composable
public fun simulatorDisplayName(simulatorId: String): String =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.LmuWindows -> stringResource(Res.string.simulator_name_lmu_windows)
        SimulatorUiId.Gt7Ps5 -> stringResource(Res.string.simulator_name_gt7_ps5)
        SimulatorUiId.AceWindows -> stringResource(Res.string.simulator_name_ace_windows)
        SimulatorUiId.AcrWindows -> stringResource(Res.string.simulator_name_acr_windows)
        SimulatorUiId.IracingWindows -> stringResource(Res.string.simulator_name_iracing_windows)
    }

/** [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。 */
@Composable
public fun simulatorIcon(simulatorId: String): Painter =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.Gt7Ps5 -> painterResource(Res.drawable.gt7)
        SimulatorUiId.LmuWindows -> painterResource(Res.drawable.lmu)
        SimulatorUiId.AceWindows -> painterResource(Res.drawable.ace)
        SimulatorUiId.AcrWindows -> painterResource(Res.drawable.acr)
        SimulatorUiId.IracingWindows -> painterResource(Res.drawable.iracing)
    }

/**
 * カード全体に敷き詰めるような、より大きな表示領域向けのシミュレーター画像を返す。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun simulatorLargeImage(simulatorId: String): Painter =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.Gt7Ps5 -> painterResource(Res.drawable.gt7_large)
        SimulatorUiId.LmuWindows -> painterResource(Res.drawable.lmu_large)
        SimulatorUiId.AceWindows -> painterResource(Res.drawable.ace_large)
        SimulatorUiId.AcrWindows -> painterResource(Res.drawable.acr_large)
        SimulatorUiId.IracingWindows -> painterResource(Res.drawable.iracing_large)
    }

/**
 * ロゴ（[simulatorLogoImage]）を中央に重ねる縮小表示の背景画像を返す。
 * [simulatorLargeImage] にロゴが焼き込まれていて二重に見えるシミュレーターは、ロゴを消した画像を返す。
 */
@Composable
public fun simulatorCardBackgroundImage(simulatorId: String): Painter =
    if (SimulatorUiId.require(simulatorId) == SimulatorUiId.AcrWindows) {
        painterResource(Res.drawable.acr_card_background)
    } else {
        simulatorLargeImage(simulatorId)
    }

/**
 * [simulatorLargeImage] を [androidx.compose.ui.layout.ContentScale.Crop] で切り抜くときの寄せ方を返す。
 * 画像内のロゴが中央にないシミュレーターは、横長・縦長の枠でもロゴが残るように寄せる。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
public fun simulatorLargeImageAlignment(simulatorId: String): Alignment =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.AcrWindows -> {
            AcrLargeImageAlignment
        }

        SimulatorUiId.LmuWindows, SimulatorUiId.Gt7Ps5, SimulatorUiId.AceWindows, SimulatorUiId.IracingWindows -> {
            Alignment.Center
        }
    }

/**
 * シミュレーターごとのアクセント色を返す。白い文字を重ねる前提の固定色で、アプリのライト/ダークテーマには依存しない。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
public fun simulatorAccentColor(simulatorId: String): Color =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.LmuWindows -> LmuAccentColor
        SimulatorUiId.Gt7Ps5 -> Gt7AccentColor
        SimulatorUiId.AceWindows -> AceAccentColor
        SimulatorUiId.AcrWindows -> AcrAccentColor
        SimulatorUiId.IracingWindows -> IracingAccentColor
    }

/**
 * シミュレーターのロゴ画像を返す。ロゴを用意していないシミュレーターは `null` を返す（その場合は大きな背景画像自体にロゴが含まれているものとして、ぼかしや暗幕を掛けずにそのまま表示する）。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun simulatorLogoImage(simulatorId: String): Painter? =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.Gt7Ps5 -> painterResource(Res.drawable.gt7_logo)
        SimulatorUiId.LmuWindows -> painterResource(Res.drawable.lmu_logo)
        SimulatorUiId.AcrWindows -> painterResource(Res.drawable.acr_logo)
        SimulatorUiId.AceWindows, SimulatorUiId.IracingWindows -> null
    }

/**
 * カードの左上などに添える対応OSのラベル（「Windows」「PS5」）を返す。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun simulatorPlatformLabel(simulatorId: String): String =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.LmuWindows, SimulatorUiId.AceWindows, SimulatorUiId.AcrWindows, SimulatorUiId.IracingWindows -> {
            stringResource(Res.string.platform_label_windows)
        }

        SimulatorUiId.Gt7Ps5 -> {
            stringResource(Res.string.platform_label_ps5)
        }
    }

/**
 * [simulatorPlatformLabel] に添える対応OSのアイコンを返す。アイコンは単色のシルエットとして描画し、呼び出し側で色を指定する想定。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
@Composable
public fun simulatorPlatformIcon(simulatorId: String): Painter =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.LmuWindows, SimulatorUiId.AceWindows, SimulatorUiId.AcrWindows, SimulatorUiId.IracingWindows -> {
            painterResource(Res.drawable.platform_windows)
        }

        SimulatorUiId.Gt7Ps5 -> {
            painterResource(Res.drawable.platform_playstation)
        }
    }

/**
 * ナビゲーション項目など表示幅が限られる場所向けの短縮名（"LMU (Win)"・"GT7"・"ACE (Win)"・"ACR (Win)"・"iRacing"）を返す。
 * これらは略称であり翻訳対象ではないため文字列リソース化しない。
 * [simulatorId] は `kurou.kodriver.domain.model.Simulator.id` の値と一致させる必要がある。
 */
public fun simulatorShortName(simulatorId: String): String =
    when (SimulatorUiId.require(simulatorId)) {
        SimulatorUiId.LmuWindows -> "LMU (Win)"
        SimulatorUiId.Gt7Ps5 -> "GT7"
        SimulatorUiId.AceWindows -> "ACE (Win)"
        SimulatorUiId.AcrWindows -> "ACR (Win)"
        SimulatorUiId.IracingWindows -> "iRacing"
    }
