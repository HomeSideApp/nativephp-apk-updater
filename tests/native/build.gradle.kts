plugins {
    kotlin("jvm") version "2.1.20"
}

/**
 * JVM module for the plugin's pure logic.
 *
 * It compiles `ApkUpdaterLogic.kt` (with no Android involved) and tests it with
 * JUnit. It runs in seconds and needs neither an emulator nor Robolectric: it is
 * the safety net for id parsing, progress maths and checksum comparison.
 *
 *   ./gradlew test
 */

val stageSources = tasks.register<Sync>("stageSources") {
    from(layout.projectDirectory.dir("../../resources/android/src/com/homeside/apkupdater")) {
        include("ApkUpdaterLogic.kt")
    }
    into(layout.buildDirectory.dir("generated/logic"))
}

kotlin {
    jvmToolchain(17)
}

sourceSets["main"].kotlin.srcDir(stageSources.map { it.destinationDir })

tasks.matching { it.name.startsWith("compileKotlin") }.configureEach {
    dependsOn(stageSources)
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()

    testLogging {
        events("passed", "skipped", "failed")
    }
}
