plugins {
    id("java")
    id("application")
    alias(build.plugins.javaFx)
    alias(build.plugins.shadowJar)
}

group = "edu.ucsal"
version = "26.1.1"

javafx {
    version = "17"
    modules = listOf("javafx.controls")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

application {
    mainClass.set("BattleBombClient")
}

dependencies {

    implementation(project(":common"))

    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")

    compileOnly(build.libs.lombok)
    annotationProcessor(build.libs.lombok)

}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    manifest {
        attributes["Main-Class"] = "edu.ucsal.bbm.BattleBombClient"
    }
}

tasks.register<Exec>("jpackage") {
    dependsOn(tasks.shadowJar)

    val archiveFileName = tasks.shadowJar.get().archiveFileName.get()

    commandLine(
        "jpackage",
        "--type", "app-image",
        "--input", "build/libs",
        "--main-jar", archiveFileName,
        "--main-class", "edu.ucsal.bbm.BattleBombClient",
        "--name", "Battle Bomb Multiplayer",
        "--dest", "build/dist",
        "--icon", "src/main/resources/icon.ico"
    )
}