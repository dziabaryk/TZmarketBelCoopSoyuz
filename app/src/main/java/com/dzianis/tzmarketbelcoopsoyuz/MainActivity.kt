package com.dzianis.tzmarketbelcoopsoyuz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dzianis.tzmarketbelcoopsoyuz.data.local.AppDatabase
import com.dzianis.tzmarketbelcoopsoyuz.domain.repository.AuthRepository
import com.dzianis.tzmarketbelcoopsoyuz.domain.repository.PurchaseRepository
import com.dzianis.tzmarketbelcoopsoyuz.domain.repository.ShopRepository
import com.dzianis.tzmarketbelcoopsoyuz.ui.navigation.AppNavGraph
import com.dzianis.tzmarketbelcoopsoyuz.ui.theme.TZmarketBelCoopSoyuzTheme
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.AuthViewModel
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.ShopViewModel

class MainActivity : ComponentActivity() {

    private val authRepository by lazy { AuthRepository() }
    private val purchaseRepository by lazy { PurchaseRepository() }
    
    private val shopRepository by lazy { 
        val dao = AppDatabase.getDatabase(this).shopDao()
        ShopRepository(dao) 
    }

    private val authViewModel: AuthViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(authRepository) as T
            }
        }
    }

    private val shopViewModel: ShopViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ShopViewModel(shopRepository, purchaseRepository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#1E3A8A"))
        )
        setContent {
            TZmarketBelCoopSoyuzTheme {
                AppNavGraph(
                    authRepository = authRepository,
                    authViewModel = authViewModel,
                    shopViewModel = shopViewModel
                )
            }
        }
    }
}