package com.dzianis.tzmarketbelcoopsoyuz.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.OrderHistory
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.ShopViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: ShopViewModel, onLogout: () -> Unit) {
    val userProfile by viewModel.userProfile.collectAsState()
    val orderHistory by viewModel.orderHistory.collectAsState()
    var showHistory by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadUserProfile()
        viewModel.loadOrderHistory()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.TopCenter
            ) {
                Text("Профиль", fontWeight = FontWeight.Bold, fontSize = 32.sp, color = Color.White)
            }
        },
        containerColor = Color(0xFFF9FAFB)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF9FAFB))
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Аватар", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (userProfile != null) {
                            val name = buildString {
                                append(userProfile?.surname ?: "")
                                append(" ")
                                append(userProfile?.name ?: "")
                                if (!userProfile?.patronymic.isNullOrBlank()) {
                                    append(" ")
                                    append(userProfile?.patronymic)
                                }
                            }
                            Text(name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        } else {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Выйти из аккаунта", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Text("Аккаунт", fontSize = 16.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth().padding(start = 8.dp, bottom = 8.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.Default.List,
                        text = "История заказов",
                        trailingIcon = if(showHistory) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                        onClick = { showHistory = !showHistory }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        if (showHistory) {
            if (orderHistory.isEmpty()) {
                item {
                    Text("Нет покупок.", modifier = Modifier.padding(16.dp))
                }
            } else {
                items(orderHistory) { order ->
                    OrderHistoryItem(order)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        }
    }
}


@Composable
fun ProfileMenuItem(icon: ImageVector, text: String, onClick: () -> Unit, trailingIcon: ImageVector = Icons.Default.KeyboardArrowRight, tint: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = text, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, fontSize = 16.sp, color = tint, modifier = Modifier.weight(1f))
        Icon(trailingIcon, contentDescription = "Open", tint = Color.LightGray)
    }
}

@Composable
fun OrderHistoryItem(order: OrderHistory) {
    var expanded by remember { mutableStateOf(false) }

    val dateString = remember(order.timestamp) {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(order.timestamp))
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(dateString, fontWeight = FontWeight.Bold)
                val totalStr = String.format("%.2f", order.totalCost / 100f)
                Text(
                    "$totalStr руб.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    order.items.forEach { item ->
                        val qLabel =
                            if (item.type == 0) "${item.quantity} шт." else "${item.quantity} г."
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "- ${item.name} x $qLabel",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "Штрихкод: ${item.barcode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val costStr = String.format("%.2f", item.totalCostKopecks / 100f)
                            Text("$costStr руб.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}