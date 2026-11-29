plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

sourceSets {
    main {
        kotlin.srcDir("src")
        resources.srcDirs("resources", "resources-en")
    }
}

kotlin {
    jvmToolchain(libs.versions.jvmTarget.get().toInt())
}

// lets-plot-export-shadowed 4.7.3-31 and later contain two identical META-INF/LICENSE entries.
// verifyPluginStructure rejects jars with duplicate entries, so the jar is repackaged with the
// duplicate dropped and that copy is bundled instead. Remove this once an upstream build is clean.
val letsPlotExportShadowed: Configuration = configurations.create("letsPlotExportShadowed") {
    isTransitive = false
}

val dedupedLetsPlotExportShadowed = tasks.register<Jar>("dedupedLetsPlotExportShadowed") {
    description = "Repackages lets-plot-export-shadowed without duplicate zip entries."
    from(zipTree(letsPlotExportShadowed.elements.map { it.single().asFile }))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    archiveFileName = libs.versions.letsPlotExportShadowed.map { "lets-plot-export-shadowed-$it.jar" }
    destinationDirectory = layout.buildDirectory.dir("deduped-libs")
}

dependencies {
    intellijPlatform {
        // jupyter/core, jupyter/psi, jupyter/execution
        plugin(libs.plugins.nonBundledIntellij.jupyter.map { it.toString() })
        plugin(libs.plugins.nonBundledIntellij.notebooksCore.map { it.toString() })
        // intellij.charts.shared module (moved into the bundled Charts plugin in 2026.3)
        bundledPlugin("com.intellij.platform.charts")
    }

    implementation(projects.core)

    // Bundled third-party libs (shipped with the plugin)
    letsPlotExportShadowed(libs.lets.plot.export.shadowed)
    implementation(files(dedupedLetsPlotExportShadowed))
    implementation(libs.lets.plot.kotlin.json) {
        exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-serialization-json")
        exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
    }

    compileOnly(libs.kotlinx.serialization.core)
    compileOnly(libs.kotlinx.serialization.json)
    compileOnly(libs.jackson.core)
    compileOnly(libs.jackson.databind)
}
