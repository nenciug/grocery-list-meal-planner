package com.gabriel.grocerymealplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.gabriel.grocerymealplanner.billing.BillingManager
import com.gabriel.grocerymealplanner.data.AppStore
import com.gabriel.grocerymealplanner.ui.App
import com.gabriel.grocerymealplanner.ui.AppTheme

class MainActivity : ComponentActivity() {

    private lateinit var store: AppStore
    private lateinit var billing: BillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = AppStore(applicationContext)
        billing = BillingManager(applicationContext)
        billing.start()

        setContent {
            val state by store.state.collectAsState()
            AppTheme(dark = state.settings.dark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    App(store = store, billing = billing)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::billing.isInitialized) billing.queryPurchases()
    }
}
