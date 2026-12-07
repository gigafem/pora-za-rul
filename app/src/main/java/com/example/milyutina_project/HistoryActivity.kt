package com.example.milyutina_project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.milyutina_project.databinding.ActivityHistoryBinding
import com.example.milyutina_project.databinding.ItemHistoryBinding

class HistoryActivity : AppCompatActivity() {

    private var _binding: ActivityHistoryBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivityHistoryBinding must not be null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()
        _binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        binding.ibBack.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        showAttempts()
    }

    private fun showAttempts() {
        val attempts = HistoryRepository.getAll(this)
        with(binding) {
            layoutAttempts.removeAllViews()
            tvEmpty.isVisible = attempts.isEmpty()

            attempts.forEach { attempt ->
                val item = ItemHistoryBinding.inflate(layoutInflater, layoutAttempts, false)
                val isGood = attempt.mistakes.size <= MAX_GOOD_MISTAKES

                with(item) {
                    tvTopic.text = getString(attempt.topic.titleRes)
                    tvDate.text = attempt.formattedDate()
                    tvMistakes.text = getString(R.string.history_mistakes, attempt.mistakes.size)
                    tvScore.text = getString(R.string.history_score, attempt.correct, attempt.total)
                    tvScore.background = ContextCompat.getDrawable(
                        this@HistoryActivity,
                        if (isGood) R.drawable.shape_badge_good else R.drawable.shape_badge_bad,
                    )
                    tvScore.setTextColor(
                        ContextCompat.getColor(
                            this@HistoryActivity,
                            if (isGood) R.color.correctAnswerColor else R.color.wrongAnswerColor,
                        )
                    )
                    root.setOnClickListener {
                        startActivity(MistakesActivity.newIntent(this@HistoryActivity, attempt.id))
                    }
                }
                layoutAttempts.addView(item.root)
            }
        }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    companion object {
        private const val MAX_GOOD_MISTAKES = 3
    }
}
