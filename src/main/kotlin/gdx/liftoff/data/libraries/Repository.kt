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

package gdx.liftoff.data.libraries

/**
 * Interface for the supported Maven repositories.
 * Live version fetching is left as a stub, libraries use their configured default versions.
 */
interface Repository {
  /** Returns the latest version of "[group]:[name]" artifact in this Maven repository or null if unable to fetch. */
  fun getLatestVersion(
    group: String,
    name: String,
  ): String?

  /**
   * Maven Central repository.
   */
  object MavenCentral : CachedRepository() {
    override fun fetchLatestVersion(
      group: String,
      name: String,
    ): String? = null
  }

  /**
   * JitPack Maven repository.
   */
  object JitPack : CachedRepository() {
    override fun fetchLatestVersion(
      group: String,
      name: String,
    ): String? = null
  }
}

/**
 * Abstract implementation of [Repository]. Caches fetched versions.
 */
abstract class CachedRepository : Repository {
  private val versions: MutableMap<String, String> = HashMap(64)

  override fun getLatestVersion(
    group: String,
    name: String,
  ): String? {
    val identifier = "$group:$name"
    versions[identifier]?.let {
      return@getLatestVersion it
    }
    // Latest version not in cache - fetching:
    val version = fetchLatestVersion(group, name)
    if (version != null) {
      // Nulls are not put in the cache. No version can be returned due to timeout errors or temporary network
      // errors. The application will attempt to fetch the version again on next call.
      versions[identifier] = version
      // It's OK if multiple threads try to fetch it and add to the map in parallel. All should have the same
      // result and the performance impact should be minimal.
    }
    return version
  }

  abstract fun fetchLatestVersion(
    group: String,
    name: String,
  ): String?
}

/**
 * Abstract implementation of [Repository] that fetches a single version once and always returns the value by
 * [Repository.getLatestVersion]. For modular libraries that share a single version.
 */
abstract class SingleVersionRepository(
  private val fallbackVersion: String,
) : Repository {
  val version by lazy { fetchLatestVersion() ?: fallbackVersion }

  override fun getLatestVersion(
    group: String,
    name: String,
  ): String = version

  abstract fun fetchLatestVersion(): String?
}
