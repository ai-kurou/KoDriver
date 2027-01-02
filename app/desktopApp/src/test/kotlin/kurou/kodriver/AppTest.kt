package kurou.kodriver

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.acewindowsdata.aceWindowsDataModule
import kurou.kodriver.core.acewindowsdata.desktopAceWindowsPreferencesDataModule
import kurou.kodriver.core.acrwindowsdata.acrWindowsDataModule
import kurou.kodriver.core.acrwindowsdata.desktopAcrWindowsPreferencesDataModule
import kurou.kodriver.core.appupdatedata.desktopAppUpdateDataModule
import kurou.kodriver.core.feedbackdata.feedbackDataModule
import kurou.kodriver.core.iracingwindowsdata.iracingWindowsDataModule
import kurou.kodriver.core.iracingwindowsdata.iracingWindowsPreferencesDataModule
import kurou.kodriver.core.lmuwindowsdata.desktopLmuWindowsPreferencesDataModule
import kurou.kodriver.core.speechrecognitiondata.speechRecognitionDataModule
import kurou.kodriver.core.telemetrylogdata.telemetryLogDataModule
import kurou.kodriver.core.texttospeechdata.textToSpeechDataModule
import kurou.kodriver.data.desktopDataModule
import kurou.kodriver.data.registerReadoutItemKeys
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.feature.autoreadoutlist.fakeAutoReadoutListModule
import kurou.kodriver.feature.gt7ps5narrator.fakeGt7Ps5DataModule
import kurou.kodriver.feature.lmuwindowsnarrator.fakeLmuWindowsNarratorModule
import kurou.kodriver.feature.main.fakeMainModule
import kurou.kodriver.feature.otherconsoleipdetail.fakeOtherConsoleIpDetailModule
import kurou.kodriver.feature.otherlist.fakeOtherListModule
import kurou.kodriver.feature.otherlist.fakeSpeechSettingsSenderRepository
import kurou.kodriver.feature.otherloglist.fakeOtherLogListModule
import kurou.kodriver.feature.otherloglist.fakeTelemetryLogRepository
import kurou.kodriver.feature.otheroverlaytextcolordetail.fakeOtherOverlayTextColorDetailModule
import kurou.kodriver.feature.otherreadoutstartsounddetail.fakeOtherReadoutStartSoundDetailModule
import kurou.kodriver.feature.otherthemedetail.fakeOtherThemeDetailModule
import kurou.kodriver.feature.othervoicedetail.fakeOtherVoiceDetailModule
import kurou.kodriver.feature.othervolumedetail.fakeOtherVolumeDetailModule
import kurou.kodriver.feature.speechrecognition.fakeSpeechRecognitionModule
import kurou.kodriver.presentation.AppScreen
import kurou.kodriver.presentation.NarratorOverlayScreen
import kurou.kodriver.presentation.featureModules
import org.junit.AfterClass
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.BeforeTest
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AppTest {
    companion object {
        private lateinit var tempDirectory: Path

        private const val READOUT_PRIORITY_HELP_DESCRIPTION =
            "一覧の上にある項目ほど優先度が高くなります。キューがOFFの項目は、読み上げ中の項目より優先度が高ければ割り込み、同じか低ければ読み上げを省略します。読み上げ中の項目がなければ、そのまま読み上げます。手動・音声の読み上げ中は、キューがOFFの項目は読み上げを省略します。"

        @BeforeClass
        @JvmStatic
        fun setUpKoin() {
            tempDirectory = Files.createTempDirectory("kodriver-app-test")
            val directory = tempDirectory.toString()
            registerReadoutItemKeys()
            startKoin {
                // Koinは同一型のsingleが複数登録された場合、後から登録した方で上書きする。
                // featureModules（lmuWindowsNarratorModule/gt7Ps5NarratorModuleのincludes(platformSoundModule)
                // で本物のSoundPlayerを再バインドする）をFake群より後ろに置くと、Fakeが上書きされてしまう。
                // 必ずfeatureModulesを先に、Fake群を最後に登録すること。
                // :core:lmu-windows-data の lmuWindowsDataModule は含めない。LMU/GT7の各Repositoryは
                // fakeLmuWindowsNarratorModule / fakeGt7Ps5DataModule が最後に上書きするため実質未使用になる。
                modules(
                    listOf(
                        desktopDataModule(directory),
                        desktopAppUpdateDataModule,
                        telemetryLogDataModule(directory),
                        feedbackDataModule,
                        desktopAceWindowsPreferencesDataModule(directory),
                        iracingWindowsPreferencesDataModule(directory),
                        desktopAcrWindowsPreferencesDataModule(directory),
                        desktopLmuWindowsPreferencesDataModule(directory),
                        aceWindowsDataModule,
                        acrWindowsDataModule,
                        iracingWindowsDataModule,
                        textToSpeechDataModule,
                        speechRecognitionDataModule,
                    ) +
                        featureModules +
                        listOf(
                            fakeGt7Ps5DataModule,
                            fakeLmuWindowsNarratorModule,
                            fakeAutoReadoutListModule,
                            fakeOtherLogListModule,
                            fakeMainModule,
                            fakeSpeechRecognitionModule,
                            fakeOtherThemeDetailModule,
                            fakeOtherReadoutStartSoundDetailModule,
                            fakeOtherConsoleIpDetailModule,
                            fakeOtherVolumeDetailModule,
                            fakeOtherVoiceDetailModule,
                            fakeOtherListModule,
                            fakeOtherOverlayTextColorDetailModule,
                        ),
                )
            }
        }

        @AfterClass
        @JvmStatic
        fun tearDownKoin() {
            try {
                stopKoin()
            } finally {
                tempDirectory.toFile().deleteRecursively()
            }
        }
    }

    @get:Rule
    val rule = createComposeRule()

    @BeforeTest
    fun setUp() {
        fakeTelemetryLogRepository.clear()
    }

    @Test
    fun `LMU選択時に読み上げ項目を順にタップする`() {
        setContent()

        selectSimulator("Le Mans Ultimate（Windows版）")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("フラッグ")
        clickItemAndVerifyDescription(
            "フラッグ",
            "ブルーフラッグ・イエローフラッグ・レッドフラッグ・フルコースイエローなどのフラッグ状況を音声でお知らせします。",
        )
        scrollToItem("タイヤ温度")
        clickItemAndVerifyDescription(
            "タイヤ温度",
            "タイヤの温度状況を音声でお知らせします。判定にはカーカス温度を使用するため、ゲーム上に表示されるタイヤ温度とは若干の温度差が生じる場合があります。",
        )
        scrollToItem("ブレーキ温度")
        clickItemAndVerifyDescription(
            "ブレーキ温度",
            "ブレーキ温度が過熱した際に音声でお知らせします。" +
                "一度警告を読み上げた後は、4輪すべてが閾値より約100℃低い温度まで下がるまで再度読み上げません。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("ブレーキ摩耗")
        clickItemAndVerifyDescription(
            "ブレーキ摩耗",
            "ブレーキの残量が設定した閾値以下になった際に音声でお知らせします。" +
                "一度警告を読み上げた後は、ブレーキを交換して全輪の残量が閾値を超えるまで再度読み上げません。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("車両接近")
        clickItemAndVerifyDescription("車両接近", "周囲の車両が接近した際に音声でお知らせします。")
        scrollToItem("ピットタイミング")
        clickItemAndVerifyDescription(
            "ピットタイミング",
            "ピットインの最適なタイミングが近づいたときに音声でお知らせします。\n" +
                "毎周ベストラップの30秒前に、バーチャルエネルギー残量・タイヤ摩耗・燃料残量の予想残り周回数を判定し、" +
                "いずれかが閾値以下であれば、より緊急性の高い（予想残り周回数が少ない）方を1回だけ読み上げます。\n" +
                "車両クラスに応じてバーチャルエネルギーまたは燃料を判定します。\n" +
                "読み上げる文言は、バーチャルエネルギー・タイヤ摩耗・燃料それぞれ下の欄で設定できます。\n" +
                "予想残り周回数は、直近に完走した1周分の消費量をもとに算出します。" +
                "バーチャルエネルギー補充・タイヤ交換・給油を検出した周は、消費量の計算に使いません。\n" +
                "アプリの起動直後や、シミュレーターを切り替えた直後は、消費量の実績がないため、" +
                "予想残り周回数が読み上げられない、または読み上げのタイミングがずれることがあります。1周ほど走ると安定します。",
        )
        scrollToItem("バーチャルエネルギー残量")
        clickItemAndVerifyDescription(
            "バーチャルエネルギー残量",
            "バーチャルエネルギー残量が設定した閾値以下になった場合に音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("燃料残量")
        clickItemAndVerifyDescription(
            "燃料残量",
            "燃料残量が設定した閾値以下になった場合に音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("タイヤ摩耗")
        clickItemAndVerifyDescription(
            "タイヤ摩耗",
            "タイヤの残り（残存率）が設定した閾値以下になった場合に音声でお知らせします。いずれかのタイヤが条件を満たすと読み上げ、全タイヤが閾値を上回るまでは再度読み上げません。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("車両故障")
        clickItemAndVerifyDescription(
            "車両故障",
            "車両の故障状況を音声でお知らせします。\n読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("自己ベストラップ")
        clickItemAndVerifyDescription(
            "自己ベストラップ",
            "自己ベストラップを更新したときに音声でお知らせします。\n読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("FFBクリッピング")
        clickItemAndVerifyDescription(
            "FFBクリッピング",
            "FFB（フォースフィードバック）クリッピングは、ステアリングに伝える力の出力が上限に達して頭打ちになった状態です。" +
                "出力が上限を超えた分は切り捨てられるため、力の強弱の差が潰れ、路面やタイヤの情報が手に伝わりにくくなります。",
        )
    }

    @Test
    fun `GT7選択時に読み上げ項目を順にタップする`() {
        setContent()

        selectSimulator("Gran Turismo 7（PS5）")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("燃料残り周回数")
        clickItemAndVerifyDescription(
            "燃料残り周回数",
            "各ラップごとに燃料と走行可能な残り周回数を計算します。現在のベストラップの30秒前にあたるタイミングで判定し、" +
                "設定した周回数以下になると音声でお知らせします。\n" +
                "計算には、レース開始時の燃料と給油量の合計から求めた平均消費量を使います。" +
                "この基準は、セッションが変わったとき(周回数が戻ったとき)、" +
                "アプリを再起動したとき、シミュレーターを切り替えたときに、その時点の燃料で取り直します。\n" +
                "アプリの起動直後や、シミュレーターを切り替えた直後は、消費量の実績がないため、" +
                "予想残り周回数が読み上げられない、または読み上げのタイミングがずれることがあります。" +
                "1周ほど走ると安定します。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "燃料残量",
            "燃料残量が設定した閾値以下になった場合に、音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "タイヤ温度",
            "タイヤの温度状況を音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "自己ベストラップ",
            "自己ベストラップを更新したときに音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
    }

    @Test
    fun `ACE選択時に読み上げ項目を順にタップする`() {
        setContent()

        selectSimulator("Assetto Corsa EVO（Windows版）")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("フラッグ")
        clickItemAndVerifyDescription(
            "フラッグ",
            "ホワイトフラッグ・グリーンフラッグ・レッドフラッグ・イエローフラッグなどのフラッグ状況を音声でお知らせします。",
        )
        clickItemAndVerifyDescription("車両接近", "周囲の車両が接近した際に音声でお知らせします。")
        scrollToItem("燃料残り周回数")
        clickItemAndVerifyDescription(
            "燃料残り周回数",
            "ACEが算出する残燃料で走行可能な周回数をもとに判定し、設定した周回数以下になると" +
                "1周減るごとに音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("燃料残量")
        clickItemAndVerifyDescription(
            "燃料残量",
            "燃料残量が設定した閾値以下になった場合に、音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("タイヤ温度")
        clickItemAndVerifyDescription(
            "タイヤ温度",
            "タイヤの温度状況を音声でお知らせします。判定にはカーカス温度を使用するため、ゲーム上に表示されるタイヤ温度とは若干の温度差が生じる場合があります。",
        )
        scrollToItem("ブレーキ温度")
        clickItemAndVerifyDescription(
            "ブレーキ温度",
            "いずれかのブレーキが過熱閾値以上になると読み上げます。一度過熱を判定すると、" +
                "すべてのブレーキが閾値より100℃以上下がるまで再び読み上げません。",
        )
        scrollToItem("FFBクリッピング")
        clickItemAndVerifyDescription(
            "FFBクリッピング",
            "FFB（フォースフィードバック）クリッピングは、ステアリングに伝える力の出力が上限に達して頭打ちになった状態です。" +
                "出力が上限を超えた分は切り捨てられるため、力の強弱の差が潰れ、路面やタイヤの情報が手に伝わりにくくなります。",
        )
        scrollToItem("自己ベストラップ")
        clickItemAndVerifyDescription(
            "自己ベストラップ",
            "自己ベストラップを更新したときに音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
    }

    @Test
    fun `ACR選択時に読み上げ項目を順にタップする`() {
        setContent()
        selectSimulator("Assetto Corsa Rally（Windows版）")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("ブレーキ温度")
        clickItemAndVerifyDescription(
            "ブレーキ温度",
            "いずれかのブレーキが過熱閾値以上になると読み上げます。一度過熱を判定すると、" +
                "すべてのブレーキが閾値より100℃以上下がるまで再び読み上げません。",
        )
        scrollToItem("タイヤ空気圧")
        clickItemAndVerifyDescription(
            "タイヤ空気圧",
            "いずれかのタイヤの空気圧が閾値に達すると読み上げます。" +
                "一度読み上げると、すべてのタイヤが閾値から5 kPa（約0.7 psi）以上戻るまで再び読み上げません。",
        )
        scrollToItem("残り距離")
        clickItemAndVerifyDescription(
            "残り距離",
            "ステージの残り距離が設定した距離以下になると読み上げます。" +
                "一度読み上げると、ステージをやり直すまで再び読み上げません。" +
                "ステージ長が取得できないときは読み上げません。",
        )
    }

    @Test
    fun `iRacing選択時に読み上げ項目を順にタップする`() {
        setContent()
        selectSimulator("iRacing")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("フラッグ")
        clickItemAndVerifyDescription(
            "フラッグ",
            "チェッカー・ホワイト・グリーン・イエロー・レッド・ブルーなどのフラッグ状況を音声でお知らせします。",
        )
        scrollToItem("車両接近")
        clickItemAndVerifyDescription("車両接近", "並走する車両が現れた際に音声でお知らせします。")
        scrollToItem("インシデントポイント")
        clickItemAndVerifyDescription(
            "インシデントポイント",
            "インシデントポイントが増えたときに音声でお知らせします。\n読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("エンジン警告")
        clickItemAndVerifyDescription("エンジン警告", "水温・燃圧・油圧・油温のエンジン警告を音声でお知らせします。")
        scrollToItem("燃料残量")
        clickItemAndVerifyDescription(
            "燃料残量",
            "燃料残量が設定した閾値以下になった場合に、音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("燃料残り周回数")
        clickItemAndVerifyDescription(
            "燃料残り周回数",
            "直近の1周の燃料消費量から残り周回数を計算し、設定した周回数以下になると音声でお知らせします。" +
                "給油・コーション・ピットロードを含む周などは計算に使いません。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("自己ベストラップ")
        clickItemAndVerifyDescription(
            "自己ベストラップ",
            "自己ベストラップを更新したときに音声でお知らせします。\n読み上げる文言は下の欄で設定できます。",
        )
        scrollToItem("FFBクリッピング")
        clickItemAndVerifyDescription(
            "FFBクリッピング",
            "FFB（フォースフィードバック）クリッピングは、ステアリングに伝える力の出力が上限に達して頭打ちになった状態です。" +
                "出力が上限を超えた分は切り捨てられるため、力の強弱の差が潰れ、路面やタイヤの情報が手に伝わりにくくなります。",
        )
        scrollToItem("ピットリミッター")
        clickItemAndVerifyDescription(
            "ピットリミッター",
            "ピットリミッターは、ピットロードで車の速度を制限速度以下に抑える装置です。" +
                "入れ忘れたままピットロードを走ると、速度違反のペナルティを受けることがあります。",
        )
    }

    @Test
    fun `LMU選択時に接続状況バナーが表示される`() {
        setContent()

        selectSimulator("Le Mans Ultimate（Windows版）")
        waitUntilDisplayed("シミュレーター接続待機中")
        rule.onNodeWithText("シミュレーター接続待機中").assertHasNoClickAction()
        // Desktop ではサーバーIP設定への導線がないため、バナー表示のみ確認する。
    }

    @Test
    fun `ACE選択時に接続状況バナーが表示される`() {
        setContent()

        selectSimulator("Assetto Corsa EVO（Windows版）")
        waitUntilDisplayed("シミュレーター接続待機中")
        rule.onNodeWithText("シミュレーター接続待機中").assertHasNoClickAction()
        // Desktop ではサーバーIP設定への導線がないため、バナー表示のみ確認する。
    }

    @Test
    fun `ACR選択時に接続状況バナーが表示される`() {
        setContent()

        selectSimulator("Assetto Corsa Rally（Windows版）")
        waitUntilDisplayed("シミュレーター接続待機中")
        rule.onNodeWithText("シミュレーター接続待機中").assertHasNoClickAction()
        // Desktop ではサーバーIP設定への導線がないため、バナー表示のみ確認する。
    }

    @Test
    fun `iRacing選択時に接続状況バナーが表示される`() {
        setContent()

        selectSimulator("iRacing")
        waitUntilDisplayed("シミュレーター接続待機中")
        rule.onNodeWithText("シミュレーター接続待機中").assertHasNoClickAction()
        // Desktop ではサーバーIP設定への導線がないため、バナー表示のみ確認する。
    }

    @Test
    fun `GT7選択時に接続状況バナーをタップして戻る`() {
        setContent()

        selectSimulator("Gran Turismo 7（PS5）")
        waitUntilDisplayed("ゲーム機・SimHubへ接続するIPアドレスが未設定です")
        clickItem("ゲーム機・SimHubへ接続するIPアドレスが未設定です")
        waitUntilDisplayed("を実行しているPCのIPアドレスを入力してください。", substring = true)
        clickItem("自動")
    }

    @Test
    fun `その他タブの項目を順にタップする`() {
        setContent()

        clickItem("その他")
        clickItem("ゲーム機・SimHubへ接続するIPアドレス")
        waitUntilDisplayed("を実行しているPCのIPアドレスを入力してください。", substring = true)
        // 設定が後続のテストへ影響しないよう、2回タップして元に戻す。
        scrollToItem("シミュレーターの自動切り替え")
        toggleSwitchTwice("シミュレーターの自動切り替え")
        scrollToItem("共有メモリの読み出し間隔")
        clickItem("共有メモリの読み出し間隔")
        waitUntilDisplayed("シミュレーターの走行データを読み出す間隔です。", substring = true)
        scrollToItem("読み上げ音声")
        clickItem("読み上げ音声")
        waitUntilDisplayed("テスト音声")
        clickItem("テスト音声")
        rule
            .onNode(hasText("システム既定") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .performClick()
        rule.waitForIdle()
        scrollToItem("読み上げ速度")
        clickItem("読み上げ速度")
        waitUntilDisplayed("読み上げの速さを設定します。")
        scrollToItem("声の高さ")
        clickItem("声の高さ")
        waitUntilDisplayed("読み上げ音声の高さを設定します。")
        scrollToItem("読み上げ開始音")
        clickItem("読み上げ開始音")
        clickItem("キャンセル")
        scrollToItem("音量")
        clickItem("音量")
        waitUntilDisplayed("読み上げ音声の音量を設定します。")
        // 「テレメトリ受信中は画面をスリープさせない」は Desktop では表示されないため、AppTest では対象外。
        scrollToItem("テーマ")
        clickItem("テーマ")
        clickItem("キャンセル")
        scrollToItem("オーバーレイを表示")
        // 設定が後続のテストへ影響しないよう、2回タップして元に戻す。
        toggleSwitchTwice("オーバーレイを表示")
        scrollToItem("文字サイズ")
        clickItem("文字サイズ")
        clickItem("キャンセル")
        scrollToItem("文字色")
        clickItem("文字色")
        clickItem("キャンセル")
        scrollToItem("背景の透明度")
        clickItem("背景の透明度")
        waitUntilDisplayed("読み上げオーバーレイの背景の透明度を設定します。", substring = true)
        scrollToItem("小さい音をカット")
        clickItem("小さい音をカット")
        waitUntilDisplayed("マイクが拾った小さい音を、ウェイクワードとして認識しないようにカットします。", substring = true)
        scrollToItem("ウェイクワードホットキー")
        clickItem("ウェイクワードホットキー")
        waitUntilDisplayed("ホットキーを押すことで、ウェイクワードを話したときと同じように", substring = true)
        scrollToItem("Windowsの日本語音声を設定")
        val openSpeechSettingsCallCount = fakeSpeechSettingsSenderRepository.openWindowsSpeechSettingsCallCount
        clickItem("Windowsの日本語音声を設定")
        assertEquals(
            openSpeechSettingsCallCount + 1,
            fakeSpeechSettingsSenderRepository.openWindowsSpeechSettingsCallCount,
        )
        scrollToItem("PC起動時に自動起動")
        toggleSwitchTwice("PC起動時に自動起動")
        scrollToItem("ログを表示")
        clickItem("ログを表示")
        waitUntilDisplayed("ログはまだありません", substring = true)
        scrollToItem("自動タブの設定を初期化")
        clickItem("自動タブの設定を初期化")
        clickItem("キャンセル")
        scrollToItem("手動タブの設定を初期化")
        clickItem("手動タブの設定を初期化")
        clickItem("キャンセル")
        scrollToItem("ログをすべて削除")
        clickItem("ログをすべて削除")
        clickItem("キャンセル")
        scrollToItem("設定方法・ヘルプ")
        clickItem("設定方法・ヘルプ")
        waitUntilDisplayed("GT7 (PS5) 接続設定")
        scrollToItem("フィードバックを送信")
        clickItem("フィードバックを送信")
        waitUntilDisplayed("不具合、改善要望、質問などを送信できます。", substring = true)
        scrollToItem("開発を支援")
        clickItem("開発を支援")
        waitUntilDisplayed("KoDriver の開発を支援する")
        scrollToItem("ライセンス")
        clickItem("ライセンス")
        // 見出しは一覧の項目名と同じため、読み込まれたライブラリのライセンス名で確認する。
        waitUntilDisplayed("Apache", substring = true)
    }

    @Test
    fun `LMU選択時にアプリバージョンを5回連続タップするとLMUのデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("Le Mans Ultimate（Windows版）", "ゲームフェーズ（LMU (Win)のみ）")
    }

    @Test
    fun `ACE選択時にアプリバージョンを5回連続タップするとACEのデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("Assetto Corsa EVO（Windows版）", "車両位置")
    }

    @Test
    fun `ACR選択時にアプリバージョンを5回連続タップするとACRのデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("Assetto Corsa Rally（Windows版）", "タイヤ空気圧")
    }

    @Test
    fun `iRacing選択時にアプリバージョンを5回連続タップするとiRacingのデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("iRacing", "コース上の状態")
    }

    @Test
    fun `GT7選択時にアプリバージョンを5回連続タップするとGT7のデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("Gran Turismo 7（PS5）", "車両クラス")
    }

    @Test
    fun `TTS案内バナーをタップするとWindowsの音声設定を開く`() {
        setContent()
        val before = fakeSpeechSettingsSenderRepository.openWindowsSpeechSettingsCallCount

        clickItem("Windowsで日本語音声を利用できません")
        clickItem("Windowsの設定を開く")

        assertEquals(before + 1, fakeSpeechSettingsSenderRepository.openWindowsSpeechSettingsCallCount)
    }

    @Test
    fun `LMUの手動タブにセットがない場合は空状態を表示する`() {
        assertManualReadoutEmptyState("Le Mans Ultimate（Windows版）", "LMU (Win)")
    }

    @Test
    fun `GT7の手動タブにセットがない場合は空状態を表示する`() {
        assertManualReadoutEmptyState("Gran Turismo 7（PS5）", "GT7")
    }

    @Test
    fun `ACEの手動タブにセットがない場合は空状態を表示する`() {
        assertManualReadoutEmptyState("Assetto Corsa EVO（Windows版）", "ACE (Win)")
    }

    @Test
    fun `ACRの手動タブにセットがない場合は空状態を表示する`() {
        assertManualReadoutEmptyState("Assetto Corsa Rally（Windows版）", "ACR (Win)")
    }

    @Test
    fun `iRacingの手動タブにセットがない場合は空状態を表示する`() {
        assertManualReadoutEmptyState("iRacing", "iRacing")
    }

    @Test
    fun `LMUの手動タブでセットを追加するとセットが一覧に表示される`() {
        assertManualReadoutAddSet("Le Mans Ultimate（Windows版）", "LMU (Win)", "燃料残量")
    }

    @Test
    fun `GT7の手動タブでセットを追加するとセットが一覧に表示される`() {
        assertManualReadoutAddSet("Gran Turismo 7（PS5）", "GT7", "燃料残量")
    }

    @Test
    fun `ACEの手動タブでセットを追加するとセットが一覧に表示される`() {
        assertManualReadoutAddSet("Assetto Corsa EVO（Windows版）", "ACE (Win)", "燃料残量")
    }

    @Test
    fun `ACRの手動タブでセットを追加するとセットが一覧に表示される`() {
        assertManualReadoutAddSet("Assetto Corsa Rally（Windows版）", "ACR (Win)", "ブレーキ温度")
    }

    @Test
    fun `iRacingの手動タブでセットを追加するとセットが一覧に表示される`() {
        assertManualReadoutAddSet("iRacing", "iRacing", "燃料残量")
    }

    @Test
    fun `LMU選択時に音声タブを開くと呼びかけの案内を表示する`() {
        assertSpeechRecognitionGuide("Le Mans Ultimate（Windows版）", "バーチャルエネルギー残量")
    }

    @Test
    fun `GT7選択時に音声タブを開くと呼びかけの案内を表示する`() {
        assertSpeechRecognitionGuide("Gran Turismo 7（PS5）", "タイヤの温度", absentTexts = listOf("タイヤ熱", "バーチャルエネルギー残量"))
    }

    @Test
    fun `ACE選択時に音声タブを開くと呼びかけの案内を表示する`() {
        assertSpeechRecognitionGuide("Assetto Corsa EVO（Windows版）", "タイヤ熱")
    }

    @Test
    fun `ACR選択時に音声タブを開くと呼びかけの案内を表示する`() {
        assertSpeechRecognitionGuide("Assetto Corsa Rally（Windows版）", "タイヤ空気圧")
    }

    @Test
    fun `iRacing選択時に音声タブを開くと呼びかけの案内を表示する`() {
        assertSpeechRecognitionGuide("iRacing", "インシデントポイント")
    }

    // 呼びかけの案内は全シミュレーター共通のため、選択中のシミュレーターの項目・語句まで確認する。
    private fun assertSpeechRecognitionGuide(
        simulatorDisplayName: String,
        simulatorSpecificText: String,
        absentTexts: List<String> = emptyList(),
    ) {
        setContent()
        selectSimulator(simulatorDisplayName)
        waitUntilDisplayed("音声")
        clickItem("音声")
        waitUntilDisplayed("まずはこう呼びかけます")
        // 一覧の項目は非同期に届くため、項目が現れてスクロールできるまで再試行する。
        rule.waitUntil(timeoutMillis = 5_000L) {
            runCatching {
                rule
                    .onNodeWithTag("speech_recognition_list_pane")
                    .performScrollToNode(hasText(simulatorSpecificText, substring = true))
            }.isSuccess
        }
        waitUntilDisplayed(simulatorSpecificText, substring = true)
        // 遅延リストの未表示の項目も確認できるよう、一覧全体をスクロールして探して見つからないことを確認する。
        absentTexts.forEach { absentText ->
            assertFailsWith<AssertionError> {
                rule
                    .onNodeWithTag("speech_recognition_list_pane")
                    .performScrollToNode(hasText(absentText, substring = true))
            }
        }
    }

    private fun assertManualReadoutAddSet(
        simulatorDisplayName: String,
        simulatorShortName: String,
        itemName: String,
    ) {
        setContent()
        selectSimulator(simulatorDisplayName)
        clickItem("手動")
        waitUntilDisplayed("${simulatorShortName}の手動読み上げセットはまだありません")
        // 設定はテスト間で共有されるため、途中で失敗しても追加したセットが残らないよう finally で削除する
        try {
            // 追加ボタンはアイコンとテキストが結合されるため、結合前のノードを押す
            rule.onNodeWithText("セットを追加", useUnmergedTree = true).performClick()
            rule.waitForIdle()
            waitUntilDisplayed("${simulatorShortName}セット1")
            waitUntilNotDisplayed("${simulatorShortName}の手動読み上げセットはまだありません")
            // セットを開いて項目を追加すると、追加した項目が詳細に表示される
            clickItem("${simulatorShortName}セット1")
            clickItem("＋ 項目を追加")
            clickItem(itemName)
            rule.waitUntil(timeoutMillis = 5_000L) {
                rule.onAllNodes(hasContentDescription("${itemName}を削除")).fetchSemanticsNodes().isNotEmpty()
            }
        } finally {
            deleteManualReadoutSetIfPresent("${simulatorShortName}セット1")
        }
        waitUntilDisplayed("${simulatorShortName}の手動読み上げセットはまだありません")
    }

    private fun deleteManualReadoutSetIfPresent(setTitle: String) {
        if (rule.onAllNodes(hasText(setTitle)).fetchSemanticsNodes().isEmpty()) return
        rule.onAllNodes(hasText(setTitle)).onFirst().performTouchInput { longClick() }
        rule.waitForIdle()
        clickItem("削除")
        clickItem("削除")
    }

    private fun assertManualReadoutEmptyState(
        simulatorDisplayName: String,
        simulatorShortName: String,
    ) {
        setContent()
        selectSimulator(simulatorDisplayName)
        clickItem("手動")
        waitUntilDisplayed("${simulatorShortName}の手動読み上げセットはまだありません")
        waitUntilDisplayed("手動読み上げについて")
    }

    @Test
    fun `NarratorOverlayScreenに最新の読み上げ内容が表示される`() {
        fakeTelemetryLogRepository.emit(
            listOf(
                telemetryLog(
                    id = 1,
                    createdAt = 100,
                    readoutItemKey = requireNotNull(ReadoutItemKey.fromValue("lmu_windows_auto_sector_yellow_flag")),
                    telemetryJson = """{"flag":"yellow"}""",
                ),
            ),
        )

        rule.setContent {
            Box(modifier = Modifier.requiredSize(400.dp, 120.dp)) {
                NarratorOverlayScreen()
            }
        }

        waitUntilDisplayed("イエローフラッグ")
    }

    private fun assertDebugStateScreen(
        simulatorName: String,
        simulatorSpecificText: String,
    ) {
        setContent()
        selectSimulator(simulatorName)
        clickItem("その他")
        scrollToItem("Windows版KoDriverバージョン")
        repeat(5) { clickItem("Windows版KoDriverバージョン") }
        waitUntilDisplayed("デバッグ状態")

        rule.onNodeWithTag("debug_state_grid").performScrollToNode(hasText("選択中のシミュレーター"))
        waitUntilDisplayed(simulatorName)
        // カード見出しにはLMUと共通のものがあるため、各Paneが固定表示するシミュレーター名で区別する。
        listOf(
            "Le Mans Ultimate（Windows版）",
            "Assetto Corsa EVO（Windows版）",
            "Assetto Corsa Rally（Windows版）",
            "Gran Turismo 7（PS5）",
            "iRacing",
        ).filter { it != simulatorName }
            .forEach { waitUntilNotDisplayed(it) }

        rule.onNodeWithTag("debug_state_grid").performScrollToNode(hasText(simulatorSpecificText))
        waitUntilDisplayed(simulatorSpecificText)
    }

    private fun selectSimulator(simulatorName: String) {
        rule.onNodeWithTag("primarySimulatorNavItem").performClick()
        rule.waitForIdle()
        clickLastSimulatorCard(simulatorName)
    }

    private fun setContent() {
        rule.setContent {
            Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                AppScreen()
            }
        }
        waitUntilDisplayed("Windowsで日本語音声を利用できません")
    }

    private fun waitUntilDisplayed(
        text: String,
        substring: Boolean = false,
    ) {
        rule.waitUntil(timeoutMillis = 5_000L) {
            rule.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitUntilNotDisplayed(text: String) {
        rule.waitUntil(timeoutMillis = 5_000L) {
            rule.onAllNodes(hasText(text)).fetchSemanticsNodes().isEmpty()
        }
    }

    // 保存は非同期なので、反映を待たずに次をタップすると同じ値を保存して元に戻らない。
    private fun toggleSwitchTwice(text: String) {
        val switchOn = isToggleable() and isOn() and hasAnyAncestor(hasText(text))

        fun isSwitchOn() = rule.onAllNodes(switchOn).fetchSemanticsNodes().isNotEmpty()
        val initial = isSwitchOn()
        clickItem(text)
        rule.waitUntil(timeoutMillis = 5_000L) { isSwitchOn() != initial }
        clickItem(text)
        rule.waitUntil(timeoutMillis = 5_000L) { isSwitchOn() == initial }
    }

    private fun clickItem(text: String) {
        rule.onNodeWithText(text).performClick()
        rule.waitForIdle()
    }

    private fun clickItemAndVerifyDescription(
        itemText: String,
        descriptionText: String,
    ) {
        clickItem(itemText)
        waitUntilDisplayed(descriptionText)
    }

    private fun scrollToItem(text: String) {
        rule.onAllNodes(hasScrollAction())[0].performScrollToNode(hasText(text))
        rule.waitForIdle()
    }

    private fun clickReadoutPriorityHelp() {
        rule.onNode(hasContentDescription(READOUT_PRIORITY_HELP_DESCRIPTION)).performClick()
        rule.waitForIdle()
        // 閉じた確認が空振りで通らないよう、先にヘルプが開いたことを確認する。
        waitUntilDisplayed(READOUT_PRIORITY_HELP_DESCRIPTION)
        rule.onAllNodes(isRoot())[0].performTouchInput { click(Offset(10f, 10f)) }
        rule.waitForIdle()
        // 外側タップでヘルプが閉じたことを確認する。閉じていないと後続の操作が誤ってパスする恐れがある。
        waitUntilNotDisplayed(READOUT_PRIORITY_HELP_DESCRIPTION)
    }

    // GT7のカードは表示名の文字列ではなくロゴ画像で表示するため、contentDescriptionでも探す。
    private fun clickLastSimulatorCard(simulatorName: String) {
        val matcher = hasText(simulatorName) or hasContentDescription(simulatorName)
        val nodeIndex = rule.onAllNodes(matcher).fetchSemanticsNodes().lastIndex
        val node = rule.onAllNodes(matcher)[nodeIndex]
        node.performScrollTo()
        rule.waitForIdle()
        node.performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("simulatorSelectionConfirm").performClick()
        rule.waitForIdle()
    }
}

private fun telemetryLog(
    id: Long,
    createdAt: Long,
    readoutItemKey: ReadoutItemKey,
    telemetryJson: String,
) = TelemetryLog(
    id = id,
    createdAt = createdAt,
    simulator = Simulator.LmuWindows,
    readoutItemKey = readoutItemKey,
    narratedText = "イエローフラッグ",
    narrationOutcome = NarrationOutcome.INTERRUPTED,
    narrationSource = NarrationSource.AUTO,
    telemetryJson = telemetryJson,
)
