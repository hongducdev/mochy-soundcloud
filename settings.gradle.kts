@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Mochy-SoundCloud"

// Point this at a Mochy checkout (it provides modules:api, modules:bridge and modules:pack).
// Pass -PmochyDir=/path/to/Mochy-Music or set MOCHY_DIR.
val mochyDirRaw = providers.gradleProperty("mochyDir").orNull
    ?: System.getenv("MOCHY_DIR")
    ?: if (file("modules/upstream/modules/api").isDirectory) "modules/upstream" else "../Mochy-Music"
val mochyRoot = file(mochyDirRaw).let { if (it.isAbsolute) it else rootDir.resolve(mochyDirRaw) }.canonicalFile
require(File(mochyRoot, "modules/api/build.gradle.kts").isFile) {
    "Mochy checkout not found at $mochyRoot. Set -PmochyDir=/path/to/Mochy-Music (or MOCHY_DIR)."
}

listOf(":modules:api", ":modules:bridge", ":modules:pack").forEach { path ->
    include(path)
    project(path).projectDir = File(mochyRoot, "modules/${path.removePrefix(":modules:")}")
}

include(":soundcloud")
include(":soundcloud-pack")
