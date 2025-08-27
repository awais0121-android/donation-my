package com.example.donation

import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.fragment.app.DialogFragment
import com.google.android.material.textfield.TextInputEditText
import android.content.pm.PackageManager
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.content.Intent
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.net.wifi.WifiManager
import android.content.Context
import android.os.Build

class AdminMenuDialogFragment : DialogFragment() {

    private val ADMIN_PIN = "1234"
    private var showAdminMenu = false

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(MATCH_PARENT, MATCH_PARENT)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return if (showAdminMenu) {
            inflater.inflate(R.layout.fragment_admin_menu_dialog, container, false)
        } else {
            inflater.inflate(R.layout.dialog_pin_entry, container, false)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (showAdminMenu) setupAdminMenu(view) else setupPinEntry(view)
    }

    private fun setupPinEntry(view: View) {
        val pinEditText = view.findViewById<TextInputEditText>(R.id.etPin)
        val submitButton = view.findViewById<MaterialButton>(R.id.btnSubmitPin)

        submitButton.setOnClickListener {
            val enteredPin = pinEditText.text.toString()
            if (enteredPin == ADMIN_PIN) {
                showAdminMenu = true

                // Replace PIN layout with admin menu layout
                val parent = view.parent as? ViewGroup
                parent?.removeAllViews()
                val adminView = layoutInflater.inflate(R.layout.fragment_admin_menu_dialog, parent, false)
                parent?.addView(adminView)

                // Setup admin menu buttons
                setupAdminMenu(adminView)

            } else {
                Toast.makeText(requireContext(), "Incorrect PIN", Toast.LENGTH_SHORT).show()
                pinEditText.text?.clear()
            }
        }
    }

    private fun setupAdminMenu(view: View) {
        val testTransactionCard = view.findViewById<CardView>(R.id.btn_test_transaction)
        val connectStripeCard = view.findViewById<CardView>(R.id.btn_connect_stripe)
        val forceSyncCard = view.findViewById<CardView>(R.id.btn_force_sync)
        val deviceInfoCard = view.findViewById<CardView>(R.id.btn_device_info)
        val wifiSettingsCard = view.findViewById<CardView>(R.id.btn_wifi_settings)
        val reloadBrandingCard = view.findViewById<CardView>(R.id.btn_reload_branding)
        val logoutRestartCard = view.findViewById<CardView>(R.id.btn_logout_restart)

        testTransactionCard.setOnClickListener {
            dismiss()
            testTransaction()
        }
        connectStripeCard.setOnClickListener {
            dismiss()
            connectStripeReader()
        }
        forceSyncCard.setOnClickListener {
            dismiss()
            forceSync()
        }
        deviceInfoCard.setOnClickListener {
            dismiss()
            showDeviceInfo()
        }
        wifiSettingsCard.setOnClickListener {
            dismiss()
            openWifiSettings()
        }
        reloadBrandingCard.setOnClickListener {
            dismiss()
            reloadBranding()
        }
        logoutRestartCard.setOnClickListener {
            dismiss()
            logoutOrRestart()
        }
    }

    // --- Admin Menu Actions ---
    private fun testTransaction() {
        Toast.makeText(requireContext(), "Initiating a test transaction...", Toast.LENGTH_SHORT).show()
    }

    private fun connectStripeReader() {
        Toast.makeText(requireContext(), "Connecting to / resetting Stripe Reader...", Toast.LENGTH_SHORT).show()
    }

    private fun forceSync() {
        Toast.makeText(requireContext(), "Forcing a sync with the cloud...", Toast.LENGTH_SHORT).show()
    }

    private fun showDeviceInfo() {
        val deviceId = Settings.Secure.getString(requireContext().contentResolver, Settings.Secure.ANDROID_ID)
            ?: "Unknown"

        val appVersion = runCatching {
            requireContext().packageManager
                .getPackageInfo(requireContext().packageName, 0)
                .versionName
        }.getOrNull() ?: "N/A"

        val message = "Device ID: $deviceId\nApp Version: $appVersion"

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Device Information")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun openWifiSettings() {
        val wifiIntent = Intent(Settings.ACTION_WIFI_SETTINGS)
        if (wifiIntent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(wifiIntent)
        } else {
            Toast.makeText(requireContext(), "Could not open Wi-Fi settings.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun reloadBranding() {
        Toast.makeText(requireContext(), "Reloading branding assets...", Toast.LENGTH_SHORT).show()
    }

    private fun logoutOrRestart() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout or Restart?")
            .setMessage("Do you want to log out or restart the app?")
            .setPositiveButton("Logout") { _, _ ->
                Toast.makeText(requireContext(), "Logging out...", Toast.LENGTH_SHORT).show()
                // Implement your logout logic here
            }
            .setNegativeButton("Restart") { _, _ ->
                val packageManager = requireContext().packageManager
                val intent = packageManager.getLaunchIntentForPackage(requireContext().packageName)
                if (intent != null) {
                    val componentName = intent.component
                    val mainIntent = Intent.makeRestartActivityTask(componentName)
                    requireContext().startActivity(mainIntent)
                    Runtime.getRuntime().exit(0)
                }
            }
            .setNeutralButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}