
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.alisonxmldemo"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.alisonxmldemo"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.cardview)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.gridlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.material)
    implementation(libs.play.services.ads)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    implementation("de.hdodenhof:circleimageview:3.1.0")

    val roomVersion = "2.8.5" // გამოიყენეთ უახლესი სტაბილური ვერსია

    // Room-ის ძირითადი ბიბლიოთეკა
    implementation("androidx.room:room-runtime:$roomVersion")

    // Kotlin-ის მხარდაჭერა და Coroutines (suspend ფუნქციებისთვის)
    implementation("androidx.room:room-ktx:$roomVersion")

    // ანოტაციების პროცესორი (KSP) კომპილაციის დროისთვის
    ksp("androidx.room:room-compiler:$roomVersion")

    // (არასავალდებულო) ტესტირებისთვის
    testImplementation("androidx.room:room-testing:$roomVersion")
}
