plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "br.imgpdf"
    compileSdk = 34

    defaultConfig {
        applicationId = "br.imgpdf.conversor"
        minSdk = 21
        targetSdk = 34
        // versionCode = MAIOR*10000 + MENOR*100 + CORREÇÃO (1.2.0 -> 10200)
        versionCode = 10200
        versionName = "1.2.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Assinado com a chave de debug para poder instalar direto (sideload).
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
