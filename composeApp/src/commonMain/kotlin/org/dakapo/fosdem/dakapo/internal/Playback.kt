package org.dakapo.fosdem.dakapo.internal

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import kotlin.coroutines.resume

suspend fun play(buffer: ShortArray, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ, dispatcher: CoroutineDispatcher = Dispatchers.IO, onComplete: suspend () -> Unit) {
    coroutineScope {
        launch(dispatcher) {
            playBlocking(buffer = buffer, sampleRateHz = sampleRateHz)
            onComplete()
        }
    }
}

suspend fun playAndWait(buffer: ShortArray, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ, dispatcher: CoroutineDispatcher = Dispatchers.IO) {
    coroutineScope {
        suspendCancellableCoroutine { continuation ->
            launch(dispatcher) { playBlocking(buffer = buffer, sampleRateHz = sampleRateHz) }
            continuation.resume(Unit)
        }
    }
}

private fun playBlocking(buffer: ShortArray, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ) {
    val byteBuffer = ByteArray(buffer.size * 2) { index ->
        if (index % 2 == 0) ((buffer[index / 2].toInt() shr 8) and 0xFF).toByte()
        else (buffer[index / 2].toInt() and 0xFF).toByte()
    }
    val format = AudioFormat(sampleRateHz.toFloat(), 16, 1, true, true)
    val line = AudioSystem.getSourceDataLine(format)
    line.open(format)
    line.start()
    line.write(byteBuffer, 0, byteBuffer.size)
    line.drain()
    line.close()
}
