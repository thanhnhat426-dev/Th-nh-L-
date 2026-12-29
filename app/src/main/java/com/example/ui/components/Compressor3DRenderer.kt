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

internal data class DrawCommand3D(
    val depth: Float,
    val draw: DrawScope.() -> Unit
)

internal fun dot(a: Vec3, b: Vec3): Float = a.x * b.x + a.y * b.y + a.z * b.z

internal fun cross(a: Vec3, b: Vec3): Vec3 = Vec3(
    a.y * b.z - a.z * b.y,
    a.z * b.x - a.x * b.z,
    a.x * b.y - a.y * b.x
)

internal fun normalize(v: Vec3): Vec3 {
    val len = kotlin.math.sqrt(v.x * v.x + v.y * v.y + v.z * v.z)
    return if (len > 1e-5f) Vec3(v.x / len, v.y / len, v.z / len) else Vec3(0f, 1f, 0f)
}

internal val LightDir = normalize(Vec3(-0.45f, 0.78f, 0.55f))

internal fun shadeColor(base: Color, normalWorld: Vec3, cam: Camera3D, ambient: Float = 0.44f): Color {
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

internal fun MutableList<DrawCommand3D>.addQuad(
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

internal fun MutableList<DrawCommand3D>.addBox3D(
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

internal fun MutableList<DrawCommand3D>.addCylinderY(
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

internal fun MutableList<DrawCommand3D>.addDiscY(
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

internal fun MutableList<DrawCommand3D>.addCylinderX(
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

internal fun MutableList<DrawCommand3D>.addPipeSegment3D(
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

internal fun MutableList<DrawCommand3D>.addParticle3D(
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

internal fun lerpVec3(a: Vec3, b: Vec3, t: Float): Vec3 =
    Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t)

internal fun samplePath3D(points: List<Vec3>, t: Float): Vec3 {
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
    stage1Bar: Float,
    stage2Bar: Float,
    isEnglish: Boolean,
    textMeasurer: TextMeasurer
) {
    val w = size.width
    val h = size.height

    // Studio radial atmosphere background
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF2B3A4E), Color(0xFF17202B)),
            center = Offset(w * 0.5f, h * 0.46f),
            radius = max(w, h) * 0.75f
        )
    )

    val baseScale = min(w, h) * 0.132f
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

    val cmds = ArrayList<DrawCommand3D>(620)

    // 1. Workshop Deck Grid & Grounded Contact Shadows
    val floorY = -1.28f
    val gridMinX = -3.8f
    val gridMaxX = 3.8f
    val gridMinZ = -2.0f
    val gridMaxZ = 2.0f
    val gridColor = Color(0xFF314156)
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
    // Soft grounded floor contact shadows
    cmds.addShadowEllipseFloor(cam, Vec3(-0.35f, floorY + 0.005f, 0f), 2.65f, 1.12f, alpha = 0.40f)
    cmds.addShadowEllipseFloor(cam, Vec3(2.48f, floorY + 0.005f, 0f), 0.72f, 0.72f, alpha = 0.42f)

    // Shared Industrial Marine Palette
    val marineGreen = Color(0xFF2B6B4F)
    val marineGreenLight = Color(0xFF3E8C69)
    val marineGreenDark = Color(0xFF1F4D39)
    val steelSlate = Color(0xFF536378)
    val darkIron = Color(0xFF2D3947)
    val brightSteel = Color(0xFFC9D6E5)
    val brassColor = Color(0xFFD5A44E)
    val motorAxisY = -0.56f

    // 2. Heavy Stepped Steel Baseplate (Skid) + Side Rails + 6 Anchor Bolts
    cmds.addBox3D(cam, Vec3(-0.35f, -1.16f, 0f), Vec3(4.92f, 0.22f, 1.88f), marineGreenDark)
    cmds.addBox3D(cam, Vec3(-0.35f, -1.04f, 0.84f), Vec3(4.84f, 0.09f, 0.16f), marineGreen)
    cmds.addBox3D(cam, Vec3(-0.35f, -1.04f, -0.84f), Vec3(4.84f, 0.09f, 0.16f), marineGreen)
    // Rubber vibration mounts under baseplate corners
    for (mx in listOf(-2.55f, -0.35f, 1.85f)) {
        for (mz in listOf(-0.78f, 0.78f)) {
            cmds.addBox3D(cam, Vec3(mx, -1.25f, mz), Vec3(0.24f, 0.07f, 0.24f), Color(0xFF18202B))
            cmds.addHexBoltY(cam, Vec3(mx, -1.00f, mz), radius = 0.044f, height = 0.065f)
        }
    }

    // 3. Mitsubishi 11 kW Electric Motor (left side)
    // Cast mounting feet with bolts
    cmds.addBox3D(cam, Vec3(-1.85f, -0.95f, 0.36f), Vec3(1.12f, 0.22f, 0.22f), marineGreen)
    cmds.addBox3D(cam, Vec3(-1.85f, -0.95f, -0.36f), Vec3(1.12f, 0.22f, 0.22f), marineGreen)
    for (fx in listOf(-2.22f, -1.48f)) {
        for (fz in listOf(-0.38f, 0.38f)) {
            cmds.addHexBoltY(cam, Vec3(fx, -0.84f, fz), radius = 0.036f, height = 0.055f)
        }
    }
    // Stator barrel + front drive-end shield
    cmds.addCylinderX(cam, Vec3(-2.46f, motorAxisY, 0f), radius = 0.44f, length = 1.18f, color = marineGreen, segments = 24)
    cmds.addCylinderX(cam, Vec3(-1.32f, motorAxisY, 0f), radius = 0.36f, length = 0.12f, color = marineGreenLight, segments = 20)
    // 8 crisp radial cooling fins + axial ribs along motor barrel matching Mitsubishi photo
    for (rIdx in 0..7) {
        val rx = -2.38f + rIdx * 0.135f
        cmds.addCylinderX(cam, Vec3(rx, motorAxisY, 0f), radius = 0.482f, length = 0.032f, color = marineGreenLight, segments = 20)
    }
    for (af in 0 until 12) {
        val fa = (af.toFloat() / 12f) * 2f * PI.toFloat()
        if (sin(fa) < -0.75f) continue
        cmds.addPipeSegment3D(
            cam,
            Vec3(-2.40f, motorAxisY + 0.47f * sin(fa), 0.47f * cos(fa)),
            Vec3(-1.38f, motorAxisY + 0.47f * sin(fa), 0.47f * cos(fa)),
            if (sin(fa) > 0.2f) marineGreenLight else marineGreenDark,
            thicknessDp = 2.0f
        )
    }
    // Domed rear fan shroud + radial ventilation grille
    cmds.addCylinderX(cam, Vec3(-2.70f, motorAxisY, 0f), radius = 0.41f, length = 0.24f, color = marineGreenDark, segments = 20)
    cmds.addTorusRingX(cam, Vec3(-2.70f, motorAxisY, 0f), radius = 0.34f, color = darkIron, tubeThicknessDp = 2.6f, segments = 18)
    for (gs in 0..3) {
        val ga = gs * (PI.toFloat() * 0.25f)
        val pA = Vec3(-2.71f, motorAxisY + 0.34f * cos(ga), 0.34f * sin(ga))
        val pB = Vec3(-2.71f, motorAxisY - 0.34f * cos(ga), -0.34f * sin(ga))
        cmds.addPipeSegment3D(cam, pA, pB, darkIron, thicknessDp = 1.8f)
    }
    // Top lifting eyebolt
    cmds.addTorusRingX(cam, Vec3(-1.86f, motorAxisY + 0.56f, 0f), radius = 0.075f, color = brightSteel, tubeThicknessDp = 2.6f, segments = 14)
    cmds.addCylinderY(cam, Vec3(-1.86f, motorAxisY + 0.44f, 0f), radius = 0.045f, height = 0.08f, color = brightSteel, segments = 10)
    // Bolted terminal box on front side + cable gland
    cmds.addBox3D(cam, Vec3(-1.84f, motorAxisY + 0.14f, 0.50f), Vec3(0.36f, 0.30f, 0.20f), marineGreenLight)
    cmds.addBox3D(cam, Vec3(-1.84f, motorAxisY + 0.14f, 0.605f), Vec3(0.30f, 0.24f, 0.03f), marineGreenDark)
    cmds.addCylinderY(cam, Vec3(-1.84f, motorAxisY - 0.06f, 0.52f), radius = 0.045f, height = 0.10f, color = brassColor, segments = 10)
    // Bright OEM Nameplate badge
    cmds.addBox3D(cam, Vec3(-1.84f, motorAxisY - 0.18f, 0.46f), Vec3(0.34f, 0.14f, 0.025f), Color(0xFFCBD5E1))

    // 4. Direct Shaft Coupling (twin hubs + rubber spider + 4 bolts) & Guard Frame
    cmds.addCylinderX(cam, Vec3(-1.26f, motorAxisY, 0f), radius = 0.082f, length = 0.62f, color = brightSteel, segments = 14)
    val couplingAngle = crankAngleRad
    cmds.addFlangeWithBoltsX(
        cam = cam,
        centerLeft = Vec3(-1.10f, motorAxisY, 0f),
        radius = 0.19f,
        thickness = 0.09f,
        flangeColor = Color(0xFF7D8FA4),
        boltCount = 4,
        phaseAngle = couplingAngle
    )
    // Rubber elastomer spider damper ring
    cmds.addCylinderX(cam, Vec3(-1.01f, motorAxisY, 0f), radius = 0.175f, length = 0.07f, color = Color(0xFF1A222D), segments = 16)
    cmds.addFlangeWithBoltsX(
        cam = cam,
        centerLeft = Vec3(-0.94f, motorAxisY, 0f),
        radius = 0.19f,
        thickness = 0.09f,
        flangeColor = Color(0xFF7D8FA4),
        boltCount = 4,
        phaseAngle = couplingAngle
    )
    cmds.addParticle3D(
        cam,
        Vec3(-0.975f, motorAxisY + 0.195f * cos(couplingAngle), 0.195f * sin(couplingAngle)),
        Color(0xFFF59E0B),
        radiusDp = 2.6f
    )
    // Translucent mesh coupling guard
    cmds.addBox3D(
        cam = cam,
        center = Vec3(-0.975f, motorAxisY, 0f),
        size = Vec3(0.50f, 0.50f, 0.50f),
        color = marineGreen,
        alpha = 0.22f,
        strokeColor = Color(0xFF63CA8D).copy(alpha = 0.58f)
    )

    // 5. Cutaway Crankcase Housing + Oil Sump + Sight Glass + Rear Spoked Flywheel
    val lpX = -0.22f
    val hpX = 0.64f
    // Back wall solid-feeling shell, front cutaway transparent window
    cmds.addBox3D(cam, Vec3(0.21f, -0.56f, -0.50f), Vec3(1.66f, 0.90f, 0.12f), marineGreenDark)
    cmds.addBox3D(
        cam = cam,
        center = Vec3(0.21f, -0.56f, 0f),
        size = Vec3(1.64f, 0.88f, 1.04f),
        color = marineGreen,
        alpha = 0.22f,
        strokeColor = Color(0xFF63CA8D).copy(alpha = 0.62f)
    )
    // Corner cast pillars of crankcase
    for (cx in listOf(-0.57f, 0.99f)) {
        cmds.addBox3D(cam, Vec3(cx, -0.56f, 0.48f), Vec3(0.11f, 0.88f, 0.11f), marineGreen)
        cmds.addBox3D(cam, Vec3(cx, -0.56f, -0.48f), Vec3(0.11f, 0.88f, 0.11f), marineGreenDark)
    }
    // Oil sump bottom layer + translucent amber lube oil pool
    cmds.addBox3D(cam, Vec3(0.21f, -0.98f, 0f), Vec3(1.60f, 0.12f, 0.98f), darkIron)
    cmds.addBox3D(
        cam = cam,
        center = Vec3(0.21f, -0.89f, 0f),
        size = Vec3(1.50f, 0.12f, 0.88f),
        color = Color(0xFFC88A2E),
        alpha = 0.56f,
        strokeColor = Color(0xFFF5B752).copy(alpha = 0.5f)
    )
    // Front oil sight glass + brass bezel + drain plug
    cmds.addCylinderX(cam, Vec3(-0.63f, -0.82f, 0.30f), radius = 0.08f, length = 0.04f, color = brassColor, segments = 12)
    cmds.addSphere3D(cam, Vec3(0.21f, -0.85f, 0.53f), radiusWorld = 0.075f, color = Color(0xFFF59E0B), alpha = 0.92f)
    cmds.addPipeSegment3D(cam, Vec3(0.56f, -0.96f, 0.52f), Vec3(0.56f, -0.96f, 0.64f), brassColor, thicknessDp = 3.2f)

    // Main crankshaft & counterweighted bearing journal
    cmds.addCylinderX(cam, Vec3(-0.66f, motorAxisY, 0f), radius = 0.082f, length = 1.78f, color = brightSteel, segments = 14)
    cmds.addCylinderX(cam, Vec3(0.18f, motorAxisY, 0f), radius = 0.15f, length = 0.12f, color = steelSlate, segments = 14)

    // Rear End Spoked Balance Flywheel (x = 1.08) rotating synchronously
    val fwX = 1.10f
    cmds.addTorusRingX(cam, Vec3(fwX, motorAxisY, 0f), radius = 0.38f, color = Color(0xFF475569), tubeThicknessDp = 5.4f, segments = 24, angleOffset = crankAngleRad)
    cmds.addCylinderX(cam, Vec3(fwX - 0.04f, motorAxisY, 0f), radius = 0.12f, length = 0.08f, color = brightSteel, segments = 12)
    for (sp in 0..4) {
        val sa = crankAngleRad + sp * (2f * PI.toFloat() / 5f)
        cmds.addPipeSegment3D(
            cam,
            Vec3(fwX, motorAxisY, 0f),
            Vec3(fwX, motorAxisY + 0.36f * cos(sa), 0.36f * sin(sa)),
            Color(0xFF64748B),
            thicknessDp = 3.0f
        )
    }

    // Helper for detailed animated cylinder + finned jacket + ringed piston + conrod + head studs
    val cylBotY = -0.10f
    val cylHeight = 1.18f
    val crankRadius = 0.23f

    fun buildStageCylinder(
        cx: Float,
        radius: Float,
        angle: Float,
        chamberColor: Color,
        isCompressing: Boolean,
        isLowPressure: Boolean
    ) {
        val strokeNorm = (1f - cos(angle)) * 0.5f // 0 = TDC, 1 = BDC
        val pistonHeight = 0.27f
        val pistonBotY = (cylBotY + cylHeight - pistonHeight - 0.14f) - strokeNorm * 0.52f
        val pistonPin = Vec3(cx, pistonBotY + pistonHeight * 0.42f, 0f)
        val crankPin = Vec3(cx, motorAxisY + crankRadius * cos(angle), crankRadius * sin(angle))
        val oppWeight = Vec3(cx, motorAxisY - crankRadius * 0.78f * cos(angle), -crankRadius * 0.78f * sin(angle))

        // Crank counterweight lobe
        cmds.addPipeSegment3D(cam, Vec3(cx, motorAxisY, 0f), oppWeight, Color(0xFF3E4C5E), thicknessDp = 7.2f)
        // Crank arm & forged connecting rod
        cmds.addPipeSegment3D(cam, Vec3(cx, motorAxisY, 0f), crankPin, Color(0xFF8B9AAF), thicknessDp = 5.4f)
        cmds.addPipeSegment3D(cam, crankPin, pistonPin, Color(0xFFE2E8F0), thicknessDp = 5.0f)
        // Crankpin journal & wrist pin boss
        cmds.addSphere3D(cam, crankPin, radiusWorld = 0.068f, color = Color(0xFF68A4E0))
        cmds.addSphere3D(cam, pistonPin, radiusWorld = 0.048f, color = Color(0xFF94A3B8))

        // 3D Piston crown with 3 dark compression/oil rings
        cmds.addCylinderY(
            cam = cam,
            centerBottom = Vec3(cx, pistonBotY, 0f),
            radius = radius * 0.85f,
            height = pistonHeight,
            color = brightSteel,
            alpha = 0.98f,
            segments = 18
        )
        for (ri in 0..2) {
            cmds.addTorusRingY(
                cam = cam,
                center = Vec3(cx, pistonBotY + pistonHeight - 0.045f - ri * 0.055f, 0f),
                radius = radius * 0.86f,
                color = Color(0xFF1E293B),
                tubeThicknessDp = 2.1f,
                segments = 18
            )
        }

        // Compressed gas chamber volume above piston
        val gasHeight = max(0.08f, (cylBotY + cylHeight - 0.04f) - (pistonBotY + pistonHeight))
        val gasAlpha = if (!isRunning) 0.22f else if (isCompressing) 0.56f else 0.25f
        cmds.addCylinderY(
            cam = cam,
            centerBottom = Vec3(cx, pistonBotY + pistonHeight, 0f),
            radius = radius * 0.81f,
            height = gasHeight,
            color = chamberColor,
            alpha = gasAlpha,
            segments = 18,
            drawCaps = true,
            strokeAlpha = 0f
        )

        // Cylinder Liner / Water Jacket (translucent cutaway)
        val jacketColor = if (waterCoolingOpen) Color(0xFF3E84C9) else Color(0xFFDC5B5B)
        cmds.addCylinderY(
            cam = cam,
            centerBottom = Vec3(cx, cylBotY, 0f),
            radius = radius,
            height = cylHeight,
            color = jacketColor,
            alpha = 0.20f,
            segments = 20,
            drawCaps = false,
            strokeAlpha = 0.45f
        )
        // Base mounting flange + stacked cast cooling fins around cylinder barrel
        cmds.addFlangeWithBoltsY(
            cam = cam,
            centerBottom = Vec3(cx, cylBotY - 0.04f, 0f),
            radius = radius * 1.18f,
            thickness = 0.06f,
            flangeColor = marineGreen,
            boltCount = 6
        )
        for (fi in 0..4) {
            cmds.addTorusRingY(
                cam = cam,
                center = Vec3(cx, cylBotY + 0.16f + fi * 0.20f, 0f),
                radius = radius * 1.08f,
                color = lerp(marineGreenLight, jacketColor, 0.35f),
                tubeThicknessDp = 2.6f,
                segments = 20,
                alpha = 0.82f
            )
        }

        // Bolted Cylinder Head Block
        val headY = cylBotY + cylHeight
        cmds.addBox3D(
            cam = cam,
            center = Vec3(cx, headY + 0.11f, 0f),
            size = Vec3(radius * 2.18f, 0.22f, radius * 2.18f),
            color = marineGreenLight,
            alpha = 0.90f
        )
        // 4 Cylinder Head Studs
        val studOff = radius * 0.85f
        for (sx in listOf(-studOff, studOff)) {
            for (sz in listOf(-studOff, studOff)) {
                cmds.addHexBoltY(cam, Vec3(cx + sx, headY + 0.22f, sz), radius = 0.032f, height = 0.055f)
            }
        }

        // Live Suction & Delivery Plate Valve Caps
        val suctionOpen = isRunning && !isCompressing
        val deliveryOpen = isRunning && isCompressing
        cmds.addCylinderY(
            cam = cam,
            centerBottom = Vec3(cx - radius * 0.44f, headY + 0.22f, 0f),
            radius = radius * 0.30f,
            height = if (suctionOpen) 0.11f else 0.075f,
            color = if (suctionOpen) Color(0xFF38BDF8) else Color(0xFF475569),
            segments = 14
        )
        cmds.addCylinderY(
            cam = cam,
            centerBottom = Vec3(cx + radius * 0.44f, headY + 0.22f, 0f),
            radius = radius * 0.30f,
            height = if (deliveryOpen) 0.11f else 0.075f,
            color = if (deliveryOpen) Color(0xFFF59E0B) else Color(0xFF475569),
            segments = 14
        )

        // LP Side Cylindrical Air Intake Filter Drum with louvers
        if (isLowPressure) {
            val fCenter = Vec3(cx - radius * 1.48f, headY + 0.16f, 0.18f)
            cmds.addPipeSegment3D(cam, Vec3(cx - radius * 0.44f, headY + 0.26f, 0f), fCenter, steelSlate, thicknessDp = 3.8f)
            cmds.addCylinderY(cam, Vec3(fCenter.x, fCenter.y - 0.18f, fCenter.z), radius = 0.17f, height = 0.36f, color = Color(0xFF1D4D82), segments = 16)
            for (lv in 0..2) {
                cmds.addTorusRingY(cam, Vec3(fCenter.x, fCenter.y - 0.10f + lv * 0.10f, fCenter.z), radius = 0.175f, color = brightSteel, tubeThicknessDp = 1.6f, segments = 14)
            }
        }
    }

    val lpCompressing = sin(crankAngleRad) < 0f
    val hpCompressing = sin(crankAngleRad + PI.toFloat()) < 0f
    buildStageCylinder(
        cx = lpX,
        radius = 0.34f,
        angle = crankAngleRad,
        chamberColor = if (waterCoolingOpen) Color(0xFF56A8F0) else Color(0xFFE86666),
        isCompressing = lpCompressing,
        isLowPressure = true
    )
    buildStageCylinder(
        cx = hpX,
        radius = 0.23f,
        angle = crankAngleRad + PI.toFloat(),
        chamberColor = if (waterCoolingOpen) Color(0xFFF5A642) else Color(0xFFE86666),
        isCompressing = hpCompressing,
        isLowPressure = false
    )

    // 6. Tube-Bundle Intercooler between Stage 1 & Stage 2 (rear)
    val icCenter = Vec3(0.21f, 0.50f, -0.60f)
    val icColor = if (waterCoolingOpen) Color(0xFF4395DC) else Color(0xFFE26565)
    cmds.addFlangeWithBoltsY(cam, Vec3(icCenter.x, 0.12f, icCenter.z), radius = 0.27f, thickness = 0.06f, flangeColor = steelSlate, boltCount = 6)
    cmds.addFlangeWithBoltsY(cam, Vec3(icCenter.x, 0.88f, icCenter.z), radius = 0.27f, thickness = 0.06f, flangeColor = steelSlate, boltCount = 6)
    cmds.addCylinderY(
        cam = cam,
        centerBottom = Vec3(icCenter.x, 0.18f, icCenter.z),
        radius = 0.23f,
        height = 0.70f,
        color = icColor,
        alpha = 0.28f,
        segments = 18,
        drawCaps = false,
        strokeAlpha = 0.45f
    )
    // 5 internal vertical heat-exchange copper tubes
    for (ti in 0..4) {
        val ta = ti * (2f * PI.toFloat() / 5f)
        val tx = icCenter.x + 0.11f * cos(ta)
        val tz = icCenter.z + 0.11f * sin(ta)
        cmds.addPipeSegment3D(cam, Vec3(tx, 0.18f, tz), Vec3(tx, 0.88f, tz), Color(0xFFD99A5B), thicknessDp = 2.6f)
    }
    // Internal baffle rings
    for (br in 0..1) {
        cmds.addTorusRingY(cam, Vec3(icCenter.x, 0.38f + br * 0.28f, icCenter.z), radius = 0.18f, color = icColor, tubeThicknessDp = 2.2f, segments = 16)
    }
    // Live Stage-1 (LP) Interstage Pressure Gauge on intercooler top header
    cmds.addPressureGauge3D(
        cam = cam,
        stemBase = Vec3(icCenter.x, 0.92f, icCenter.z + 0.18f),
        dialCenter = Vec3(icCenter.x, 1.06f, icCenter.z + 0.34f),
        normalizedValue = (stage1Bar / 6f).coerceIn(0f, 1f),
        radiusDp = 9.5f,
        isDanger = !waterCoolingOpen && isRunning
    )

    // 7. Yanmar Oil-Water Separator + Analog Pressure Gauge + Condensate Drain Cock
    val sepX = 1.50f
    cmds.addFlangeWithBoltsY(cam, Vec3(sepX, -0.58f, 0f), radius = 0.28f, thickness = 0.06f, flangeColor = marineGreenDark, boltCount = 6)
    cmds.addCylinderY(cam, Vec3(sepX, -0.52f, 0f), radius = 0.24f, height = 1.22f, color = marineGreenLight, alpha = 0.88f, segments = 20)
    cmds.addFlangeWithBoltsY(cam, Vec3(sepX, 0.70f, 0f), radius = 0.28f, thickness = 0.06f, flangeColor = marineGreenDark, boltCount = 6)
    // Bottom brass drain pipe & mini valve
    cmds.addPipeSegment3D(cam, Vec3(sepX, -0.58f, 0f), Vec3(sepX, -0.98f, 0.26f), brassColor, thicknessDp = 3.2f)
    cmds.addSpokedHandwheelZ(cam, Vec3(sepX, -0.78f, 0.24f), radius = 0.085f, color = Color(0xFFDC2626), spokeCount = 3)
    // Live Stage-2 Separator Pressure Gauge
    val gaugeNorm2 = (stage2Bar / 36f).coerceIn(0f, 1f)
    cmds.addPressureGauge3D(
        cam = cam,
        stemBase = Vec3(sepX, 0.56f, 0.23f),
        dialCenter = Vec3(sepX, 0.66f, 0.44f),
        normalizedValue = gaugeNorm2,
        radiusDp = 11f,
        isDanger = !waterCoolingOpen && isRunning
    )

    // 8. Top Main Discharge Stop Valve & Spoked Handwheel
    cmds.addCylinderY(cam, Vec3(sepX, 0.76f, 0f), radius = 0.08f, height = 0.28f, color = steelSlate, segments = 12)
    cmds.addSpokedHandwheelY(cam, Vec3(sepX, 1.07f, 0f), radius = 0.21f, color = Color(0xFF22C55E), spokeCount = 4)

    // 9. Main Air Reservoir (Chai gió chính, domed heads + 3 legs + manhole + safety valve + live gauge)
    val tankX = 2.50f
    // Welded skirt pedestal ring & 3 legs
    cmds.addCylinderY(cam, Vec3(tankX, -1.24f, 0f), radius = 0.46f, height = 0.05f, color = steelSlate, segments = 18)
    for (leg in 0..2) {
        val la = leg * (2f * PI.toFloat() / 3f) + 0.4f
        val lx = tankX + 0.36f * cos(la)
        val lz = 0.36f * sin(la)
        cmds.addPipeSegment3D(cam, Vec3(lx, -1.22f, lz), Vec3(lx, -0.82f, lz), steelSlate, thicknessDp = 4.6f)
    }
    // Lower & Upper Elliptical Domed Heads
    cmds.addDomedCapY(cam, Vec3(tankX, -0.78f, 0f), radius = 0.45f, domeHeight = -0.22f, color = Color(0xFF7D8FA4), alpha = 0.50f)
    cmds.addDomedCapY(cam, Vec3(tankX, 0.80f, 0f), radius = 0.45f, domeHeight = 0.24f, color = Color(0xFF9FB0C4), alpha = 0.44f)
    // Translucent pressure shell
    cmds.addCylinderY(
        cam = cam,
        centerBottom = Vec3(tankX, -0.78f, 0f),
        radius = 0.45f,
        height = 1.58f,
        color = Color(0xFF93A5BB),
        alpha = 0.28f,
        segments = 24,
        drawCaps = false,
        strokeAlpha = 0.44f
    )
    // Welded seam girth bands
    cmds.addTorusRingY(cam, Vec3(tankX, -0.78f, 0f), radius = 0.455f, color = Color(0xFF64748B), tubeThicknessDp = 2.4f, segments = 22)
    cmds.addTorusRingY(cam, Vec3(tankX, 0.80f, 0f), radius = 0.455f, color = Color(0xFF64748B), tubeThicknessDp = 2.4f, segments = 22)
    // Live compressed air fill level inside tank
    val pressureFill = if (isRunning) (0.64f + 0.20f * (stage2Bar / 30f)).coerceIn(0.35f, 0.90f) else 0.40f
    cmds.addCylinderY(
        cam = cam,
        centerBottom = Vec3(tankX, -0.76f, 0f),
        radius = 0.40f,
        height = 1.50f * pressureFill,
        color = Color(0xFFE0A346),
        alpha = 0.44f,
        segments = 20,
        strokeAlpha = 0f
    )
    // Bolted front inspection manhole
    cmds.addFlangeWithBoltsX(
        cam = cam,
        centerLeft = Vec3(tankX - 0.04f, -0.18f, 0.45f),
        radius = 0.14f,
        thickness = 0.04f,
        flangeColor = steelSlate,
        boltCount = 6
    )
    // Top Safety Relief Valve (Van an toàn)
    cmds.addCylinderY(cam, Vec3(tankX - 0.18f, 1.01f, 0f), radius = 0.06f, height = 0.18f, color = brassColor, segments = 12)
    cmds.addCylinderY(cam, Vec3(tankX - 0.18f, 1.19f, 0f), radius = 0.085f, height = 0.12f, color = Color(0xFFDC2626), segments = 12)
    // Live Analog Tank Pressure Gauge
    cmds.addPressureGauge3D(
        cam = cam,
        stemBase = Vec3(tankX + 0.16f, 1.00f, 0.05f),
        dialCenter = Vec3(tankX + 0.18f, 1.24f, 0.22f),
        normalizedValue = if (isRunning) (stage2Bar / 34f).coerceIn(0.25f, 0.95f) else 0.28f,
        radiusDp = 12f,
        isDanger = stage2Bar > 29.5f
    )
    // Bottom tank condensate drain valve
    cmds.addPipeSegment3D(cam, Vec3(tankX, -1.00f, 0f), Vec3(tankX, -1.16f, 0.34f), brassColor, thicknessDp = 3.2f)
    cmds.addSpokedHandwheelZ(cam, Vec3(tankX, -1.12f, 0.38f), radius = 0.085f, color = Color(0xFFDC2626), spokeCount = 3)

    // 10. Cooling Water Loop & Red Spoked Cooling Valves (matching lab photo)
    val waterPipeColor = if (waterCoolingOpen) Color(0xFF4CA8F0) else Color(0xFFE56464)
    val valveCol = Color(0xFFDC2626)
    cmds.addSmoothPipeChain(
        cam,
        listOf(Vec3(-0.72f, -0.96f, 0.80f), Vec3(-0.42f, -0.68f, 0.62f), Vec3(lpX - 0.18f, 0.10f, 0.34f)),
        waterPipeColor, 3.8f, waterCoolingOpen && isRunning
    )
    cmds.addSmoothPipeChain(
        cam,
        listOf(Vec3(lpX + 0.08f, 0.35f, -0.34f), Vec3(icCenter.x, 0.28f, -0.44f), Vec3(hpX, 0.90f, -0.28f), Vec3(0.95f, -0.58f, 0.64f)),
        waterPipeColor, 3.6f, waterCoolingOpen && isRunning
    )
    // Realistic red spoked water valve handwheels
    cmds.addSpokedHandwheelY(cam, Vec3(-0.56f, -0.78f, 0.72f), radius = 0.145f, color = valveCol, spokeCount = 4)
    cmds.addSpokedHandwheelY(cam, Vec3(0.88f, -0.78f, 0.72f), radius = 0.145f, color = valveCol, spokeCount = 4)

    // 11. Smooth Curved Compressed Air Piping Network + Animated Flow Particles
    val lpHeadOut = Vec3(lpX + 0.12f, 1.32f, -0.10f)
    val icIn = Vec3(icCenter.x - 0.10f, 0.94f, icCenter.z)
    val icOut = Vec3(icCenter.x + 0.10f, 0.24f, icCenter.z)
    val hpHeadIn = Vec3(hpX - 0.10f, 1.32f, -0.10f)
    val hpHeadOut = Vec3(hpX + 0.10f, 1.32f, 0f)
    val sepIn = Vec3(sepX, 0.74f, 0f)
    val valveOut = Vec3(sepX, 0.96f, 0f)
    val tankTop = Vec3(tankX, 1.04f, 0f)

    val stage1Path = buildSmoothedPipePoints(listOf(lpHeadOut, Vec3(lpX + 0.16f, 1.34f, icCenter.z), icIn))
    val stage2IntakePath = buildSmoothedPipePoints(listOf(icOut, Vec3(hpX - 0.16f, 0.78f, icCenter.z), hpHeadIn))
    val stage2HighPath = buildSmoothedPipePoints(listOf(hpHeadOut, Vec3(1.06f, 1.30f, 0f), sepIn))
    val tankFillPath = buildSmoothedPipePoints(listOf(valveOut, Vec3(1.98f, 1.32f, 0f), tankTop))

    listOf(stage1Path, stage2IntakePath).forEach { pts ->
        for (i in 0 until pts.lastIndex) {
            cmds.addPipeSegment3D(cam, pts[i], pts[i + 1], Color(0xFF7B9CC2), thicknessDp = 4.2f)
        }
    }
    listOf(stage2HighPath, tankFillPath).forEach { pts ->
        for (i in 0 until pts.lastIndex) {
            cmds.addPipeSegment3D(cam, pts[i], pts[i + 1], Color(0xFFF1F5F9), thicknessDp = 4.8f)
        }
    }
    // Small flange collars on discharge line
    cmds.addFlangeWithBoltsY(cam, Vec3(tankX, 0.98f, 0f), radius = 0.13f, thickness = 0.05f, flangeColor = steelSlate, boltCount = 4)

    if (isRunning) {
        val basePhase = crankAngleRad / (2f * PI.toFloat())
        for (offsetIdx in 0..2) {
            val t = (basePhase + offsetIdx / 3f) % 1f
            cmds.addParticle3D(cam, samplePath3D(stage1Path, t), Color(0xFF56B2FA), radiusDp = 3.9f)
            cmds.addParticle3D(
                cam,
                samplePath3D(stage2IntakePath, t),
                if (waterCoolingOpen) Color(0xFF38BDF8) else Color(0xFFEF4444),
                radiusDp = 3.9f
            )
            cmds.addParticle3D(cam, samplePath3D(stage2HighPath, t), Color(0xFFF5A642), radiusDp = 4.3f)
            cmds.addParticle3D(cam, samplePath3D(tankFillPath, t), Color(0xFFFBBF24), radiusDp = 4.3f)
        }
    }

    // Painter's algorithm sort: back-to-front
    cmds.sortBy { it.depth }
    cmds.forEach { cmd -> cmd.draw.invoke(this) }

    // Floating 3D-projected engineering labels
    val anchors = listOf(
        Triple(Vec3(-1.86f, 0.16f, 0f), if (isEnglish) "11 kW Motor" else "Động cơ 11 kW", Color(0xFF52B77A)),
        Triple(Vec3(lpX - 0.15f, 1.66f, 0f), if (isEnglish) "Stage 1 (LP)" else "Cấp 1 (LP)", Color(0xFF68A4E0)),
        Triple(Vec3(icCenter.x, 1.12f, icCenter.z), if (isEnglish) "Intercooler" else "Sinh hàn", Color(0xFF38BDF8)),
        Triple(Vec3(hpX + 0.08f, 1.66f, 0f), if (isEnglish) "Stage 2 (HP)" else "Cấp 2 (HP)", Color(0xFFE0A346)),
        Triple(Vec3(tankX, 1.48f, 0f), if (isEnglish) "Air Tank 30 bar" else "Chai gió 30 bar", Color(0xFFFBBF24))
    )
    anchors.forEach { (worldPos, label, accent) ->
        val proj = cam.project(worldPos)
        val measured = textMeasurer.measure(
            text = label,
            style = TextStyle(
                color = Color(0xFFF1F5F9),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        drawCalloutPill(proj, measured, accent, w, h)
    }
}
