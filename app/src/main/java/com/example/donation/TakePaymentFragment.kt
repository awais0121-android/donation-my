package com.example.cardpaymentsstripe.presentation.fragments.dashboard.takePaymentFromBottomSheetData

import android.Manifest
import android.R
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.SyncStateContract
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.cardpaymentsstripe.R
import com.example.cardpaymentsstripe.helper.utils.AppPreferences
import com.example.cardpaymentsstripe.helper.utils.Constants
import com.example.cardpaymentsstripe.helper.webWork.StripeTokenProvider
import com.stripe.stripeterminal.Terminal
import com.stripe.stripeterminal.external.callable.Callback
import com.stripe.stripeterminal.external.callable.Cancelable
import com.stripe.stripeterminal.external.callable.DiscoveryListener
import com.stripe.stripeterminal.external.callable.PaymentIntentCallback
import com.stripe.stripeterminal.external.callable.ReaderCallback
import com.stripe.stripeterminal.external.callable.ReaderListener
import com.stripe.stripeterminal.external.callable.TerminalListener
import com.stripe.stripeterminal.external.models.CaptureMethod
import com.stripe.stripeterminal.external.models.CollectConfiguration
import com.stripe.stripeterminal.external.models.ConnectionConfiguration
import com.stripe.stripeterminal.external.models.DiscoveryConfiguration
import com.stripe.stripeterminal.external.models.PaymentIntent
import com.stripe.stripeterminal.external.models.PaymentIntentParameters
import com.stripe.stripeterminal.external.models.Reader
import com.stripe.stripeterminal.external.models.ReaderDisplayMessage
import com.stripe.stripeterminal.external.models.ReaderInputOptions
import com.stripe.stripeterminal.external.models.ReaderSoftwareUpdate
import com.stripe.stripeterminal.external.models.TerminalException
import com.stripe.stripeterminal.log.LogLevel

class TakePaymentFragment : Fragment(), TerminalListener, DiscoveryListener, ReaderListener {

    private lateinit var tvAmount: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnDiscoverReaders: Button
    private lateinit var btnProcessPayment: Button
    private lateinit var btnBack: Button

    private lateinit var appPreferences: AppPreferences
    private var checkTheCardReaderType = ""
    private var getCancelOnDiscovery: Cancelable? = null
    private var isReaderConnected = false
    private var paymentAmount: Double = 0.0

    private val tag = "TakePaymentFragment"

    // Permission launcher for location and Bluetooth permissions
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.entries.all { it.value }
        if (allGranted) {
            initializeTerminalSDK()
        } else {
            showToast("Permissions required for payment processing")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            paymentAmount = it.getFloat("donationAmount", 0f).toDouble()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_take_payment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        appPreferences = AppPreferences(requireContext())
        initViews(view)
        setupListeners()
        checkPermissionsAndInitialize()
        updateUI()
    }

    private fun initViews(view: View) {
        tvAmount = view.findViewById(R.id.tvAmount)
        tvStatus = view.findViewById(R.id.tvStatus)
        btnDiscoverReaders = view.findViewById(R.id.btnDiscoverReaders)
        btnProcessPayment = view.findViewById(R.id.btnProcessPayment)
        btnBack = view.findViewById(R.id.btnBack)

        tvAmount.text = "£ %.2f".format(paymentAmount)

        // Get stored reader type preference
        val storeSelectedReaderType = appPreferences.getString(AppPreferences.CARD_READER_TYPE)
        checkTheCardReaderType = if (storeSelectedReaderType.isEmpty() || storeSelectedReaderType == SyncStateContract.Constants.CARD_READER) {
            SyncStateContract.Constants.CARD_READER
        } else {
            SyncStateContract.Constants.TAP_TO_PAY
        }
    }

    private fun setupListeners() {
        btnDiscoverReaders.setOnClickListener {
            discoverReaders()
        }

        btnProcessPayment.setOnClickListener {
            if (isReaderConnected) {
                processPayment()
            } else {
                showToast("Please connect to a reader first")
            }
        }

        btnBack.setOnClickListener {
            // Navigate back or close fragment
            requireActivity().onBackPressed()
        }
    }

