rootProject.name = "battle-bomb-multiplayer"

dependencyResolutionManagement {

    @Suppress("UnstableApiUsage")
    repositories {

        mavenLocal()
        mavenCentral()

    }

    versionCatalogs {

        create("build") {

            from(files("build.libs.toml"))

        }

    }

}
include("common")
include("server")
include("client")