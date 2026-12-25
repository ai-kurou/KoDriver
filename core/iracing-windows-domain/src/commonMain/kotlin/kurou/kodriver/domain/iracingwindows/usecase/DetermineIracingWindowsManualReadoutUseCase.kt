package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.engine.IracingWindowsManualReadoutText
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.model.formatIracingWindowsMyBestLapReadoutText
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.joinManualReadoutTexts
import kurou.kodriver.domain.model.manualReadoutNoDataText
import kotlin.math.roundToInt

private const val MILLIS_PER_SECOND = 1000

/** iRacing の手動読み上げ項目を読み上げ文言へまとめる UseCase。自動読み上げの判定状態は変更しない。 */
public class DetermineIracingWindowsManualReadoutUseCase {
    /**
     * [telemetry] は最後に受信した値で、未受信は null。自己ベストラップは値が変化するまで再送されない場合があるため、
     * 鮮度を判定しない。0以下（未計測）はデータ無しの文言にする。対応外の項目は含めない。
     */
    public fun determineManualReadout(
        set: ManualReadoutSet,
        telemetry: IracingWindowsTelemetryData?,
    ): IracingWindowsManualReadoutText {
        val myBestLap = IracingWindowsReadoutItemKey.MyBestLap.Root
        val texts =
            set.itemKeys
                .filter { it == myBestLap.value }
                .take(1)
                .map { myBestLapText(set.itemTexts[it], telemetry) }
        return IracingWindowsManualReadoutText(joinManualReadoutTexts(texts), myBestLap)
    }

    private fun myBestLapText(
        savedTemplate: String?,
        telemetry: IracingWindowsTelemetryData?,
    ): String {
        val template = savedTemplate ?: IRACING_WINDOWS_MANUAL_READOUT_MY_BEST_LAP_TEXT_DEFAULT
        val lapTimeMs = telemetry?.let { (it.bestLapTimeSeconds * MILLIS_PER_SECOND).roundToInt() } ?: 0
        return when {
            template.isBlank() -> ""
            lapTimeMs <= 0 -> manualReadoutNoDataText("自己ベストラップ")
            else -> formatIracingWindowsMyBestLapReadoutText(template, lapTimeMs)
        }
    }
}
