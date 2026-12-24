package com.github.libretube.helpers

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.github.libretube.api.RetrofitInstance
import com.github.libretube.enums.SyncServerType
import com.github.libretube.repo.UserDataRepositoryHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.net.Inet6Address
import java.net.InetAddress
import java.net.UnknownHostException

/**
 * Since Android 17, connecting to devices in the local network requires a runtime permission. That's
 * only relevant for users who host their sync server or Piped instance at home.
 */
object LocalNetworkHelper {
    @RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
    const val PERMISSION = Manifest.permission.ACCESS_LOCAL_NETWORK

    /**
     * Whether the configured server can't be reached until the user grants [PERMISSION].
     */
    suspend fun isPermissionMissing(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) return false

        val serverUrl = when (UserDataRepositoryHelper.syncServerType) {
            SyncServerType.NONE -> return false
            SyncServerType.PIPED -> RetrofitInstance.pipedAuthUrl
            SyncServerType.LIBRETUBE -> RetrofitInstance.libretubeSyncServerUrl
        }

        val permissionState = ContextCompat.checkSelfPermission(context, PERMISSION)
        if (permissionState == PackageManager.PERMISSION_GRANTED) return false

        val host = serverUrl.toHttpUrlOrNull()?.host ?: return false
        return withContext(Dispatchers.IO) { isLocalHost(host) }
    }

    /**
     * Whether the [host] is or resolves to a device in the local network.
     */
    fun isLocalHost(host: String): Boolean {
        // resolving these already requires the permission
        if (host.endsWith(".local", ignoreCase = true)) return true

        return try {
            InetAddress.getAllByName(host).any { it.isLocalNetworkAddress() }
        } catch (_: UnknownHostException) {
            false
        }
    }

    private fun InetAddress.isLocalNetworkAddress(): Boolean {
        // unique local addresses, i.e. fc00::/7
        val isUniqueLocal = this is Inet6Address && (address[0].toInt() and 0xFE) == 0xFC
        return isSiteLocalAddress || isLinkLocalAddress || isUniqueLocal
    }
}
