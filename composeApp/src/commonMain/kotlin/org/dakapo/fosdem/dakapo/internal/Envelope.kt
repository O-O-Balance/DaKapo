package org.dakapo.fosdem.dakapo.internal

import org.dakapo.fosdem.dakapo.Envelope

fun Envelope.shape(buffer: ShortArray, sampleRateHz: Int = DEFAULT_SAMPLE_RATE_HZ): ShortArray {
    // All times and durations here are in microseconds
    fun timeAtIndex(index: Int): Long = index * 1_000_000L / sampleRateHz

    val totalDuration = timeAtIndex(buffer.size)
    val attackThreshold = attack.inWholeMicroseconds
    val decayDuration = decay.inWholeMicroseconds
    val decayThreshold = attackThreshold + decay.inWholeMicroseconds
    val releaseDuration = release.inWholeMicroseconds
    val releaseThreshold = totalDuration - release.inWholeMicroseconds

    val decaySlope = (1.0f - sustainLevel) / decayDuration
    fun decayFactor(time: Long) = 1.0f - decaySlope * (time - attackThreshold).toFloat()
    val releaseSlope = sustainLevel / releaseDuration
    fun releaseFactor(time: Long) = (totalDuration - time).toFloat() * releaseSlope

    for (index in buffer.indices) {
        val time = timeAtIndex(index)
        val attenuationFactor = when {
            time <= attackThreshold -> time.toFloat() / attackThreshold
            time <= decayThreshold -> decayFactor(time)
            time <= releaseThreshold -> sustainLevel
            else -> releaseFactor(time)
        }
        buffer[index] = (buffer[index] * attenuationFactor).toInt().toShort()
    }

    return buffer
}
