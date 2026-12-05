package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Appointment
import com.example.data.SalonSeat
import com.example.data.SalonSettings
import com.example.data.ShopHoliday
import com.example.data.StaffStylist
import com.example.data.buildPhoneUri
import com.example.data.buildWhatsAppUri
import com.example.data.formatDisplayDate
import com.example.data.formatTime12h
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
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StylistPortalScreen(
    stylist: StaffStylist,
    salonSettings: SalonSettings,
    seats: List<SalonSeat>,
    holidays: List<ShopHoliday>,
    appointments: List<Appointment>,
    onToggleAvailability: () -> Unit,
    onAddLeaveDate: (String) -> Unit,
    onRemoveLeaveDate: (String) -> Unit,
    onAddBlockedWindow: (date: String, start: String, end: String, reason: String) -> Unit,
    onRemoveBlockedWindow: (String) -> Unit,
    onMarkAppointment: (Appointment, String) -> Unit,
    onSignOutPortal: () -> Unit,
) {
    var activeTab by remember { mutableStateOf("schedule") } // schedule | availability | profile
    if (activeTab != "schedule") {
        BackHandler { activeTab = "schedule" }
    }

    val context = LocalContext.current
    val today = remember { todayIso() }
    val assignedSeat = seats.firstOrNull { it.id == stylist.seatId }?.seatNumber ?: "Unassigned"
    val myAppointments = appointments.filter { it.stylistId == stylist.id }
    val upcomingHolidays = holidays.filter { it.endDate >= today }

    // Block form state
    var blockDate by remember { mutableStateOf(today) }
    var blockType by remember { mutableStateOf("window") } // window | full_day
    var blockStart by remember { mutableStateOf("13:00") }
    var blockEnd by remember { mutableStateOf("14:00") }
    var blockReason by remember { mutableStateOf("Lunch Break") }

    Scaffold(
        containerColor = CrispCream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBlack,
                    titleContentColor = CrispCream,
                ),
                title = {
                    Column {
                        Text(
                            text = "${salonSettings.salonName} • Staff Desk",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                        )
                        Text(
                            text = stylist.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispCream,
                        )
                    }
                },
                actions = {
                    Surface(
                        onClick = onToggleAvailability,
                        shape = RoundedCornerShape(20.dp),
                        color = if (stylist.available) EmeraldSuccess else CrimsonError,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("stylist_availability_chip"),
                    ) {
                        Text(
                            text = if (stylist.available) "Available" else "Not Available",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (stylist.available) ObsidianBlack else PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = ObsidianBlack,
                contentColor = LightGold,
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) {
                val items = listOf(
                    Triple("schedule", "Schedule", Icons.Default.CalendarMonth),
                    Triple("availability", "Availability", Icons.Default.Schedule),
                    Triple("profile", "Profile", Icons.Default.Person),
                )
                items.forEach { (id, label, icon) ->
                    NavigationBarItem(
                        selected = activeTab == id,
                        onClick = { activeTab = id },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ObsidianBlack,
                            selectedTextColor = LightGold,
                            indicatorColor = WarmGold,
                            unselectedIconColor = Color(0xFF9CA3AF),
                            unselectedTextColor = Color(0xFF9CA3AF),
                        ),
                        modifier = Modifier.testTag("stylist_nav_$id"),
                    )
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (activeTab == "schedule") {
                    if (upcomingHolidays.isNotEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = AmberContainer),
                                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = "Holiday alert",
                                            tint = AmberWarning,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Upcoming Shop Holidays",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFF78350F),
                                        )
                                    }
                                    upcomingHolidays.forEach { hol ->
                                        Text(
                                            text = "• ${formatDisplayDate(hol.startDate)}: ${hol.reason}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF92400E),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Assigned Appointments", style = MaterialTheme.typography.titleLarge)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = WarmGold.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = assignedSeat,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    if (myAppointments.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, SoftBorder),
                            ) {
                                Text(
                                    text = "No appointments assigned yet.",
                                    modifier = Modifier.padding(24.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray,
                                )
                            }
                        }
                    } else {
                        items(myAppointments, key = { it.id }) { apt ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, SoftBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Column {
                                            Text(apt.clientName, style = MaterialTheme.typography.titleMedium)
                                            Text(apt.serviceName, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }
                                        StatusBadge(apt.status)
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(CrispCream, RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${formatDisplayDate(apt.appointmentDate)} • ${formatTime12h(apt.timeSlot)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = apt.seatNumber,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepGold,
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                safeLaunchExternalUri(
                                                    context = context,
                                                    uri = buildPhoneUri(apt.clientMobile),
                                                    action = Intent.ACTION_DIAL,
                                                    unavailableMessage = "Phone dialer is not available on this device.",
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = "Call client", modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Call", fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = {
                                                val msg = "Hi ${apt.clientName}, reminder for your ${apt.serviceName} at ${salonSettings.salonName} on ${formatDisplayDate(apt.appointmentDate)} at ${formatTime12h(apt.timeSlot)}."
                                                safeLaunchExternalUri(
                                                    context = context,
                                                    uri = buildWhatsAppUri(apt.clientMobile, msg),
                                                    unavailableMessage = "WhatsApp is not installed on this device.",
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = WhatsAppGreen.copy(alpha = 0.18f),
                                                contentColor = Color(0xFF065F46),
                                            ),
                                        ) {
                                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "WhatsApp client", modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("WhatsApp", fontSize = 12.sp)
                                        }
                                    }

                                    if (apt.status == "booked") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onMarkAppointment(apt, "completed") },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = ObsidianBlack,
                                                    contentColor = LightGold,
                                                ),
                                            ) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = "Complete", modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Complete", fontSize = 12.sp)
                                            }
                                            Button(
                                                onClick = { onMarkAppointment(apt, "cancelled") },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = CrimsonContainer,
                                                    contentColor = CrimsonError,
                                                ),
                                            ) {
                                                Icon(Icons.Default.Close, contentDescription = "Cancel", modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Cancel", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (activeTab == "availability") {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, SoftBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Live Floor Status", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Syncs immediately with Client & Owner views",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray,
                                    )
                                }
                                Button(
                                    onClick = onToggleAvailability,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (stylist.available) EmeraldContainer else CrimsonContainer,
                                        contentColor = if (stylist.available) EmeraldSuccess else CrimsonError,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text(if (stylist.available) "Available" else "Not Available")
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, SoftBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("Block Break Window or Personal Leave", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = blockType == "window",
                                        onClick = { blockType = "window" },
                                        label = { Text("Time Break") },
                                    )
                                    FilterChip(
                                        selected = blockType == "full_day",
                                        onClick = { blockType = "full_day" },
                                        label = { Text("Full Day Leave") },
                                    )
                                }
                                OutlinedTextField(
                                    value = blockDate,
                                    onValueChange = { blockDate = it },
                                    label = { Text("Date (YYYY-MM-DD)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (blockType == "window") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = blockStart,
                                            onValueChange = { blockStart = it },
                                            label = { Text("From (HH:mm)") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                        OutlinedTextField(
                                            value = blockEnd,
                                            onValueChange = { blockEnd = it },
                                            label = { Text("To (HH:mm)") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    OutlinedTextField(
                                        value = blockReason,
                                        onValueChange = { blockReason = it },
                                        label = { Text("Reason") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (blockType == "full_day") {
                                            onAddLeaveDate(blockDate)
                                        } else {
                                            onAddBlockedWindow(blockDate, blockStart, blockEnd, blockReason)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WarmGold,
                                        contentColor = ObsidianBlack,
                                    ),
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add block", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save Availability Block")
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, SoftBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Your Blocked Dates & Breaks", style = MaterialTheme.typography.titleMedium)
                                if (stylist.leaveDates.isEmpty() && stylist.blockedWindows.isEmpty()) {
                                    Text("No leave dates or breaks scheduled.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                stylist.leaveDates.forEach { d ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(CrimsonContainer, RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            "Full Day Leave: ${formatDisplayDate(d)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrimsonError,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        IconButton(onClick = { onRemoveLeaveDate(d) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove leave", tint = CrimsonError)
                                        }
                                    }
                                }
                                stylist.blockedWindows.forEach { win ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(AmberContainer, RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column {
                                            Text(
                                                "${formatDisplayDate(win.date)} (${formatTime12h(win.startTime)}–${formatTime12h(win.endTime)})",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(win.reason, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                        }
                                        IconButton(onClick = { onRemoveBlockedWindow(win.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Remove block", tint = CrimsonError)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = ObsidianBlack),
                            border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.35f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(stylist.staffCode, style = MaterialTheme.typography.labelLarge, color = WarmGold)
                                Text(stylist.fullName, style = MaterialTheme.typography.headlineSmall, color = CrispCream)
                                Text("${stylist.role} • $assignedSeat", style = MaterialTheme.typography.bodyMedium, color = LightGold)
                                Text("Specialty: ${stylist.specialty}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8B8BE))
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onSignOutPortal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("stylist_sign_out_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.4f)),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = CrimsonError)
                            Spacer(Modifier.width(8.dp))
                            Text("Sign Out of Staff Desk", color = CrimsonError, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bg, fg) = when (status) {
        "completed" -> EmeraldContainer to EmeraldSuccess
        "cancelled" -> CrimsonContainer to CrimsonError
        else -> AmberContainer to AmberWarning
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
    ) {
        Text(
            text = status.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
