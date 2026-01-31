package org.dakapo.fosdem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.dakapo.fosdem.dakapo.Envelope
import org.dakapo.fosdem.dakapo.internal.OvertoneGenerator
import org.dakapo.fosdem.dakapo.internal.generate
import org.dakapo.fosdem.dakapo.internal.playAndWait
import org.dakapo.fosdem.dakapo.internal.shape
import kotlin.time.Duration.Companion.seconds

@Composable
@Preview
fun App() = MaterialTheme {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val greeting = remember { Greeting().greet() }
        Text("Compose: $greeting")
        LaunchedEffect(Unit) {
            val envelope =
                Envelope(attack = 0.3.seconds, decay = 0.1.seconds, sustainLevel = 0.8F, release = 0.2.seconds)
            val buffer = OvertoneGenerator(listOf(0.8F, 0.6F, 0.4F, 0.2F))
                .generate(duration = 2.seconds, frequencyHz = 440F)
            envelope.shape(buffer = buffer)
            playAndWait(buffer)
        }
    }
}
