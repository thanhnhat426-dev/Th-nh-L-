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

data class LearningProgress(
    val lastScannedQr: String = CompressorCatalog.EQUIPMENT_QR_CODE,
    val hasScannedViaQr: Boolean = false,
    val lastLookupTimestampMs: Long = 0L,
    val lastLookupSource: String = "Mặc định phòng thực hành",
    val completedTaskIds: Set<String> = emptySet(),
    val bestQuizScore: Int = 0,
    val totalQuizAnswered: Int = 0,
    val narrationEnglish: Boolean = false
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
            )
        )
}

class LearningProgressRepository(private val context: Context) {

    private object Keys {
        val LAST_QR = stringPreferencesKey("last_scanned_qr")
        val HAS_SCANNED_QR = booleanPreferencesKey("has_scanned_qr")
        val LAST_LOOKUP_TS = longPreferencesKey("last_lookup_ts")
        val LAST_LOOKUP_SOURCE = stringPreferencesKey("last_lookup_source")
        val COMPLETED_TASKS = stringSetPreferencesKey("completed_task_ids")
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val TOTAL_QUIZ_ANSWERED = intPreferencesKey("total_quiz_answered")
        val NARRATION_ENGLISH = booleanPreferencesKey("narration_english")
    }

    val progressFlow: Flow<LearningProgress> = context.learningDataStore.data.map { prefs ->
        LearningProgress(
            lastScannedQr = prefs[Keys.LAST_QR] ?: CompressorCatalog.EQUIPMENT_QR_CODE,
            hasScannedViaQr = prefs[Keys.HAS_SCANNED_QR] ?: false,
            lastLookupTimestampMs = prefs[Keys.LAST_LOOKUP_TS] ?: 0L,
            lastLookupSource = prefs[Keys.LAST_LOOKUP_SOURCE] ?: "Sẵn sàng tra cứu",
            completedTaskIds = prefs[Keys.COMPLETED_TASKS] ?: emptySet(),
            bestQuizScore = prefs[Keys.BEST_QUIZ_SCORE] ?: 0,
            totalQuizAnswered = prefs[Keys.TOTAL_QUIZ_ANSWERED] ?: 0,
            narrationEnglish = prefs[Keys.NARRATION_ENGLISH] ?: false
        )
    }

    suspend fun recordQrScan(rawValue: String) {
        context.learningDataStore.edit { prefs ->
            prefs[Keys.LAST_QR] = rawValue
            prefs[Keys.HAS_SCANNED_QR] = true
            prefs[Keys.LAST_LOOKUP_TS] = System.currentTimeMillis()
            prefs[Keys.LAST_LOOKUP_SOURCE] = "Quét mã QR"
        }
    }

    suspend fun recordEquipmentOpened(source: String) {
        context.learningDataStore.edit { prefs ->
            prefs[Keys.LAST_LOOKUP_TS] = System.currentTimeMillis()
            prefs[Keys.LAST_LOOKUP_SOURCE] = source
        }
    }

    suspend fun toggleObservationTask(taskId: String) {
        context.learningDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_TASKS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(taskId)) current.remove(taskId) else current.add(taskId)
            prefs[Keys.COMPLETED_TASKS] = current
        }
    }

    suspend fun recordQuizResult(score: Int, totalQuestions: Int) {
        context.learningDataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_QUIZ_SCORE] ?: 0
            if (score > currentBest) {
                prefs[Keys.BEST_QUIZ_SCORE] = score
            }
            prefs[Keys.TOTAL_QUIZ_ANSWERED] = totalQuestions
        }
    }

    suspend fun setNarrationLanguage(isEnglish: Boolean) {
        context.learningDataStore.edit { prefs ->
            prefs[Keys.NARRATION_ENGLISH] = isEnglish
        }
    }
}
