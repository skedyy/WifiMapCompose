package com.skedtz.wifimap

import android.content.Context
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import java.io.File

class Initializer {
    fun InitAll(navController: NavController,context: Context,lifecycleOwner: LifecycleOwner, settingsViewModel: SettingsViewModel){
        //Init settings
        val serializedSettings = settingsViewModel.getSettings()
        Log.e("SettingsInit","mirror selected : ${ serializedSettings.downloads!!.mirrorSelected }")
        //Check for geoJson last modified date
        val filesDir = context.filesDir
        val geoJsonFolder = File(filesDir, "geojson")
        geoJsonFolder.mkdir()
        val geoJsonFile = File(geoJsonFolder, "Networks.geojson")
        val lastModified = geoJsonFile.lastModified()
        val currentTimestamp = System.currentTimeMillis()
        if(lastModified+259200000 <= currentTimestamp){
            navController.navigate("geoJsonDownload",NavOptions.Builder().setExitAnim(R.anim.to_left).setEnterAnim(R.anim.to_right).build())
        }
        //Check for App Updates
        val appVersion = serializedSettings.appVersion
        val result = NetworkViewModel().checkUpdates(appVersion)
        result.observe(lifecycleOwner,Observer{ appUpdateState->
            if(!result.value!!.contains("App Updated",true)){
                navController.navigate("appUpdate?url=${result.value!!}",NavOptions.Builder().setExitAnim(R.anim.to_left).setEnterAnim(R.anim.to_right).build())
            }
        })
    }
}