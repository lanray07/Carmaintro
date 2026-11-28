import java.net.URI

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
}
android {
    namespace = "com.carmaintro.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.carmaintro.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 6
        versionName = "0.2.4"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        fun configured(name:String,fallback:String="")=providers.gradleProperty(name).orNull.orEmpty().ifBlank {fallback}.also { require(it.matches(Regex("[A-Za-z0-9._:/-]*"))) }
        val environment=configured("carmaintro.amazonEnvironment","sandbox")
        require(environment in setOf("sandbox","lat","production"))
        val verificationDefault=when(environment) {
            "sandbox" -> "https://carmaintro-amazon-verification.lanraybanks.workers.dev/verify-amazon"
            "lat" -> "https://carmaintro-amazon-lat-verification.lanraybanks.workers.dev/verify-amazon"
            else -> ""
        }
        val verificationUrl=configured("carmaintro.verificationUrl",verificationDefault)
        if(environment=="production") require(runCatching {URI(verificationUrl).let {
            it.scheme=="https" && !it.host.isNullOrBlank() && it.userInfo==null && it.host !in setOf("carmaintro-amazon-verification.lanraybanks.workers.dev","carmaintro-amazon-lat-verification.lanraybanks.workers.dev")
        }}.getOrDefault(false)) {"Production requires an explicit HTTPS production verifier; sandbox/LAT hosts are forbidden"}
        buildConfigField("String","AMAZON_ENVIRONMENT","\"$environment\"")
        buildConfigField("String","AMAZON_SKU","\"${configured("carmaintro.amazonSku","carmaintro_premium_lifetime")}\"")
        buildConfigField("String","AMAZON_VERIFICATION_URL","\"$verificationUrl\"")
    }
    buildFeatures { compose = true; buildConfig = true }
    bundle { language { enableSplit = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    val signingValues=listOf("CARMAINTRO_KEYSTORE_PATH","CARMAINTRO_KEY_ALIAS","CARMAINTRO_STORE_PASSWORD","CARMAINTRO_KEY_PASSWORD").map {providers.environmentVariable(it).orNull}
    if(providers.gradleProperty("carmaintro.requireReleaseSigning").orNull=="true") require(signingValues.all {!it.isNullOrBlank()}) {"Owner release signing environment is required"}
    signingConfigs {
        if(signingValues.all {!it.isNullOrBlank()}) create("ownerRelease") {
            storeFile=file(signingValues[0]!!);keyAlias=signingValues[1];storePassword=signingValues[2];keyPassword=signingValues[3]
        }
    }
    buildTypes {
        release { isMinifyEnabled = false; signingConfig=signingConfigs.findByName("ownerRelease") }
        create("qa") {
            initWith(getByName("debug"))
            applicationIdSuffix=".qa"
            matchingFallbacks+=listOf("debug")
            // Report/workflow instrumentation must not replace or purchase through the LAT app.
            buildConfigField("String","AMAZON_VERIFICATION_URL","\"\"")
        }
    }
    testBuildType=if(providers.gradleProperty("carmaintro.qaTests").orNull=="true") "qa" else "debug"
    testOptions { unitTests.isReturnDefaultValues = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}
kapt { arguments { arg("room.schemaLocation", "$projectDir/schemas") } }
dependencies {
    implementation("com.amazon.device:amazon-appstore-sdk:3.0.9")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    "qaImplementation"("androidx.compose.ui:ui-test-manifest")
}
