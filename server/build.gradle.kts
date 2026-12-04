plugins {
    id("java")
    alias(build.plugins.shadowJar)
}

group = "edu.ucsal"
version = "26.1.6"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

dependencies {

    implementation(project(":common"))

    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")

}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    manifest {
        attributes["Main-Class"] = "edu.ucsal.bbm.BattleBombServer"
    }
}