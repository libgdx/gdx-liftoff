package gdx.liftoff.config

import java.lang.NumberFormatException

/**
 * Configures Autumn MVC application.
 */
object Configuration {
  private fun readDefault(key: String): String {
    val props = java.util.Properties()
    Configuration::class.java.getResourceAsStream("/ui-data/defaults.properties")!!.use { stream ->
      props.load(stream)
    }
    return props.getProperty(key)
  }

  /** The Liftoff version, read from ui-data/defaults.properties on the classpath. */
  val VERSION: String by lazy { readDefault("liftoffVersion") }

  /** The default GWT Gradle plugin version for generated projects. */
  val GWT_PLUGIN_VERSION: String by lazy { readDefault("gwtPluginDefaultVersion") }

  @JvmStatic
  fun parseJavaVersion(version: String): Double = try {
    version.removePrefix("1.").removeSuffix(".0").toDouble()
  } catch (_: NumberFormatException) {
    8.0
  }
}
