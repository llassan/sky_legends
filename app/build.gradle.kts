import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.github.triplet.play")
}

// Load signing credentials from keystore.properties (gitignored).
// See keystore.properties.example at repo root for the expected schema.
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}

// Real AdMob ids live in ads.properties at the repo root (gitignored):
//   admobAppId=ca-app-pub-XXXXXXXX~YYYYYYYY
//   admobRewardedUnitId=ca-app-pub-XXXXXXXX/ZZZZZZZZ
// Debug builds always use Google's public test ids; a release without the file does too.
val adsProps = Properties().apply {
    val f = rootProject.file("ads.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val testAppId = "ca-app-pub-3940256099942544~3347511713"
val testRewardedId = "ca-app-pub-3940256099942544/5224354917"

android {
    namespace = "com.skylegends.game"
    compileSdk = 36

    defaultConfig {
        applicationId = "sky.legends"
        minSdk = 24
        targetSdk = 36
        versionCode = 7
        versionName = "1.2.1"

        manifestPlaceholders["admobAppId"] = testAppId
        buildConfigField("String", "ADMOB_REWARDED_UNIT_ID", "\"$testRewardedId\"")
        // `./gradlew assembleDebug -PnoAds` builds without ads (store screenshots).
        buildConfigField("boolean", "ADS_ENABLED", if (project.hasProperty("noAds")) "false" else "true")
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            val storeFileName = keystoreProps.getProperty("storeFile") ?: "release-keystore.jks"
            val resolvedStoreFile = rootProject.file(storeFileName)
            if (resolvedStoreFile.exists() && keystoreProps.getProperty("storePassword") != null) {
                storeFile = resolvedStoreFile
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
            // If keystore.properties is missing, release builds will fail with a clear
            // error from AGP rather than silently signing with bad credentials.
        }
    }

    buildTypes {
        release {
            manifestPlaceholders["admobAppId"] = adsProps.getProperty("admobAppId") ?: testAppId
            buildConfigField("String", "ADMOB_REWARDED_UNIT_ID", "\"${adsProps.getProperty("admobRewardedUnitId") ?: testRewardedId}\"")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Only attach the release signing config if credentials were actually loaded.
            if (keystoreProps.getProperty("storePassword") != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    implementation("com.google.android.ump:user-messaging-platform:3.1.0")
}

// Gradle Play Publisher — uploads the signed AAB to Google Play.
// Key file is gitignored (see .gitignore). Usage:
//   ./gradlew publishReleaseBundle -Ptrack=<track id>
// Track defaults to "internal" so an accidental run can't disturb production.
// NOTE: the app must be published manually via the Play Console once before the
// Play Developer API will accept uploads for a brand-new app.
play {
    serviceAccountCredentials.set(rootProject.file("play-service-account.json"))
    defaultToAppBundles.set(true)
    track.set(providers.gradleProperty("track").getOrElse("internal"))
    releaseStatus.set(com.github.triplet.gradle.androidpublisher.ReleaseStatus.COMPLETED)
}
