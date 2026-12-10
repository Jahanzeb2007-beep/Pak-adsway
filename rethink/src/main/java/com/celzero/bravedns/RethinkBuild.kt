package com.celzero.bravedns

/**
 * Build constants for the Rethink module when embedded inside PakShield.
 * Replaces the flavor-generated BuildConfig fields of the standalone Rethink app
 * (fdroid release channel + full release type).
 */
object RethinkBuild {
    const val APPLICATION_ID = "com.pakshield.app"
    const val FLAVOR = "fdroidFull"
    const val FLAVOR_releaseChannel = "fdroid"
    const val FLAVOR_releaseType = "full"
    const val VERSION_NAME = "v059"
    const val BASE_VERSION_CODE = 75
    const val IS_WEBSITE_DEGOOGLD_BUILD = false
}
