package gdx.liftoff.data.files.gradle

import com.badlogic.gdx.files.FileHandle
import gdx.liftoff.data.files.ProjectFile
import java.io.File

abstract class GradleFile private constructor(
  override val path: String,
) : ProjectFile {
  val buildDependencies = mutableSetOf<String>()
  val dependencies = mutableSetOf<String>()
  val classifiedDependencies = mutableSetOf<String>()
  val specialDependencies = mutableSetOf<String>()
  val leadingDependencies = mutableSetOf<String>()

  constructor(projectName: String, fileName: String = "build.gradle") : this(
    if (projectName.isNotEmpty()) {
      projectName + File.separator
    } else {
      ""
    } + fileName,
  )

  fun joinDependencies(
    dependencies: Collection<String>,
    type: String = "implementation",
    indent: String = "  ",
    includeSpecialDependencies: Boolean = true,
  ): String =
    (
      if (!includeSpecialDependencies || leadingDependencies.isEmpty()) {
        ""
      } else {
        leadingDependencies.sorted().joinToString(prefix = indent, separator = "\n$indent", postfix = "\n")
      }
    ) + (
      if (dependencies.isEmpty()) {
        "\n"
      } else {
        dependencies.sorted().joinToString(prefix = "$indent$type ", separator = "\n$indent$type ", postfix = "\n")
      }
    ) + (
      if (!includeSpecialDependencies || classifiedDependencies.isEmpty()) {
        ""
      } else {
        classifiedDependencies.sorted().joinToString(prefix = indent, separator = "\n$indent", postfix = "\n") { dependency ->
          val parts = dependency.split(':')
          "$type(group: '${parts[0]}', name: '${parts[1]}', classifier: '${parts[2]}')"
        }
      }
    ) + (
      if (!includeSpecialDependencies || specialDependencies.isEmpty()) {
        ""
      } else {
        specialDependencies.sorted().joinToString(prefix = indent, separator = "\n$indent", postfix = "\n")
      }
    )

  /**
   * @param dependency will be added as an "implementation" or "api" dependency. Literal versions are
   * removed so that the gdx-bom platform can supply them; versions given as gradle.properties
   * references (e.g. "$kotlinVersion") and dependencies with a classifier
   * (group:name:version:classifier) are handled accordingly.
   */
  fun addDependency(dependency: String) {
    val parts = dependency.split(':')
    when {
      parts.size == 3 && parts[2].startsWith('$') -> dependencies.add("\"$dependency\"")
      parts.size == 3 -> dependencies.add("\"${parts[0]}:${parts[1]}\"")
      parts.size > 3 -> classifiedDependencies.add("${parts[0]}:${parts[1]}:${parts.last()}")
      else -> dependencies.add("\"$dependency\"")
    }
  }

  /**
   * @param dependency should be a full dependency declaration (e.g. a platform() call),
   * emitted before all other dependencies in the dependencies block.
   */
  fun addLeadingDependency(dependency: String) = leadingDependencies.add(dependency)

  /**
   * @param dependency should have the dependency type specified, and the full dependency vector quoted.
   */
  fun addSpecialDependency(dependency: String) = specialDependencies.add(dependency)

  override fun save(destination: FileHandle) {
    destination.child(path).writeString(getContent(), false, "UTF-8")
  }

  abstract fun getContent(): String
}
