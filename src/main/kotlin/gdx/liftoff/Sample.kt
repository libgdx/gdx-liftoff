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

@file:JvmName("Sample")

package gdx.liftoff

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Version
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Files
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.utils.GdxNativesLoader
import gdx.liftoff.config.Configuration
import gdx.liftoff.data.languages.Java
import gdx.liftoff.data.languages.Kotlin
import gdx.liftoff.data.languages.Language
import gdx.liftoff.data.libraries.Library
import gdx.liftoff.data.libraries.official.Box2D
import gdx.liftoff.data.libraries.official.Box2DLights
import gdx.liftoff.data.libraries.official.Freetype
import gdx.liftoff.data.libraries.unofficial.Formic
import gdx.liftoff.data.libraries.unofficial.KtxRepository
import gdx.liftoff.data.libraries.unofficial.RegExodus
import gdx.liftoff.data.libraries.unofficial.ShapeDrawer
import gdx.liftoff.data.libraries.unofficial.Stripe
import gdx.liftoff.data.libraries.unofficial.TenPatch
import gdx.liftoff.data.platforms.Android
import gdx.liftoff.data.platforms.Core
import gdx.liftoff.data.platforms.GWT
import gdx.liftoff.data.platforms.Headless
import gdx.liftoff.data.platforms.IOS
import gdx.liftoff.data.platforms.Lwjgl3
import gdx.liftoff.data.platforms.Platform
import gdx.liftoff.data.platforms.TeaVM
import gdx.liftoff.data.project.AdvancedProjectData
import gdx.liftoff.data.project.BasicProjectData
import gdx.liftoff.data.project.ExtensionsData
import gdx.liftoff.data.project.LanguagesData
import gdx.liftoff.data.project.Project
import gdx.liftoff.data.project.ProjectLogger
import gdx.liftoff.data.templates.Template
import gdx.liftoff.data.templates.official.ClassicTemplate
import gdx.liftoff.data.templates.official.KotlinClassicTemplate
import gdx.liftoff.data.templates.unofficial.KtxTemplate
import gdx.liftoff.ui.UserData
import java.io.File
import java.util.Optional
import kotlin.system.exitProcess

/** Determines which platforms, extensions, templates, etc. are used by the project generator. */
enum class Preset {
  /** Includes the LWJGL3, Android, iOS, and TeaVM platforms, using Java, with the Classic template. */
  DEFAULT {
    override val projectName: String = "gdx-liftoff-demo"
    override val rootPackage: String = "gdx.liftoff"
    override val platforms: List<Platform> = listOf(Core(), Lwjgl3(), Android(), IOS(), TeaVM())
    override val languages: List<Language> = emptyList()
    override val officialExtensions: Optional<List<Library>> = Optional.empty()
    override val thirdPartyExtensions: List<Library> = emptyList()
    override val template: Template = ClassicTemplate()
    override val addSkin: Boolean = false
  },

  /** Includes the LWJGL3, Android, and TeaVM platforms, using Kotlin. Uses the Kotlin Classic template. */
  KOTLIN {
    override val projectName: String = "gdx-liftoff-demo-kotlin"
    override val rootPackage: String = "gdx.liftoff"
    override val platforms: List<Platform> = listOf(Core(), Lwjgl3(), Android(), IOS(), TeaVM())
    override val languages: List<Language> = listOf(Kotlin)
    override val officialExtensions: Optional<List<Library>> = Optional.empty()
    override val thirdPartyExtensions: List<Library> = emptyList()
    override val template: Template = KotlinClassicTemplate()
    override val addSkin: Boolean = false
  },

  /** Includes the official platforms supporting Kotlin. Uses a KTX template. */
  KTX {
    override val projectName: String = "ktx-demo"
    override val rootPackage: String = "ktx.demo"
    override val platforms: List<Platform> = listOf(Core(), Lwjgl3(), Android(), IOS())
    override val languages: List<Language> = listOf(Kotlin)
    override val officialExtensions: Optional<List<Library>> = Optional.empty()
    override val thirdPartyExtensions: List<Library> = Listing.unofficialLibraries.filter { library -> !library.official && library.repository == KtxRepository }
    override val template: Template = KtxTemplate()
    override val addSkin: Boolean = false
  },

  /** Includes the official platforms supporting Kotlin, as well as TeaVM. Omits unsupported KTX modules. */
  KTX_WEB {
    override val projectName: String = "ktx-demo-web"
    override val rootPackage: String = "ktx.demo"
    override val platforms: List<Platform> = listOf(Core(), Lwjgl3(), Android(), TeaVM())
    override val languages: List<Language> = listOf(Kotlin)
    override val officialExtensions: Optional<List<Library>> = Optional.empty()
    override val thirdPartyExtensions: List<Library> = Listing.unofficialLibraries.filter { library: Library ->
      !library.official &&
        library.repository == KtxRepository &&
        !library.id.endsWith("Async") &&
        listOf("artemis", "script").all { it !in library.id.lowercase() }
    }
    override val template: Template = KtxTemplate()
    override val addSkin: Boolean = false
  },

