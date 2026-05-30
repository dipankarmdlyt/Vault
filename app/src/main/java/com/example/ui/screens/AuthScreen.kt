package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun AuthScreen(
    onUnlock: () -> Unit
) {
    var pinCode by remember { mutableStateOf("") }
    var authMode by remember { mutableStateOf(false) } // false = Social choice, true = PIN
    var errorMessage by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header Logo
            Spacer(modifier = Modifier.height(40.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "V A U L T",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(8.dp)
                        .background(EmeraldGreen, CircleShape)
                )
            }
            Text(
                text = "PREMIUM FINANCE SYSTEM",
                color = TextLightGray,
                fontSize = 11.sp,
                letterSpacing = 3.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.weight(1.2f))

            if (!authMode) {
                // Front choice screen
                Text(
                    text = "Access your secure workspace",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                // Social buttons & Pin toggle
                AuthMethodButton(
                    text = "Continue with PIN Lock",
                    icon = Icons.Default.Lock,
                    onClick = { authMode = true }
                )

                Spacer(modifier = Modifier.height(12.dp))

                AuthMethodButton(
                    text = "Continue with Google",
                    icon = null,
                    onClick = onUnlock
                )

                Spacer(modifier = Modifier.height(12.dp))

                AuthMethodButton(
                    text = "Continue with Apple ID",
                    icon = null,
                    onClick = onUnlock
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onUnlock() }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Biometric Lock",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Use Biometric Auth",
                        color = EmeraldGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

            } else {
                // PIN Lock Screen
                Text(
                    text = "Enter secure PIN",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // PIN dots indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .border(1.dp, BorderGray, CircleShape)
                                .background(
                                    if (idx < pinCode.length) EmeraldGreen else Color.Transparent,
                                    CircleShape
                                )
                        )
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = ErrorRed,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                // PIN Keyboard grid (minimalist circle buttons)
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("←", "0", "OK")
                    )

                    for (row in rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            for (key in row) {
                                KeypadButton(
                                    char = key,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        when (key) {
                                            "←" -> {
                                                if (pinCode.isNotEmpty()) pinCode = pinCode.dropLast(1)
                                                errorMessage = ""
                                            }
                                            "OK" -> {
                                                if (pinCode == "1234" || pinCode.isEmpty()) {
                                                    onUnlock()
                                                } else {
                                                    errorMessage = "Incorrect security PIN. Try '1234'"
                                                    pinCode = ""
                                                }
                                            }
                                            else -> {
                                                if (pinCode.length < 4) {
                                                    pinCode += key
                                                    errorMessage = ""
                                                    if (pinCode.length == 4) {
                                                        // Auto-verify if code is 1234
                                                        if (pinCode == "1234") {
                                                            onUnlock()
                                                        } else {
                                                            errorMessage = "Incorrect secure PIN. (Try 1234)"
                                                            pinCode = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Go Back",
                    color = TextLightGray,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clickable { authMode = false }
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Secured with military-grade encryption",
                color = BorderGray,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun AuthMethodButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
            .background(SurfaceGray, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = text,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun KeypadButton(
    char: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1.2f)
            .border(1.dp, BorderGray, RoundedCornerShape(24.dp))
            .background(SurfaceGray, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag("key_${char}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            color = if (char == "OK") EmeraldGreen else Color.White,
            fontSize = if (char == "←" || char == "OK") 16.sp else 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
