package com.example.donation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.util.Patterns
import android.view.*
import android.widget.*
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class AuthFragment : Fragment() {

    private lateinit var btnSignInTab: TextView
    private lateinit var btnSignUpTab: TextView
    private lateinit var tvFullName: TextView
    private lateinit var etFullName: EditText
    private lateinit var tvConfirmPassword: TextView
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnAction: Button
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var ivTogglePassword: ImageView
    private lateinit var ivToggleConfirmPassword: ImageView
    private lateinit var mainLayout: ConstraintLayout
    private lateinit var contentLayout: ConstraintLayout

    private val client = OkHttpClient()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_auth, container, false)
        initViews(view)
        setupListeners()
        etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
        etConfirmPassword.transformationMethod = PasswordTransformationMethod.getInstance()
        updateUIForSignIn()
        askPermissions()
        return view
    }

    private fun askPermissions() {
        val neededPerms = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.NFC,
            Manifest.permission.INTERNET,
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_SCAN
        )
        val missing = neededPerms.filter {
            ContextCompat.checkSelfPermission(requireContext(), it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(requireActivity(), missing.toTypedArray(), 1001)
        }
    }

    private fun initViews(view: View) {
        btnSignInTab = view.findViewById(R.id.btnSignInTab)
        btnSignUpTab = view.findViewById(R.id.btnSignUpTab)
        tvFullName = view.findViewById(R.id.tvFullName)
        etFullName = view.findViewById(R.id.etFullName)
        tvConfirmPassword = view.findViewById(R.id.tvConfirmPassword)
        etConfirmPassword = view.findViewById(R.id.etConfirmPassword)
        etEmail = view.findViewById(R.id.etEmail)
        etPassword = view.findViewById(R.id.etPassword)
        ivTogglePassword = view.findViewById(R.id.ivTogglePassword)
        ivToggleConfirmPassword = view.findViewById(R.id.ivToggleConfirmPassword)
        btnAction = view.findViewById(R.id.btnAction)
        mainLayout = view.findViewById(R.id.main_layout)
        contentLayout = view.findViewById(R.id.contentLayout)
    }

    private fun setupListeners() {
        btnSignInTab.setOnClickListener { updateUIForSignIn() }
        btnSignUpTab.setOnClickListener { updateUIForSignUp() }

        btnAction.setOnClickListener {
            if (btnAction.text.toString().equals("Sign In", true)) handleSignIn()
            else handleSignUp()
        }

        ivTogglePassword.setOnClickListener { togglePasswordVisibility(etPassword, ivTogglePassword) }
        ivToggleConfirmPassword.setOnClickListener { togglePasswordVisibility(etConfirmPassword, ivToggleConfirmPassword) }
    }

    private fun handleSignIn() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            showToast("Please fill all fields")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email")
            return
        }

        val json = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        val body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json.toString())
        val request = Request.Builder()
            .url("https://api-staging-cardreader.xepos.co.uk/api/login")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                requireActivity().runOnUiThread {
                    showToast("Login failed: ${e.message}")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val respStr = response.body?.string()
                Log.e("AuthFragment", "Login response: $respStr")
                try {
                    val respJson = JSONObject(respStr ?: "{}")
                    val success = parseSuccess(respJson)
                    requireActivity().runOnUiThread {
                        if (success) {
                            val data = respJson.getJSONObject("data")
                            UserPrefs.saveUser(requireContext(), data)
                            showToast("Login Successful")
                            findNavController().navigate(R.id.action_authFragment_to_welcomeFragment)
                        } else {
                            showToast("Login failed: ${respJson.optString("message")}")
                        }
                    }
                } catch (e: Exception) {
                    requireActivity().runOnUiThread {
                        showToast("Login parse error: ${e.message}")
                    }
                }
            }
        })
    }

    private fun handleSignUp() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showToast("Please fill all fields")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email")
            return
        }
        if (password != confirmPassword) {
            showToast("Passwords do not match")
            return
        }

        val parts = fullName.split(" ")
        val firstName = parts.firstOrNull() ?: fullName
        val lastName = if (parts.size > 1) parts.drop(1).joinToString(" ") else "User"

        val json = JSONObject().apply {
            put("firstName", firstName)
            put("lastName", lastName)
            put("email", email)
            put("password", password)
            put("confirmPassword", confirmPassword)
            put("businessType", "SoleTrader")

            // Autofilled required fields
            put("phone", "+447900896574")
            put("representative_address_city", "London")
            put("representative_address_line1", "221B Baker Street")
            put("representative_address_postal_code", "NW16XE")
            put("representative_address_state", "ENG")
            put("representative_dob_day", 15)
            put("representative_dob_month", 6)
            put("representative_dob_year", 1995)
            put("merchant_code", "5734")
            put("business_name", "John’s Coffee Shop")
            put("business_address_line1", "10 Oxford Street")
            put("business_address_city", "London")
            put("business_address_postal_code", "W1D1LT")
            put("business_address_state", "ENG")
            put("sort_code", "04-00-04")
            put("account_number", "00012345")
            put("account_title", "John Doe")
            put("country", "GB")
            put("platform", "App")
            put("source", "postman_test")
        }

        val body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json.toString())
        val request = Request.Builder()
            .url("https://api-staging-cardreader.xepos.co.uk/api/registration-mobile")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                requireActivity().runOnUiThread {
                    showToast("Signup failed: ${e.message}")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val respStr = response.body?.string()
                Log.e("AuthFragment", "Signup response: $respStr")
                try {
                    val respJson = JSONObject(respStr ?: "{}")
                    val success = parseSuccess(respJson)
                    requireActivity().runOnUiThread {
                        if (success) {
                            showToast("Signup successful! Please Sign In.")
                            updateUIForSignIn(email)
                        } else {
                            showToast("Signup failed: ${respJson.optString("message")}")
                        }
                    }
                } catch (e: Exception) {
                    requireActivity().runOnUiThread {
                        showToast("Signup parse error: ${e.message}")
                    }
                }
            }
        })
    }

    private fun parseSuccess(json: JSONObject): Boolean {
        return when (val s = json.opt("success")) {
            is Boolean -> s
            is String -> s.equals("true", true)
            else -> false
        }
    }

    private fun updateUIForSignIn(prefillEmail: String = "") {
        setTabSelected(btnSignInTab, true)
        setTabSelected(btnSignUpTab, false)
        tvFullName.visibility = View.GONE
        etFullName.visibility = View.GONE
        tvConfirmPassword.visibility = View.GONE
        etConfirmPassword.visibility = View.GONE
        ivToggleConfirmPassword.visibility = View.GONE
        ivTogglePassword.visibility = View.VISIBLE
        etEmail.setText(prefillEmail)
        setActionButton("Sign In")
    }

    private fun updateUIForSignUp() {
        setTabSelected(btnSignUpTab, true)
        setTabSelected(btnSignInTab, false)
        tvFullName.visibility = View.VISIBLE
        etFullName.visibility = View.VISIBLE
        tvConfirmPassword.visibility = View.VISIBLE
        etConfirmPassword.visibility = View.VISIBLE
        ivToggleConfirmPassword.visibility = View.VISIBLE
        ivTogglePassword.visibility = View.VISIBLE
        etFullName.text.clear()
        etEmail.text.clear()
        etPassword.text.clear()
        etConfirmPassword.text.clear()
        setActionButton("Create Account")
    }

    private fun setTabSelected(tab: TextView, selected: Boolean) {
        tab.alpha = if (selected) 1.0f else 0.5f
    }

    private fun setActionButton(text: String) {
        btnAction.text = text
    }

    private fun togglePasswordVisibility(editText: EditText, toggleIcon: ImageView) {
        if (editText.transformationMethod is PasswordTransformationMethod) {
            editText.transformationMethod = null
        } else {
            editText.transformationMethod = PasswordTransformationMethod.getInstance()
        }
        editText.setSelection(editText.text.length)
    }

    private fun showToast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }
}