  /** Includes Android and LWJGL3 projects, meant for users developing on Android devices.
   * Also includes Box2D, Box2D-Lights, GDX-Freetype, ShapeDrawer, TenPatch, and Stripe. */
  ANDROID_DEVICE {
    override val projectName: String = "gdx-android-device-demo"
    override val rootPackage: String = "gdx.android"
    override val platforms: List<Platform> = listOf(Core(), Lwjgl3(), Android())
    override val languages: List<Language> = emptyList()
    override val officialExtensions: Optional<List<Library>> = Optional.of(listOf(Box2D(), Box2DLights(), Freetype()))
    override val thirdPartyExtensions: List<Library> = listOf(ShapeDrawer(), TenPatch(), Stripe())
    override val template: Template = ClassicTemplate()
  },

  /** Includes GWT and LWJGL3 projects, meant for users developing an HTML game that can also be played offline.
   * Also includes Box2D, ShapeDrawer, TenPatch, Stripe, Formic, and RegExodus. */
  GWT {
    override val projectName: String = "gdx-gwt-demo"
    override val rootPackage: String = "gdx.gwt"
    override val platforms: List<Platform> = listOf(Core(), Lwjgl3(), GWT())
    override val languages: List<Language> = emptyList()
    override val officialExtensions: Optional<List<Library>> = Optional.of(listOf(Box2D()))
    override val thirdPartyExtensions: List<Library> = listOf(ShapeDrawer(), TenPatch(), Stripe(), Formic(), RegExodus())
    override val template: Template = ClassicTemplate()
  },

  /** Includes TeaVM, LWJGL3, and Headless projects with the Kotlin language, meant for users developing an HTML game that can also
   * be played offline, in Kotlin. You may prefer KTX_WEB if you want to use KTX. The Headless backend allows tests to be run using
   * just the core module on a server with no display. Also includes Box2D, ShapeDrawer, TenPatch and Stripe. */
  TEA_KOTLIN {
    override val projectName: String = "gdx-tea-demo-kotlin"
    override val rootPackage: String = "gdx.tea"
    override val platforms: List<Platform> = listOf(Core(), Lwjgl3(), TeaVM(), Headless())
    override val languages: List<Language> = listOf(Kotlin)
    override val officialExtensions: Optional<List<Library>> = Optional.of(listOf(Box2D()))
    override val thirdPartyExtensions: List<Library> = listOf(ShapeDrawer(), TenPatch(), Stripe())
    override val template: Template = KotlinClassicTemplate()
  };

  abstract val projectName: String
  abstract val rootPackage: String
  abstract val platforms: List<Platform>
  abstract val languages: List<Language>
  abstract val officialExtensions: Optional<List<Library>>
  abstract val thirdPartyExtensions: List<Library>
  abstract val template: Template
  open val addSkin: Boolean = true

  // FIXME: Why does this crash when not made lazy or deferred to `get()` ?
  val languagesData: LanguagesData by lazy {
    LanguagesData(languages.toMutableList(), languages.associate { it.id to it.version })
  }
}

fun getPreset(name: String?): Preset = when {
  name == null -> Preset.DEFAULT
  else -> try {
    Preset.valueOf(name.uppercase())
  } catch (_: IllegalArgumentException) {
    Preset.DEFAULT
  }
}

fun main(arguments: Array<String>) {
  GdxNativesLoader.load()
  Gdx.files = Lwjgl3Files()
  UserData.languages = LinkedHashSet<String>()
  UserData.languageVersions = LinkedHashMap<String, String>()
  val preset: Preset = getPreset(arguments.lastOrNull())
  val officialExtensions: Optional<List<Library>> = Optional.empty()
  val basicData = BasicProjectData(
    name = preset.projectName,
    rootPackage = preset.rootPackage,
    mainClass = "Main",
    destination = FileHandle(File("build/dist/sample")),
    androidSdk = FileHandle(File("."))
  )
  val defaultJavaVersion: String = Java.version
  val defaultGwtVersion = "2.2.7"
  val advancedData = AdvancedProjectData(
    version = Configuration.VERSION,
    gdxVersion = Version.VERSION,
    javaVersion = defaultJavaVersion,
    gwtPluginVersion = defaultGwtVersion,
    serverJavaVersion = defaultJavaVersion,
    desktopJavaVersion = defaultJavaVersion,
    generateSkin = preset.addSkin,
    generateReadme = true,
    gradleTasks = mutableListOf()
  )
  val extensions = ExtensionsData(
    officialExtensions = preset.officialExtensions.orElse(emptyList()),
    thirdPartyExtensions = preset.thirdPartyExtensions
  )

  val project = Project(
    basic = basicData,
    advanced = advancedData,
    platforms = preset.platforms.associateBy(Platform::id),
    languages = preset.languagesData,
    extensions = extensions,
    template = preset.template
  )
  project.generate()
  project.includeGradleWrapper(NullLogger, executeGradleTasks = false)
  exitProcess(0)
}

/** No-op logger for interfacing with the project generator. */
object NullLogger : ProjectLogger {
  override fun log(message: String) = Unit

  override fun logNls(bundleLine: String) = Unit
}
