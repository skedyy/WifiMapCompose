package com.skedtz.wifimap.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.skedtz.wifimap.R
import com.skedtz.wifimap.SettingsViewModel

class SettingsUI {
    @Composable
    fun InitSettings(padding: PaddingValues,context: Context,navController: NavController,settingsViewModel: SettingsViewModel) {
        val scrollState = rememberScrollState()
        val serializedSettings = settingsViewModel.getSettings()

        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding(),top=padding.calculateTopPadding()).verticalScroll(scrollState))
        {
            IconButton(modifier= Modifier.align(Alignment.Start),onClick = {
                navController.navigateUp()
            }, enabled = true,) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft,"Close")
            }
            Text("Settings", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, fontSize = 30.sp,modifier = Modifier.fillMaxWidth().padding(bottom=10.dp))
            Card(modifier = Modifier.height(100.dp).fillMaxWidth().padding(start = 5.dp,end=5.dp)) {
                var checked by remember { mutableStateOf(serializedSettings.downloads!!.cellularData) }
                Row{
                    Icon(painter = painterResource(R.drawable.cell_tower),"Mobile Data Usage", modifier = Modifier.width(50.dp).fillMaxHeight().padding(start= 10.dp,end=10.dp))
                    VerticalDivider(thickness = 2.dp,color = MaterialTheme.colorScheme.outline)
                    Text("Use cellular data to download app data.", textAlign = TextAlign.Center, modifier = Modifier.padding(top= 25.dp,start=5.dp,end=5.dp).width(250.dp))
                    Switch(
                        checked,
                        { value->
                            checked = value
                            val newSettings = serializedSettings
                            newSettings.downloads!!.cellularData = value
                            settingsViewModel.saveSettings(newSettings,context)

                        }, modifier = Modifier.fillMaxHeight()
                    )
                }
            }
            Card(modifier = Modifier.height(120.dp).fillMaxWidth().padding(start = 5.dp,end=5.dp,top=20.dp)) {
                Row{
                    var checked by remember { mutableStateOf(false) }
                    if(serializedSettings.downloads!!.mirrorSelected == 1){
                        checked = true
                    }
                    Icon(painter = painterResource(R.drawable.cloud),"Alternate Download Mirrors", modifier = Modifier.width(50.dp).fillMaxHeight().padding(start= 10.dp,end=10.dp))
                    VerticalDivider(thickness = 2.dp,color = MaterialTheme.colorScheme.outline)
                    Text("Use alternate mirrors to download app data.", textAlign = TextAlign.Center, modifier = Modifier.padding(top= 25.dp,start=5.dp,end=5.dp).width(250.dp))
                    Switch(
                        checked,
                        { value->
                            checked = value
                            if(value){
                                val newSettings = serializedSettings
                                newSettings.downloads.mirrorSelected = 1
                                settingsViewModel.saveSettings(newSettings,context)
                            }else{
                                val newSettings = serializedSettings
                                newSettings.downloads.mirrorSelected = 0
                                settingsViewModel.saveSettings(newSettings,context)
                            }
                        }, modifier = Modifier.fillMaxHeight()
                    )
                }
            }
        }
    }
}