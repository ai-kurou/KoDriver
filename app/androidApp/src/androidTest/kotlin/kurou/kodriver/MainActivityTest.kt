package kurou.kodriver

import android.os.Build
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import kurou.kodriver.domain.model.TextToSpeechUnavailableReason
import kurou.kodriver.feature.otherlist.fakeOtherListModule
import kurou.kodriver.feature.otherlist.fakeTextToSpeechRepository
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.loadKoinModules

private data class BannerTapCase(
    val name: String,
    val simulatorName: String,
    val bannerText: String,
    val detailText: String,
)

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun setUp() {
        loadFakeOtherListModuleIfNeeded()
        fakeTextToSpeechRepository.unavailableReason = TextToSpeechUnavailableReason.WindowsSpeechUnavailable
    }

    @After
    fun tearDown() {
        scenario?.close()
    }

    @Test
    fun `LMU選択時に読み上げ項目を順にタップする`() {
        launchActivity()
        selectSimulator("Le Mans Ultimate（Windows版）")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("フラッグ")
        clickItemAndVerifyDescription(
            "フラッグ",
            "ブルーフラッグ・イエローフラッグ・レッドフラッグ・フルコースイエローなどのフラッグ状況を音声でお知らせします。",
        )
        clickItemAndVerifyDescription(
            "タイヤ温度",
            "タイヤの温度状況を音声でお知らせします。判定にはカーカス温度を使用するため、ゲーム上に表示されるタイヤ温度とは若干の温度差が生じる場合があります。",
        )
        clickItemAndVerifyDescription(
            "ブレーキ温度",
            "ブレーキ温度が過熱した際に音声でお知らせします。" +
                "一度警告を読み上げた後は、4輪すべてが閾値より約100℃低い温度まで下がるまで再度読み上げません。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "ブレーキ摩耗",
            "ブレーキの残量が設定した閾値以下になった際に音声でお知らせします。" +
                "一度警告を読み上げた後は、ブレーキを交換して全輪の残量が閾値を超えるまで再度読み上げません。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription("車両接近", "周囲の車両が接近した際に音声でお知らせします。")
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
        clickItemAndVerifyDescription(
            "バーチャルエネルギー残量",
            "バーチャルエネルギー残量が設定した閾値以下になった場合に音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "燃料残量",
            "燃料残量が設定した閾値以下になった場合に音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "タイヤ摩耗",
            "タイヤの残り（残存率）が設定した閾値以下になった場合に音声でお知らせします。いずれかのタイヤが条件を満たすと読み上げ、全タイヤが閾値を上回るまでは再度読み上げません。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "車両故障",
            "車両の故障状況を音声でお知らせします。\n読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "自己ベストラップ",
            "自己ベストラップを更新したときに音声でお知らせします。\n読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "FFBクリッピング",
            "FFB（フォースフィードバック）クリッピングは、ステアリングに伝える力の出力が上限に達して頭打ちになった状態です。" +
                "出力が上限を超えた分は切り捨てられるため、力の強弱の差が潰れ、路面やタイヤの情報が手に伝わりにくくなります。",
        )
    }

    @Test
    fun `GT7選択時に読み上げ項目を順にタップする`() {
        launchActivity()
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
        launchActivity()
        selectSimulator("Assetto Corsa EVO（Windows版）")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("フラッグ")
        clickItemAndVerifyDescription(
            "フラッグ",
            "ホワイトフラッグ・グリーンフラッグ・レッドフラッグ・イエローフラッグなどのフラッグ状況を音声でお知らせします。",
        )
        clickItemAndVerifyDescription("車両接近", "周囲の車両が接近した際に音声でお知らせします。")
        clickItemAndVerifyDescription(
            "燃料残り周回数",
            "ACEが算出する残燃料で走行可能な周回数をもとに判定し、設定した周回数以下になると" +
                "1周減るごとに音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "燃料残量",
            "燃料残量が設定した閾値以下になった場合に、音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
        clickItemAndVerifyDescription(
            "タイヤ温度",
            "タイヤの温度状況を音声でお知らせします。判定にはカーカス温度を使用するため、ゲーム上に表示されるタイヤ温度とは若干の温度差が生じる場合があります。",
        )
        clickItemAndVerifyDescription(
            "ブレーキ温度",
            "いずれかのブレーキが過熱閾値以上になると読み上げます。一度過熱を判定すると、" +
                "すべてのブレーキが閾値より100℃以上下がるまで再び読み上げません。",
        )
        clickItemAndVerifyDescription(
            "FFBクリッピング",
            "FFB（フォースフィードバック）クリッピングは、ステアリングに伝える力の出力が上限に達して頭打ちになった状態です。" +
                "出力が上限を超えた分は切り捨てられるため、力の強弱の差が潰れ、路面やタイヤの情報が手に伝わりにくくなります。",
        )
        clickItemAndVerifyDescription(
            "自己ベストラップ",
            "自己ベストラップを更新したときに音声でお知らせします。\n" +
                "読み上げる文言は下の欄で設定できます。",
        )
    }

    @Test
    fun `ACR選択時に読み上げ項目を順にタップする`() {
        launchActivity()
        selectSimulator("Assetto Corsa Rally（Windows版）")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("ブレーキ温度")
        clickItemAndVerifyDescription(
            "ブレーキ温度",
            "いずれかのブレーキが過熱閾値以上になると読み上げます。一度過熱を判定すると、" +
                "すべてのブレーキが閾値より100℃以上下がるまで再び読み上げません。",
        )
        clickItemAndVerifyDescription(
            "タイヤ空気圧",
            "いずれかのタイヤの空気圧が閾値に達すると読み上げます。" +
                "一度読み上げると、すべてのタイヤが閾値から5 kPa（約0.7 psi）以上戻るまで再び読み上げません。",
        )
        clickItemAndVerifyDescription(
            "残り距離",
            "ステージの残り距離が設定した距離以下になると読み上げます。" +
                "一度読み上げると、ステージをやり直すまで再び読み上げません。" +
                "ステージ長が取得できないときは読み上げません。",
        )
    }

    @Test
    fun `iRacing選択時に読み上げ項目を順にタップする`() {
        launchActivity()
        selectSimulator("iRacing")
        clickReadoutPriorityHelp()

        waitUntilDisplayed("フラッグ")
        clickItemAndVerifyDescription(
            "フラッグ",
            "チェッカー・ホワイト・グリーン・イエロー・レッド・ブルーなどのフラッグ状況を音声でお知らせします。",
        )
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
    fun `シミュレーター選択時に接続状況バナーをタップして戻る`() {
        // 1件失敗しても残りのケースを確認できるよう、失敗を集めて最後にまとめて失敗させる。
        val failures = mutableListOf<String>()
        BANNER_TAP_CASES.forEach { case ->
            try {
                // ケースごとに Activity を起動し直し、前のケースの画面状態が次のケースへ残らないようにする。
                launchActivity()
                selectSimulator(case.simulatorName)
                waitUntilDisplayed(case.bannerText)
                composeTestRule.onNodeWithText(case.bannerText).assertHasClickAction()
                clickItem(case.bannerText)
                waitUntilDisplayed(case.detailText, substring = true)
                navigateBack()
            } catch (e: Throwable) {
                failures += "ケース「${case.name}」で失敗しました: ${e.message.orEmpty()}"
            } finally {
                scenario?.close()
                scenario = null
            }
        }
        if (failures.isNotEmpty()) {
            throw AssertionError(failures.joinToString(separator = "\n"))
        }
    }

    @Test
    fun `その他タブの項目を順にタップする`() {
        launchActivity()
        clickItem("その他")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            // アプリ外（システム設定）へ遷移するため、タップによるIntent起動は feature:other-list のRobolectricテストで検証する。
            scrollToItem("ローカルネットワークへのアクセス許可")
            composeTestRule.onNodeWithText("ローカルネットワークへのアクセス許可").assertExists()
        }
        clickItemVerifyAndNavigateBack("Windows版KoDriverへ接続するIPアドレス", "が動作しているPCのIPアドレスを入力してください。")
        clickItemVerifyAndNavigateBack("ゲーム機・SimHubへ接続するIPアドレス", "を実行しているPCのIPアドレスを入力してください。")
        // 設定が後続のテストへ影響しないよう、2回タップして元に戻す。
        scrollToItem("シミュレーターの自動切り替え")
        toggleSwitchTwice("シミュレーターの自動切り替え")
        clickItemVerifyAndNavigateBack("音量", "読み上げ音声の音量を設定します。")
        clickItemVerifyAndNavigateBack("読み上げ音声", "インストールされた日本語の読み上げ音声を選択します。")
        clickScrollableItem("読み上げ速度")
        waitUntilDisplayed("読み上げの速さを設定します。")
        navigateBack()
        clickScrollableItem("声の高さ")
        waitUntilDisplayed("読み上げ音声の高さを設定します。")
        navigateBack()
        clickScrollableItem("音声の用途")
        waitUntilDisplayed("読み上げ音声を、メディアや通話などどの用途の音声として扱うか設定します。右の再生ボタンで、その用途で試聴できます。")
        navigateBack()
        clickScrollableItem("読み上げ開始音")
        clickItem("キャンセル")
        clickScrollableItem("小さい音をカット")
        waitUntilDisplayed("マイクが拾った小さい音を、ウェイクワードとして認識しないようにカットします。", substring = true)
        navigateBack()
        scrollToItem("テレメトリ受信中は画面をスリープさせない")
        toggleSwitchTwice("テレメトリ受信中は画面をスリープさせない")
        clickScrollableItem("テーマ")
        clickItem("キャンセル")
        // ダイナミックカラーは Android 12（API 31）以上でのみ一覧に表示される。
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            scrollToItem("ダイナミックカラー")
            toggleSwitchTwice("ダイナミックカラー")
        }
        scrollToItem("ハプティックフィードバック")
        toggleSwitchTwice("ハプティックフィードバック")
        clickScrollableItem("ログを表示")
        waitUntilDisplayed("ログはまだありません", substring = true)
        navigateBack()
        clickScrollableItem("自動タブの設定を初期化")
        clickItem("キャンセル")
        clickScrollableItem("手動タブの設定を初期化")
        clickItem("キャンセル")
        clickScrollableItem("ログをすべて削除")
        clickItem("キャンセル")
        clickScrollableItem("設定方法・ヘルプ")
        waitUntilDisplayed("GT7 (PS5) 接続設定")
        navigateBack()
        clickItemVerifyAndNavigateBack("フィードバックを送信", "不具合、改善要望、質問などを送信できます。")
        clickScrollableItem("開発を支援")
        waitUntilDisplayed("KoDriver の開発を支援する")
        navigateBack()
        // 見出しは一覧の項目名と同じため、読み込まれたライブラリのライセンス名で確認する。
        clickItemVerifyAndNavigateBack("ライセンス", "Apache")
    }

    @Test
    fun `TTSエンジン未インストール時にインストール案内項目が表示される`() {
        fakeTextToSpeechRepository.unavailableReason = TextToSpeechUnavailableReason.EngineMissing

        launchActivity()
        clickItem("その他")

        scrollToItem("音声合成アプリをインストール")
        waitUntilDisplayed("音声合成アプリをインストール")
    }

    @Test
    fun `TTS日本語データ未インストール時に設定案内項目が表示される`() {
        fakeTextToSpeechRepository.unavailableReason = TextToSpeechUnavailableReason.LanguageDataMissing

        launchActivity()
        clickItem("その他")

        scrollToItem("音声合成の日本語データを設定")
        waitUntilDisplayed("音声合成の日本語データを設定")
    }

    @Test
    fun `LMU選択時にアプリバージョンを5回連続タップするとデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("Le Mans Ultimate（Windows版）", "ゲームフェーズ（LMU (Win)のみ）")
    }

    @Test
    fun `GT7選択時にアプリバージョンを5回連続タップするとデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("Gran Turismo 7（PS5）", "車両クラス")
    }

    @Test
    fun `ACE選択時にアプリバージョンを5回連続タップするとデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("Assetto Corsa EVO（Windows版）", "車両位置")
    }

    @Test
    fun `ACR選択時にアプリバージョンを5回連続タップするとデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("Assetto Corsa Rally（Windows版）", "タイヤ空気圧")
    }

    @Test
    fun `iRacing選択時にアプリバージョンを5回連続タップするとデバッグ状態画面へ遷移する`() {
        assertDebugStateScreen("iRacing", "コース上の状態")
    }

    @Test
    fun `iRacingの手動タブにセットがない場合は空状態を表示する`() {
        assertManualReadoutEmptyState("iRacing", "iRacing")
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
        launchActivity()
        selectSimulator(simulatorDisplayName)
        waitUntilDisplayed("音声")
        clickItem("音声")
        waitUntilDisplayed("まずはこう呼びかけます")
        // 一覧の項目は非同期に届くため、項目が現れてスクロールできるまで再試行する。
        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            runCatching {
                composeTestRule
                    .onNodeWithTag("speech_recognition_list_pane")
                    .performScrollToNode(hasText(simulatorSpecificText, substring = true))
            }.isSuccess
        }
        waitUntilDisplayed(simulatorSpecificText, substring = true)
        // 遅延リストの未表示の項目も確認できるよう、一覧全体をスクロールして探して見つからないことを確認する。
        absentTexts.forEach { absentText ->
            assertThrows(AssertionError::class.java) {
                composeTestRule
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
        launchActivity()
        selectSimulator(simulatorDisplayName)
        waitUntilDisplayed("手動")
        clickItem("手動")
        waitUntilDisplayed("${simulatorShortName}の手動読み上げセットはまだありません")
        // 設定はテスト間で共有されるため、途中で失敗しても追加したセットが残らないよう finally で削除する
        try {
            // 追加ボタンはアイコンとテキストが結合されるため、結合前のノードを押す
            composeTestRule.onNodeWithText("セットを追加", useUnmergedTree = true).performClick()
            composeTestRule.waitForIdle()
            waitUntilDisplayed("${simulatorShortName}セット1")
            waitUntilNotDisplayed("${simulatorShortName}の手動読み上げセットはまだありません")
            // セットを開いて項目を追加すると、追加した項目が詳細に表示される
            clickItem("${simulatorShortName}セット1")
            clickItem("＋ 項目を追加")
            clickItem(itemName)
            composeTestRule.waitUntil(timeoutMillis = 5_000L) {
                composeTestRule.onAllNodes(hasContentDescription("${itemName}を削除")).fetchSemanticsNodes().isNotEmpty()
            }
            // 幅の狭い画面では詳細を開くと一覧が隠れるため、削除する前に一覧へ戻す
            if (composeTestRule.onAllNodes(hasContentDescription("戻る")).fetchSemanticsNodes().isNotEmpty()) {
                navigateBack()
            }
        } finally {
            deleteManualReadoutSetIfPresent("${simulatorShortName}セット1")
        }
        waitUntilDisplayed("${simulatorShortName}の手動読み上げセットはまだありません")
    }

    private fun deleteManualReadoutSetIfPresent(setTitle: String) {
        if (composeTestRule.onAllNodes(hasText(setTitle)).fetchSemanticsNodes().isEmpty()) return
        composeTestRule.onAllNodes(hasText(setTitle)).onFirst().performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        clickItem("削除")
        clickItem("削除")
    }

    private fun assertManualReadoutEmptyState(
        simulatorDisplayName: String,
        simulatorShortName: String,
    ) {
        launchActivity()
        selectSimulator(simulatorDisplayName)
        waitUntilDisplayed("手動")
        clickItem("手動")
        waitUntilDisplayed("${simulatorShortName}の手動読み上げセットはまだありません")
        waitUntilDisplayed("手動読み上げについて")
    }

    private fun assertDebugStateScreen(
        simulatorName: String,
        simulatorSpecificText: String,
    ) {
        launchActivity()
        selectSimulator(simulatorName)
        clickItem("その他")
        scrollToItem("Android版KoDriverバージョン")
        repeat(5) { clickItem("Android版KoDriverバージョン") }
        waitUntilDisplayed("デバッグ状態")
        // 各Paneに固定されたシミュレーター名をグリッド内で探し、ナビ項目だけで成功するのを防ぐ。
        // 背面の「その他」一覧もスクロール可能なため、グリッドをタグで特定してスクロールする。
        composeTestRule
            .onNodeWithTag("debug_state_grid")
            .performScrollToNode(hasText(simulatorName))
        composeTestRule.waitForIdle()
        waitUntilDisplayed(simulatorName)
        listOf(
            "Le Mans Ultimate（Windows版）",
            "Gran Turismo 7（PS5）",
            "Assetto Corsa EVO（Windows版）",
            "Assetto Corsa Rally（Windows版）",
            "iRacing",
        ).filter { it != simulatorName }.forEach { waitUntilNotDisplayed(it) }
        composeTestRule
            .onNodeWithTag("debug_state_grid")
            .performScrollToNode(hasText(simulatorSpecificText))
        composeTestRule.waitForIdle()
        waitUntilDisplayed(simulatorSpecificText)
        navigateBack()
    }

    private fun launchActivity() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        composeTestRule.waitForIdle()
        val title =
            when (fakeTextToSpeechRepository.unavailableReason) {
                TextToSpeechUnavailableReason.EngineMissing -> "音声読み上げを利用できません"
                TextToSpeechUnavailableReason.LanguageDataMissing -> "日本語の音声データがありません"
                TextToSpeechUnavailableReason.WindowsSpeechUnavailable -> "Windowsで日本語音声を利用できません"
            }
        waitUntilDisplayed(title)
    }

    private fun selectSimulator(simulatorName: String) {
        composeTestRule.onNodeWithTag("primarySimulatorNavItem").performClick()
        composeTestRule.waitForIdle()
        clickLastSimulatorCard(simulatorName)
    }

    private fun waitUntilDisplayed(
        text: String,
        substring: Boolean = false,
    ) {
        // CI実機エミュレーターではボトムシートの閉じるアニメーション等が遅く、
        // 5秒では不足してタイムアウトすることがあるため、実機テストのみ余裕を持たせる。
        composeTestRule.waitUntil(timeoutMillis = 8_000L) {
            composeTestRule.onAllNodes(hasText(text, substring = substring)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitUntilNotDisplayed(text: String) {
        composeTestRule.waitUntil(timeoutMillis = 8_000L) {
            composeTestRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isEmpty()
        }
    }

    // 一覧の項目名ではなく、詳細画面にしかない文言で画面が開いたことを確認する。
    private fun clickItemVerifyAndNavigateBack(
        itemText: String,
        detailText: String,
    ) {
        scrollToItem(itemText)
        clickItem(itemText)
        waitUntilDisplayed(detailText, substring = true)
        navigateBack()
    }

    private fun clickItemAndVerifyDescription(
        itemText: String,
        descriptionText: String,
    ) {
        scrollToItem(itemText)
        clickReadoutItem(itemText)
        waitUntilDisplayed(descriptionText)
        navigateBack()
    }

    private fun clickScrollableItem(text: String) {
        scrollToItem(text)
        clickItem(text)
    }

    private fun scrollToItem(text: String) {
        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
        composeTestRule.waitForIdle()
    }

    private fun navigateBack() {
        if (composeTestRule.onAllNodes(hasContentDescription("戻る")).fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNode(hasContentDescription("戻る")).performClick()
        } else {
            scenario?.onActivity { activity ->
                activity.onBackPressedDispatcher.onBackPressed()
            }
        }
        composeTestRule.waitForIdle()
    }

    // 保存は非同期なので、反映を待たずに次をタップすると同じ値を保存して元に戻らない。
    private fun toggleSwitchTwice(text: String) {
        val switchOn = isToggleable() and isOn() and hasAnyAncestor(hasText(text))

        fun isSwitchOn() = composeTestRule.onAllNodes(switchOn).fetchSemanticsNodes().isNotEmpty()
        val initial = isSwitchOn()
        clickItem(text)
        composeTestRule.waitUntil(timeoutMillis = 8_000L) { isSwitchOn() != initial }
        clickItem(text)
        composeTestRule.waitUntil(timeoutMillis = 8_000L) { isSwitchOn() == initial }
    }

    private fun clickItem(text: String) {
        composeTestRule.onNodeWithText(text).performClick()
        composeTestRule.waitForIdle()
    }

    private fun clickReadoutItem(text: String) {
        // スクロール直後の項目は一覧上部の「先頭へ戻る」ボタンの下に重なることがあり、
        // 座標でタップするとボタンに奪われるため、セマンティクスの OnClick で実行する。
        composeTestRule
            .onNode(hasContentDescription(text))
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
    }

    // GT7のカードは表示名の文字列ではなくロゴ画像で表示するため、contentDescriptionでも探す。
    private fun clickLastSimulatorCard(simulatorName: String) {
        val matcher = hasText(simulatorName) or hasContentDescription(simulatorName)
        // 末尾のカードは画面外では Compose されないため、先にグリッドをスクロールして生成させる。
        composeTestRule.onNodeWithTag("simulatorSelectionGrid").performScrollToNode(matcher)
        composeTestRule.waitForIdle()
        val nodeIndex = composeTestRule.onAllNodes(matcher).fetchSemanticsNodes().lastIndex
        val node = composeTestRule.onAllNodes(matcher)[nodeIndex]
        node.performScrollTo()
        composeTestRule.waitForIdle()
        node.performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("simulatorSelectionConfirm").performClick()
        composeTestRule.waitForIdle()
    }

    private fun clickContentDescription(contentDescription: String) {
        composeTestRule.onNode(hasContentDescription(contentDescription)).performClick()
        composeTestRule.waitForIdle()
    }

    private fun dismissBottomSheet() {
        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            composeTestRule
                .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule
            .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss))[0]
            .performSemanticsAction(SemanticsActions.Dismiss)
        composeTestRule.waitForIdle()
    }

    private fun clickReadoutPriorityHelp() {
        clickContentDescription(READOUT_PRIORITY_HELP_DESCRIPTION)
        // 実機では外側タップでボトムシートが閉じないことがあるため、dismissアクションを直接実行する。
        dismissBottomSheet()
        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            composeTestRule.onAllNodes(hasText(READOUT_PRIORITY_HELP_DESCRIPTION)).fetchSemanticsNodes().isEmpty()
        }
    }

    private companion object {
        const val READOUT_PRIORITY_HELP_DESCRIPTION =
            "一覧の上にある項目ほど優先度が高くなります。キューがOFFの項目は、読み上げ中の項目より優先度が高ければ割り込み、同じか低ければ読み上げを省略します。読み上げ中の項目がなければ、そのまま読み上げます。手動・音声の読み上げ中は、キューがOFFの項目は読み上げを省略します。"
        val BANNER_TAP_CASES =
            listOf(
                BannerTapCase(
                    name = "LMU",
                    simulatorName = "Le Mans Ultimate（Windows版）",
                    bannerText = "Windows版KoDriverへ接続するIPアドレスが未設定です",
                    detailText = "が動作しているPCのIPアドレスを入力してください。",
                ),
                BannerTapCase(
                    name = "ACE",
                    simulatorName = "Assetto Corsa EVO（Windows版）",
                    bannerText = "Windows版KoDriverへ接続するIPアドレスが未設定です",
                    detailText = "が動作しているPCのIPアドレスを入力してください。",
                ),
                BannerTapCase(
                    name = "ACR",
                    simulatorName = "Assetto Corsa Rally（Windows版）",
                    bannerText = "Windows版KoDriverへ接続するIPアドレスが未設定です",
                    detailText = "が動作しているPCのIPアドレスを入力してください。",
                ),
                BannerTapCase(
                    name = "iRacing",
                    simulatorName = "iRacing",
                    bannerText = "Windows版KoDriverへ接続するIPアドレスが未設定です",
                    detailText = "が動作しているPCのIPアドレスを入力してください。",
                ),
                BannerTapCase(
                    name = "GT7",
                    simulatorName = "Gran Turismo 7（PS5）",
                    bannerText = "ゲーム機・SimHubへ接続するIPアドレスが未設定です",
                    detailText = "を実行しているPCのIPアドレスを入力してください。",
                ),
            )
        var isFakeOtherListModuleLoaded = false

        fun loadFakeOtherListModuleIfNeeded() {
            if (!isFakeOtherListModuleLoaded) {
                loadKoinModules(fakeOtherListModule)
                isFakeOtherListModuleLoaded = true
            }
        }
    }
}
