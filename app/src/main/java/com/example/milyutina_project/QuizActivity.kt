package com.example.milyutina_project

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.milyutina_project.databinding.ActivityQuizBinding

class QuizActivity : AppCompatActivity() {

    private var _binding: ActivityQuizBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivityQuizBinding must not be null")

    private val topic by lazy {
        Topic.valueOf(intent.getStringExtra(EXTRA_TOPIC) ?: Topic.SIGNS.name)
    }
    private var questions: List<Question> = emptyList()
    private var currentIndex = 0
    private var correctCount = 0
    /** Номер выбранного варианта на текущем вопросе или NOT_ANSWERED, если ответа ещё нет. */
    private var answeredIndex = NOT_ANSWERED
    private val mistakes = mutableListOf<Mistake>()

    /** Варианты текущего вопроса в том порядке, в котором они показаны на экране. */
    private var currentOptions: List<String> = emptyList()
    private var correctOption = ""

    private val answerViews by lazy {
        with(binding) {
            listOf(
                AnswerViews(layoutAnswer1, tvVariantNumber1, tvVariantValue1),
                AnswerViews(layoutAnswer2, tvVariantNumber2, tvVariantValue2),
                AnswerViews(layoutAnswer3, tvVariantNumber3, tvVariantValue3),
                AnswerViews(layoutAnswer4, tvVariantNumber4, tvVariantValue4),
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()
        _binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()
        // Скругляем углы фотографии по форме её фона.
        binding.ivQuestionPhoto.clipToOutline = true

        // При повороте экрана Activity пересоздаётся: восстанавливаем викторину из сохранённого состояния.
        val restoredOptions = savedInstanceState?.let { restoreState(it) }
        if (restoredOptions == null) {
            questions = QuestionRepository.getQuiz(topic)
        }

        with(binding) {
            tvTopic.text = getString(topic.titleRes)
            pbQuiz.max = questions.size

            answerViews.forEachIndexed { index, views ->
                views.layout.setOnClickListener { onAnswerClick(index) }
            }

            btnContinue.setOnClickListener {
                if (currentIndex == questions.lastIndex) {
                    finishQuiz()
                } else {
                    currentIndex++
                    showQuestion()
                }
            }

            ibClose.setOnClickListener { finish() }
        }

        showQuestion(restoredOptions)
        if (answeredIndex != NOT_ANSWERED) {
            showAnswer(answeredIndex)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        with(outState) {
            putStringArrayList(STATE_QUESTION_IDS, ArrayList(questions.map { it.id }))
            putInt(STATE_CURRENT_INDEX, currentIndex)
            putInt(STATE_CORRECT_COUNT, correctCount)
            putInt(STATE_ANSWERED_INDEX, answeredIndex)
            putStringArrayList(STATE_CURRENT_OPTIONS, ArrayList(currentOptions))
            putStringArrayList(STATE_MISTAKE_IDS, ArrayList(mistakes.map { it.questionId }))
            putStringArrayList(STATE_MISTAKE_ANSWERS, ArrayList(mistakes.map { it.chosenAnswer }))
        }
    }

    /** Восстанавливает викторину после пересоздания экрана. Возвращает порядок вариантов текущего вопроса. */
    private fun restoreState(state: Bundle): List<String>? {
        val ids = state.getStringArrayList(STATE_QUESTION_IDS) ?: return null
        questions = ids.mapNotNull { QuestionRepository.findById(it) }
        currentIndex = state.getInt(STATE_CURRENT_INDEX)
        correctCount = state.getInt(STATE_CORRECT_COUNT)
        answeredIndex = state.getInt(STATE_ANSWERED_INDEX, NOT_ANSWERED)

        val mistakeIds = state.getStringArrayList(STATE_MISTAKE_IDS).orEmpty()
        val mistakeAnswers = state.getStringArrayList(STATE_MISTAKE_ANSWERS).orEmpty()
        mistakes.clear()
        mistakeIds.zip(mistakeAnswers).forEach { (id, answer) -> mistakes.add(Mistake(id, answer)) }

        return state.getStringArrayList(STATE_CURRENT_OPTIONS)
    }

    /** Показывает текущий вопрос. [restoredOptions] - порядок вариантов после поворота экрана. */
    private fun showQuestion(restoredOptions: List<String>? = null) {
        val question = questions[currentIndex]
        val texts = resources.getStringArray(question.textsRes)
        correctOption = texts[1]
        // Между вопросом (первый элемент) и разбором (последний) лежат варианты ответа: в билетах их от 2 до 4.
        currentOptions = restoredOptions ?: texts.slice(1 until texts.lastIndex).shuffled()
        if (restoredOptions == null) {
            answeredIndex = NOT_ANSWERED
        }

        with(binding) {
            tvProgress.text = getString(R.string.quiz_progress, currentIndex + 1, questions.size)
            pbQuiz.progress = currentIndex + 1
            tvQuestion.text = texts[0]

            ivQuestionPhoto.isVisible = question.isPhoto
            layoutQuestionPlaceholder.isVisible = !question.isPhoto
            if (question.isPhoto) {
                ivQuestionPhoto.setImageResource(question.imageRes)
            } else {
                ivQuestionPlaceholder.setImageResource(question.imageRes)
            }

            answerViews.forEachIndexed { index, views ->
                views.layout.isVisible = index < currentOptions.size
                if (views.layout.isVisible) {
                    views.tvValue.text = currentOptions[index]
                    markAnswerNeutral(views.layout, views.tvNumber, views.tvValue)
                }
            }

            layoutResult.isVisible = false
            if (restoredOptions == null) {
                svQuestion.scrollTo(0, 0)
            }
        }
    }

    private fun onAnswerClick(index: Int) {
        if (answeredIndex != NOT_ANSWERED) return
        answeredIndex = index

        val chosen = currentOptions[index]
        if (chosen == correctOption) {
            correctCount++
        } else {
            mistakes.add(Mistake(questions[currentIndex].id, chosen))
        }
        showAnswer(index)
    }

    /** Окрашивает выбранный вариант и показывает панель результата (без подсчёта баллов). */
    private fun showAnswer(index: Int) {
        val views = answerViews[index]
        val isCorrect = currentOptions[index] == correctOption

        if (isCorrect) {
            markAnswerCorrect(views.layout, views.tvNumber, views.tvValue)
        } else {
            markAnswerWrong(views.layout, views.tvNumber, views.tvValue)
            val correctViews = answerViews[currentOptions.indexOf(correctOption)]
            markAnswerCorrect(correctViews.layout, correctViews.tvNumber, correctViews.tvValue)
        }
        showResultMessage(isCorrect)
    }

    private fun markAnswerNeutral(layoutAnswer: LinearLayout, tvVariantNumber: TextView, tvVariantValue: TextView) {
        layoutAnswer.background = ContextCompat.getDrawable(this@QuizActivity, R.drawable.shape_variant_neutral)
        tvVariantNumber.apply {
            background = ContextCompat.getDrawable(this@QuizActivity, R.drawable.shape_number_neutral)
            setTextColor(ContextCompat.getColor(this@QuizActivity, R.color.textSecondaryColor))
        }
        tvVariantValue.setTextColor(ContextCompat.getColor(this@QuizActivity, R.color.textPrimaryColor))
    }

    private fun markAnswerCorrect(layoutAnswer: LinearLayout, tvVariantNumber: TextView, tvVariantValue: TextView) {
        layoutAnswer.background = ContextCompat.getDrawable(this@QuizActivity, R.drawable.shape_variant_correct)
        tvVariantNumber.apply {
            background = ContextCompat.getDrawable(this@QuizActivity, R.drawable.shape_number_correct)
            setTextColor(ContextCompat.getColor(this@QuizActivity, R.color.white))
        }
        tvVariantValue.setTextColor(ContextCompat.getColor(this@QuizActivity, R.color.correctAnswerColor))
    }

    private fun markAnswerWrong(layoutAnswer: LinearLayout, tvVariantNumber: TextView, tvVariantValue: TextView) {
        layoutAnswer.background = ContextCompat.getDrawable(this@QuizActivity, R.drawable.shape_variant_wrong)
        tvVariantNumber.apply {
            background = ContextCompat.getDrawable(this@QuizActivity, R.drawable.shape_number_wrong)
            setTextColor(ContextCompat.getColor(this@QuizActivity, R.color.white))
        }
        tvVariantValue.setTextColor(ContextCompat.getColor(this@QuizActivity, R.color.wrongAnswerColor))
    }

    private fun showResultMessage(isCorrect: Boolean) {
        val color: Int
        val resultIconResource: Int
        val resultTextResource: Int

        if (isCorrect) {
            color = ContextCompat.getColor(this@QuizActivity, R.color.correctAnswerColor)
            resultIconResource = R.drawable.ic_correct
            resultTextResource = R.string.title_correct
        } else {
            color = ContextCompat.getColor(this@QuizActivity, R.color.wrongAnswerColor)
            resultIconResource = R.drawable.ic_wrong
            resultTextResource = R.string.title_wrong
        }

        with(binding) {
            btnContinue.setTextColor(color)
            btnContinue.text = getString(
                if (currentIndex == questions.lastIndex) R.string.button_finish else R.string.button_next
            )
            layoutResult.setBackgroundColor(color)
            tvResultMessage.text = resources.getString(resultTextResource)
            ivResultIcon.setImageDrawable(
                ContextCompat.getDrawable(
                    this@QuizActivity,
                    resultIconResource,
                )
            )
            layoutResult.isVisible = true
        }
    }

    private fun finishQuiz() {
        val attempt = Attempt(
            id = System.currentTimeMillis(),
            topic = topic,
            total = questions.size,
            correct = correctCount,
            mistakes = mistakes.toList(),
        )
        HistoryRepository.save(this, attempt)
        startActivity(ResultActivity.newIntent(this, attempt.id))
        finish()
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    private data class AnswerViews(
        val layout: LinearLayout,
        val tvNumber: TextView,
        val tvValue: TextView,
    )

    companion object {
        private const val EXTRA_TOPIC = "extra_topic"
        private const val NOT_ANSWERED = -1

        private const val STATE_QUESTION_IDS = "state_question_ids"
        private const val STATE_CURRENT_INDEX = "state_current_index"
        private const val STATE_CORRECT_COUNT = "state_correct_count"
        private const val STATE_ANSWERED_INDEX = "state_answered_index"
        private const val STATE_CURRENT_OPTIONS = "state_current_options"
        private const val STATE_MISTAKE_IDS = "state_mistake_ids"
        private const val STATE_MISTAKE_ANSWERS = "state_mistake_answers"

        fun newIntent(context: Context, topic: Topic): Intent =
            Intent(context, QuizActivity::class.java).putExtra(EXTRA_TOPIC, topic.name)
    }
}
