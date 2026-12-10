package com.seseegy.wisporb

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// Port deterministik dari Wisp orb OpenCode (g3e.java shader AGSL + i3e + b3d.c + r3e).
// Mode thinking ("Bekerja"). Satu frame beku pakai t = 1.0s; video pakai WispOrbState
// yang dimajukan per frame supaya phosphor + channel suara kontinu.

private const val COLS = 40
private const val PITCH = 2.2f
private const val RADIUS = 33.44f // pt = 0.5 * diameter 88 * restScale 0.76

data class Cell(
    val x: Float,
    val y: Float,
    val dotR: Float,
    val alpha: Float,
    val halo: Float,
    val color: Color,
)

private fun smoothstep(e0: Float, e1: Float, x: Float): Float {
    val t = ((x - e0) / (e1 - e0)).coerceIn(0f, 1f)
    return t * t * (3 - 2 * t)
}

/** Channel suara ala r3e.java (level, reservoir, energy). */
private class VoiceChannel(level: Float) {
    var level = level
        private set
    private var reservoir = 1.75f * level * level * 1.8f

    fun energy(): Float = 1f - exp(-reservoir * 1.45f)

    fun step(target: Float, dt: Float = 1f / 240f) {
        val tau = if (target > level) 0.035f else 0.095f
        level += (target - level) * (1f - exp(-dt / tau))
        reservoir = max((((1.75f * level) * level) - (reservoir / 1.8f)) * dt + reservoir, 0f)
    }
}

/** State animasi yang hidup antar frame (dipakai tes video). */
class WispOrbState {
    val phosphor = FloatArray(COLS * COLS)
    private val chU = VoiceChannel(0.10f)
    private val chA = VoiceChannel(0.45f)
    private var lastT = 0f

    /** Majukan channel suara dari lastT ke t dengan substep 1/240 detik. */
    fun advanceTo(t: Float) {
        var tt = lastT
        while (tt < t) {
            val wobU = 0.5f + 0.5f * sin(tt * 2.3f) * sin(tt * 0.9f + 1.7f)
            val wobA = 0.5f + 0.5f * sin(tt * 3.1f + 0.6f) * sin(tt * 1.4f)
            chU.step(0.10f * (0.55f + 0.45f * wobU))
            chA.step(0.45f * (0.55f + 0.45f * wobA))
            tt += 1f / 240f
        }
        lastT = t
    }

    fun energies(): Pair<Float, Float> = chU.energy() to chA.energy()
}

private fun closedFormEnergy(level: Float): Float {
    val res = 1.75f * level * level * 1.8f
    return 1f - exp(-res * 1.45f)
}

/**
 * Sel dot pada waktu t. Kalau state != null, phosphor diambil dari state (dan
 * ditulis balik) supaya trailing antar frame kontinu; kalau null, phosphor
 * dianggap sudah konvergen (= target) untuk satu frame beku.
 */
