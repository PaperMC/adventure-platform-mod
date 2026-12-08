plugins {
  id("net.neoforged.moddev")
  alias(libs.plugins.resourceFactory)
  id("base-conventions")
  id("unstable-adventure-conventions")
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
    register("adventure-platform-neoforge-tester") {
      sourceSet(sourceSets.main.get())
      sourceSet(project(":test-resources").sourceSets.main.get())
    }
  }
}

sourceSets.main {
  resourceFactory.neoForgeModsToml {
    loaderVersion = "[4,)"
    mitLicense()
    mod("adventure_platform_neoforge_tester") {
      version = project.version.toString()
      displayName = "adventure-platform-neoforge-tester"
      authors = "zml"
      description = "Manual testing mod for adventure-platform-neoforge"
      dependencies {
        required("neoforge", "[${libs.versions.neoforge.get()},)")
        required("minecraft", "[${libs.versions.minecraft.get()},)")
        required("adventure_platform_neoforge", "*") { after() }
      }
    }
    mixin("adventure-platform-neoforge-tester.mixins.json")
  }
}

tasks.jar {
  from(project(":test-resources").sourceSets.main.get().output)
}

dependencies {
  implementation(project(":adventure-platform-neoforge"))
  jarJar(project(":adventure-platform-neoforge"))
  checkstyle(libs.stylecheck)
}

// ModDevGradle doesn't forward standard input to its run tasks, which the dedicated server needs for console commands
tasks.withType<JavaExec>().configureEach {
  standardInput = System.`in`
}
