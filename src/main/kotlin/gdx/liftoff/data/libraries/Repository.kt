package gdx.liftoff.data.libraries

/**
 * Marker for the Maven repository that contains a library's artifacts.
 */
interface Repository {
  /**
   * Maven Central repository. Contains libraries available through Maven Central or Sonatype OSS.
   */
  object MavenCentral : Repository

  /**
   * JitPack Maven repository. Contains libraries available through JitPack.
   */
  object JitPack : Repository
}
