package com.example.data.local

import android.content.Context
import com.example.data.network.LiveSyllabusCheckResult
import com.example.model.QuizAttemptResult
import org.json.JSONArray
import org.json.JSONObject

/**
 * 100% on-device lightweight persistence for Education Premium.
 * Stores bookmarks, completed chapters, recent lesson, quiz scores,
 * board/class preferences, and cached live syllabus verification checks
 * inside SharedPreferences without any cloud database or heavy storage.
 */
class EducationLocalProgressStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadBookmarkedKeys(): Set<String> =
        prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.toSet() ?: emptySet()

    fun saveBookmarkedKeys(keys: Set<String>) {
        prefs.edit().putStringSet(KEY_BOOKMARKS, keys).apply()
    }

    fun loadCompletedChapterKeys(): Set<String> =
        prefs.getStringSet(KEY_COMPLETED_CHAPTERS, emptySet())?.toSet() ?: emptySet()

    fun saveCompletedChapterKeys(keys: Set<String>) {
        prefs.edit().putStringSet(KEY_COMPLETED_CHAPTERS, keys).apply()
    }

    fun loadRecentChapterKey(): String? = prefs.getString(KEY_RECENT_CHAPTER, null)

    fun saveRecentChapterKey(key: String?) {
        prefs.edit().putString(KEY_RECENT_CHAPTER, key).apply()
    }

    fun loadEasyMode(): Boolean = prefs.getBoolean(KEY_EASY_MODE, true)

    fun saveEasyMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EASY_MODE, enabled).apply()
    }

    fun loadSelectedStateId(): String = prefs.getString(KEY_STATE_ID, "national") ?: "national"
    fun loadSelectedBoardId(): String = prefs.getString(KEY_BOARD_ID, "cbse_ncert") ?: "cbse_ncert"
    fun loadSelectedGrade(): Int = prefs.getInt(KEY_GRADE_NUM, 10).coerceIn(1, 12)
    fun loadSelectedMedium(): String = prefs.getString(KEY_MEDIUM, "English") ?: "English"

    fun saveCurriculumSelection(stateId: String, boardId: String, grade: Int, medium: String) {
        prefs.edit()
            .putString(KEY_STATE_ID, stateId)
            .putString(KEY_BOARD_ID, boardId)
            .putInt(KEY_GRADE_NUM, grade)
            .putString(KEY_MEDIUM, medium)
            .apply()
    }

    fun loadQuizHistory(): List<QuizAttemptResult> {
        val raw = prefs.getString(KEY_QUIZ_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        QuizAttemptResult(
                            quizId = obj.optString("quizId"),
                            quizTitle = obj.optString("quizTitle"),
                            score = obj.optInt("score"),
                            total = obj.optInt("total"),
                            percentage = obj.optInt("percentage"),
                            dateString = obj.optString("dateString")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveQuizHistory(list: List<QuizAttemptResult>) {
        val arr = JSONArray()
        list.take(30).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("quizId", item.quizId)
                    put("quizTitle", item.quizTitle)
                    put("score", item.score)
                    put("total", item.total)
                    put("percentage", item.percentage)
                    put("dateString", item.dateString)
                }
            )
        }
        prefs.edit().putString(KEY_QUIZ_HISTORY, arr.toString()).apply()
    }

    fun loadCachedSyllabusChecks(): Map<String, LiveSyllabusCheckResult> {
        val raw = prefs.getString(KEY_SYLLABUS_CHECKS, null) ?: return emptyMap()
        return try {
            val root = JSONObject(raw)
            val map = mutableMapOf<String, LiveSyllabusCheckResult>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val o = root.optJSONObject(k) ?: continue
                map[k] = LiveSyllabusCheckResult(
                    boardId = o.optString("boardId"),
                    boardCode = o.optString("boardCode"),
                    checkedUrl = o.optString("checkedUrl"),
                    isPortalReachable = o.optBoolean("isPortalReachable"),
                    httpCode = o.optInt("httpCode"),
                    portalTitle = o.optString("portalTitle"),
                    detectedSessionLabel = o.optString("detectedSessionLabel"),
                    checkedAtDisplay = o.optString("checkedAtDisplay"),
                    statusNote = o.optString("statusNote")
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveSyllabusCheck(result: LiveSyllabusCheckResult) {
        val current = loadCachedSyllabusChecks().toMutableMap()
        current[result.boardId] = result
        val root = JSONObject()
        current.forEach { (id, res) ->
            root.put(
                id,
                JSONObject().apply {
                    put("boardId", res.boardId)
                    put("boardCode", res.boardCode)
                    put("checkedUrl", res.checkedUrl)
                    put("isPortalReachable", res.isPortalReachable)
                    put("httpCode", res.httpCode)
                    put("portalTitle", res.portalTitle)
                    put("detectedSessionLabel", res.detectedSessionLabel)
                    put("checkedAtDisplay", res.checkedAtDisplay)
                    put("statusNote", res.statusNote)
                }
            )
        }
        prefs.edit().putString(KEY_SYLLABUS_CHECKS, root.toString()).apply()
    }

    fun loadCachedAiLessonPack(cacheKey: String): String? {
        val rawMap = prefs.getString(KEY_AI_LESSON_CACHE, null) ?: return null
        return try {
            val root = JSONObject(rawMap)
            root.optString(cacheKey).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    fun saveCachedAiLessonPack(cacheKey: String, jsonPayload: String) {
        try {
            val rawMap = prefs.getString(KEY_AI_LESSON_CACHE, null)
            val root = if (rawMap != null) JSONObject(rawMap) else JSONObject()
            root.put(cacheKey, jsonPayload)
            // Keep cache lightweight (max 25 recent generated chapter/topic packs on device)
            if (root.length() > 25) {
                val oldestKey = root.keys().next()
                root.remove(oldestKey)
            }
            prefs.edit().putString(KEY_AI_LESSON_CACHE, root.toString()).apply()
        } catch (_: Exception) {
            // Ignore malformed storage edge case safely
        }
    }

    companion object {
        private const val PREFS_NAME = "webnexus_edu_progress_prefs"
        private const val KEY_BOOKMARKS = "bookmarks"
        private const val KEY_COMPLETED_CHAPTERS = "completed_chapters"
        private const val KEY_RECENT_CHAPTER = "recent_chapter"
        private const val KEY_QUIZ_HISTORY = "quiz_history_json"
        private const val KEY_EASY_MODE = "easy_learning_mode"
        private const val KEY_STATE_ID = "selected_state_id"
        private const val KEY_BOARD_ID = "selected_board_id"
        private const val KEY_GRADE_NUM = "selected_grade_num"
        private const val KEY_MEDIUM = "selected_medium"
        private const val KEY_SYLLABUS_CHECKS = "syllabus_checks_json"
        private const val KEY_AI_LESSON_CACHE = "ai_lesson_pack_cache_json"
    }
}
