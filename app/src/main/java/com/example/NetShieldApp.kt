package com.example

import android.app.Application
import com.example.data.local.NetShieldDatabase
import com.example.data.local.SecurePrefsStore
import com.example.data.remote.DnsFilterClient
import com.example.data.remote.LanNetworkScanner
import com.example.data.remote.ZteRouterClient
import com.example.data.repository.NetworkRepository
import com.example.notifications.QuotaNotifier

class NetShieldApp : Application() {
    lateinit var repository: NetworkRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = NetShieldDatabase.getInstance(this)
        val prefsStore = SecurePrefsStore(this)
        val lanScanner = LanNetworkScanner(this)
        val routerClient = ZteRouterClient()
        val dnsClient = DnsFilterClient()
        val notifier = QuotaNotifier(this)
        repository = NetworkRepository(
            dao = database.dao(),
            prefsStore = prefsStore,
            lanScanner = lanScanner,
            routerClient = routerClient,
            dnsClient = dnsClient,
            notifier = notifier,
        )
    }
}
