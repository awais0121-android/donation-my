import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.donation.R

class ThankYouFragment : Fragment() {

    private lateinit var countdownTimer: CountDownTimer
    private var donationAmount: Double = 0.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_thank_you, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            donationAmount = it.getDouble("donation_amount", 10.00)
        }

        // Find the views
        val donationAmountButton = view.findViewById<TextView>(R.id.donation_amount_button)
        val countdownText = view.findViewById<TextView>(R.id.countdown_text)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        // Set the donation amount
        donationAmountButton.text = String.format("£ %.2f", donationAmount)

        // Start the countdown timer
        countdownTimer = object : CountDownTimer(10000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = millisUntilFinished / 1000
                countdownText.text = "Returning to start in $secondsLeft seconds ..."
                progressBar.progress = (10 - secondsLeft).toInt()
            }

            override fun onFinish() {
                // Navigate back to the start screen
                // Replace "MainActivity" with your actual start activity
                // or use a NavController to navigate to the start fragment
                // (e.g., findNavController().navigate(R.id.action_thankYou_to_startScreen))
                requireActivity().finish()
            }
        }.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Stop the timer to prevent memory leaks
        countdownTimer.cancel()
    }
}