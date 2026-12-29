package com.example

import com.example.data.CentrifugalPumpCatalog
import com.example.data.CentrifugalPumpQuizBank
import com.example.data.CompressorCatalog
import com.example.data.QuizAttemptRecord
import com.example.data.QuizHistoryCodec
import com.example.data.QuizSetGenerator
import com.example.ui.components.Camera3D
import com.example.ui.components.CameraPreset
import com.example.ui.components.Compressor3DController
import com.example.ui.components.Vec3
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogHasCompleteCurriculumData() {
        assertEquals(4, CompressorCatalog.principleStages.size)
        val compressorQuestions = CompressorCatalog.questionsForEquipment(CompressorCatalog.EQUIPMENT_ID)
        assertTrue(compressorQuestions.size >= 32)
        assertTrue(CompressorCatalog.generalSpecs.isNotEmpty())
        assertTrue(CompressorCatalog.motor50HzSpecs.isNotEmpty())
        assertTrue(CompressorCatalog.motor60HzSpecs.isNotEmpty())
        assertTrue(CompressorCatalog.safetyParameters.isNotEmpty())
        assertTrue(CompressorCatalog.safetyOperatingPrinciples.isNotEmpty())
        assertTrue(CompressorCatalog.equipmentLibrary.isNotEmpty())
        assertEquals(5, CompressorCatalog.observationTasks.size)
    }

    @Test
    fun quizSetGeneratorCreatesFreshSetAndPreservesCorrectOptionMapping() {
        val pool = CompressorCatalog.questionsForEquipment(CompressorCatalog.EQUIPMENT_ID)
        val firstSet = QuizSetGenerator.generateFreshQuizSet(
            pool = pool,
            previousQuestionIds = emptySet(),
            targetCount = 10,
            random = Random(42)
        )
        assertEquals(10, firstSet.size)
        assertEquals(10, firstSet.map { it.id }.toSet().size)

        val previousIds = firstSet.map { it.id }.toSet()
        val secondSet = QuizSetGenerator.generateFreshQuizSet(
            pool = pool,
            previousQuestionIds = previousIds,
            targetCount = 10,
            random = Random(99)
        )
        assertEquals(10, secondSet.size)
        val secondIds = secondSet.map { it.id }.toSet()
        assertEquals(10, secondIds.size)
        assertNotEquals(previousIds, secondIds)

        // With 32 total questions and 10 previous IDs, at least 7 must be newly introduced
        val overlapCount = secondIds.count { it in previousIds }
        assertTrue("Expected at most 3 repeated review questions, got $overlapCount", overlapCount <= 3)

        // Verify option shuffling preserves exact correct answer text for every question
        val originalById = pool.associateBy { it.id }
        secondSet.forEach { generated ->
            val original = originalById.getValue(generated.id)
            assertEquals(original.options.toSet(), generated.options.toSet())
            assertEquals(
                original.options[original.correctIndex],
                generated.options[generated.correctIndex]
            )
        }
    }

    @Test
    fun quizHistoryCodecRoundTripPreservesAttempts() {
        val sample = listOf(
            QuizAttemptRecord(
                attemptNumber = 2,
                equipmentId = CompressorCatalog.EQUIPMENT_ID,
                equipmentName = "Máy nén khí chính Yanmar 2T",
                categoryLabel = "Tất cả",
                score = 9,
                total = 10,
                timestampMs = 1765700000000L
            ),
            QuizAttemptRecord(
                attemptNumber = 1,
                equipmentId = CompressorCatalog.EQUIPMENT_ID,
                equipmentName = "Máy nén khí chính Yanmar 2T",
                categoryLabel = "Vận hành & sự cố",
                score = 5,
                total = 7,
                timestampMs = 1765690000000L
            )
        )
        val encoded = QuizHistoryCodec.encode(sample)
        val decoded = QuizHistoryCodec.decode(encoded)
        assertEquals(sample, decoded)
        assertEquals(90, decoded.first().percentage)
        assertTrue(QuizHistoryCodec.decode("").isEmpty())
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

    @Test
    fun centrifugalPumpDataAndQuizBankAreCompleteAndShuffled() {
        val pumpEntry = CompressorCatalog.equipmentLibrary.first {
            it.id == CentrifugalPumpCatalog.EQUIPMENT_ID
        }
        assertTrue(pumpEntry.isAvailable)
        assertEquals(CentrifugalPumpCatalog.EQUIPMENT_QR_CODE, pumpEntry.qrCode)

        val vi = CentrifugalPumpCatalog.localizedContent(isEnglish = false)
        val en = CentrifugalPumpCatalog.localizedContent(isEnglish = true)
        assertEquals(vi.unit5040Specs.size, en.unit5040Specs.size)
        assertEquals(vi.unitCutawaySpecs.size, en.unitCutawaySpecs.size)
        assertEquals(13, vi.unit5040Specs.size)
        assertEquals(9, vi.unitCutawaySpecs.size)
        assertEquals(vi.principleStages.size, en.principleStages.size)
        assertEquals(vi.componentParts.size, en.componentParts.size)
        assertEquals(10, vi.componentParts.size)
        assertEquals(vi.nozzleComparison.size, en.nozzleComparison.size)
        assertEquals(vi.sealComparisonRows.size, en.sealComparisonRows.size)
        assertEquals(vi.formulaRows.size, en.formulaRows.size)
        assertEquals(vi.marineSystems.size, en.marineSystems.size)
        assertEquals(5, vi.marineSystems.size)
        assertEquals(vi.preStartSteps.size, en.preStartSteps.size)
        assertEquals(vi.dialIndicatorSteps.size, en.dialIndicatorSteps.size)
        assertEquals(12, vi.dialIndicatorSteps.size)
        assertEquals(vi.maintenanceRows.size, en.maintenanceRows.size)
        assertEquals(vi.diagnosticCases.size, en.diagnosticCases.size)
        assertEquals(10, vi.diagnosticCases.size)
        assertEquals(vi.glossaryRows.size, en.glossaryRows.size)
        assertEquals(vi.verifyOnMachine.size, en.verifyOnMachine.size)
        assertEquals(vi.observationTasks.size, en.observationTasks.size)
        assertEquals(12, vi.observationTasks.size)

        val pumpQuestions = CompressorCatalog.questionsForEquipment(CentrifugalPumpCatalog.EQUIPMENT_ID)
        assertEquals(CentrifugalPumpQuizBank.questions.size, pumpQuestions.size)
        assertEquals(35, pumpQuestions.size)
        assertEquals(pumpQuestions.size, pumpQuestions.map { it.id }.toSet().size)
        assertTrue(pumpQuestions.all { it.correctIndex in it.options.indices && it.id.startsWith("cp_q") })

        val compressorQuestions = CompressorCatalog.questionsForEquipment(CompressorCatalog.EQUIPMENT_ID)
        assertEquals(42, compressorQuestions.size)

        val set1 = QuizSetGenerator.generateFreshQuizSet(pumpQuestions, emptySet(), 12, Random(7))
        val set2 = QuizSetGenerator.generateFreshQuizSet(pumpQuestions, set1.map { it.id }.toSet(), 12, Random(21))
        assertEquals(12, set1.size)
        assertEquals(12, set2.size)
        val overlap = set2.map { it.id }.count { id -> set1.any { it.id == id } }
        assertTrue("Expected at most 3 review questions for pump, got $overlap", overlap <= 3)

        val prompt = CompressorCatalog.KNOWLEDGE_BASE_SYSTEM_PROMPT
        assertTrue(prompt.contains("EBARA 5040FSJ"))
        assertTrue(prompt.contains("F102"))
        assertTrue(prompt.contains("NPSHa"))
        assertTrue(!prompt.contains("share.gemini.google"))
    }
}
