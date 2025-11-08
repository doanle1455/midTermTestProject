package com.example.midtermtest.ui

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.midtermtest.data.ProductRepository
import com.example.midtermtest.models.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

private const val TAG = "ManageScreen"

private val primaryOrange = androidx.compose.ui.graphics.Color(0xFFFB8C00)
private val screenBackground = androidx.compose.ui.graphics.Color(0xFFFCEEDD)
private val formBackground = androidx.compose.ui.graphics.Color(0xFFFDF7F2)
private val itemBoxColor = androidx.compose.ui.graphics.Color(0xFFFDF7F2)

@Composable
fun ManageScreen(navController: NavHostController) {
    val repo = remember { ProductRepository() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBase64 by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<Product?>(null) }

    val products = remember { mutableStateListOf<Product>() }

    DisposableEffect(Unit) {
        val firestore = FirebaseFirestore.getInstance()
        val reg: ListenerRegistration = firestore.collection("products")
            .addSnapshotListener { snap, ex ->
                if (ex != null) {
                    Log.e(TAG, "snapshot error", ex)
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

    val picker = rememberLauncherForActivityResult(contract = GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            scope.launch {
                try {
                    val input = context.contentResolver.openInputStream(uri)
                    val bytes = input?.readBytes()
                    input?.close()
                    selectedBase64 = if (bytes != null) Base64.encodeToString(bytes, Base64.DEFAULT) else null
                } catch (e: Exception) {
                    selectedBase64 = null
                    Log.e(TAG, "base64 encode failed", e)
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = screenBackground
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigate("home_admin") }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay về admin",
                        tint = primaryOrange
                    )
                }
                Text(
                    text = "Quản lý sản phẩm",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = formBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Tên sản phẩm") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = formBackground,
                            unfocusedContainerColor = formBackground,
                            focusedIndicatorColor = primaryOrange,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color(0xFFD9D0CC)
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Giá (vnđ)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = formBackground,
                            unfocusedContainerColor = formBackground,
                            focusedIndicatorColor = primaryOrange,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color(0xFFD9D0CC)
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Loại sản phẩm") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = formBackground,
                            unfocusedContainerColor = formBackground,
                            focusedIndicatorColor = primaryOrange,
                            unfocusedIndicatorColor = androidx.compose.ui.graphics.Color(0xFFD9D0CC)
                        )
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { picker.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text("Chọn ảnh", color = androidx.compose.ui.graphics.Color.White)
                        }

                        Spacer(Modifier.width(12.dp))

                        val b64 = selectedBase64
                        if (b64 != null) {
                            val decoded = try { Base64.decode(b64, Base64.DEFAULT) } catch (_: Exception) { null }
                            if (decoded != null) {
                                val bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                                Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.size(64.dp), contentScale = ContentScale.Crop)
                            } else Box(Modifier.size(64.dp))
                        } else if (editing?.imageBase64?.isNotBlank() == true) {
                            val decoded = try { Base64.decode(editing!!.imageBase64, Base64.DEFAULT) } catch (_: Exception) { null }
                            if (decoded != null) {
                                val bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                                Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.size(64.dp), contentScale = ContentScale.Crop)
                            } else Box(Modifier.size(64.dp))
                        } else {
                            Box(Modifier.size(64.dp))
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row {
                        Button(
                            onClick = {
                                val price = priceText.toLongOrNull() ?: 0L
                                if (name.isBlank() || category.isBlank()) {
                                    Toast.makeText(context, "Điền tên và loại sản phẩm", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                scope.launch {
                                    try {
                                        if (editing != null) {
                                            var prod = editing!!.copy(name = name.trim(), price = price, category = category.trim())
                                            if (selectedBase64 != null) prod = prod.copy(imageBase64 = selectedBase64!!)
                                            val res = repo.updateProduct(prod)
                                            if (res.isSuccess) {
                                                Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Cập nhật thất bại: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                            }
                                        } else {
                                            val id = FirebaseFirestore.getInstance().collection("products").document().id
                                            val prod = Product(id = id, name = name.trim(), price = price, category = category.trim(), imageBase64 = selectedBase64 ?: "")
                                            val res = repo.addProduct(prod)
                                            if (res.isSuccess) {
                                                Toast.makeText(context, "Thêm sản phẩm thành công", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Thêm thất bại: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                        name = ""; priceText = ""; category = ""; selectedUri = null; selectedBase64 = null; editing = null
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryOrange),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text(if (editing != null) "Cập nhật" else "Thêm sản phẩm", color = androidx.compose.ui.graphics.Color.White)
                        }

                        Spacer(Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { name = ""; priceText = ""; category = ""; selectedUri = null; selectedBase64 = null; editing = null },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryOrange)
                        ) {
                            Text("Huỷ")
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("DANH SÁCH SẢN PHẨM:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(products) { p ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = itemBoxColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (p.imageBase64.isNotBlank()) {
                                val decoded = try { Base64.decode(p.imageBase64, Base64.DEFAULT) } catch (_: Exception) { null }
                                if (decoded != null) {
                                    val bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                                    Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.size(72.dp), contentScale = ContentScale.Crop)
                                } else Box(Modifier.size(72.dp))
                            } else {
                                Box(Modifier.size(72.dp))
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text("Tên sp: ${p.name}", style = MaterialTheme.typography.bodyMedium)
                                Text("Giá sp: ${p.price}", style = MaterialTheme.typography.bodyMedium)
                                Text("Loại sp: ${p.category}", style = MaterialTheme.typography.bodyMedium)
                            }

                            Column {
                                IconButton(onClick = {
                                    editing = p
                                    name = p.name
                                    priceText = p.price.toString()
                                    category = p.category
                                    selectedBase64 = null
                                    selectedUri = null
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Sửa", tint = primaryOrange)
                                }

                                IconButton(onClick = {
                                    scope.launch {
                                        try {
                                            val res = repo.deleteProduct(p.id)
                                            if (res.isSuccess) {
                                                Toast.makeText(context, "Xoá thành công", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Xoá thất bại: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                            }
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Lỗi khi xóa: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
