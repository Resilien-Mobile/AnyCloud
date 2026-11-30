plugins {
    kotlin("jvm")
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.javax.inject)
}