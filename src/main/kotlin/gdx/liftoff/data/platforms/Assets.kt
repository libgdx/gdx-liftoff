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

package gdx.liftoff.data.platforms

import gdx.liftoff.data.files.gradle.GradleFile
import gdx.liftoff.data.project.Project

/**
 * Mock-up platform. Represents the `assets/` folder.
 */
class Assets : Platform {
  companion object {
    const val ID = "assets"
  }

  override val id = ID
  override val order = -1
  override val description = ""
  override val isStandard = false

  override fun createGradleFile(project: Project): GradleFile = throw UnsupportedOperationException("This is a mock-up project with no Gradle file.")

  override fun initiate(project: Project) = throw UnsupportedOperationException("This is a mock-up project which should not be initiated.")
}
