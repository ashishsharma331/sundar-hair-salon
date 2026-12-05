package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SalonSettings
import com.example.data.buildWhatsAppUri
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LightGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WhatsAppGreen

@Composable
fun PortalLoginScreen(
    salonSettings: SalonSettings,
    googleUserLabel: String,
    isAuthBusy: Boolean = false,
    authError: String? = null,
    onClearAuthError: () -> Unit = {},
    ownerStep: Int = 1,
    onOwnerStepChange: (Int) -> Unit = {},
    onClientLogin: (mobile: String, name: String) -> Unit,
    onStylistLogin: (identifier: String, pin: String) -> Unit,
    onOwnerStep1: (identity: String, password: String, onOk: () -> Unit) -> Unit,
    onOwnerStep2: (pin: String) -> Unit,
    onNotify: (String) -> Unit,
    onSwitchGoogleAccount: () -> Unit,
) {
    val context = LocalContext.current
    var isStaffOwnerMode by remember { mutableStateOf(ownerStep > 1) }
    var staffRoleToggle by remember { mutableStateOf(if (ownerStep > 1) "owner" else "stylist") }

    LaunchedEffect(ownerStep) {
        if (ownerStep > 1) {
            isStaffOwnerMode = true
            staffRoleToggle = "owner"
        }
    }

    // Client WhatsApp simulated 4-digit OTP state
    var clientName by remember { mutableStateOf("") }
    var clientMobile by remember { mutableStateOf("") }
    var simulatedOtp by remember { mutableStateOf<String?>(null) }
    var enteredOtp by remember { mutableStateOf("") }

    // Stylist state
    var staffIdentifier by remember { mutableStateOf("") }
    var staffPin by remember { mutableStateOf("") }

    // Owner 2-step state
    var ownerIdentity by remember { mutableStateOf("") }
    var ownerPassword by remember { mutableStateOf("") }
    var ownerPin by remember { mutableStateOf("") }

    if (simulatedOtp != null) {
        BackHandler {
            simulatedOtp = null
            enteredOtp = ""
        }
    } else if (isStaffOwnerMode) {
        BackHandler {
            isStaffOwnerMode = false
            onOwnerStepChange(1)
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = WarmGold,
        unfocusedBorderColor = Color(0xFF3A3A40),
        focusedTextColor = Color(0xFFFAF7F2),
        unfocusedTextColor = Color(0xFFFAF7F2),
        cursorColor = WarmGold,
        focusedLabelColor = WarmGold,
        unfocusedLabelColor = Color(0xFF9CA3AF),
        focusedContainerColor = ObsidianBlack,
        unfocusedContainerColor = ObsidianBlack,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Brand & Hero Banner
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, WarmGold.copy(alpha = 0.35f), RoundedCornerShape(24.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_salon_hero_1796371887150),
                        contentDescription = "Salon ambiance",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianBlack.copy(alpha = 0.25f),
                                        ObsidianBlack.copy(alpha = 0.92f),
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp, start = 16.dp, end = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(LightGold, DeepGold))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCut,
                                contentDescription = "Salon icon",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = salonSettings.salonName.uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFFAF7F2),
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Address",
                                tint = WarmGold,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = salonSettings.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmGold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Portal Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.28f)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (!authError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CrimsonError.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("portal_auth_error_banner"),
                        ) {
                            Text(
                                text = authError,
                                color = Color(0xFFFCA5A5),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    if (!isStaffOwnerMode) {
                        // Client Login (Primary Screen)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Client Login",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFFAF7F2),
                                )
                                Text(
                                    text = "WhatsApp verification • ₹0 booking fee",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9CA3AF),
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Spa,
                                contentDescription = "Luxury grooming",
                                tint = WarmGold,
                            )
                        }

                        if (simulatedOtp == null) {
                            OutlinedTextField(
                                value = clientName,
                                onValueChange = { clientName = it },
                                label = { Text("Your Name (New Guests)") },
                                placeholder = { Text("e.g. Rohit Sharma") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("client_name_input"),
                            )
                            OutlinedTextField(
                                value = clientMobile,
                                onValueChange = { input ->
                                    clientMobile = input.filter { it.isDigit() }.take(10)
                                },
                                label = { Text("10-Digit WhatsApp Number") },
                                prefix = {
                                    Text(
                                        "+91 ",
                                        color = WarmGold,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("client_mobile_input"),
                            )
                            Button(
                                onClick = {
                                    if (clientMobile.length != 10) {
                                        onNotify("Please enter a valid 10-digit WhatsApp number.")
                                    } else {
                                        val code = (1000..9999).random().toString()
                                        simulatedOtp = code
                                        enteredOtp = ""
                                        onNotify("WhatsApp OTP sent to +91 $clientMobile (Test OTP: $code)")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("whatsapp_login_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WhatsAppGreen,
                                    contentColor = ObsidianBlack,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = "WhatsApp",
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Login with WhatsApp",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        } else {
                            // 4-Digit Simulated WhatsApp OTP Step
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WhatsAppGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChatBubbleOutline,
                                            contentDescription = "WhatsApp OTP",
                                            tint = WhatsAppGreen,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Verify +91 $clientMobile",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = WhatsAppGreen,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(
                                        text = "Simulated WhatsApp OTP: $simulatedOtp — enter the 4-digit code below.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFAF7F2),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = enteredOtp,
                                onValueChange = { input ->
                                    enteredOtp = input.filter { it.isDigit() }.take(4)
                                },
                                label = { Text("4-Digit WhatsApp OTP") },
                                placeholder = { Text("••••") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("client_otp_input"),
                            )

                            Button(
                                onClick = {
                                    if (enteredOtp == simulatedOtp) {
                                        val mobile = clientMobile
                                        val name = clientName
                                        simulatedOtp = null
                                        enteredOtp = ""
                                        onClientLogin(mobile, name)
                                    } else {
                                        onNotify("Invalid 4-digit OTP. Use $simulatedOtp to verify.")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("verify_otp_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmGold,
                                    contentColor = ObsidianBlack,
                                ),
                            ) {
                                Text("Verify & Continue", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = {
                                    val msg = "Hi ${salonSettings.salonName}, logging in via WhatsApp for +91 $clientMobile (OTP: $simulatedOtp)."
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, buildWhatsAppUri(salonSettings.mobile, msg))
                                        )
                                    }.onFailure {
                                        onNotify("WhatsApp app is not installed on this device.")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f)),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = "Open WhatsApp",
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Message Salon on WhatsApp", color = WhatsAppGreen, fontSize = 12.sp)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                TextButton(
                                    onClick = {
                                        val newOtp = (1000..9999).random().toString()
                                        simulatedOtp = newOtp
                                        enteredOtp = ""
                                        onNotify("New WhatsApp OTP: $newOtp")
                                    },
                                ) {
                                    Text("Resend OTP", color = WarmGold)
                                }
                                TextButton(
                                    onClick = {
                                        simulatedOtp = null
                                        enteredOtp = ""
                                    },
                                ) {
                                    Text("Change Number", color = Color(0xFF9CA3AF))
                                }
                            }
                        }
                    } else {
                        // Staff & Owner Separate Portal
                        TextButton(
                            onClick = {
                                isStaffOwnerMode = false
                                onClearAuthError()
                                onOwnerStepChange(1)
                            },
                            modifier = Modifier.testTag("back_to_client_login"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = WarmGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back to Client Login", color = WarmGold)
                        }

                        // Role Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianBlack)
                                .border(1.dp, Color(0xFF2E2E32), RoundedCornerShape(14.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val isStylist = staffRoleToggle == "stylist"
                            Button(
                                onClick = {
                                    staffRoleToggle = "stylist"
                                    onClearAuthError()
                                    onOwnerStepChange(1)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("toggle_stylist_role"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isStylist) WarmGold else Color.Transparent,
                                    contentColor = if (isStylist) ObsidianBlack else Color(0xFF9CA3AF),
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Badge,
                                    contentDescription = "Stylist role",
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Stylist / Staff", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    staffRoleToggle = "owner"
                                    onClearAuthError()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("toggle_owner_role"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!isStylist) WarmGold else Color.Transparent,
                                    contentColor = if (!isStylist) ObsidianBlack else Color(0xFF9CA3AF),
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Owner role",
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Salon Owner", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (staffRoleToggle == "stylist") {
                            OutlinedTextField(
                                value = staffIdentifier,
                                onValueChange = {
                                    staffIdentifier = it
                                    onClearAuthError()
                                },
                                label = { Text("Mobile Number or Staff ID") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("staff_id_input"),
                            )
                            OutlinedTextField(
                                value = staffPin,
                                onValueChange = { input ->
                                    staffPin = input.filter { it.isDigit() }.take(4)
                                    onClearAuthError()
                                },
                                label = { Text("4-Digit Staff PIN") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("staff_pin_input"),
                            )
                            Button(
                                onClick = {
                                    if (staffIdentifier.isBlank() || staffPin.length != 4) {
                                        onNotify("Enter your Staff ID/Mobile and 4-digit PIN.")
                                    } else {
                                        onStylistLogin(staffIdentifier, staffPin)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("staff_sign_in_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmGold,
                                    contentColor = ObsidianBlack,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = "PIN login",
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign In to Staff Desk", style = MaterialTheme.typography.labelLarge)
                            }
                        } else if (ownerStep == 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(WarmGold.copy(alpha = 0.12f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Step 1",
                                    tint = LightGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Step 1 of 2: Admin Credentials",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightGold,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            OutlinedTextField(
                                value = ownerIdentity,
                                onValueChange = {
                                    ownerIdentity = it
                                    onClearAuthError()
                                },
                                label = { Text("Registered Admin Email or Phone") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("owner_identity_input"),
                            )
                            OutlinedTextField(
                                value = ownerPassword,
                                onValueChange = {
                                    ownerPassword = it
                                    onClearAuthError()
                                },
                                label = { Text("Password") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("owner_password_input"),
                            )
                            Button(
                                onClick = {
                                    if (ownerIdentity.isBlank() || ownerPassword.isBlank()) {
                                        onNotify("Enter Admin Email/Phone and Password.")
                                    } else {
                                        onOwnerStep1(ownerIdentity, ownerPassword) {
                                            onOwnerStepChange(2)
                                        }
                                    }
                                },
                                enabled = !isAuthBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("owner_step1_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmGold,
                                    contentColor = ObsidianBlack,
                                ),
                            ) {
                                if (isAuthBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = ObsidianBlack,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Text("Continue to 2-Step PIN", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EmeraldContainer.copy(alpha = 0.14f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Step 2",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Step 2 of 2: Enter Owner Security PIN",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            OutlinedTextField(
                                value = ownerPin,
                                onValueChange = { input ->
                                    ownerPin = input.filter { it.isDigit() }.take(4)
                                    onClearAuthError()
                                },
                                label = { Text("4-Digit Security PIN") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("owner_pin_input"),
                            )
                            Button(
                                onClick = {
                                    if (ownerPin.length != 4) {
                                        onNotify("Enter your 4-digit Owner Security PIN.")
                                    } else {
                                        onOwnerStep2(ownerPin)
                                    }
                                },
                                enabled = !isAuthBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("owner_step2_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WarmGold,
                                    contentColor = ObsidianBlack,
                                ),
                            ) {
                                if (isAuthBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = ObsidianBlack,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Text("Unlock Owner Dashboard", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            TextButton(
                                onClick = {
                                    onClearAuthError()
                                    onOwnerStepChange(1)
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            ) {
                                Text("Back to Step 1", color = Color(0xFF9CA3AF))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Subtle Bottom Switchers
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!isStaffOwnerMode && simulatedOtp == null) {
                    TextButton(
                        onClick = {
                            isStaffOwnerMode = true
                            onClearAuthError()
                        },
                        modifier = Modifier.testTag("staff_owner_login_button"),
                    ) {
                        Text(
                            text = "Staff / Owner Login",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGold,
                        )
                    }
                }
                TextButton(
                    onClick = onSwitchGoogleAccount,
                    modifier = Modifier.testTag("switch_google_account_button"),
                ) {
                    Text(
                        text = "Signed in as $googleUserLabel • Switch Google Account",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B7280),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
