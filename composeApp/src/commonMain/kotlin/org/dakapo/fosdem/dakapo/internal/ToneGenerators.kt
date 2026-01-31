package org.dakapo.fosdem.dakapo.internal

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin
import kotlin.time.Duration

interface ToneGenerator {

    fun generate(buffer: ByteArray, frequencyHz: Float, amplitude: Byte = Byte.MAX_VALUE, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ)
}

abstract class BaseToneGenerator : ToneGenerator {

    override fun generate(buffer: ByteArray, frequencyHz: Float, amplitude: Byte, sampleRateHz: Int) {
        for (index in buffer.indices) {
            val time = index.toFloat() / sampleRateHz
            buffer[index] = generate(time = time, frequencyHz = frequencyHz, amplitude = amplitude)
        }
    }

    abstract fun generate(time: Float, frequencyHz: Float, amplitude: Byte = Byte.MAX_VALUE): Byte
}

fun BaseToneGenerator.generate(duration: Duration, frequencyHz: Float, amplitude: Byte = Byte.MAX_VALUE, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ): ByteArray =
    ByteArray(bufferSize(duration = duration, sampleRateHz = sampleRateHz)) { index ->
        val time = index.toFloat() / sampleRateHz
        generate(time = time, frequencyHz = frequencyHz, amplitude = amplitude)
    }

fun bufferSize(duration: Duration, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ): Int =
    (duration.inWholeMicroseconds * sampleRateHz / 1_000_000L).toInt()

object SineWaveGenerator : BaseToneGenerator() {

    override fun generate(time: Float, frequencyHz: Float, amplitude: Byte): Byte =
        (amplitude * sin(2 * PI * frequencyHz * time)).toInt().toByte()
}

object SquareWaveGenerator : BaseToneGenerator() {

    override fun generate(time: Float, frequencyHz: Float, amplitude: Byte): Byte =
        ((2F * (2F * floor(frequencyHz * time) - floor(2F * frequencyHz * time)) + 1F) * amplitude).toInt().toByte()
}
