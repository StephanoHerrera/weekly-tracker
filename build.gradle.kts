plugins {
    id("com.android.application") version "8.13.1" apply false
    id("org.jetbrains.kotlin.android") version "2.2.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21" apply false
    id("org.jetbrains.kotlin.kapt") version "2.2.21" apply false
}

// OneDrive may transiently lock Android intermediates. Keep generated output outside
// the synchronized source tree so incremental builds remain reliable.
val externalBuildRoot = file("${System.getProperty("user.home")}/.codex-build/weekly-tracker")
layout.buildDirectory.set(externalBuildRoot.resolve("root"))
subprojects {
    layout.buildDirectory.set(externalBuildRoot.resolve(name))
}