    private fun checkPermissionsAndInitialize() {
        val permissions = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BLUETOOTH_CONNECT)
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BLUETOOTH_SCAN)
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
        }

        if (permissions.isEmpty()) {
            initializeTerminalSDK()
        } else {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }

    // Terminal SDK initialization
    private fun initializeTerminalSDK() {
        Log.d(tag, "initializeTerminalSDK")
        val logLevel = LogLevel.VERBOSE

        if (!Terminal.isInitialized()) {
            Terminal.initTerminal(requireContext(), logLevel, StripeTokenProvider(), this)
        } else {
            updateStatus("Terminal SDK initialized")
        }
    }

    @SuppressLint("MissingPermission")
    private fun discoverReaders() {
        Log.d(tag, "discoverReaders")
        updateStatus("Discovering readers...")

        if (checkTheCardReaderType.contains(Constants.CARD_READER, ignoreCase = true)) {
            // Discover Bluetooth card readers
            val discoveryConfig = DiscoveryConfiguration.BluetoothDiscoveryConfiguration(0, false)
            Terminal.getInstance().discoverReaders(discoveryConfig, this, object : Callback {
                override fun onSuccess() {
                    Log.d(tag, "discoverReaders: onSuccess")
                }

                override fun onFailure(e: TerminalException) {
                    Log.e(tag, "discoverReaders: onFailure - $e")
                    updateStatus("Failed to discover readers")
                }
            })
        } else {
            // Discover tap to pay readers
            val config = DiscoveryConfiguration.LocalMobileDiscoveryConfiguration(isSimulated = false)
            getCancelOnDiscovery = Terminal.getInstance().discoverReaders(config, this, object : Callback {
                override fun onSuccess() {
                    Log.d(tag, "discoverReadersTapToPay: onSuccess")
                }

                override fun onFailure(e: TerminalException) {
                    Log.e(tag, "discoverReadersTapToPay: onFailure - $e")
                    updateStatus("Failed to discover tap to pay readers")
                }
            })
        }
    }

    private fun connectToReader(reader: Reader) {
        Log.d(tag, "connectToReader")
        updateStatus("Connecting to reader...")

        val locationId = appPreferences.getString(AppPreferences.LOCATION_ID)

        if (checkTheCardReaderType.contains(Constants.CARD_READER, ignoreCase = true)) {
            // Connect to Bluetooth reader
            val connectionConfig = ConnectionConfiguration.BluetoothConnectionConfiguration(locationId)
            Terminal.getInstance().connectBluetoothReader(reader, connectionConfig, this, object : ReaderCallback {
                override fun onSuccess(reader: Reader) {
                    Log.d(tag, "Successfully connected to Bluetooth reader")
                    isReaderConnected = true
                    updateStatus("Reader connected successfully")
                    updateUI()
                }

                override fun onFailure(e: TerminalException) {
                    Log.e(tag, "Failed to connect to Bluetooth reader: $e")
                    updateStatus("Failed to connect to reader")
                }
            })
        } else {
            // Connect to tap to pay reader
            val config = ConnectionConfiguration.LocalMobileConnectionConfiguration(locationId)
            Terminal.getInstance().connectLocalMobileReader(reader, config, object : ReaderCallback {
                override fun onSuccess(reader: Reader) {
                    Log.d(tag, "Connected to tap to pay reader")
                    isReaderConnected = true
                    updateStatus("Tap to pay ready")
                    updateUI()
                }

                override fun onFailure(e: TerminalException) {
                    Log.e(tag, "Failed to connect to tap to pay reader: $e")
                    updateStatus("Failed to connect to tap to pay")
                }
            })
        }
    }

    private fun processPayment() {
        Log.d(tag, "processPayment")
        updateStatus("Creating payment intent...")

        val amount = (paymentAmount * 100).toInt()
        val parameters = PaymentIntentParameters.Builder()
            .setCaptureMethod(CaptureMethod.Automatic)
            .setAmount(amount.toLong())
            .setCurrency("gbp")
            .build()

        Terminal.getInstance().createPaymentIntent(parameters, object : PaymentIntentCallback {
            override fun onSuccess(paymentIntent: PaymentIntent) {
                Log.d(tag, "Payment intent created successfully")
                updateStatus("Payment intent created")
                collectPayment(paymentIntent)
            }

            override fun onFailure(e: TerminalException) {
                Log.e(tag, "Failed to create payment intent: $e")
                updateStatus("Failed to create payment intent")
                showToast("Failed to create payment intent: ${e.localizedMessage}")
            }
        })
    }

    private fun collectPayment(paymentIntent: PaymentIntent) {
        Log.d(tag, "collectPayment")
        updateStatus("Please insert, tap, or swipe card...")

        val collectConfig = CollectConfiguration.Builder().updatePaymentIntent(true).build()

        Terminal.getInstance().collectPaymentMethod(
            paymentIntent, object : PaymentIntentCallback {
                override fun onSuccess(paymentIntent: PaymentIntent) {
                    Log.d(tag, "Payment method collected successfully")
                    updateStatus("Card detected - processing payment...")
                    confirmPayment(paymentIntent)
                }

                override fun onFailure(e: TerminalException) {
                    Log.e(tag, "Failed to collect payment method: $e")
                    updateStatus("Failed to collect payment method")
                    showToast("Payment collection failed: ${e.localizedMessage}")
                }
            }, collectConfig
        )
    }

    private fun confirmPayment(paymentIntent: PaymentIntent) {
        Log.d(tag, "confirmPayment")
        updateStatus("Confirming payment...")

        Terminal.getInstance().confirmPaymentIntent(paymentIntent, object : PaymentIntentCallback {
            override fun onSuccess(paymentIntent: PaymentIntent) {
                Log.d(tag, "Payment confirmed successfully")
                updateStatus("Payment successful!")
                showToast("Payment processed successfully!")

                // Reset UI
                isReaderConnected = false
                updateUI()

                // Navigate to success screen or back
                requireActivity().onBackPressed()
            }

            override fun onFailure(e: TerminalException) {
                Log.e(tag, "Failed to confirm payment: $e")
                updateStatus("Payment failed")
                showToast("Payment failed: ${e.localizedMessage}")
            }
        })
    }

    private fun updateStatus(message: String) {
        requireActivity().runOnUiThread {
            tvStatus.text = message
        }
    }

    private fun updateUI() {
        requireActivity().runOnUiThread {
            btnProcessPayment.isEnabled = isReaderConnected
            if (isReaderConnected) {
                btnDiscoverReaders.text = "Reader Connected"
                btnDiscoverReaders.isEnabled = false
            } else {
                btnDiscoverReaders.text = "Discover Readers"
                btnDiscoverReaders.isEnabled = true
            }
        }
    }

    private fun showToast(message: String) {
        requireActivity().runOnUiThread {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }

    // TerminalListener implementations
    override fun onUnexpectedReaderDisconnect(reader: Reader) {
        Log.d(tag, "onUnexpectedReaderDisconnect: ${reader.id}")
        isReaderConnected = false
        updateStatus("Reader disconnected unexpectedly")
        updateUI()
    }

    override fun onConnectionStatusChange(status: com.stripe.stripeterminal.external.models.ConnectionStatus) {
        Log.d(tag, "onConnectionStatusChange: $status")
    }

    override fun onPaymentStatusChange(status: com.stripe.stripeterminal.external.models.PaymentStatus) {
        Log.d(tag, "onPaymentStatusChange: $status")
    }

    override fun onStartInstallingUpdate(update: ReaderSoftwareUpdate, cancelable: Cancelable) {
        Log.d(tag, "onStartInstallingUpdate")
    }

    override fun onReportReaderSoftwareUpdateProgress(progress: Float) {
        Log.d(tag, "onReportReaderSoftwareUpdateProgress: $progress")
    }

    override fun onFinishInstallingUpdate(update: ReaderSoftwareUpdate?, e: TerminalException?) {
        Log.d(tag, "onFinishInstallingUpdate")
    }

    // DiscoveryListener implementations
    override fun onStartDiscovery() {
        Log.d(tag, "onStartDiscovery")
    }

    override fun onStopDiscovery() {
        Log.d(tag, "onStopDiscovery")
    }

    override fun onUpdateDiscoveredReaders(readers: List<Reader>) {
        Log.d(tag, "onUpdateDiscoveredReaders: ${readers.size} readers")

        if (readers.isNotEmpty()) {
            val reader = readers[0]
            connectToReader(reader)
        }
    }

    // ReaderListener implementations
    override fun onStartReaderReconnection() {
        Log.d(tag, "onStartReaderReconnection")
    }

    override fun onStopReaderReconnection() {
        Log.d(tag, "onStopReaderReconnection")
    }

    override fun onReaderReportEvent(event: com.stripe.stripeterminal.external.models.ReaderEvent) {
        Log.d(tag, "onReaderReportEvent: $event")
    }

    override fun onReaderReportLowBatteryWarning() {
        Log.d(tag, "onReaderReportLowBatteryWarning")
    }

    override fun onReaderReportAvailableUpdate(update: ReaderSoftwareUpdate) {
        Log.d(tag, "onReaderReportAvailableUpdate")
    }

    override fun onReaderReportStartUpdateProgress(update: ReaderSoftwareUpdate) {
        Log.d(tag, "onReaderReportStartUpdateProgress")
    }

    override fun onReaderReportFinishUpdateProgress(update: ReaderSoftwareUpdate?) {
        Log.d(tag, "onReaderReportFinishUpdateProgress")
    }

    override fun onReaderReportUnexpectedReaderDisconnect(reader: Reader) {
        Log.d(tag, "onReaderReportUnexpectedReaderDisconnect")
    }

    override fun onReaderReportForwardingError(e: TerminalException) {
        Log.d(tag, "onReaderReportForwardingError: $e")
    }

    override fun onReaderReportConnectedReader(reader: Reader) {
        Log.d(tag, "onReaderReportConnectedReader: ${reader.id}")
    }

    override fun onReaderReportDisconnectedReader() {
        Log.d(tag, "onReaderReportDisconnectedReader")
    }

    override fun onReaderReportPaymentIntentStatusUpdate(paymentIntent: PaymentIntent) {
        Log.d(tag, "onReaderReportPaymentIntentStatusUpdate")
    }

    override fun onReaderReportPaymentMethodStatusUpdate(paymentMethod: com.stripe.stripeterminal.external.models.PaymentMethod) {
        Log.d(tag, "onReaderReportPaymentMethodStatusUpdate")
    }

    override fun onReaderReportDisplayMessage(message: ReaderDisplayMessage) {
        Log.d(tag, "onReaderReportDisplayMessage: $message")
    }

    override fun onReaderReportRequestReaderInput(inputOptions: ReaderInputOptions) {
        Log.d(tag, "onReaderReportRequestReaderInput: $inputOptions")
    }

    override fun onReaderReportRequestReaderDisplayMessage(displayMessage: ReaderDisplayMessage) {
        Log.d(tag, "onReaderReportRequestReaderDisplayMessage: $displayMessage")
    }
}

