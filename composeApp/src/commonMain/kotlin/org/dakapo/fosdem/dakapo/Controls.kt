package org.dakapo.fosdem.dakapo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf

val LocalBpm = compositionLocalOf { 60F }

val LocalVolume = compositionLocalOf { 1F }

@Composable
fun Bpm(bpm: Float, sound: @Composable () -> Unit): Unit =
    CompositionLocalProvider(LocalBpm provides bpm, sound)

@Composable
fun Bpm(bpm: Number, sound: @Composable () -> Unit): Unit =
    CompositionLocalProvider(LocalBpm provides bpm.toFloat(), sound)

@Composable
fun RelativeTempo(scale: Float, sound: @Composable () -> Unit) {
    val currentBpm = LocalBpm.current
    CompositionLocalProvider(LocalBpm provides scale * currentBpm, sound)
}

@Composable
fun RelativeTempo(scale: Double, sound: @Composable () -> Unit) {
    val currentBpm = LocalBpm.current
    CompositionLocalProvider(LocalBpm provides scale.toFloat() * currentBpm, sound)
}

@Composable
fun AbsoluteVolume(volume: Float, sound: @Composable () -> Unit): Unit =
    CompositionLocalProvider(LocalVolume provides volume, sound)

@Composable
fun AbsoluteVolume(volume: Double, sound: @Composable () -> Unit): Unit =
    CompositionLocalProvider(LocalVolume provides volume.toFloat(), sound)

@Composable
fun RelativeVolume(volume: Float, sound: @Composable () -> Unit) {
    val currentVolume = LocalVolume.current
    CompositionLocalProvider(LocalVolume provides volume * currentVolume, sound)
}

@Composable
fun RelativeVolume(volume: Double, sound: @Composable () -> Unit) {
    val currentVolume = LocalVolume.current
    CompositionLocalProvider(LocalVolume provides volume.toFloat() * currentVolume, sound)
}
