package kurou.kodriver.domain.lmuwindows.model

import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey

/**
 * 音声認識の発話から手動読み上げ項目を選ぶための語句。キーは [lmuWindowsManualReadoutItemDefinitions] と同じ項目キー。
 * 認識結果は表記が揺れるため、ひらがな・カタカナ・漢字の言い方を併記する。
 * 「タイヤ残り」と「タイヤ残り周回」のように、ある語句が別項目の語句の一部になっている場合がある。
 * 照合する側は部分一致した語句のうち最も長いものを持つ項目を選ぶこと。同一の語句を複数項目に持たせてはならない。
 */
internal val lmuWindowsManualReadoutItemPhrases: Map<String, List<String>> =
    mapOf(
        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value to
            listOf("エネルギー残量", "バーチャルエネルギー残量", "バーチャルエネルギーの残量", "エネルギーの残量"),
        LmuWindowsReadoutItemKey.RemainingFuel.Root.value to
            listOf("ガソリン", "燃料残量", "燃料の残量", "ガソリン残量"),
        LmuWindowsReadoutItemKey.TyreWear.Root.value to
            listOf(
                "タイヤ摩耗",
                "タイヤ磨耗",
                "タイヤの摩耗",
                "タイヤ残量",
                // 「摩耗」は音声認識で拾われにくいため、残り系の言い方も受け付ける。
                "タイヤ残り",
                "タイヤの残り",
                "タイヤの残量",
            ),
        LmuWindowsReadoutItemKey.BrakeWear.Root.value to
            listOf(
                "ブレーキ残量",
                "ブレーキ摩耗",
                "ブレーキ磨耗",
                "ブレーキの摩耗",
                // 「摩耗」は音声認識で拾われにくいため、残り系の言い方も受け付ける。
                "ブレーキ残り",
                "ブレーキの残り",
                "ブレーキの残量",
            ),
        LmuWindowsReadoutItemKey.BrakeTemperature.Root.value to
            listOf("ブレーキ温度", "ブレーキの温度", "ブレーキ熱"),
        LmuWindowsReadoutItemKey.TyreTemperature.Root.value to
            listOf("タイヤ温度", "タイヤの温度"),
        LmuWindowsReadoutItemKey.FfbClipping.Root.value to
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
        LmuWindowsReadoutItemKey.MyBestLap.Root.value to
            listOf("自己ベスト", "ベストラップ", "ベストタイム", "自己ベストラップ"),
        LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value to
            listOf(
                "バーチャルエネルギー周回",
                "エネルギー周回",
                "エネルギー残り周回",
                "バーチャルエネルギーの残り周回",
                "エネルギーの残り周回",
            ),
        LmuWindowsReadoutItemKey.PitTiming.TyreWear.value to
            listOf(
                "タイヤ周回",
                "タイヤ残り周回",
                "タイヤあと何周",
                "タイヤ摩耗周回",
                // タイヤ摩耗の「残り」系の語句を含む言い方は、より長いこちらの語句で周回数項目に解決する。
                "タイヤの残り周回",
                "タイヤ残りあと何周",
                "タイヤの残りあと何周",
                "タイヤ残り何周",
                "タイヤの残り何周",
                "タイヤ残りは何周",
                "タイヤの残りは何周",
                "タイヤ残りラップ",
                "タイヤの残りラップ",
            ),
        LmuWindowsReadoutItemKey.RemainingFuel.Laps.value to
            listOf("燃料周回", "燃料残り周回", "燃料あと何周", "燃料ラップ", "燃料何周", "燃料はあと何周", "燃料は何周"),
        LmuWindowsReadoutItemKey.ClassCarGap.Root.value to
            listOf("ギャップ", "前後のギャップ", "前後の差", "前後の車", "前後車", "前後とのギャップ"),
    )

internal fun lmuWindowsManualReadoutItemPhrases(itemKey: String): List<String> =
    lmuWindowsManualReadoutItemPhrases[itemKey].orEmpty()
