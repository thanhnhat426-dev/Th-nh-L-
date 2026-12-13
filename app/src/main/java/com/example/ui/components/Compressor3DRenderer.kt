package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

internal data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
}

internal data class ProjectedPoint(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

internal class Camera3D(
    val yawDeg: Float,
    val pitchDeg: Float,
    val zoom: Float,
    val centerX: Float,
    val centerY: Float,
    val panX: Float,
    val panY: Float,
    val baseScale: Float
) {
    private val yawRad = yawDeg * (PI.toFloat() / 180f)
    private val pitchRad = pitchDeg * (PI.toFloat() / 180f)
    private val cosY = cos(yawRad)
    private val sinY = sin(yawRad)
    private val cosP = cos(pitchRad)
    private val sinP = sin(pitchRad)
    private val cameraDist = 9.5f

    fun transform(p: Vec3): Vec3 {
        // Rotate around Y (yaw)
        val x1 = p.x * cosY + p.z * sinY
        val z1 = -p.x * sinY + p.z * cosY
        // Rotate around X (pitch)
        val y2 = p.y * cosP - z1 * sinP
        val z2 = p.y * sinP + z1 * cosP
        return Vec3(x1, y2, z2)
    }

    fun project(p: Vec3): ProjectedPoint {
        val t = transform(p)
        val perspective = cameraDist / max(2.2f, cameraDist - t.z)
        val totalScale = baseScale * zoom * perspective
        return ProjectedPoint(
            x = centerX + panX + t.x * totalScale,
            y = centerY + panY - t.y * totalScale,
            depth = t.z,
            scale = totalScale
        )
    }
}

private data class DrawCommand3D(
    val depth: Float,
    val draw: DrawScope.() -> Unit
)

private fun dot(a: Vec3, b: Vec3): Float = a.x * b.x + a.y * b.y + a.z * b.z

private fun cross(a: Vec3, b: Vec3): Vec3 = Vec3(
    a.y * b.z - a.z * b.y,
    a.z * b.x - a.x * b.z,
    a.x * b.y - a.y * b.x
)

private fun normalize(v: Vec3): Vec3 {
    val len = kotlin.math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z)
    return if (len > 1e-5f) Vec3(v.x / len, v.y / len, v.z / len) else Vec3(0f, 1f, 0f)
}

private val LightDir = normalize(Vec3(-0.45f, 0.78f, 0.55f))

private fun shadeColor(base: Color, normalWorld: Vec3, cam: Camera3D, ambient: Float = 0.44f): Color {
    val nView = cam.transform(normalWorld)
    val n = normalize(nView)
    val ndotl = max(0f, dot(n, LightDir))
    val factor = (ambient + (1f - ambient) * ndotl).coerceIn(0.28f, 1.15f)
    return if (factor <= 1f) {
        lerp(Color(0xFF0E141D), base, factor)
    } else {
        lerp(base, Color.White, (factor - 1f).coerceAtMost(0.22f))
    }
}

private fun MutableList<DrawCommand3D>.addQuad(
    cam: Camera3D,
    v0: Vec3,
    v1: Vec3,
    v2: Vec3,
    v3: Vec3,
    baseColor: Color,
    alpha: Float = 1f,
    strokeColor: Color? = null,
    cullBackface: Boolean = false
) {
    val t0 = cam.transform(v0)
    val t1 = cam.transform(v1)
    val t2 = cam.transform(v2)
    val t3 = cam.transform(v3)
    val normalView = normalize(cross(t1 - t0, t2 - t0))
    if (cullBackface && normalView.z < -0.05f) return

    val p0 = cam.project(v0)
    val p1 = cam.project(v1)
    val p2 = cam.project(v2)
    val p3 = cam.project(v3)
    val avgDepth = (t0.z + t1.z + t2.z + t3.z) * 0.25f

    val ndotl = max(0f, abs(dot(normalView, LightDir)))
    val lit = lerp(Color(0xFF101722), baseColor, (0.45f + 0.55f * ndotl).coerceIn(0.32f, 1f))
        .copy(alpha = alpha)

    add(DrawCommand3D(avgDepth) {
        val path = Path().apply {
            moveTo(p0.x, p0.y)
            lineTo(p1.x, p1.y)
            lineTo(p2.x, p2.y)
            lineTo(p3.x, p3.y)
            close()
        }
        drawPath(path, color = lit)
        if (strokeColor != null) {
            drawPath(
                path,
                color = strokeColor,
                style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
            )
        }
    })
}

