plugins {
    `kotlin-dsl`
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    compileOnly(libs.kotlin.gradlePlugin)
    implementation(libs.detekt.gradlePlugin)
    testImplementation(libs.kotlin.test)
}

tasks.test {
    useJUnitPlatform()
}
