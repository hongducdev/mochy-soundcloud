import com.android.build.api.dsl.ApplicationExtension
import java.util.Properties

plugins {
    id("com.android.application")
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(::load)
}
val signingProperties = Properties().apply {
    val file = rootProject.file("signing.properties")
    if (file.exists()) file.inputStream().use(::load)
}
fun signingValue(name: String): String? =
    signingProperties.getProperty(name) ?: localProperties.getProperty(name) ?: System.getenv(name)

val packStoreFile = signingValue("SOUNDCLOUD_PACK_STORE_FILE")
val packStorePassword = signingValue("SOUNDCLOUD_PACK_STORE_PASSWORD")
val packKeyAlias = signingValue("SOUNDCLOUD_PACK_KEY_ALIAS")
val packKeyPassword = signingValue("SOUNDCLOUD_PACK_KEY_PASSWORD")
val hasPackSigning = packStoreFile != null && File(packStoreFile).isFile &&
    packStorePassword != null && packKeyAlias != null && packKeyPassword != null
val packSigningProblem = if (hasPackSigning) null else
    "Release pack signing is not configured. Set SOUNDCLOUD_PACK_STORE_FILE, SOUNDCLOUD_PACK_STORE_PASSWORD, " +
        "SOUNDCLOUD_PACK_KEY_ALIAS and SOUNDCLOUD_PACK_KEY_PASSWORD in signing.properties, local.properties or the environment. " +
        "Release builds never fall back to the debug key."

extensions.configure<ApplicationExtension> {
    namespace = "com.mochyy.mochymusic.pack.soundcloud"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.mochyy.mochymusic.pack.soundcloud"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "1.0.1"
    }

    signingConfigs {
        if (hasPackSigning) {
            create("pack") {
                storeFile = File(packStoreFile!!)
                storePassword = packStorePassword
                keyAlias = packKeyAlias
                keyPassword = packKeyPassword
            }
        }
        getByName("debug") {
            keyAlias = "androiddebugkey"
            keyPassword = "android"
            storePassword = "android"
            storeFile = file("${System.getProperty("user.home")}/.android/debug.keystore")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasPackSigning) signingConfig = signingConfigs.getByName("pack")
        }
        debug {
            isMinifyEnabled = false
            signingConfig = if (hasPackSigning) signingConfigs.getByName("pack") else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    packaging {
        resources {
            excludes += setOf("META-INF/LICENSE*", "META-INF/NOTICE*", "META-INF/*.kotlin_module")
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

kotlin {
    jvmToolchain(21)
}

val packCompiler by configurations.creating

dependencies {
    implementation(project(":modules:api"))
    implementation(project(":modules:bridge"))
    implementation(project(":soundcloud"))
    packCompiler(project(":modules:pack"))
}

tasks.configureEach {
    if (name == "assembleRelease" || name == "compileMochyPackRelease") {
        doFirst {
            packSigningProblem?.let { throw GradleException(it) }
        }
    }
}

fun registerPackTask(variant: String, suffix: String, signedFlag: Boolean) {
    val cap = variant.replaceFirstChar { it.uppercase() }
    tasks.register<JavaExec>("compileMochyPack$cap") {
        group = "mochy"
        description = "Builds the SoundCloud wrapper APK and compiles the standalone .mochypck ($variant)"
        dependsOn("assemble$cap", ":modules:pack:jar")
        classpath = packCompiler
        mainClass.set("com.mochyy.mochymusic.pack.PackCli")
        val apkFile = layout.buildDirectory.file("outputs/apk/$variant/soundcloud-pack-$variant.apk")
        val outFile = layout.buildDirectory.file("outputs/mochy-soundcloud$suffix.mochypck")
        doFirst {
            val cliArgs = mutableListOf(
                "--spec", rootProject.file("pack.json").absolutePath,
                "--apk", apkFile.get().asFile.absolutePath,
                "--out", outFile.get().asFile.absolutePath,
            )
            if (signedFlag) cliArgs += "--signed"
            args = cliArgs
        }
    }
}

registerPackTask("debug", "-debug", signedFlag = true)
registerPackTask("release", "", signedFlag = true)