private fun MutableList<DrawCommand3D>.addBox3D(
    cam: Camera3D,
    center: Vec3,
    size: Vec3,
    color: Color,
    alpha: Float = 1f,
    strokeColor: Color? = Color.White.copy(alpha = 0.14f)
) {
    val hx = size.x * 0.5f
    val hy = size.y * 0.5f
    val hz = size.z * 0.5f
    val p000 = Vec3(center.x - hx, center.y - hy, center.z - hz)
    val p100 = Vec3(center.x + hx, center.y - hy, center.z - hz)
    val p110 = Vec3(center.x + hx, center.y + hy, center.z - hz)
    val p010 = Vec3(center.x - hx, center.y + hy, center.z - hz)
    val p001 = Vec3(center.x - hx, center.y - hy, center.z + hz)
    val p101 = Vec3(center.x + hx, center.y - hy, center.z + hz)
    val p111 = Vec3(center.x + hx, center.y + hy, center.z + hz)
    val p011 = Vec3(center.x - hx, center.y + hy, center.z + hz)

    addQuad(cam, p001, p101, p111, p011, color, alpha, strokeColor) // +Z
    addQuad(cam, p100, p000, p010, p110, color, alpha, strokeColor) // -Z
    addQuad(cam, p101, p100, p110, p111, color, alpha, strokeColor) // +X
    addQuad(cam, p000, p001, p011, p010, color, alpha, strokeColor) // -X
    addQuad(cam, p011, p111, p110, p010, lerp(color, Color.White, 0.12f), alpha, strokeColor) // +Y
    addQuad(cam, p000, p100, p101, p001, lerp(color, Color.Black, 0.18f), alpha, strokeColor) // -Y
}

private fun MutableList<DrawCommand3D>.addCylinderY(
    cam: Camera3D,
    centerBottom: Vec3,
    radius: Float,
    height: Float,
    color: Color,
    alpha: Float = 1f,
    segments: Int = 18,
    drawCaps: Boolean = true,
    strokeAlpha: Float = 0.16f
) {
    val topY = centerBottom.y + height
    val botY = centerBottom.y

    for (i in 0 until segments) {
        val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
        val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
        val midA = (a0 + a1) * 0.5f

        val b0 = Vec3(centerBottom.x + radius * cos(a0), botY, centerBottom.z + radius * sin(a0))
        val b1 = Vec3(centerBottom.x + radius * cos(a1), botY, centerBottom.z + radius * sin(a1))
        val t1 = Vec3(centerBottom.x + radius * cos(a1), topY, centerBottom.z + radius * sin(a1))
        val t0 = Vec3(centerBottom.x + radius * cos(a0), topY, centerBottom.z + radius * sin(a0))

        val nWorld = Vec3(cos(midA), 0f, sin(midA))
        val shaded = shadeColor(color, nWorld, cam, ambient = 0.40f).copy(alpha = alpha)

        val pB0 = cam.project(b0)
        val pB1 = cam.project(b1)
        val pT1 = cam.project(t1)
        val pT0 = cam.project(t0)
        val avgDepth = (pB0.depth + pB1.depth + pT1.depth + pT0.depth) * 0.25f

        add(DrawCommand3D(avgDepth) {
            val path = Path().apply {
                moveTo(pB0.x, pB0.y)
                lineTo(pB1.x, pB1.y)
                lineTo(pT1.x, pT1.y)
                lineTo(pT0.x, pT0.y)
                close()
            }
            drawPath(path, color = shaded)
            if (strokeAlpha > 0f && alpha > 0.45f) {
                drawLine(
                    color = Color.White.copy(alpha = strokeAlpha * 0.45f),
                    start = Offset(pT0.x, pT0.y),
                    end = Offset(pT1.x, pT1.y),
                    strokeWidth = 0.9.dp.toPx()
                )
            }
        })
    }

    if (drawCaps) {
        addDiscY(cam, Vec3(centerBottom.x, topY, centerBottom.z), radius, lerp(color, Color.White, 0.14f), alpha, segments)
        addDiscY(cam, centerBottom, radius, lerp(color, Color.Black, 0.22f), alpha, segments)
    }
}

