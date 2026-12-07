package com.example.milyutina_project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.milyutina_project.databinding.ActivityAuthorBinding

class AuthorActivity : AppCompatActivity() {

    private var _binding: ActivityAuthorBinding? = null
    private val binding
        get() = _binding ?: throw IllegalStateException("Binding for ActivityAuthorBinding must not be null")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()
        _binding = ActivityAuthorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        // Углы фотографии обрезаются по форме фона (скругление 8dp)
        binding.ivAvatar.clipToOutline = true
        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        _binding = null
        super.onDestroy()
    }
}
