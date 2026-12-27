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

package gdx.liftoff.io

import java.io.File

/**
 * Logger callback for reporting post-generation progress on desktop/CLI targets.
 */
interface ProjectLogger {
  fun log(message: String)

  fun logNls(bundleLine: String)
}

/**
 * Executes Gradle wrapper tasks in a generated project directory on desktop/JVM targets.
 */
object GradleRunner {
  @JvmStatic
  fun runTasks(
    projectDir: File,
    tasks: List<String>,
    logger: ProjectLogger,
  ) {
    if (tasks.isEmpty()) return
    logger.logNls("runningGradleTasks")
    val commands: Array<String> = determineGradleCommand() + tasks
    logger.log(commands.joinToString(separator = " "))
    val process = ProcessBuilder(*commands)
      .directory(projectDir)
      .inheritIO()
      .start()
    if (process.waitFor() != 0) {
      throw RuntimeException("Gradle process ended with non-zero value.")
    }
  }

  private fun determineGradleCommand(): Array<String> {
    val isWindows = System.getProperty("os.name", "").lowercase().contains("win")
    return if (isWindows) arrayOf("cmd", "/c", "gradlew") else arrayOf("./gradlew")
  }
}
