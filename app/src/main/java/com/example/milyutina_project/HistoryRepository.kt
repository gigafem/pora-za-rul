package com.example.milyutina_project

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Ошибка в попытке: какой вопрос и какой ответ выбрал пользователь. */
data class Mistake(
    val questionId: String,
    val chosenAnswer: String,
)

/** Одна пройденная викторина. */
data class Attempt(
    val id: Long,
    val topic: Topic,
    val total: Int,
    val correct: Int,
    val mistakes: List<Mistake>,
)

/** Хранит историю прохождений в SharedPreferences, чтобы она сохранялась между запусками. */
object HistoryRepository {

    private const val PREFS_NAME = "quiz_history"
    private const val KEY_ATTEMPTS = "attempts"

    fun save(context: Context, attempt: Attempt) {
        val attempts = getAll(context) + attempt
        val json = JSONArray()
        attempts.forEach { json.put(it.toJson()) }
        prefs(context).edit().putString(KEY_ATTEMPTS, json.toString()).apply()
    }

    /** Все попытки, новые сверху. */
    fun getAll(context: Context): List<Attempt> {
        val raw = prefs(context).getString(KEY_ATTEMPTS, null) ?: return emptyList()
        val json = JSONArray(raw)
        return (0 until json.length())
            .map { json.getJSONObject(it).toAttempt() }
            .sortedByDescending { it.id }
    }

    fun findById(context: Context, id: Long): Attempt? = getAll(context).find { it.id == id }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun Attempt.toJson() = JSONObject().apply {
        put("id", id)
        put("topic", topic.name)
        put("total", total)
        put("correct", correct)
        val mistakesJson = JSONArray()
        mistakes.forEach {
            mistakesJson.put(JSONObject().put("questionId", it.questionId).put("chosenAnswer", it.chosenAnswer))
        }
        put("mistakes", mistakesJson)
    }

    private fun JSONObject.toAttempt(): Attempt {
        val mistakesJson = getJSONArray("mistakes")
        val mistakes = (0 until mistakesJson.length()).map {
            val item = mistakesJson.getJSONObject(it)
            Mistake(item.getString("questionId"), item.getString("chosenAnswer"))
        }
        return Attempt(
            id = getLong("id"),
            topic = Topic.valueOf(getString("topic")),
            total = getInt("total"),
            correct = getInt("correct"),
            mistakes = mistakes,
        )
    }
}
