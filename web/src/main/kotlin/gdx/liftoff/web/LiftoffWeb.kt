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

package gdx.liftoff.web

import gdx.liftoff.Listing
import gdx.liftoff.config.Configuration
import gdx.liftoff.data.files.IoEnvironment
import gdx.liftoff.data.platforms.Assets
import gdx.liftoff.data.platforms.Core
import gdx.liftoff.data.platforms.Platform
import gdx.liftoff.data.project.AdvancedProjectData
import gdx.liftoff.data.project.BasicProjectData
import gdx.liftoff.data.project.ExtensionsData
import gdx.liftoff.data.project.LanguagesData
import gdx.liftoff.data.project.Project
import gdx.liftoff.generator.ProjectValidator
import org.teavm.jso.JSExport
import org.teavm.jso.JSFunctor
import org.teavm.jso.JSObject
import org.teavm.jso.JSProperty
import org.teavm.jso.typedarrays.Uint8Array

@JSFunctor
interface JsResourceReader : JSObject {
  fun read(resourcePath: String): Uint8Array?
}

@JSFunctor
interface JsEntryWriter : JSObject {
  fun write(
    path: String,
    kind: String,
    text: String?,
    bytes: Uint8Array?,
    executable: Boolean,
  )
}

interface JsProjectConfig : JSObject {
  @get:JSProperty
  val name: String

  @get:JSProperty
  val rootPackage: String

  @get:JSProperty
  val mainClass: String

  @get:JSProperty
  val androidSdk: String

  @get:JSProperty
  val platforms: Array<String>

  @get:JSProperty
  val languages: Array<String>

  @get:JSProperty
  val languageVersionKeys: Array<String>

  @get:JSProperty
  val languageVersionValues: Array<String>

  @get:JSProperty
  val officialExtensions: Array<String>

  @get:JSProperty
  val thirdPartyExtensions: Array<String>

  @get:JSProperty
  val template: String

  @get:JSProperty
  val version: String

  @get:JSProperty
  val gdxVersion: String

  @get:JSProperty
  val javaVersion: String

  @get:JSProperty
  val gwtPluginVersion: String

  @get:JSProperty
  val serverJavaVersion: String

  @get:JSProperty
  val desktopJavaVersion: String

  @get:JSProperty
  val generateSkin: Boolean

  @get:JSProperty
  val generateReadme: Boolean

  @get:JSProperty
  val generateEditorConfig: Boolean

  @get:JSProperty
  val indentSize: Int

  @get:JSProperty
  val requiresGL30: Boolean

  @get:JSProperty
  val includeGradleWrapper: Boolean

  @get:JSProperty
  val gradleTasks: Array<String>
}

object LiftoffWeb {
  @JvmStatic
  @JSExport
  fun isValidProjectName(input: String?): Boolean = ProjectValidator.isValidProjectName(input)

  @JvmStatic
  @JSExport
  fun isValidPackageName(input: String?): Boolean = ProjectValidator.isValidPackageName(input)

  @JvmStatic
  @JSExport
  fun isValidClassName(input: String?): Boolean = ProjectValidator.isValidClassName(input)

