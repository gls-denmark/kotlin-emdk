plugins {
    alias(libs.plugins.android.library)
    id("maven-publish")
}

val libraryGroupId = "dk.gls"
val libraryArtifactId = "kotlin-emdk"
val libraryVersion = "2.0.1"

android {
    namespace = "dk.gls.kemdk"
    compileSdk = 37

    defaultConfig {
        minSdk = 30

        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }
}

dependencies {
    /* android */
    implementation(libs.androidx.appcompat)

    /* emdk */
    compileOnly(libs.emdk)

    /* test */
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.junit)
    testImplementation(libs.mockk.android)
    testImplementation(libs.mockk.agent)
}

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/gls-denmark/kotlin-emdk")
            credentials {
                username = getEnvironmentVariable("GIT_USERNAME")
                password = getEnvironmentVariable("GIT_AUTH_TOKEN")
            }
        }
    }
    publications {
        register<MavenPublication>("release") {
            groupId = libraryGroupId
            artifactId = libraryArtifactId
            version = libraryVersion

            afterEvaluate {
                from(components["release"])
            }
        }
    }
}

fun getEnvironmentVariable(variableName: String): String {
    return try {
        //Try to get the variable from gradle.properties
        extra[variableName].toString()
    } catch (e: ExtraPropertiesExtension.UnknownPropertyException) {
        //Try to get the variable from the environment
        System.getenv(variableName)
            .let {
                if (it?.isNotEmpty() == true) {
                    "$it"
                } else {
                    "\"\""
                }
            }
    }
}