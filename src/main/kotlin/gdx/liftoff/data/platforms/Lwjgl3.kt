/*
 * Copyright (c) 2026 See AUTHORS file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package gdx.liftoff.data.platforms

import gdx.liftoff.data.files.CopiedFile
import gdx.liftoff.data.files.SourceFile
import gdx.liftoff.data.files.gradle.GradleFile
import gdx.liftoff.data.files.path
import gdx.liftoff.data.project.Project
import gdx.liftoff.views.GdxPlatform

/**
 * Represents the LWJGL3 backend, which runs on all desktop platforms and supports more features than LWJGL2.
 */
@GdxPlatform
class Lwjgl3 : Platform {
  companion object {
    const val ID = "lwjgl3"
    const val ORDER = Core.ORDER + 1
  }

  override val id = ID
  override val description = "Primary desktop platform using LWJGL3; was called 'desktop' in older docs."
  override val order = ORDER

  // override val isStandard = true
  override fun createGradleFile(project: Project): GradleFile = Lwjgl3GradleFile(project)

  override fun initiate(project: Project) {
    // Adding game icons:
    arrayOf(16, 32, 64, 128)
      .map { "libgdx$it.png" }
      .forEach { icon ->
        project.files.add(
          CopiedFile(
            projectName = ID,
            path = path("src", "main", "resources", icon),
            original = path("icons", icon),
          ),
        )
      }
    arrayOf("logo.png", "logo.ico", "logo.icns")
      .forEach { icon ->
        project.files.add(
          CopiedFile(
            projectName = ID,
            path = path("icons", icon),
            original = path("icons", icon),
          ),
        )
      }
    project.files.add(
      CopiedFile(
        projectName = ID,
        path = path("proguard-rules.pro"),
        original = path("generator/lwjgl3/proguard-rules.pro"),
      ),
    )

    addGradleTaskDescription(project, "run", "starts the application.")
    addGradleTaskDescription(
      project,
      "jar",
      "builds application's runnable jar, which can be found at `$id/build/libs`.",
    )
    project.properties["lwjgl3Version"] = "3.4.3"
    project.properties["graalHelperVersion"] = "2.0.1"

    project.files.add(
      SourceFile(
        projectName = Lwjgl3.ID,
        fileName = "nativeimage.gradle",
        content =
"""
project(":lwjgl3") {
  apply plugin: "org.graalvm.buildtools.native"

  graalvmNative {
    binaries {
      main {
        imageName = appName
        mainClass = application.mainClass
        requiredVersion = '23.0'
        buildArgs.add("-march=compatibility")
        jvmArgs.addAll("-Dfile.encoding=UTF8")
        sharedLibrary = false
        resources.autodetect()
      }
    }
  }

  run {
    doNotTrackState("Running the app should not be affected by Graal.")
  }

  // Modified from https://web.archive.org/web/20240901085440/https://lyze.dev/2021/04/29/libGDX-Internal-Assets-List/
  // This creates a resource-config.json file based on the contents of the assets folder (and the libGDX icons).
  // This file is used by Graal Native to embed those specific files.
  // This has to run before nativeCompile, so it runs at the start of an unrelated resource-handling command.
  generateResourcesConfigFile.doFirst {
    def assetsFolder = new File("${'$'}{project.rootDir}/assets/")
    def lwjgl3 = project(':lwjgl3')
    def resFolder = new File("${'$'}{lwjgl3.projectDir}/src/main/resources/META-INF/native-image/${'$'}{lwjgl3.ext.appName}")
    resFolder.mkdirs()
    def resFile = new File(resFolder, "resource-config.json")
    resFile.delete()
    resFile.append(
            ""${'"'}{
  "resources":{
  "includes":[
    {
      "pattern": ".*(""${'"'})
    // This adds every filename in the assets/ folder to a pattern that adds those files as resources.
    fileTree(assetsFolder).each {
      // The backslash-Q and backslash-E escape the start and end of a literal string, respectively.
      resFile.append("\\\\Q${'$'}{it.name}\\\\E|")
    }
    // We also match all of the window icon images this way and the font files that are part of libGDX.
    resFile.append(
            ""${'"'}libgdx.+\\\\.png|lsans.+)"
    }
  ]},
  "bundles":[]
}""${'"'}
    )
  }
}
""",
      ),
    )
  }
}

