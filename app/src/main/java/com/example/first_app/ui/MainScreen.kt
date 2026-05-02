package com.example.first_app.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.first_app.AppIcons
import com.example.first_app.FileUtils
import com.example.first_app.crypto.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBinUri   by remember { mutableStateOf<Uri?>(null) }
    var password1        by remember { mutableStateOf("") }
    var password2        by remember { mutableStateOf("") }
    var pw1Visible       by remember { mutableStateOf(false) }
    var pw2Visible       by remember { mutableStateOf(false) }
    var statusMessage    by remember { mutableStateOf("") }
    var statusIsError    by remember { mutableStateOf(false) }
    var isLoading        by remember { mutableStateOf(false) }
    var decryptedUri     by remember { mutableStateOf<Uri?>(null) }

    // Dynamic Background Animation
    val infiniteTransition = rememberInfiniteTransition(label = "bgTransition")
    val colorShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "colorShift"
    )

    val bgColor1 = Color(0xFF0D0D1A)
    val bgColor2 = Color(0xFF1A1A2E)
    val animatedBgColor by animateColorAsState(
        targetValue = if (colorShift > 0.5f) Color(0xFF16213E) else Color(0xFF0F3460),
        animationSpec = tween(3000),
        label = "bgColor"
    )

    // Validation
    val pw1Error = remember(password1) { validatePassword(password1) }
    val pw2Error = remember(password2) { validatePassword(password2) }
    val isFormValid = pw1Error == null && pw2Error == null && password1.isNotEmpty() && password2.isNotEmpty()

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            decryptedUri = null
            statusMessage = "Image selected successfully."
            statusIsError = false
        }
    }

    val binPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            selectedBinUri = it
            statusMessage = ".bin file loaded. Enter passwords to unlock."
            statusIsError = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgColor1, animatedBgColor, Color.Black)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding() // Ensures layout moves up when keyboard opens
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Icon(
                imageVector = AppIcons.Lock,
                contentDescription = null,
                tint = Color(0xFF7C4DFF),
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "NyxellImageSecure",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "World's most secure image encryption method",
                fontSize = 12.sp,
                color = Color(0xFF9E9E9E),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            // Glassmorphism Card for Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                val preview = decryptedUri ?: selectedImageUri
                if (preview != null) {
                    Image(
                        painter = rememberAsyncImagePainter(preview),
                        contentDescription = "Preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit // Shows FULL image
                    )
                } else {
                    Text("Secure Image Preview", color = Color(0xFF616161), fontSize = 14.sp)
                }
            }

            // Password Fields
            NyxelPasswordField(
                value = password1,
                onValueChange = { password1 = it },
                label = "Password 1",
                isVisible = pw1Visible,
                onVisibilityToggle = { pw1Visible = !pw1Visible },
                error = if (password1.isNotEmpty()) pw1Error else null
            )
            NyxelPasswordField(
                value = password2,
                onValueChange = { password2 = it },
                label = "Password 2",
                isVisible = pw2Visible,
                onVisibilityToggle = { pw2Visible = !pw2Visible },
                error = if (password2.isNotEmpty()) pw2Error else null
            )

            // File Selection Section
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NyxelButton(
                    text = "Select Image",
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFF3D3D6B),
                    onClick = { imagePicker.launch("image/*") }
                )
                NyxelButton(
                    text = "Select .bin File",
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFF3D3D6B),
                    onClick = { binPicker.launch(arrayOf("*/*")) }
                )
            }

            NyxelButton(
                text = "Encrypt & Save",
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color(0xFF7C4DFF),
                enabled = isFormValid && selectedImageUri != null && !isLoading,
                onClick = {
                    scope.launch {
                        isLoading = true
                        statusMessage = "Securing your image..."
                        try {
                            withContext(Dispatchers.IO) {
                                val bytes = FileUtils.readBytesFromUri(context, selectedImageUri!!)
                                val enc = CryptoManager.encrypt(bytes, password1, password2)
                                FileUtils.saveEncryptedFile(context, enc)
                            }
                            statusMessage = "✅ Successfully Encrypted!\nSaved to: Documents/NyxelImageSecure/"
                            statusIsError = false
                            password1 = ""; password2 = ""
                        } catch (e: Exception) {
                            statusMessage = "Encryption failed: ${e.message}"
                            statusIsError = true
                        } finally { isLoading = false }
                    }
                }
            )

            NyxelButton(
                text = "Decrypt Image",
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color(0xFF00BFA5),
                enabled = isFormValid && selectedBinUri != null && !isLoading,
                onClick = {
                    scope.launch {
                        isLoading = true
                        statusMessage = "Unlocking vault..."
                        try {
                            val saved = withContext(Dispatchers.IO) {
                                val enc = FileUtils.readBytesFromUri(context, selectedBinUri!!)
                                val dec = CryptoManager.decrypt(enc, password1, password2)
                                FileUtils.saveDecryptedImage(context, dec)
                            }
                            decryptedUri = saved
                            statusMessage = "✅ Decrypted Successfully!\nPhoto saved to: Pictures/NyxelImageSecure/"
                            statusIsError = false
                            password1 = ""; password2 = ""
                        } catch (e: Exception) {
                            statusMessage = "❌ Invalid Password or Corrupted File.\nPlease enter correct password."
                            statusIsError = true
                        } finally { isLoading = false }
                    }
                }
            )

            AnimatedVisibility(visible = isLoading) {
                CircularProgressIndicator(color = Color(0xFF7C4DFF), modifier = Modifier.size(32.dp))
            }

            AnimatedVisibility(visible = statusMessage.isNotEmpty()) {
                Text(
                    text = statusMessage,
                    color = if (statusIsError) Color(0xFFFF5252) else Color(0xFF69F0AE),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }
        }
    }
}

private fun validatePassword(password: String): String? {
    if (password.length < 10) return "Min 10 characters"
    if (!password.any { it.isUpperCase() }) return "Need 1 Uppercase"
    if (!password.any { it.isLowerCase() }) return "Need 1 Lowercase"
    if (!password.any { it.isDigit() }) return "Need 1 Digit"
    if (!password.any { !it.isLetterOrDigit() }) return "Need 1 Special Character"
    return null
}
