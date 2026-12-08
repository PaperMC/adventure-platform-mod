plugins {
  id("net.neoforged.moddev")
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
