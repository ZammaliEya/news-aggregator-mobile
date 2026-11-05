package com.example.newsaggregatormobile.ui.auth.interests

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.RegisterRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentInterestsNewslyBinding
import com.example.newsaggregatormobile.ui.home.HomeActivity
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class InterestsPreviewActivity : AppCompatActivity() {
    private lateinit var binding: FragmentInterestsNewslyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = FragmentInterestsNewslyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadTopics()

        binding.btnContinue.setOnClickListener {
            continueRegistration()
        }
    }

    private fun loadTopics() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val topics = RetrofitClient.topicsApi.getTopics()
                binding.chipGroupTopics.removeAllViews()
                topics.forEach { topic ->
                    val chip = Chip(this@InterestsPreviewActivity).apply {
                        text = topic.name
                        tag = topic.code
                        isCheckable = true
                        isChecked = false
                        chipBackgroundColor = ColorStateList(
                            arrayOf(
                                intArrayOf(android.R.attr.state_checked),
                                intArrayOf()
                            ),
                            intArrayOf(
                                ContextCompat.getColor(context, R.color.newsly_primary),
                                ContextCompat.getColor(context, R.color.newsly_white)
                            )
                        )
                        setTextColor(
                            ColorStateList(
                                arrayOf(
                                    intArrayOf(android.R.attr.state_checked),
                                    intArrayOf()
                                ),
                                intArrayOf(
                                    ContextCompat.getColor(context, R.color.newsly_white),
                                    ContextCompat.getColor(context, R.color.newsly_text)
                                )
                            )
                        )
                        chipStrokeColor = ColorStateList.valueOf(
                            ContextCompat.getColor(context, R.color.newsly_input_stroke)
                        )

                        chipStrokeWidth = resources.displayMetrics.density
                        chipCornerRadius = 22f * resources.displayMetrics.density
                        chipMinHeight = 44f * resources.displayMetrics.density
                        textSize = 14f
                    }
                    binding.chipGroupTopics.addView(chip)
                }

            } catch (e: Exception) {
                binding.tvError.text =
                    "Impossible de charger les centres d'intérêt. Vérifiez votre connexion."
                binding.tvError.visibility = View.VISIBLE

            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun continueRegistration() {
        val selectedTopicCodes = (0 until binding.chipGroupTopics.childCount)
            .map { binding.chipGroupTopics.getChildAt(it) as Chip }
            .filter { it.isChecked }
            .mapNotNull { it.tag as? String }

        val selectedLanguage = when (binding.chipGroupLanguage.checkedChipId) {
            R.id.chipLangFr -> "fr"
            R.id.chipLangAr -> "ar"
            R.id.chipLangEn -> "en"
            else -> null
        }
        if (selectedTopicCodes.size < 3) {
            binding.tvError.text =
                "Veuillez sélectionner au moins 3 centres d'intérêt."
            binding.tvError.visibility = View.VISIBLE
            return
        }
        if (selectedLanguage == null) {
            binding.tvError.text = "Veuillez sélectionner une langue."
            binding.tvError.visibility = View.VISIBLE
            return
        }
        binding.tvError.visibility = View.GONE
        val name = intent.getStringExtra("name").orEmpty()
        val email = intent.getStringExtra("email").orEmpty()
        val password = intent.getStringExtra("password").orEmpty()
        val request = RegisterRequest(
            name = name,
            email = email,
            password = password,
            topicCodes = selectedTopicCodes,
            language = selectedLanguage
        )
        lifecycleScope.launch {
            binding.btnContinue.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE
            try {
                val response = RetrofitClient.authApi.register(request)
                // Sauvegarder la session
                val prefs = getSharedPreferences("newsly_session", MODE_PRIVATE)
                prefs.edit()
                    .putString("token", response.token)
                    .putString("name", response.name)
                    .putString("email", response.email)
                    .putString("role", response.role)
                    .apply()
                Toast.makeText(
                    this@InterestsPreviewActivity,
                    "Inscription réussie ! Bienvenue ${response.name}",
                    Toast.LENGTH_LONG
                ).show()
                val homeIntent = Intent(
                    this@InterestsPreviewActivity,
                    HomeActivity::class.java
                )
                homeIntent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(homeIntent)
            } catch (e: Exception) {
                binding.tvError.text =
                    "Inscription impossible. Vérifiez vos informations et votre connexion."
                binding.tvError.visibility = View.VISIBLE
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnContinue.isEnabled = true
            }
        }
    }
}
