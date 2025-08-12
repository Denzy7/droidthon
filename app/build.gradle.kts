import java.util.Properties
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val pythondir: String = localProperties.getProperty("python.dir")
    ?: throw GradleException("python.dir is not set in local.properties")
val pythonver: String = localProperties.getProperty("python.ver")
    ?: throw GradleException("python.ver is not set in local.properties")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.denzygames.droidthon"
    compileSdk = 35
    ndkVersion = "23.1.7779620"

    defaultConfig {
        applicationId = "com.denzygames.droidthon"
        minSdk = 21
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"

        externalNativeBuild{
            cmake{
                arguments("-DPYTHONDIR=${pythondir}", "-DPYTHONVER=${pythonver}")
            }
        }

        splits {
            abi {
                isEnable = true
                reset()
                include("armeabi-v7a", "arm64-v8a")
                isUniversalApk = false
            }
        }

        //testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    buildFeatures {
        viewBinding = true
    }

    sourceSets {
        getByName("main") {
            assets.srcDir(file("droidthon_generated_android_assets"))
        }
    }
}

val abi = System.getenv("ANDROID_ABI")
val prepareAssets = tasks.register<Exec>("prepareAssets") {
    commandLine("cmake",
        "-DPYTHONDIR=${pythondir}",
        "-DPYTHONVER=${pythonver}",
        "-P", "prepareAssets.cmake")
}

tasks.whenTaskAdded {
    if (name == "mergeDebugAssets") {
        dependsOn(prepareAssets)
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    //testImplementation(libs.junit)
    //androidTestImplementation(libs.androidx.junit)
    //androidTestImplementation(libs.androidx.espresso.core)
}