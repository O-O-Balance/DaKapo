package org.dakapo.fosdem.dakapo.internal

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin
import kotlin.time.Duration

interface ToneGenerator {

    fun generate(buffer: ShortArray, frequencyHz: Float, amplitude: Short = Short.MAX_VALUE, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ)
}

abstract class BaseToneGenerator : ToneGenerator {

    override fun generate(buffer: ShortArray, frequencyHz: Float, amplitude: Short, sampleRateHz: Int) {
        for (index in buffer.indices) {
            val time = index.toFloat() / sampleRateHz
            buffer[index] = generate(time = time, frequencyHz = frequencyHz, amplitude = amplitude)
        }
    }

    abstract fun generate(time: Float, frequencyHz: Float, amplitude: Short = Short.MAX_VALUE): Short
}

fun BaseToneGenerator.generate(duration: Duration, frequencyHz: Float, amplitude: Short = Short.MAX_VALUE, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ): ShortArray =
    ShortArray(bufferSize(duration = duration, sampleRateHz = sampleRateHz)) { index ->
        val time = index.toFloat() / sampleRateHz
        generate(time = time, frequencyHz = frequencyHz, amplitude = amplitude)
    }

fun bufferSize(duration: Duration, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ): Int =
    (duration.inWholeMicroseconds * sampleRateHz / 1_000_000L).toInt()

object SineWaveGenerator : BaseToneGenerator() {

    override fun generate(time: Float, frequencyHz: Float, amplitude: Short): Short =
        (amplitude * sin(2 * PI * frequencyHz * time)).toInt().toShort()
}

object SquareWaveGenerator : BaseToneGenerator() {

    override fun generate(time: Float, frequencyHz: Float, amplitude: Short): Short =
        ((2F * (2F * floor(frequencyHz * time) - floor(2F * frequencyHz * time)) + 1F) * amplitude).toInt().toShort()
}
