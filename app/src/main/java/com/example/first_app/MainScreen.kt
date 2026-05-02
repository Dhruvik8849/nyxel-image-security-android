package com.example.first_app

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.crypto.AEADBadTagException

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

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            decryptedUri = null
            statusMessage = "Image selected."
            statusIsError = false
        }
    }

    val binPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            selectedBinUri = it
            statusMessage = ".bin file selected. Enter passwords and decrypt."
            statusIsError = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0D0D1A), Color(0xFF1A1A2E), Color(0xFF16213E))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Header ──────────────────────────────────────────────────────
            Icon(
                imageVector = AppIcons.Lock,
                contentDescription = null,
                tint = Color(0xFF7C4DFF),
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "NyxelImageSecure",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "AES-256-GCM · PBKDF2 · Dual Password",
                fontSize = 12.sp,
                color = Color(0xFF9E9E9E),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            // ── Image Preview ────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E1E3A))
                    .border(
                        width = 1.dp,
                        color = Color(0xFF7C4DFF).copy(alpha = 0.4f),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                val preview = decryptedUri ?: selectedImageUri
                if (preview != null) {
                    Image(
                        painter = rememberAsyncImagePainter(preview),
                        contentDescription = "Preview",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = "No image selected",
                        color = Color(0xFF616161),
                        fontSize = 14.sp
                    )
                }
            }

            // ── Password Fields ──────────────────────────────────────────────
            NyxelPasswordField(
                value = password1,
                onValueChange = { password1 = it },
                label = "Password 1",
                isVisible = pw1Visible,
                onVisibilityToggle = { pw1Visible = !pw1Visible }
            )
            NyxelPasswordField(
                value = password2,
                onValueChange = { password2 = it },
                label = "Password 2",
                isVisible = pw2Visible,
                onVisibilityToggle = { pw2Visible = !pw2Visible }
            )

            // ── File Pickers ─────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                    onClick = {
                        binPicker.launch(arrayOf("application/octet-stream", "*/*"))
                    }
                )
            }

            // ── Encrypt / Decrypt ────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NyxelButton(
                    text = "Encrypt & Save",
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFF7C4DFF),
                    onClick = {
                        when {
                            selectedImageUri == null -> {
                                statusMessage = "Please select an image first."
                                statusIsError = true
                            }
                            password1.isBlank() || password2.isBlank() -> {
                                statusMessage = "Both passwords are required."
                                statusIsError = true
                            }
                            else -> scope.launch {
                                isLoading = true
                                statusMessage = "Encrypting… please wait."
                                statusIsError = false
                                try {
                                    withContext(Dispatchers.IO) {
                                        val bytes = FileUtils.readBytesFromUri(
                                            context, selectedImageUri!!
                                        )
                                        // Combining passwords to match the single-parameter CryptoUtils.encrypt
                                        val enc = CryptoUtils.encrypt(
                                            bytes, "$password1:$password2"
                                        )
                                        FileUtils.saveEncryptedFile(context, enc)
                                    }
                                    statusMessage = "✅ Saved to Documents/NyxelImageSecure/"
                                    statusIsError = false
                                    showToast(context, "Encryption successful!")
                                } catch (e: Exception) {
                                    statusMessage = "Encryption failed: ${e.message}"
                                    statusIsError = true
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    }
                )

                NyxelButton(
                    text = "Decrypt Image",
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFF00BFA5),
                    onClick = {
                        when {
                            selectedBinUri == null -> {
                                statusMessage = "Please select a .bin file first."
                                statusIsError = true
                            }
                            password1.isBlank() || password2.isBlank() -> {
                                statusMessage = "Both passwords are required."
                                statusIsError = true
                            }
                            else -> scope.launch {
                                isLoading = true
                                statusMessage = "Decrypting… please wait."
                                statusIsError = false
                                decryptedUri = null
                                try {
                                    val saved = withContext(Dispatchers.IO) {
                                        val enc = FileUtils.readBytesFromUri(
                                            context, selectedBinUri!!
                                        )
                                        // Combining passwords to match the single-parameter CryptoUtils.decrypt
                                        val dec = CryptoUtils.decrypt(
                                            enc, "$password1:$password2"
                                        )
                                        FileUtils.saveDecryptedImage(context, dec)
                                    }
                                    decryptedUri = saved
                                    statusMessage = "✅ Saved to Pictures/NyxelImageSecure/"
                                    statusIsError = false
                                    showToast(context, "Decryption successful!")
                                } catch (e: AEADBadTagException) {
                                    statusMessage = "❌ Invalid password or corrupted file."
                                    statusIsError = true
                                } catch (e: IllegalArgumentException) {
                                    statusMessage = "❌ Invalid password or corrupted file."
                                    statusIsError = true
                                } catch (e: Exception) {
                                    statusMessage = "Decryption failed: ${e.message}"
                                    statusIsError = true
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    }
                )
            }

            // ── Loading Indicator ────────────────────────────────────────────
            AnimatedVisibility(visible = isLoading, enter = fadeIn(), exit = fadeOut()) {
                CircularProgressIndicator(
                    color = Color(0xFF7C4DFF),
                    modifier = Modifier.size(36.dp),
                    strokeWidth = 3.dp
                )
            }

            // ── Status Message ───────────────────────────────────────────────
            AnimatedVisibility(
                visible = statusMessage.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val tint = if (statusIsError) Color(0xFFFF5252) else Color(0xFF69F0AE)
                Text(
                    text = statusMessage,
                    color = tint,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(tint.copy(alpha = 0.1f))
                        .padding(12.dp)
                )
            }
        }
    }
}

// ── Reusable Components ───────────────────────────────────────────────────────

@Composable
fun NyxelPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isVisible: Boolean,
    onVisibilityToggle: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color(0xFF9E9E9E)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        visualTransformation = if (isVisible) VisualTransformation.None
        else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = onVisibilityToggle) {
                Icon(
                    imageVector = if (isVisible) AppIcons.Visibility
                    else AppIcons.VisibilityOff,
                    contentDescription = if (isVisible) "Hide" else "Show",
                    tint = Color(0xFF9E9E9E)
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor        = Color.White,
            unfocusedTextColor      = Color.White,
            cursorColor             = Color(0xFF7C4DFF),
            focusedBorderColor      = Color(0xFF7C4DFF),
            unfocusedBorderColor    = Color(0xFF3D3D6B),
            focusedContainerColor   = Color(0xFF1E1E3A),
            unfocusedContainerColor = Color(0xFF1E1E3A),
            focusedLabelColor       = Color(0xFF7C4DFF),
            unfocusedLabelColor     = Color(0xFF9E9E9E)
        )
    )
}

@Composable
fun NyxelButton(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFF7C4DFF),
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor   = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

private fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
