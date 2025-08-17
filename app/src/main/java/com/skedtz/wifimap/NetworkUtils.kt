package com.skedtz.wifimap

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiNetworkSuggestion
import android.os.Bundle
import android.provider.Settings.ACTION_WIFI_ADD_NETWORKS
import android.provider.Settings.EXTRA_WIFI_NETWORK_LIST
import android.util.Log
import androidx.core.app.ActivityCompat.startActivityForResult

class NetworkUtils {
    fun addNetwork(name:String,pass:String,activity: Activity){
        if(pass==""){
            val networks = arrayListOf(WifiNetworkSuggestion.Builder()
                .setSsid(name)
                .build())
            Log.d("Network Suggestions", "pass=$pass&name=$name")
            val intent = Intent(ACTION_WIFI_ADD_NETWORKS)
            intent.putParcelableArrayListExtra(EXTRA_WIFI_NETWORK_LIST, networks)
            startActivityForResult(activity,intent,1000, Bundle.EMPTY)
        }else{
            val networks = arrayListOf(WifiNetworkSuggestion.Builder()
                .setSsid(name)
                .setWpa2Passphrase(pass)
                .build())
            Log.d("Network Suggestions", "pass=$pass&name=$name")
            val intent = Intent(ACTION_WIFI_ADD_NETWORKS)
            intent.putParcelableArrayListExtra(EXTRA_WIFI_NETWORK_LIST, networks)
            startActivityForResult(activity,intent,1000, Bundle.EMPTY)
        }
    }
    fun getNetworkCapabilities(context: Context): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val capabilities = cm.getNetworkCapabilities(network)
        if(capabilities!!.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)){
            return "Cellular"
        }
        if(capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)){
            return "Wifi"
        }
        return ""
    }
}