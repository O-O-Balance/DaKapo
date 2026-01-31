package org.dakapo.fosdem.dakapo.internal

fun ShortArray.clip(amplitude: Short): ShortArray = this.apply {
    for (index in indices)
        this[index] = this[index].coerceIn(minimumValue = (-amplitude).toShort(), maximumValue = amplitude)
}
