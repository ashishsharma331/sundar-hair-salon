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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Appointment
import com.example.data.BookedSlot
import com.example.data.ClientProfile
import com.example.data.MemberPlanStatus
import com.example.data.PromoOffer
import com.example.data.SalonSeat
import com.example.data.SalonSettings
import com.example.data.ServicePlan
import com.example.data.ShopHoliday
import com.example.data.StaffStylist
import com.example.data.buildMapsUri
import com.example.data.buildPhoneUri
import com.example.data.buildWhatsAppUri
import com.example.data.formatDisplayDate
import com.example.data.formatTime12h
import com.example.data.getMemberPlanStatus
import com.example.data.safeLaunchExternalUri
import com.example.data.todayIso
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CharcoalSurface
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientPortalScreen(
    client: ClientProfile,
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
    offers: List<PromoOffer>,
    plans: List<ServicePlan>,
    staffStylists: List<StaffStylist>,
    seats: List<SalonSeat>,
    appointments: List<Appointment>,
    bookedSlots: List<BookedSlot>,
    onBookAppointment: (
        stylist: StaffStylist,
        seatNumber: String,
        plan: ServicePlan,
        date: String,
        slot: String,
        onBooked: (Appointment) -> Unit,
    ) -> Unit,
    onCancelAppointment: (Appointment) -> Unit,
    onRescheduleAppointment: (appointmentId: String, newDate: String, newSlot: String) -> Unit,
    onNotify: ((String) -> Unit)? = null,
    onSignOutPortal: () -> Unit,
) {
    var activeTab by remember { mutableStateOf("home") } // home | book | bookings | profile
    if (activeTab != "home") {
        BackHandler { activeTab = "home" }
    }

    val context = LocalContext.current
    val today = remember { todayIso() }
    val upcomingHolidays = holidays.filter { it.endDate >= today }
    val activeOffers = offers.filter { it.active }
    val activePlans = remember(plans) {
        plans.filter { it.active }
            .sortedWith(compareBy<ServicePlan> { if (it.category == "Individual Service") 0 else 1 }.thenBy { it.title })
    }
    val myAppointments = appointments.filter { it.clientId == client.id }
    val activePlan = plans.firstOrNull { it.id == client.activePlanId }
    val memberStatus = getMemberPlanStatus(client, today)

    // Booking flow & share dialog state
    var showQrShareDialog by remember { mutableStateOf(false) }
    var selectedPlan by remember { mutableStateOf<ServicePlan?>(null) }
    var selectedStylistId by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(today) }
    var selectedSlot by remember { mutableStateOf("") }
    var confirmedTicket by remember { mutableStateOf<Appointment?>(null) }
    var rescheduleTarget by remember { mutableStateOf<Appointment?>(null) }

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
                            text = salonSettings.salonName.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispCream,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Salon address",
                                tint = WarmGold,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = salonSettings.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmGold,
                                maxLines = 1,
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WarmGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.45f)),
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Text(
                            text = "Hi, ${client.name.substringBefore(" ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LightGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                    Triple("home", "Home", Icons.Default.Home),
                    Triple("book", "Book", Icons.Default.CalendarToday),
                    Triple("bookings", "Bookings", Icons.Default.ConfirmationNumber),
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
                        modifier = Modifier.testTag("client_nav_$id"),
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                when (activeTab) {
                    "home" -> {
                        // Hero Banner
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(1.dp, WarmGold.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_salon_hero_1796371887150),
                                    contentDescription = "Salon interior",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(ObsidianBlack.copy(alpha = 0.9f), Color.Transparent)
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "ZERO-FEE CHAIR BOOKING",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmGold,
                                    )
                                    Text(
                                        text = salonSettings.salonName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = CrispCream,
                                    )
                                    Button(
                                        onClick = { activeTab = "book" },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = WarmGold,
                                            contentColor = ObsidianBlack,
                                        ),
                                        modifier = Modifier.testTag("hero_book_now_button"),
                                    ) {
                                        Text("Book Free Slot", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Upcoming Holiday Alerts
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
                                                contentDescription = "Closure alert",
                                                tint = AmberWarning,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "UPCOMING SHOP CLOSURE NOTICE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF78350F),
                                            )
                                        }
                                        upcomingHolidays.forEach { hol ->
                                            val dateTxt = if (hol.startDate == hol.endDate) {
                                                formatDisplayDate(hol.startDate)
                                            } else {
                                                "${formatDisplayDate(hol.startDate)} – ${formatDisplayDate(hol.endDate)}"
                                            }
                                            val timeTxt = if (hol.holidayType == "half_day") {
                                                " (${formatTime12h(hol.startTime)}–${formatTime12h(hol.endTime)})"
                                            } else ""
                                            Text(
                                                text = "$dateTxt$timeTxt • ${hol.reason}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF92400E),
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Offers & Schemes
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Spa, contentDescription = "Offers", tint = DeepGold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("ACTIVE OFFERS & SCHEMES", style = MaterialTheme.typography.labelLarge)
                                }
                                if (activeOffers.isEmpty()) {
                                    Text("No active offers right now.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                } else {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(activeOffers, key = { it.id }) { offer ->
                                            Card(
                                                modifier = Modifier.width(268.dp),
                                                shape = RoundedCornerShape(20.dp),
                                                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                                                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.4f)),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(20.dp),
                                                        color = WarmGold,
                                                    ) {
                                                        Text(
                                                            text = offer.badge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ObsidianBlack,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                        )
                                                    }
                                                    Text(offer.title, style = MaterialTheme.typography.titleMedium, color = CrispCream)
                                                    Text(offer.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFD1D5DB))
                                                    TextButton(onClick = { activeTab = "book" }) {
                                                        Text("Book Now Free →", color = LightGold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Plans & Services
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("PLANS & SERVICES", style = MaterialTheme.typography.labelLarge)
                                TextButton(onClick = { activeTab = "book" }) {
                                    Text("Book Slot →", color = DeepGold)
                                }
                            }
                        }
                        items(activePlans, key = { it.id }) { plan ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, SoftBorder),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = WarmSand,
                                        ) {
                                            Text(
                                                text = plan.category.uppercase(),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.DarkGray,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(plan.title, style = MaterialTheme.typography.titleSmall)
                                        Text(plan.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 2)
                                        Text(plan.priceLabel, style = MaterialTheme.typography.labelLarge, color = DeepGold)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Button(
                                        onClick = {
                                            selectedPlan = plan
                                            selectedStylistId = ""
                                            selectedSlot = ""
                                            confirmedTicket = null
                                            activeTab = "book"
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                                    ) {
                                        Text("Book", fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        // Active Stylists
                        item {
                            Text("OUR STYLISTS", style = MaterialTheme.typography.labelLarge)
                        }
                        items(staffStylists, key = { it.id }) { st ->
                            val seatNum = seats.firstOrNull { it.id == st.seatId }?.seatNumber ?: "Unassigned"
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PureWhite),
                                border = BorderStroke(1.dp, SoftBorder),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(ObsidianBlack),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = st.fullName.take(1),
                                                color = WarmGold,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(st.fullName, style = MaterialTheme.typography.titleSmall)
                                            Text("${st.role} • $seatNum", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                            Text(st.specialty, style = MaterialTheme.typography.bodySmall, color = DeepGold)
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (st.available) EmeraldContainer else CrimsonContainer,
                                    ) {
                                        Text(
                                            text = if (st.available) "Available" else "Busy / Off",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (st.available) EmeraldSuccess else CrimsonError,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Salon Info Card
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = ObsidianBlack),
                                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(salonSettings.salonName, style = MaterialTheme.typography.titleMedium, color = LightGold)
                                            Text(salonSettings.address, style = MaterialTheme.typography.bodySmall, color = Color(0xFFD1D5DB))
                                        }
                                        Icon(Icons.Default.ContentCut, contentDescription = "Salon", tint = WarmGold)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Schedule, contentDescription = "Hours", tint = WarmGold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "Open: ${formatTime12h(salonSettings.openTime)} – ${formatTime12h(salonSettings.closeTime)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFD1D5DB),
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                safeLaunchExternalUri(
                                                    context = context,
                                                    uri = buildPhoneUri(salonSettings.mobile),
                                                    action = Intent.ACTION_DIAL,
                                                    unavailableMessage = "Phone dialer is not available on this device.",
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = CharcoalSurface, contentColor = CrispCream),
                                        ) {
                                            Icon(Icons.Default.Call, contentDescription = "Call salon", tint = WarmGold, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Call", fontSize = 11.sp)
                                        }
                                        Button(
                                            onClick = {
                                                val msg = "Hello ${salonSettings.salonName}, I would like to inquire about an appointment."
                                                safeLaunchExternalUri(
                                                    context = context,
                                                    uri = buildWhatsAppUri(salonSettings.mobile, msg),
                                                    unavailableMessage = "WhatsApp is not installed on this device.",
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = ObsidianBlack),
                                        ) {
                                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "WhatsApp salon", modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = {
                                                safeLaunchExternalUri(
                                                    context = context,
                                                    uri = buildMapsUri(salonSettings.salonName, salonSettings.address),
                                                    unavailableMessage = "Maps or browser app is not available on this device.",
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = ObsidianBlack),
                                        ) {
                                            Icon(Icons.Default.Directions, contentDescription = "Directions", modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Map", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { showQrShareDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("home_share_qr_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.55f)),
                                    ) {
                                        Icon(Icons.Default.QrCode2, contentDescription = "Share App & QR Code", tint = WarmGold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Share App Download Link & QR Code", fontSize = 12.sp, color = LightGold)
                                    }
                                }
                            }
                        }
                    }

                    "book" -> {
                        item {
                            ClientBookFlowContent(
                                plans = plans,
                                staffStylists = staffStylists,
                                seats = seats,
                                salonSettings = salonSettings,
                                holidays = holidays,
                                bookedSlots = bookedSlots,
                                selectedPlan = selectedPlan,
                                onSelectPlan = { selectedPlan = it },
                                selectedStylistId = selectedStylistId,
                                onSelectStylist = {
                                    selectedStylistId = it
                                    selectedSlot = ""
                                },
                                selectedDate = selectedDate,
                                onSelectDate = {
                                    selectedDate = it
                                    selectedSlot = ""
                                },
                                selectedSlot = selectedSlot,
                                onSelectSlot = { selectedSlot = it },
                                confirmedTicket = confirmedTicket,
                                onConfirmBooking = {
                                    val st = staffStylists.firstOrNull { it.id == selectedStylistId } ?: return@ClientBookFlowContent
                                    val pl = selectedPlan ?: return@ClientBookFlowContent
                                    val seatNum = seats.firstOrNull { it.id == st.seatId }?.seatNumber ?: "Unassigned"
                                    onBookAppointment(st, seatNum, pl, selectedDate, selectedSlot) { ticket ->
                                        confirmedTicket = ticket
                                    }
                                },
                                onViewBookings = {
                                    confirmedTicket = null
                                    activeTab = "bookings"
                                },
                                onResetBooking = {
                                    confirmedTicket = null
                                    selectedSlot = ""
                                },
                            )
                        }
                    }

                    "bookings" -> {
                        item {
                            Text("My Appointments", style = MaterialTheme.typography.headlineSmall)
                        }
                        if (myAppointments.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                                    border = BorderStroke(1.dp, SoftBorder),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text("No appointments booked yet.", color = Color.Gray)
                                        Button(
                                            onClick = { activeTab = "book" },
                                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                                        ) {
                                            Text("Book Free Appointment")
                                        }
                                    }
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
                                        ) {
                                            Column {
                                                Text(apt.serviceName, style = MaterialTheme.typography.titleSmall)
                                                Text("${apt.stylistName} • ${apt.seatNumber}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                            }
                                            StatusBadge(apt.status)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(CrispCream, RoundedCornerShape(10.dp))
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(formatDisplayDate(apt.appointmentDate), style = MaterialTheme.typography.bodySmall)
                                            Text(formatTime12h(apt.timeSlot), style = MaterialTheme.typography.labelLarge, color = DeepGold)
                                        }
                                        if (apt.status == "booked") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(
                                                    onClick = { rescheduleTarget = apt },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, WarmGold),
                                                ) {
                                                    Icon(Icons.Default.Refresh, contentDescription = "Reschedule", tint = DeepGold, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Reschedule", fontSize = 12.sp)
                                                }
                                                Button(
                                                    onClick = { onCancelAppointment(apt) },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonContainer, contentColor = CrimsonError),
                                                ) {
                                                    Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = ObsidianBlack),
                                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(WarmGold),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = client.name.take(1),
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = ObsidianBlack,
                                            )
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column {
                                            Text(client.name, style = MaterialTheme.typography.titleLarge, color = CrispCream)
                                            Text("+91 ${client.mobile}", style = MaterialTheme.typography.bodySmall, color = WarmGold)
                                        }
                                    }
                                    HorizontalDivider(color = Color(0xFF2E2E32))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column {
                                            Text("Total Visits", style = MaterialTheme.typography.bodySmall, color = Color(0xFF9CA3AF))
                                            Text("${client.totalVisits}", style = MaterialTheme.typography.headlineSmall, color = LightGold)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Membership Plan", style = MaterialTheme.typography.bodySmall, color = Color(0xFF9CA3AF))
                                            Text(
                                                activePlan?.title ?: "Pay-Per-Visit",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = CrispCream,
                                            )
                                            if (activePlan != null) {
                                                Spacer(Modifier.height(4.dp))
                                                val statusText = when (memberStatus) {
                                                    MemberPlanStatus.EXPIRED -> "EXPIRED"
                                                    MemberPlanStatus.EXPIRING_SOON -> "EXPIRING SOON"
                                                    MemberPlanStatus.ACTIVE -> "ACTIVE"
                                                    MemberPlanStatus.NONE -> ""
                                                }
                                                val statusBg = when (memberStatus) {
                                                    MemberPlanStatus.EXPIRED -> CrimsonContainer
                                                    MemberPlanStatus.EXPIRING_SOON -> AmberContainer
                                                    else -> EmeraldContainer
                                                }
                                                val statusFg = when (memberStatus) {
                                                    MemberPlanStatus.EXPIRED -> CrimsonError
                                                    MemberPlanStatus.EXPIRING_SOON -> Color(0xFF78350F)
                                                    else -> EmeraldSuccess
                                                }
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    client.planExpiryDate?.takeIf { it.isNotBlank() }?.let { exp ->
                                                        Text(
                                                            text = "Valid till ${formatDisplayDate(exp)}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = WarmGold,
                                                        )
                                                    }
                                                    Surface(shape = RoundedCornerShape(10.dp), color = statusBg) {
                                                        Text(
                                                            text = statusText,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = statusFg,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { showQrShareDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("client_share_qr_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                            ) {
                                Icon(Icons.Default.QrCode2, contentDescription = "Share App QR", tint = WarmGold)
                                Spacer(Modifier.width(8.dp))
                                Text("Share Salon App & QR Code", fontWeight = FontWeight.Bold)
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = onSignOutPortal,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("client_sign_out_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.4f)),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = CrimsonError)
                                Spacer(Modifier.width(8.dp))
                                Text("Sign Out", color = CrimsonError, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    val target = rescheduleTarget
    if (target != null) {
        RescheduleBookingDialog(
            appointment = target,
            stylist = staffStylists.firstOrNull { it.id == target.stylistId },
            salonSettings = salonSettings,
            holidays = holidays,
            bookedSlots = bookedSlots,
            onDismiss = { rescheduleTarget = null },
            onConfirm = { newDate, newSlot ->
                onRescheduleAppointment(target.id, newDate, newSlot)
                rescheduleTarget = null
            },
        )
    }

    if (showQrShareDialog) {
        SalonQrShareDialog(
            salonSettings = salonSettings,
            isOwner = false,
            onNotify = onNotify,
            onDismiss = { showQrShareDialog = false },
        )
    }
}
