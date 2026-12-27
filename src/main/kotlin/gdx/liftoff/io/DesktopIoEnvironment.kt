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

import gdx.liftoff.data.files.IoEnvironment
import java.io.File

class DesktopIoEnvironment(
  private val destination: File,
) : IoEnvironment {
  override fun readBytes(resourcePath: String): ByteArray {
    val normalized = resourcePath.removePrefix("/")
    val classLoader = Thread.currentThread().contextClassLoader ?: DesktopIoEnvironment::class.java.classLoader
    val stream = classLoader.getResourceAsStream(normalized)
      ?: throw IllegalStateException("Generator resource not found on classpath: $normalized")
    return stream.use { it.readBytes() }
  }

  override fun writeDirectory(path: String) {
    File(destination, path).mkdirs()
  }

  override fun writeText(
    path: String,
    content: String,
    executable: Boolean,
  ) {
    val target = File(destination, path)
    target.parentFile?.mkdirs()
    target.writeText(content, Charsets.UTF_8)
    target.setExecutable(executable)
  }

  override fun writeBytes(
    path: String,
    bytes: ByteArray,
    executable: Boolean,
  ) {
    val target = File(destination, path)
    target.parentFile?.mkdirs()
    target.writeBytes(bytes)
    target.setExecutable(executable)
  }
}
