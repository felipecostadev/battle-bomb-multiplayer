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

    compileOnly(build.libs.lombok)
    annotationProcessor(build.libs.lombok)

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
        attributes["Main-Class"] = "edu.ucsal.bbm.client.Client"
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
        "--main-class", "edu.ucsal.bbm.client.Client",
        "--name", "Battle Bomb Multiplayer",
        "--dest", "build/dist",
        "--icon", "src/main/resources/icon.ico"
        // "--win-console",   // descomenta pra ver erros no console
    )
}