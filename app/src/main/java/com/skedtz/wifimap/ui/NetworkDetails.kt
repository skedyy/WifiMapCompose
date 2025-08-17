package com.skedtz.wifimap.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.CircleAnnotation
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.plugin.gestures.gestures
import com.skedtz.wifimap.NetworkUtils
import com.skedtz.wifimap.QRProvider
import com.skedtz.wifimap.R

class NetworkDetails {
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun NetworkDetailsInit(navController: NavController, name:String, pass:String, lat:Float?, long: Float?, padding: PaddingValues, context: Context, activity: Activity){
        val clipboard: ClipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val nameClipData = ClipData.newPlainText("Network Name",name)
        val passClipData = ClipData.newPlainText("Network Pass",pass)
        var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
        val scrollState = rememberScrollState()
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding(),top=padding.calculateTopPadding()).verticalScroll(scrollState)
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
                    .size(width = 340.dp, height = 200.dp).align(Alignment.CenterHorizontally)
            ) {
                MapboxMap(
                    scaleBar = {},
                    style = {
                        if(isSystemInDarkTheme())
                            MapStyle(style = "mapbox://styles/mapbox/dark-v11") else MapStyle(style="mapbox://styles/mapbox/light-v11")
                    },
                    mapViewportState = rememberMapViewportState {
                        setCameraOptions {
                            zoom(17.0)
                            center(Point.fromLngLat(long!!.toDouble(),lat!!.toDouble()))
                        }
                    }
                    ,){
                    MapEffect(Unit) { mapView ->
                        mapView.gestures.apply{
                            scrollEnabled = false
                            rotateEnabled = false
                            pinchScrollEnabled = false
                            pinchToZoomEnabled = false
                            pitchEnabled = false
                        }
                    }
                    CircleAnnotation(point = Point.fromLngLat(long!!.toDouble(),lat!!.toDouble())) {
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
                    .size(width = 340.dp, height = 430.dp).padding(top = 20.dp, bottom = 50.dp).align(Alignment.CenterHorizontally)
            ) {
                Text("Network Details", fontWeight = FontWeight.SemiBold, fontSize = 25.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top=20.dp))
                TextField(
                    modifier = Modifier.padding(top = 40.dp,start=30.dp),
                    value = name,
                    onValueChange = {},
                    label = {Text("Network name")},
                    readOnly = true,
                    trailingIcon = {IconButton({clipboard.setPrimaryClip(nameClipData)}){Icon(painterResource(R.drawable.content_copy),"Copy Network Name")} }
                )
                TextField(
                    modifier = Modifier.padding(top = 40.dp,start=30.dp),
                    value = pass,
                    onValueChange = {},
                    label = {Text("Network pass")},
                    readOnly = true,
                    trailingIcon = {IconButton({clipboard.setPrimaryClip(passClipData)}){Icon(painterResource(R.drawable.content_copy),"Copy Network Name")} },
                    visualTransformation = PasswordVisualTransformation()
                )
                Row{
                    Button(
                        modifier = Modifier.padding(top=35.dp,start=25.dp),
                        onClick = {NetworkUtils().addNetwork(name,pass,activity)},
                        enabled = true,
                        content = {Text("Connect!")}
                    )
                    Button(
                        modifier = Modifier.padding(top=35.dp,start=33.dp),
                        onClick = { qrBitmap = QRProvider().requestQRCode(name,pass) },
                        enabled = true,
                        content = {Text("Show QR Code")}
                    )
                }
            }
            qrBitmap?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Código QR de la red Wi-Fi",
                    modifier = Modifier
                        .size(250.dp)
                        .padding(top=30.dp,bottom=padding.calculateBottomPadding())
                        .align(Alignment.CenterHorizontally)
                        .aspectRatio(1f) // Asegura que sea cuadrado
                )
            }
        }
    }
}