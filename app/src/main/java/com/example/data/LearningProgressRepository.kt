package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.learningDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "marine_qr_learning_prefs"
)

data class LookupHistoryItem(
    val equipmentId: String,
    val qrCode: String,
    val titleVi: String,
    val subtitleEn: String,
    val specsSummary: String,
    val sourceLabel: String,
    val timestampMs: Long
)

data class QuizAttemptRecord(
    val attemptNumber: Int,
    val equipmentId: String,
    val equipmentName: String,
    val categoryLabel: String,
    val score: Int,
    val total: Int,
    val timestampMs: Long
) {
    val percentage: Int
        get() = if (total > 0) ((score * 100f) / total).toInt().coerceIn(0, 100) else 0
}

object QuizHistoryCodec {
    private const val RECORD_SEP = "\n"
    private const val FIELD_SEP = "\t"

    private fun sanitize(input: String): String =
        input.replace("\t", " ").replace("\n", " ").trim()

    fun encode(records: List<QuizAttemptRecord>): String {
        return records.joinToString(RECORD_SEP) { r ->
            listOf(
                r.attemptNumber.toString(),
                sanitize(r.equipmentId),
                sanitize(r.equipmentName),
                sanitize(r.categoryLabel),
                r.score.toString(),
                r.total.toString(),
                r.timestampMs.toString()
            ).joinToString(FIELD_SEP)
        }
    }

    fun decode(raw: String): List<QuizAttemptRecord> {
        if (raw.isBlank()) return emptyList()
        return raw.split(RECORD_SEP).mapNotNull { line ->
            val parts = line.split(FIELD_SEP)
            if (parts.size < 7) return@mapNotNull null
            val attemptNo = parts[0].toIntOrNull() ?: return@mapNotNull null
            val score = parts[4].toIntOrNull() ?: return@mapNotNull null
            val total = parts[5].toIntOrNull() ?: return@mapNotNull null
            val ts = parts[6].toLongOrNull() ?: return@mapNotNull null
            QuizAttemptRecord(
                attemptNumber = attemptNo,
                equipmentId = parts[1],
                equipmentName = parts[2],
                categoryLabel = parts[3],
                score = score,
                total = total,
                timestampMs = ts
            )
        }
    }
}

data class LearningProgress(
    val lastScannedQr: String = CompressorCatalog.EQUIPMENT_QR_CODE,
    val hasScannedViaQr: Boolean = false,
    val lastLookupTimestampMs: Long = 0L,
    val lastLookupSource: String = "Mặc định phòng thực hành",
    val pumpLastScannedQr: String = CentrifugalPumpCatalog.EQUIPMENT_QR_CODE,
    val pumpHasScannedViaQr: Boolean = false,
    val pumpLastLookupTimestampMs: Long = 0L,
    val pumpLastLookupSource: String = "Mới bổ sung học liệu số",
    val completedTaskIds: Set<String> = emptySet(),
    val bestQuizScore: Int = 0,
    val totalQuizAnswered: Int = 0,
    val narrationEnglish: Boolean = false,
    val quizHistory: List<QuizAttemptRecord> = emptyList(),
    val lastQuizQuestionIds: Set<String> = emptySet(),
    val pumpLastQuizQuestionIds: Set<String> = emptySet()
) {
    val lookupHistory: List<LookupHistoryItem>
        get() = listOf(
            LookupHistoryItem(
                equipmentId = CompressorCatalog.EQUIPMENT_ID,
                qrCode = lastScannedQr,
                titleVi = CompressorCatalog.EQUIPMENT_NAME_VI,
                subtitleEn = CompressorCatalog.EQUIPMENT_NAME_EN,
                specsSummary = "Yanmar 2T · Mitsubishi 11 kW · 25–30 bar · 50/60 Hz",
                sourceLabel = if (hasScannedViaQr) "Đã quét QR" else lastLookupSource,
                timestampMs = lastLookupTimestampMs
            ),
            LookupHistoryItem(
                equipmentId = CentrifugalPumpCatalog.EQUIPMENT_ID,
                qrCode = pumpLastScannedQr,
                titleVi = CentrifugalPumpCatalog.EQUIPMENT_NAME_VI,
                subtitleEn = "EBARA 5040FSJ · F102 Cutaway Model",
                specsSummary = CentrifugalPumpCatalog.SHORT_SPECS,
                sourceLabel = if (pumpHasScannedViaQr) "Đã quét QR" else pumpLastLookupSource,
                timestampMs = pumpLastLookupTimestampMs
            )
        ).sortedByDescending { it.timestampMs }

    fun completedTasksFor(equipmentId: String): Set<String> {
        return if (equipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID) {
            completedTaskIds.filter { it.startsWith("cp_task_") }.toSet()
        } else {
            completedTaskIds.filter { !it.startsWith("cp_task_") }.toSet()
        }
    }

    fun hasScannedQrFor(equipmentId: String): Boolean {
        return if (equipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID) {
            pumpHasScannedViaQr
        } else {
            hasScannedViaQr
        }
    }

    fun lastQuizIdsFor(equipmentId: String): Set<String> {
        return if (equipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID) {
            pumpLastQuizQuestionIds
        } else {
            lastQuizQuestionIds
        }
    }
}

