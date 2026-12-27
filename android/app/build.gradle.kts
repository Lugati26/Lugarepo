import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

fun koha(f: String) = SimpleDateFormat(f, Locale.ROOT).format(Date())

android {
    namespace = "lugati.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "io.github.lugati26.lugati"
        minSdk = 24
        targetSdk = 35
        versionCode = koha("yyMMddHH").toInt()
        versionName = "1.0"
        resValue("string", "versioni", koha("dd.MM.yyyy, HH:mm"))
    }
    sourceSets["main"].apply {
        manifest.srcFile("AndroidManifest.xml")
        kotlin.srcDirs("kod", "../core/src")
        res.srcDirs("res")
        // skedarët e lojës i bën pergatit/ (shih README.md)
        assets.srcDirs("asete", "../asete")
    }
    // roboti dhe skenat e provës: vetëm te varianti debug
    sourceSets["debug"].kotlin.srcDirs("prove", "../prova/te_dyja")
    androidResources { noCompress += listOf("webp", "mp3", "klip") }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }
    kotlinOptions { jvmTarget = "11"; freeCompilerArgs += listOf("-Xno-param-assertions", "-Xno-call-assertions", "-Xno-receiver-assertions") }
    buildTypes { release { isMinifyEnabled = true; proguardFiles("rregullat.pro") } }
}
