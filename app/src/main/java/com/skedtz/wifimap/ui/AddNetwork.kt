package com.skedtz.wifimap.ui

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.DisposableMapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.CircleAnnotation
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.plugin.gestures.OnMapClickListener
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.viewport.data.FollowPuckViewportStateOptions
import com.skedtz.wifimap.NetworkViewModel
import com.skedtz.wifimap.R

class AddNetwork {
    @Composable
    fun AddNetworkInit(navController: NavController,padding: PaddingValues, context: Context){
        val NetworkViewModel: NetworkViewModel = viewModel()
        val scrollState = rememberScrollState()
        var mapPoint by remember { mutableStateOf<Point>(Point.fromLngLat(0.0,0.0))}
        val downloadState = NetworkViewModel.downloadState.collectAsState()
        var name = rememberTextFieldState()
        var progressVisibility by remember{ mutableStateOf(false) }
        var password by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }
        val mapViewportState = rememberMapViewportState{
            setCameraOptions {
                zoom(17.0)
                center(Point.fromLngLat(0.0,0.0))
            }
        }
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(bottom = padding.calculateBottomPadding(), top = padding.calculateTopPadding())
            .verticalScroll(scrollState)
        ){
            IconButton(modifier= Modifier.align(Alignment.Start),onClick = {
                navController.navigateUp()
            }, enabled = true,) {
                Icon(Icons.Default.Close,"Close")
            }
            ElevatedCard(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                modifier = Modifier
                    .size(width = 340.dp, height = 300.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                MapboxMap(
                    scaleBar = {},
                    style = {
                        if(isSystemInDarkTheme())
                            MapStyle(style = "mapbox://styles/mapbox/dark-v11") else MapStyle(style="mapbox://styles/mapbox/light-v11")
                    },
                    mapViewportState = mapViewportState
                    ,){
                    DisposableMapEffect(Unit) { mapView ->
                        mapView.location.updateSettings {
                            locationPuck = createDefault2DPuck(withBearing = false)
                            enabled = true
                            puckBearingEnabled = false
                        }
                        mapViewportState.transitionToFollowPuckState(FollowPuckViewportStateOptions.Builder().pitch(0.0).build())
                        val onMapClickListener = object : OnMapClickListener{
                            override fun onMapClick(point: Point): Boolean {
                                mapPoint = point
                                return true
                            }
                        }
                        mapView.gestures.addOnMapClickListener(onMapClickListener)
                        onDispose {
                            mapView.gestures.removeOnMapClickListener(onMapClickListener)
                        }
                    }
                    CircleAnnotation(point = mapPoint) {
                        circleRadius = 7.0
                        circleColor = Color.Green
                        circleOpacity = 1.0
                        circleStrokeColor = Color.White
                        circleStrokeWidth = 3.0
                    }
                }
            }
            ElevatedCard(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                ),
                modifier = Modifier
                    .size(width = 340.dp, height = 390.dp)
                    .padding(top = 20.dp,bottom = 50.dp)
                    .align(Alignment.CenterHorizontally)
            ) {

                Text("Add Network", fontWeight = FontWeight.SemiBold, fontSize = 25.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top=20.dp))
                TextField(
                    state = name,
                    label = { Text("Network Name") },
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top=20.dp)
                )
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top= 20.dp),
                    label = { Text("Network Password") },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val long = mapPoint.longitude()
                            val lat = mapPoint.latitude()
                            Log.d("AddNetwork data",name.text.toString()+password+long+lat)
                            if(name.text== ""||name.text.isEmpty()||long==0.0||lat==0.0){
                                Toast.makeText(context,"Please check the network details, something is wrong",Toast.LENGTH_LONG).show()
                            }else {
                                NetworkViewModel.addNetwork(name.text.toString(),password,long,lat)
                                progressVisibility = true
                                when(downloadState.value){
                                    is NetworkViewModel.DownloadState.Idle ->{
                                        Thread.sleep(2000)
                                        navController.navigate("geoJsonDownload",NavOptions.Builder().setExitAnim(R.anim.to_left).setEnterAnim(R.anim.to_right).build())
                                        progressVisibility = false
                                    }
                                    is NetworkViewModel.DownloadState.Progressing -> {}
                                    is NetworkViewModel.DownloadState.Success -> {}
                                    is NetworkViewModel.DownloadState.Error -> {}
                                    is NetworkViewModel.DownloadState.Starting -> {}
                                }

                            }
                        }
                    ),
                    trailingIcon = {
                        val icon = if (passwordVisible) {
                            R.drawable.visibility
                        } else {
                            R.drawable.visibility_off
                        }
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(painterResource(icon), contentDescription = if (passwordVisible) "Hide password" else "Show password")
                        }
                    },
                    singleLine = true
                )
                Row(Modifier.align(Alignment.CenterHorizontally)){
                    Button(
                        modifier = Modifier.padding(top=35.dp,start=0.dp),
                        onClick = {
                            val long = mapPoint.longitude()
                            if(long == 0.0 ){
                                Toast.makeText(context,"Please click on the map to set the network position!",Toast.LENGTH_LONG).show()
                            }
                            val lat = mapPoint.latitude()
                            if(lat == 0.0){
                                Toast.makeText(context,"Please click on the map to set the network position!",Toast.LENGTH_LONG).show()
                            }
                            Log.d("AddNetwork data",name.text.toString()+password+long+lat)
                            if(name.text== ""||name.text.isEmpty()||long==0.0||lat==0.0){
                                Toast.makeText(context,"Please check the network details, something is wrong",Toast.LENGTH_LONG).show()
                            }else {
                                NetworkViewModel.addNetwork(name.text.toString(),password,long,lat)
                                progressVisibility = true
                                when(downloadState.value){
                                    is NetworkViewModel.DownloadState.Idle ->{
                                        Thread.sleep(2000)
                                        navController.navigate("geoJsonDownload",NavOptions.Builder().setExitAnim(R.anim.to_left).setEnterAnim(R.anim.to_right).build())
                                        progressVisibility = false
                                    }
                                    is NetworkViewModel.DownloadState.Progressing -> {}
                                    is NetworkViewModel.DownloadState.Success -> {}
                                    is NetworkViewModel.DownloadState.Error -> {}
                                    is NetworkViewModel.DownloadState.Starting -> {}
                                }

                            }
                        },
                        enabled = true,
                        content = {Text("Submit")}
                    )
                    Button(
                        modifier = Modifier.padding(top=35.dp,start=33.dp),
                        onClick = { navController.navigateUp() },
                        enabled = true,
                        content = {Text("Close")}
                    )
                }
                if(progressVisibility){
                    LinearProgressIndicator(Modifier.fillMaxWidth().height(25.dp).padding(top=20.dp))
                }
            }
        }
    }
}