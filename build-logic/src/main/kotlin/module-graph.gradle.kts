import org.gradle.api.artifacts.ProjectDependency

// ルートプロジェクトに適用し、モジュール依存図の生成タスクを登録する
tasks.register<GenerateModuleGraphImagesTask>("generateModuleGraphImages") {
    group = "documentation"
    description = "Generates SVG module dependency graphs and updates each module's README.md"

    rootDirectory.set(layout.projectDirectory)
    moduleDirectories.set(provider { subprojects.associate { it.path to it.projectDir.absolutePath } })
    // Gradle プロジェクト構造から直接依存を収集（KMP sourceSets の依存も正しく検出）。
    // provider にして、全プロジェクトの設定が終わってから集める
    edges.set(
        provider {
            subprojects
                .flatMap { project ->
                    project.configurations.flatMap { configuration ->
                        configuration.dependencies
                            .filterIsInstance<ProjectDependency>()
                            .map { project.path to it.path }
                    }
                }.filter { (from, to) -> from != to }
                .distinct()
        },
    )
}