private fun MutableList<DrawCommand3D>.addDiscY(
    cam: Camera3D,
    center: Vec3,
    radius: Float,
    color: Color,
    alpha: Float = 1f,
    segments: Int = 18
) {
    val pts = (0 until segments).map { i ->
        val a = (i.toFloat() / segments) * 2f * PI.toFloat()
        cam.project(Vec3(center.x + radius * cos(a), center.y, center.z + radius * sin(a)))
    }
    val avgDepth = pts.map { it.depth }.average().toFloat()
    add(DrawCommand3D(avgDepth) {
        val path = Path().apply {
            pts.forEachIndexed { idx, pt ->
                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
            close()
        }
        drawPath(path, color = color.copy(alpha = alpha))
        drawPath(path, color = Color.White.copy(alpha = 0.18f * alpha), style = Stroke(width = 1.dp.toPx()))
    })
}

private fun MutableList<DrawCommand3D>.addCylinderX(
    cam: Camera3D,
    centerLeft: Vec3,
    radius: Float,
    length: Float,
    color: Color,
    alpha: Float = 1f,
    segments: Int = 18
) {
    val rightX = centerLeft.x + length
    val leftX = centerLeft.x

    for (i in 0 until segments) {
        val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
        val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
        val midA = (a0 + a1) * 0.5f

        val l0 = Vec3(leftX, centerLeft.y + radius * cos(a0), centerLeft.z + radius * sin(a0))
        val l1 = Vec3(leftX, centerLeft.y + radius * cos(a1), centerLeft.z + radius * sin(a1))
        val r1 = Vec3(rightX, centerLeft.y + radius * cos(a1), centerLeft.z + radius * sin(a1))
        val r0 = Vec3(rightX, centerLeft.y + radius * cos(a0), centerLeft.z + radius * sin(a0))

        val nWorld = Vec3(0f, cos(midA), sin(midA))
        val shaded = shadeColor(color, nWorld, cam, ambient = 0.42f).copy(alpha = alpha)

        val pL0 = cam.project(l0)
        val pL1 = cam.project(l1)
        val pR1 = cam.project(r1)
        val pR0 = cam.project(r0)
        val avgDepth = (pL0.depth + pL1.depth + pR1.depth + pR0.depth) * 0.25f

        add(DrawCommand3D(avgDepth) {
            val path = Path().apply {
                moveTo(pL0.x, pL0.y)
                lineTo(pL1.x, pL1.y)
                lineTo(pR1.x, pR1.y)
                lineTo(pR0.x, pR0.y)
                close()
            }
            drawPath(path, color = shaded)
        })
    }

    // Left & Right End Caps
    listOf(leftX to lerp(color, Color.Black, 0.15f), rightX to lerp(color, Color.White, 0.08f)).forEach { (cx, capColor) ->
        val pts = (0 until segments).map { i ->
            val a = (i.toFloat() / segments) * 2f * PI.toFloat()
            cam.project(Vec3(cx, centerLeft.y + radius * cos(a), centerLeft.z + radius * sin(a)))
        }
        val avgDepth = pts.map { it.depth }.average().toFloat()
        add(DrawCommand3D(avgDepth) {
            val path = Path().apply {
                pts.forEachIndexed { idx, pt -> if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y) }
                close()
            }
            drawPath(path, color = capColor.copy(alpha = alpha))
            drawPath(path, color = Color.White.copy(alpha = 0.18f * alpha), style = Stroke(width = 1.dp.toPx()))
        })
    }
}

