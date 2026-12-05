package kurou.kodriver.core.acewindowsdata.preferences

import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BLACK_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BLACK_WHITE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_GREEN_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_ORANGE_CIRCLE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_RED_YELLOW_STRIPES_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_WHITE_FLAG_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_YELLOW_FLAG_READOUT_TEXT_DEFAULT
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class AceWindowsFlagReadoutTextPreferencesSerializerTest {
    @Test
    fun `デフォルト値は各フラッグの既定文言`() {
        assertEquals(
            AceWindowsFlagReadoutTextPreferences(
                checkeredFlagText = ACE_WINDOWS_CHECKERED_FLAG_READOUT_TEXT_DEFAULT,
                whiteFlagText = ACE_WINDOWS_WHITE_FLAG_READOUT_TEXT_DEFAULT,
                greenFlagText = ACE_WINDOWS_GREEN_FLAG_READOUT_TEXT_DEFAULT,
                redFlagText = ACE_WINDOWS_RED_FLAG_READOUT_TEXT_DEFAULT,
                blueFlagText = ACE_WINDOWS_BLUE_FLAG_READOUT_TEXT_DEFAULT,
                yellowFlagText = ACE_WINDOWS_YELLOW_FLAG_READOUT_TEXT_DEFAULT,
                blackFlagText = ACE_WINDOWS_BLACK_FLAG_READOUT_TEXT_DEFAULT,
                blackWhiteFlagText = ACE_WINDOWS_BLACK_WHITE_FLAG_READOUT_TEXT_DEFAULT,
                orangeCircleFlagText = ACE_WINDOWS_ORANGE_CIRCLE_FLAG_READOUT_TEXT_DEFAULT,
                redYellowStripesFlagText = ACE_WINDOWS_RED_YELLOW_STRIPES_FLAG_READOUT_TEXT_DEFAULT,
            ),
            AceWindowsFlagReadoutTextPreferencesSerializer.defaultValue,
        )
    }

    @Test
    fun `全フラッグのカスタム文言と空文字は往復後も保持する`() =
        runTest {
            listOf(
                AceWindowsFlagReadoutTextPreferences(
                    checkeredFlagText = "チェッカー、完走",
                    whiteFlagText = "ホワイト",
                    greenFlagText = "グリーン",
                    redFlagText = "レッド",
                    blueFlagText = "ブルー",
                    yellowFlagText = "イエロー",
                    blackFlagText = "ブラック",
                    blackWhiteFlagText = "ブラックホワイト",
                    orangeCircleFlagText = "オレンジ",
                    redYellowStripesFlagText = "ストライプ",
                ),
                AceWindowsFlagReadoutTextPreferences(
                    checkeredFlagText = "",
                    whiteFlagText = "",
                    greenFlagText = "",
                    redFlagText = "",
                    blueFlagText = "",
                    yellowFlagText = "",
                    blackFlagText = "",
                    blackWhiteFlagText = "",
                    orangeCircleFlagText = "",
                    redYellowStripesFlagText = "",
                ),
            ).forEach { original ->
                val output = ByteArrayOutputStream()
                AceWindowsFlagReadoutTextPreferencesSerializer.writeTo(original, output)
                val restored =
                    AceWindowsFlagReadoutTextPreferencesSerializer.readFrom(
                        ByteArrayInputStream(output.toByteArray()),
                    )
                assertEquals(original, restored)
            }
        }

    @Test
    fun `欠損フィールドと未知フィールドでは既定値を返す`() =
        runTest {
            // field 11は将来追加するフィールド。field 1がない場合は既定文言を使用する。
            listOf(byteArrayOf(), byteArrayOf(0x5a, 1, 65)).forEach { bytes ->
                assertEquals(
                    AceWindowsFlagReadoutTextPreferences(),
                    AceWindowsFlagReadoutTextPreferencesSerializer.readFrom(ByteArrayInputStream(bytes)),
                )
            }
        }

    @Test
    fun `未知フィールドは既存の空文字を上書きしない`() =
        runTest {
            val bytes = byteArrayOf(0x0a, 0, 0x5a, 1, 65)
            assertEquals(
                "",
                AceWindowsFlagReadoutTextPreferencesSerializer.readFrom(ByteArrayInputStream(bytes)).checkeredFlagText,
            )
        }

    @Test
    fun `フィールド1のみの既存データでは追加9種は既定値になる`() =
        runTest {
            listOf(byteArrayOf(0x0a, 1, 65), byteArrayOf(0x0a, 0)).forEach { bytes ->
                val restored = AceWindowsFlagReadoutTextPreferencesSerializer.readFrom(ByteArrayInputStream(bytes))
                assertEquals(
                    AceWindowsFlagReadoutTextPreferences(checkeredFlagText = if (bytes.size == 2) "" else "A"),
                    restored,
                )
            }
        }

    @Test
    fun `フィールド1から8の既存データを保持し追加2種は既定値になる`() =
        runTest {
            // 既存フィールドの保存文言と明示的な空文字を交互に含む。
            val bytes =
                byteArrayOf(
                    0x0a,
                    1,
                    65,
                    0x12,
                    0,
                    0x1a,
                    1,
                    66,
                    0x22,
                    0,
                    0x2a,
                    1,
                    67,
                    0x32,
                    0,
                    0x3a,
                    1,
                    68,
                    0x42,
                    0,
                )
            assertEquals(
                AceWindowsFlagReadoutTextPreferences(
                    checkeredFlagText = "A",
                    whiteFlagText = "",
                    greenFlagText = "B",
                    redFlagText = "",
                    blueFlagText = "C",
                    yellowFlagText = "",
                    blackFlagText = "D",
                    blackWhiteFlagText = "",
                ),
                AceWindowsFlagReadoutTextPreferencesSerializer.readFrom(ByteArrayInputStream(bytes)),
            )
        }
}
