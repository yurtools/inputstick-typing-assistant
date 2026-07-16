plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android") apply false
}

android {
    namespace = "com.inputstick.api"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
    }

    lint {
        targetSdk = 35
    }

    sourceSets["main"].apply {
        java.setSrcDirs(listOf("../vendor/inputstick-api/InputStickAPI/src"))
        res.setSrcDirs(listOf("../vendor/inputstick-api/InputStickAPI/res"))
        manifest.srcFile("src/main/AndroidManifest.xml")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    lint {
        disable += "OldTargetApi"
    }
}
