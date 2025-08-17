package com.skedtz.wifimap.ui

import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.skedtz.wifimap.NetworkUtils
import com.skedtz.wifimap.NetworkViewModel
import com.skedtz.wifimap.R
import com.skedtz.wifimap.SettingsViewModel

class GeoJsonDownload {
    @Composable
    fun DownloadGeoJsonInit(padding: PaddingValues,context: Context,navController: NavController,settingsViewModel: SettingsViewModel){
        val viewModel: NetworkViewModel = viewModel()
        val downloadState = viewModel.downloadState.collectAsState()
        val settings = settingsViewModel.getSettings()
        val celullarEnabled = settings.downloads!!.cellularData

        Box(Modifier.padding(bottom = padding.calculateBottomPadding(), top = padding.calculateTopPadding()).fillMaxSize()){
            Card(modifier = Modifier.size(width = 350.dp, height = 400.dp).align(Alignment.Center)){
                Image(modifier = Modifier.size(80.dp).align(Alignment.CenterHorizontally), painter = painterResource(R.drawable.downloading), contentDescription = "Downloading")
                Text("Downloading Networks Database", fontWeight = FontWeight.Bold, fontSize=20.sp,modifier = Modifier.align(Alignment.CenterHorizontally).padding(top=20.dp))
                Text("This is required for the base functionality of the app, please do not close the app.",modifier = Modifier.padding(top=20.dp), textAlign = TextAlign.Center)
                Spacer(Modifier.size(20.dp))
                Column(Modifier.align(Alignment.CenterHorizontally)){
                    when(val state = downloadState.value){
                        is NetworkViewModel.DownloadState.Idle ->{
                            val downloadMirror = settingsViewModel.getDownloadMirror(settings.downloads!!.mirrorSelected)
                            Log.d("geoJsonDownload","Mirror:$downloadMirror")
                            when(NetworkUtils().getNetworkCapabilities(context)){
                                "Cellular" ->{ if(celullarEnabled){
                                    viewModel.downloadGeoJson(downloadMirror, context)
                                }else{
                                    Text("Cellular data usage is disabled, please enable it!",modifier = Modifier.padding(start=30.dp), fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(16.dp))
                                    Button( modifier = Modifier.align(Alignment.CenterHorizontally) ,onClick = {
                                        viewModel.resetState()
                                        navController.navigate("settings")
                                    }) {
                                        Text("Go to Settings")
                                    }
                                }}
                                "Wifi"->{
                                    viewModel.downloadGeoJson(downloadMirror, context)
                                }
                            }
                        }
                        is NetworkViewModel.DownloadState.Progressing -> {
                            Text("Downloading: ${state.percentage}%",modifier = Modifier.padding(start=30.dp),)
                            Spacer(Modifier.height(16.dp))
                            LinearProgressIndicator(progress = { state.percentage / 100f }, modifier = Modifier.padding(start=30.dp,end=30.dp).fillMaxWidth(), color = ProgressIndicatorDefaults.linearColor, trackColor = ProgressIndicatorDefaults.linearTrackColor, strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,)
                        }
                        is NetworkViewModel.DownloadState.Success -> {
                            Text("Download Success!",modifier = Modifier.align(Alignment.CenterHorizontally))
                            Image(modifier = Modifier.size(50.dp).align(Alignment.CenterHorizontally), imageVector = Icons.Filled.Check, contentDescription = "Download Success")
                            navController.navigate("map")
                        }
                        is NetworkViewModel.DownloadState.Error -> {
                            Text(state.message, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(16.dp))

                            Button(onClick = { viewModel.resetState() }) {
                                Text("Retry")
                            }
                        }
                        is NetworkViewModel.DownloadState.Starting -> {
                            Text("Iniciando descarga...")
                            CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                        }
                    }
                }
            }
        }
    }
}