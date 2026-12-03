plugins {
    java
    // Arc generates Kotlin adapters for Java commands and read models at compile time; you write no Kotlin.
    id("io.cratis.arc") version "7.11.1"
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

    testImplementation("io.cratis:arc-testing:7.11.1")
    testImplementation("io.cratis:chronicle-testing:7.14.0")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(17) }
}

tasks.withType<JavaCompile> {
    // Arc's generated adapters are compiled by Kotlin; this is for the Java you write.
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

tasks.withType<Test> { useJUnitPlatform() }

// The released Arc integration resolves Chronicle 6.10; this demo uses the current client.
configurations.all {
    resolutionStrategy.force("io.cratis:chronicle:7.14.0", "io.cratis:chronicle-spring-boot-starter:7.14.0")
}

// Spring Boot manages kotlinx-coroutines 1.10.2; Arc and the Chronicle client are compiled against 1.11.
dependencyManagement {
    dependencies {
        dependency("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
        dependency("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.11.0")
    }
}
