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

package gdx.liftoff.data.files.gradle

import gdx.liftoff.data.platforms.Android
import gdx.liftoff.data.platforms.TeaVM
import gdx.liftoff.data.project.Project

/**
 * Gradle file of the root project. Manages build script and global settings.
 */
class RootGradleFile(
  val project: Project,
) : GradleFile("") {
  val plugins = mutableSetOf<String>()
  private val buildRepositories = mutableSetOf<String>()

  init {
    buildRepositories.add("mavenCentral()")
    buildRepositories.add("gradlePluginPortal()")
    buildRepositories.add("mavenLocal()")
    buildRepositories.add("google()")
    buildRepositories.add("maven { url = 'https://central.sonatype.com/repository/maven-snapshots/' }")
  }

  override fun getContent(): String =
    """buildscript {
  repositories {
${buildRepositories.joinToString(separator = "\n") { "    $it" }}
  }
  dependencies {
${joinDependencies(buildDependencies, type = "classpath", indent = "    ")}
  }
}

allprojects {
  apply plugin: 'eclipse'
  apply plugin: 'idea'

  // This allows you to "Build and run using IntelliJ IDEA", an option in IDEA's Settings.
  idea {
    module {
      outputDir = file('build/classes/java/main')
      testOutputDir = file('build/classes/java/test')
    }
  }
}

configure(subprojects${if (project.hasPlatform(Android.ID)) {
      " - project(':android')"
    } else {
      ""
    }}) {
${plugins.joinToString(separator = "\n") { "  apply plugin: '$it'" }}
  java.sourceCompatibility = ${project.advanced.javaVersion}
  java.targetCompatibility = ${project.advanced.javaVersion}

  // From https://web.archive.org/web/20240901085440/https://lyze.dev/2021/04/29/libGDX-Internal-Assets-List/
  // The article can be helpful when using assets.txt in your project.
  tasks.register('generateAssetList') {
    inputs.dir("${'$'}{project.rootDir}/assets/")
    // projectFolder/assets
    File assetsFolder = new File("${'$'}{project.rootDir}/assets/")
    // projectFolder/assets/assets.txt
    File assetsFile = new File(assetsFolder, "assets.txt")
    // delete that file in case we've already created it
    assetsFile.delete()

    // iterate through all files inside that folder
    // convert it to a relative path
    // and append it to the file assets.txt
    fileTree(assetsFolder).collect { assetsFolder.relativePath(it) }.sort().each {
      assetsFile.append(it + "\n")
    }
  }
  processResources.dependsOn 'generateAssetList'

  compileJava {
    options.incremental = true
  }${if (plugins.contains("kotlin")) {
      """
  compileKotlin.compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_${
        if (project.advanced.javaVersion.removePrefix("1.") == "8") {
          "1_8"
        } else {
          project.advanced.javaVersion.removePrefix("1.")
        }})
  compileTestKotlin.compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_${
        if (project.advanced.javaVersion.removePrefix("1.") == "8") {
          "1_8"
        } else {
          project.advanced.javaVersion.removePrefix("1.")
        }})
  """
    } else {
      ""
    }}
}

subprojects {
  version = "${'$'}projectVersion"
  ext.appName = '${project.basic.name}'
  repositories {
    mavenCentral()
    // You may want to remove the following line if you have errors downloading dependencies.
    mavenLocal()
    maven { url = 'https://central.sonatype.com/repository/maven-snapshots/' }
    maven { url = 'https://jitpack.io' }${
      if (project.hasPlatform(TeaVM.ID)) {
        "\n    maven { url = 'https://teavm.org/maven/repository/' }"
      } else {
        ""
      }}
  }
}

eclipse.project.name = '${project.basic.name}' + '-parent'
"""
}
