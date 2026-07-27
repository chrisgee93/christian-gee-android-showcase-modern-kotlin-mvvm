package com.christiangee.showcase.data.local.session

import android.content.SharedPreferences
import javax.inject.Inject

class EncryptedSessionStorage @Inject constructor(
    private val sharedPreferences: SharedPreferences
) : SessionStorage {

    override fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    override fun setLoggedIn(isLoggedIn: Boolean) {
        sharedPreferences
            .edit()
            .putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
            .apply()
    }

    private companion object {
        const val KEY_IS_LOGGED_IN = "is_logged_in"
    }
}