fun thinkingCells(t: Float, state: WispOrbState? = null): List<Cell> {
    val tintBase = floatArrayOf(0.55f, 0.72f, 0.98f)
    val tintCore = floatArrayOf(0.93f, 0.96f, 1.00f)
    val userBase = floatArrayOf(0.60f, 0.90f, 0.98f)
    val agentBase = floatArrayOf(0.44f, 0.91f, 0.68f)
    val (eU, eA) = if (state != null) {
        state.advanceTo(t)
        state.energies()
    } else {
        closedFormEnergy(0.10f) to closedFormEnergy(0.45f)
    }
    val px = (-0.24f + sin(t * 0.41f) * 0.10f) * RADIUS
    val py = (-0.18f + sin(t * 0.31f + 1.1f) * 0.08f) * RADIUS
    val pupilR = 0.19f * RADIUS
    val irisW = 0.30f * RADIUS
    val off = (COLS - 1) / 2f
    val out = ArrayList<Cell>(COLS * COLS)
    for (j in 0 until COLS) {
        for (i in 0 until COLS) {
            val gx = (i - off) * PITCH
            val gy = (j - off) * PITCH
            val r = hypot(gx, gy)
            if (r > RADIUS) continue
            val nz = sqrt(max(0f, 1f - (r / RADIUS) * (r / RADIUS)))
            val dP = hypot(gx - px, gy - py)
            var well = 1f
            if (dP < pupilR) {
                well = 1f - 0.96f * smoothstep(pupilR, pupilR * 0.4f, dP)
            } else if (dP < pupilR + irisW) {
                well = 1f - 0.96f * 0.45f * (1f - (dP - pupilR) / irisW)
            }
            val dU = hypot(gx + 0.94f * RADIUS, gy + 0.34f * RADIUS) / RADIUS
            val dA = hypot(gx - 0.94f * RADIUS, gy - 0.30f * RADIUS) / RADIUS
            val litU = max(0f, 1f - dU * 1.35f)
            val litA = max(0f, 1f - dA * 1.35f)
            val interf = 1f + 0.68f * 0.22f *
                sin(t * 2.1f + gx * 0.31f + gy * 0.27f) *
                sin(t * 1.3f + gy * 0.19f - gx * 0.23f)
            var target = (0.16f + 0.52f * nz + 0.42f * (litU * eU + litA * eA)) * 1.15f * well * interf
            target = target.coerceIn(0f, 0.96f)
            target = target.toDouble().pow(1.0 / (1.0 + (2.6 - 1.0) * 0.35)).toFloat()
            val idx = j * COLS + i
            val value = if (state != null) {
                val prev = state.phosphor[idx]
                val v = prev + (target - prev) * (1f - 0.62f * 0.55f)
                state.phosphor[idx] = v
                v
            } else {
                target
            }
            val dotR = 0.78f * 1.12f * (0.72f + 0.28f * nz)
            val halo = max(0f, 0.55f * max(litU * eU, litA * eA) * nz - 0.08f)
            val f = 0.35f + 0.45f * nz
            var cr = tintBase[0] + (tintCore[0] - tintBase[0]) * f
            var cg = tintBase[1] + (tintCore[1] - tintBase[1]) * f
            var cb = tintBase[2] + (tintCore[2] - tintBase[2]) * f
            cr += (userBase[0] - cr) * 0.30f * litU * eU + (agentBase[0] - cr) * 0.30f * litA * eA
            cg += (userBase[1] - cg) * 0.30f * litU * eU + (agentBase[1] - cg) * 0.30f * litA * eA
            cb += (userBase[2] - cb) * 0.30f * litU * eU + (agentBase[2] - cb) * 0.30f * litA * eA
            val dim = 0.55f + 0.45f * well
            out += Cell(
                gx, gy, dotR, value, halo,
                Color(
                    (cr * dim).coerceIn(0f, 1f),
                    (cg * dim).coerceIn(0f, 1f),
                    (cb * dim).coerceIn(0f, 1f),
                ),
            )
        }
    }
    return out
}

@Composable
fun WispOrb(modifier: Modifier = Modifier, cells: List<Cell>? = null) {
    val computed = cells ?: remember { thinkingCells(1f) }
    Canvas(modifier) {
        val ppp = size.minDimension / (2f * (RADIUS + 10f))
        val cx = size.width / 2f
        val cy = size.height / 2f
        val plateR = RADIUS * ppp
        val shadowR = (RADIUS - 14.4f) * ppp
        // Bayangan bawah (shader: alpha 0.42, geser glow.w = 2.13pt).
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(cx - shadowR, cy + 2.13f * ppp - shadowR),
            size = Size(shadowR * 2f, shadowR * 2f),
        )
        // Pelat: (15, 16, 20)/255, alpha 0.94.
        drawCircle(
            color = Color(15f / 255f, 16f / 255f, 20f / 255f, 0.94f),
            radius = plateR,
            center = Offset(cx, cy),
        )
        // Halo dulu, baru inti dot.
        for (c in computed) {
            if (c.halo > 0.01f) {
                drawCircle(
                    color = c.color.copy(alpha = c.halo),
                    radius = c.dotR * 2f * ppp,
                    center = Offset(cx + c.x * ppp, cy + c.y * ppp),
                )
            }
        }
        for (c in computed) {
            drawCircle(
                color = c.color.copy(alpha = c.alpha),
                radius = c.dotR * ppp,
                center = Offset(cx + c.x * ppp, cy + c.y * ppp),
            )
        }
        // Rim hairline di dekat limb.
        for (k in 0..2) {
            drawCircle(
                color = Color(200f / 255f, 220f / 255f, 1f, (0.10f - k * 0.027f).coerceAtLeast(0.01f)),
                radius = plateR - k * 1.2f * ppp,
                center = Offset(cx, cy),
                style = Stroke(width = 2f),
            )
        }
    }
}

@Composable
fun WispWorkingRow(modifier: Modifier = Modifier) {
    Row(
        modifier.background(Color(0xFF141416)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WispOrb(Modifier.size(36.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text("Bekerja", fontSize = 27.sp, color = Color(0xFFECECEE))
            Text("Berpikir…", fontSize = 16.sp, color = Color(0xFF9AA3B2))
        }
    }
}
