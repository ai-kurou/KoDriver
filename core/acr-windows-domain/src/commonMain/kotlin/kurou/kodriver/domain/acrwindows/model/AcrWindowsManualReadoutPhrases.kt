package kurou.kodriver.domain.acrwindows.model

import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey

/**
 * 音声認識の発話から手動読み上げ項目を選ぶための語句。キーは [acrWindowsManualReadoutItemDefinitions] と同じ項目キー。
 * 照合する側は部分一致した語句のうち最も長いものを持つ項目を選ぶこと。同一の語句を複数項目に持たせてはならない。
 */
internal val acrWindowsManualReadoutItemPhrases: Map<String, List<String>> =
    mapOf(
        AcrWindowsReadoutItemKey.BrakeTemperature.Root.value to
            listOf("ブレーキ温度", "ブレーキの温度", "ブレーキ熱"),
        AcrWindowsReadoutItemKey.TyrePressure.Root.value to
            listOf("タイヤ空気圧", "タイヤの空気圧", "空気圧"),
        AcrWindowsReadoutItemKey.RemainingDistance.Root.value to
            listOf("残り距離", "ステージの残り距離", "ステージの残り"),
    )
