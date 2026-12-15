import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.serialization)
}

val localProps = Properties().apply {
    val tep = rootProject.file("local.properties")
    if (tep.exists()) tep.inputStream().use { load(it) }
}

fun docLocal(ten: String): String = localProps.getProperty(ten)?.trim().orEmpty()

if (docLocal("supabase.url").isBlank() || docLocal("supabase.publishableKey").isBlank()) {
    logger.warn("CẢNH BÁO: thiếu supabase.url hoặc supabase.publishableKey trong local.properties (xem local.properties.example)")
}

android {
    buildFeatures{
        viewBinding = true
        buildConfig = true
    }
    namespace = "com.example.my_app_giapha"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.my_app_giapha"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "SUPABASE_URL", "\"${docLocal("supabase.url")}\"")
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\"${docLocal("supabase.publishableKey")}\"")
        // Chọn kho dữ liệu: false (mặc định) = KhoFake, true = SupabaseKho. Đặt dung.supabase=true trong local.properties.
        buildConfigField("boolean", "DUNG_SUPABASE", (docLocal("dung.supabase") == "true").toString())
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(platform(libs.supabase.bom))
    implementation(libs.supabase.postgrest)
    implementation(libs.supabase.auth)
    implementation(libs.supabase.storage)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}