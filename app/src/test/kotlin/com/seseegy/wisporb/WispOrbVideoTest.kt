package com.seseegy.wisporb

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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

/**
 * Merekam 48 frame orb (2 detik @ 24fps) sebagai golden per-frame.
 * Workflow record-video.yml lalu menjahitnya jadi MP4 pakai ffmpeg.
 * Frame persegi rapat (400dp x 400dp) supaya video tidak punya ruang hitam kosong.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h400dp-xhdpi")
class WispOrbVideoTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun orbThinkingVideo() {
        val state = WispOrbState()
        val frames = 48
        for (frame in 0 until frames) {
            val t = frame / 24f
            val cells = thinkingCells(t, state)
            compose.setContent {
                Box(
                    Modifier.fillMaxSize().background(Color(0xFF141416)),
                    contentAlignment = Alignment.Center,
                ) {
                    WispOrb(Modifier.size(360.dp), cells)
                }
            }
            compose.waitForIdle()
            compose.onRoot().captureRoboImage("screenshots/frames/frame_%03d.png".format(frame))
        }
    }
}
