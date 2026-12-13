package com.example

import com.example.data.CompressorCatalog
import com.example.ui.components.Camera3D
import com.example.ui.components.CameraPreset
import com.example.ui.components.Compressor3DController
import com.example.ui.components.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogHasCompleteCurriculumData() {
        assertEquals(4, CompressorCatalog.principleStages.size)
        val compressorQuestions = CompressorCatalog.questionsForEquipment(CompressorCatalog.EQUIPMENT_ID)
        assertTrue(compressorQuestions.size >= 15)
        assertTrue(CompressorCatalog.generalSpecs.isNotEmpty())
        assertTrue(CompressorCatalog.motor50HzSpecs.isNotEmpty())
        assertTrue(CompressorCatalog.motor60HzSpecs.isNotEmpty())
        assertTrue(CompressorCatalog.safetyParameters.isNotEmpty())
        assertTrue(CompressorCatalog.safetyOperatingPrinciples.isNotEmpty())
        assertTrue(CompressorCatalog.equipmentLibrary.isNotEmpty())
        assertEquals(5, CompressorCatalog.observationTasks.size)
    }

    @Test
    fun bilingualEquipmentDatasetMatchesStructureAndTranslatesAllSections() {
        val vi = CompressorCatalog.localizedContent(isEnglish = false)
        val en = CompressorCatalog.localizedContent(isEnglish = true)

        assertEquals(vi.generalSpecs.size, en.generalSpecs.size)
        assertEquals(vi.motorSpecsCommon.size, en.motorSpecsCommon.size)
        assertEquals(vi.motor50HzSpecs.size, en.motor50HzSpecs.size)
        assertEquals(vi.motor60HzSpecs.size, en.motor60HzSpecs.size)
        assertEquals(vi.safetyParameters.size, en.safetyParameters.size)
        assertEquals(vi.safetyOperatingPrinciples.size, en.safetyOperatingPrinciples.size)
        assertEquals(vi.principleStages.size, en.principleStages.size)
        assertEquals(vi.componentParts.size, en.componentParts.size)
        assertEquals(vi.preStartSopSteps.size, en.preStartSopSteps.size)
        assertEquals(vi.manualStopSopSteps.size, en.manualStopSopSteps.size)
        assertEquals(vi.diagnosticCases.size, en.diagnosticCases.size)
        assertEquals(vi.observationTasks.size, en.observationTasks.size)
        assertEquals(vi.hotspotTitles.size, en.hotspotTitles.size)
        assertEquals(vi.hotspotDescriptions.size, en.hotspotDescriptions.size)

        assertNotEquals(vi.titleMain, en.titleMain)
        assertNotEquals(vi.summaryOverview, en.summaryOverview)
        assertNotEquals(vi.generalSpecs.first().label, en.generalSpecs.first().label)
        assertNotEquals(vi.safetyParameters.first().parameter, en.safetyParameters.first().parameter)
        assertNotEquals(vi.preStartSopSteps.first(), en.preStartSopSteps.first())
        assertTrue(en.motor50HzSpecs.all { it.value.isNotBlank() })
        assertTrue(en.motor60HzSpecs.all { it.value.isNotBlank() })
    }

    @Test
    fun controller3DSmoothlyInterpolatesPresetsAndDampsInertia() {
        val controller = Compressor3DController()
        controller.animateToPreset(CameraPreset.MOTOR_SIDE)
        repeat(45) { controller.stepFrame(0.016f) }
        assertEquals(CameraPreset.MOTOR_SIDE.yaw, controller.yawDeg, 0.25f)
        assertEquals(CameraPreset.MOTOR_SIDE.pitch, controller.pitchDeg, 0.25f)

        // Test inertial spin and exponential decay
        controller.yawVelocity = 120f
        controller.pitchVelocity = 60f
        val yawBefore = controller.yawDeg
        repeat(60) { controller.stepFrame(0.016f) }
        assertTrue(controller.yawDeg > yawBefore)
        assertTrue(controller.yawVelocity < 2f)

        // Test zoom clamps cleanly within [0.65f, 3.0f]
        controller.adjustZoom(5f)
        repeat(45) { controller.stepFrame(0.016f) }
        assertEquals(3.0f, controller.zoom, 0.02f)

        controller.adjustZoom(-5f)
        repeat(45) { controller.stepFrame(0.016f) }
        assertEquals(0.65f, controller.zoom, 0.02f)
    }

    @Test
    fun camera3DProjectionRespondsToYawAndZoom() {
        val camFront = Camera3D(0f, 0f, 1.0f, 500f, 400f, 0f, 0f, 100f)
        val camZoomed = Camera3D(0f, 0f, 2.0f, 500f, 400f, 0f, 0f, 100f)
        val p1 = camFront.project(Vec3(1f, 0f, 0f))
        val p2 = camZoomed.project(Vec3(1f, 0f, 0f))
        assertTrue((p2.x - 500f) > (p1.x - 500f) * 1.9f)
    }
}
