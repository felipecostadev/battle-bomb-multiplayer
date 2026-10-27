plugins {
    id("java")
}

group = "edu.ucsal"
version = "26.1.1"

dependencies {

    implementation(build.libs.gson)

    compileOnly(build.libs.lombok)
    annotationProcessor(build.libs.lombok)

}