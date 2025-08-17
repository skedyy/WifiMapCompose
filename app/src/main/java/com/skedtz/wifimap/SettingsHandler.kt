package com.skedtz.wifimap

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.gson.Gson
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.lang.Exception
import kotlin.reflect.KClass
import kotlin.system.exitProcess

class SettingsViewModel: ViewModel() {
    data class downloadSettings(
        var mirrorSelected:Int = 0,
        var cellularData:Boolean = false
    )
    data class DownloadsSettings(
        val primaryMirror:String = "https://skedtz.alwaysdata.net/api/geojson",
        val secondaryMirror:String = "https://www.dl.dropboxusercontent.com/scl/fi/n0yawixqud3o1bs3if7xj/Networks_valid.geojson?rlkey=tsdl4bbdt6ixpt2urzchckus8&st=f7pw6y9q&dl=1",
        var mirrorSelected:Int = 0,
        var cellularData:Boolean = false
    )
    data class generalSettings(
        val appVersion:Double = 2.0,
        val downloads: downloadSettings? = null
    )
    object preferencesKeys{
        val appVersion = doublePreferencesKey("app_version")
        val mirrorSelected = intPreferencesKey("mirror_selected")
        val celullarData = booleanPreferencesKey("cellular_data")

    }
    var serializedSettings: generalSettings? = null
    fun initializeSettings(context: Context){

        val filesDir = context.filesDir
        val settingsFolder = File(filesDir, "settings")
        settingsFolder.mkdir()
        val settingsFile = File(settingsFolder, "settings.json")
        val gson = Gson()

        if(!settingsFile.exists()) {
            val defaultSettings = """
                {
                    "appVersion": ${generalSettings().appVersion},
                    "downloads": {
                        "mirrorSelected": ${downloadSettings().mirrorSelected},
                        "cellularData": ${downloadSettings().cellularData}
                    }
                }    
            """
            val serializedSettings = gson.fromJson(defaultSettings,generalSettings::class.java)
            val writableSetting = gson.toJson(serializedSettings)
            settingsFile.writeText(writableSetting)
            this.serializedSettings = serializedSettings
            Log.e("SettingsInit","settings : $serializedSettings")

        }else{
            val bufferedReader: BufferedReader = settingsFile.bufferedReader()
            val inputString = bufferedReader.use { it.readText() }
            serializedSettings = gson.fromJson(inputString, generalSettings::class.java)
            Log.e("SettingsInit","settings : $serializedSettings")
        }
    }


    fun getSettings(): generalSettings {
        return requireNotNull(serializedSettings)
    }

    fun saveSettings(settings: generalSettings,context: Context){
        val filesDir = context.filesDir
        val settingsFolder = File(filesDir, "settings")
        settingsFolder.mkdir()
        val settingsFile = File(settingsFolder, "settings.json")
        val gson = Gson()
        val jsonSettings = gson.toJson(settings)
        Log.d("json new settings", "NEW SETTINGS")
        Log.d("json new settings", jsonSettings)
        settingsFile.writeText(jsonSettings)
        this.initializeSettings(context)

    }

    fun getDownloadMirror(mirrorSelected: Int): String {
        when(mirrorSelected){
            0 -> return DownloadsSettings().primaryMirror
            1 -> return DownloadsSettings().secondaryMirror
        }
        return ""
    }
}