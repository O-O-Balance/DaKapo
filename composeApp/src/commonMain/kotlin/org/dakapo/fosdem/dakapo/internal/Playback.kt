package org.dakapo.fosdem.dakapo.internal

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import kotlin.coroutines.resume

suspend fun play(buffer: ByteArray, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ, dispatcher: CoroutineDispatcher = Dispatchers.IO, onComplete: suspend () -> Unit) {
    coroutineScope {
        launch(dispatcher) {
            playBlocking(buffer = buffer, sampleRateHz = sampleRateHz)
            onComplete()
        }
    }
}

suspend fun playAndWait(buffer: ByteArray, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ, dispatcher: CoroutineDispatcher = Dispatchers.IO) {
    coroutineScope {
        suspendCancellableCoroutine { continuation ->
            launch(dispatcher) { playBlocking(buffer = buffer, sampleRateHz = sampleRateHz) }
            continuation.resume(Unit)
        }
    }
}

private fun playBlocking(buffer: ByteArray, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ) {
    val format = AudioFormat(sampleRateHz.toFloat(), 8, 1, true, true)
    val line = AudioSystem.getSourceDataLine(format)
    line.open(format)
    line.start()
    line.write(buffer, 0, buffer.size)
    line.drain()
    line.close()
}
