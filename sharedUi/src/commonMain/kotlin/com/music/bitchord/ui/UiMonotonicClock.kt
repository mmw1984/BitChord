package com.music.bitchord.ui

import kotlin.time.TimeSource

private val uiMonotonicStart = TimeSource.Monotonic.markNow()

/** Monotonic nanoseconds on an arbitrary zero point, matching System.nanoTime's contract. */
internal fun monotonicNanos(): Long = uiMonotonicStart.elapsedNow().inWholeNanoseconds