private fun MutableList<DrawCommand3D>.addPipeSegment3D(
    cam: Camera3D,
    start: Vec3,
    end: Vec3,
    color: Color,
    thicknessDp: Float = 4.5f,
    highlightGlow: Boolean = false
) {
    val p0 = cam.project(start)
    val p1 = cam.project(end)
    val avgDepth = (p0.depth + p1.depth) * 0.5f
    add(DrawCommand3D(avgDepth) {
        val strokePx = thicknessDp.dp.toPx() * (p0.scale / 55f).coerceIn(0.65f, 1.9f)
        if (highlightGlow) {
            drawLine(
                color = color.copy(alpha = 0.25f),
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = strokePx * 1.9f,
                cap = StrokeCap.Round
            )
        }
        drawLine(
            color = lerp(color, Color.Black, 0.28f),
            start = Offset(p0.x, p0.y),
            end = Offset(p1.x, p1.y),
            strokeWidth = strokePx + 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(p0.x, p0.y),
            end = Offset(p1.x, p1.y),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
    })
}

private fun MutableList<DrawCommand3D>.addParticle3D(
    cam: Camera3D,
    pos: Vec3,
    color: Color,
    radiusDp: Float = 4.5f
) {
    val p = cam.project(pos)
    add(DrawCommand3D(p.depth + 0.04f) {
        val r = radiusDp.dp.toPx() * (p.scale / 55f).coerceIn(0.75f, 1.85f)
        drawCircle(color = color.copy(alpha = 0.35f), radius = r * 1.85f, center = Offset(p.x, p.y))
        drawCircle(color = color, radius = r, center = Offset(p.x, p.y))
        drawCircle(color = Color.White.copy(alpha = 0.8f), radius = r * 0.42f, center = Offset(p.x - r * 0.2f, p.y - r * 0.2f))
    })
}

private fun lerpVec3(a: Vec3, b: Vec3, t: Float): Vec3 =
    Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t)

private fun samplePath3D(points: List<Vec3>, t: Float): Vec3 {
    if (points.size < 2) return points.firstOrNull() ?: Vec3(0f, 0f, 0f)
    val clamped = t.coerceIn(0f, 0.9999f)
    val scaled = clamped * (points.size - 1)
    val idx = scaled.toInt().coerceIn(0, points.size - 2)
    val localT = scaled - idx
    return lerpVec3(points[idx], points[idx + 1], localT)
}

