import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.uyil.thirukkural.texts.GenerateTexts
import org.uyil.thirukkural.texts.GenerateTranslations

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    id("strict-kotlin")
}

val generateTexts = tasks.register<GenerateTexts>("generateTexts") {
    texts.from(fileTree("src/commonMain/texts"))
    output = layout.buildDirectory.dir("generated/texts")
}

val generateTranslations = tasks.register<GenerateTranslations>("generateTranslations") {
    translations.from(fileTree("src/commonMain/i18n"))
    output = layout.buildDirectory.dir("generated/i18n")
}

kotlin {
    explicitApi()
    compilerOptions {
        optIn.add("kotlin.js.ExperimentalJsExport")
    }
    iosArm64()
    iosSimulatorArm64()
    jvm()
    js {
        outputModuleName = "sharedLogic"
        browser()
        binaries.library()
        generateTypeScriptDefinitions()
        compilerOptions {
            target = "es2015"
        }
    }
    android {
        namespace = "org.uyil.thirukkural.sharedLogic"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }
    sourceSets {
        commonMain {
            generatedKotlin.srcDir(generateTexts)
            generatedKotlin.srcDir(generateTranslations)
        }
        commonMain.dependencies {
            // put your Multiplatform dependencies here
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jsMain.dependencies {
            implementation(libs.wrappers.browser)
        }
    }
}
