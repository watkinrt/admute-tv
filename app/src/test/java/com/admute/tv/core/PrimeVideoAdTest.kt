package com.admute.tv.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Values captured with `dumpsys media_session` on an Nvidia Shield. */
class PrimeVideoAdTest {
    private val adActions = 1049095L
    private val contentActions = 1049455L

    private fun snap(actions: Long, speed: Float, t: Long, pkg: String = MediaSessionAdDetector.PRIME_VIDEO_PACKAGE) =
        MediaSessionSnapshot("s", pkg, MediaSessionAdDetector.STATE_PLAYING, actions, -1L, "PrimeVideo", null, t, speed)

    @Test
    fun preRollIsAnAdAndSoundReturnsWithTheShow() {
        val d = MediaSessionAdDetector()
        assertTrue(d.onSnapshot(snap(adActions, 0f, 0L)).inAd)
        val v = d.onSnapshot(snap(contentActions, 1f, 30_000L))
        assertFalse(v.inAd)
        assertTrue(v.contentResumed)
    }

    @Test
    fun midRollIsStillAnAd() {
        val d = MediaSessionAdDetector()
        assertFalse(d.onSnapshot(snap(contentActions, 1f, 0L)).inAd)
        assertTrue(d.onSnapshot(snap(adActions, 0f, 60_000L)).inAd)
        assertTrue(d.onSnapshot(snap(contentActions, 1f, 90_000L)).contentResumed)
    }

    @Test
    fun nonSeekableAtNormalSpeedIsNotAnAd() {
        assertFalse(MediaSessionAdDetector().onSnapshot(snap(adActions, 1f, 0L)).inAd)
    }

    @Test
    fun otherAppsAreUnaffected() {
        assertFalse(MediaSessionAdDetector().onSnapshot(snap(adActions, 0f, 0L, "com.example.tv")).inAd)
    }
}
