@file:Suppress("unused") // Extension classes accessed via reflection.

package gdx.liftoff.data.libraries.official

import gdx.liftoff.data.libraries.Library
import gdx.liftoff.data.libraries.Repository
import gdx.liftoff.data.platforms.Android
import gdx.liftoff.data.platforms.Core
import gdx.liftoff.data.platforms.GWT
import gdx.liftoff.data.platforms.Headless
import gdx.liftoff.data.platforms.IOS
import gdx.liftoff.data.platforms.Lwjgl2
import gdx.liftoff.data.platforms.Lwjgl3
import gdx.liftoff.data.platforms.TeaVM
import gdx.liftoff.data.project.Project
import gdx.liftoff.views.Extension

/**
 * Abstract base for official extensions.
 */
abstract class OfficialExtension : Library {
  override val official = true
  override val repository: Repository = Repository.MavenCentral
  override val group = "com.badlogicgames.gdx"
  override val name: String
    get() = id
}

/**
 * Official AI utilities.
 */
@Extension(official = true)
class AI : OfficialExtension() {
  override val id = "gdx-ai"
  override val url = "https://github.com/libgdx/gdx-ai"

  override fun initiate(project: Project) {
    addDependency(project, Core.ID, "com.badlogicgames.gdx:gdx-ai")

    addDependency(project, GWT.ID, "com.badlogicgames.gdx:gdx-ai::sources")
    addGwtInherit(project, "com.badlogic.gdx.ai")
  }
}

/**
 * Official entity system.
 */
@Extension(official = true)
class Ashley : OfficialExtension() {
  override val id = "ashley"
  override val url = "https://github.com/libgdx/ashley"
  override val group = "com.badlogicgames.ashley"

  override fun initiate(project: Project) {
    addDependency(project, Core.ID, "com.badlogicgames.ashley:ashley")

    addDependency(project, GWT.ID, "com.badlogicgames.ashley:ashley::sources")
    addGwtInherit(project, "com.badlogic.ashley_gwt")
  }
}

/**
 * Official 2D physics engine.
 */
@Extension(official = true)
class Box2D : OfficialExtension() {
  override val id = "gdx-box2d"
  override val url = "https://libgdx.com/wiki/extensions/physics/box2d"

  override fun initiate(project: Project) {
    addDependency(project, Core.ID, "com.badlogicgames.gdx:gdx-box2d")

    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-box2d-platform::natives-armeabi-v7a")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-box2d-platform::natives-arm64-v8a")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-box2d-platform::natives-x86")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-box2d-platform::natives-x86_64")

    addDesktopDependency(project, "com.badlogicgames.gdx:gdx-box2d-platform::natives-desktop")
    addDependency(project, Headless.ID, "com.badlogicgames.gdx:gdx-box2d-platform::natives-desktop")

    addDependency(project, GWT.ID, "com.badlogicgames.gdx:gdx-box2d::sources")
    addSpecialDependency(
      project,
      GWT.ID,
      "implementation(group: 'com.badlogicgames.gdx', name: 'gdx-box2d-gwt', classifier: 'sources') {exclude group: \"com.google.gwt\", module: \"gwt-user\"}",
    )
    addGwtInherit(project, "com.badlogic.gdx.physics.box2d.box2d-gwt")

    addDependency(project, IOS.ID, "com.badlogicgames.gdx:gdx-box2d-platform::natives-ios")

    // TeaVM version of the Box2D is not feature complete; however, TeaVM can compile the GWT Box2D library.
    // addDependency(project, TeaVM.ID, "com.github.xpenatan.gdx-teavm:gdx-box2d-teavm:1.0.0-b6")
    addDependency(project, TeaVM.ID, "com.badlogicgames.gdx:gdx-box2d-gwt")
  }
}

/**
 * Official 2D lights extension to Box2D.
 */
@Extension(official = true)
class Box2DLights : OfficialExtension() {
  override val id = "box2dlights"
  override val url = "https://github.com/libgdx/box2dlights"
  override val group = "com.github.libgdx:box2dlights"
  override val repository: Repository = Repository.JitPack

  override fun initiate(project: Project) {
    addDependency(project, Core.ID, "com.github.libgdx:box2dlights")

    addDependency(project, GWT.ID, "com.github.libgdx:box2dlights::sources")
    addGwtInherit(project, "Box2DLights")

    // Making sure Box2D is included as well:
    Box2D().initiate(project)
  }
}

/**
 * Official 3D physics engine.
 */
@Extension(official = true)
class Bullet : OfficialExtension() {
  override val id = "gdx-bullet"
  override val url = "https://libgdx.com/wiki/extensions/physics/bullet/bullet-physics"

