package com.dzianis.tzmarketbelcoopsoyuz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.ShopViewModel

sealed class BottomNavItem(val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val title: String) {
    object Products : BottomNavItem("products", Icons.Default.List, "Товары")
    object Cart : BottomNavItem("cart", Icons.Default.ShoppingCart, "Корзина")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Профиль")
}

@Composable
fun HomeScreen(viewModel: ShopViewModel, onLogout: () -> Unit) {
    val navController = rememberNavController()
    
    val items = listOf(
        BottomNavItem.Products,
        BottomNavItem.Cart,
        BottomNavItem.Profile
    )

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.White,
        bottomBar = {
            NavigationBar(
                containerColor = androidx.compose.ui.graphics.Color(0xFFD8E6FF),
                contentColor = MaterialTheme.colorScheme.primary,
                tonalElevation = 0.dp,
                modifier = Modifier.height(72.dp)
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title, modifier = Modifier.offset(y = 4.dp)) },
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = androidx.compose.ui.graphics.Color(0xFF9CA7BC),
                            unselectedTextColor = androidx.compose.ui.graphics.Color(0xFF9CA7BC),
                            indicatorColor = androidx.compose.ui.graphics.Color.Transparent
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = BottomNavItem.Products.route, modifier = Modifier.padding(innerPadding)) {
            composable(BottomNavItem.Products.route) {
                ProductsScreen(viewModel)
            }
            composable(BottomNavItem.Cart.route) {
                CartScreen(viewModel)
            }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(viewModel, onLogout)
            }
        }
    }
}