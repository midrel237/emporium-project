package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DigitalDeliveryItem
import com.example.data.model.Order
import com.example.data.model.PurchasedLicenseCertificate
import com.example.ui.MarketplaceViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BuyerLibraryScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val digitalDeliveries by viewModel.digitalDeliveries.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val currentCurrency by viewModel.currentCurrency.collectAsState()

    var selectedCertificate by remember { mutableStateOf<PurchasedLicenseCertificate?>(null) }
    var downloadingItemId by remember { mutableStateOf<String?>(null) }
    var downloadFeedbackMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaleGreyishAqua)
            .testTag("buyer_library_screen")
    ) {
        // Header
        Surface(
            color = PureWhite,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "My Digital Library & Purchases",
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PrimaryText
                )
                Text(
                    text = "Secure digital delivery with cryptographic licenses & signed download tokens.",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = SecondaryText
                )
            }
        }

        if (downloadFeedbackMessage != null) {
            Surface(
                color = SuccessGreen,
                contentColor = PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(downloadFeedbackMessage!!, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (digitalDeliveries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CloudDownload,
                        contentDescription = null,
                        tint = SteelBlue.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No purchased digital files yet",
                        fontFamily = ManropeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = PrimaryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Once you complete an order, your signed digital downloads and license certificates appear here automatically.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = SecondaryText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(digitalDeliveries) { delivery ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delivery_card_${delivery.deliveryId}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = LightCeladonBlue.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = delivery.licenseCertificate.licenseType.title.uppercase(),
                                            fontFamily = InterFontFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepDuckBlue,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = delivery.productTitle,
                                        fontFamily = ManropeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = PrimaryText,
                                        lineHeight = 18.sp
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = IceBlue
                                ) {
                                    Text(
                                        text = delivery.version,
                                        fontFamily = InterFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SteelBlue,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // File & Security Specifications
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = IceBlue.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Format & Size:", fontSize = 11.sp, color = SecondaryText)
                                        Text("${delivery.fileFormat} (${delivery.fileSize})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Download Token:", fontSize = 11.sp, color = SecondaryText)
                                        Text(delivery.downloadToken, fontSize = 10.sp, fontFamily = InterFontFamily, color = SteelBlue)
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Download Limit:", fontSize = 11.sp, color = SecondaryText)
                                        Text("${delivery.downloadCount} of ${delivery.downloadLimit} downloads used", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action Buttons: Download and View License
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { selectedCertificate = delivery.licenseCertificate },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepDuckBlue),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(SteelBlue)
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(40.dp).testTag("view_license_button")
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("License Cert", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        downloadingItemId = delivery.deliveryId
                                        coroutineScope.launch {
                                            delay(1500) // Simulated secure download
                                            downloadingItemId = null
                                            downloadFeedbackMessage = "✓ Verified archive '${delivery.productTitle.take(24)}...' saved to Downloads!"
                                            delay(4000)
                                            downloadFeedbackMessage = null
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).height(40.dp).testTag("download_file_button")
                                ) {
                                    if (downloadingItemId == delivery.deliveryId) {
                                        CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Downloading...", fontSize = 11.sp)
                                    } else {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Download Files", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Official License Certificate Modal Dialog
    if (selectedCertificate != null) {
        val cert = selectedCertificate!!
        AlertDialog(
            onDismissRequest = { selectedCertificate = null },
            icon = {
                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = WarningGold, modifier = Modifier.size(36.dp))
            },
            title = {
                Text(
                    text = "EMPORIUM License Certificate",
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Official digital license granted to ${cert.buyerName}.",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = IceBlue,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Certificate ID: ${cert.certificateId}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("License Key: ${cert.licenseKey}", fontSize = 11.sp, color = DeepDuckBlue, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("License Type: ${cert.licenseType.title}", fontSize = 11.sp, color = PrimaryText)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Issue Date: ${cert.issueDate}", fontSize = 11.sp, color = SecondaryText)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Permitted Scope: ${cert.allowedUses}", fontSize = 10.sp, color = PrimaryText)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Digital Signature: ${cert.digitalSignature}", fontSize = 9.sp, color = SecondaryText, fontFamily = InterFontFamily)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedCertificate = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepDuckBlue)
                ) {
                    Text("Close")
                }
            }
        )
    }
}
