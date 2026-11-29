package id.my.andrianation.movie.utils

import android.net.ConnectivityManager
import android.net.NetworkCapabilities

interface ConnectivityChecker {
    fun isNetworkAvailable(): Boolean
}

class AndroidConnectivityChecker(private val manager: ConnectivityManager) : ConnectivityChecker {
    // Not NET_CAPABILITY_VALIDATED: a connected-but-timing-out network must fall through to the cache.
    override fun isNetworkAvailable(): Boolean {
        val caps = manager.getNetworkCapabilities(manager.activeNetwork ?: return false) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}