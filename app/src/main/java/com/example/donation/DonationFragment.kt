package com.example.donation

import android.app.Dialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.example.donation.databinding.FragmentDonationBinding

class DonationFragment : Fragment() {

    private var _binding: FragmentDonationBinding? = null
    private val binding get() = _binding!!

    private var selectedAmount: Double? = null
    private var isMonthlyDonation: Boolean = false
    private var lastSelectedButton: Button? = null
    private val buttonOriginalBackgrounds = mutableMapOf<Button, Drawable>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDonationBinding.inflate(inflater, container, false)
        setupAmountButtons()
        setupMonthlySwitch()
        setupContinueButton()
        return binding.root
    }

    private fun setupMonthlySwitch() {
        val checkedColor = Color.parseColor("#2f304d")
        val uncheckedColor = Color.parseColor("#d3d3d3")

        binding.monthlySwitch.thumbTintList = ColorStateList.valueOf(Color.WHITE)
        binding.monthlySwitch.trackTintList = ColorStateList.valueOf(
            if (binding.monthlySwitch.isChecked) checkedColor else uncheckedColor
        )

        binding.monthlySwitch.setOnCheckedChangeListener { _, isChecked ->
            binding.monthlySwitch.trackTintList = ColorStateList.valueOf(
                if (isChecked) checkedColor else uncheckedColor
            )
            isMonthlyDonation = isChecked
        }
    }

    private fun setupAmountButtons() {
        for (i in 0 until binding.flexboxButtons.childCount) {
            val button = binding.flexboxButtons.getChildAt(i) as? Button ?: continue
            buttonOriginalBackgrounds[button] =
                button.background.constantState?.newDrawable()?.mutate() ?: button.background

            button.setOnClickListener { handleAmountButtonClick(button) }
            button.setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> v.alpha = 0.7f
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.alpha = 1f
                }
                false
            }
        }
    }

    private fun handleAmountButtonClick(button: Button) {
        lastSelectedButton?.let { prev ->
            buttonOriginalBackgrounds[prev]?.let { prev.background = it }
        }

        val buttonText = button.text.toString().trim()
        if (buttonText.equals("Custom", ignoreCase = true)) {
            showCustomAmountDialog(button)
        } else {
            selectedAmount = buttonText.replace("£", "").trim().toDoubleOrNull()
            if (selectedAmount != null && selectedAmount!! > 0) {
                binding.tvDonationAmount.text =
                    "Donation amount: £${"%.2f".format(selectedAmount)}"
                highlightButton(button)
            } else {
                Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun highlightButton(button: Button) {
        val drawable = buttonOriginalBackgrounds[button]?.constantState?.newDrawable()?.mutate()
        drawable?.setTint(ContextCompat.getColor(requireContext(), R.color.hover_color))
        button.background = drawable
        lastSelectedButton = button
    }

    private fun showCustomAmountDialog(button: Button) {
        val dialog = Dialog(requireContext()).apply {
            setContentView(R.layout.dialog_custom_amount)
            setCancelable(false)
            window?.setBackgroundDrawableResource(android.R.color.transparent)
            window?.attributes = window?.attributes?.apply {
                width = (resources.displayMetrics.widthPixels * 0.95).toInt()
            }
        }

        val etCustomAmount = dialog.findViewById<EditText>(R.id.etCustomAmount)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnContinue = dialog.findViewById<Button>(R.id.btnContinue)

        etCustomAmount.setText("")
        etCustomAmount.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL

        lastSelectedButton?.let { prev ->
            buttonOriginalBackgrounds[prev]?.let { prev.background = it }
        }
        lastSelectedButton = null
        selectedAmount = null

        btnCancel.setOnClickListener {
            dialog.dismiss()
            selectedAmount = null
            lastSelectedButton = null
        }

        btnContinue.setOnClickListener {
            val amount = etCustomAmount.text.toString().trim().toDoubleOrNull()
            if (amount != null && amount > 0) {
                selectedAmount = amount
                binding.tvDonationAmount.text = "Donation amount: £${"%.2f".format(amount)}"
                highlightButton(button)
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun setupContinueButton() {
        binding.btnContinuePayment.setOnClickListener {
            if (selectedAmount == null) {
                Toast.makeText(requireContext(), "Please select a donation amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val donationType = if (isMonthlyDonation) "Monthly" else "One-time"
            val message = "You selected £${"%.2f".format(selectedAmount)} as a $donationType donation."
            showConfirmationDialog(message)
        }
    }

    private fun showConfirmationDialog(message: String) {
        val dialog = Dialog(requireContext()).apply {
            setContentView(R.layout.dialog_custom_amount2)
            window?.setBackgroundDrawableResource(android.R.color.transparent)
        }

        val titleTextView = dialog.findViewById<TextView>(R.id.tv_confirm_title)
        val messageTextView = dialog.findViewById<TextView>(R.id.tv_confirm_message)
        val cancelButton = dialog.findViewById<Button>(R.id.btn_confirm_cancel)
        val proceedButton = dialog.findViewById<Button>(R.id.btn_confirm_proceed)

        titleTextView.text = "Confirm Donation"
        messageTextView.text = message

        cancelButton.setOnClickListener { dialog.dismiss() }
        proceedButton.setOnClickListener {
            val bundle = Bundle().apply {
                putFloat("donationAmount", selectedAmount!!.toFloat())
            }
            requireActivity().findNavController(R.id.nav_host_fragment)
                .navigate(R.id.action_donationFragment_to_giftAidFragment, bundle)
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
