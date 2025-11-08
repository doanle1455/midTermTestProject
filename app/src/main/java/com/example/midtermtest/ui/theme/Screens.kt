package com.example.midtermtest.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.midtermtest.R
import com.example.midtermtest.data.AuthRepository
import com.example.midtermtest.data.UserRepository
import com.example.midtermtest.models.UserModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue


private val primaryOrange = Color(0xFFFB8C00)
private val softBackground = Color(0xFFFDF7F2)
private val backgroundColor = Color(0xFFFCEEDD)

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val authRepo = remember { AuthRepository() }
    val userRepo = remember { UserRepository() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_fpt),
            contentDescription = "Hình nền",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
        )

        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .zIndex(1f)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Chào mừng trở lại",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = softBackground
                )
                Text(
                    text = "FPT SHOP",
                    style = MaterialTheme.typography.titleLarge,
                    color = primaryOrange,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .background(softBackground, shape = RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = softBackground,
                        unfocusedContainerColor = softBackground,
                        focusedIndicatorColor = primaryOrange,
                        unfocusedIndicatorColor = Color(0xFFD9D0CC)
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = softBackground,
                        unfocusedContainerColor = softBackground,
                        focusedIndicatorColor = primaryOrange,
                        unfocusedIndicatorColor = Color(0xFFD9D0CC)
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        CoroutineScope(Dispatchers.Main).launch {
                            val res = authRepo.signIn(email.trim(), password)
                            if (res.isSuccess) {
                                val firebaseUser = res.getOrNull()
                                val profile = firebaseUser?.uid?.let { userRepo.getUserProfile(it) }
                                if (profile != null && profile.role == "admin") {
                                    navController.navigate("home_admin") { popUpTo("login") { inclusive = true } }
                                } else {
                                    navController.navigate("home_user") { popUpTo("login") { inclusive = true } }
                                }
                            } else {
                                Toast.makeText(context, "Đăng nhập thất bại: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp)
                        .shadow(8.dp, RoundedCornerShape(32.dp)),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryOrange)
                ) {
                    Text(text = "ĐĂNG NHẬP", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text(text = "Bạn mới đến đây?")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Đăng ký",
                        modifier = Modifier.clickable { navController.navigate("signup") },
                        color = primaryOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Hoặc đăng nhập bằng", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        SocialCircleButton(iconRes = R.drawable.ic_google, onClick = { })
                        Spacer(modifier = Modifier.width(12.dp))
                        SocialCircleButton(iconRes = R.drawable.ic_facebook, onClick = { })
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun SignUpScreen(navController: NavController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf(TextFieldValue("")) }
    var asAdmin by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    val authRepo = remember { AuthRepository() }
    val userRepo = remember { UserRepository() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_fpt),
            contentDescription = "Hình nền",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp))
        )

        IconButton(
            onClick = { navController.navigateUp() },
            modifier = Modifier
                .padding(12.dp)
                .size(40.dp)
                .zIndex(2f)
        ) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
        }

        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .zIndex(1f)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "ĐĂNG KÝ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = softBackground)

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .background(softBackground, shape = RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { newValue -> name = newValue },
                    label = { Text("Họ và tên") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = softBackground,
                        unfocusedContainerColor = softBackground,
                        focusedIndicatorColor = primaryOrange
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )


                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = softBackground,
                        unfocusedContainerColor = softBackground,
                        focusedIndicatorColor = primaryOrange
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = if (passwordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu")
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = softBackground,
                        unfocusedContainerColor = softBackground,
                        focusedIndicatorColor = primaryOrange
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        CoroutineScope(Dispatchers.Main).launch {
                            val res = authRepo.signUp(email.trim(), password)
                            if (res.isSuccess) {
                                val fbUser = res.getOrNull()
                                if (fbUser != null) {
                                    val role = if (asAdmin) "admin" else "user"
                                    val profile = UserModel(uid = fbUser.uid, email = fbUser.email ?: "", name = name.text, role = role)
                                    userRepo.createUserProfile(profile)
                                    if (role == "admin") navController.navigate("home_admin") { popUpTo("signup") { inclusive = true } }
                                    else navController.navigate("login") { popUpTo("signup") { inclusive = true } }
                                }
                            } else {
                                Toast.makeText(context, "Đăng ký thất bại: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(32.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryOrange)
                ) {
                    Text("ĐĂNG KÝ", color = Color.White, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text(text = "Đã có tài khoản?")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Đăng nhập",
                        modifier = Modifier.clickable { navController.navigate("login") },
                        color = primaryOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SocialCircleButton(iconRes: Int, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .clickable { onClick() }
            .shadow(6.dp, CircleShape),
        shape = CircleShape,
        tonalElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Image(painter = painterResource(id = iconRes), contentDescription = "Biểu tượng", modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun HomeBaseScreen(navController: NavController, isAdmin: Boolean) {
    val authRepo = remember { AuthRepository() }
    val primaryOrange = Color(0xFFFB8C00)
    val softBackground = Color(0xFFFDF7F2)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_fpt),
            contentDescription = "Hình nền",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "FPT SHOP",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = primaryOrange
            )

            Spacer(modifier = Modifier.height(12.dp))

            val subtitle = if (isAdmin) "Chào mừng trở lại" else "Giao hàng tận nơi"
            Text(
                text = subtitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = softBackground
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (isAdmin) {
                Button(
                    onClick = { navController.navigate("manage") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(40.dp)),
                    shape = RoundedCornerShape(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryOrange,
                        contentColor = Color.White
                    )
                ) {
                    Text("QUẢN LÝ", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { navController.navigate("shopping") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(40.dp)),
                    shape = RoundedCornerShape(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryOrange,
                        contentColor = Color.White
                    )
                ) {
                    Text("MUA SẮM", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    authRepo.signOut()
                    navController.navigate("login") { popUpTo("home_user") { inclusive = true } }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, RoundedCornerShape(40.dp)),
                shape = RoundedCornerShape(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryOrange,
                    contentColor = Color.White
                )
            ) {
                Text("ĐĂNG XUẤT", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}