  @JvmStatic
  @JSExport
  fun getCatalogJson(): String {
    val sb = StringBuilder(16384)
    sb.append('{')

    sb.append("\"defaults\":{")
    sb.append("\"name\":\"YourProjectName\",")
    sb.append("\"rootPackage\":\"io.github.some_example_name\",")
    sb.append("\"mainClass\":\"Main\",")
    sb.append("\"androidSdk\":\"\",")
    sb.append("\"platforms\":[\"core\",\"lwjgl3\"],")
    sb.append("\"languages\":[],")
    sb.append("\"languageVersions\":{")
    Listing.languages.forEachIndexed { idx, lang ->
      if (idx > 0) sb.append(',')
      sb.append('"').append(escapeJson(lang.id)).append("\":\"")
      sb.append(escapeJson(lang.version)).append('"')
    }
    sb.append("},")
    sb.append("\"officialExtensions\":[],")
    sb.append("\"thirdPartyExtensions\":[],")
    sb.append("\"template\":\"classic\",")
    sb.append("\"version\":\"1.0.0\",")
    sb.append("\"gdxVersion\":\"").append(escapeJson(Configuration.GDX_VERSION)).append("\",")
    sb.append("\"javaVersion\":\"8\",")
    sb.append("\"gwtPluginVersion\":\"2.2.7\",")
    sb.append("\"serverJavaVersion\":\"8\",")
    sb.append("\"desktopJavaVersion\":\"8\",")
    sb.append("\"generateSkin\":false,")
    sb.append("\"generateReadme\":true,")
    sb.append("\"generateEditorConfig\":true,")
    sb.append("\"indentSize\":4,")
    sb.append("\"requiresGL30\":false,")
    sb.append("\"includeGradleWrapper\":true,")
    sb.append("\"gradleTasks\":[]")
    sb.append("},")

    sb.append("\"platforms\":[")
    Listing.platforms
      .filter { it.id != Assets.ID }
      .sortedBy { it.order }
      .forEachIndexed { idx, platform ->
        if (idx > 0) sb.append(',')
        sb.append('{')
        sb.append("\"id\":\"").append(escapeJson(platform.id)).append("\",")
        sb.append("\"description\":\"").append(escapeJson(platform.description)).append("\",")
        sb.append("\"order\":").append(platform.order).append(',')
        sb.append("\"isStandard\":").append(platform.isStandard)
        sb.append('}')
      }
    sb.append("],")

    sb.append("\"languages\":[")
    Listing.languages.forEachIndexed { idx, lang ->
      if (idx > 0) sb.append(',')
      sb.append('{')
      sb.append("\"id\":\"").append(escapeJson(lang.id)).append("\",")
      sb.append("\"version\":\"").append(escapeJson(lang.version)).append('"')
      sb.append('}')
    }
    sb.append("],")

    sb.append("\"officialExtensions\":[")
    Listing.officialLibraries.forEachIndexed { idx, lib ->
      if (idx > 0) sb.append(',')
      appendLibraryJson(sb, lib)
    }
    sb.append("],")

    sb.append("\"thirdPartyExtensions\":[")
    Listing.unofficialLibraries.forEachIndexed { idx, lib ->
      if (idx > 0) sb.append(',')
      appendLibraryJson(sb, lib)
    }
    sb.append("],")

    sb.append("\"templates\":[")
    Listing.templates.forEachIndexed { idx, tmpl ->
      if (idx > 0) sb.append(',')
      sb.append('{')
      sb.append("\"id\":\"").append(escapeJson(tmpl.id)).append("\",")
      sb.append("\"description\":\"").append(escapeJson(tmpl.description)).append('"')
      sb.append('}')
    }
    sb.append("]}")

    return sb.toString()
  }

