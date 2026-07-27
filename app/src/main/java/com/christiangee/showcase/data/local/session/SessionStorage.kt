package com.christiangee.showcase.data.local.session

interface SessionStorage {
    fun isLoggedIn(): Boolean
    fun setLoggedIn(isLoggedIn: Boolean)
}
