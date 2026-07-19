import re

path = '/storage/emulated/0/safenest-child-android/safenest-child-android/app/build.gradle.kts'
with open(path, 'r') as f:
    content = f.read()

# Replace plugins
plugins_regex = r"plugins \{.*?\}"
new_plugins = """plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.android)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.ksp)
  alias(libs.plugins.hilt)
  alias(libs.plugins.google.services)
  alias(libs.plugins.firebase.crashlytics)
  alias(libs.plugins.kotlin.serialization)
  id("kotlin-parcelize")
}"""
content = re.sub(plugins_regex, new_plugins, content, flags=re.DOTALL)

# Remove composeOptions
compose_regex = r"    composeOptions \{.*?\}"
content = re.sub(compose_regex, "", content, flags=re.DOTALL)

# Replace dependencies
dependencies_regex = r"dependencies \{.*\}"
new_dependencies = """dependencies {
    implementation(libs.androidx.core.ktx)
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.activity.compose)
    debugImplementation(libs.compose.ui.tooling)

    implementation("com.cloudinary:cloudinary-android:2.3.1")

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.database)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)

    implementation("com.google.android.gms:play-services-location:21.1.0")

    implementation(libs.coroutines.android)
    implementation(libs.coroutines.play.services)

    implementation(libs.workmanager)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    implementation(libs.datastore.preferences)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")

    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")
    implementation("androidx.camera:camera-core:1.3.1")

    implementation("androidx.lifecycle:lifecycle-service:2.7.0")
    implementation("androidx.lifecycle:lifecycle-process:2.7.0")
    
    implementation("com.google.ai.client.generativeai:generativeai:0.6.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    // Supabase
    implementation("io.github.jan-tennert.supabase:postgrest-kt:2.4.3")
    implementation("io.github.jan-tennert.supabase:gotrue-kt:2.4.3")
    implementation("io.github.jan-tennert.supabase:functions-kt:2.4.3")
    implementation("io.ktor:ktor-client-okhttp:2.3.11")
}"""
content = re.sub(dependencies_regex, new_dependencies, content, flags=re.DOTALL)

with open(path, 'w') as f:
    f.write(content)
