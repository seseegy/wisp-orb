package com.seseegy.wisporb

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class WispOrbScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun orbThinking() {
        compose.setContent {
            Box(
                Modifier.fillMaxSize().background(Color(0xFF141416)).padding(top = 48.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                WispOrb(Modifier.size(360.dp))
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/wisp_orb_thinking.png")
    }

    @Test
    fun workingRow() {
        compose.setContent {
            Box(Modifier.fillMaxSize().background(Color(0xFF141416)).padding(top = 48.dp)) {
                WispWorkingRow()
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/wisp_working_row.png")
    }
}
