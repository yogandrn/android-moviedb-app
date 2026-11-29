package id.my.andrianation.movie.utils

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET
import com.google.common.base.Joiner.on
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ConnectivityCheckerTest {
    private val manager = mock<ConnectivityManager>()
    private val checker = AndroidConnectivityChecker(manager)
    private val network = mock<Network>()

    /**
     * Skenario : tidak ada jaringan aktif
     * Given    : activeNetwork bernilai null
     * When     : isNetworkAvailable dipanggil
     * Then     : hasilnya false
     */
    @Test
    fun `returns false without active network`() {
        whenever(manager.activeNetwork).thenReturn(null)
        assertFalse(checker.isNetworkAvailable())
    }

    /**
     * Skenario : jaringan aktif tanpa capability INTERNET
     * Given    : hasCapability(INTERNET) bernilai false
     * When     : isNetworkAvailable dipanggil
     * Then     : hasilnya false
     */
    @Test fun `returns false when network lacks internet capability`() {
        val caps = mock<NetworkCapabilities> { on { hasCapability(NET_CAPABILITY_INTERNET) } doReturn false }
        whenever(manager.activeNetwork).thenReturn(network)
        whenever(manager.getNetworkCapabilities(network)).thenReturn(caps)
        assertFalse(checker.isNetworkAvailable())
    }

    /**
     * Skenario : jaringan aktif dengan capability INTERNET (tanpa VALIDATED)
     * Given    : hasCapability(INTERNET) bernilai true
     * When     : isNetworkAvailable dipanggil
     * Then     : hasilnya true
     */

    @Test fun `returns true when network has internet capability`() {
        val caps = mock<NetworkCapabilities> { on { hasCapability(NET_CAPABILITY_INTERNET) } doReturn true }
        whenever(manager.activeNetwork).thenReturn(network)
        whenever(manager.getNetworkCapabilities(network)).thenReturn(caps)
        assertTrue(checker.isNetworkAvailable())
    }
}