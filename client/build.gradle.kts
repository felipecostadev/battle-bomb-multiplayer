plugins {
    id("java")
    id("application")
    alias(build.plugins.javaFx)
    alias(build.plugins.shadowJar)
}

group = "edu.ucsal"
version = "26.1.1"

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

javafx {
    version = "21"
    modules = listOf("javafx.controls")
}

application {
    mainClass.set("Client")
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