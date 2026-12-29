package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey

/**
 * 音声認識の発話から手動読み上げ項目を選ぶための語句。キーは [iracingWindowsManualReadoutItemDefinitions] と同じ項目キー。
 * 照合する側は部分一致した語句のうち最も長いものを持つ項目を選ぶこと。同一の語句を複数項目に持たせてはならない。
 */
internal val iracingWindowsManualReadoutItemPhrases: Map<String, List<String>> =
    mapOf(
        IracingWindowsReadoutItemKey.RemainingFuel.Root.value to
            listOf("ガソリン", "燃料残量", "燃料の残量", "ガソリン残量"),
        IracingWindowsReadoutItemKey.RemainingFuelLaps.Root.value to
            listOf("燃料周回", "燃料残り周回", "燃料あと何周", "燃料ラップ", "燃料何周", "燃料はあと何周", "燃料は何周"),
        IracingWindowsReadoutItemKey.MyBestLap.Root.value to
            listOf("自己ベスト", "ベストラップ", "ベストタイム", "自己ベストラップ"),
        IracingWindowsReadoutItemKey.EngineWarning.Root.value to
            listOf("エンジン警告", "エンジンの警告", "エンジンの状態"),
        IracingWindowsReadoutItemKey.IncidentPoint.Root.value to
            listOf("インシデント", "インシデントポイント", "インシデント数"),
        IracingWindowsReadoutItemKey.FfbClipping.Root.value to
            listOf(
                "FFB",
                "FFBクリッピング",
                "FFB出力",
                // 音声認識が英字で返さず、読みのカタカナで返す場合にも反応させる。
                "エフエフビー",
                "エフエフビークリッピング",
                "エフエフビー出力",
                "フォースフィードバック",
            ),
    )
