plugins {
    `java-library`
}

dependencies {
    api("com.fasterxml.jackson.core:jackson-annotations:2.19.4")
    testImplementation("com.fasterxml.jackson.core:jackson-databind:2.19.4")
    testImplementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.19.4")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testImplementation("org.assertj:assertj-core:4.0.0-M1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
}
