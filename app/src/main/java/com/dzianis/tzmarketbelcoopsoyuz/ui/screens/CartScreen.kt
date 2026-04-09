package com.dzianis.tzmarketbelcoopsoyuz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.animation.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dzianis.tzmarketbelcoopsoyuz.domain.model.CartItem
import com.dzianis.tzmarketbelcoopsoyuz.ui.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(viewModel: ShopViewModel) {
    val cartItems by viewModel.cartItems.collectAsState()
    val paymentResult by viewModel.paymentResult.collectAsState()

    LaunchedEffect(paymentResult) {
        if (paymentResult != null) {
            kotlinx.coroutines.delay(2500L)
            viewModel.clearPaymentResult()
        }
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
                Text("Корзина", fontWeight = FontWeight.Bold, fontSize = 32.sp, color = Color.White)
            }
        },
        containerColor = Color.White
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding).background(Color.White)) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                Spacer(modifier = Modifier.height(12.dp))

            if (cartItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Корзина пуста", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(cartItems) { item ->
                    CartItemRow(
                        item = item,
                        onIncrement = { 
                            val step = if (item.product.type == 0) 1 else 100
                            viewModel.updateCartQuantity(item.product, item.quantity + step)
                        },
                        onDecrement = { 
                            val step = if (item.product.type == 0) 1 else 100
                            val target = item.quantity - step
                            if (target > 0) {
                                viewModel.updateCartQuantity(item.product, target)
                            } else {
                                viewModel.removeFromCart(item.product)
                            }
                        },
                        onRemove = { viewModel.removeFromCart(item.product) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            val totalKopecks = cartItems.sumOf { it.totalKopecks }
            val rawTotalKopecks = cartItems.sumOf { 
                if (it.product.type == 0) (it.product.priceKopecks * it.quantity) 
                else (it.product.priceKopecks * it.quantity) / 1000 
            }
            val discountKopecks = rawTotalKopecks - totalKopecks
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Цена без скидки", color = Color.Gray, fontSize = 16.sp)
                    Text("${String.format("%.2f", rawTotalKopecks / 100f)} руб.", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFEEEEEE))
                
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text("Итого", color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("${String.format("%.2f", totalKopecks / 100f)} руб.", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                
                if (discountKopecks > 0) {
                    Text("Вы сэкономили ${String.format("%.2f", discountKopecks / 100f)} руб.", color = Color.Gray, fontSize = 14.sp)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { viewModel.payCartItems() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Оформить заказ", fontSize = 18.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        }

        AnimatedVisibility(
            visible = paymentResult != null,
            enter = slideInVertically(initialOffsetY = { -it }),
            exit = slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier.align(Alignment.TopCenter).zIndex(10f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
                    .padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = paymentResult ?: "",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
        }
    }
}

@Composable
fun CartItemRow(item: CartItem, onIncrement: () -> Unit, onDecrement: () -> Unit, onRemove: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(item.product.imageUrl)
                    .build(),
                contentDescription = item.product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp))
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    item.product.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove",
                    modifier = Modifier.size(20.dp).clickable { onRemove() },
                    tint = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            val unitStr = if (item.product.type == 0) "шт." else "г."
            Text("${item.quantity} $unitStr", color = Color.Gray, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val costStr = String.format("%.2f", item.totalKopecks / 100f)
                Text("$costStr руб.", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                Row(
                    modifier = Modifier
                        .background(Color(0xFFF5F5F5), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "-",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.clickable { onDecrement() }.padding(horizontal = 8.dp)
                    )
                    Text(
                        if (item.product.type == 0) "${item.quantity}" else "${item.quantity}g",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Text(
                        "+",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onIncrement() }.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}