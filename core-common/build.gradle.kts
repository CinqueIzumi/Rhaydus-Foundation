plugins {
    id("rhaydus.kmp.library")
}

kotlin {
    androidLibrary {
        namespace = "nl.rhaydus.common"
    }

    sourceSets {
        commonMain.dependencies {
            // coroutines-core + koin-core come from the rhaydus.kmp.library convention.
            api(libs.kotlinx.datetime)
            // AppLog.install takes Kermit LogWriters, so Kermit is part of the public surface.
            api(libs.kermit)
        }
    }
}
