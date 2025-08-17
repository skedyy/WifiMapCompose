package com.skedtz.wifimap.ui

import android.content.Context
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.mapbox.maps.MapboxDelicateApi
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.MapViewportState
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.BooleanValue
import com.mapbox.maps.extension.compose.style.ColorValue
import com.mapbox.maps.extension.compose.style.DoubleValue
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.extension.compose.style.layers.generated.CircleLayer
import com.mapbox.maps.extension.compose.style.rememberStyleState
import com.mapbox.maps.extension.compose.style.sources.GeoJSONData
import com.mapbox.maps.extension.compose.style.sources.generated.rememberGeoJsonSourceState
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.viewport.data.FollowPuckViewportStateOptions
import com.skedtz.wifimap.R
import java.io.File

data class FabMenuItem(
    val icon: Painter,
    val label: String,
    val onClick: () -> Unit
)

class Mapbox {
    @OptIn(ExperimentalMaterial3ExpressiveApi::class, MapboxDelicateApi::class)
    @Composable
    fun MapboxInit(navController: NavController, padding: PaddingValues,context: Context){
        val mapViewportState = rememberMapViewportState{}
        val filesDir = context.filesDir
        val geoJsonFolder = File(filesDir, "geojson")
        geoJsonFolder.mkdir()
        val geoJsonFile = File(geoJsonFolder, "Networks.geojson")
        MapboxMap(
            Modifier.fillMaxSize().padding(bottom=padding.calculateBottomPadding()),
            mapViewportState = mapViewportState,
            scaleBar = {},
            style = {
                if(isSystemInDarkTheme())
                    MapStyle(style = "mapbox://styles/mapbox/dark-v11", styleState = rememberStyleState {
                        styleInteractionsState
                            .onLayerClicked(id = "Networks") { feature, context ->
                                val nwName = feature.properties.get("name")
                                val nwPass = feature.properties.get("pass")
                                val long = context.coordinateInfo.coordinate.longitude()
                                val lat = context.coordinateInfo.coordinate.latitude()
                                navController.navigate("details?name=$nwName&pass=$nwPass&lat=$lat&long=$long",NavOptions.Builder().setExitAnim(R.anim.to_left).setEnterAnim(R.anim.to_right).build())
                                true
                            }
                    })
                else
                    MapStyle(style="mapbox://styles/mapbox/light-v11",styleState = rememberStyleState {
                        styleInteractionsState
                            .onLayerClicked(id = "Networks") { feature, context ->
                                val nwName = feature.properties.get("name")
                                val nwPass = feature.properties.get("pass")
                                val long = context.coordinateInfo.coordinate.longitude()
                                val lat = context.coordinateInfo.coordinate.latitude()
                                navController.navigate("details?name=$nwName&pass=$nwPass&lat=$lat&long=$long",NavOptions.Builder().setExitAnim(R.anim.to_left).setEnterAnim(R.anim.to_right).build())
                                true
                            }
                    })
            }
        ){
            CircleLayer(
                sourceState = rememberGeoJsonSourceState {
                    data = GeoJSONData("file://${geoJsonFile.absolutePath}")
                    cluster = BooleanValue(false)
                },
                "Networks",

            ) {
                circleRadius = DoubleValue(7.0)
                circleColor = ColorValue(Color.Green)
                circleOpacity = DoubleValue(1.0)
                circleStrokeColor = ColorValue(Color.White)
                circleStrokeWidth = DoubleValue(3.0)
            }
            MapEffect(Unit) {mapView->
                mapView.location.updateSettings {
                    locationPuck = createDefault2DPuck(withBearing = false)
                    enabled = true
                    puckBearingEnabled = false
                }
                mapViewportState.transitionToFollowPuckState(FollowPuckViewportStateOptions.Builder().pitch(0.0).build())
            }
        }
        FabMenu(padding,mapViewportState,navController)
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun FabMenu(padding: PaddingValues,mapViewportState: MapViewportState,navController: NavController){
        val listState = rememberLazyListState()
        val fabVisible by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

        Box(modifier = Modifier.fillMaxSize().padding(bottom=padding.calculateBottomPadding()),Alignment.BottomEnd) {
            val items = listOf(
                    FabMenuItem(rememberVectorPainter(Icons.Default.Add),"Add Network"){
                        navController.navigate("addNetwork",NavOptions.Builder().setExitAnim(R.anim.to_left).setEnterAnim(R.anim.to_right).build())
                    },
                    FabMenuItem(rememberVectorPainter(Icons.Default.Refresh),"Refresh Map"){
                        navController.navigate("geoJsonDownload",NavOptions.Builder().setExitAnim(R.anim.to_left).setEnterAnim(R.anim.to_right).build())
                    },
                    FabMenuItem(painterResource(R.drawable.my_location),"Center Map"){
                        mapViewportState.transitionToFollowPuckState(FollowPuckViewportStateOptions.Builder().pitch(0.0).build())
                    }
                )

            var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }

            BackHandler(fabMenuExpanded) { fabMenuExpanded = false }

            FloatingActionButtonMenu(
                modifier = Modifier.align(Alignment.BottomEnd),
                expanded = fabMenuExpanded,
                button = {
                    ToggleFloatingActionButton(
                        modifier =
                            Modifier.semantics {
                                traversalIndex = -1f
                                stateDescription = if (fabMenuExpanded) "Expanded" else "Collapsed"
                                contentDescription = "Toggle menu"
                            }
                                .animateFloatingActionButton(
                                    visible = fabVisible || fabMenuExpanded,
                                    alignment = Alignment.BottomEnd,
                                ),
                        checked = fabMenuExpanded,
                        onCheckedChange = { fabMenuExpanded = !fabMenuExpanded },
                    ) {
                        val imageVector by remember {
                            derivedStateOf {
                                if (checkedProgress > 0.5f) Icons.Filled.Close else Icons.Filled.Add
                            }
                        }
                        Icon(
                            painter = rememberVectorPainter(imageVector),
                            contentDescription = null,
                            modifier = Modifier.animateIcon({ checkedProgress }),
                        )
                    }
                },
            ) {
                items.forEachIndexed { i, item ->
                    FloatingActionButtonMenuItem(
                        modifier =
                            Modifier.semantics {
                                isTraversalGroup = true
                                // Add a custom a11y action to allow closing the menu when focusing
                                // the last menu item, since the close button comes before the first
                                // menu item in the traversal order.
                                if (i == items.size - 1) {
                                    customActions =
                                        listOf(
                                            CustomAccessibilityAction(
                                                label = "Close menu",
                                                action = {
                                                    fabMenuExpanded = false
                                                    true
                                                },
                                            )
                                        )
                                }
                            },
                        onClick = {
                                    item.onClick()
                                    fabMenuExpanded = false
                                  },
                        icon = { Icon(item.icon, contentDescription = null) },
                        text = { Text(text = item.label) },
                    )
                }}}

    }
}