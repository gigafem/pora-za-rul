package com.example.milyutina_project

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.milyutina_project.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private var _binding: ActivityResultBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivityResultBinding must not be null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()
        _binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        val attempt = HistoryRepository.findById(this, intent.getLongExtra(EXTRA_ATTEMPT_ID, -1))
        if (attempt == null) {
            finish()
            return
        }

        with(binding) {
            tvTopic.text = getString(attempt.topic.titleRes)
            tvScore.text = getString(R.string.result_score, attempt.correct, attempt.total)

            val isGood = attempt.correct >= GOOD_RESULT
            layoutScore.background = ContextCompat.getDrawable(
                this@ResultActivity,
                if (isGood) R.drawable.shape_ring_good else R.drawable.shape_ring_bad,
            )
            tvScore.setTextColor(
                ContextCompat.getColor(
                    this@ResultActivity,
                    if (isGood) R.color.correctAnswerColor else R.color.wrongAnswerColor,
                )
            )
            tvVerdict.text = getString(
                when {
                    attempt.correct >= EXCELLENT_RESULT -> R.string.result_excellent
                    isGood -> R.string.result_good
                    else -> R.string.result_bad
                }
            )

            btnMistakes.isVisible = attempt.mistakes.isNotEmpty()
            btnMistakes.setOnClickListener {
                startActivity(MistakesActivity.newIntent(this@ResultActivity, attempt.id))
            }
            btnRetry.setOnClickListener {
                startActivity(QuizActivity.newIntent(this@ResultActivity, attempt.topic))
                finish()
            }
            btnHome.setOnClickListener { finish() }
            ibClose.setOnClickListener { finish() }
            ibInfo.setOnClickListener {
                startActivity(Intent(this@ResultActivity, AuthorActivity::class.java))
            }
        }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_ATTEMPT_ID = "extra_attempt_id"
        private const val EXCELLENT_RESULT = 9
        private const val GOOD_RESULT = 7

        fun newIntent(context: Context, attemptId: Long): Intent =
            Intent(context, ResultActivity::class.java).putExtra(EXTRA_ATTEMPT_ID, attemptId)
    }
}
