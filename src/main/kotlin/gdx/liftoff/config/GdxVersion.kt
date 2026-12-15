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

package gdx.liftoff.config

/**
 * Used to represent and compare libGDX versions using major.minor.revision schema.
 */
data class GdxVersion(
  val major: Int,
  val minor: Int,
  val revision: Int,
) : Comparable<GdxVersion> {
  override operator fun compareTo(other: GdxVersion) = compareValuesBy(this, other, GdxVersion::major, GdxVersion::minor, GdxVersion::revision)

  companion object {
    fun parseGdxVersion(version: String): GdxVersion? {
      val trimmed: String = version.trim().removeSuffix("-SNAPSHOT")
      val parts: List<Int?> = trimmed.split('.').map(String::toIntOrNull)
      return if (parts.size < 3 || parts.any { it == null }) null
      else GdxVersion(parts[0]!!, parts[1]!!, parts[2]!!)
    }
  }
}
