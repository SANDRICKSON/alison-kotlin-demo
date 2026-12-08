plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.gms.google.services)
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

    packagingOptions {
        resources.excludes.add("META-INF/DEPENDENCIES")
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
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.androidx.gridlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.firebase.messaging)
    implementation(libs.googleid)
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


    val lifecycle_version = "2.11.1"

    // Core ViewModel with Kotlin extensions (viewModelScope)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle_version")

    // ViewModel utilities for Jetpack Compose (Optional - if using Compose)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")

    // SavedState module for ViewModel (Optional - for surviving process death)
    implementation("androidx.lifecycle:lifecycle-viewmodel-savedstate:$lifecycle_version")


    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    // GSON Converter (JSON-ის ობიექტებად დასაპარსად)
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
}
