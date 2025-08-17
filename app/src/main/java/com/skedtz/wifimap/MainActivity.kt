package com.skedtz.wifimap

import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavOptions
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.skedtz.wifimap.ui.AddNetwork
import com.skedtz.wifimap.ui.AppUpdateDownload
import com.skedtz.wifimap.ui.GeoJsonDownload
import com.skedtz.wifimap.ui.Mapbox
import com.skedtz.wifimap.ui.NetworkDetails
import com.skedtz.wifimap.ui.SettingsUI
import com.skedtz.wifimap.ui.theme.WifiMapTheme
import kotlin.system.exitProcess

class MainActivity : ComponentActivity() {
    lateinit var settingsViewModel: SettingsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_WifiMap)
        enableEdgeToEdge()
        PermissionsHandler().requestLocationPermission(this,this)
        val lifecycleOwner = this
        settingsViewModel = ViewModelProvider(this)[SettingsViewModel::class.java]
        setContent {
            WifiMapTheme {
                Init(baseContext,this,lifecycleOwner,settingsViewModel)
            }
        }
    }
}
@Composable
fun Init(context: Context,activity: Activity,lifeCycle: LifecycleOwner, settingsViewModel: SettingsViewModel){
    val navController = rememberNavController()
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Map","Settings","Close")
    val selectedIcons = listOf(Icons.Filled.Home,Icons.Filled.Settings,Icons.Filled.Close)
    val unselectedIcons = listOf(Icons.Default.Home,Icons.Default.Settings,Icons.Default.Close)
    Scaffold(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        bottomBar = { NavigationBar{
            items.forEachIndexed { index, item ->
                NavigationBarItem(
                    icon = {
                        Icon(
                            if (selectedItem == index) selectedIcons[index] else unselectedIcons[index],
                            item
                        )
                    },
                    label = {Text(item)},
                    selected = selectedItem == index,
                    onClick = {selectedItem = index }
                )
            }
        } },
        content = { padding ->
            NavHost(navController = navController, startDestination = "map") {
                composable("map") { Mapbox().MapboxInit(navController,padding,context) }
                composable(
                    "details?name={name}&pass={pass}&lat={lat}&long={long}",
                    arguments = listOf(
                        navArgument("name") {
                            type = NavType.StringType
                            nullable = false
                        },
                        navArgument("pass") {
                            type = NavType.StringType
                            nullable = false
                        },
                        navArgument("lat"){
                            type = NavType.FloatType
                            nullable = false
                        },
                        navArgument("long") {
                            type = NavType.FloatType
                            nullable = false
                        }
                    )
                ) { backStackEntry ->
                    val name = backStackEntry.arguments?.getString("name").toString()
                    val pass = backStackEntry.arguments?.getString("pass").toString()
                    val lat = backStackEntry.arguments?.getFloat("lat")
                    val long = backStackEntry.arguments?.getFloat("long")
                    NetworkDetails().NetworkDetailsInit(navController,name,pass,lat,long,padding,context,activity)
                }
                composable("geoJsonDownload"){ GeoJsonDownload().DownloadGeoJsonInit(padding,context,navController,settingsViewModel)}
                composable("addNetwork"){ AddNetwork().AddNetworkInit(navController,padding,context)}
                composable(
                    "appUpdate?url={url}",
                    arguments = listOf(
                        navArgument("url") {
                            type = NavType.StringType
                            nullable = false
                        })
                ) { backStackEntry ->
                    val url = backStackEntry.arguments?.getString("url").toString()
                    AppUpdateDownload().DownloadUpdateInit(url,padding,context,navController)
                }
                composable("settings"){ SettingsUI().InitSettings(padding,context,navController,settingsViewModel)}
            }
            LaunchedEffect(navController) {
                navController.currentBackStackEntryFlow.collect { backStackEntry ->
                    selectedItem = when(backStackEntry.destination.route){
                        "map" -> 0
                        "settings" -> 1
                        else -> 0
                    }
                }
            }
            when(selectedItem){
                0-> navController.navigate("map", NavOptions.Builder().setLaunchSingleTop(true).setRestoreState(true).setExitAnim(R.anim.to_left)
                    .setEnterAnim(R.anim.to_right).build())
                1-> navController.navigate("settings", NavOptions.Builder().setLaunchSingleTop(true).setRestoreState(true).setExitAnim(R.anim.to_left)
                    .setEnterAnim(R.anim.to_right).build())
                2-> exitProcess(0)
            }
            settingsViewModel.initializeSettings(context)
            Initializer().InitAll(navController,context,lifeCycle,settingsViewModel)
        },
    )
}
