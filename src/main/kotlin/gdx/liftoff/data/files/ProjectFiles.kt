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

import com.badlogic.gdx.Files
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.files.FileHandle
import gdx.liftoff.data.platforms.Platform

/**
 * Common interface of files generated or copied during project creation.
 */
interface ProjectFile {
  /**
   * Relative path to the project file.
   */
  val path: String

  /**
   * Saves the file at the chosen location.
   * @param destination project root folder.
   */
  fun save(destination: FileHandle)
}

/**
 * Represents a directory with source files.
 */
open class SourceDirectory(
  val projectName: String,
  sourcePath: String = path("src", "main", "java"),
) : ProjectFile {
  override val path: String = "$projectName/$sourcePath"

  override fun save(destination: FileHandle) {
    destination.child(path).mkdirs()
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

  override fun save(destination: FileHandle) {
    destination.child(path).writeString(content, false, "UTF-8")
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
  val fileType: Files.FileType,
) : ProjectFile {
  /**
   * @param projectName name of the project which should contain the file.
   * @param path relative path inside the project with the exact file location.
   * @param original internal path to the resource.
   */
  constructor(projectName: String = "", path: String, original: String, fileType: Files.FileType = Files.FileType.Internal) :
    this(
      if (projectName.isNotEmpty()) {
        "$projectName/"
      } else {
        ""
      } + path,
      original,
      fileType,
    )

  override fun save(destination: FileHandle) {
    Gdx.files.getFileHandle(original, fileType).copyTo(destination.child(path))
  }
}

/**
 * Copied project resource with literal string substitution applied before saving.
 */
class ReplacedContentFile(
  projectName: String = "",
  path: String,
  original: String,
  fileType: Files.FileType = Files.FileType.Internal,
  private val replaceMap: Map<String, String>,
) : CopiedFile(
    projectName,
    path,
    original,
    fileType,
  ) {
  override fun save(destination: FileHandle) {
    var input = Gdx.files.getFileHandle(original, fileType).readString("UTF-8")
    replaceMap.forEach { (t, u) -> input = input.replace(t, u) }
    destination.child(path).writeString(input, false, "UTF-8")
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

  override fun save(destination: FileHandle) {
    val content = prepend + properties.map { it.key + "=" + it.value }.joinToString(separator = "\n", postfix = "\n")
    destination.child(path).writeString(content, false, "UTF-8")
  }
}

/**
 * Creates settings.gradle file.
 */
class SettingsFile(
  val platforms: Iterable<Platform>,
) : ProjectFile {
  override val path = "settings.gradle"

  override fun save(destination: FileHandle) {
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
    destination.child(path).writeString(content, false, "UTF-8")
  }
}
