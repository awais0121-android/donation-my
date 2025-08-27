package com.example.donation.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.donation.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    private lateinit var progressBar: ProgressBar
    private lateinit var startingText: TextView
    private lateinit var logo: ImageView
    private lateinit var welcomeText: TextView

    private var dotsJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_splash, container, false).apply {
        progressBar = findViewById(R.id.progressBar)
        startingText = findViewById(R.id.startingText)
        logo = findViewById(R.id.logo)
        welcomeText = findViewById(R.id.welcomeText)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        logo.animateWith(R.anim.logo_fade_scale)
        welcomeText.animateWith(R.anim.text_slide_up)
        startingText.animateWith(R.anim.fade_pulse)
        startStartingDotsAnimation()
        fillProgressBarAndNavigate()
    }

    private fun View.animateWith(animationRes: Int) {
        startAnimation(AnimationUtils.loadAnimation(requireContext(), animationRes))
    }

    private fun startStartingDotsAnimation() {
        val baseText = "STARTING"
        dotsJob = lifecycleScope.launch {
            var dotCount = 0
            while (isActive) {
                dotCount = (dotCount + 1) % 4
                startingText.text = baseText + ".".repeat(dotCount)
                delay(500)
            }
        }
    }

    private fun fillProgressBarAndNavigate() {
        lifecycleScope.launch {
            repeat(101) { progressBar.progress = it; delay(30) }
            dotsJob?.cancel()
            findNavController().navigate(R.id.action_splashFragment_to_authFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dotsJob?.cancel()
    }
}
