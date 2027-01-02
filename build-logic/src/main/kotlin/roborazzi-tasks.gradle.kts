// unit-test と screenshot verify の二重実行を避けるための除外プロパティ
val excludeScreenshotTests = providers.gradleProperty("excludeScreenshotTests").orNull == "true"

// record / verify の判定は、実行が決まったタスクをもとに行う。他のプロジェクトにモードが及ばないよう、このプロジェクトのタスクだけを見る
gradle.taskGraph.whenReady {
    val projectTasks = allTasks.filter { it.project == project }
    val scheduledTaskNames = projectTasks.mapTo(mutableSetOf()) { it.name }
    projectTasks
        .filterIsInstance<Test>()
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
