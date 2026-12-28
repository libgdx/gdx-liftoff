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
import gdx.liftoff.data.libraries.Library
import gdx.liftoff.data.platforms.Assets
import gdx.liftoff.data.platforms.Core
import gdx.liftoff.data.platforms.Platform
import gdx.liftoff.data.project.AdvancedProjectData
import gdx.liftoff.data.project.BasicProjectData
import gdx.liftoff.data.project.ExtensionsData
import gdx.liftoff.data.project.LanguagesData
import gdx.liftoff.data.project.Project
import gdx.liftoff.generator.ProjectValidator
import org.teavm.jso.JSBody
import org.teavm.jso.JSExport
import org.teavm.jso.JSFunctor
import org.teavm.jso.JSObject
import org.teavm.jso.JSProperty
import org.teavm.jso.typedarrays.Int8Array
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

interface JsCatalogOption : JSObject {
  @get:JSProperty
  @set:JSProperty
  var id: String

  @get:JSProperty
  @set:JSProperty
  var label: String

  @get:JSProperty
  @set:JSProperty
  var description: String
}

interface JsPlatformOption : JsCatalogOption {
  @get:JSProperty
  @set:JSProperty
  var order: Int

  @get:JSProperty
  @set:JSProperty
  var isStandard: Boolean

  @get:JSProperty
  @set:JSProperty
  var required: Boolean
}

interface JsLanguageOption : JsCatalogOption {
  @get:JSProperty
  @set:JSProperty
  var version: String
}

interface JsLibraryOption : JsCatalogOption {
  @get:JSProperty
  @set:JSProperty
  var name: String

  @get:JSProperty
  @set:JSProperty
  var group: String

  @get:JSProperty
  @set:JSProperty
  var version: String

  @get:JSProperty
  @set:JSProperty
  var url: String

  @get:JSProperty
  @set:JSProperty
  var official: Boolean
}

interface JsTemplateOption : JsCatalogOption

interface JsProjectDefaults : JSObject {
  @get:JSProperty
  @set:JSProperty
  var name: String

  @get:JSProperty
  @set:JSProperty
  var rootPackage: String

  @get:JSProperty
  @set:JSProperty
  var mainClass: String

  @get:JSProperty
  @set:JSProperty
  var androidSdk: String

  @get:JSProperty
  @set:JSProperty
  var platforms: Array<String>

  @get:JSProperty
  @set:JSProperty
  var languages: Array<String>

  @get:JSProperty
  @set:JSProperty
  var languageVersionKeys: Array<String>

  @get:JSProperty
  @set:JSProperty
  var languageVersionValues: Array<String>

  @get:JSProperty
  @set:JSProperty
  var officialExtensions: Array<String>

  @get:JSProperty
  @set:JSProperty
  var thirdPartyExtensions: Array<String>

  @get:JSProperty
  @set:JSProperty
  var template: String

  @get:JSProperty
  @set:JSProperty
  var version: String

  @get:JSProperty
  @set:JSProperty
  var gdxVersion: String

  @get:JSProperty
  @set:JSProperty
  var javaVersion: String

  @get:JSProperty
  @set:JSProperty
  var gwtPluginVersion: String

  @get:JSProperty
  @set:JSProperty
  var serverJavaVersion: String

  @get:JSProperty
  @set:JSProperty
  var desktopJavaVersion: String

  @get:JSProperty
  @set:JSProperty
  var generateSkin: Boolean

  @get:JSProperty
  @set:JSProperty
  var generateReadme: Boolean

  @get:JSProperty
  @set:JSProperty
  var generateEditorConfig: Boolean

  @get:JSProperty
  @set:JSProperty
  var indentSize: Int

  @get:JSProperty
  @set:JSProperty
  var requiresGL30: Boolean

  @get:JSProperty
  @set:JSProperty
  var includeGradleWrapper: Boolean

  @get:JSProperty
  @set:JSProperty
  var gradleTasks: Array<String>
}

interface JsCatalog : JSObject {
  @get:JSProperty
  @set:JSProperty
  var defaults: JsProjectDefaults

