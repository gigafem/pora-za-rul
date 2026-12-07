package com.example.milyutina_project

import android.content.Intent
import android.os.Bundle
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import com.example.milyutina_project.databinding.ActivityMainBinding
import com.example.milyutina_project.databinding.ItemTopicBinding

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivityMainBinding must not be null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        with(binding) {
            bindTopic(topicSigns, Topic.SIGNS, R.drawable.ic_sign_topic)
            bindTopic(topicRules, Topic.RULES, R.drawable.ic_car)
            bindTopic(topicFirstAid, Topic.FIRST_AID, R.drawable.ic_first_aid)
            bindTopic(topicTicket, Topic.TICKET, R.drawable.ic_ticket)

            ibMenu.setOnClickListener {
                startActivity(Intent(this@MainActivity, HistoryActivity::class.java))
            }
            ibInfo.setOnClickListener {
                startActivity(Intent(this@MainActivity, AuthorActivity::class.java))
            }
            layoutRating.setOnClickListener {
                startActivity(Intent(this@MainActivity, RatingActivity::class.java))
            }
        }
    }

    private fun bindTopic(
        item: ItemTopicBinding,
        topic: Topic,
        @DrawableRes iconRes: Int,
    ) {
        with(item) {
            ivTopicIcon.setImageResource(iconRes)
            tvTopicTitle.text = getString(topic.titleRes)
            tvTopicDescription.text = getString(topic.descriptionRes)
            tvTopicCount.text = QuestionRepository.QUESTIONS_IN_QUIZ.toString()
            root.setOnClickListener {
                startActivity(QuizActivity.newIntent(this@MainActivity, topic))
            }
        }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }
}
