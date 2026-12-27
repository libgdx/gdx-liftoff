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

package gdx.liftoff.data.files

import gdx.liftoff.data.platforms.Platform

/**
 * Abstraction over reading static generator resources and writing generated project files.
 */
interface IoEnvironment {
  fun readBytes(resourcePath: String): ByteArray

  fun readText(resourcePath: String): String = readBytes(resourcePath).decodeToString()

  fun writeDirectory(path: String)

  fun writeText(
    path: String,
    content: String,
    executable: Boolean = false,
  )

  fun writeBytes(
    path: String,
    bytes: ByteArray,
    executable: Boolean = false,
  )
}

/**
 * Common interface of files generated or copied during project creation.
 */
interface ProjectFile {
  /**
   * Relative path to the project file.
   */
  val path: String

  /**
   * Writes this project file using [env].
   */
  fun save(env: IoEnvironment)
}

/**
 * Represents a directory with source files.
 */
open class SourceDirectory(
  val projectName: String,
  sourcePath: String = path("src", "main", "java"),
) : ProjectFile {
  override val path: String = "$projectName/$sourcePath"

  override fun save(env: IoEnvironment) {
    env.writeDirectory(path)
  }
}

fun path(vararg directories: String) = directories.joinToString(separator = "/")

/**
 * Base class for source files.
 */
open class SourceFile private constructor(
  val content: String,
  override val path: String,
) : ProjectFile {
  /**
   * @param content content of the source file.
   * @param projectName name of the project to which the file should be appended. Optional.
   * @param sourceFolderPath path of the source in the selected project. Defaults to "src/main/java".
   * @param packageName name of the package of the source file. Optional.
   * @param fileName name of the source file. For example, "Content.java".
   */
  constructor(
    content: String,
    projectName: String,
    sourceFolderPath: String = path("src", "main", "java"),
    packageName: String,
    fileName: String,
  ) :
    this(content, toRelativePath(projectName, sourceFolderPath, packageName, fileName))

  /**
   * @param content content of the source file.
   * @param projectName name of the project to which the file should be appended. Optional.
   * @param fileName name of the source file. For example, "Content.java".
   */
  constructor(content: String, projectName: String, fileName: String) :
    this(
      content,
      if (projectName.isBlank()) {
        fileName
      } else {
        path(projectName, fileName)
      },
    )

  override fun save(env: IoEnvironment) {
    env.writeText(path, content)
  }
}

fun toRelativePath(
  projectName: String,
  sourceFolderPath: String,
  packageName: String,
  fileName: String,
): String {
  if (projectName.isEmpty() && sourceFolderPath.isEmpty() && packageName.isEmpty()) {
    return fileName
  }
  return "${if (projectName.isNotBlank()) {
    "$projectName/"
  } else {
    ""
  }}$sourceFolderPath/${if (packageName.isNotBlank()) {
    packageName.replace('.', '/') + "/"
  } else {
    ""
  }}$fileName"
}

/**
 * Base class for copied project resources.
 */
open class CopiedFile private constructor(
  override val path: String,
  val original: String,
  val executable: Boolean = false,
) : ProjectFile {
  /**
   * @param projectName name of the project which should contain the file.
   * @param path relative path inside the project with the exact file location.
   * @param original internal path to the resource.
   * @param executable true if the generated file should have executable permissions.
   */
  constructor(projectName: String = "", path: String, original: String, executable: Boolean = false) :
    this(
      if (projectName.isNotEmpty()) {
        "$projectName/"
      } else {
        ""
      } + path,
      original,
      executable,
    )

  override fun save(env: IoEnvironment) {
    env.writeBytes(path, env.readBytes(original), executable)
  }
}

/**
 * Copied project resource with literal string substitution applied before saving.
 */
class ReplacedContentFile(
  projectName: String = "",
  path: String,
  original: String,
  private val replaceMap: Map<String, String>,
  executable: Boolean = false,
) : CopiedFile(
    projectName,
    path,
    original,
    executable,
  ) {
  override fun save(env: IoEnvironment) {
    var content = env.readText(original)
    replaceMap.forEach { (from, to) -> content = content.replace(from, to) }
    env.writeText(path, content, executable)
  }
}

/**
 * Saves gradle.properties file.
 */
class PropertiesFile(
  val properties: Map<String, String>,
  val prepend: String,
) : ProjectFile {
  override val path = "gradle.properties"

  override fun save(env: IoEnvironment) {
    val content = prepend + properties.map { it.key + "=" + it.value }.joinToString(separator = "\n", postfix = "\n")
    env.writeText(path, content)
  }
}

/**
 * Creates settings.gradle file.
 */
class SettingsFile(
  val platforms: Iterable<Platform>,
) : ProjectFile {
  override val path = "settings.gradle"

  override fun save(env: IoEnvironment) {
    val content =
      platforms.joinToString(
        prefix =
          """plugins {
  // Applies the foojay-resolver plugin to allow automatic download of JDKs.
  id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
// A list of which subprojects to load as part of the same larger project.
// You can remove Strings from the list and reload the Gradle project
// if you want to temporarily disable a subproject.
include """,
        separator = ", ",
        postfix = "\n",
      ) { "'${it.id}'" }
    env.writeText(path, content)
  }
}