  override fun initiate(project: Project) {
    addDependency(project, Core.ID, "com.badlogicgames.gdx:gdx-bullet")

    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-bullet-platform::natives-armeabi-v7a")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-bullet-platform::natives-arm64-v8a")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-bullet-platform::natives-x86")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-bullet-platform::natives-x86_64")

    addDesktopDependency(project, "com.badlogicgames.gdx:gdx-bullet-platform::natives-desktop")

    addDependency(project, IOS.ID, "com.badlogicgames.gdx:gdx-bullet-platform::natives-ios")

    // This dependency is old and incompatible with recent TeaVM releases.
//    addDependency(project, TeaVM.ID, "com.github.xpenatan.gdx-teavm:gdx-bullet-teavm:1.0.0-b6")

    // Other platforms are not officially supported (GWT).
  }
}

/**
 * Official controllers support. See https://github.com/libgdx/gdx-controllers for Android ProGuard info.
 * Note, the code for gdx-controllers (and its version) are separate from the earlier gdx-controllers extension.
 * If you used a version of gdx-controllers before 2.0.0, there may be some important changes.
 */
@Extension(official = true)
class Controllers : OfficialExtension() {
  override val id = "gdx-controllers"
  override val url = "https://github.com/libgdx/gdx-controllers"
  override val group = "com.badlogicgames.gdx-controllers"
  override val name = "gdx-controllers-core"

  override fun initiate(project: Project) {
    addDependency(project, Core.ID, "com.badlogicgames.gdx-controllers:gdx-controllers-core")

    addDependency(project, Android.ID, "com.badlogicgames.gdx-controllers:gdx-controllers-android")

    addDependency(project, Lwjgl2.ID, "com.badlogicgames.gdx-controllers:gdx-controllers-desktop")

    addDependency(project, Lwjgl3.ID, "com.badlogicgames.gdx-controllers:gdx-controllers-desktop")

    addDependency(project, GWT.ID, "com.badlogicgames.gdx-controllers:gdx-controllers-core::sources")
    addSpecialDependency(
      project,
      GWT.ID,
      "implementation(group: 'com.badlogicgames.gdx-controllers', name: 'gdx-controllers-gwt', classifier: 'sources'){exclude group: \"com.badlogicgames.gdx\", module: \"gdx-backend-gwt\"}",
    )
    addGwtInherit(project, "com.badlogic.gdx.controllers")
    addGwtInherit(project, "com.badlogic.gdx.controllers.controllers-gwt")

    addDependency(project, IOS.ID, "com.badlogicgames.gdx-controllers:gdx-controllers-ios")
  }
}

/**
 * Official TTF fonts support.
 */
@Extension(official = true)
class Freetype : OfficialExtension() {
  override val id = "gdx-freetype"
  override val url = "https://libgdx.com/wiki/extensions/gdx-freetype"

  override fun initiate(project: Project) {
    addDependency(project, Core.ID, "com.badlogicgames.gdx:gdx-freetype")

    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-freetype-platform::natives-armeabi-v7a")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-freetype-platform::natives-arm64-v8a")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-freetype-platform::natives-x86")
    addNativeAndroidDependency(project, "com.badlogicgames.gdx:gdx-freetype-platform::natives-x86_64")

    addDesktopDependency(project, "com.badlogicgames.gdx:gdx-freetype-platform::natives-desktop")

    addDependency(project, IOS.ID, "com.badlogicgames.gdx:gdx-freetype-platform::natives-ios")

    // The TeaVM version depends on the selected libGDX version, so it cannot come from the BOM.
    addSpecialDependency(project, TeaVM.ID, "implementation \"com.github.xpenatan.gdx-teavm:gdx-freetype-web:${project.advanced.gdxTeaVMVersion}\"")

    // Other platforms are not officially supported (GWT).
  }
}

/**
 * Official libGDX tools extension; uses LWJGL2, but partly usable by LWJGL3.
 */
@Extension(official = true)
class Tools : OfficialExtension() {
  override val id = "gdx-tools"
  override val url = "https://libgdx.com/wiki/tools/texture-packer"

  override fun initiate(project: Project) {
    addDependency(project, Lwjgl2.ID, "com.badlogicgames.gdx:gdx-tools")
    addSpecialDependency(
      project,
      Lwjgl3.ID,
      "implementation(\"com.badlogicgames.gdx:gdx-tools\"){exclude group: 'com.badlogicgames.gdx', module: 'gdx-backend-lwjgl'}",
    )

    // Headless is unlikely to work because gdx-tools relies on graphics classes.
    // addDependency(project, Headless.ID, "com.badlogicgames.gdx:gdx-tools")
  }
}
