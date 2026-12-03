plugins {
    // The Arc plugin applies Kotlin/JVM and KSP and generates the command and query adapters at compile time.
    id("io.cratis.arc") version "7.11.1"
    kotlin("plugin.spring") version "2.4.20"
    id("org.springframework.boot") version "4.1.2"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "shop"
version = "1.0.0"

repositories { mavenCentral() }

cratisArc {
    moduleName.set("ShopArcModule")
    // shop.orders.placeorder.PlaceOrder is served at /api/place-order
    endpoints { segmentsToSkip.set(3) }
}

dependencies {
    // Arc + its Spring Boot wiring + the Chronicle integration, in one dependency.
    implementation("io.cratis:cratis:7.11.1")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation(kotlin("reflect"))

    testImplementation(kotlin("test-junit5"))
    testImplementation("io.cratis:arc-testing:7.11.1")
    testImplementation("io.cratis:chronicle-testing:7.14.0")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(17)
    compilerOptions { allWarningsAsErrors = true }
}

// The released Arc integration resolves Chronicle 6.10; this demo uses the current client (setOnce, dictionary keys, ...).
configurations.all {
    resolutionStrategy.force("io.cratis:chronicle:7.14.0", "io.cratis:chronicle-spring-boot-starter:7.14.0")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Spring Boot manages kotlinx-coroutines 1.10.2; Arc and the Chronicle client are compiled against 1.11.
dependencyManagement {
    dependencies {
        dependency("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
        dependency("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.11.0")
    }
}
