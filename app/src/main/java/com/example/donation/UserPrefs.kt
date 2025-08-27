package com.example.donation

import android.content.Context
import org.json.JSONObject

object UserPrefs {
    private const val PREFS_NAME = "user_prefs"
    private const val KEY_USER_JSON = "user_json"
    private const val KEY_IS_LOGGED_IN = "isLoggedIn"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Save the whole user JSON dynamically */
    fun saveUser(context: Context, userData: JSONObject) {
        prefs(context).edit().apply {
            putString(KEY_USER_JSON, userData.toString())
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    /** Get entire JSON back */
    fun getUser(context: Context): JSONObject? {
        val jsonStr = prefs(context).getString(KEY_USER_JSON, null) ?: return null
        return JSONObject(jsonStr)
    }

    /** Get any field dynamically */
    fun getUserField(context: Context, key: String): String? {
        return getUser(context)?.optString(key, null)
    }

    fun logoutUser(context: Context) {
        prefs(context).edit().apply {
            remove(KEY_USER_JSON)
            putBoolean(KEY_IS_LOGGED_IN, false)
            apply()
        }
    }

    fun isUserLoggedIn(context: Context): Boolean =
        prefs(context).getBoolean(KEY_IS_LOGGED_IN, false)

    fun getUserToken(context: Context): String? =
        getUserField(context, "token")

    // Stripe-specific helper methods
    fun getStripeId(context: Context): String? =
        getUserField(context, "stripeId")

    fun getLocationId(context: Context): String? =
        getUserField(context, "locationId")
}
