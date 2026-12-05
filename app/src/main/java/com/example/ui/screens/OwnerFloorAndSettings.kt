package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientProfile
import com.example.data.OwnerVault
import com.example.data.PromoOffer
import com.example.data.SALON_WEEKDAYS
import com.example.data.SalonSeat
import com.example.data.SalonSettings
import com.example.data.ServicePlan
import com.example.data.ShopHoliday
import com.example.data.StaffCredential
import com.example.data.StaffStylist
import com.example.data.buildWhatsAppUri
import com.example.data.formatDisplayDate
import com.example.data.formatTime12h
import com.example.data.isValidIsoDate
import com.example.data.safeLaunchExternalUri
import com.example.data.todayIso
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrispCream
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepGold
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LightGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmSand
import com.example.ui.theme.WhatsAppGreen

@Composable
fun OwnerFloorContent(
    staffStylists: List<StaffStylist>,
    staffCredentials: List<StaffCredential>,
    seats: List<SalonSeat>,
    onAddStaffClick: () -> Unit,
    onEditStaffClick: (StaffStylist) -> Unit,
    onToggleStaffAvailability: (StaffStylist) -> Unit,
    onOpenLeaveModal: (StaffStylist) -> Unit,
    onDeleteStaffClick: (StaffStylist) -> Unit,
    onSaveSeat: (seatId: String?, seatNumber: String, label: String) -> Unit,
    onAllotSeatClick: (SalonSeat) -> Unit,
    onDeleteSeat: (String) -> Unit,
) {
    var editingSeatId by remember { mutableStateOf<String?>(null) }
    var seatNumber by remember { mutableStateOf("") }
    var seatLabel by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Staff & Stylists (${staffStylists.size})", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = onAddStaffClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                modifier = Modifier.testTag("owner_add_staff_button"),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add staff", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Staff", fontSize = 12.sp)
            }
        }

        staffStylists.forEach { st ->
            val seatObj = seats.firstOrNull { it.id == st.seatId }
            val cred = staffCredentials.firstOrNull { it.staffId == st.id }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SoftBorder),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(st.fullName, style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.width(6.dp))
                                Surface(shape = RoundedCornerShape(6.dp), color = WarmSand) {
                                    Text(st.staffCode, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            Text(
                                "${st.role} • ${seatObj?.seatNumber ?: "No Seat"}" +
                                    if (cred != null) " • PIN: ${cred.pin}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                            )
                            Text(st.specialty, style = MaterialTheme.typography.bodySmall, color = DeepGold)
                        }
                        Surface(
                            onClick = { onToggleStaffAvailability(st) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (st.available) EmeraldContainer else CrimsonContainer,
                        ) {
                            Text(
                                text = if (st.available) "Available" else "Not Available",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (st.available) EmeraldSuccess else CrimsonError,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    HorizontalDivider(color = SoftBorder)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onEditStaffClick(st) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit staff seat and style", modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Seat / Style / PIN", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { onOpenLeaveModal(st) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberContainer, contentColor = Color(0xFF78350F)),
                        ) {
                            Text("Leaves (${st.leaveDates.size})", fontSize = 11.sp)
                        }
                        IconButton(
                            onClick = { onDeleteStaffClick(st) },
                            modifier = Modifier.background(CrimsonContainer, RoundedCornerShape(10.dp)),
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete staff", tint = CrimsonError, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = SoftBorder)

        // Seat Allocation Management
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Chair, contentDescription = "Seats", tint = DeepGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Seat Allocation Management", style = MaterialTheme.typography.titleMedium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = seatNumber,
                onValueChange = { seatNumber = it },
                label = { Text("Seat #") },
                placeholder = { Text("Seat 4") },
                singleLine = true,
                modifier = Modifier.weight(0.9f),
            )
            OutlinedTextField(
                value = seatLabel,
                onValueChange = { seatLabel = it },
                label = { Text("Chair Label") },
                singleLine = true,
                modifier = Modifier.weight(1.4f),
            )
            Button(
                onClick = {
                    if (seatNumber.isNotBlank()) {
                        onSaveSeat(editingSeatId, seatNumber, seatLabel)
                        editingSeatId = null
                        seatNumber = ""
                        seatLabel = ""
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Text(if (editingSeatId == null) "Add" else "Save", fontSize = 12.sp)
            }
        }

        seats.forEach { seat ->
            val occupant = staffStylists.firstOrNull { it.seatId == seat.id }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SoftBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${seat.seatNumber} (${seat.label})", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (occupant != null) {
                                    "Allotted to ${occupant.fullName} • ${occupant.specialty}"
                                } else {
                                    "Unassigned"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepGold,
                            )
                        }
                        Row {
                            IconButton(onClick = {
                                editingSeatId = seat.id
                                seatNumber = seat.seatNumber
                                seatLabel = seat.label
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit seat label", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteSeat(seat.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete seat", tint = CrimsonError, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { onAllotSeatClick(seat) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("allot_seat_${seat.id}"),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = if (occupant != null) "Change Stylist / Style Allocation" else "Allot Stylist & Style",
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerOffersContent(
    salonSettings: SalonSettings,
    offers: List<PromoOffer>,
    holidays: List<ShopHoliday>,
    activeClientsCount: Int,
    onSaveOffer: (offerId: String?, title: String, subtitle: String, badge: String, validTill: String) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onOpenBroadcast: (title: String, message: String) -> Unit,
) {
    var editingOfferId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var badge by remember { mutableStateOf("SPECIAL OFFER") }
    var validTill by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Offers & WhatsApp Broadcast", style = MaterialTheme.typography.titleLarge)

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SoftBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (editingOfferId == null) "CREATE NEW OFFER BANNER" else "EDIT OFFER",
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepGold,
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Offer Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Details / Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = badge,
                        onValueChange = { badge = it },
                        label = { Text("Badge") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = validTill,
                        onValueChange = { validTill = it },
                        label = { Text("Valid Till (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Button(
                    onClick = {
                        onSaveOffer(editingOfferId, title, subtitle, badge, validTill)
                        val cleanValidTill = validTill.trim()
                        if (title.isNotBlank() && subtitle.isNotBlank() && (cleanValidTill.isEmpty() || isValidIsoDate(cleanValidTill))) {
                            editingOfferId = null
                            title = ""
                            subtitle = ""
                            badge = "SPECIAL OFFER"
                            validTill = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                ) {
                    Text(if (editingOfferId == null) "Publish Offer to Client App" else "Update Offer")
                }
            }
        }

        offers.forEach { offer ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SoftBorder),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(shape = RoundedCornerShape(16.dp), color = WarmGold.copy(alpha = 0.2f)) {
                                Text(offer.badge, style = MaterialTheme.typography.labelSmall, color = DeepGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(offer.title, style = MaterialTheme.typography.titleSmall)
                            Text(offer.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        Row {
                            IconButton(onClick = {
                                editingOfferId = offer.id
                                title = offer.title
                                subtitle = offer.subtitle
                                badge = offer.badge
                                validTill = offer.validTill
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit offer", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteOffer(offer.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete offer", tint = CrimsonError, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val msg = "Namaste from ${salonSettings.salonName}! ${offer.title} — ${offer.subtitle} Visit us at ${salonSettings.address} or book your ₹0 chair in our app!"
                            onOpenBroadcast("Broadcast Offer", msg)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = ObsidianBlack),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Broadcast", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Broadcast on WhatsApp ($activeClientsCount Clients)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (holidays.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AmberContainer),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f)),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Broadcast Holiday Notice", style = MaterialTheme.typography.titleSmall, color = Color(0xFF78350F))
                    holidays.forEach { hol ->
                        OutlinedButton(
                            onClick = {
                                val range = if (hol.startDate == hol.endDate) formatDisplayDate(hol.startDate)
                                else "${formatDisplayDate(hol.startDate)} to ${formatDisplayDate(hol.endDate)}"
                                val msg = "Notice from ${salonSettings.salonName}: Our salon will remain closed on $range due to ${hol.reason}. Sorry for the inconvenience!"
                                onOpenBroadcast("Broadcast Holiday Notice", msg)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AmberWarning),
                        ) {
                            Text("${formatDisplayDate(hol.startDate)}: ${hol.reason}", modifier = Modifier.weight(1f), fontSize = 12.sp, color = Color(0xFF78350F))
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Broadcast holiday", tint = AmberWarning, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerClientsContent(
    salonSettings: SalonSettings,
    clients: List<ClientProfile>,
    plans: List<ServicePlan>,
    onEditClient: (ClientProfile) -> Unit,
    onToggleBlock: (ClientProfile) -> Unit,
    onDeleteClient: (String) -> Unit,
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val filtered = clients.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.mobile.contains(searchQuery)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search client by name or mobile") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        filtered.forEach { c ->
            val plan = plans.firstOrNull { it.id == c.activePlanId }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = if (c.blocked) CrimsonContainer.copy(alpha = 0.35f) else PureWhite),
                border = BorderStroke(1.dp, if (c.blocked) CrimsonError.copy(alpha = 0.4f) else SoftBorder),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(c.name, style = MaterialTheme.typography.titleSmall)
                                if (c.blocked) {
                                    Spacer(Modifier.width(6.dp))
                                    Surface(shape = RoundedCornerShape(10.dp), color = CrimsonError) {
                                        Text("BLOCKED", fontSize = 9.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Text("+91 ${c.mobile}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Text(
                                "Plan: ${plan?.title ?: "None"} • Visits: ${c.totalVisits}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepGold,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        IconButton(
                            onClick = {
                                val msg = "Hello ${c.name}, greetings from ${salonSettings.salonName}!"
                                safeLaunchExternalUri(
                                    context = context,
                                    uri = buildWhatsAppUri(c.mobile, msg),
                                    unavailableMessage = "WhatsApp is not installed on this device.",
                                )
                            },
                            modifier = Modifier.background(WhatsAppGreen.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                        ) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "WhatsApp client", tint = Color(0xFF065F46))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onEditClient(c) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("Edit / Plan", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { onToggleBlock(c) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberContainer, contentColor = Color(0xFF78350F)),
                        ) {
                            Icon(Icons.Default.Block, contentDescription = "Block toggle", modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (c.blocked) "Unblock" else "Block", fontSize = 11.sp)
                        }
                        IconButton(
                            onClick = { onDeleteClient(c.id) },
                            modifier = Modifier.background(CrimsonContainer, RoundedCornerShape(10.dp)),
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete client", tint = CrimsonError, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerSettingsContent(
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
    ownerVault: OwnerVault? = null,
    onSaveBrandSettings: (
        salonName: String,
        address: String,
        mobile: String,
        openTime: String,
        closeTime: String,
        weeklyOffDay: Long?,
    ) -> Unit,
    onAddHoliday: (
        type: String,
        startDate: String,
        endDate: String,
        startTime: String,
        endTime: String,
        reason: String,
    ) -> Unit,
    onDeleteHoliday: (String) -> Unit,
    onUpdateAdminCredentials: (email: String, phone: String, password: String, pin: String) -> Unit = { _, _, _, _ -> },
    onSaveDownloadUrl: (String) -> Unit = {},
    onNotify: ((String) -> Unit)? = null,
) {
    var salonName by remember(salonSettings.salonName) { mutableStateOf(salonSettings.salonName) }
    var address by remember(salonSettings.address) { mutableStateOf(salonSettings.address) }
    var mobile by remember(salonSettings.mobile) { mutableStateOf(salonSettings.mobile) }
    var openTime by remember(salonSettings.openTime) { mutableStateOf(salonSettings.openTime) }
    var closeTime by remember(salonSettings.closeTime) { mutableStateOf(salonSettings.closeTime) }
    var weeklyOffDay by remember(salonSettings.weeklyOffDay) { mutableStateOf(salonSettings.weeklyOffDay) }
    var weeklyOffExpanded by remember { mutableStateOf(false) }

    var adminEmail by remember(ownerVault?.ownerEmail) { mutableStateOf(ownerVault?.ownerEmail ?: "") }
    var adminPhone by remember(ownerVault?.ownerPhone) { mutableStateOf(ownerVault?.ownerPhone ?: "") }
    var adminPassword by remember(ownerVault?.ownerPassword) { mutableStateOf(ownerVault?.ownerPassword ?: "") }
    var adminPin by remember(ownerVault?.ownerPin) { mutableStateOf(ownerVault?.ownerPin ?: "") }

    val today = remember { todayIso() }
    var holType by remember { mutableStateOf("full_day") }
    var holStart by remember { mutableStateOf(today) }
    var holEnd by remember { mutableStateOf(today) }
    var holStartTime by remember { mutableStateOf("13:00") }
    var holEndTime by remember { mutableStateOf("17:00") }
    var holReason by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // App Download Link & Scannable QR Code
        SalonQrPosterCard(
            salonSettings = salonSettings,
            isOwner = true,
            onSaveDownloadUrl = onSaveDownloadUrl,
            onNotify = onNotify,
        )

        // Brand & Business Hours
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SoftBorder),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SALON PROFILE & BUSINESS HOURS", style = MaterialTheme.typography.labelSmall, color = DeepGold)
                OutlinedTextField(
                    value = salonName,
                    onValueChange = { salonName = it },
                    label = { Text("Salon Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Shop Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
                    label = { Text("Official Mobile / WhatsApp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = openTime,
                        onValueChange = { openTime = it },
                        label = { Text("Open (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = closeTime,
                        onValueChange = { closeTime = it },
                        label = { Text("Close (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = weeklyOffExpanded,
                    onExpandedChange = { weeklyOffExpanded = !weeklyOffExpanded },
                ) {
                    val offLabel = SALON_WEEKDAYS.firstOrNull { it.value == weeklyOffDay }?.let { "Every ${it.label} Closed" }
                        ?: "Open All 7 Days"
                    OutlinedTextField(
                        value = offLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Recurring Weekly Off") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = weeklyOffExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = weeklyOffExpanded,
                        onDismissRequest = { weeklyOffExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Open All 7 Days") },
                            onClick = {
                                weeklyOffDay = null
                                weeklyOffExpanded = false
                            },
                        )
                        SALON_WEEKDAYS.forEach { w ->
                            DropdownMenuItem(
                                text = { Text("Every ${w.label} Closed") },
                                onClick = {
                                    weeklyOffDay = w.value
                                    weeklyOffExpanded = false
                                },
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onSaveBrandSettings(salonName, address, mobile, openTime, closeTime, weeklyOffDay)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_salon_settings_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                ) {
                    Text("Save & Sync Live Settings")
                }
            }
        }

        // Shop Holidays & Closures
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SoftBorder),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SHOP HOLIDAYS & EMERGENCY CLOSURES", style = MaterialTheme.typography.labelSmall, color = DeepGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = holType == "full_day",
                        onClick = { holType = "full_day" },
                        label = { Text("Full Day / Range") },
                    )
                    FilterChip(
                        selected = holType == "half_day",
                        onClick = { holType = "half_day" },
                        label = { Text("Half-Day / Hours") },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = holStart,
                        onValueChange = { holStart = it },
                        label = { Text("Start Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = holEnd,
                        onValueChange = { holEnd = it },
                        label = { Text("End Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (holType == "half_day") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = holStartTime,
                            onValueChange = { holStartTime = it },
                            label = { Text("From (HH:mm)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = holEndTime,
                            onValueChange = { holEndTime = it },
                            label = { Text("Till (HH:mm)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                OutlinedTextField(
                    value = holReason,
                    onValueChange = { holReason = it },
                    label = { Text("Holiday Reason (e.g. Diwali Holiday)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        onAddHoliday(holType, holStart, holEnd, holStartTime, holEndTime, holReason)
                        if (isValidIsoDate(holStart.trim()) && isValidIsoDate(holEnd.trim()) && holReason.isNotBlank()) {
                            holReason = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_shop_holiday_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = ObsidianBlack),
                ) {
                    Text("Block Dates & Sync Client App", fontWeight = FontWeight.Bold)
                }

                holidays.forEach { hol ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CrimsonContainer, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hol.reason, style = MaterialTheme.typography.titleSmall, color = CrimsonError)
                            val range = if (hol.startDate == hol.endDate) formatDisplayDate(hol.startDate)
                            else "${formatDisplayDate(hol.startDate)} – ${formatDisplayDate(hol.endDate)}"
                            val hours = if (hol.holidayType == "half_day") " (${formatTime12h(hol.startTime)}–${formatTime12h(hol.endTime)})" else ""
                            Text("$range$hours", style = MaterialTheme.typography.bodySmall, color = CrimsonError)
                        }
                        IconButton(onClick = { onDeleteHoliday(hol.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete holiday", tint = CrimsonError)
                        }
                    }
                }
            }
        }

        // Admin-Managed Owner Login Credentials
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SoftBorder),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ADMIN ACCESS & SECURITY PIN", style = MaterialTheme.typography.labelSmall, color = DeepGold)
                OutlinedTextField(
                    value = adminEmail,
                    onValueChange = { adminEmail = it },
                    label = { Text("Admin Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = adminPhone,
                    onValueChange = { adminPhone = it.filter { ch -> ch.isDigit() }.take(15) },
                    label = { Text("Admin Phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = adminPassword,
                        onValueChange = { adminPassword = it },
                        label = { Text("Admin Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.weight(1.4f),
                    )
                    OutlinedTextField(
                        value = adminPin,
                        onValueChange = { adminPin = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("2-Step PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.weight(1f),
                    )
                }
                Button(
                    onClick = { onUpdateAdminCredentials(adminEmail, adminPhone, adminPassword, adminPin) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                ) {
                    Text("Update Admin Credentials")
                }
            }
        }
    }
}
