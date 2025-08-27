package com.example.donation

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController

class IdleLoopFragment : Fragment() {

    private val idleTimeout: Long = 5000 // 5 seconds
    private val handler = Handler(Looper.getMainLooper())
    private var hasNavigated = false

    private val idleRunnable = Runnable {
        if (!hasNavigated && UserPrefs.isUserLoggedIn(requireContext())) {
            navigateToWelcome()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_idle_loop, container, false)

        val logo = view.findViewById<View>(R.id.logoImage)
        val tapText = view.findViewById<View>(R.id.tapText)

        val pulseAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.pulse)
        val fadeAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in_out)

        logo.startAnimation(pulseAnim)
        tapText.startAnimation(fadeAnim)

        // Auto navigate immediately based on login status
        if (UserPrefs.isUserLoggedIn(requireContext())) {
            resetIdleTimer() // Start idle countdown to Welcome
        } else {
            navigateToAuth() // Not logged in -> go to Auth immediately
        }

        // Touch listener to reset timer or navigate immediately
        view.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                handler.removeCallbacks(idleRunnable)
                if (UserPrefs.isUserLoggedIn(requireContext())) {
                    navigateToWelcome()
                } else {
                    navigateToAuth()
                }
            }
            true
        }

        return view
    }

    private fun resetIdleTimer() {
        handler.removeCallbacks(idleRunnable)
        handler.postDelayed(idleRunnable, idleTimeout)
    }

    private fun navigateToWelcome() {
        if (hasNavigated) return
        hasNavigated = true
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.idleLoopFragment, true)
            .build()
        findNavController().navigate(R.id.action_idleLoopFragment_to_welcomeFragment, null, navOptions)
    }

    private fun navigateToAuth() {
        if (hasNavigated) return
        hasNavigated = true
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.idleLoopFragment, true)
            .build()
        findNavController().navigate(R.id.action_idleLoopFragment_to_authFragment, null, navOptions)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(idleRunnable)
    }
}
