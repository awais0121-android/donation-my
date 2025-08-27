package com.example.donation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.appcompat.app.AlertDialog
import com.google.android.material.button.MaterialButton
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable

class WelcomeFragment : Fragment() {

    private val prefsName = "user_prefs"
    private val keyFullName = "full_name"
    private val keyIsLoggedIn = "isLoggedIn"

    private lateinit var ivProfile: ImageView
    private lateinit var onlineDot: View

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_welcome, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val iconContainer = view.findViewById<ImageView>(R.id.iconContainer)
        val scaleAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.scale)
        iconContainer.startAnimation(scaleAnim)

        val btnDonateNow = view.findViewById<Button>(R.id.btnDonateNow)
        btnDonateNow.setOnClickListener {
            findNavController().navigate(R.id.action_welcomeFragment_to_donationFragment)
        }

        ivProfile = view.findViewById(R.id.ivProfile)
        onlineDot = view.findViewById(R.id.onlineDot)


        val prefs = requireContext().getSharedPreferences(prefsName, 0)
        val isLoggedIn = prefs.getBoolean(keyIsLoggedIn, false)

        onlineDot.visibility = if (isLoggedIn) View.VISIBLE else View.GONE

        ivProfile.setOnClickListener {
            val fullName = prefs.getString(keyFullName, null)

            if (fullName != null) {

                val dialogView = layoutInflater.inflate(R.layout.dialog_logout_pro, null)

                val dialog = AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .setCancelable(false)
                    .create()

                dialog.window?.setBackgroundDrawable(
                    GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 16 * resources.displayMetrics.density
                        setColor(Color.WHITE)
                    }
                )

                dialogView.findViewById<TextView>(R.id.dialogTitle).text = "Logged in as $fullName"

                val btnLogout = dialogView.findViewById<MaterialButton>(R.id.btnLogout)
                val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)

                val colorHex = "#64c5d8"
                val colorStateList = ColorStateList.valueOf(Color.parseColor(colorHex))
                btnLogout.backgroundTintList = colorStateList
                btnCancel.backgroundTintList = colorStateList

                btnLogout.setOnClickListener {

                    prefs.edit().putBoolean(keyIsLoggedIn, false).apply()
                    Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()

                    onlineDot.visibility = View.GONE

                    findNavController().navigate(R.id.action_welcomeFragment_to_authFragment)
                    dialog.dismiss()
                }

                btnCancel.setOnClickListener {
                    dialog.dismiss()
                }

                dialog.show()
            } else {
                Toast.makeText(requireContext(), "Not logged in", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