  @get:JSProperty
  @set:JSProperty
  var platforms: Array<JsPlatformOption>

  @get:JSProperty
  @set:JSProperty
  var languages: Array<JsLanguageOption>

  @get:JSProperty
  @set:JSProperty
  var officialExtensions: Array<JsLibraryOption>

  @get:JSProperty
  @set:JSProperty
  var thirdPartyExtensions: Array<JsLibraryOption>

  @get:JSProperty
  @set:JSProperty
  var templates: Array<JsTemplateOption>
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
  fun getCatalog(): JsCatalog {
    val defaults = newJsObject<JsProjectDefaults>()
    defaults.name = "YourProjectName"
    defaults.rootPackage = "io.github.some_example_name"
    defaults.mainClass = "Main"
    defaults.androidSdk = ""
    defaults.platforms = arrayOf(Core.ID, "lwjgl3")
    defaults.languages = emptyArray()
    defaults.languageVersionKeys = Listing.languages.map { it.id }.toTypedArray()
    defaults.languageVersionValues = Listing.languages.map { it.version }.toTypedArray()
    defaults.officialExtensions = emptyArray()
    defaults.thirdPartyExtensions = emptyArray()
    defaults.template = "classic"
    defaults.version = "1.0.0"
    defaults.gdxVersion = Configuration.GDX_VERSION
    defaults.javaVersion = "8"
    defaults.gwtPluginVersion = "2.2.7"
    defaults.serverJavaVersion = "8"
    defaults.desktopJavaVersion = "8"
    defaults.generateSkin = false
    defaults.generateReadme = true
    defaults.generateEditorConfig = true
    defaults.indentSize = 4
    defaults.requiresGL30 = false
    defaults.includeGradleWrapper = true
    defaults.gradleTasks = emptyArray()

    val platforms =
      Listing.platforms
        .filter { it.id != Assets.ID }
        .sortedBy { it.order }
        .map { platform ->
          newJsObject<JsPlatformOption>().apply {
            id = platform.id
            label = platform.id
            description = platform.description
            order = platform.order
            isStandard = platform.isStandard
            required = platform.id == Core.ID
          }
        }.toTypedArray()

    val languages =
      Listing.languages
        .map { lang ->
          newJsObject<JsLanguageOption>().apply {
            id = lang.id
            label = lang.id
            description = ""
            version = lang.version
          }
        }.toTypedArray()

    val officialExtensions =
      Listing.officialLibraries.map { toLibraryOption(it) }.toTypedArray()

    val thirdPartyExtensions =
      Listing.unofficialLibraries.map { toLibraryOption(it) }.toTypedArray()

    val templates =
      Listing.templates
        .map { tmpl ->
          newJsObject<JsTemplateOption>().apply {
            id = tmpl.id
            label = tmpl.id
            description = tmpl.description
          }
        }.toTypedArray()

    return newJsObject<JsCatalog>().apply {
      this.defaults = defaults
      this.platforms = platforms
      this.languages = languages
      this.officialExtensions = officialExtensions
      this.thirdPartyExtensions = thirdPartyExtensions
      this.templates = templates
    }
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

  private fun toLibraryOption(lib: Library): JsLibraryOption =
    newJsObject<JsLibraryOption>().apply {
      id = lib.id
      label = lib.name
      description = ""
      name = lib.name
      group = lib.group
      version = lib.version
      url = lib.url
      official = lib.official
    }

  @Suppress("UNCHECKED_CAST")
  private fun <T : JSObject> newJsObject(): T = createRawJsObject() as T

  @JvmStatic
  @JSBody(script = "return {};")
  private external fun createRawJsObject(): JSObject

  private fun toByteArray(array: Uint8Array?): ByteArray {
    if (array == null) return ByteArray(0)
    return Int8Array(array.buffer, array.byteOffset, array.byteLength).copyToJavaArray()
  }

  private fun toUint8Array(bytes: ByteArray): Uint8Array = Uint8Array(bytes.size).apply { set(bytes) }
}
