package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

internal enum class PumpCameraPreset(
    val titleVi: String,
    val titleEn: String,
    val yaw: Float,
    val pitch: Float,
    val zoom: Float
) {
    ISOMETRIC("3D Chuẩn", "Iso 3D", -28f, 18f, 1.0f),
    IMPELLER_CUTAWAY("Mặt cắt cánh", "Impeller", -72f, 8f, 1.28f),
    SEAL_CHAMBER("Làm kín trục", "Shaft Seal", -12f, 12f, 1.55f),
    TOP_VIEW("Từ trên", "Top View", -18f, 54f, 1.02f)
}

internal fun DrawScope.drawCentrifugalPump3DScene(
    yawDeg: Float,
    pitchDeg: Float,
    zoom: Float,
    panOffset: Offset,
    impellerAngleRad: Float,
    isRunning: Boolean,
    isCutaway: Boolean,
    useMechanicalSeal: Boolean,
    strainerBlocked: Boolean,
    flowM3h: Float,
    headM: Float,
    isEnglish: Boolean,
    textMeasurer: TextMeasurer
) {
    val w = size.width
    val h = size.height

    // Studio radial gradient matching the compressor 3D simulator
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF283749), Color(0xFF151E28)),
            center = Offset(w * 0.5f, h * 0.46f),
            radius = max(w, h) * 0.75f
        )
    )

    // Realistic high-frequency cavitation vibration when strainer is clogged
    val vibX = if (isRunning && strainerBlocked) sin(impellerAngleRad * 19f) * 0.018f else 0f
    val vibY = if (isRunning && strainerBlocked) cos(impellerAngleRad * 23f) * 0.018f else 0f

    val baseScale = min(w, h) * 0.142f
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

    val cmds = ArrayList<DrawCommand3D>(820)

    // 1. Workshop Deck Grid & Grounded Contact Shadow
    val floorY = -1.24f
    val gridColor = Color(0xFF304054)
    var gx = -3.6f
    while (gx <= 3.61f) {
        val p0 = cam.project(Vec3(gx, floorY, -1.9f))
        val p1 = cam.project(Vec3(gx, floorY, 1.9f))
        cmds.add(DrawCommand3D(-6f) {
            drawLine(gridColor, Offset(p0.x, p0.y), Offset(p1.x, p1.y), 1.dp.toPx())
        })
        gx += 0.72f
    }
    var gz = -1.9f
    while (gz <= 1.91f) {
        val p0 = cam.project(Vec3(-3.6f, floorY, gz))
        val p1 = cam.project(Vec3(3.6f, floorY, gz))
        cmds.add(DrawCommand3D(-6f) {
            drawLine(gridColor, Offset(p0.x, p0.y), Offset(p1.x, p1.y), 1.dp.toPx())
        })
        gz += 0.63f
    }
    cmds.addShadowEllipseFloor(cam, Vec3(-0.08f, floorY + 0.005f, 0f), 2.75f, 1.06f, alpha = 0.44f)

    // Authentic EBARA Lab Unit Palette (seafoam/mint industrial cast iron + red cutaway faces)
    val ebaraGreen = Color(0xFF4E9E84)
    val ebaraHighlight = Color(0xFF63B89C)
    val ebaraShadow = Color(0xFF326E5B)
    val ebaraDark = Color(0xFF1F4A3D)
    val cutawayRed = Color(0xFFC8322E)
    val cutawayRedDark = Color(0xFF931E1B)
    val bushRed = Color(0xFFC23B32)
    val couplingIron = Color(0xFF433C3A)
    val brightSteel = Color(0xFFD5DFEA)
    val steelDark = Color(0xFF56667A)
    val brassColor = Color(0xFFD4A642)
    val copperColor = Color(0xFFC26A2D)
    val shimBrown = Color(0xFF7C4F32)
    val axisY = -0.34f + vibY

    // 2. Common Cast-Iron Baseplate with oval/round lightening cutouts, 4 corner anchor bolts & raised motor pedestal
    cmds.addBox3D(cam, Vec3(0.0f, -1.13f, 0f), Vec3(4.66f, 0.18f, 1.72f), ebaraShadow)
    cmds.addBox3D(cam, Vec3(0.0f, -1.03f, 0.78f), Vec3(4.60f, 0.07f, 0.14f), ebaraGreen)
    cmds.addBox3D(cam, Vec3(0.0f, -1.03f, -0.78f), Vec3(4.60f, 0.07f, 0.14f), ebaraGreen)
    // Lightening/drainage cutouts on the baseplate top deck (dark recessed oval/round openings)
    for (cx in listOf(-1.68f, -0.72f, 0.24f)) {
        cmds.addDiscY(cam, Vec3(cx, -1.036f, 0.34f), radius = 0.21f, color = Color(0xFF1B2735), segments = 16)
        cmds.addDiscY(cam, Vec3(cx, -1.036f, -0.34f), radius = 0.21f, color = Color(0xFF1B2735), segments = 16)
        cmds.addTorusRingY(cam, Vec3(cx, -1.032f, 0.34f), radius = 0.21f, color = ebaraDark, tubeThicknessDp = 2.0f, segments = 16)
        cmds.addTorusRingY(cam, Vec3(cx, -1.032f, -0.34f), radius = 0.21f, color = ebaraDark, tubeThicknessDp = 2.0f, segments = 16)
    }
    // 4 Corner foundation anchor bolts + corner ears
    for (ax in listOf(-2.14f, 2.14f)) {
        for (az in listOf(-0.74f, 0.74f)) {
            cmds.addBox3D(cam, Vec3(ax, -1.21f, az), Vec3(0.26f, 0.06f, 0.26f), ebaraDark)
            cmds.addHexBoltY(cam, Vec3(ax, -1.00f, az), radius = 0.045f, height = 0.06f)
        }
    }
    // Raised cast-iron motor pedestal (integral with common baseplate)
    cmds.addBox3D(cam, Vec3(1.42f, -0.95f, 0f), Vec3(1.36f, 0.20f, 1.06f), ebaraShadow)
    cmds.addBox3D(cam, Vec3(1.42f, -0.84f, 0f), Vec3(1.32f, 0.04f, 1.02f), ebaraHighlight)

    // 3. 3-Phase TEFC Induction Motor (EBARA seafoam green + longitudinal axial cooling fins)
    // Dual cast mounting feet + anchor bolts
    cmds.addBox3D(cam, Vec3(1.42f, -0.78f, 0.36f), Vec3(1.08f, 0.14f, 0.20f), ebaraGreen)
    cmds.addBox3D(cam, Vec3(1.42f, -0.78f, -0.36f), Vec3(1.08f, 0.14f, 0.20f), ebaraGreen)
    for (fx in listOf(1.02f, 1.82f)) {
        for (fz in listOf(-0.37f, 0.37f)) {
            cmds.addHexBoltY(cam, Vec3(fx, -0.70f, fz), radius = 0.034f, height = 0.055f)
        }
    }

    if (!isCutaway) {
        // Full 5040FSJ TEFC Motor: solid seafoam-green barrel with longitudinal axial fins
        cmds.addCylinderX(cam, Vec3(0.82f, axisY, 0f), radius = 0.48f, length = 1.14f, color = ebaraGreen, segments = 24)
        cmds.addCylinderX(cam, Vec3(0.72f, axisY, 0f), radius = 0.37f, length = 0.12f, color = ebaraHighlight, segments = 20)
        // 16 Longitudinal axial cooling fins running along the motor frame (matching Photo 07 & 12)
        val finCount = 16
        for (fi in 0 until finCount) {
            val fa = (fi.toFloat() / finCount) * 2f * PI.toFloat()
            // Skip bottom foot zone
            if (sin(fa) < -0.72f) continue
            val finY = axisY + 0.505f * sin(fa)
            val finZ = 0.505f * cos(fa)
            cmds.addPipeSegment3D(
                cam = cam,
                start = Vec3(0.86f, finY, finZ),
                end = Vec3(1.90f, finY, finZ),
                color = if (sin(fa) > 0.2f) ebaraHighlight else ebaraShadow,
                thicknessDp = 2.6f
            )
        }
        // Rear fan cowl + intake grille
        cmds.addCylinderX(cam, Vec3(1.96f, axisY, 0f), radius = 0.45f, length = 0.26f, color = ebaraShadow, segments = 20)
        cmds.addTorusRingX(cam, Vec3(2.22f, axisY, 0f), radius = 0.36f, color = ebaraDark, tubeThicknessDp = 2.8f, segments = 20)
        for (gs in 0..3) {
            val ga = gs * (PI.toFloat() * 0.25f)
            cmds.addPipeSegment3D(
                cam,
                Vec3(2.23f, axisY + 0.36f * cos(ga), 0.36f * sin(ga)),
                Vec3(2.23f, axisY - 0.36f * cos(ga), -0.36f * sin(ga)),
                ebaraDark,
                thicknessDp = 1.9f
            )
        }
        // Side open-cap terminal box (Photo 02 & 12)
        cmds.addBox3D(cam, Vec3(1.38f, axisY + 0.04f, 0.50f), Vec3(0.38f, 0.28f, 0.16f), ebaraHighlight)
        cmds.addBox3D(cam, Vec3(1.38f, axisY + 0.04f, 0.585f), Vec3(0.28f, 0.20f, 0.03f), Color(0xFF1A222D))
        cmds.addCylinderY(cam, Vec3(1.38f, axisY - 0.12f, 0.50f), radius = 0.042f, height = 0.08f, color = Color(0xFF1A222D), segments = 10)
    } else {
        // Cutaway F102 Motor: open top/front shell with RED cut edges, stator core, copper windings, RED squirrel-cage rotor, 3-post U/V/W terminal block & exposed multi-blade fan!
        cmds.addCylinderX(cam, Vec3(0.82f, axisY, 0f), radius = 0.48f, length = 1.14f, color = ebaraGreen, alpha = 0.36f, segments = 22)
        // Solid lower back shell
        cmds.addBox3D(cam, Vec3(1.39f, axisY - 0.32f, -0.18f), Vec3(1.12f, 0.24f, 0.44f), ebaraShadow)
        // Longitudinal cooling fins on lower/back surface
        for (fi in 6..14) {
            val fa = (fi.toFloat() / 16f) * 2f * PI.toFloat()
            cmds.addPipeSegment3D(
                cam,
                Vec3(0.86f, axisY + 0.50f * sin(fa), 0.50f * cos(fa)),
                Vec3(1.90f, axisY + 0.50f * sin(fa), 0.50f * cos(fa)),
                ebaraShadow,
                thicknessDp = 2.4f
            )
        }
        // Bright RED cutaway frame cut-face bars (Photo 20, 22, 23)
        cmds.addBox3D(cam, Vec3(1.39f, axisY + 0.43f, 0.21f), Vec3(1.12f, 0.09f, 0.08f), cutawayRed)
        cmds.addBox3D(cam, Vec3(1.39f, axisY - 0.02f, 0.45f), Vec3(1.12f, 0.09f, 0.08f), cutawayRed)
        cmds.addBox3D(cam, Vec3(0.83f, axisY + 0.20f, 0.33f), Vec3(0.08f, 0.48f, 0.24f), cutawayRedDark)
        cmds.addBox3D(cam, Vec3(1.94f, axisY + 0.20f, 0.33f), Vec3(0.08f, 0.48f, 0.24f), cutawayRedDark)
        // Laminated stator steel core
        cmds.addCylinderX(cam, Vec3(1.06f, axisY, 0f), radius = 0.39f, length = 0.66f, color = steelDark, alpha = 0.72f, segments = 20)
        // Copper winding end-turns protruding at both ends of stator core (Photo 22)
        cmds.addTorusRingX(cam, Vec3(0.99f, axisY, 0f), radius = 0.32f, color = copperColor, tubeThicknessDp = 6.2f, segments = 18)
        cmds.addTorusRingX(cam, Vec3(1.78f, axisY, 0f), radius = 0.32f, color = copperColor, tubeThicknessDp = 6.2f, segments = 18)
        // Red-painted SQUIRREL-CAGE ROTOR with end-ring blades spinning live!
        cmds.addCylinderX(cam, Vec3(1.10f, axisY, 0f), radius = 0.22f, length = 0.58f, color = cutawayRed, segments = 18)
        // End rings (vòng ngắn mạch)
        cmds.addTorusRingX(cam, Vec3(1.09f, axisY, 0f), radius = 0.225f, color = Color(0xFF991B1B), tubeThicknessDp = 3.2f, segments = 18, angleOffset = impellerAngleRad)
        cmds.addTorusRingX(cam, Vec3(1.68f, axisY, 0f), radius = 0.225f, color = Color(0xFF991B1B), tubeThicknessDp = 3.2f, segments = 18, angleOffset = impellerAngleRad)
        // Rotating rotor bars / end-ring blower blades
        for (rb in 0..7) {
            val ra = impellerAngleRad + rb * (2f * PI.toFloat() / 8f)
            val ry = axisY + 0.232f * sin(ra)
            val rz = 0.232f * cos(ra)
            cmds.addPipeSegment3D(cam, Vec3(1.09f, ry, rz), Vec3(1.68f, ry, rz), Color(0xFFEF4444), thicknessDp = 1.9f)
        }
        // Exposed multi-blade rear cooling fan (cowl removed — Photo 20, 23)
        cmds.addCylinderX(cam, Vec3(2.04f, axisY, 0f), radius = 0.08f, length = 0.16f, color = brightSteel, segments = 12)
        cmds.addDiscX(cam, Vec3(2.12f, axisY, 0f), radius = 0.16f, color = ebaraShadow, segments = 14)
        for (fb in 0..7) {
            val ba = impellerAngleRad + fb * (2f * PI.toFloat() / 8f)
            cmds.addPipeSegment3D(
                cam,
                Vec3(2.12f, axisY + 0.10f * sin(ba), 0.10f * cos(ba)),
                Vec3(2.12f, axisY + 0.37f * sin(ba), 0.37f * cos(ba)),
                ebaraHighlight,
                thicknessDp = 3.6f
            )
        }
        // Open terminal block with 3 brass U / V / W posts (Photo 17)
        cmds.addBox3D(cam, Vec3(1.38f, axisY + 0.04f, 0.50f), Vec3(0.38f, 0.28f, 0.12f), ebaraHighlight)
        for (postIdx in -1..1) {
            cmds.addCylinderZSafe(
                cam = cam,
                center = Vec3(1.38f + postIdx * 0.095f, axisY + 0.04f, 0.58f),
                color = brassColor
            )
        }
    }
    // Lifting eye on top + OEM nameplate
    cmds.addCylinderY(cam, Vec3(1.04f, axisY + 0.46f, 0f), radius = 0.042f, height = 0.08f, color = ebaraHighlight, segments = 10)
    cmds.addTorusRingX(cam, Vec3(1.04f, axisY + 0.58f, 0f), radius = 0.072f, color = ebaraHighlight, tubeThicknessDp = 2.6f, segments = 14)
    cmds.addBox3D(cam, Vec3(1.40f, axisY + 0.34f, 0.40f), Vec3(0.34f, 0.13f, 0.025f), Color(0xFFDCE7EE))

    // 4. Flexible Flange Coupling with Cast-Iron Halves & RED Rubber Bushes (NO coupling guard on lab model — Photo 03 & 14)
    val couplingX = 0.42f
    cmds.addFlangeWithBoltsX(
        cam = cam,
        centerLeft = Vec3(couplingX - 0.19f, axisY, 0f),
        radius = 0.22f,
        thickness = 0.10f,
        flangeColor = couplingIron,
        boltCount = 6,
        phaseAngle = impellerAngleRad
    )
    // Gap between halves showing 6 bright RED rubber elastomer bush inserts around pins
    for (bi in 0..5) {
        val ba = impellerAngleRad + bi * (2f * PI.toFloat() / 6f)
        val by = axisY + 0.155f * cos(ba)
        val bz = 0.155f * sin(ba)
        cmds.addSphere3D(cam, Vec3(couplingX - 0.042f, by, bz), radiusWorld = 0.044f, color = bushRed, alpha = 0.98f)
    }
    cmds.addFlangeWithBoltsX(
        cam = cam,
        centerLeft = Vec3(couplingX + 0.01f, axisY, 0f),
        radius = 0.22f,
        thickness = 0.10f,
        flangeColor = couplingIron,
        boltCount = 6,
        phaseAngle = impellerAngleRad
    )
    // Subtle vertical nameplate riser plate on cutaway model (Photo 17 & 19)
    if (isCutaway) {
        cmds.addBox3D(cam, Vec3(couplingX - 0.03f, axisY + 0.02f, 0.40f), Vec3(0.32f, 0.34f, 0.04f), ebaraGreen)
        cmds.addBox3D(cam, Vec3(couplingX - 0.03f, axisY + 0.09f, 0.425f), Vec3(0.24f, 0.14f, 0.015f), Color(0xFFE2E8F0))
    }

    // 5. EBARA Open-Window Bearing Bracket (5040FSJ) / Lengthwise-Cut Bearing Housing with Brass Oil Cup (F102)
    cmds.addBox3D(cam, Vec3(-0.18f, -0.82f, 0f), Vec3(0.46f, 0.42f, 0.56f), ebaraShadow)
    if (!isCutaway) {
        // Solid cast green bracket with open side inspection window showing bright shaft + oval gland follower
        cmds.addBox3D(cam, Vec3(-0.08f, axisY + 0.01f, 0f), Vec3(0.56f, 0.48f, 0.44f), ebaraGreen)
        // Side open window cavity (front/back dark cutout frame)
        cmds.addBox3D(cam, Vec3(-0.46f, axisY, 0.23f), Vec3(0.34f, 0.26f, 0.03f), Color(0xFF1E293B))
        cmds.addBox3D(cam, Vec3(-0.46f, axisY, -0.23f), Vec3(0.34f, 0.26f, 0.03f), Color(0xFF1E293B))
        // Twin top/bottom bracket arch struts framing the open window
        cmds.addBox3D(cam, Vec3(-0.46f, axisY + 0.18f, 0f), Vec3(0.38f, 0.10f, 0.44f), ebaraHighlight)
        cmds.addBox3D(cam, Vec3(-0.46f, axisY - 0.18f, 0f), Vec3(0.38f, 0.10f, 0.44f), ebaraShadow)
        // Bracket top OEM nameplate
        cmds.addBox3D(cam, Vec3(-0.06f, axisY + 0.26f, 0f), Vec3(0.28f, 0.02f, 0.20f), Color(0xFFDCE7EE))
    } else {
        // Lengthwise-cut bearing housing with RED cut edges + 2 visible bearing seats + BRASS oil cup (Photo 18 & 19)
        cmds.addCylinderX(cam, Vec3(-0.46f, axisY, 0f), radius = 0.27f, length = 0.64f, color = ebaraGreen, alpha = 0.42f, segments = 20)
        cmds.addBox3D(cam, Vec3(-0.14f, axisY + 0.24f, 0.12f), Vec3(0.62f, 0.06f, 0.06f), cutawayRed)
        cmds.addBox3D(cam, Vec3(-0.14f, axisY - 0.05f, 0.26f), Vec3(0.62f, 0.06f, 0.06f), cutawayRed)
        cmds.addTorusRingX(cam, Vec3(-0.32f, axisY, 0f), radius = 0.19f, color = brightSteel, tubeThicknessDp = 4.6f, segments = 18)
        cmds.addTorusRingX(cam, Vec3(0.02f, axisY, 0f), radius = 0.19f, color = brightSteel, tubeThicknessDp = 4.6f, segments = 18)
        // Brass oil cup with lid on top of bearing housing
        cmds.addCylinderY(cam, Vec3(-0.15f, axisY + 0.24f, 0f), radius = 0.055f, height = 0.13f, color = brassColor, segments = 12)
        cmds.addCylinderY(cam, Vec3(-0.15f, axisY + 0.37f, 0f), radius = 0.072f, height = 0.045f, color = Color(0xFFE5B84F), segments = 12)
    }

    // 6. Bright Stainless Steel Shaft & Replaceable Shaft Sleeve
    val pumpX = -1.36f + vibX
    cmds.addCylinderX(cam, Vec3(pumpX - 0.20f, axisY, 0f), radius = 0.092f, length = 2.48f, color = brightSteel, segments = 16)
    cmds.addCylinderX(cam, Vec3(-0.98f + vibX, axisY, 0f), radius = 0.130f, length = 0.44f, color = Color(0xFFBFCBD9), segments = 16)

    // 7. Stuffing Box / Gland Follower (2 bolts/studs) or Mechanical Seal toggle
    val sealCenterX = -0.78f + vibX
    cmds.addCylinderX(
        cam = cam,
        centerLeft = Vec3(-1.04f + vibX, axisY, 0f),
        radius = 0.29f,
        length = 0.46f,
        color = ebaraShadow,
        alpha = if (isCutaway) 0.28f else 0.45f,
        segments = 18
    )
    if (!useMechanicalSeal) {
        for (i in 0..4) {
            val rx = -0.98f + vibX + i * 0.078f
            val isLantern = i == 2
            cmds.addTorusRingX(
                cam = cam,
                center = Vec3(rx, axisY, 0f),
                radius = 0.19f,
                color = if (isLantern) brassColor else Color(0xFF2B3544),
                tubeThicknessDp = if (isLantern) 4.2f else 4.6f,
                segments = 16
            )
        }
        // Oval 2-bolt gland follower (Photo 01, 10, 18)
        cmds.addFlangeWithBoltsX(
            cam = cam,
            centerLeft = Vec3(-0.61f + vibX, axisY, 0f),
            radius = 0.25f,
            thickness = 0.05f,
            flangeColor = ebaraHighlight,
            boltCount = 2
        )
        if (isRunning) {
            for (d in 0..2) {
                val t = ((impellerAngleRad / (2f * PI.toFloat())) * 1.45f + d * 0.33f) % 1f
                cmds.addSphere3D(cam, Vec3(sealCenterX + 0.04f, axisY - 0.22f - t * 0.62f, 0.05f), radiusWorld = 0.040f, color = Color(0xFF38BDF8), alpha = 0.90f)
            }
        }
    } else {
        cmds.addTorusRingX(cam, Vec3(-0.97f + vibX, axisY, 0f), radius = 0.195f, color = Color(0xFF0EA5E9), tubeThicknessDp = 5.0f, segments = 20)
        cmds.addTorusRingX(cam, Vec3(-0.91f + vibX, axisY, 0f), radius = 0.192f, color = Color(0xFF1E293B), tubeThicknessDp = 4.6f, segments = 20)
        cmds.addTorusRingX(cam, Vec3(-0.86f + vibX, axisY, 0f), radius = 0.165f, color = cutawayRed, tubeThicknessDp = 2.6f, segments = 18)
        cmds.addHelicalSpringX(
            cam = cam,
            startX = -0.84f + vibX,
            endX = -0.62f + vibX,
            centerY = axisY,
            centerZ = 0f,
            radius = 0.178f,
            turns = 4.2f,
            wireColor = brightSteel,
            wireThicknessDp = 2.5f,
            phaseOffset = impellerAngleRad
        )
    }

    // 8. Pump Foot + Thin Brown Shim Layer (Photo 11)
    cmds.addBox3D(cam, Vec3(pumpX, -0.92f, 0f), Vec3(0.46f, 0.20f, 1.12f), ebaraGreen)
    cmds.addBox3D(cam, Vec3(pumpX, -1.03f, 0f), Vec3(0.48f, 0.032f, 1.14f), shimBrown)

    // 9. EBARA Cast-Iron Spiral Volute Casing (with radial stiffening ribs; RED cut faces & exposed U-channel in Cutaway F102)
    val voluteSegs = 28
    val casingHalfW = 0.30f
    for (i in 0 until voluteSegs) {
        val a0 = (i.toFloat() / voluteSegs) * 2f * PI.toFloat()
        val a1 = ((i + 1).toFloat() / voluteSegs) * 2f * PI.toFloat()
        val r0 = 0.62f + 0.30f * (i.toFloat() / voluteSegs)
        val r1 = 0.62f + 0.30f * ((i + 1).toFloat() / voluteSegs)

        val b0 = Vec3(pumpX - casingHalfW, axisY + r0 * sin(a0), r0 * cos(a0))
        val b1 = Vec3(pumpX - casingHalfW, axisY + r1 * sin(a1), r1 * cos(a1))
        val f1 = Vec3(pumpX + casingHalfW, axisY + r1 * sin(a1), r1 * cos(a1))
        val f0 = Vec3(pumpX + casingHalfW, axisY + r0 * sin(a0), r0 * cos(a0))

        val isCutWindow = isCutaway && (i in 14..23)
        val alphaVal = when {
            isCutWindow -> 0.10f
            isCutaway -> 0.88f
            else -> 0.94f
        }
        val col = if (isCutWindow) ebaraHighlight else ebaraGreen
        cmds.addQuad(
            cam = cam,
            v0 = b0, v1 = b1, v2 = f1, v3 = f0,
            baseColor = col,
            alpha = alphaVal,
            strokeColor = ebaraDark.copy(alpha = 0.45f)
        )
    }
    // Red painted cutaway border edges on F102 volute window (Photo 16, 21, 24)
    if (isCutaway) {
        for (i in listOf(14, 23)) {
            val a = (i.toFloat() / voluteSegs) * 2f * PI.toFloat()
            val rr = 0.62f + 0.30f * (i.toFloat() / voluteSegs)
            cmds.addPipeSegment3D(
                cam,
                Vec3(pumpX - casingHalfW, axisY + rr * sin(a), rr * cos(a)),
                Vec3(pumpX + casingHalfW, axisY + rr * sin(a), rr * cos(a)),
                cutawayRed,
                thicknessDp = 5.4f
            )
        }
        cmds.addTorusRingX(cam, Vec3(pumpX - casingHalfW, axisY, 0f), radius = 0.72f, color = cutawayRed, tubeThicknessDp = 4.6f, segments = 22)
    } else {
        // Radial cast stiffening ribs on 5040FSJ volute (Photo 04 & 08)
        for (rib in 0 until 8) {
            val ra = rib * (2f * PI.toFloat() / 8f)
            val rIn = 0.40f
            val rOut = 0.70f + 0.12f * (rib / 8f)
            cmds.addPipeSegment3D(
                cam,
                Vec3(pumpX - casingHalfW - 0.02f, axisY + rIn * sin(ra), rIn * cos(ra)),
                Vec3(pumpX - casingHalfW - 0.02f, axisY + rOut * sin(ra), rOut * cos(ra)),
                ebaraHighlight,
                thicknessDp = 2.8f
            )
        }
    }
    // Perimeter split-casing hex bolts
    for (cb in 0 until 10) {
        val ca = (cb.toFloat() / 10f) * 2f * PI.toFloat()
        val rr = 0.68f + 0.24f * (cb.toFloat() / 10f)
        cmds.addCylinderX(
            cam = cam,
            centerLeft = Vec3(pumpX - casingHalfW - 0.03f, axisY + rr * sin(ca), rr * cos(ca)),
            radius = 0.034f,
            length = casingHalfW * 2f + 0.06f,
            color = brightSteel,
            segments = 6
        )
    }

    // Back shroud plate of volute casing
    val backPts = (0 until 24).map { i ->
        val a = (i.toFloat() / 24) * 2f * PI.toFloat()
        val rr = 0.64f + 0.24f * (i.toFloat() / 24f)
        cam.project(Vec3(pumpX + casingHalfW, axisY + rr * sin(a), rr * cos(a)))
    }
    val backDepth = backPts.map { it.depth }.average().toFloat()
    cmds.add(DrawCommand3D(backDepth - 0.02f) {
        val path = Path().apply {
            backPts.forEachIndexed { idx, p -> if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
            close()
        }
        drawPath(path, color = ebaraShadow.copy(alpha = if (isCutaway) 0.78f else 0.92f))
        drawPath(path, color = ebaraHighlight.copy(alpha = 0.50f), style = Stroke(width = 1.3.dp.toPx()))
    })

    // 10. Closed Impeller (painted RED on Cutaway F102 with front/back shrouds & domed cap nut — Photo 21 & 24)
    val hubRadius = 0.17f
    val outerR = 0.58f
    val impColor = if (isCutaway) cutawayRed else Color(0xFF94A3B8)
    val impVaneHi = if (isCutaway) Color(0xFFEA5450) else Color(0xFFCBD5E1)
    val impVaneLo = if (isCutaway) cutawayRedDark else steelDark
    cmds.addCylinderX(cam, Vec3(pumpX - 0.16f, axisY, 0f), radius = hubRadius, length = 0.30f, color = impColor, segments = 16)
    // Domed impeller cap nut (đai ốc dạng chụp) at suction eye
    cmds.addSphere3D(cam, Vec3(pumpX - 0.24f, axisY, 0f), radiusWorld = 0.095f, color = if (isCutaway) cutawayRedDark else brightSteel)
    // Back shroud plate
    val discPts = (0 until 24).map { i ->
        val a = (i.toFloat() / 24) * 2f * PI.toFloat() + impellerAngleRad
        cam.project(Vec3(pumpX + 0.13f, axisY + outerR * sin(a), outerR * cos(a)))
    }
    val discDepth = discPts.map { it.depth }.average().toFloat()
    cmds.add(DrawCommand3D(discDepth) {
        val path = Path().apply {
            discPts.forEachIndexed { idx, p -> if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
            close()
        }
        drawPath(path, color = impColor.copy(alpha = 0.86f))
        drawPath(path, color = Color.White.copy(alpha = 0.24f), style = Stroke(width = 1.dp.toPx()))
    })
    // 7 backward-curved impeller vanes
    val vaneCount = 7
    for (v in 0 until vaneCount) {
        val baseA = impellerAngleRad + v * (2f * PI.toFloat() / vaneCount)
        val vaneSteps = 6
        for (s in 0 until vaneSteps) {
            val f0 = s.toFloat() / vaneSteps
            val f1 = (s + 1).toFloat() / vaneSteps
            val rIn = hubRadius + (outerR - hubRadius) * f0
            val rOut = hubRadius + (outerR - hubRadius) * f1
            val ang0 = baseA - f0 * 0.78f
            val ang1 = baseA - f1 * 0.78f
            cmds.addQuad(
                cam = cam,
                v0 = Vec3(pumpX - 0.12f, axisY + rIn * sin(ang0), rIn * cos(ang0)),
                v1 = Vec3(pumpX + 0.12f, axisY + rIn * sin(ang0), rIn * cos(ang0)),
                v2 = Vec3(pumpX + 0.12f, axisY + rOut * sin(ang1), rOut * cos(ang1)),
                v3 = Vec3(pumpX - 0.12f, axisY + rOut * sin(ang1), rOut * cos(ang1)),
                baseColor = if (s >= 4) impVaneHi else impColor,
                alpha = if (isCutaway) 0.96f else 0.70f,
                strokeColor = impVaneLo.copy(alpha = 0.6f)
            )
        }
    }
    // Front shroud cut ring visible in cutaway mode
    if (isCutaway) {
        cmds.addTorusRingX(cam, Vec3(pumpX - 0.14f, axisY, 0f), radius = 0.44f, color = cutawayRed, tubeThicknessDp = 3.8f, segments = 20)
    }
    // Wear ring clearance band at suction eye
    cmds.addTorusRingX(
        cam = cam,
        center = Vec3(pumpX - casingHalfW - 0.03f, axisY, 0f),
        radius = 0.34f,
        color = brassColor,
        tubeThicknessDp = 4.8f,
        segments = 22
    )

    // 11. 4-Bolt Front Axial Suction Flange (50 mm) & 4-Bolt Top Discharge Flange (40 mm) + Knurled Brass Air Vent Cock
    val suctionColor = if (strainerBlocked) Color(0xFFE56464) else Color(0xFF38BDF8)
    cmds.addCylinderX(cam, Vec3(pumpX - 1.00f, axisY, 0f), radius = 0.25f, length = 0.70f, color = ebaraShadow, alpha = if (isCutaway) 0.48f else 0.92f, segments = 20)
    cmds.addFlangeWithBoltsX(
        cam = cam,
        centerLeft = Vec3(pumpX - 1.06f, axisY, 0f),
        radius = 0.39f,
        thickness = 0.085f,
        flangeColor = ebaraGreen,
        boltCount = 4
    )
    // Vertical Discharge Nozzle (taller neck matching EBARA) + 4-bolt top flange
    cmds.addCylinderY(cam, Vec3(pumpX, axisY + 0.72f, 0f), radius = 0.21f, height = 0.68f, color = ebaraShadow, alpha = if (isCutaway) 0.66f else 0.94f, segments = 20)
    cmds.addFlangeWithBoltsY(
        cam = cam,
        centerBottom = Vec3(pumpX, axisY + 1.34f, 0f),
        radius = 0.34f,
        thickness = 0.085f,
        flangeColor = ebaraGreen,
        boltCount = 4
    )
    // Knurled Brass Air Vent Cock (van xả khí bằng đồng) on top of casing (Photo 18 & 24)
    cmds.addCylinderY(cam, Vec3(pumpX + 0.26f, axisY + 0.78f, 0.12f), radius = 0.055f, height = 0.15f, color = brassColor, segments = 12)
    cmds.addCylinderY(cam, Vec3(pumpX + 0.26f, axisY + 0.93f, 0.12f), radius = 0.085f, height = 0.05f, color = Color(0xFFE9C46A), segments = 12)
    // Bottom drain plug
    cmds.addCylinderY(cam, Vec3(pumpX, axisY - 0.80f, 0f), radius = 0.055f, height = 0.10f, color = brightSteel, segments = 10)

    // Suction Basket Strainer Indicator (upstream)
    cmds.addCylinderX(
        cam = cam,
        centerLeft = Vec3(pumpX - 1.50f, axisY, 0f),
        radius = 0.29f,
        length = 0.40f,
        color = if (strainerBlocked) Color(0xFFB91C1C) else Color(0xFF334155),
        alpha = if (strainerBlocked) 0.80f else 0.42f,
        segments = 18
    )

    // Two Live Analog Pressure Gauges (Compound Gauge on suction, Pressure Gauge on discharge)
    val suctionGaugeNorm = when {
        !isRunning -> 0.32f
        strainerBlocked -> 0.08f
        else -> 0.42f + sin(impellerAngleRad * 2f) * 0.015f
    }
    val dischargeGaugeNorm = when {
        !isRunning -> 0.02f
        else -> (headM / 38f).coerceIn(0.15f, 0.92f) + if (strainerBlocked) sin(impellerAngleRad * 7f) * 0.055f else 0f
    }
    cmds.addPressureGauge3D(cam, Vec3(pumpX - 0.80f, axisY + 0.24f, 0f), Vec3(pumpX - 0.80f, axisY + 0.56f, 0.16f), suctionGaugeNorm, 10.5f, strainerBlocked && isRunning)
    cmds.addPressureGauge3D(cam, Vec3(pumpX, axisY + 1.04f, 0.22f), Vec3(pumpX, axisY + 1.12f, 0.48f), dischargeGaugeNorm, 11.5f, strainerBlocked && isRunning)

    // 12. Animated Flow Particles & Cavitation Vapor Bubbles
    if (isRunning) {
        val phaseBase = impellerAngleRad / (2f * PI.toFloat())
        val suctionFlowColor = if (strainerBlocked) Color(0xFFF87171) else Color(0xFF38BDF8)
        val dischargeFlowColor = if (strainerBlocked) Color(0xFFFB923C) else Color(0xFF2DD4BF)
        val speedFactor = (flowM3h / 120f).coerceIn(0.45f, 1.15f)
        val suctionPath = listOf(Vec3(pumpX - 1.50f, axisY, 0f), Vec3(pumpX - 0.80f, axisY, 0f), Vec3(pumpX - 0.14f, axisY, 0f))
        val dischargePath = buildSmoothedPipePoints(listOf(Vec3(pumpX, axisY + 0.56f, 0.20f), Vec3(pumpX, axisY + 1.05f, 0f), Vec3(pumpX, axisY + 1.66f, 0f)))

        for (p in 0..4) {
            val t = (phaseBase * speedFactor + p * 0.20f) % 1f
            cmds.addParticle3D(cam, samplePath3D(suctionPath, t), suctionFlowColor, radiusDp = 4.0f)
            cmds.addParticle3D(cam, samplePath3D(dischargePath, t), dischargeFlowColor, radiusDp = 4.2f)
            val swirlA = impellerAngleRad + p * (2f * PI.toFloat() / 5f)
            val swirlR = 0.24f + 0.46f * t
            cmds.addParticle3D(cam, Vec3(pumpX - 0.04f, axisY + swirlR * sin(swirlA), swirlR * cos(swirlA)), lerp(suctionFlowColor, dischargeFlowColor, t), radiusDp = 3.7f)
        }
        if (strainerBlocked) {
            for (b in 0..9) {
                val ba = impellerAngleRad * 2.2f + b * (2f * PI.toFloat() / 10f)
                val jitterR = 0.20f + 0.18f * absSin(impellerAngleRad * 3.4f + b * 1.9f)
                cmds.addSphere3D(
                    cam = cam,
                    center = Vec3(pumpX - 0.18f + (b % 3) * 0.09f, axisY + jitterR * sin(ba), jitterR * cos(ba)),
                    radiusWorld = if (b % 2 == 0) 0.068f else 0.052f,
                    color = if (b % 2 == 0) Color(0xFFFEE2E2) else Color(0xFFEF4444),
                    alpha = 0.92f
                )
            }
        }
    }

    cmds.addPipeSegment3D(cam, Vec3(pumpX - 1.72f, axisY, 0f), Vec3(pumpX - 1.50f, axisY, 0f), suctionColor, 3.4f, isRunning)
    cmds.addPipeSegment3D(cam, Vec3(pumpX, axisY + 1.43f, 0f), Vec3(pumpX, axisY + 1.74f, 0f), if (strainerBlocked) Color(0xFFFB923C) else Color(0xFF2DD4BF), 3.4f, isRunning)

    // Painter's algorithm sort
    cmds.sortBy { it.depth }
    cmds.forEach { cmd -> cmd.draw.invoke(this) }

    // 13. Floating Callout Pills
    val anchors = listOf(
        Triple(Vec3(pumpX - 1.30f, axisY + 0.56f, 0f), if (isEnglish) "Suction 50mm" else "Hút 50mm", suctionColor),
        Triple(Vec3(pumpX, axisY + 1.82f, 0f), if (isEnglish) "Discharge 40mm" else "Đẩy 40mm", Color(0xFF2DD4BF)),
        Triple(
            Vec3(pumpX, axisY - 0.98f, 0.34f),
            if (isCutaway) {
                if (isEnglish) "Closed Impeller (Red)" else "Cánh kín (F102)"
            } else {
                if (isEnglish) "Volute 5040FSJ" else "Vỏ xoắn 5040FSJ"
            },
            if (isCutaway) Color(0xFFF87171) else ebaraHighlight
        ),
        Triple(
            Vec3(sealCenterX, axisY + 0.72f, 0f),
            if (useMechanicalSeal) {
                if (isEnglish) "Mech. Seal" else "Phớt cơ khí"
            } else {
                if (isEnglish) "Gland Packing" else "Nắp ép tết"
            },
            if (strainerBlocked && useMechanicalSeal) Color(0xFFF87171) else Color(0xFF4ADE80)
        ),
        Triple(Vec3(couplingX, axisY + 0.50f, 0f), if (isEnglish) "Red Bush Coupling" else "Khớp nối đỏ (ko che)", bushRed),
        Triple(
            Vec3(1.42f, axisY + 0.96f, 0f),
            if (isCutaway) {
                if (isEnglish) "Squirrel-Cage Rotor" else "Rôto lồng sóc đỏ"
            } else {
                if (isEnglish) "TEFC Motor" else "Động cơ TEFC"
            },
            if (isCutaway) Color(0xFFF87171) else Color(0xFF60A5FA)
        )
    )
    anchors.forEach { (worldPos, label, accent) ->
        val proj = cam.project(worldPos)
        val measured = textMeasurer.measure(
            text = label,
            style = TextStyle(color = Color(0xFFF1F5F9), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        )
        drawCalloutPill(proj, measured, accent, w, h)
    }
}

private fun MutableList<DrawCommand3D>.addCylinderZSafe(
    cam: Camera3D,
    center: Vec3,
    color: Color
) {
    addSphere3D(cam, center, radiusWorld = 0.032f, color = color, alpha = 0.98f)
}

private fun absSin(x: Float): Float {
    val s = sin(x)
    return if (s < 0f) -s else s
}
