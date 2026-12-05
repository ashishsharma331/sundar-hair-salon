package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Loyalty
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Appointment
import com.example.data.ClientProfile
import com.example.data.OwnerVault
import com.example.data.PromoOffer
import com.example.data.SalonSeat
import com.example.data.SalonSettings
import com.example.data.ServicePlan
import com.example.data.ShopHoliday
import com.example.data.StaffCredential
import com.example.data.StaffStylist
import com.example.data.buildPhoneUri
import com.example.data.buildWhatsAppUri
import com.example.data.formatDisplayDate
import com.example.data.formatTime12h
import com.example.data.getAppointmentHolidayImpact
import com.example.data.getShopDayStatus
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerPortalScreen(
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
    seats: List<SalonSeat>,
    staffStylists: List<StaffStylist>,
    staffCredentials: List<StaffCredential>,
    plans: List<ServicePlan>,
    offers: List<PromoOffer>,
    clients: List<ClientProfile>,
    appointments: List<Appointment>,
    ownerVault: OwnerVault? = null,
    onUpdateSalonSettings: (String, String, String, String, String, Long?) -> Unit,
    onUpdateAdminCredentials: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onAddHoliday: (String, String, String, String, String, String) -> Unit,
    onDeleteHoliday: (String) -> Unit,
    onSaveSeat: (String?, String, String) -> Unit,
    onAssignSeatAllocation: (SalonSeat, String?, String?) -> Unit,
    onDeleteSeat: (String) -> Unit,
    onSaveStaff: (String?, String, String, String, String, String, String) -> Unit,
    onToggleStaffAvailability: (StaffStylist) -> Unit,
    onAddStaffLeave: (StaffStylist, String) -> Unit,
    onRemoveStaffLeave: (StaffStylist, String) -> Unit,
    onDeleteStaff: (String) -> Unit,
    onSaveOffer: (String?, String, String, String, String) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onSavePlan: (String?, String, String, Long, String, String, Boolean) -> Unit,
    onTogglePlanActive: (ServicePlan) -> Unit,
    onDeletePlan: (String) -> Unit,
    onUpdateClient: (String, String, String, String?, String?, Boolean, Boolean) -> Unit,
    onUpdateMemberPlanExpiry: (ClientProfile, String?, String?, Boolean) -> Unit,
    onMarkMemberExpired: (ClientProfile, Boolean) -> Unit,
    onRenewMemberPlan: (ClientProfile) -> Unit,
    onDeleteClient: (String) -> Unit,
    onMarkAppointment: (Appointment, String) -> Unit,
    onUpdateAppointmentAllocation: (Appointment, String, String, StaffStylist?, String, ServicePlan?) -> Unit,
    onUpdateAppDownloadUrl: (String) -> Unit = {},
    onNotify: ((String) -> Unit)? = null,
    onSignOutPortal: () -> Unit,
) {
    var activeTab by remember { mutableStateOf("calendar") } // calendar | floor | plans | members | clients | offers | settings
    if (activeTab != "calendar") {
        BackHandler { activeTab = "calendar" }
    }

    // Dialog states
    var showQrShareDialog by remember { mutableStateOf(false) }
    var showStaffDialog by remember { mutableStateOf(false) }
    var editingStaff by remember { mutableStateOf<StaffStylist?>(null) }
    var deletingStaff by remember { mutableStateOf<StaffStylist?>(null) }
    var leaveStaffId by remember { mutableStateOf<String?>(null) }
    var allocatingSeat by remember { mutableStateOf<SalonSeat?>(null) }
    var rescheduleApt by remember { mutableStateOf<Appointment?>(null) }
    var editingClient by remember { mutableStateOf<ClientProfile?>(null) }
    var broadcastState by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showPlanDialog by remember { mutableStateOf(false) }
    var planDialogDefaultCategory by remember { mutableStateOf("Membership Plan") }
    var editingPlan by remember { mutableStateOf<ServicePlan?>(null) }
    var deletingPlan by remember { mutableStateOf<ServicePlan?>(null) }
    var showMemberExpiryDialog by remember { mutableStateOf(false) }
    var editingMemberClient by remember { mutableStateOf<ClientProfile?>(null) }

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
                            text = "OWNER COMMAND CENTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            letterSpacing = 1.2.sp,
                        )
                        Text(
                            text = salonSettings.salonName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showQrShareDialog = true },
                        modifier = Modifier.testTag("owner_nav_qr"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = "App Download Link & QR Code",
                            tint = WarmGold,
                        )
                    }
                    IconButton(
                        onClick = { activeTab = "offers" },
                        modifier = Modifier
                            .background(
                                if (activeTab == "offers") WarmGold else Color.Transparent,
                                CircleShape,
                            )
                            .testTag("owner_nav_offers"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = "Offers & WhatsApp",
                            tint = if (activeTab == "offers") ObsidianBlack else WarmGold,
                        )
                    }
                    IconButton(
                        onClick = { activeTab = "settings" },
                        modifier = Modifier
                            .background(
                                if (activeTab == "settings") WarmGold else Color.Transparent,
                                CircleShape,
                            )
                            .testTag("owner_nav_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Salon Settings & Holidays",
                            tint = if (activeTab == "settings") ObsidianBlack else CrispCream,
                        )
                    }
                    Surface(
                        onClick = onSignOutPortal,
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1F1F23),
                        border = BorderStroke(1.dp, Color(0xFF333339)),
                        modifier = Modifier
                            .padding(end = 10.dp, start = 4.dp)
                            .testTag("owner_exit_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Exit Owner Portal",
                                tint = CrispCream,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Exit", style = MaterialTheme.typography.labelSmall, color = CrispCream)
                        }
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = ObsidianBlack,
                contentColor = WarmGold,
            ) {
                val navItems = listOf(
                    Triple("calendar", "Calendar", Icons.Default.CalendarMonth),
                    Triple("floor", "Floor", Icons.Default.Groups),
                    Triple("plans", "Plans", Icons.Default.CardMembership),
                    Triple("members", "Members", Icons.Default.Loyalty),
                    Triple("clients", "Clients", Icons.Default.People),
                )
                navItems.forEach { (key, label, icon) ->
                    NavigationBarItem(
                        selected = activeTab == key,
                        onClick = { activeTab = key },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ObsidianBlack,
                            selectedTextColor = WarmGold,
                            indicatorColor = WarmGold,
                            unselectedIconColor = Color(0xFF9CA3AF),
                            unselectedTextColor = Color(0xFF9CA3AF),
                        ),
                        modifier = Modifier.testTag("owner_nav_$key"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    when (activeTab) {
                        "calendar" -> OwnerCalendarTabContent(
                            salonSettings = salonSettings,
                            holidays = holidays,
                            appointments = appointments,
                            onMarkAppointment = onMarkAppointment,
                            onOpenReschedule = { rescheduleApt = it },
                        )
                        "floor" -> OwnerFloorContent(
                            staffStylists = staffStylists,
                            staffCredentials = staffCredentials,
                            seats = seats,
                            onAddStaffClick = {
                                editingStaff = null
                                showStaffDialog = true
                            },
                            onEditStaffClick = {
                                editingStaff = it
                                showStaffDialog = true
                            },
                            onToggleStaffAvailability = onToggleStaffAvailability,
                            onOpenLeaveModal = { leaveStaffId = it.id },
                            onDeleteStaffClick = { deletingStaff = it },
                            onSaveSeat = onSaveSeat,
                            onAllotSeatClick = { allocatingSeat = it },
                            onDeleteSeat = onDeleteSeat,
                        )
                        "plans" -> OwnerPlansContent(
                            plans = plans,
                            onAddPlanClick = { defaultCat ->
                                editingPlan = null
                                planDialogDefaultCategory = defaultCat
                                showPlanDialog = true
                            },
                            onEditPlanClick = { plan ->
                                editingPlan = plan
                                planDialogDefaultCategory = plan.category
                                showPlanDialog = true
                            },
                            onTogglePlanActive = onTogglePlanActive,
                            onDeletePlanClick = { deletingPlan = it },
                        )
                        "members" -> OwnerMembersContent(
                            salonSettings = salonSettings,
                            clients = clients,
                            plans = plans,
                            onAssignMemberClick = {
                                editingMemberClient = null
                                showMemberExpiryDialog = true
                            },
                            onEditMemberExpiryClick = { member ->
                                editingMemberClient = member
                                showMemberExpiryDialog = true
                            },
                            onMarkMemberExpired = onMarkMemberExpired,
                            onRenewMemberPlan = onRenewMemberPlan,
                        )
                        "offers" -> OwnerOffersContent(
                            salonSettings = salonSettings,
                            offers = offers,
                            holidays = holidays,
                            activeClientsCount = clients.count { !it.blocked },
                            onSaveOffer = onSaveOffer,
                            onDeleteOffer = onDeleteOffer,
                            onOpenBroadcast = { t, msg -> broadcastState = t to msg },
                        )
                        "clients" -> OwnerClientsContent(
                            salonSettings = salonSettings,
                            clients = clients,
                            plans = plans,
                            onEditClient = { editingClient = it },
                            onToggleBlock = { c ->
                                onUpdateClient(c.id, c.name, c.mobile, c.activePlanId, c.planExpiryDate, c.planExpired, !c.blocked)
                            },
                            onDeleteClient = onDeleteClient,
                        )
                        "settings" -> OwnerSettingsContent(
                            salonSettings = salonSettings,
                            holidays = holidays,
                            ownerVault = ownerVault,
                            onSaveBrandSettings = onUpdateSalonSettings,
                            onAddHoliday = onAddHoliday,
                            onDeleteHoliday = onDeleteHoliday,
                            onUpdateAdminCredentials = onUpdateAdminCredentials,
                            onSaveDownloadUrl = onUpdateAppDownloadUrl,
                            onNotify = onNotify,
                        )
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showStaffDialog) {
        val currentCred = editingStaff?.let { st ->
            staffCredentials.firstOrNull { it.staffId == st.id }
        }
        StaffEditorDialog(
            initialStaff = editingStaff,
            initialCredential = currentCred,
            seats = seats,
            onDismiss = {
                showStaffDialog = false
                editingStaff = null
            },
            onSave = { name, mobile, role, specialty, seatId, pin ->
                onSaveStaff(editingStaff?.id, name, mobile, role, specialty, seatId, pin)
                showStaffDialog = false
                editingStaff = null
            },
        )
    }

    deletingStaff?.let { st ->
        ConfirmDeleteStaffDialog(
            staff = st,
            onDismiss = { deletingStaff = null },
            onConfirm = {
                onDeleteStaff(st.id)
                deletingStaff = null
            },
        )
    }

    leaveStaffId?.let { id ->
        staffStylists.firstOrNull { it.id == id }?.let { st ->
            StaffLeaveManagerDialog(
                staff = st,
                onAddLeave = { d -> onAddStaffLeave(st, d) },
                onRemoveLeave = { d -> onRemoveStaffLeave(st, d) },
                onDismiss = { leaveStaffId = null },
            )
        }
    }

    allocatingSeat?.let { seat ->
        SeatAllocationDialog(
            seat = seat,
            staffStylists = staffStylists,
            onDismiss = { allocatingSeat = null },
            onSave = { targetStylistId, updatedSpecialty ->
                onAssignSeatAllocation(seat, targetStylistId, updatedSpecialty)
                allocatingSeat = null
            },
        )
    }

    rescheduleApt?.let { apt ->
        OwnerRescheduleDialog(
            appointment = apt,
            staffStylists = staffStylists,
            seats = seats,
            plans = plans,
            onDismiss = { rescheduleApt = null },
            onConfirm = { newDate, newTime, stylist, seatNum, plan ->
                onUpdateAppointmentAllocation(apt, newDate, newTime, stylist, seatNum, plan)
                rescheduleApt = null
            },
        )
    }

    editingClient?.let { client ->
        EditClientDialog(
            client = client,
            plans = plans,
            onDismiss = { editingClient = null },
            onSave = { name, mobile, planId, expiryDate, planExpired, blocked ->
                onUpdateClient(client.id, name, mobile, planId, expiryDate, planExpired, blocked)
                editingClient = null
            },
        )
    }

    if (showPlanDialog) {
        ServicePlanEditorDialog(
            initialPlan = editingPlan,
            defaultCategory = planDialogDefaultCategory,
            onDismiss = {
                showPlanDialog = false
                editingPlan = null
            },
            onSave = { title, category, durationMins, priceLabel, description, active ->
                onSavePlan(editingPlan?.id, title, category, durationMins, priceLabel, description, active)
                showPlanDialog = false
                editingPlan = null
            },
        )
    }

    deletingPlan?.let { pl ->
        ConfirmDeletePlanDialog(
            plan = pl,
            onDismiss = { deletingPlan = null },
            onConfirm = {
                onDeletePlan(pl.id)
                deletingPlan = null
            },
        )
    }

    if (showMemberExpiryDialog) {
        MemberExpiryEditorDialog(
            targetClient = editingMemberClient,
            clients = clients,
            plans = plans,
            onDismiss = {
                showMemberExpiryDialog = false
                editingMemberClient = null
            },
            onSave = { target, planId, expiryDate, expired ->
                onUpdateMemberPlanExpiry(target, planId, expiryDate, expired)
                showMemberExpiryDialog = false
                editingMemberClient = null
            },
        )
    }

    broadcastState?.let { (title, message) ->
        WhatsAppBroadcastDialog(
            title = title,
            initialMessage = message,
            clients = clients.filter { !it.blocked },
            onDismiss = { broadcastState = null },
        )
    }

    if (showQrShareDialog) {
        SalonQrShareDialog(
            salonSettings = salonSettings,
            isOwner = true,
            onSaveDownloadUrl = onUpdateAppDownloadUrl,
            onNotify = onNotify,
            onDismiss = { showQrShareDialog = false },
        )
    }
}

@Composable
private fun OwnerCalendarTabContent(
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
    appointments: List<Appointment>,
    onMarkAppointment: (Appointment, String) -> Unit,
    onOpenReschedule: (Appointment) -> Unit,
) {
    val context = LocalContext.current
    val initialToday = remember { todayIso() }
    var selectedDate by remember { mutableStateOf(initialToday) }

    val initCal = remember { Calendar.getInstance() }
    var calYear by remember { mutableIntStateOf(initCal.get(Calendar.YEAR)) }
    var calMonth by remember { mutableIntStateOf(initCal.get(Calendar.MONTH)) }

    val impactedAppointments = remember(appointments, salonSettings, holidays) {
        appointments.mapNotNull { apt ->
            getAppointmentHolidayImpact(apt, salonSettings, holidays)?.let { reason ->
                apt to reason
            }
        }
    }

    val dayStatus = getShopDayStatus(selectedDate, salonSettings, holidays)
    val dayAppointments = remember(appointments, selectedDate) {
        appointments.filter { it.appointmentDate == selectedDate }.sortedBy { it.timeSlot }
    }
    val bookedCount = dayAppointments.count { it.status == "booked" }
    val completedCount = dayAppointments.count { it.status == "completed" }
    val cancelledCount = dayAppointments.count { it.status == "cancelled" }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Flagged Holiday-Impacted Appointments
        if (impactedAppointments.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CrimsonContainer),
                border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.45f)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Flagged appointments",
                            tint = CrimsonError,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Holiday-Impacted Bookings (${impactedAppointments.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrimsonError,
                        )
                    }
                    impactedAppointments.forEach { (apt, reason) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.25f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "${apt.clientName} • ${formatDisplayDate(apt.appointmentDate)} ${formatTime12h(apt.timeSlot)}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Conflict: $reason",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonError,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val msg = "Namaste ${apt.clientName}, ${salonSettings.salonName} will be closed on ${formatDisplayDate(apt.appointmentDate)} ($reason). Please let us know your preferred time to reschedule your ${apt.serviceName}."
                                            safeLaunchExternalUri(
                                                context = context,
                                                uri = buildWhatsAppUri(apt.clientMobile, msg),
                                                unavailableMessage = "WhatsApp is not installed on this device.",
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = WhatsAppGreen,
                                            contentColor = ObsidianBlack,
                                        ),
                                    ) {
                                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Notify", modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("WhatsApp Notify", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenReschedule(apt) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Text("Reschedule", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Month Calendar
        val monthCal = remember(calYear, calMonth) {
            Calendar.getInstance().apply {
                set(Calendar.YEAR, calYear)
                set(Calendar.MONTH, calMonth)
                set(Calendar.DAY_OF_MONTH, 1)
            }
        }
        val monthLabel = remember(calYear, calMonth) {
            SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(monthCal.time)
        }
        val firstDayOffset = remember(calYear, calMonth) {
            monthCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        }
        val daysInMonth = remember(calYear, calMonth) {
            monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SoftBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        if (calMonth == 0) {
                            calMonth = 11
                            calYear -= 1
                        } else {
                            calMonth -= 1
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Text(monthLabel, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = {
                        if (calMonth == 11) {
                            calMonth = 0
                            calYear += 1
                        } else {
                            calMonth += 1
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }

                // Weekday headers
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { wd ->
                        Text(
                            text = wd,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                        )
                    }
                }

                // Calendar cells (rows of 7)
                val totalCells = firstDayOffset + daysInMonth
                val rowCount = (totalCells + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (r in 0 until rowCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - firstDayOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val dateIso = String.format(
                                        Locale.US,
                                        "%04d-%02d-%02d",
                                        calYear,
                                        calMonth + 1,
                                        dayNum,
                                    )
                                    val isSelected = selectedDate == dateIso
                                    val isToday = dateIso == initialToday
                                    val status = getShopDayStatus(dateIso, salonSettings, holidays)
                                    val hasBookings = appointments.any {
                                        it.appointmentDate == dateIso && it.status != "cancelled"
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSelected -> ObsidianBlack
                                                    status.isFullClosed -> CrimsonContainer
                                                    isToday -> WarmSand
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .then(
                                                if (isToday && !isSelected) {
                                                    Modifier.border(1.dp, WarmGold, RoundedCornerShape(10.dp))
                                                } else Modifier
                                            )
                                            .clickable { selectedDate = dateIso },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum.toString(),
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    isSelected -> LightGold
                                                    status.isFullClosed -> CrimsonError
                                                    else -> ObsidianBlack
                                                },
                                            )
                                            if (status.isFullClosed || hasBookings) {
                                                Spacer(Modifier.height(2.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    if (status.isFullClosed) {
                                                        Box(
                                                            Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(CrimsonError)
                                                        )
                                                    }
                                                    if (hasBookings) {
                                                        Box(
                                                            Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(WarmGold)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f).height(44.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Status + Daily Counts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(formatDisplayDate(selectedDate), style = MaterialTheme.typography.titleMedium)
            if (dayStatus.isFullClosed) {
                Surface(shape = RoundedCornerShape(14.dp), color = CrimsonContainer) {
                    Text(
                        text = "Closed: ${dayStatus.reason}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonError,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            } else if (dayStatus.halfDayClosures.isNotEmpty()) {
                Surface(shape = RoundedCornerShape(14.dp), color = AmberContainer) {
                    Text(
                        text = "Half-Day Closure",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF78350F),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DailyCountCard("Booked", bookedCount, AmberContainer, Color(0xFF78350F), Modifier.weight(1f))
            DailyCountCard("Completed", completedCount, EmeraldContainer, EmeraldSuccess, Modifier.weight(1f))
            DailyCountCard("Cancelled", cancelledCount, CrimsonContainer, CrimsonError, Modifier.weight(1f))
        }

        // Day Appointments List
        if (dayAppointments.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SoftBorder),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("No appointments scheduled for this date.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            dayAppointments.forEach { apt ->
                val badgeBg = when (apt.status) {
                    "completed" -> EmeraldContainer
                    "cancelled" -> CrimsonContainer
                    else -> AmberContainer
                }
                val badgeText = when (apt.status) {
                    "completed" -> EmeraldSuccess
                    "cancelled" -> CrimsonError
                    else -> Color(0xFF78350F)
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SoftBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(apt.clientName, style = MaterialTheme.typography.titleSmall)
                                Text("+91 ${apt.clientMobile}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Text(apt.serviceName, style = MaterialTheme.typography.bodyMedium, color = DeepGold, fontWeight = FontWeight.SemiBold)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(shape = RoundedCornerShape(16.dp), color = badgeBg) {
                                    Text(
                                        text = apt.status.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = {
                                            safeLaunchExternalUri(
                                                context = context,
                                                uri = buildPhoneUri(apt.clientMobile),
                                                action = Intent.ACTION_DIAL,
                                                unavailableMessage = "Phone dialer is not available on this device.",
                                            )
                                        },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(WarmSand, RoundedCornerShape(10.dp)),
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = "Call client", tint = ObsidianBlack, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            val msg = "Namaste ${apt.clientName}, reminder for your ${apt.serviceName} at ${salonSettings.salonName} on ${formatDisplayDate(apt.appointmentDate)} at ${formatTime12h(apt.timeSlot)}."
                                            safeLaunchExternalUri(
                                                context = context,
                                                uri = buildWhatsAppUri(apt.clientMobile, msg),
                                                unavailableMessage = "WhatsApp is not installed on this device.",
                                            )
                                        },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(WhatsAppGreen.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                                    ) {
                                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "WhatsApp client", tint = Color(0xFF065F46), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(WarmSand, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = DeepGold, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(formatTime12h(apt.timeSlot), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Text("${apt.stylistName} • ${apt.seatNumber}", fontSize = 12.sp, color = Color.DarkGray)
                        }

                        if (apt.status == "booked") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onMarkAppointment(apt, "completed") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Complete", modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Complete", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { onOpenReschedule(apt) },
                                    modifier = Modifier.testTag("reassign_apt_${apt.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text("Seat / Style", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { onMarkAppointment(apt, "cancelled") },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                                    border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.5f)),
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancel", modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyCountCard(
    label: String,
    count: Int,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = fgColor,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
            )
        }
    }
}
