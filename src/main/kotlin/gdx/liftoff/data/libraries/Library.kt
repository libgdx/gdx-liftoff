package gdx.liftoff.data.libraries

import gdx.liftoff.data.platforms.Android
import gdx.liftoff.data.platforms.AndroidGradleFile
import gdx.liftoff.data.platforms.GWT
import gdx.liftoff.data.platforms.Lwjgl2
import gdx.liftoff.data.platforms.Lwjgl3
import gdx.liftoff.data.platforms.TeaVM
import gdx.liftoff.data.project.Project

/**
 * Interface shared by all libGDX extensions.
 */
interface Library {
  /** Unique ID of the library used throughout the project. */
  val id: String

  /** Project URL. */
  val url: String

  /** True if this library is maintained by libGDX organization. False otherwise.*/
  val official: Boolean

  /** Maven repository that contains the artifacts. */
  val repository: Repository

  /** Group of the main dependency used to determine the version. */
  val group: String

  /** Name of the main dependency used to determine the version. */
  val name: String

  /**
   * @param project is currently generated and should have this library included.
   */
  fun initiate(project: Project)

  fun addDependency(
    project: Project,
    platform: String,
    dependency: String,
  ) {
    if (project.hasPlatform(platform)) {
      project.getGradleFile(platform).addDependency(dependency)
    }
  }

  fun addSpecialDependency(
    project: Project,
    platform: String,
    dependency: String,
  ) {
    if (project.hasPlatform(platform)) {
      project.getGradleFile(platform).addSpecialDependency(dependency)
    }
  }

  fun addDesktopDependency(
    project: Project,
    dependency: String,
  ) {
    addDependency(project, Lwjgl2.ID, dependency)
    addDependency(project, Lwjgl3.ID, dependency)
  }

  fun addNativeAndroidDependency(
    project: Project,
    dependency: String,
  ) {
    if (project.hasPlatform(Android.ID)) {
      val gradle = project.getGradleFile(Android.ID) as AndroidGradleFile
      gradle.addNativeDependency(dependency)
    }
  }

  fun addGwtInherit(
    project: Project,
    inherit: String,
  ) {
    if (project.hasPlatform(GWT.ID)) {
      project.gwtInherits.add(inherit)
    }
  }

  fun addTeaConfig(
    project: Project,
    line: String,
  ) {
    if (project.hasPlatform(TeaVM.ID)) {
      project.teaBuilderLines.add(line)
    }
  }

  fun addAndroidPermission(
    project: Project,
    permissionName: String,
  ) {
    if (project.hasPlatform(Android.ID)) {
      project.androidPermissions.add(permissionName)
    }
  }
}
