import dev.detekt.gradle.Detekt
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
    id("dev.detekt")
}

val libs: VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
val typedDetektTasks = Regex("detekt(?:Main|Test|(?:Main|Test|HostTest|DeviceTest)(?:Jvm|Android))")

dependencies {
    detektPlugins(libs.findLibrary("detekt-ktlint").get())
    detektPlugins(libs.findLibrary("compose-rules-detekt").get())
}

detekt {
    source.setFrom(
        "src",
        "build.gradle.kts",
        "settings.gradle.kts",
        "gradle/build-logic/src",
        "gradle/build-logic/build.gradle.kts",
        "gradle/build-logic/settings.gradle.kts",
    )
    config.setFrom(rootProject.layout.projectDirectory.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    allRules = true
    parallel = true
}

tasks.withType<Detekt>().configureEach {
    exclude { "/build/generated/" in it.file.invariantSeparatorsPath }
}

tasks.withType<KotlinCompilationTask<*>>().configureEach {
    compilerOptions {
        allWarningsAsErrors = true
        extraWarnings = true
        progressiveMode = true
        freeCompilerArgs.add("-Xreturn-value-checker=full")
    }
}

tasks.register("lintKotlin") {
    group = "verification"
    description = "Checks the style and quality of the Kotlin code."
    dependsOn(tasks.withType<Detekt>().matching { it.name == "detekt" || typedDetektTasks.matches(it.name) })
}

tasks.register("compileAllKotlin") {
    group = "verification"
    description = "Compiles the Kotlin code of every target, with warnings as errors."
    dependsOn(tasks.withType<KotlinCompilationTask<*>>())
}
