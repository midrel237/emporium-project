package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currencies
import com.example.data.model.UserRole
import com.example.data.repository.ApiConnectionState
import com.example.ui.MarketplaceViewModel
import com.example.ui.Screen
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    viewModel: MarketplaceViewModel,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val currentCurrency by viewModel.currentCurrency.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val apiState by viewModel.apiConnectionState.collectAsState()
    val apiStatusMessage by viewModel.apiStatusMessage.collectAsState()
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()

    var showLegalDialogTitle by remember { mutableStateOf<String?>(null) }
    var showLegalDialogContent by remember { mutableStateOf<String?>(null) }
    var showLoginDialog by remember { mutableStateOf(false) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var authFullName by remember { mutableStateOf("") }
    var authAccountType by remember { mutableStateOf("BUYER") }
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaleGreyishAqua)
            .testTag("settings_screen")
    ) {
        // Header
        Surface(
            color = PureWhite,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Account & Platform Settings",
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PrimaryText
                )
                Text(
                    text = "Manage your preferences, security, regional currencies, and legal agreements.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = SecondaryText
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // User Profile Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(DeepDuckBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentUser.name.take(1),
                                    fontFamily = ManropeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = LightCeladonBlue
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currentUser.name,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = PrimaryText
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                }
                                Text(currentUser.email, fontSize = 11.sp, color = SecondaryText)
                                Text("Region: ${currentUser.country} ${currentUser.countryFlag} • Role: ${currentUser.role.label}", fontSize = 10.sp, color = SteelBlue)
                            }
                        }
                    }
                }
            }

            // Backend API Connection Card
            item {
                val badgeColor = when (apiState) {
                    ApiConnectionState.CONNECTED -> SuccessGreen
                    ApiConnectionState.CHECKING -> SteelBlue
                    ApiConnectionState.OFFLINE -> Color(0xFFD64545)
                    ApiConnectionState.IDLE -> SecondaryText
                }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Backend API Connection",
                                fontFamily = ManropeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PrimaryText
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = badgeColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = apiState.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Endpoint: ${viewModel.apiBaseUrl}",
                            fontSize = 10.sp,
                            color = SecondaryText
                        )
                        apiStatusMessage?.let { msg ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = msg, fontSize = 10.sp, color = SteelBlue)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.syncFromBackend() },
                                enabled = apiState != ApiConnectionState.CHECKING,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Sync / Retry", fontSize = 12.sp)
                            }
                            if (isAuthenticated) {
                                Button(
                                    onClick = { viewModel.logoutFromBackend() },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Sign Out", fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        authError = null
                                        showLoginDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Sign In", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Regional & Currency Preferences
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Currency & Locale Settings",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Display & Settlement Currency:", fontSize = 11.sp, color = SecondaryText)
                        Spacer(modifier = Modifier.height(6.dp))

                        Currencies.supported.forEach { curr ->
                            val isSelected = currentCurrency.code == curr.code
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) IceBlue else PureWhite,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) DeepDuckBlue else BorderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable { viewModel.setCurrency(curr.code) }
                                    .testTag("currency_option_${curr.code}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { viewModel.setCurrency(curr.code) },
                                            colors = RadioButtonDefaults.colors(selectedColor = DeepDuckBlue)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${curr.code} — ${curr.name} (${curr.symbol})",
                                            fontFamily = InterFontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 12.sp,
                                            color = PrimaryText
                                        )
                                    }
                                    if (curr.isAfricanMobileMoneyCompatible) {
                                        Surface(
                                            shape = RoundedCornerShape(3.dp),
                                            color = LightCeladonBlue.copy(alpha = 0.5f)
                                        ) {
                                            Text(
                                                text = "MoMo Compatible",
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DeepDuckBlue,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Language / Langue:", fontSize = 11.sp, color = SecondaryText)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = currentLanguage == "EN",
                                onClick = { viewModel.setLanguage("EN") },
                                label = { Text("English 🇬🇧") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = currentLanguage == "FR",
                                onClick = { viewModel.setLanguage("FR") },
                                label = { Text("Français 🇫🇷") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Security & 2FA
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Security & Verification",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Two-Factor Authentication (2FA)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                                Text("Time-based OTP & SMS backup enabled", fontSize = 10.sp, color = SecondaryText)
                            }
                            Switch(checked = true, onCheckedChange = {})
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Seller KYC Identity Verification", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                                Text("Identity verified for cross-border payouts", fontSize = 10.sp, color = SuccessGreen)
                            }
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SuccessGreen)
                        }
                    }
                }
            }

            // Legal & Compliance Framework (Mandatory per Section 28)
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Legal & Compliance Framework",
                            fontFamily = ManropeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LegalLinkRow("Terms of Service") {
                            showLegalDialogTitle = "Terms of Service"
                            showLegalDialogContent = "EMPORIUM connects digital creators with global purchasers under international commercial terms. Sellers retain full IP copyright while granting explicit commercial or personal licenses to buyers. All transactions are logged immutably in the double-entry financial ledger."
                        }
                        LegalLinkRow("Seller Agreement & 10% Pro Commission") {
                            showLegalDialogTitle = "Seller Agreement"
                            showLegalDialogContent = "Sellers warrant that all software, AI tools, 3D BIM models, and musical stems are original or legally licensed. Standard sellers pay 15% commission, Pro tier sellers pay 10%, and Premium tier sellers pay 7%. Payouts settle via African Mobile Money (MTN MoMo, Orange Money) and international bank rails."
                        }
                        LegalLinkRow("Buyer Protection & Refund Policy") {
                            showLegalDialogTitle = "Refund Policy"
                            showLegalDialogContent = "Because digital files are immediately delivered via signed download tokens, refunds are processed within 14 days if a file is demonstrably defective, misdescribed, or non-functional, subject to review by EMPORIUM dispute mediation."
                        }
                        LegalLinkRow("Intellectual Property & DMCA Policy") {
                            showLegalDialogTitle = "Intellectual Property Policy"
                            showLegalDialogContent = "EMPORIUM does not claim ownership of files uploaded by sellers. We enforce a zero-tolerance takedown policy for copyright infringement and maintain automated screening checks on all submissions."
                        }
                    }
                }
            }
        }
    }

    // Backend Sign-In / Register Modal
    if (showLoginDialog) {
        AlertDialog(
            onDismissRequest = { if (!authBusy) showLoginDialog = false },
            title = {
                Text(
                    text = if (isRegisterMode) "Create EMPORIUM Account" else "Sign in to EMPORIUM API",
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !isRegisterMode,
                            onClick = { isRegisterMode = false; authError = null },
                            label = { Text("Sign In", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = isRegisterMode,
                            onClick = { isRegisterMode = true; authError = null },
                            label = { Text("Register", fontSize = 11.sp) }
                        )
                    }
                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = authFullName,
                            onValueChange = { authFullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = authAccountType == "BUYER",
                                onClick = { authAccountType = "BUYER" },
                                label = { Text("Buyer", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = authAccountType == "SELLER",
                                onClick = { authAccountType = "SELLER" },
                                label = { Text("Seller", fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = loginEmail,
                        onValueChange = { loginEmail = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it },
                        label = { Text(if (isRegisterMode) "Password (min 8 chars)" else "Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    authError?.let { err ->
                        Text(text = err, fontSize = 11.sp, color = Color(0xFFD64545))
                    }
                }
            },
            confirmButton = {
                val canSubmit = !authBusy &&
                    loginEmail.isNotBlank() &&
                    loginPassword.isNotBlank() &&
                    (!isRegisterMode || (authFullName.isNotBlank() && loginPassword.length >= 8))
                Button(
                    onClick = {
                        authBusy = true
                        authError = null
                        val callback: (Result<com.example.data.model.UserProfile>) -> Unit = { result ->
                            authBusy = false
                            result.onSuccess {
                                loginPassword = ""
                                showLoginDialog = false
                            }.onFailure { err ->
                                authError = err.localizedMessage ?: "Authentication failed"
                            }
                        }
                        if (isRegisterMode) {
                            viewModel.registerOnBackend(
                                email = loginEmail,
                                password = loginPassword,
                                fullName = authFullName,
                                accountType = authAccountType,
                                onResult = callback
                            )
                        } else {
                            viewModel.loginToBackend(loginEmail, loginPassword, callback)
                        }
                    },
                    enabled = canSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue)
                ) {
                    Text(
                        when {
                            authBusy -> "Please wait..."
                            isRegisterMode -> "Register"
                            else -> "Sign In"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginDialog = false }, enabled = !authBusy) {
                    Text("Cancel")
                }
            }
        )
    }

    // Legal Policy Details Modal
    if (showLegalDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { showLegalDialogTitle = null },
            title = {
                Text(
                    text = showLegalDialogTitle!!,
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = showLegalDialogContent ?: "",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = PrimaryText
                )
            },
            confirmButton = {
                Button(
                    onClick = { showLegalDialogTitle = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue)
                ) {
                    Text("Understood")
                }
            }
        )
    }
}

@Composable
private fun LegalLinkRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontFamily = InterFontFamily, fontSize = 12.sp, color = DeepDuckBlue, fontWeight = FontWeight.Medium)
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SteelBlue, modifier = Modifier.size(16.dp))
    }
}
