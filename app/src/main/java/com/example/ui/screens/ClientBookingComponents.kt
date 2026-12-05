package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import com.example.data.Appointment
import com.example.data.BookedSlot
import com.example.data.SalonSeat
import com.example.data.SalonSettings
import com.example.data.ServicePlan
import com.example.data.ShopHoliday
import com.example.data.StaffStylist
import com.example.data.addDaysIso
import com.example.data.buildWhatsAppUri
import com.example.data.formatDisplayDate
import com.example.data.formatShortDayLabel
import com.example.data.formatTime12h
import com.example.data.generateHourlySlots
import com.example.data.getShopDayStatus
import com.example.data.getSlotAvailability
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

@Composable
fun BookingTicketCard(
    ticket: Appointment,
    salonSettings: SalonSettings,
    onViewBookings: () -> Unit,
    onBookAnother: () -> Unit,
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(2.dp, WarmGold),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Booking confirmed",
                tint = EmeraldSuccess,
                modifier = Modifier.size(52.dp),
            )
            Text(
                text = "BOOKING CONFIRMED",
                style = MaterialTheme.typography.labelSmall,
                color = DeepGold,
            )
            Text(
                text = "Digital Booking Ticket",
                style = MaterialTheme.typography.headlineSmall,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CrispCream, RoundedCornerShape(16.dp))
                    .border(1.dp, SoftBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TicketRow("Salon", salonSettings.salonName, boldValue = true)
                TicketRow("Plan / Service", ticket.serviceName)
                TicketRow("Stylist", ticket.stylistName)
                TicketRow("Allotted Seat", ticket.seatNumber, valueColor = DeepGold, boldValue = true)
                TicketRow(
                    "Date & Time",
                    "${formatDisplayDate(ticket.appointmentDate)} • ${formatTime12h(ticket.timeSlot)}",
                )
                HorizontalDivider(color = SoftBorder)
                TicketRow("Booking Fee", "₹0 (Free Appointment)", valueColor = EmeraldSuccess, boldValue = true)
                HorizontalDivider(color = SoftBorder)
                Text("Address: ${salonSettings.address}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                Text("Salon Contact: +91 ${salonSettings.mobile}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
            }

            Button(
                onClick = {
                    val msg = "Booking Confirmed at ${salonSettings.salonName}\n" +
                        "Service: ${ticket.serviceName}\n" +
                        "Stylist: ${ticket.stylistName} (${ticket.seatNumber})\n" +
                        "Slot: ${formatDisplayDate(ticket.appointmentDate)} at ${formatTime12h(ticket.timeSlot)}\n" +
                        "Fee: ₹0"
                    safeLaunchExternalUri(
                        context = context,
                        uri = buildWhatsAppUri(salonSettings.mobile, msg),
                        unavailableMessage = "WhatsApp app is not installed on this device.",
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF25D366),
                    contentColor = ObsidianBlack,
                ),
            ) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Send ticket on WhatsApp", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share Ticket on WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onViewBookings,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                ) {
                    Text("My Bookings", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onBookAnother,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Book Another", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun TicketRow(
    label: String,
    value: String,
    valueColor: Color = ObsidianBlack,
    boldValue: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = valueColor,
            fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClientBookFlowContent(
    plans: List<ServicePlan>,
    staffStylists: List<StaffStylist>,
    seats: List<SalonSeat>,
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
    bookedSlots: List<BookedSlot>,
    selectedPlan: ServicePlan?,
    onSelectPlan: (ServicePlan) -> Unit,
    selectedStylistId: String,
    onSelectStylist: (String) -> Unit,
    selectedDate: String,
    onSelectDate: (String) -> Unit,
    selectedSlot: String,
    onSelectSlot: (String) -> Unit,
    confirmedTicket: Appointment?,
    onConfirmBooking: () -> Unit,
    onViewBookings: () -> Unit,
    onResetBooking: () -> Unit,
) {
    if (confirmedTicket != null) {
        BookingTicketCard(
            ticket = confirmedTicket,
            salonSettings = salonSettings,
            onViewBookings = onViewBookings,
            onBookAnother = onResetBooking,
        )
        return
    }

    val today = remember { todayIso() }
    val dateChips = remember(today) { (0..9).map { addDaysIso(today, it) } }
    val slots = remember(salonSettings.openTime, salonSettings.closeTime) {
        generateHourlySlots(salonSettings.openTime, salonSettings.closeTime)
    }
    val selectedStylist = staffStylists.firstOrNull { it.id == selectedStylistId }
    val dayStatus = getShopDayStatus(selectedDate, salonSettings, holidays)

    var planCategoryFilter by remember { mutableStateOf("All") }
    val activePlans = remember(plans, planCategoryFilter) {
        val visible = plans.filter { it.active }
            .sortedWith(compareBy<ServicePlan> { if (it.category == "Individual Service") 0 else 1 }.thenBy { it.title })
        when (planCategoryFilter) {
            "Services" -> visible.filter { it.category != "Membership Plan" }
            "Memberships" -> visible.filter { it.category == "Membership Plan" }
            else -> visible
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Book Your Free Appointment", style = MaterialTheme.typography.headlineSmall)

        // Step 1: Plan / Service (Hair Cut, Beard Cut, Membership Plans)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SoftBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. CHOOSE SERVICE OR PLAN", style = MaterialTheme.typography.labelSmall, color = DeepGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = planCategoryFilter == "All",
                        onClick = { planCategoryFilter = "All" },
                        label = { Text("All", fontSize = 11.sp) },
                    )
                    FilterChip(
                        selected = planCategoryFilter == "Services",
                        onClick = { planCategoryFilter = "Services" },
                        label = { Text("Hair & Beard Services", fontSize = 11.sp) },
                    )
                    FilterChip(
                        selected = planCategoryFilter == "Memberships",
                        onClick = { planCategoryFilter = "Memberships" },
                        label = { Text("Membership Plans", fontSize = 11.sp) },
                    )
                }
                if (activePlans.isEmpty()) {
                    Text(
                        text = "No active services or plans available right now.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                    )
                } else {
                    activePlans.forEach { plan ->
                        val isSelected = selectedPlan?.id == plan.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) WarmGold.copy(alpha = 0.14f) else CrispCream)
                                .border(
                                    1.dp,
                                    if (isSelected) WarmGold else SoftBorder,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { onSelectPlan(plan) }
                                .padding(12.dp)
                                .testTag("client_book_plan_${plan.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plan.title, style = MaterialTheme.typography.titleSmall)
                                Text("${plan.category} • ${plan.durationMins} mins", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Text(plan.priceLabel, style = MaterialTheme.typography.labelLarge, color = DeepGold)
                        }
                    }
                }
            }
        }

        // Step 2: Select Stylist
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SoftBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("2. SELECT STYLIST", style = MaterialTheme.typography.labelSmall, color = DeepGold)
                staffStylists.forEach { st ->
                    val seatName = seats.firstOrNull { it.id == st.seatId }?.seatNumber ?: "Unassigned"
                    val isSelected = selectedStylistId == st.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    !st.available -> Color(0xFFF3F4F6)
                                    isSelected -> WarmGold.copy(alpha = 0.14f)
                                    else -> CrispCream
                                }
                            )
                            .border(
                                1.dp,
                                if (isSelected) WarmGold else SoftBorder,
                                RoundedCornerShape(12.dp),
                            )
                            .clickable(enabled = st.available) { onSelectStylist(st.id) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(st.fullName, style = MaterialTheme.typography.titleSmall)
                            Text("${st.role} • $seatName", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (st.available) EmeraldContainer else CrimsonContainer,
                        ) {
                            Text(
                                text = if (st.available) "Available" else "Unavailable",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (st.available) EmeraldSuccess else CrimsonError,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // Step 3: Pick Date & Open Slot
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SoftBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("3. PICK DATE & TIME SLOT", style = MaterialTheme.typography.labelSmall, color = DeepGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dateChips) { d ->
                        val dStatus = getShopDayStatus(d, salonSettings, holidays)
                        val (dayLabel, dayNum) = formatShortDayLabel(d)
                        val isSel = selectedDate == d
                        Column(
                            modifier = Modifier
                                .width(66.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        dStatus.isFullClosed -> CrimsonContainer
                                        isSel -> ObsidianBlack
                                        else -> CrispCream
                                    }
                                )
                                .border(
                                    1.dp,
                                    when {
                                        dStatus.isFullClosed -> CrimsonError.copy(alpha = 0.4f)
                                        isSel -> WarmGold
                                        else -> SoftBorder
                                    },
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable { onSelectDate(d) }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = dayLabel.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel && !dStatus.isFullClosed) LightGold else Color.Gray,
                            )
                            Text(
                                text = dayNum,
                                style = MaterialTheme.typography.titleMedium,
                                color = when {
                                    dStatus.isFullClosed -> CrimsonError
                                    isSel -> LightGold
                                    else -> ObsidianBlack
                                },
                            )
                            if (dStatus.isFullClosed) {
                                Text("CLOSED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CrimsonError)
                            }
                        }
                    }
                }

                if (dayStatus.isFullClosed) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CrimsonContainer, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                    ) {
                        Column {
                            Text(
                                text = "Shop Closed for ${dayStatus.reason}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrimsonError,
                            )
                            Text(
                                text = "Please select another open date above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonError,
                            )
                        }
                    }
                } else {
                    if (dayStatus.halfDayClosures.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AmberContainer, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                        ) {
                            Text(
                                text = "Partial Closure: " + dayStatus.halfDayClosures.joinToString {
                                    "${formatTime12h(it.startTime)}–${formatTime12h(it.endTime)} (${it.reason})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberWarning,
                            )
                        }
                    }

                    if (selectedStylist == null) {
                        Text(
                            text = "Select an available stylist above to see open slots.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            maxItemsInEachRow = 3,
                        ) {
                            slots.forEach { slot ->
                                val av = getSlotAvailability(
                                    dateIso = selectedDate,
                                    slotTime = slot,
                                    stylist = selectedStylist,
                                    salonSettings = salonSettings,
                                    holidays = holidays,
                                    bookedSlots = bookedSlots,
                                )
                                val isChosen = selectedSlot == slot
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                !av.available -> Color(0xFFF3F4F6)
                                                isChosen -> WarmGold
                                                else -> CrispCream
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (isChosen) DeepGold else SoftBorder,
                                            RoundedCornerShape(12.dp),
                                        )
                                        .clickable(enabled = av.available) { onSelectSlot(slot) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = formatTime12h(slot),
                                        fontSize = 12.sp,
                                        fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                        color = if (!av.available) Color.Gray else ObsidianBlack,
                                        textDecoration = if (!av.available) TextDecoration.LineThrough else TextDecoration.None,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Step 4: Zero-Cost Checkout
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = ObsidianBlack),
            border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.4f)),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Booking Fee", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF9CA3AF))
                    Text("₹0 (Free Appointment)", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                }
                Button(
                    onClick = onConfirmBooking,
                    enabled = selectedPlan != null && selectedStylist != null && selectedSlot.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_free_booking_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmGold,
                        contentColor = ObsidianBlack,
                    ),
                ) {
                    Text("Confirm Free Booking", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RescheduleBookingDialog(
    appointment: Appointment,
    stylist: StaffStylist?,
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
    bookedSlots: List<BookedSlot>,
    onDismiss: () -> Unit,
    onConfirm: (newDate: String, newSlot: String) -> Unit,
) {
    val today = remember { todayIso() }
    val dateOptions = remember(today) { (0..9).map { addDaysIso(today, it) } }
    var chosenDate by remember { mutableStateOf(appointment.appointmentDate) }
    var chosenSlot by remember { mutableStateOf("") }
    val slots = remember(salonSettings.openTime, salonSettings.closeTime) {
        generateHourlySlots(salonSettings.openTime, salonSettings.closeTime)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Reschedule Slot", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select new date for ${appointment.stylistName}:", style = MaterialTheme.typography.bodySmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(dateOptions) { d ->
                        val (lbl, num) = formatShortDayLabel(d)
                        val isSel = chosenDate == d
                        Surface(
                            onClick = {
                                chosenDate = d
                                chosenSlot = ""
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) ObsidianBlack else WarmSand,
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(lbl, fontSize = 10.sp, color = if (isSel) LightGold else Color.Gray)
                                Text(num, fontWeight = FontWeight.Bold, color = if (isSel) LightGold else ObsidianBlack)
                            }
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    slots.forEach { slot ->
                        val av = getSlotAvailability(
                            dateIso = chosenDate,
                            slotTime = slot,
                            stylist = stylist,
                            salonSettings = salonSettings,
                            holidays = holidays,
                            bookedSlots = bookedSlots,
                            excludeAppointmentId = appointment.id,
                        )
                        val isSel = chosenSlot == slot
                        Surface(
                            onClick = { if (av.available) chosenSlot = slot },
                            enabled = av.available,
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                !av.available -> Color(0xFFF3F4F6)
                                isSel -> WarmGold
                                else -> CrispCream
                            },
                            border = BorderStroke(1.dp, SoftBorder),
                        ) {
                            Text(
                                text = formatTime12h(slot),
                                fontSize = 11.sp,
                                color = if (!av.available) Color.Gray else ObsidianBlack,
                                textDecoration = if (!av.available) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (chosenSlot.isNotBlank()) onConfirm(chosenDate, chosenSlot) },
                enabled = chosenSlot.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Text("Confirm New Time")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
