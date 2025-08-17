package com.skedtz.wifimap

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.onDownload
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentLength
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class NetworkViewModel: ViewModel() {
    sealed class DownloadState {
        object Idle : DownloadState()
        object Starting : DownloadState()
        data class Progressing(val percentage: Int) : DownloadState()
        data class Success(val status:Boolean) : DownloadState()
        data class Error(val message: String) : DownloadState()
    }

    val client = HttpClient{
        expectSuccess = true
    }
    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState = _downloadState.asStateFlow()
    fun downloadGeoJson(url: String, context: Context) {
        val filesDir = context.filesDir
        val geoJsonFolder = File(filesDir, "geojson")
        geoJsonFolder.mkdir()
        val geoJsonFile = File(geoJsonFolder, "Networks.geojson")
        viewModelScope.launch {
            try {
                _downloadState.value = DownloadState.Starting
                val response = client.get(url) {
                    onDownload { bytesSentTotal, contentLength ->
                        val progress = if (contentLength!! > 0) {
                            (bytesSentTotal * 100 / contentLength).toInt().coerceIn(0, 100)
                        } else {
                            -1
                        }

                        if (progress % 5 == 0 || progress == 100) {
                            _downloadState.value = DownloadState.Progressing(progress)
                            Log.d("AppUpdates","progreso $progress")
                        }
                    }
                }
                withContext(Dispatchers.IO) {
                    FileOutputStream(geoJsonFile).use { fos ->
                        val channel = response.bodyAsChannel()
                        val buffer = ByteArray(3092)

                        while (!channel.isClosedForRead) {
                            val bytesRead = channel.readAvailable(buffer)
                            if (bytesRead > 0) {
                                fos.write(buffer, 0, bytesRead)
                            } else {
                                break
                            }
                        }
                    }
                }

                _downloadState.value = DownloadState.Success(true)
            } catch (e: Exception) {
                _downloadState.value = DownloadState.Error("Error: ${e.localizedMessage ?: "Desconocido"}")
                Log.e("Download", "Fallo en descarga", e)
                resetState()
            }
        }
    }
    fun addNetwork(name:String,pass:String,long:Double,lat:Double){
        val client = HttpClient(CIO)
        _downloadState.value = DownloadState.Starting
        viewModelScope.launch {
            try{
                val newName = java.net.URLEncoder.encode(name, "utf-8")
                val newPass = java.net.URLEncoder.encode(pass, "utf-8")
                Log.d("AddNetwork NetworkOperations","https://skedtz.alwaysdata.net/api/networks/add?long=$long&lat=$lat&name=$newName&pass=$newPass")
                val response: HttpResponse = client.get("https://skedtz.alwaysdata.net/api/networks/add?long=$long&lat=$lat&name=$newName&pass=$newPass")
                _downloadState.value = DownloadState.Progressing(0)
                when(response.status){
                    HttpStatusCode.OK ->{
                        _downloadState.value = DownloadState.Progressing(100)
                        _downloadState.value = DownloadState.Success(true)
                        Log.d("AddNetwork",_downloadState.value.toString())
                    }
                    else ->{
                        val responseText = response.bodyAsText()
                        _downloadState.value = DownloadState.Error("Error: $responseText")
                        Log.e("AddNetwork NetworkOP", responseText)
                        resetState()
                    }
                }
            }catch(e: Exception){
                _downloadState.value = DownloadState.Error("Error: ${e.localizedMessage}")
                Log.e("addNetwork", e.toString())
                Log.e("AddNetwork NetworkOP catc", e.localizedMessage)
                resetState()
            }
        }


    }
    fun checkUpdates(version:Double): MutableLiveData<String> {
        val client = HttpClient(CIO)
        var appUpdateState = MutableLiveData<String>()
        viewModelScope.launch {
            try{
                _downloadState.value = DownloadState.Starting
                val response: HttpResponse = client.get("https://skedtz.alwaysdata.net/api/updates?version=$version")
                val responseText = response.bodyAsText(Charsets.UTF_8)
                if(responseText.contains("App Updated",true)){
                    appUpdateState.postValue("App Updated")
                }else{
                    appUpdateState.postValue(responseText)
                }
            }catch(e: Exception){
                _downloadState.value = DownloadState.Error("Error: ${e.localizedMessage}")
                Log.e("checkUpdates", e.toString())
                resetState()
            }
        }
        return appUpdateState
    }
    fun downloadUpdate(url:String,context: Context){
        val cacheDir = context.cacheDir
        val appUpdatesFolder = File(cacheDir, "app_updates")
        appUpdatesFolder.mkdir()
        val appUpdateFile = File(appUpdatesFolder, "WifiMap_Update.apk")

        viewModelScope.launch {
            try {
                _downloadState.value = DownloadState.Starting
                val response = client.get(url) {
                    onDownload { bytesSentTotal, contentLength ->
                        val progress = if (contentLength!! > 0) {
                            (bytesSentTotal * 100 / contentLength).toInt().coerceIn(0, 100)
                        } else {
                            -1
                        }

                        if (progress % 5 == 0 || progress == 100) {
                            _downloadState.value = DownloadState.Progressing(progress)
                            Log.d("AppUpdates","progreso $progress")
                        }
                    }
                }
                withContext(Dispatchers.IO) {
                    FileOutputStream(appUpdateFile).use { fos ->
                        val channel = response.bodyAsChannel()
                        val buffer = ByteArray(3092)

                        while (!channel.isClosedForRead) {
                            val bytesRead = channel.readAvailable(buffer)
                            if (bytesRead > 0) {
                                fos.write(buffer, 0, bytesRead)
                            } else {
                                break
                            }
                        }
                    }
                    val apkUri = FileProvider.getUriForFile(
                        context,
                        context.packageName + ".fileprovider",
                        appUpdateFile
                    )
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setDataAndType(apkUri, "application/vnd.android.package-archive")
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (intent.resolveActivity(context.getPackageManager()) != null) {
                        context.startActivity(intent);
                    } else {
                        Toast.makeText(context, "No app found to open APK", Toast.LENGTH_SHORT).show();
                    }
                }

                _downloadState.value = DownloadState.Success(true)
            } catch (e: Exception) {
                _downloadState.value = DownloadState.Error("Error: ${e.localizedMessage ?: "Desconocido"}")
                Log.e("Download", "Fallo en descarga", e)
                resetState()
            }

        }
    }
    fun resetState(){
        _downloadState.value = DownloadState.Idle
    }
    override fun onCleared() {
        super.onCleared()
        client.close()
    }
}