internal fun DrawScope.drawCompressor3DScene(
    yawDeg: Float,
    pitchDeg: Float,
    zoom: Float,
    panOffset: Offset,
    crankAngleRad: Float,
    isRunning: Boolean,
    waterCoolingOpen: Boolean,
    isEnglish: Boolean,
    textMeasurer: TextMeasurer
) {
    val w = size.width
    val h = size.height

    // Soft studio radial atmosphere background
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF263344), Color(0xFF1A222D)),
            center = Offset(w * 0.5f, h * 0.48f),
            radius = max(w, h) * 0.72f
        )
    )

    val baseScale = min(w, h) * 0.145f
    val cam = Camera3D(
        yawDeg = yawDeg,
        pitchDeg = pitchDeg,
        zoom = zoom,
        centerX = w * 0.5f,
        centerY = h * 0.56f,
        panX = panOffset.x,
        panY = panOffset.y,
        baseScale = baseScale
    )

    val cmds = ArrayList<DrawCommand3D>(260)

    // 1. 3D Floor Reference Grid (workshop deck)
    val floorY = -1.28f
    val gridMinX = -3.8f
    val gridMaxX = 3.8f
    val gridMinZ = -2.0f
    val gridMaxZ = 2.0f
    val gridColor = Color(0xFF314054)
    var gx = gridMinX
    while (gx <= gridMaxX + 0.01f) {
        val p0 = cam.project(Vec3(gx, floorY, gridMinZ))
        val p1 = cam.project(Vec3(gx, floorY, gridMaxZ))
        cmds.add(DrawCommand3D(-6f) {
            drawLine(gridColor, Offset(p0.x, p0.y), Offset(p1.x, p1.y), 1.dp.toPx())
        })
        gx += 0.76f
    }
    var gz = gridMinZ
    while (gz <= gridMaxZ + 0.01f) {
        val p0 = cam.project(Vec3(gridMinX, floorY, gz))
        val p1 = cam.project(Vec3(gridMaxX, floorY, gz))
        cmds.add(DrawCommand3D(-6f) {
            drawLine(gridColor, Offset(p0.x, p0.y), Offset(p1.x, p1.y), 1.dp.toPx())
        })
        gz += 0.66f
    }

    // 2. Common Steel Baseplate (Industrial Marine Green)
    val marineGreen = Color(0xFF2E6F52)
    val steelSlate = Color(0xFF5D6D82)
    val brightSteel = Color(0xFFB7C5D6)
    cmds.addBox3D(
        cam = cam,
        center = Vec3(-0.35f, -1.16f, 0f),
        size = Vec3(4.9f, 0.20f, 1.85f),
        color = marineGreen
    )

    // 3. Mitsubishi 11 kW Electric Motor (left side, x = -2.45 .. -1.20)
    val motorAxisY = -0.58f
    // Motor mounting feet
    cmds.addBox3D(cam, Vec3(-1.85f, -0.96f, 0f), Vec3(1.10f, 0.18f, 0.92f), marineGreen)
    // Motor stator ribbed housing
    cmds.addCylinderX(cam, Vec3(-2.45f, motorAxisY, 0f), radius = 0.44f, length = 1.15f, color = marineGreen, segments = 20)
    // Cooling ribs around motor
    for (rIdx in 0..4) {
        val rx = -2.35f + rIdx * 0.22f
        cmds.addCylinderX(cam, Vec3(rx, motorAxisY, 0f), radius = 0.47f, length = 0.045f, color = Color(0xFF3B8564), segments = 18)
    }
    // Terminal Box (side of motor)
    cmds.addBox3D(cam, Vec3(-1.82f, motorAxisY + 0.16f, 0.48f), Vec3(0.32f, 0.28f, 0.22f), Color(0xFF397C5E))
    // Rear Fan Shroud
    cmds.addCylinderX(cam, Vec3(-2.66f, motorAxisY, 0f), radius = 0.41f, length = 0.21f, color = Color(0xFF265C44), segments = 16)

    // 4. Direct Shaft Coupling & Green Coupling Guard (x = -1.25 .. -0.68)
    // Rotating shaft inside
    cmds.addCylinderX(cam, Vec3(-1.30f, motorAxisY, 0f), radius = 0.08f, length = 0.65f, color = brightSteel, segments = 10)
    // Coupling flange (rotates visually via marker nub)
    val couplingAngle = crankAngleRad
    val couplingMarker = Vec3(-1.0f, motorAxisY + 0.16f * cos(couplingAngle), 0.16f * sin(couplingAngle))
    cmds.addCylinderX(cam, Vec3(-1.08f, motorAxisY, 0f), radius = 0.17f, length = 0.16f, color = Color(0xFF8C9BAE), segments = 14)
    cmds.addParticle3D(cam, couplingMarker, Color(0xFFE0A346), radiusDp = 2.8f)
    // Translucent Coupling Guard
    cmds.addBox3D(
        cam = cam,
        center = Vec3(-1.00f, motorAxisY, 0f),
        size = Vec3(0.50f, 0.48f, 0.50f),
        color = marineGreen,
        alpha = 0.36f,
        strokeColor = Color(0xFF52B77A).copy(alpha = 0.55f)
    )

    // 5. Crankcase Housing (Cutaway front window feel)
    val lpX = -0.22f
    val hpX = 0.64f
    cmds.addBox3D(
        cam = cam,
        center = Vec3(0.21f, -0.58f, 0f),
        size = Vec3(1.62f, 0.88f, 1.06f),
        color = Color(0xFF2E6B50),
        alpha = 0.32f,
        strokeColor = Color(0xFF52B77A).copy(alpha = 0.6f)
    )
    // Oil sump bottom layer inside crankcase
    cmds.addBox3D(
        cam = cam,
        center = Vec3(0.21f, -0.92f, 0f),
        size = Vec3(1.52f, 0.14f, 0.96f),
        color = Color(0xFFB37928),
        alpha = 0.55f,
        strokeColor = Color(0xFFE0A346).copy(alpha = 0.45f)
    )

    // Main Crankshaft axis through crankcase
    cmds.addCylinderX(cam, Vec3(-0.68f, motorAxisY, 0f), radius = 0.085f, length = 1.72f, color = brightSteel, segments = 12)

    // Helper for animated 3D cylinder + piston + crankpin + conrod + valves
    val cylBotY = -0.14f
    val cylHeight = 1.18f
    val crankRadius = 0.24f

    fun buildStageCylinder(
        cx: Float,
        radius: Float,
        angle: Float,
        chamberColor: Color,
        isCompressing: Boolean
    ) {
        val strokeNorm = (1f - cos(angle)) * 0.5f // 0 = TDC (top), 1 = BDC (bottom)
        val pistonHeight = 0.26f
        val pistonBotY = (cylBotY + cylHeight - pistonHeight - 0.14f) - strokeNorm * 0.54f
        val pistonPin = Vec3(cx, pistonBotY + pistonHeight * 0.45f, 0f)
        val crankPin = Vec3(cx, motorAxisY + crankRadius * cos(angle), crankRadius * sin(angle))

        // Crankpin & connecting rod
        cmds.addPipeSegment3D(cam, Vec3(cx, motorAxisY, 0f), crankPin, Color(0xFF94A3B8), thicknessDp = 5.5f)
        cmds.addPipeSegment3D(cam, crankPin, pistonPin, Color(0xFFE2E8F0), thicknessDp = 5.2f)
        cmds.addParticle3D(cam, crankPin, Color(0xFF68A4E0), radiusDp = 3.8f)

        // 3D Piston inside cylinder
        cmds.addCylinderY(
            cam = cam,
            centerBottom = Vec3(cx, pistonBotY, 0f),
            radius = radius * 0.86f,
            height = pistonHeight,
            color = brightSteel,
            alpha = 0.96f,
            segments = 16
        )

        // Glowing compressed air volume above piston
        val gasHeight = max(0.08f, (cylBotY + cylHeight - 0.04f) - (pistonBotY + pistonHeight))
        val gasAlpha = if (!isRunning) 0.22f else if (isCompressing) 0.52f else 0.24f
        cmds.addCylinderY(
            cam = cam,
            centerBottom = Vec3(cx, pistonBotY + pistonHeight, 0f),
            radius = radius * 0.82f,
            height = gasHeight,
            color = chamberColor,
            alpha = gasAlpha,
            segments = 16,
            drawCaps = true,
            strokeAlpha = 0f
        )

        // Translucent Cylinder Barrel & Water Jacket outer rings
        cmds.addCylinderY(
            cam = cam,
            centerBottom = Vec3(cx, cylBotY, 0f),
            radius = radius,
            height = cylHeight,
            color = if (waterCoolingOpen) Color(0xFF4789C8) else Color(0xFFD65A5A),
            alpha = 0.22f,
            segments = 18,
            drawCaps = false,
            strokeAlpha = 0.45f
        )

        // Cylinder Head Block on top
        val headY = cylBotY + cylHeight
        cmds.addBox3D(
            cam = cam,
            center = Vec3(cx, headY + 0.11f, 0f),
            size = Vec3(radius * 2.15f, 0.22f, radius * 2.15f),
            color = Color(0xFF347A5B),
            alpha = 0.88f
        )

        // Suction & Delivery Plate Valve Indicators on Cylinder Head
        val suctionOpen = isRunning && !isCompressing
        val deliveryOpen = isRunning && isCompressing
        cmds.addBox3D(
            cam = cam,
            center = Vec3(cx - radius * 0.45f, headY + 0.24f, 0f),
            size = Vec3(radius * 0.55f, 0.08f, radius * 0.65f),
            color = if (suctionOpen) Color(0xFF68A4E0) else Color(0xFF4B5B70)
        )
        cmds.addBox3D(
            cam = cam,
            center = Vec3(cx + radius * 0.45f, headY + 0.24f, 0f),
            size = Vec3(radius * 0.55f, 0.08f, radius * 0.65f),
            color = if (deliveryOpen) Color(0xFFE0A346) else Color(0xFF4B5B70)
        )
    }

    val lpCompressing = sin(crankAngleRad) < 0f
    val hpCompressing = sin(crankAngleRad + PI.toFloat()) < 0f
    buildStageCylinder(
        cx = lpX,
        radius = 0.34f,
        angle = crankAngleRad,
        chamberColor = if (waterCoolingOpen) Color(0xFF5DA4EB) else Color(0xFFE27272),
        isCompressing = lpCompressing
    )
    buildStageCylinder(
        cx = hpX,
        radius = 0.23f,
        angle = crankAngleRad + PI.toFloat(),
        chamberColor = if (waterCoolingOpen) Color(0xFFE0A346) else Color(0xFFE27272),
        isCompressing = hpCompressing
    )

    // 6. 3D Intercooler between Stage 1 & Stage 2 (rear-center, z = -0.58)
    val icCenter = Vec3(0.21f, 0.48f, -0.56f)
    val icColor = if (waterCoolingOpen) Color(0xFF4F94D4) else Color(0xFFD95B5B)
    cmds.addCylinderY(
        cam = cam,
        centerBottom = Vec3(icCenter.x, 0.16f, icCenter.z),
        radius = 0.22f,
        height = 0.72f,
        color = icColor,
        alpha = 0.36f,
        segments = 16,
        strokeAlpha = 0.4f
    )
    // Internal cooling coil rings
    for (ring in 0..2) {
        cmds.addDiscY(
            cam,
            Vec3(icCenter.x, 0.30f + ring * 0.18f, icCenter.z),
            radius = 0.16f,
            color = icColor,
            alpha = 0.85f
        )
    }

    // 7. 3D Yanmar Cooler & Oil-Water Separator (x = 1.48)
    val sepX = 1.46f
    cmds.addCylinderY(
        cam = cam,
        centerBottom = Vec3(sepX, -0.55f, 0f),
        radius = 0.24f,
        height = 1.24f,
        color = Color(0xFF398262),
        alpha = 0.82f,
        segments = 18
    )
    // Drain pipe at bottom of separator
    cmds.addPipeSegment3D(
        cam,
        Vec3(sepX, -0.55f, 0f),
        Vec3(sepX, -1.04f, 0.25f),
        color = Color(0xFFC98A3A),
        thicknessDp = 3f
    )

    // 8. Top Main Discharge Stop Valve & Handwheel
    val valvePos = Vec3(1.46f, 0.88f, 0f)
    cmds.addCylinderY(cam, Vec3(valvePos.x, 0.69f, 0f), radius = 0.08f, height = 0.26f, color = steelSlate, segments = 12)
    cmds.addDiscY(cam, Vec3(valvePos.x, 0.98f, 0f), radius = 0.21f, color = Color(0xFF479C75), alpha = 0.95f)

    // 9. Main Air Reservoir (Chai gió chính, right side x = 2.48)
    val tankX = 2.48f
    cmds.addBox3D(cam, Vec3(tankX, -1.06f, 0f), Vec3(0.95f, 0.24f, 0.88f), steelSlate)
    cmds.addCylinderY(
        cam = cam,
        centerBottom = Vec3(tankX, -0.94f, 0f),
        radius = 0.44f,
        height = 1.72f,
        color = Color(0xFF8C9BB0),
        alpha = 0.34f,
        segments = 20,
        strokeAlpha = 0.42f
    )
    // Animated pressure fill inside Air Receiver
    val pressureFill = if (isRunning) 0.72f + 0.14f * sin(crankAngleRad * 2f) else 0.42f
    cmds.addCylinderY(
        cam = cam,
        centerBottom = Vec3(tankX, -0.92f, 0f),
        radius = 0.39f,
        height = 1.66f * pressureFill,
        color = Color(0xFFE0A346),
        alpha = 0.48f,
        segments = 18,
        strokeAlpha = 0f
    )

    // 10. Cooling Water Piping & 2 Red Cooling Valves (Front of baseplate)
    val waterPipeColor = if (waterCoolingOpen) Color(0xFF55A6E8) else Color(0xFFE27272)
    val redValveColor = if (waterCoolingOpen) Color(0xFF52B77A) else Color(0xFFE27272)
    // Cooling Inlet + Outlet pipes along front
    cmds.addPipeSegment3D(cam, Vec3(-0.65f, -1.02f, 0.76f), Vec3(-0.35f, -0.60f, 0.56f), waterPipeColor, 4f, waterCoolingOpen && isRunning)
    cmds.addPipeSegment3D(cam, Vec3(-0.35f, -0.60f, 0.56f), Vec3(0.21f, 0.25f, -0.34f), waterPipeColor, 3.6f, waterCoolingOpen && isRunning)
    cmds.addPipeSegment3D(cam, Vec3(0.64f, 1.24f, -0.25f), Vec3(0.95f, -0.58f, 0.58f), waterPipeColor, 3.6f, waterCoolingOpen && isRunning)
    // Two Red Handwheel Valves
    cmds.addDiscY(cam, Vec3(-0.56f, -0.82f, 0.72f), radius = 0.14f, color = redValveColor, alpha = 0.96f)
    cmds.addDiscY(cam, Vec3(0.88f, -0.82f, 0.72f), radius = 0.14f, color = redValveColor, alpha = 0.96f)

    // 11. 3D Compressed Air Piping Network & Animated Airflow Particles
    val lpHeadOut = Vec3(lpX + 0.12f, 1.28f, -0.10f)
    val icIn = Vec3(icCenter.x - 0.10f, 0.88f, icCenter.z)
    val icOut = Vec3(icCenter.x + 0.10f, 0.24f, icCenter.z)
    val hpHeadIn = Vec3(hpX - 0.12f, 1.28f, -0.10f)
    val hpHeadOut = Vec3(hpX + 0.12f, 1.28f, 0f)
    val sepIn = Vec3(sepX, 0.68f, 0f)
    val valveOut = Vec3(sepX, 0.92f, 0f)
    val tankTop = Vec3(tankX, 0.86f, 0f)

    val stage1Path = listOf(lpHeadOut, Vec3(lpX + 0.16f, 1.12f, icCenter.z), icIn)
    val stage2IntakePath = listOf(icOut, Vec3(hpX - 0.18f, 0.72f, icCenter.z), hpHeadIn)
    val stage2HighPressurePath = listOf(hpHeadOut, Vec3(1.06f, 1.15f, 0f), sepIn)
    val tankFillPath = listOf(valveOut, Vec3(1.96f, 1.12f, 0f), tankTop)

    listOf(stage1Path, stage2IntakePath).forEach { pts ->
        for (i in 0 until pts.lastIndex) {
            cmds.addPipeSegment3D(cam, pts[i], pts[i + 1], Color(0xFF7B98BA), thicknessDp = 4.2f)
        }
    }
    listOf(stage2HighPressurePath, tankFillPath).forEach { pts ->
        for (i in 0 until pts.lastIndex) {
            cmds.addPipeSegment3D(cam, pts[i], pts[i + 1], Color(0xFFD6DCE6), thicknessDp = 4.5f)
        }
    }

    if (isRunning) {
        val basePhase = crankAngleRad / (2f * PI.toFloat())
        for (offsetIdx in 0..1) {
            val t = (basePhase + offsetIdx * 0.5f) % 1f
            cmds.addParticle3D(cam, samplePath3D(stage1Path, t), Color(0xFF68A4E0), radiusDp = 4.2f)
            cmds.addParticle3D(
                cam,
                samplePath3D(stage2IntakePath, t),
                if (waterCoolingOpen) Color(0xFF5BB2F0) else Color(0xFFE27272),
                radiusDp = 4.2f
            )
            cmds.addParticle3D(cam, samplePath3D(stage2HighPressurePath, t), Color(0xFFE0A346), radiusDp = 4.6f)
            cmds.addParticle3D(cam, samplePath3D(tankFillPath, t), Color(0xFFF0B85B), radiusDp = 4.6f)
        }
    }

    // Painter's algorithm sort: back-to-front by view-space Z depth
    cmds.sortBy { it.depth }
    cmds.forEach { cmd ->
        cmd.draw.invoke(this)
    }

    // Floating 3D-projected engineering labels
    val anchors = listOf(
        Triple(Vec3(-1.85f, 0.08f, 0f), if (isEnglish) "11 kW Motor" else "Động cơ 11 kW", Color(0xFF52B77A)),
        Triple(Vec3(lpX, 1.56f, 0f), if (isEnglish) "Stage 1 (LP)" else "Cấp 1 (LP)", Color(0xFF68A4E0)),
        Triple(Vec3(icCenter.x, 1.08f, icCenter.z), if (isEnglish) "Intercooler" else "Sinh hàn", Color(0xFF68A4E0)),
        Triple(Vec3(hpX, 1.56f, 0f), if (isEnglish) "Stage 2 (HP)" else "Cấp 2 (HP)", Color(0xFFE0A346)),
        Triple(Vec3(tankX, 1.04f, 0f), if (isEnglish) "Air Tank 30 bar" else "Chai gió 30 bar", Color(0xFFE0A346))
    )
    anchors.forEach { (worldPos, label, accent) ->
        val proj = cam.project(worldPos)
        val measured = textMeasurer.measure(
            text = label,
            style = TextStyle(
                color = Color(0xFFE6ECF3),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        val padH = 6.dp.toPx()
        val padV = 2.5.dp.toPx()
        val boxW = measured.size.width + padH * 2
        val boxH = measured.size.height + padV * 2
        val left = proj.x - boxW * 0.5f
        val top = proj.y - boxH * 0.5f
        if (left > 4f && left + boxW < w - 4f && top > 44.dp.toPx() && top + boxH < h - 44.dp.toPx()) {
            drawRoundRect(
                color = Color(0xD8202A37),
                topLeft = Offset(left, top),
                size = Size(boxW, boxH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = accent.copy(alpha = 0.65f),
                topLeft = Offset(left, top),
                size = Size(boxW, boxH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(left + padH, top + padV)
            )
        }
    }
}
