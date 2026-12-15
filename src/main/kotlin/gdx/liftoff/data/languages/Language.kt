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

package gdx.liftoff.data.languages

import gdx.liftoff.data.platforms.Core
import gdx.liftoff.data.platforms.Shared
import gdx.liftoff.data.project.Project

/**
 * Common interface for additional JVM languages. If the language is optional, its class should be annotated with
 * JvmLanguage.
 */
interface Language {
  val id: String
  val version: String

  /**
   * Adds language-specific dependencies and plugins.
   * @param project is being generated.
   */
  fun initiate(project: Project)

  fun addDependency(
    project: Project,
    dependency: String,
  ) {
    project.getGradleFile(Core.ID).addDependency(dependency)
    if (project.hasPlatform(Shared.ID)) {
      project.getGradleFile(Shared.ID).addDependency(dependency)
    }
  }
}
