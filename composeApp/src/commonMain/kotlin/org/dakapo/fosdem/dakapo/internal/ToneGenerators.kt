package org.dakapo.fosdem.dakapo.internal

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random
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
        generateSineWaveAt(time = time, frequencyHz = frequencyHz, amplitude = amplitude).toInt().toShort()
}

object SquareWaveGenerator : BaseToneGenerator() {

    override fun generate(time: Float, frequencyHz: Float, amplitude: Short): Short =
        ((2F * (2F * floor(frequencyHz * time) - floor(2F * frequencyHz * time)) + 1F) * amplitude).toInt().toShort()
}

class OvertoneGenerator(private val overtoneWeights: List<Float>) : BaseToneGenerator() {

    constructor(overtoneWeights: Iterable<Float>) : this(overtoneWeights.toList())

    override fun generate(time: Float, frequencyHz: Float, amplitude: Short): Short {
        val combinedAmplitude = overtoneWeights.foldIndexed(
            generateSineWaveAt(time = time, frequencyHz = frequencyHz, amplitude = 1)
        ) { index, combinedAmplitude, weight ->
            combinedAmplitude +
                generateSineWaveAt(time = time, frequencyHz = frequencyHz * (index + 2), amplitude = weight)
        }
        return (combinedAmplitude / (1 + overtoneWeights.sum()) * amplitude).toInt().toShort()
    }
}

private fun generateSineWaveAt(time: Float, frequencyHz: Float, amplitude: Number): Double =
    amplitude.toDouble() * sin(2 * PI * frequencyHz * time)

class WhiteNoiseGenerator(private val random: Random = Random) : BaseToneGenerator() {

    override fun generate(time: Float, frequencyHz: Float, amplitude: Short): Short =
        (amplitude * random.nextDouble(-1.0, 1.0)).toInt().toShort()
}
