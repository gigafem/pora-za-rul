package com.example.milyutina_project

/** Банк вопросов: по 10 вопросов в каждой теме. */
object QuestionRepository {

    const val QUESTIONS_IN_QUIZ = 10

    private val signs = listOf(
        Question("sign_straight_only", Topic.SIGNS, R.array.q_sign_straight_only, R.drawable.photo_sign_straight_only),
        Question("sign_stop_line", Topic.SIGNS, R.array.q_sign_stop_line, R.drawable.photo_sign_stop_line),
        Question("sign_straight_or_right", Topic.SIGNS, R.array.q_sign_straight_or_right, R.drawable.photo_sign_straight_or_right),
        Question("sign_u_turn", Topic.SIGNS, R.array.q_sign_u_turn, R.drawable.photo_sign_u_turn),
        Question("sign_wet_road", Topic.SIGNS, R.array.q_sign_wet_road, R.drawable.photo_sign_wet_road),
        Question("sign_bridge", Topic.SIGNS, R.array.q_sign_bridge, R.drawable.photo_sign_bridge),
        Question("sign_stop_ahead", Topic.SIGNS, R.array.q_sign_stop_ahead, R.drawable.photo_sign_stop_ahead),
        Question("sign_narrow_road", Topic.SIGNS, R.array.q_sign_narrow_road, R.drawable.photo_sign_narrow_road),
        Question("sign_dirt_road", Topic.SIGNS, R.array.q_sign_dirt_road, R.drawable.photo_sign_dirt_road),
        Question("sign_curves", Topic.SIGNS, R.array.q_sign_curves, R.drawable.photo_sign_curves),
    )

    private val rules = listOf(
        Question("rules_slope_wheels", Topic.RULES, R.array.q_rules_slope_wheels, R.drawable.photo_rules_slope_wheels),
        Question("rules_officer", Topic.RULES, R.array.q_rules_officer, R.drawable.photo_rules_officer),
        Question("rules_main_road_turn", Topic.RULES, R.array.q_rules_main_road_turn, R.drawable.photo_rules_main_road_turn),
        Question("rules_stopped_truck", Topic.RULES, R.array.q_rules_stopped_truck, R.drawable.photo_rules_stopped_truck),
        Question("rules_lane_lights", Topic.RULES, R.array.q_rules_lane_lights, R.drawable.photo_rules_lane_lights),
        Question("rules_lane_overtake", Topic.RULES, R.array.q_rules_lane_overtake, R.drawable.photo_rules_lane_overtake),
        Question("rules_cargo", Topic.RULES, R.array.q_rules_cargo, R.drawable.photo_rules_cargo),
        Question("rules_hand_signal", Topic.RULES, R.array.q_rules_hand_signal, R.drawable.photo_rules_hand_signal),
        Question("rules_overtake_moto", Topic.RULES, R.array.q_rules_overtake_moto, R.drawable.photo_rules_overtake_moto),
        Question("rules_motorway_stop", Topic.RULES, R.array.q_rules_motorway_stop, R.drawable.photo_rules_motorway_stop),
    )

    // К вопросам по первой помощи фотографий нет - показывается заглушка темы.
    private val firstAid = listOf(
        Question("aid_cpr_start", Topic.FIRST_AID, R.array.q_aid_cpr_start, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_dispatcher", Topic.FIRST_AID, R.array.q_aid_dispatcher, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_hands", Topic.FIRST_AID, R.array.q_aid_hands, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_spine", Topic.FIRST_AID, R.array.q_aid_spine, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_head_injury", Topic.FIRST_AID, R.array.q_aid_head_injury, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_unconscious", Topic.FIRST_AID, R.array.q_aid_unconscious, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_tourniquet_time", Topic.FIRST_AID, R.array.q_aid_tourniquet_time, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_breathing", Topic.FIRST_AID, R.array.q_aid_breathing, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_medicine", Topic.FIRST_AID, R.array.q_aid_medicine, R.drawable.illustration_first_aid, isPhoto = false),
        Question("aid_cpr_ratio", Topic.FIRST_AID, R.array.q_aid_cpr_ratio, R.drawable.illustration_first_aid, isPhoto = false),
    )

    private val all = signs + rules + firstAid

    /** Вопросы викторины в случайном порядке. Билет собирается из всех тем: 4 + 3 + 3. */
    fun getQuiz(topic: Topic): List<Question> = when (topic) {
        Topic.SIGNS -> signs.shuffled()
        Topic.RULES -> rules.shuffled()
        Topic.FIRST_AID -> firstAid.shuffled()
        Topic.TICKET -> (signs.shuffled().take(4) + rules.shuffled().take(3) + firstAid.shuffled().take(3)).shuffled()
    }

    fun findById(id: String): Question? = all.find { it.id == id }
}