class LearningProgressRepository(private val context: Context) {

    private object Keys {
        val LAST_QR = stringPreferencesKey("last_scanned_qr")
        val HAS_SCANNED_QR = booleanPreferencesKey("has_scanned_qr")
        val LAST_LOOKUP_TS = longPreferencesKey("last_lookup_ts")
        val LAST_LOOKUP_SOURCE = stringPreferencesKey("last_lookup_source")
        val PUMP_LAST_QR = stringPreferencesKey("pump_last_scanned_qr")
        val PUMP_HAS_SCANNED_QR = booleanPreferencesKey("pump_has_scanned_qr")
        val PUMP_LAST_LOOKUP_TS = longPreferencesKey("pump_last_lookup_ts")
        val PUMP_LAST_LOOKUP_SOURCE = stringPreferencesKey("pump_last_lookup_source")
        val COMPLETED_TASKS = stringSetPreferencesKey("completed_task_ids")
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val TOTAL_QUIZ_ANSWERED = intPreferencesKey("total_quiz_answered")
        val NARRATION_ENGLISH = booleanPreferencesKey("narration_english")
        val QUIZ_HISTORY = stringPreferencesKey("quiz_history_records")
        val LAST_QUIZ_IDS = stringSetPreferencesKey("last_quiz_question_ids")
        val PUMP_LAST_QUIZ_IDS = stringSetPreferencesKey("pump_last_quiz_question_ids")
    }

    val progressFlow: Flow<LearningProgress> = context.learningDataStore.data.map { prefs ->
        LearningProgress(
            lastScannedQr = prefs[Keys.LAST_QR] ?: CompressorCatalog.EQUIPMENT_QR_CODE,
            hasScannedViaQr = prefs[Keys.HAS_SCANNED_QR] ?: false,
            lastLookupTimestampMs = prefs[Keys.LAST_LOOKUP_TS] ?: 0L,
            lastLookupSource = prefs[Keys.LAST_LOOKUP_SOURCE] ?: "Sẵn sàng tra cứu",
            pumpLastScannedQr = prefs[Keys.PUMP_LAST_QR] ?: CentrifugalPumpCatalog.EQUIPMENT_QR_CODE,
            pumpHasScannedViaQr = prefs[Keys.PUMP_HAS_SCANNED_QR] ?: false,
            pumpLastLookupTimestampMs = prefs[Keys.PUMP_LAST_LOOKUP_TS] ?: 0L,
            pumpLastLookupSource = prefs[Keys.PUMP_LAST_LOOKUP_SOURCE] ?: "Sẵn sàng tra cứu",
            completedTaskIds = prefs[Keys.COMPLETED_TASKS] ?: emptySet(),
            bestQuizScore = prefs[Keys.BEST_QUIZ_SCORE] ?: 0,
            totalQuizAnswered = prefs[Keys.TOTAL_QUIZ_ANSWERED] ?: 0,
            narrationEnglish = prefs[Keys.NARRATION_ENGLISH] ?: false,
            quizHistory = QuizHistoryCodec.decode(prefs[Keys.QUIZ_HISTORY] ?: ""),
            lastQuizQuestionIds = prefs[Keys.LAST_QUIZ_IDS] ?: emptySet(),
            pumpLastQuizQuestionIds = prefs[Keys.PUMP_LAST_QUIZ_IDS] ?: emptySet()
        )
    }

