package com.example.milyutina_project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.milyutina_project.databinding.ActivityRatingBinding
import com.example.milyutina_project.databinding.ItemSchoolBinding

class RatingActivity : AppCompatActivity() {

    private var _binding: ActivityRatingBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivityRatingBinding must not be null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()
        _binding = ActivityRatingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        val names = resources.getStringArray(R.array.rating_school_names)
        val addresses = resources.getStringArray(R.array.rating_school_addresses)
        val scores = resources.getStringArray(R.array.rating_school_scores)
        val passRates = resources.getStringArray(R.array.rating_school_pass_rates)

        with(binding) {
            ibBack.setOnClickListener { finish() }

            names.forEachIndexed { index, name ->
                val item = ItemSchoolBinding.inflate(layoutInflater, layoutSchools, false)
                with(item) {
                    tvPlace.text = (index + 1).toString()
                    tvPlace.background = ContextCompat.getDrawable(
                        this@RatingActivity,
                        if (index < TOP_PLACES) R.drawable.shape_place_top else R.drawable.shape_place_regular,
                    )
                    tvSchoolName.text = name
                    tvSchoolAddress.text = addresses[index]
                    tvPassRate.text = getString(R.string.rating_pass_rate, passRates[index])
                    tvScore.text = scores[index]
                }
                layoutSchools.addView(item.root)
            }
        }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }

    companion object {
        private const val TOP_PLACES = 3
    }
}