  @JvmStatic
  @JSExport
  fun runProject(
    config: JsProjectConfig,
    readResource: JsResourceReader,
    writeEntry: JsEntryWriter,
  ): Array<String> {
    val basicData =
      BasicProjectData(
        name = config.name,
        rootPackage = config.rootPackage,
        mainClass = config.mainClass,
        androidSdk = config.androidSdk,
      )

    val advancedData =
      AdvancedProjectData(
        version = config.version,
        gdxVersion = config.gdxVersion,
        javaVersion = config.javaVersion,
        gwtPluginVersion = config.gwtPluginVersion,
        serverJavaVersion = config.serverJavaVersion,
        desktopJavaVersion = config.desktopJavaVersion,
        generateSkin = config.generateSkin,
        generateReadme = config.generateReadme,
        gradleTasks = config.gradleTasks.toMutableList(),
        generateEditorConfig = config.generateEditorConfig,
        indentSize = config.indentSize,
        requiresGL30 = config.requiresGL30,
      )

    val platforms = LinkedHashMap<String, Platform>()
    for (id in config.platforms) {
      if (id != Assets.ID) {
        Listing.platformsByName[id]?.let { platforms[id] = it }
      }
    }
    if (!platforms.containsKey(Core.ID)) {
      Listing.platformsByName[Core.ID]?.let { platforms[Core.ID] = it }
    }

    val versionMap = LinkedHashMap<String, String>(Listing.languageVersions)
    val keys = config.languageVersionKeys
    val values = config.languageVersionValues
    val count = minOf(keys.size, values.size)
    for (i in 0 until count) {
      versionMap[keys[i]] = values[i]
    }
    val languagesData =
      LanguagesData(
        list = Listing.chooseLanguages(config.languages.toList()),
        versions = versionMap,
      )

    val extensionsData =
      ExtensionsData(
        officialExtensions = Listing.chooseOfficialLibraries(config.officialExtensions.toList()),
        thirdPartyExtensions = Listing.chooseUnofficialLibraries(config.thirdPartyExtensions.toList()),
      )

    val template = Listing.templatesByName[config.template] ?: Listing.templates[0]

    val project =
      Project(
        basic = basicData,
        platforms = platforms,
        advanced = advancedData,
        languages = languagesData,
        extensions = extensionsData,
        template = template,
      )

    val env =
      object : IoEnvironment {
        override fun readBytes(resourcePath: String): ByteArray = toByteArray(readResource.read(resourcePath))

        override fun writeDirectory(path: String) {
          writeEntry.write(path, "dir", null, null, false)
        }

        override fun writeText(
          path: String,
          content: String,
          executable: Boolean,
        ) {
          writeEntry.write(path, "text", content, null, executable)
        }

        override fun writeBytes(
          path: String,
          bytes: ByteArray,
          executable: Boolean,
        ) {
          writeEntry.write(path, "binary", null, toUint8Array(bytes), executable)
        }
      }

    project.save(env, config.includeGradleWrapper)
    return project.getAlertCodes().toTypedArray()
  }

  private fun appendLibraryJson(
    sb: StringBuilder,
    lib: gdx.liftoff.data.libraries.Library,
  ) {
    sb.append('{')
    sb.append("\"id\":\"").append(escapeJson(lib.id)).append("\",")
    sb.append("\"name\":\"").append(escapeJson(lib.name)).append("\",")
    sb.append("\"group\":\"").append(escapeJson(lib.group)).append("\",")
    sb.append("\"version\":\"").append(escapeJson(lib.version)).append("\",")
    sb.append("\"url\":\"").append(escapeJson(lib.url)).append("\",")
    sb.append("\"official\":").append(lib.official)
    sb.append('}')
  }

  private fun escapeJson(value: String): String {
    val sb = StringBuilder(value.length)
    for (ch in value) {
      when (ch) {
        '"' -> sb.append("\\\"")
        '\\' -> sb.append("\\\\")
        '\b' -> sb.append("\\b")
        '\u000C' -> sb.append("\\f")
        '\n' -> sb.append("\\n")
        '\r' -> sb.append("\\r")
        '\t' -> sb.append("\\t")
        else -> {
          if (ch.code < 0x20) {
            sb.append("\\u")
            val hex = ch.code.toString(16).padStart(4, '0')
            sb.append(hex)
          } else {
            sb.append(ch)
          }
        }
      }
    }
    return sb.toString()
  }

  private fun toByteArray(array: Uint8Array?): ByteArray {
    if (array == null) return ByteArray(0)
    val len = array.length
    val out = ByteArray(len)
    for (i in 0 until len) {
      out[i] = array[i].toByte()
    }
    return out
  }

  private fun toUint8Array(bytes: ByteArray): Uint8Array {
    val out = Uint8Array(bytes.size)
    for (i in bytes.indices) {
      out[i] = (bytes[i].toInt() and 0xFF).toShort()
    }
    return out
  }
}
