plugins {
    id("java-library")
    id("org.jetbrains.kotlin.jvm")
    id("java-test-fixtures")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("com.google.dagger:hilt-core:2.48")
    implementation("javax.inject:javax.inject:1")
    
    testFixturesImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testFixturesImplementation("junit:junit:4.13.2")
    testFixturesImplementation(project(":core:model"))
    
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation(project(":core:model"))
}