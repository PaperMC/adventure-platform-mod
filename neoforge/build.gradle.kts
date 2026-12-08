plugins {
  id("net.neoforged.moddev")
  alias(libs.plugins.resourceFactory)
  id("mod-publishing-conventions")
}

neoForge {
  version = libs.versions.neoforge.get()

  validateAccessTransformers = true

  runs {
    register("client") {
      client()
    }
    register("server") {
      server()
    }
  }

  mods {
    register("adventure-platform-neoforge") {
      sourceSet(sourceSets.main.get())
      // Mirror the nested mod-shared JAR used in production as transformed game content.
      sourceSet(project(":adventure-platform-mod-shared").sourceSets.main.get())
    }
  }
}

publishMods.modrinth {
  file = tasks.jar.flatMap { it.archiveFile }
  modLoaders = listOf("neoforge")
}

configurations.jarJar {
  extendsFrom(configurations.jarInJar.get())
}

dependencies {
  // Adventure discovers these bridges from its own non-transforming classloader.
  implementation(project(":adventure-platform-neoforge:adventure-platform-neoforge-services"))
  jarJar(project(":adventure-platform-neoforge:adventure-platform-neoforge-services"))

  // Expose the shared API without adding its untransformed implementation to dev runtimes.
  compileOnlyApi(project(":adventure-platform-mod-shared"))
  jarJar(project(":adventure-platform-mod-shared"))
}

sourceSets {
  main {
    java.srcDirs(
      "src/accessor/java",
      "src/mixin/java",
      "src/client/java"
    )
    resources.srcDirs(
      "src/accessor/resources/",
      "src/mixin/resources/",
      "src/client/resources/"
    )
  }
}

sourceSets.main {
  resourceFactory.neoForgeModsToml {
    loaderVersion = "[4,)"
    mitLicense()
    conventionMod("adventure_platform_neoforge") {
      displayName = "adventure-platform-neoforge"
      description = "Integration between the adventure library and Minecraft: Java Edition, using the NeoForge modding system"
      authors = "kashike, zml, Luck, Electroid, and jmp"
      displayUrl = providers.gradleProperty("repositoryUrl").get()
      modUrl = providers.gradleProperty("modrinthUrl").get()
      logoFile = "logo.png"
      logoBlur = false
      dependencies {
        required("neoforge", "[${libs.versions.neoforge.get()},)")
        required("minecraft", "[26.4,26.5)")
      }
    }
    issueTrackerUrl = providers.gradleProperty("issuesUrl").get()
    mixin("adventure-platform-mod-shared.accessor.mixins.json")
    mixin("adventure-platform-mod-shared.mixins.json")
    mixin("adventure-platform-mod-shared.client.mixins.json")
    mixin("adventure-platform-neoforge.mixins.json")
  }
}