/**
 * Gradle file of the LWJGL3 project.
 */
class Lwjgl3GradleFile(
  val project: Project,
) : GradleFile(Lwjgl3.ID) {
  init {
    dependencies.add("project(':${Core.ID}')")
    addDependency("com.badlogicgames.gdx:gdx-backend-lwjgl3:\$gdxVersion")
//    addDependency("com.badlogicgames.gdx:gdx-lwjgl3-angle:\$gdxVersion")
    addDependency("com.badlogicgames.gdx:gdx-platform:\$gdxVersion:natives-desktop")
  }

  // language=groovy
  override fun getContent(): String =
    $$"""
buildscript {
  repositories {
    gradlePluginPortal()
  }
  dependencies {
    classpath "io.github.fourlastor:construo:2.4.2"
    if(enableGraalNative == 'true') {
      classpath "org.graalvm.buildtools.native:org.graalvm.buildtools.native.gradle.plugin:0.9.28"
    }
    if(enableProguard == 'true') {
      classpath 'com.guardsquare:proguard-gradle:7.10.0'
    }
  }
}
plugins {
  id "application"
}
apply plugin: 'io.github.fourlastor.construo'
$${if (project.rootGradle.plugins.contains("kotlin")) "apply plugin: 'org.jetbrains.kotlin.jvm'\n" else ""}

import io.github.fourlastor.construo.Target

sourceSets.main.resources.srcDirs += [ rootProject.file('assets').path ]
application.mainClass = '$${project.basic.rootPackage}.lwjgl3.Lwjgl3Launcher'
application.applicationName = appName
eclipse.project.name = appName + '-lwjgl3'
java.sourceCompatibility = $${project.advanced.desktopJavaVersion}
java.targetCompatibility = $${project.advanced.desktopJavaVersion}
if (JavaVersion.current().isJava9Compatible()) {
        compileJava.options.release.set($${project.advanced.desktopJavaVersion})
}
$${
      if (project.rootGradle.plugins.contains(
          "kotlin",
        )
      ) {
        "kotlin.compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_" + (if (project.advanced.desktopJavaVersion == "8") "1_8" else project.advanced.desktopJavaVersion) + ")\n"
      } else {
        ""
      }
    }
dependencies {
$${joinDependencies(dependencies)}
  if(enableGraalNative == 'true') {
    implementation "io.github.berstanio:gdx-svmhelper-backend-lwjgl3:$graalHelperVersion"
""" +
      (if (project.extensions.isSelected("gdx-box2d")) "      implementation \"io.github.berstanio:gdx-svmhelper-extension-box2d:\$graalHelperVersion\"\n" else "") +
      (if (project.extensions.isSelected("gdx-bullet")) "      implementation \"io.github.berstanio:gdx-svmhelper-extension-bullet:\$graalHelperVersion\"\n" else "") +
      (if (project.extensions.isSelected("gdx-controllers-lwjgl3")) "      implementation \"io.github.berstanio:gdx-svmhelper-extension-controllers-lwjgl3:\$graalHelperVersion\"\n" else "") +
      (if (project.extensions.isSelected("gdx-freetype")) "      implementation \"io.github.berstanio:gdx-svmhelper-extension-freetype:\$graalHelperVersion\"\n" else "") +
      $$"""
  }
  if(enableProguard == 'true') {
    implementation "org.jspecify:jspecify:1.0.1"
  }
  // Forces LWJGL3 to use at least $lwjgl3Version, currently 3.4.3, to avoid warnings on Java 25 and up.
  constraints{
    implementation("org.lwjgl:lwjgl:$lwjgl3Version")
    implementation("org.lwjgl:lwjgl-glfw:$lwjgl3Version")
    implementation("org.lwjgl:lwjgl-jemalloc:$lwjgl3Version")
    implementation("org.lwjgl:lwjgl-openal:$lwjgl3Version")
    implementation("org.lwjgl:lwjgl-opengl:$lwjgl3Version")
    implementation("org.lwjgl:lwjgl-stb:$lwjgl3Version")
  }
}

def os = System.properties['os.name'].toLowerCase(Locale.ROOT)

run {
  workingDir = rootProject.file('assets').path
// You can uncomment the next line if your IDE claims a build failure even when the app closed properly.
  //setIgnoreExitValue(true)
// The next two jvmArgs additions help LWJGL3 on JDK 24 and higher.
// They only are valid when running with a non-JDK-8 version, but Gradle needs 17 at this point...
// We still restrict the version for good measure.
  if (JavaVersion.current().isJava9Compatible()) {
    jvmArgs += "--enable-native-access=ALL-UNNAMED"
    jvmArgs += "--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED"
  }
// JDK 22 and later start allowing, to prepare for forcing, restrictions on sun.misc.Unsafe usage.
// We are restricting Unsafe because with LWJGL 3.4.3, we can without issues, and because it will eventually be required.
  if (JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_22)) {
    jvmArgs += ["--sun-misc-unsafe-memory-access=deny"]
  }
// On macOS, we need to set this for the run task to allow debugging in IDEA or AS to work.
  if (os.contains('mac')) jvmArgs += "-XstartOnFirstThread"
}

// These two blocks duplicate the settings for the run task, but should apply to the built JAR.
if (JavaVersion.current().isJava9Compatible()) {
  application.applicationDefaultJvmArgs += ["--enable-native-access=ALL-UNNAMED", "--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED"]
}
if (JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_22)) {
  application.applicationDefaultJvmArgs += ["--sun-misc-unsafe-memory-access=deny"]
}

jar {
// sets the name of the .jar file this produces to the name of the game or app, with the version after.
  archiveFileName.set("${appName}-${projectVersion}.jar")
// the duplicatesStrategy matters starting in Gradle 7.0; this setting works.
  duplicatesStrategy = DuplicatesStrategy.EXCLUDE
  dependsOn configurations.runtimeClasspath
  from { configurations.runtimeClasspath.collect { it.isDirectory() ? it : zipTree(it) } }
// these "exclude" lines remove some unnecessary duplicate files in the output JAR.
  exclude('META-INF/INDEX.LIST', 'META-INF/*.SF', 'META-INF/*.DSA', 'META-INF/*.RSA')
  dependencies {
    exclude('META-INF/INDEX.LIST', 'META-INF/maven/**'""" +
      (if (project.advanced.gdxVersion == "1.13.0") " 'windows/x86/**'" else "") +
      $$"""
)
  }
// Setting the manifest makes the JAR runnable.
// Enabling native access helps avoid a warning when Java 24 or later runs the JAR.
// Setting Multi-Release to true allows LWJGL3 to use different classes on recent Java versions.
// This setting for Add-Exports ensures a warning on recent JDKs is avoided by LWJGL 3.4.2 and later.
  manifest {
    attributes 'Main-Class': application.mainClass, 'Enable-Native-Access': 'ALL-UNNAMED', 'Multi-Release': 'true', 'Add-Exports': 'java.base/jdk.internal.misc'
  }
// this last step may help on some OSes that need extra instruction to make runnable JARs.
  doLast {
    file(archiveFile).setExecutable(true, false)
  }
}

// Per-OS JARs: the fat JAR without the natives other OSes need.
def osJar = { String name, String suffix, List<String> excludes ->
  tasks.register(name, Jar) {
    group = "build"
    archiveFileName.set("${appName}-${projectVersion}-${suffix}.jar")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest.from(tasks.named('jar', Jar).get().manifest)
    from(tasks.named('jar', Jar).flatMap { it.archiveFile }.map { zipTree(it) }) {
      exclude('META-INF/MANIFEST.MF')
      exclude(excludes)
    }
  }
}
osJar("jarMac", "mac", ["windows/**", "linux/**", "**/*.dll", "**/*.so"])
osJar("jarLinux", "linux", ["windows/**", "macos/**", "**/*.dll", "**/*.dylib"])
osJar("jarWin", "win", ["macos/**", "linux/**", "**/*.dylib", "**/*.so"])

if(enableProguard == 'true'){
  // A JDK that ships jmods, for ProGuard's library classes: Gradle's own JDK 25 doesn't
  def proguardLibJdk = javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(21) }
    .map { it.metadata.installationPath.dir("jmods") }
  // Shrinks one of the JARs above, e.g. proguardJarWin from jarWin
  def proguardJar = { String jarTaskName ->
    tasks.register("proguard${jarTaskName.capitalize()}", proguard.gradle.ProGuardTask) {
      group("build")
      injars(tasks.named(jarTaskName, Jar))
      outjars(layout.buildDirectory.file("libs/${appName}-${projectVersion}-${jarTaskName}-min.jar"))
      libraryjars(jarfilter: '!**.jar', filter: '!module-info.class', proguardLibJdk)
      configuration file('proguard-rules.pro')
      printmapping(layout.buildDirectory.file("proguard/${jarTaskName}-mapping.txt"))
    }
  }
  ["jar", "jarMac", "jarLinux", "jarWin"].each { proguardJar(it) }
}

construo {
  // name of the executable
  name.set(appName)
  // human-readable name, used for example in the `.app` name for macOS
  humanName.set(appName)
  jlink {
    guessModulesFromJar.set(false)
    // You may need to add more modules, as needed.
    modules.addAll("java.base", "java.management", "java.desktop", "jdk.unsupported")
  }

  targets.configure {
    register("linuxX64", Target.Linux) {
      architecture.set(Target.Architecture.X86_64)
// You can use the JetBrains Runtime SDK for Java 25 if you need newer language features or better Wayland support.
// This needs you to build using Java 25 as the JDK Gradle uses.
//      jdkUrl.set("https://cache-redirector.jetbrains.com/intellij-jbr/jbrsdk-25.0.5.1-linux-x64-b635.102.tar.gz")
// Or, if you are using Java 21 to build, you can use a standard Adoptium Java 21 JDK instead.
      jdkUrl.set("https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.13.1%2B2/OpenJDK21U-jdk_x64_linux_hotspot_21.0.13.1_2.tar.gz")
      // Linux does not currently have a way to set the icon on the executable

      // Removes any files that can't be used by the target OS.
      if(enableProguard == 'true'){
        jarTask.set("proguardJarLinux")
      } else {
        jarTask.set("jarLinux")
      }
    }
    register("macM1", Target.MacOs) {
      architecture.set(Target.Architecture.AARCH64)
// You can use the JetBrains Runtime SDK for Java 25 if you need newer language features.
// This needs you to build using Java 25 as the JDK Gradle uses.
//      jdkUrl.set("https://cache-redirector.jetbrains.com/intellij-jbr/jbrsdk-25.0.5.1-osx-aarch64-b635.102.tar.gz")
// Or, if you are using Java 21 to build, you can use a standard Adoptium Java 21 JDK instead.
      jdkUrl.set("https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.13.1%2B2/OpenJDK21U-jdk_aarch64_mac_hotspot_21.0.13.1_2.tar.gz")
      // macOS needs an identifier
      identifier.set("$${project.basic.rootPackage}." + appName)
      // Optional: icon for macOS, as an ICNS file
      macIcon.set(project.file("icons/logo.icns"))
      // Removes any files that can't be used by the target OS.
      if(enableProguard == 'true'){
        jarTask.set("proguardJarMac")
      } else {
        jarTask.set("jarMac")
      }
    }
    register("macX64", Target.MacOs) {
      architecture.set(Target.Architecture.X86_64)
// You can use the JetBrains Runtime SDK for Java 25 if you need newer language features.
// This needs you to build using Java 25 as the JDK Gradle uses.
//      jdkUrl.set("https://cache-redirector.jetbrains.com/intellij-jbr/jbrsdk-25.0.5.1-osx-x64-b635.102.tar.gz")
// Or, if you are using Java 21 to build, you can use a standard Adoptium Java 21 JDK instead.
      jdkUrl.set("https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.13.1%2B2/OpenJDK21U-jdk_x64_mac_hotspot_21.0.13.1_2.tar.gz")
      // macOS needs an identifier
      identifier.set("$${project.basic.rootPackage}." + appName)
      // Optional: icon for macOS, as an ICNS file
      macIcon.set(project.file("icons/logo.icns"))
      // Removes any files that can't be used by the target OS.
      if(enableProguard == 'true'){
        jarTask.set("proguardJarMac")
      } else {
        jarTask.set("jarMac")
      }
    }
    register("winX64", Target.Windows) {
      architecture.set(Target.Architecture.X86_64)
      // Optional: icon for Windows, as a PNG
      icon.set(project.file("icons/logo.png"))
// You can use the JetBrains Runtime SDK for Java 25 if you need newer language features.
// This needs you to build using Java 25 as the JDK Gradle uses.
//      jdkUrl.set("https://cache-redirector.jetbrains.com/intellij-jbr/jbrsdk-25.0.5.1-windows-x64-b635.102.zip")
// Or, if you are using Java 21 to build, you can use a standard Adoptium Java 21 JDK instead.
      jdkUrl.set("https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.13.1%2B2/OpenJDK21U-jdk_x64_windows_hotspot_21.0.13.1_2.zip")
// Uncomment the next line to show a console when the game runs, to print messages.
      //useConsole.set(true)
      // Removes any files that can't be used by the target OS.
      if(enableProguard == 'true'){
        jarTask.set("proguardJarWin")
      } else {
        jarTask.set("jarWin")
      }
    }
  }
}

// Equivalent to the jar task; here for compatibility with gdx-setup.
tasks.register('dist') {
  dependsOn 'jar'
}

distributions {
  main {
    contents {
      into('libs') {
        project.configurations.runtimeClasspath.files.findAll { file ->
          file.getName() != project.tasks.jar.outputs.files.singleFile.name
        }.each { file ->
          exclude file.name
        }
      }
    }
  }
}

startScripts.dependsOn(':lwjgl3:jar')
startScripts.classpath = project.tasks.jar.outputs.files

// Helps if debugging on Linux with an Nvidia GPU.
// This means StartupHelper won't try to restart the JVM, which can prevent debugging.
// This only applies to Gradle tasks, not main methods debugged when launching a main() method directly.
// As a more general solution, set the environment variable __GL_THREADED_OPTIMIZATIONS to 0 globally, on Linux
// machines with Nvidia GPUs where you need to debug LWJGL3 apps and games.
// You can also set __GL_THREADED_OPTIMIZATIONS to 0 in run configurations, which you would need per main() method.
// StartupHelper will still restart the JVM to set this environment variable when run as a distributable JAR, which is
// a good thing for end users. They won't need to ever set the debug-specific environment variable.
tasks.withType(JavaExec.class).configureEach {
  environment("__GL_THREADED_OPTIMIZATIONS", 0)
}

if(enableGraalNative == 'true') {
  apply from: file("nativeimage.gradle")
}
      """.trimIndent()
}
