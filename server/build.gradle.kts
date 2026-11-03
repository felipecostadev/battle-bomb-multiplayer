plugins {
    id("java")
    alias(build.plugins.shadowJar)
}

group = "edu.ucsal"
version = "26.1.1"

dependencies {

    implementation(project(":common"))

}

tasks.shadowJar {
    manifest {
        attributes["Main-Class"] = "edu.ucsal.bbm.BattleBombServer"
    }
}