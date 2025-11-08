package com.example.midtermtest.ui

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.midtermtest.models.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

private val primaryOrange = androidx.compose.ui.graphics.Color(0xFFFB8C00)
private val screenBackground = androidx.compose.ui.graphics.Color(0xFFFCEEDD)
private val formBackground = androidx.compose.ui.graphics.Color(0xFFFDF7F2)
private val itemBoxColor = androidx.compose.ui.graphics.Color(0xFFFFFFFF)

@Composable
fun ShoppingScreen(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val products = remember { mutableStateListOf<Product>() }
    DisposableEffect(Unit) {
        val firestore = FirebaseFirestore.getInstance()
        val reg: ListenerRegistration = firestore.collection("products")
            .addSnapshotListener { snap, ex ->
                if (ex != null) {
                    // ignore / optionally log
                    return@addSnapshotListener
                }
                if (snap != null) {
                    products.clear()
                    for (doc in snap.documents) {
                        val p = doc.toObject(Product::class.java)?.let { prod ->
                            if (prod.id.isBlank()) prod.copy(id = doc.id) else prod
                        }
                        if (p != null) products.add(p)
                    }
                }
            }
        onDispose { reg.remove() }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = screenBackground
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Top bar with back
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = primaryOrange
                    )
                }
                Text(
                    text = "Mua sắm",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Danh sách sản phẩm",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(products, key = { it.id }) { p ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = itemBoxColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            // image: decode base64 if present
                            if (!p.imageBase64.isNullOrBlank()) {
                                val decoded = try { Base64.decode(p.imageBase64, Base64.DEFAULT) } catch (_: Exception) { null }
                                if (decoded != null) {
                                    val bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = p.name,
                                        modifier = Modifier.size(84.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    // placeholder box if decode fails
                                    Box(modifier = Modifier.size(84.dp))
                                }
                            } else {
                                Box(modifier = Modifier.size(84.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Loại: ${p.category}", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Giá: ${p.price}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(horizontalAlignment = Alignment.End) {
                                Button(
                                    onClick = {
                                        Toast.makeText(context, "Đã thêm '${p.name}' vào giỏ (demo)", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Text(text = "MUA", color = androidx.compose.ui.graphics.Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
