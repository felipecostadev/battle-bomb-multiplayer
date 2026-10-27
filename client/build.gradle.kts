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
    version = "25"
    modules = listOf("javafx.controls")
}

application {
    mainClass.set("Client")
}

tasks.shadowJar {
    manifest {
        attributes["Main-Class"] = "Client"
    }
}