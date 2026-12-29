package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared high-detail 3D engineering primitives for marine machinery cutaway renderers.
 * Used by both [drawCompressor3DScene] and [drawCentrifugalPump3DScene] to keep
 * rendering fidelity consistent and source files modular.
 */

internal fun MutableList<DrawCommand3D>.addShadowEllipseFloor(
    cam: Camera3D,
    center: Vec3,
    radiusX: Float,
    radiusZ: Float,
    alpha: Float = 0.38f,
    segments: Int = 24
) {
    val pts = (0 until segments).map { i ->
        val a = (i.toFloat() / segments) * 2f * PI.toFloat()
        cam.project(Vec3(center.x + radiusX * cos(a), center.y, center.z + radiusZ * sin(a)))
    }
    add(DrawCommand3D(-5.4f) {
        val path = Path().apply {
            pts.forEachIndexed { idx, p -> if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
            close()
        }
        drawPath(path, color = Color(0xFF070B11).copy(alpha = alpha))
    })
}

internal fun MutableList<DrawCommand3D>.addDiscX(
    cam: Camera3D,
    center: Vec3,
    radius: Float,
    color: Color,
    alpha: Float = 1f,
    segments: Int = 18,
    strokeColor: Color? = Color.White.copy(alpha = 0.16f)
) {
    val pts = (0 until segments).map { i ->
        val a = (i.toFloat() / segments) * 2f * PI.toFloat()
        cam.project(Vec3(center.x, center.y + radius * cos(a), center.z + radius * sin(a)))
    }
    val avgDepth = pts.map { it.depth }.average().toFloat()
    add(DrawCommand3D(avgDepth) {
        val path = Path().apply {
            pts.forEachIndexed { idx, p -> if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
            close()
        }
        drawPath(path, color = color.copy(alpha = alpha))
        if (strokeColor != null) {
            drawPath(path, color = strokeColor.copy(alpha = strokeColor.alpha * alpha), style = Stroke(width = 1.dp.toPx()))
        }
    })
}

internal fun MutableList<DrawCommand3D>.addTorusRingX(
    cam: Camera3D,
    center: Vec3,
    radius: Float,
    color: Color,
    tubeThicknessDp: Float = 4.2f,
    segments: Int = 22,
    alpha: Float = 1f,
    angleOffset: Float = 0f
) {
    for (i in 0 until segments) {
        val a0 = angleOffset + (i.toFloat() / segments) * 2f * PI.toFloat()
        val a1 = angleOffset + ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
        val midA = (a0 + a1) * 0.5f
        val p0 = cam.project(Vec3(center.x, center.y + radius * cos(a0), center.z + radius * sin(a0)))
        val p1 = cam.project(Vec3(center.x, center.y + radius * cos(a1), center.z + radius * sin(a1)))
        val nWorld = Vec3(0f, cos(midA), sin(midA))
        val shaded = shadeColor(color, nWorld, cam, ambient = 0.42f).copy(alpha = alpha)
        val depth = (p0.depth + p1.depth) * 0.5f
        add(DrawCommand3D(depth) {
            val w = tubeThicknessDp.dp.toPx() * (p0.scale / 58f).coerceIn(0.65f, 1.9f)
            drawLine(
                color = lerp(shaded, Color.Black, 0.25f),
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = w + 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = shaded,
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = w,
                cap = StrokeCap.Round
            )
        })
    }
}

internal fun MutableList<DrawCommand3D>.addTorusRingY(
    cam: Camera3D,
    center: Vec3,
    radius: Float,
    color: Color,
    tubeThicknessDp: Float = 4.0f,
    segments: Int = 22,
    alpha: Float = 1f
) {
    for (i in 0 until segments) {
        val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
        val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
        val midA = (a0 + a1) * 0.5f
        val p0 = cam.project(Vec3(center.x + radius * cos(a0), center.y, center.z + radius * sin(a0)))
        val p1 = cam.project(Vec3(center.x + radius * cos(a1), center.y, center.z + radius * sin(a1)))
        val nWorld = Vec3(cos(midA), 0.25f, sin(midA))
        val shaded = shadeColor(color, nWorld, cam, ambient = 0.44f).copy(alpha = alpha)
        val depth = (p0.depth + p1.depth) * 0.5f
        add(DrawCommand3D(depth) {
            val w = tubeThicknessDp.dp.toPx() * (p0.scale / 58f).coerceIn(0.65f, 1.9f)
            drawLine(
                color = lerp(shaded, Color.Black, 0.25f),
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = w + 1.1.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = shaded,
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = w,
                cap = StrokeCap.Round
            )
        })
    }
}

internal fun MutableList<DrawCommand3D>.addHelicalSpringX(
    cam: Camera3D,
    startX: Float,
    endX: Float,
    centerY: Float,
    centerZ: Float,
    radius: Float,
    turns: Float,
    wireColor: Color,
    wireThicknessDp: Float = 2.6f,
    phaseOffset: Float = 0f,
    stepsPerTurn: Int = 10
) {
    val totalSteps = (turns * stepsPerTurn).toInt().coerceAtLeast(10)
    for (i in 0 until totalSteps) {
        val t0 = i.toFloat() / totalSteps
        val t1 = (i + 1).toFloat() / totalSteps
        val a0 = phaseOffset + t0 * turns * 2f * PI.toFloat()
        val a1 = phaseOffset + t1 * turns * 2f * PI.toFloat()
        val x0 = startX + (endX - startX) * t0
        val x1 = startX + (endX - startX) * t1
        val v0 = Vec3(x0, centerY + radius * cos(a0), centerZ + radius * sin(a0))
        val v1 = Vec3(x1, centerY + radius * cos(a1), centerZ + radius * sin(a1))
        val p0 = cam.project(v0)
        val p1 = cam.project(v1)
        val midA = (a0 + a1) * 0.5f
        val shaded = shadeColor(wireColor, Vec3(0f, cos(midA), sin(midA)), cam, ambient = 0.5f)
        val depth = (p0.depth + p1.depth) * 0.5f
        add(DrawCommand3D(depth) {
            val strokePx = wireThicknessDp.dp.toPx() * (p0.scale / 58f).coerceIn(0.65f, 1.85f)
            drawLine(
                color = Color(0xFF0F172A).copy(alpha = 0.55f),
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = strokePx + 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = shaded,
                start = Offset(p0.x, p0.y),
                end = Offset(p1.x, p1.y),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        })
    }
}

internal fun MutableList<DrawCommand3D>.addFlangeWithBoltsX(
    cam: Camera3D,
    centerLeft: Vec3,
    radius: Float,
    thickness: Float,
    flangeColor: Color,
    boltColor: Color = Color(0xFFD5E0EC),
    boltCount: Int = 6,
    boltCircleFactor: Float = 0.78f,
    phaseAngle: Float = 0f,
    segments: Int = 18
) {
    addCylinderX(cam, centerLeft, radius, thickness, flangeColor, segments = segments)
    val boltRadius = radius * boltCircleFactor
    for (b in 0 until boltCount) {
        val a = phaseAngle + b * (2f * PI.toFloat() / boltCount)
        val by = centerLeft.y + boltRadius * cos(a)
        val bz = centerLeft.z + boltRadius * sin(a)
        addCylinderX(
            cam,
            Vec3(centerLeft.x - 0.022f, by, bz),
            radius = maxOf(0.022f, radius * 0.085f),
            length = thickness + 0.044f,
            color = boltColor,
            segments = 6
        )
    }
}

internal fun MutableList<DrawCommand3D>.addFlangeWithBoltsY(
    cam: Camera3D,
    centerBottom: Vec3,
    radius: Float,
    thickness: Float,
    flangeColor: Color,
    boltColor: Color = Color(0xFFD5E0EC),
    boltCount: Int = 6,
    boltCircleFactor: Float = 0.78f,
    segments: Int = 18
) {
    addCylinderY(cam, centerBottom, radius, thickness, flangeColor, segments = segments)
    val boltRadius = radius * boltCircleFactor
    for (b in 0 until boltCount) {
        val a = b * (2f * PI.toFloat() / boltCount)
        val bx = centerBottom.x + boltRadius * cos(a)
        val bz = centerBottom.z + boltRadius * sin(a)
        addCylinderY(
            cam,
            Vec3(bx, centerBottom.y - 0.022f, bz),
            radius = maxOf(0.022f, radius * 0.085f),
            height = thickness + 0.044f,
            color = boltColor,
            segments = 6
        )
    }
}

internal fun MutableList<DrawCommand3D>.addHexBoltY(
    cam: Camera3D,
    basePos: Vec3,
    radius: Float = 0.048f,
    height: Float = 0.06f,
    color: Color = Color(0xFFD2DCE8)
) {
    addCylinderY(cam, basePos, radius * 1.32f, height * 0.22f, Color(0xFF8B9AAF), segments = 10)
    addCylinderY(cam, Vec3(basePos.x, basePos.y + height * 0.22f, basePos.z), radius, height * 0.78f, color, segments = 6)
}

internal fun MutableList<DrawCommand3D>.addSpokedHandwheelY(
    cam: Camera3D,
    center: Vec3,
    radius: Float,
    color: Color,
    spokeCount: Int = 4,
    rotationOffset: Float = 0f
) {
    addTorusRingY(cam, center, radius, color, tubeThicknessDp = 3.8f, segments = 18)
    addCylinderY(cam, Vec3(center.x, center.y - 0.03f, center.z), radius * 0.22f, 0.06f, lerp(color, Color.White, 0.15f), segments = 10)
    for (s in 0 until spokeCount) {
        val a = rotationOffset + s * (2f * PI.toFloat() / spokeCount)
        val rimPt = Vec3(center.x + radius * cos(a), center.y, center.z + radius * sin(a))
        addPipeSegment3D(cam, center, rimPt, color, thicknessDp = 2.4f)
    }
}

internal fun MutableList<DrawCommand3D>.addSpokedHandwheelZ(
    cam: Camera3D,
    center: Vec3,
    radius: Float,
    color: Color,
    spokeCount: Int = 4
) {
    val segs = 18
    for (i in 0 until segs) {
        val a0 = (i.toFloat() / segs) * 2f * PI.toFloat()
        val a1 = ((i + 1).toFloat() / segs) * 2f * PI.toFloat()
        val p0 = cam.project(Vec3(center.x + radius * cos(a0), center.y + radius * sin(a0), center.z))
        val p1 = cam.project(Vec3(center.x + radius * cos(a1), center.y + radius * sin(a1), center.z))
        val depth = (p0.depth + p1.depth) * 0.5f
        add(DrawCommand3D(depth) {
            val w = 3.6.dp.toPx() * (p0.scale / 58f).coerceIn(0.65f, 1.85f)
            drawLine(lerp(color, Color.Black, 0.26f), Offset(p0.x, p0.y), Offset(p1.x, p1.y), w + 1.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color, Offset(p0.x, p0.y), Offset(p1.x, p1.y), w, cap = StrokeCap.Round)
        })
    }
    addSphere3D(cam, center, radius * 0.22f, lerp(color, Color.White, 0.2f))
    for (s in 0 until spokeCount) {
        val a = s * (2f * PI.toFloat() / spokeCount)
        val rimPt = Vec3(center.x + radius * cos(a), center.y + radius * sin(a), center.z)
        addPipeSegment3D(cam, center, rimPt, color, thicknessDp = 2.2f)
    }
}

internal fun MutableList<DrawCommand3D>.addSphere3D(
    cam: Camera3D,
    center: Vec3,
    radiusWorld: Float,
    color: Color,
    alpha: Float = 1f,
    highlightAlpha: Float = 0.72f
) {
    val p = cam.project(center)
    add(DrawCommand3D(p.depth) {
        val rPx = (radiusWorld * p.scale).coerceAtLeast(1.8.dp.toPx())
        drawCircle(color = lerp(color, Color.Black, 0.30f).copy(alpha = alpha), radius = rPx, center = Offset(p.x, p.y))
        drawCircle(color = color.copy(alpha = alpha), radius = rPx * 0.88f, center = Offset(p.x - rPx * 0.06f, p.y - rPx * 0.06f))
        if (highlightAlpha > 0f) {
            drawCircle(
                color = Color.White.copy(alpha = highlightAlpha * alpha),
                radius = rPx * 0.30f,
                center = Offset(p.x - rPx * 0.28f, p.y - rPx * 0.28f)
            )
        }
    })
}

/**
 * Analog industrial Bourdon-tube pressure gauge facing toward the viewer cleanly.
 * [normalizedValue] is clamped 0..1 where > 0.78 sits in the red danger zone.
 */
internal fun MutableList<DrawCommand3D>.addPressureGauge3D(
    cam: Camera3D,
    stemBase: Vec3,
    dialCenter: Vec3,
    normalizedValue: Float,
    radiusDp: Float = 11.5f,
    isDanger: Boolean = false
) {
    addPipeSegment3D(cam, stemBase, dialCenter, Color(0xFFD4A24C), thicknessDp = 3.2f)
    val p = cam.project(dialCenter)
    val clamped = normalizedValue.coerceIn(0f, 1f)
    add(DrawCommand3D(p.depth + 0.05f) {
        val rPx = radiusDp.dp.toPx() * (p.scale / 58f).coerceIn(0.75f, 1.55f)
        val c = Offset(p.x, p.y)
        // Outer metallic bezel
        drawCircle(color = Color(0xFF1E293B), radius = rPx + 2.dp.toPx(), center = c)
        drawCircle(color = if (isDanger) Color(0xFFEF4444) else Color(0xFF94A3B8), radius = rPx + 1.1.dp.toPx(), center = c)
        // Crisp white dial face
        drawCircle(color = Color(0xFFF8FAFC), radius = rPx * 0.88f, center = c)
        // Scale arc (green -> red zone)
        val arcSize = androidx.compose.ui.geometry.Size(rPx * 1.42f, rPx * 1.42f)
        val arcTL = Offset(c.x - rPx * 0.71f, c.y - rPx * 0.71f)
        drawArc(
            color = Color(0xFF16A34A),
            startAngle = 140f,
            sweepAngle = 185f,
            useCenter = false,
            topLeft = arcTL,
            size = arcSize,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFDC2626),
            startAngle = 325f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = arcTL,
            size = arcSize,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        // Tick marks
        for (t in 0..4) {
            val deg = (140f + t * 65f) * (PI.toFloat() / 180f)
            val iR = rPx * 0.56f
            val oR = rPx * 0.76f
            drawLine(
                color = Color(0xFF334155),
                start = Offset(c.x + iR * cos(deg), c.y + iR * sin(deg)),
                end = Offset(c.x + oR * cos(deg), c.y + oR * sin(deg)),
                strokeWidth = 1.dp.toPx()
            )
        }
        // Live oscillating needle
        val needleDeg = (140f + clamped * 260f) * (PI.toFloat() / 180f)
        val nLen = rPx * 0.68f
        drawLine(
            color = Color(0xFFDC2626),
            start = c,
            end = Offset(c.x + nLen * cos(needleDeg), c.y + nLen * sin(needleDeg)),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = Color(0xFF0F172A), radius = rPx * 0.16f, center = c)
    })
}

internal fun MutableList<DrawCommand3D>.addDomedCapY(
    cam: Camera3D,
    baseCenter: Vec3,
    radius: Float,
    domeHeight: Float,
    color: Color,
    alpha: Float = 0.85f,
    rings: Int = 4,
    segments: Int = 20
) {
    val sign = if (domeHeight >= 0f) 1f else -1f
    val absH = kotlin.math.abs(domeHeight)
    for (r in 0 until rings) {
        val phi0 = (r.toFloat() / rings) * (PI.toFloat() * 0.5f)
        val phi1 = ((r + 1).toFloat() / rings) * (PI.toFloat() * 0.5f)
        val rad0 = radius * cos(phi0)
        val rad1 = radius * cos(phi1)
        val y0 = baseCenter.y + sign * absH * sin(phi0)
        val y1 = baseCenter.y + sign * absH * sin(phi1)
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val midA = (a0 + a1) * 0.5f
            val midPhi = (phi0 + phi1) * 0.5f
            val v0 = Vec3(baseCenter.x + rad0 * cos(a0), y0, baseCenter.z + rad0 * sin(a0))
            val v1 = Vec3(baseCenter.x + rad0 * cos(a1), y0, baseCenter.z + rad0 * sin(a1))
            val v2 = Vec3(baseCenter.x + rad1 * cos(a1), y1, baseCenter.z + rad1 * sin(a1))
            val v3 = Vec3(baseCenter.x + rad1 * cos(a0), y1, baseCenter.z + rad1 * sin(a0))
            val nWorld = Vec3(cos(midA) * cos(midPhi), sign * sin(midPhi), sin(midA) * cos(midPhi))
            val shaded = shadeColor(color, nWorld, cam, ambient = 0.44f).copy(alpha = alpha)
            val p0 = cam.project(v0)
            val p1 = cam.project(v1)
            val p2 = cam.project(v2)
            val p3 = cam.project(v3)
            val avgDepth = (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25f
            add(DrawCommand3D(avgDepth) {
                val path = Path().apply {
                    moveTo(p0.x, p0.y)
                    lineTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                    close()
                }
                drawPath(path, color = shaded)
            })
        }
    }
}

internal fun MutableList<DrawCommand3D>.addSmoothPipeChain(
    cam: Camera3D,
    controlPts: List<Vec3>,
    color: Color,
    thicknessDp: Float = 4.4f,
    highlightGlow: Boolean = false,
    subdivisionsPerBend: Int = 5
) {
    if (controlPts.size < 2) return
    val smoothed = buildSmoothedPipePoints(controlPts, subdivisionsPerBend)
    for (i in 0 until smoothed.lastIndex) {
        addPipeSegment3D(cam, smoothed[i], smoothed[i + 1], color, thicknessDp, highlightGlow)
    }
}

internal fun buildSmoothedPipePoints(controlPts: List<Vec3>, subdivisionsPerBend: Int = 5): List<Vec3> {
    if (controlPts.size <= 2) return controlPts
    val out = ArrayList<Vec3>(controlPts.size * subdivisionsPerBend)
    out.add(controlPts.first())
    for (i in 1 until controlPts.lastIndex) {
        val prev = controlPts[i - 1]
        val curr = controlPts[i]
        val next = controlPts[i + 1]
        val entry = lerpVec3(prev, curr, 0.72f)
        val exit = lerpVec3(curr, next, 0.28f)
        for (s in 0..subdivisionsPerBend) {
            val t = s.toFloat() / subdivisionsPerBend
            val omt = 1f - t
            val pt = Vec3(
                omt * omt * entry.x + 2f * omt * t * curr.x + t * t * exit.x,
                omt * omt * entry.y + 2f * omt * t * curr.y + t * t * exit.y,
                omt * omt * entry.z + 2f * omt * t * curr.z + t * t * exit.z
            )
            out.add(pt)
        }
    }
    out.add(controlPts.last())
    return out
}

internal fun DrawScope.drawCalloutPill(
    proj: ProjectedPoint,
    textLayout: androidx.compose.ui.text.TextLayoutResult,
    accent: Color,
    canvasW: Float,
    canvasH: Float,
    topSafeDp: Float = 52f,
    bottomSafeDp: Float = 52f
) {
    val padH = 6.dp.toPx()
    val padV = 2.5.dp.toPx()
    val boxW = textLayout.size.width + padH * 2
    val boxH = textLayout.size.height + padV * 2
    val minLeft = 6.dp.toPx()
    val maxLeft = (canvasW - boxW - 6.dp.toPx()).coerceAtLeast(minLeft)
    val left = (proj.x - boxW * 0.5f).coerceIn(minLeft, maxLeft)
    val top = proj.y - boxH * 0.5f
    if (top > topSafeDp.dp.toPx() && top + boxH < canvasH - bottomSafeDp.dp.toPx()) {
        val corner = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
        drawRoundRect(
            color = Color(0xDC1B2430),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(boxW, boxH),
            cornerRadius = corner
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.72f),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(boxW, boxH),
            cornerRadius = corner,
            style = Stroke(width = 1.dp.toPx())
        )
        drawText(
            textLayoutResult = textLayout,
            topLeft = Offset(left + padH, top + padV)
        )
    }
}
