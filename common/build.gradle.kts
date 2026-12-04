plugins {
    id("java")
}

group = "edu.ucsal"
version = "26.2.3"

dependencies {

    implementation(build.libs.gson)

    compileOnly(build.libs.lombok)
    annotationProcessor(build.libs.lombok)

}