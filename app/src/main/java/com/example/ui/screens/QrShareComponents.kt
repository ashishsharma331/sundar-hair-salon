package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DEFAULT_SALON_APP_URL
import com.example.data.SalonSettings
import com.example.data.safeLaunchExternalUri
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrispCream
import com.example.ui.theme.DeepGold
import com.example.ui.theme.LightGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmSand
import com.example.ui.theme.WhatsAppGreen
import com.example.util.QrCodeGenerator

@Composable
fun SalonQrPosterCard(
    salonSettings: SalonSettings,
    isOwner: Boolean = false,
    onSaveDownloadUrl: (String) -> Unit = {},
    onNotify: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val effectiveUrl = remember(salonSettings.appDownloadUrl) {
        salonSettings.appDownloadUrl.trim().ifBlank { DEFAULT_SALON_APP_URL }
    }
    var draftUrl by remember(effectiveUrl) { mutableStateOf(effectiveUrl) }

    val qrBitmap = remember(effectiveUrl) {
        runCatching { QrCodeGenerator.generateBitmap(effectiveUrl, sizePx = 640) }.getOrNull()
    }
    val qrImageBitmap = remember(qrBitmap) { qrBitmap?.asImageBitmap() }

    val inviteMessage = remember(salonSettings.salonName, salonSettings.address, effectiveUrl) {
        "Book your ₹0 chair at ${salonSettings.salonName} (${salonSettings.address})! Download / open our Salon App: $effectiveUrl"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Luxury Salon Poster Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianBlack,
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = "Salon QR code",
                            tint = WarmGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "SCAN TO OPEN & DOWNLOAD APP",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            letterSpacing = 1.sp,
                        )
                    }
                    Text(
                        text = salonSettings.salonName,
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispCream,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = salonSettings.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD1D5DB),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Crisp White Scannable QR Frame
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(PureWhite)
                    .border(2.dp, WarmGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (qrImageBitmap != null) {
                    Image(
                        bitmap = qrImageBitmap,
                        contentDescription = "Scannable QR code for ${salonSettings.salonName} app download link",
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier
                            .size(196.dp)
                            .testTag("salon_qr_image"),
                    )
                } else {
                    Text(
                        text = "URL too long for QR code",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Current Active Download Link Pill
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = WarmSand,
                border = BorderStroke(1.dp, SoftBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = "Download link",
                        tint = DeepGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = effectiveUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianBlack,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qr_active_url_text"),
                    )
                }
            }

            // Quick Actions: Copy Link & Open Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        copyTextToClipboard(context, effectiveUrl)
                        if (onNotify != null) {
                            onNotify("App download link copied!")
                        } else {
                            Toast.makeText(context, "App download link copied!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qr_copy_link_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy link", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy Link", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        safeLaunchExternalUri(
                            context = context,
                            uri = Uri.parse(effectiveUrl),
                            unavailableMessage = "No browser app found to open link.",
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qr_open_link_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CharcoalSurface, contentColor = CrispCream),
                ) {
                    Icon(Icons.Default.Link, contentDescription = "Open link", tint = WarmGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open Link", fontSize = 12.sp)
                }
            }

            // Share Actions: System Share & WhatsApp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        runCatching {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "${salonSettings.salonName} App Download")
                                putExtra(Intent.EXTRA_TEXT, inviteMessage)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share ${salonSettings.salonName} App"))
                        }.onFailure {
                            val msg = "No share sheet available on this device."
                            if (onNotify != null) onNotify(msg) else Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qr_share_link_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share link", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Link", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        val waUri = Uri.parse("https://wa.me/?text=${Uri.encode(inviteMessage)}")
                        safeLaunchExternalUri(
                            context = context,
                            uri = waUri,
                            unavailableMessage = "WhatsApp is not installed on this device.",
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qr_whatsapp_share_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = ObsidianBlack),
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Share on WhatsApp", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Owner-Only Link Configuration
            if (isOwner) {
                HorizontalDivider(color = SoftBorder)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "OWNER LINK SETTINGS",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepGold,
                    )
                    OutlinedTextField(
                        value = draftUrl,
                        onValueChange = { draftUrl = it },
                        label = { Text("App / APK Download URL") },
                        placeholder = { Text(DEFAULT_SALON_APP_URL) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_download_url_input"),
                    )
                    Text(
                        text = "Uses your Shared App link by default. If you export and host an APK file externally, paste that link here to update the QR code for all clients.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                draftUrl = DEFAULT_SALON_APP_URL
                                onSaveDownloadUrl(DEFAULT_SALON_APP_URL)
                            },
                            modifier = Modifier.testTag("reset_download_url_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = "Reset default link", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset", fontSize = 12.sp)
                        }
                        Button(
                            onClick = { onSaveDownloadUrl(draftUrl) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_download_url_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = ObsidianBlack),
                        ) {
                            Text("Save Download Link & QR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalonQrShareDialog(
    salonSettings: SalonSettings,
    isOwner: Boolean,
    onSaveDownloadUrl: (String) -> Unit = {},
    onNotify: ((String) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = CrispCream,
            border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f)),
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "APP DOWNLOAD & QR CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepGold,
                        )
                        Text(
                            text = "Share ${salonSettings.salonName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianBlack,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_qr_dialog_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close QR dialog", tint = ObsidianBlack)
                    }
                }

                SalonQrPosterCard(
                    salonSettings = salonSettings,
                    isOwner = isOwner,
                    onSaveDownloadUrl = onSaveDownloadUrl,
                    onNotify = onNotify,
                )

                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

private fun copyTextToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("Sundar Salon App Link", text))
}
