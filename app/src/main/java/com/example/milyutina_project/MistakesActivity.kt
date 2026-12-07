package com.example.milyutina_project

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.milyutina_project.databinding.ActivityMistakesBinding
import com.example.milyutina_project.databinding.ItemMistakeBinding

class MistakesActivity : AppCompatActivity() {

    private var _binding: ActivityMistakesBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivityMistakesBinding must not be null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()
        _binding = ActivityMistakesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        val attempt = HistoryRepository.findById(this, intent.getLongExtra(EXTRA_ATTEMPT_ID, -1))
        if (attempt == null) {
            finish()
            return
        }

        with(binding) {
            ibBack.setOnClickListener { finish() }
            tvSummary.text = getString(
                R.string.mistakes_summary,
                getString(attempt.topic.titleRes),
                attempt.formattedDate(),
                attempt.correct,
                attempt.total,
            )
            tvEmpty.isVisible = attempt.mistakes.isEmpty()

            attempt.mistakes.forEach { mistake ->
                val question = QuestionRepository.findById(mistake.questionId) ?: return@forEach
                val texts = resources.getStringArray(question.textsRes)
                val item = ItemMistakeBinding.inflate(layoutInflater, layoutMistakes, false)

                with(item) {
                    ivQuestionPhoto.isVisible = question.isPhoto
                    ivQuestionPlaceholder.isVisible = !question.isPhoto
                    if (question.isPhoto) {
                        ivQuestionPhoto.setImageResource(question.imageRes)
                        ivQuestionPhoto.clipToOutline = true
                    } else {
                        ivQuestionPlaceholder.setImageResource(question.imageRes)
                    }
                    tvQuestion.text = texts[0]
                    tvYourAnswer.text = getString(R.string.mistakes_your_answer, mistake.chosenAnswer)
                    tvCorrectAnswer.text = getString(R.string.mistakes_correct_answer, texts[1])
                    tvExplanation.text = getString(R.string.mistakes_explanation, texts.last())
                }
                layoutMistakes.addView(item.root)
            }
        }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_ATTEMPT_ID = "extra_attempt_id"

        fun newIntent(context: Context, attemptId: Long): Intent =
            Intent(context, MistakesActivity::class.java).putExtra(EXTRA_ATTEMPT_ID, attemptId)
    }
}
