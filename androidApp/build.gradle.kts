// Android-App: Start-Activity, Manifest, App-ID und Signatur.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Signaturschlüssel (ADR 0010): ein Schlüssel für alle Builds, auch Debug.
// Die Angaben stehen außerhalb des Repositorys in ~/.gradle/gradle.properties.
val signingKeys = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
val signing = signingKeys.associateWith { providers.gradleProperty("christa.signing.$it") }
val hasSigning = signing.values.all { it.isPresent }

android {
    namespace = "io.github.awalt1.christa"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        // App-ID ist für immer fest (ADR 0021).
        applicationId = "io.github.awalt1.christa"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    signingConfigs {
        create("christa") {
            if (hasSigning) {
                storeFile = file(signing.getValue("storeFile").get())
                storePassword = signing.getValue("storePassword").get()
                keyAlias = signing.getValue("keyAlias").get()
                keyPassword = signing.getValue("keyPassword").get()
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("christa")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("christa")
        }
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.activity.compose)
}

// Ohne den eigenen Schlüssel bricht der Android-Build ab, statt still einen anderen Schlüssel zu nehmen.
val checkSigningKey = tasks.register("checkSigningKey") {
    val present = hasSigning
    val keyFile = signing.getValue("storeFile").orNull
    doLast {
        if (!present) {
            throw GradleException(
                "Signaturschlüssel fehlt: christa.signing.storeFile, storePassword, keyAlias und keyPassword " +
                    "in ~/.gradle/gradle.properties eintragen (ADR 0010).",
            )
        }
        if (!File(keyFile!!).isFile) {
            throw GradleException("Signaturschlüssel nicht gefunden: $keyFile (ADR 0010).")
        }
    }
}

tasks.named("preBuild") { dependsOn(checkSigningKey) }
