import java.net.URI

plugins {
    alias(libs.plugins.android.application)
}

val debugApiUrl = providers.gradleProperty("gynboxdApiUrl").orElse("http://10.0.2.2:8080/").get()
val releaseApiUrl = providers.gradleProperty("gynboxdReleaseApiUrl").orElse("https://api.gynboxd.invalid/").get()
val useMocks = providers.gradleProperty("gynboxdUseMocks").orElse("true").get()
require(useMocks == "true" || useMocks == "false") { "gynboxdUseMocks deve ser true ou false" }
fun validateApiUrl(value: String, allowHttp: Boolean) {
    val uri = try { URI(value) } catch (error: Exception) {
        throw GradleException("Endereço da API inválido: informe uma URL absoluta HTTP(S)")
    }
    val https = "https".equals(uri.scheme, ignoreCase = true)
    val http = "http".equals(uri.scheme, ignoreCase = true)
    val local = uri.host in setOf("localhost", "127.0.0.1", "10.0.2.2")
    require((https || (allowHttp && http && local)) && !uri.host.isNullOrBlank()
            && uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null
            && (uri.port == -1 || uri.port in 1..65535)) {
        "Endereço da API inválido: release exige HTTPS; HTTP de debug somente em localhost, 127.0.0.1 ou 10.0.2.2"
    }
}
validateApiUrl(debugApiUrl, true)
validateApiUrl(releaseApiUrl, false)
fun javaString(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "br.edu.pucgo.gynboxd"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "br.edu.pucgo.gynboxd"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        getByName("debug") {
            buildConfigField("String", "API_BASE_URL", javaString(debugApiUrl))
            buildConfigField("boolean", "USE_MOCK_DATA", useMocks)
        }
        release {
            buildConfigField("String", "API_BASE_URL", javaString(releaseApiUrl))
            buildConfigField("boolean", "USE_MOCK_DATA", "false")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions {
        unitTests.all { it.workingDir = rootProject.projectDir }
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.retrofit)
    implementation(libs.okhttp)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
    implementation(libs.glide)
    testImplementation(libs.junit)
    testImplementation(libs.mockwebserver)
    testImplementation(libs.arch.testing)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