    suspend fun recordQrScan(
        rawValue: String,
        equipmentId: String = CompressorCatalog.EQUIPMENT_ID
    ) {
        context.learningDataStore.edit { prefs ->
            val now = System.currentTimeMillis()
            if (equipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID) {
                prefs[Keys.PUMP_LAST_QR] = rawValue
                prefs[Keys.PUMP_HAS_SCANNED_QR] = true
                prefs[Keys.PUMP_LAST_LOOKUP_TS] = now
                prefs[Keys.PUMP_LAST_LOOKUP_SOURCE] = "Quét mã QR"
            } else {
                prefs[Keys.LAST_QR] = rawValue
                prefs[Keys.HAS_SCANNED_QR] = true
                prefs[Keys.LAST_LOOKUP_TS] = now
                prefs[Keys.LAST_LOOKUP_SOURCE] = "Quét mã QR"
            }
        }
    }

    suspend fun recordEquipmentOpened(
        source: String,
        equipmentId: String = CompressorCatalog.EQUIPMENT_ID
    ) {
        context.learningDataStore.edit { prefs ->
            val now = System.currentTimeMillis()
            if (equipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID) {
                prefs[Keys.PUMP_LAST_LOOKUP_TS] = now
                prefs[Keys.PUMP_LAST_LOOKUP_SOURCE] = source
            } else {
                prefs[Keys.LAST_LOOKUP_TS] = now
                prefs[Keys.LAST_LOOKUP_SOURCE] = source
            }
        }
    }

    suspend fun toggleObservationTask(taskId: String) {
        context.learningDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_TASKS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(taskId)) current.remove(taskId) else current.add(taskId)
            prefs[Keys.COMPLETED_TASKS] = current
        }
    }

    suspend fun recordQuizResult(
        equipmentId: String,
        equipmentName: String,
        categoryLabel: String,
        score: Int,
        totalQuestions: Int,
        questionIds: Set<String>
    ) {
        context.learningDataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_QUIZ_SCORE] ?: 0
            if (score > currentBest) {
                prefs[Keys.BEST_QUIZ_SCORE] = score
            }
            prefs[Keys.TOTAL_QUIZ_ANSWERED] = totalQuestions
            if (equipmentId == CentrifugalPumpCatalog.EQUIPMENT_ID) {
                prefs[Keys.PUMP_LAST_QUIZ_IDS] = questionIds
            } else {
                prefs[Keys.LAST_QUIZ_IDS] = questionIds
            }

            val existing = QuizHistoryCodec.decode(prefs[Keys.QUIZ_HISTORY] ?: "")
            val nextAttemptNum = (existing.maxOfOrNull { it.attemptNumber } ?: 0) + 1
            val newRecord = QuizAttemptRecord(
                attemptNumber = nextAttemptNum,
                equipmentId = equipmentId,
                equipmentName = equipmentName,
                categoryLabel = categoryLabel,
                score = score,
                total = totalQuestions,
                timestampMs = System.currentTimeMillis()
            )
            // Store newest first, capped at 50 attempts
            val updated = (listOf(newRecord) + existing).take(50)
            prefs[Keys.QUIZ_HISTORY] = QuizHistoryCodec.encode(updated)
        }
    }

    suspend fun clearQuizHistory() {
        context.learningDataStore.edit { prefs ->
            prefs.remove(Keys.QUIZ_HISTORY)
            prefs.remove(Keys.BEST_QUIZ_SCORE)
            prefs.remove(Keys.TOTAL_QUIZ_ANSWERED)
            prefs.remove(Keys.LAST_QUIZ_IDS)
            prefs.remove(Keys.PUMP_LAST_QUIZ_IDS)
        }
    }

    suspend fun setNarrationLanguage(isEnglish: Boolean) {
        context.learningDataStore.edit { prefs ->
            prefs[Keys.NARRATION_ENGLISH] = isEnglish
        }
    }
}
