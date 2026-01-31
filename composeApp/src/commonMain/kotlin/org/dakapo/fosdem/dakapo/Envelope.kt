package org.dakapo.fosdem.dakapo

import kotlin.time.Duration

data class Envelope(val attack: Duration, val decay: Duration, val sustainLevel: Float, val release: Duration)
