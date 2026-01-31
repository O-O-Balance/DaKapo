package org.dakapo.fosdem.dakapo.internal

fun ByteArray.clip(amplitude: Byte): ByteArray = this.apply {
    for (index in indices)
        this[index] = this[index].coerceIn(minimumValue = (-amplitude).toByte(), maximumValue = amplitude)
}
