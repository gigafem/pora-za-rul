package com.example.milyutina_project

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/** Тема викторины. */
enum class Topic(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
) {
    SIGNS(R.string.topic_signs_title, R.string.topic_signs_description),
    RULES(R.string.topic_rules_title, R.string.topic_rules_description),
    FIRST_AID(R.string.topic_first_aid_title, R.string.topic_first_aid_description),
    TICKET(R.string.topic_ticket_title, R.string.topic_ticket_description),
}

/**
 * Вопрос викторины. Тексты хранятся в strings.xml в массиве [textsRes]:
 * первый элемент - вопрос, второй - правильный ответ, затем неправильные ответы, последний - разбор.
 * [isPhoto] - true, если картинка - фотография из билета, false - если это заглушка темы.
 */
data class Question(
    val id: String,
    val topic: Topic,
    val textsRes: Int,
    @param:DrawableRes val imageRes: Int,
    val isPhoto: Boolean = true,
)
