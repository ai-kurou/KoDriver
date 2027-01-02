import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.testing.Test

/**
 * 実行が決まったタスク名をもとに、Test タスクを Roborazzi の record / verify 向けに設定する。
 * 入力されたタスク名の文字列は省略記法（`verifyRoborazziJvmT` など）になり得るため使わない。
 */
internal fun Test.configureRoborazzi(
    scheduledTaskNames: Set<String>,
    excludeScreenshotTests: Boolean,
) {
    val isAndroidHostTest = name.contains("AndroidHostTest", ignoreCase = true)
    val platformTask = if (isAndroidHostTest) "AndroidHostTest" else "JvmTest"
    // verify / record ではスクリーンショットテストだけを実行する。通常のユニットテストは unit-test ジョブで実行済みのため、二重実行を避ける
    val isScreenshotOnlyRun =
        listOf("JvmTest", "AndroidHostTest").any {
            "recordRoborazzi$it" in scheduledTaskNames || "verifyRoborazzi$it" in scheduledTaskNames
        }
    if (isScreenshotOnlyRun) {
        filter.includeTestsMatching("*ScreenshotTest")
        // スクリーンショットテストを持たないテストタスクは0件になるが、失敗扱いにしない
        filter.isFailOnNoMatchingTests = false
    } else if (excludeScreenshotTests) {
        filter.excludeTestsMatching("*ScreenshotTest")
        // スクリーンショットテストしかないテストタスクは除外後に0件になるが、失敗扱いにしない
        filter.isFailOnNoMatchingTests = false
    }

    val snapshotDir = "${project.projectDir}/src/${if (isAndroidHostTest) "androidHostTest" else "jvmTest"}/snapshots"
    systemProperty("skiko.renderApi", "SOFTWARE_FAST")
    systemProperty("roborazzi.output.dir", snapshotDir)

    if ("recordRoborazzi$platformTask" in scheduledTaskNames) {
        systemProperty("roborazzi.test.record", "true")
        // 正解画像を必ず書き直すため、UP-TO-DATE とビルドキャッシュの両方を無効にする
        outputs.upToDateWhen { false }
        outputs.doNotCacheIf("Roborazzi の record は必ずテストを実行する") { true }
    }
    if ("verifyRoborazzi$platformTask" in scheduledTaskNames) {
        systemProperty("roborazzi.test.verify", "true")
        // 正解画像だけが変わった場合にも比較し直す
        inputs
            .files(project.fileTree(snapshotDir))
            .withPropertyName("roborazziSnapshots")
            .withPathSensitivity(PathSensitivity.RELATIVE)
    }
}
