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

package gdx.liftoff.data.project

import com.badlogic.gdx.files.FileHandle
import gdx.liftoff.config.Configuration
import gdx.liftoff.data.languages.Language
import gdx.liftoff.data.libraries.Library
import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

/** Stores data represented by the main view over the settings section. */
data class BasicProjectData(
  val name: String,
  val rootPackage: String,
  val mainClass: String,
  val destination: FileHandle,
  val androidSdk: FileHandle,
)

/** Stores data represented by the advanced settings view. */
data class AdvancedProjectData(
  val version: String,
  val gdxVersion: String,
  val javaVersion: String,
  val gwtPluginVersion: String,
  val serverJavaVersion: String,
  val desktopJavaVersion: String,
  // Templates might force skin generation.
  var generateSkin: Boolean,
  val generateReadme: Boolean,
  val gradleTasks: MutableList<String>,
  val generateEditorConfig: Boolean = true,
  val indentSize: Int = 4,
  val requiresGL30: Boolean = false,
) {
  /**
   * Currently hard-coded to 36, since AndroidX 1.17.0 requires that at minimum, and that seems to be used automatically now.
   */
  val androidSdkVersion: String = "36"

  /**
   * Keep this on 9.3.3 for now! This is what libGDX will use in the version after 1.14.2 .
   */
  val androidPluginVersion: String = "9.3.3"

  /**
   * Should be updated as Android's latest desugaring library updates, but must always be a version that works
   * with the currently-used Android Plugin Version (above).
   */
  val androidDesugaringLibraryVersion: String = "2.1.5"

  /**
   * Should match the recommended/tested by the libGDX version, but it's usually safe to upgrade to latest versions to keep up with iOS changes.
   */
  val robovmVersion: String = "3.0.1" // this was "2.3.26" with libGDX 1.14.2

  /**
   * Will be set to 2.11.0 if using a Java version of at least 8; otherwise adapts to what the libGDX version uses.
   */
  val gwtVersion: String = when {
    Configuration.parseJavaVersion(javaVersion) >= 8.0 || gdxVersion.startsWith("1.13.") -> "2.11.0"
    gdxVersion.length == 5 && gdxVersion[4] != '9' -> {
      if (gdxVersion[4] < '5') "2.6.1" else "2.8.0"
    }
    else -> "2.8.2"
  }

  /**
   * Version of xpenatan's TeaVM backend.
   */
  val gdxTeaVMVersion: String = when (gdxVersion) {
    // 1.2.1 depends on libGDX 1.13.5, 1.2.0 keeps dep at 1.13.1, and 1.7.1 should be compatible with 1.14.2 and newer.
    "1.14.0" -> "1.5.6"
    "1.13.5" -> "1.2.1"
    "1.13.1" -> "1.2.0"
    else -> "1.7.1"
  }
}

/** Stores alternative JVM languages data. */
data class LanguagesData(
  val list: MutableList<Language>,
  val versions: Map<String, String>,
) {
  fun getVersion(id: String): String = versions[id] ?: ""

  inline fun <reified T : Language> addIfMissing() {
    if (list.any { it is T }) return
    val `class`: KClass<T> = T::class
    list.add(`class`.objectInstance ?: `class`.primaryConstructor!!.call())
  }
}

/** Stores selected project dependencies. */
data class ExtensionsData(
  val officialExtensions: List<Library>,
  val thirdPartyExtensions: List<Library>,
) {
  private val ids: Set<String> = (officialExtensions + thirdPartyExtensions).map(Library::id).toSet()

  fun isSelected(id: String): Boolean = id in ids
}
