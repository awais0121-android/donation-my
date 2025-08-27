package com.example.donation

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.example.donation.databinding.FragmentGiftAidBinding

class GiftAidFragment : Fragment() {

    private var _binding: FragmentGiftAidBinding? = null
    private val binding get() = _binding!!

    private var donationAmount: Float = 0f
    private var isUkTaxpayer: Boolean? = null
    private var isGiftAidEnabled: Boolean = false
    private var boostedAmount: Float = 0f

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGiftAidBinding.inflate(inflater, container, false)

        // Set the background color for the continue button
        binding.btnContinuePayment.setBackgroundColor(
            ContextCompat.getColor(requireContext(), R.color.white)
        )

        // Get donation amount from arguments
        donationAmount = arguments?.getFloat("donationAmount") ?: 0f
        boostedAmount = donationAmount * 1.25f

        binding.tvBoostedAmount.text =
            "Your £${"%.2f".format(donationAmount)} donation could become £${"%.2f".format(boostedAmount)}"

        // Initially hide the Gift Aid toggle and input card
        binding.giftAidLayout.visibility = View.GONE
        binding.cardInputs.visibility = View.GONE

        // UK Taxpayer Yes
        binding.btnYes.setOnClickListener {
            isUkTaxpayer = true
            binding.giftAidLayout.visibility = View.VISIBLE
            binding.cardInputs.visibility = View.GONE
            binding.switchGiftAid.isChecked = false
            updateButtonSelection(binding.btnYes)
            Toast.makeText(requireContext(), "You selected Yes", Toast.LENGTH_SHORT).show()
        }

        // UK Taxpayer No
        binding.btnNo.setOnClickListener {
            isUkTaxpayer = false
            isGiftAidEnabled = false
            binding.giftAidLayout.visibility = View.GONE
            binding.cardInputs.visibility = View.GONE
            updateButtonSelection(binding.btnNo)
            Toast.makeText(requireContext(), "You selected No", Toast.LENGTH_SHORT).show()
        }

        // Gift Aid switch
        binding.switchGiftAid.setOnCheckedChangeListener { _, isChecked ->
            isGiftAidEnabled = isChecked
            if (isChecked) {
                binding.cardInputs.visibility = View.VISIBLE
                binding.switchGiftAid.thumbTintList =
                    ContextCompat.getColorStateList(requireContext(), R.color.blue_64c5d8)
            } else {
                binding.cardInputs.visibility = View.GONE
                binding.switchGiftAid.thumbTintList =
                    ColorStateList.valueOf(Color.parseColor("#d1d5db"))
            }
        }

        // Continue Payment button
        binding.btnContinuePayment.setOnClickListener {
            if (isUkTaxpayer == true && isGiftAidEnabled) {
                val fullName = binding.etFullName.text.toString()
                val postcode = binding.etPostcode.text.toString()

                if (fullName.isBlank() || postcode.isBlank()) {
                    Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            val finalAmount = if (isGiftAidEnabled) boostedAmount else donationAmount

            val bundle = Bundle().apply {
                putFloat("donationAmount", finalAmount)
                putBoolean("giftAid", isGiftAidEnabled)
                if (isGiftAidEnabled) {
                    putString("fullName", binding.etFullName.text.toString())
                    putString("postcode", binding.etPostcode.text.toString())
                }
            }

            requireActivity().findNavController(R.id.nav_host_fragment)
                .navigate(R.id.action_giftAidFragment_to_paymentFragment, bundle)
        }

        // Touch effects
        setButtonTouchEffect(binding.btnYes)
        setButtonTouchEffect(binding.btnNo)

        return binding.root
    }

    // Update button selection
    private fun updateButtonSelection(selectedButton: View) {
        val selectedColor = Color.parseColor("#7fd5e6")  // selected button color
        val defaultColor = Color.parseColor("#64c5d8")   // unselected button color

        binding.btnYes.setBackgroundColor(if (selectedButton == binding.btnYes) selectedColor else defaultColor)
        binding.btnNo.setBackgroundColor(if (selectedButton == binding.btnNo) selectedColor else defaultColor)
    }

    // Button touch effect
    private fun setButtonTouchEffect(button: View) {
        val hoverColor = Color.parseColor("#7fd5e6") // hover color same as selected

        button.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    v.setBackgroundColor(hoverColor)
                }
                android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                    if (v.id == R.id.btnYes && isUkTaxpayer == true ||
                        v.id == R.id.btnNo && isUkTaxpayer == false
                    ) {
                        v.setBackgroundColor(Color.parseColor("#7fd5e6"))  // maintain selected color
                    } else {
                        v.setBackgroundColor(Color.parseColor("#64c5d8")) // default
                    }
                }
            }
            false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
