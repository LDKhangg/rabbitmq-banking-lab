import org.gradle.api.tasks.SourceSetContainer
import org.gradle.language.base.plugins.LifecycleBasePlugin

plugins {
    base
    id("org.springframework.boot") version "4.0.3" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
    kotlin("jvm") version "2.2.0" apply false
    kotlin("plugin.spring") version "2.2.0" apply false
}

allprojects {
    group = "dev.kang.rabbitlab"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    val sourceSets = extensions.getByType<SourceSetContainer>()
    val mainSourceSet = sourceSets.named("main")
    val testSourceSet = sourceSets.named("test")
    val labTestSourceSet = sourceSets.create("labTest") {
        java.srcDir("src/labTest/java")
        resources.srcDir("src/labTest/resources")
        compileClasspath += mainSourceSet.get().output + testSourceSet.get().output + configurations.getByName("testRuntimeClasspath")
        runtimeClasspath += output + compileClasspath
    }

    configurations.named(labTestSourceSet.implementationConfigurationName) {
        extendsFrom(configurations.getByName("testImplementation"))
    }
    configurations.named(labTestSourceSet.runtimeOnlyConfigurationName) {
        extendsFrom(configurations.getByName("testRuntimeOnly"))
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }

    tasks.register<Test>("labTest") {
        description = "Runs learning checkpoint tests without affecting the default green build."
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        testClassesDirs = labTestSourceSet.output.classesDirs
        classpath = labTestSourceSet.runtimeClasspath
        shouldRunAfter(tasks.named("test"))
        useJUnitPlatform()
    }
}

tasks.register("labTest") {
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    description = "Runs all module lab tests."
    dependsOn(
        ":event-contracts:labTest",
        ":transfer-service:labTest",
        ":fraud-service:labTest",
        ":ledger-service:labTest",
        ":notification-service:labTest",
    )
}
