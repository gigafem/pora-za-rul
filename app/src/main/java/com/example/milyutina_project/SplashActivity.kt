package com.example.milyutina_project

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.AccelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import com.example.milyutina_project.databinding.ActivitySplashBinding
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

class SplashActivity : AppCompatActivity() {

    private var _binding: ActivitySplashBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivitySplashBinding must not be null")

    private var loadingAnimator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()
        _binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        startLoading()
    }

    // Стрелка разгоняется от 0 до максимума: загрузка заканчивается, когда она доходит до конца шкалы
    private fun startLoading() {
        loadingAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = LOADING_DURATION
            interpolator = AccelerateInterpolator(1.3f)
            addUpdateListener {
                val time = it.currentPlayTime.toFloat() / LOADING_DURATION
                updateDashboard(speed = it.animatedValue as Float, time = time.coerceIn(0f, 1f))
            }
            doOnEnd {
                binding.root.postDelayed({ openMain() }, FINISH_DELAY)
            }
            start()
        }
    }

    private fun updateDashboard(speed: Float, time: Float) {
        // Стрелка покачивается, пока скорость небольшая, и выравнивается к концу разгона
        val wobble = sin(time * 2 * PI * WOBBLE_COUNT).toFloat() * WOBBLE_ANGLE * (1 - speed)
        val angle = (NEEDLE_MIN + (NEEDLE_MAX - NEEDLE_MIN) * speed + wobble).coerceIn(NEEDLE_MIN, NEEDLE_MAX)

        // Фара: сначала выключена, затем пару раз мигает и загорается
        val beam = when {
            time < BEAM_ON_START -> 0.15f
            time < BEAM_ON_END -> if ((time * BLINK_SPEED).toInt() % 2 == 0) 1f else 0.3f
            else -> 1f
        }
        val light = ((time - BEAM_ON_END) / LIGHT_DURATION).coerceIn(0f, 1f)

        with(binding) {
            ivNeedle.rotation = angle
            tvPercent.text = getString(R.string.splash_percent, (speed * 100).roundToInt())
            ivHighBeam.alpha = beam
            ivGlow.alpha = light
            // Название проступает из темноты и буквы «собираются» ближе друг к другу
            tvAppName.alpha = 0.06f + 0.94f * light
            tvAppName.letterSpacing = TITLE_SPACING_START + (TITLE_SPACING_END - TITLE_SPACING_START) * light
            tvSubtitle.alpha = ((light - 0.5f) * 2).coerceIn(0f, 1f)
        }
    }

    private fun openMain() {
        if (isFinishing || _binding == null) return
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        loadingAnimator?.removeAllListeners()
        loadingAnimator?.removeAllUpdateListeners()
        loadingAnimator?.cancel()
        _binding = null
        super.onDestroy()
    }

    companion object {
        private const val LOADING_DURATION = 3600L
        private const val FINISH_DELAY = 350L
        private const val NEEDLE_MIN = -120f
        private const val NEEDLE_MAX = 120f
        private const val WOBBLE_COUNT = 6
        private const val WOBBLE_ANGLE = 7f
        private const val BEAM_ON_START = 0.12f
        private const val BEAM_ON_END = 0.26f
        private const val BLINK_SPEED = 36
        private const val LIGHT_DURATION = 0.4f
        private const val TITLE_SPACING_START = 0.14f
        private const val TITLE_SPACING_END = -0.01f
    }
}
