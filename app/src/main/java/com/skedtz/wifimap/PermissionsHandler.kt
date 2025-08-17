package com.skedtz.wifimap

import android.content.Context
import com.mapbox.android.core.permissions.PermissionsListener
import com.mapbox.android.core.permissions.PermissionsManager

class PermissionsHandler: PermissionsListener {
    fun requestLocationPermission(context: Context,activity: MainActivity) {
        if (PermissionsManager.areLocationPermissionsGranted(context)) {
            // Permission sensitive logic called here, such as activating the Maps SDK's LocationComponent to show the device's location
        } else {
            var permissionsManager = PermissionsManager(this)
            permissionsManager.requestLocationPermissions(activity)
        }
    }

    override fun onExplanationNeeded(permissionsToExplain: List<String>) {
    }
    override fun onPermissionResult(granted: Boolean) {
    }
}