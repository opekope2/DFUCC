plugins {
    `java-library`
}

repositories {
    mavenCentral()
    exclusiveContent {
        forRepository { maven("https://libraries.minecraft.net") { name = "Mojang" } }
        filter { includeGroup("com.mojang") }
    }
}

dependencies {
    api(libs.datafizerupper)

    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

java {
    withSourcesJar()
    withJavadocJar()
    toolchain.languageVersion = JavaLanguageVersion.of(17)
}

tasks {
    named<Test>("test") {
        useJUnitPlatform()
    }

    val codegen by registering
    named("compileJava") { dependsOn(codegen) }
    named("sourcesJar") { dependsOn(codegen) }
    named("javadocJar") { dependsOn(codegen) }
}
