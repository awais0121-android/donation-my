package com.example.donation

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.core.content.ContextCompat

class PaymentFragment : Fragment() {

    private lateinit var tvPaymentAmount: TextView
    private lateinit var cardPaymentBtn: TextView
    private lateinit var qrCodeBtn: TextView
    private lateinit var paymentIllustration: ImageView
    private lateinit var qrCodeIllustration: ImageView

    private val darkBlueColor = Color.parseColor("#2f304d")

    private var donationAmount: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            // This is where the value is fetched from the Bundle
            donationAmount = it.getFloat("donationAmount", 0f).toDouble()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_payment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvPaymentAmount = view.findViewById(R.id.payment_amount)
        cardPaymentBtn = view.findViewById(R.id.card_payment_btn)
        qrCodeBtn = view.findViewById(R.id.qr_code_btn)
        paymentIllustration = view.findViewById(R.id.payment_illustration)
        qrCodeIllustration = view.findViewById(R.id.qr_code_illustration)

        // The fetched value is used here to set the TextView text
        tvPaymentAmount.text = "£ %.2f".format(donationAmount)

        cardPaymentBtn.setOnClickListener {
            selectCardPayment()
            // Navigate to TakePaymentFragment for Stripe Terminal integration
            navigateToTakePayment()
        }

        qrCodeBtn.setOnClickListener {
            selectQrCode()
            // Initiate the QR code payment process automatically
            startQrCodePayment()
        }

        selectCardPayment()
    }

    private fun selectCardPayment() {
        cardPaymentBtn.setTextColor(Color.WHITE)
        cardPaymentBtn.setBackgroundResource(R.drawable.selected_payment_button)

        qrCodeBtn.setTextColor(darkBlueColor)
        qrCodeBtn.setBackgroundResource(android.R.color.transparent)

        paymentIllustration.visibility = View.VISIBLE
        qrCodeIllustration.visibility = View.GONE
    }

    private fun selectQrCode() {
        qrCodeBtn.setTextColor(Color.WHITE)
        qrCodeBtn.setBackgroundResource(R.drawable.selected_payment_button)

        cardPaymentBtn.setTextColor(darkBlueColor)
        cardPaymentBtn.setBackgroundResource(android.R.color.transparent)

        qrCodeIllustration.visibility = View.VISIBLE
        paymentIllustration.visibility = View.GONE
    }

    private fun navigateToTakePayment() {
        val bundle = Bundle()
        bundle.putFloat("donationAmount", donationAmount.toFloat())
        findNavController().navigate(R.id.action_paymentFragment_to_takePaymentFragment, bundle)
    }

    /**
     * This is a placeholder for your actual QR code payment processing logic.
     * When the payment succeeds, call paymentSuccessful().
     */
    private fun startQrCodePayment() {
        // Here you would display the QR code for the user to scan.
        // You would then set up a listener to a webhook or API endpoint to check
        // for a successful payment from the user's scan.

        // Example:
        // qrCodePaymentListener.startListeningForPayment { success ->
        //     if (success) {
        //         paymentSuccessful()
        //     }
        // }
    }

    /**
     * This function navigates the user to the Thank You screen.
     * It should be called ONLY when a payment has been successfully confirmed by the payment gateway.
     */
    private fun paymentSuccessful() {
        // The destination ID (e.g., R.id.thankYouFragment) must match the ID
        // of your thank you screen in your navigation graph.
//        findNavController().navigate(R.id.thankYouFragment)
    }
}