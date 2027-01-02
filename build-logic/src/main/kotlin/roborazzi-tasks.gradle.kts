// unit-test と screenshot verify の二重実行を避けるための除外プロパティ
val excludeScreenshotTests = providers.gradleProperty("excludeScreenshotTests").orNull == "true"

// record / verify の判定は、実行が決まったタスクをもとに行う
gradle.taskGraph.whenReady {
    val scheduledTaskNames = allTasks.mapTo(mutableSetOf()) { it.name }
    allTasks
        .filterIsInstance<Test>()
        .filter { it.project == project }
        .forEach { it.configureRoborazzi(scheduledTaskNames, excludeScreenshotTests) }
}

tasks.register("recordRoborazziJvmTest") {
    group = "roborazzi"
    description = "スクリーンショットのゴールデン画像を更新する"
    dependsOn("jvmTest")
}

tasks.register("verifyRoborazziJvmTest") {
    group = "roborazzi"
    description = "スクリーンショットをゴールデン画像と比較する"
    dependsOn("jvmTest")
}

tasks.register("recordRoborazziAndroidHostTest") {
    group = "roborazzi"
    description = "Android スクリーンショットのゴールデン画像を更新する"
    dependsOn("testAndroidHostTest")
}

tasks.register("verifyRoborazziAndroidHostTest") {
    group = "roborazzi"
    description = "Android スクリーンショットをゴールデン画像と比較する"
    dependsOn("testAndroidHostTest")
}
