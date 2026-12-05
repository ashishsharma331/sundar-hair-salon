package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Switch
import com.example.data.Appointment
import com.example.data.ClientProfile
import com.example.data.SalonSeat
import com.example.data.ServicePlan
import com.example.data.StaffCredential
import com.example.data.StaffStylist
import com.example.data.addDaysIso
import com.example.data.buildWhatsAppUri
import com.example.data.formatDisplayDate
import com.example.data.isValidIsoDate
import com.example.data.isValidTime24h
import com.example.data.safeLaunchExternalUri
import com.example.data.todayIso
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepGold
import com.example.ui.theme.LightGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmSand
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffEditorDialog(
    initialStaff: StaffStylist?,
    initialCredential: StaffCredential?,
    seats: List<SalonSeat>,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        mobile: String,
        role: String,
        specialty: String,
        seatId: String,
        pin: String,
    ) -> Unit,
) {
    var fullName by remember { mutableStateOf(initialStaff?.fullName ?: "") }
    var mobile by remember { mutableStateOf(initialCredential?.mobile ?: "") }
    var role by remember { mutableStateOf(initialStaff?.role ?: "Senior Stylist") }
    var specialty by remember { mutableStateOf(initialStaff?.specialty ?: "") }
    var seatId by remember { mutableStateOf(initialStaff?.seatId ?: (seats.firstOrNull()?.id ?: "")) }
    var pin by remember { mutableStateOf(initialCredential?.pin ?: "1234") }

    var roleExpanded by remember { mutableStateOf(false) }
    var seatExpanded by remember { mutableStateOf(false) }
    val roles = listOf("Senior Stylist", "Junior Stylist", "Barber", "Helper/Staff")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialStaff == null) "Add Staff / Stylist" else "Edit Staff & PIN",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
                        label = { Text("10-Digit Mobile") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1.3f),
                    )
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("4-Digit PIN") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.weight(1f),
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = roleExpanded,
                    onExpandedChange = { roleExpanded = !roleExpanded },
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Role") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = roleExpanded,
                        onDismissRequest = { roleExpanded = false },
                    ) {
                        roles.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    role = r
                                    roleExpanded = false
                                },
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = seatExpanded,
                    onExpandedChange = { seatExpanded = !seatExpanded },
                ) {
                    val selectedSeatText = seats.firstOrNull { it.id == seatId }?.let {
                        "${it.seatNumber} (${it.label})"
                    } ?: "No Seat Assigned"
                    OutlinedTextField(
                        value = selectedSeatText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assigned Seat") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = seatExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = seatExpanded,
                        onDismissRequest = { seatExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("No Seat Assigned") },
                            onClick = {
                                seatId = ""
                                seatExpanded = false
                            },
                        )
                        seats.forEach { seat ->
                            DropdownMenuItem(
                                text = { Text("${seat.seatNumber} (${seat.label})") },
                                onClick = {
                                    seatId = seat.id
                                    seatExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = specialty,
                    onValueChange = { specialty = it },
                    label = { Text("Specialty (e.g. Haircut, Color, Bridal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank() && mobile.length == 10 && pin.length == 4 && specialty.isNotBlank()) {
                        onSave(fullName, mobile, role, specialty, seatId, pin)
                    }
                },
                enabled = fullName.isNotBlank() && mobile.length == 10 && pin.length == 4 && specialty.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Text(if (initialStaff == null) "Create Staff" else "Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun ConfirmDeleteStaffDialog(
    staff: StaffStylist,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Staff Member?", style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                "Removing ${staff.fullName} will immediately revoke their Staff Portal access and unassign their salon seat.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = PureWhite),
            ) {
                Text("Confirm Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun StaffLeaveManagerDialog(
    staff: StaffStylist,
    onAddLeave: (String) -> Unit,
    onRemoveLeave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var leaveDate by remember { mutableStateOf(todayIso()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Leave Dates: ${staff.fullName}", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = leaveDate,
                        onValueChange = { leaveDate = it },
                        label = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = { onAddLeave(leaveDate) },
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                    ) {
                        Text("Add")
                    }
                }
                if (staff.leaveDates.isEmpty()) {
                    Text("No leave dates scheduled.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                } else {
                    staff.leaveDates.forEach { d ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(WarmSand, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(formatDisplayDate(d), style = MaterialTheme.typography.bodySmall)
                            IconButton(onClick = { onRemoveLeave(d) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove leave", tint = CrimsonError, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerRescheduleDialog(
    appointment: Appointment,
    staffStylists: List<StaffStylist>,
    seats: List<SalonSeat>,
    plans: List<ServicePlan>,
    onDismiss: () -> Unit,
    onConfirm: (
        newDate: String,
        newTime: String,
        stylist: StaffStylist?,
        seatNumber: String,
        plan: ServicePlan?,
    ) -> Unit,
) {
    var newDate by remember { mutableStateOf(appointment.appointmentDate) }
    var newTime by remember { mutableStateOf(appointment.timeSlot) }
    var selectedStylist by remember {
        mutableStateOf(staffStylists.firstOrNull { it.id == appointment.stylistId })
    }
    var selectedSeatNum by remember { mutableStateOf(appointment.seatNumber) }
    var selectedPlan by remember {
        mutableStateOf(plans.firstOrNull { it.id == appointment.planId })
    }

    var stylistExpanded by remember { mutableStateOf(false) }
    var seatExpanded by remember { mutableStateOf(false) }
    var planExpanded by remember { mutableStateOf(false) }

    val validDate = isValidIsoDate(newDate.trim())
    val validTime = isValidTime24h(newTime.trim())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Seat, Style & Slot (${appointment.clientName})", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = planExpanded,
                    onExpandedChange = { planExpanded = !planExpanded },
                ) {
                    OutlinedTextField(
                        value = selectedPlan?.title ?: appointment.serviceName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Service / Style Allocation") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = planExpanded,
                        onDismissRequest = { planExpanded = false },
                    ) {
                        plans.filter { it.active }.forEach { pl ->
                            DropdownMenuItem(
                                text = { Text("${pl.title} (${pl.priceLabel})") },
                                onClick = {
                                    selectedPlan = pl
                                    planExpanded = false
                                },
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = stylistExpanded,
                    onExpandedChange = { stylistExpanded = !stylistExpanded },
                ) {
                    val stylistText = selectedStylist?.let { "${it.fullName} • ${it.specialty}" } ?: appointment.stylistName
                    OutlinedTextField(
                        value = stylistText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Stylist Allocation") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stylistExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = stylistExpanded,
                        onDismissRequest = { stylistExpanded = false },
                    ) {
                        staffStylists.forEach { st ->
                            DropdownMenuItem(
                                text = { Text("${st.fullName} (${st.specialty})") },
                                onClick = {
                                    selectedStylist = st
                                    val defaultSeat = seats.firstOrNull { it.id == st.seatId }?.seatNumber
                                    if (!defaultSeat.isNullOrBlank()) {
                                        selectedSeatNum = defaultSeat
                                    }
                                    stylistExpanded = false
                                },
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = seatExpanded,
                    onExpandedChange = { seatExpanded = !seatExpanded },
                ) {
                    OutlinedTextField(
                        value = selectedSeatNum,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Seat Allocation") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = seatExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = seatExpanded,
                        onDismissRequest = { seatExpanded = false },
                    ) {
                        seats.forEach { seat ->
                            val occupant = staffStylists.firstOrNull { it.seatId == seat.id }?.fullName
                            val seatLine = if (occupant != null) "${seat.seatNumber} (${seat.label} • $occupant)" else "${seat.seatNumber} (${seat.label})"
                            DropdownMenuItem(
                                text = { Text(seatLine) },
                                onClick = {
                                    selectedSeatNum = seat.seatNumber
                                    seatExpanded = false
                                },
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newDate,
                        onValueChange = { newDate = it.take(10) },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f),
                    )
                    OutlinedTextField(
                        value = newTime,
                        onValueChange = { newTime = it.take(5) },
                        label = { Text("Time (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(newDate.trim(), newTime.trim(), selectedStylist, selectedSeatNum, selectedPlan)
                },
                enabled = validDate && validTime && selectedSeatNum.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Text("Save Allocation")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatAllocationDialog(
    seat: SalonSeat,
    staffStylists: List<StaffStylist>,
    onDismiss: () -> Unit,
    onSave: (targetStylistId: String?, updatedSpecialty: String?) -> Unit,
) {
    val currentOccupant = remember(seat.id, staffStylists) {
        staffStylists.firstOrNull { it.seatId == seat.id }
    }
    var selectedStylistId by remember { mutableStateOf(currentOccupant?.id) }
    var styleSpecialty by remember { mutableStateOf(currentOccupant?.specialty ?: "") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Allot ${seat.seatNumber} (${seat.label})", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                ) {
                    val chosenStaff = staffStylists.firstOrNull { it.id == selectedStylistId }
                    OutlinedTextField(
                        value = chosenStaff?.let { "${it.fullName} (${it.role})" } ?: "Unassigned",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Allotted Stylist / Staff") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Unassigned (Clear Seat)") },
                            onClick = {
                                selectedStylistId = null
                                styleSpecialty = ""
                                expanded = false
                            },
                        )
                        staffStylists.forEach { st ->
                            DropdownMenuItem(
                                text = { Text("${st.fullName} • ${st.role}") },
                                onClick = {
                                    selectedStylistId = st.id
                                    styleSpecialty = st.specialty
                                    expanded = false
                                },
                            )
                        }
                    }
                }

                if (selectedStylistId != null) {
                    OutlinedTextField(
                        value = styleSpecialty,
                        onValueChange = { styleSpecialty = it },
                        label = { Text("Style / Service Specialty") },
                        placeholder = { Text("e.g. Hair Cut, Beard Cut, Bridal") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedStylistId, styleSpecialty.takeIf { it.isNotBlank() }) },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Text("Save Seat & Style")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditClientDialog(
    client: ClientProfile,
    plans: List<ServicePlan>,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        mobile: String,
        activePlanId: String?,
        planExpiryDate: String?,
        planExpired: Boolean,
        blocked: Boolean,
    ) -> Unit,
) {
    var name by remember { mutableStateOf(client.name) }
    var mobile by remember { mutableStateOf(client.mobile) }
    var selectedPlanId by remember { mutableStateOf(client.activePlanId) }
    var expiryDate by remember {
        mutableStateOf(
            client.planExpiryDate ?: if (client.activePlanId != null) addDaysIso(todayIso(), 30) else ""
        )
    }
    var planExpired by remember { mutableStateOf(client.planExpired) }
    var planExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Client & Plan", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Client Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
                    label = { Text("WhatsApp Mobile") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
                ExposedDropdownMenuBox(
                    expanded = planExpanded,
                    onExpandedChange = { planExpanded = !planExpanded },
                ) {
                    val planLabel = plans.firstOrNull { it.id == selectedPlanId }?.title ?: "No Membership Plan"
                    OutlinedTextField(
                        value = planLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Membership Plan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = planExpanded,
                        onDismissRequest = { planExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("No Membership Plan") },
                            onClick = {
                                selectedPlanId = null
                                expiryDate = ""
                                planExpired = false
                                planExpanded = false
                            },
                        )
                        plans.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.title} (${p.priceLabel})") },
                                onClick = {
                                    selectedPlanId = p.id
                                    if (expiryDate.isBlank()) expiryDate = addDaysIso(todayIso(), 30)
                                    planExpired = false
                                    planExpanded = false
                                },
                            )
                        }
                    }
                }
                if (selectedPlanId != null) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it.take(10) },
                        label = { Text("Plan Expiry Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanExpiry = if (selectedPlanId == null) null else expiryDate.trim().takeIf { it.isNotBlank() }
                    if (name.isNotBlank() && mobile.length == 10 && (cleanExpiry == null || isValidIsoDate(cleanExpiry))) {
                        onSave(name, mobile, selectedPlanId, cleanExpiry, planExpired, client.blocked)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Text("Save Client")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun WhatsAppBroadcastDialog(
    title: String,
    initialMessage: String,
    clients: List<ClientProfile>,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var message by remember { mutableStateOf(initialMessage) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Broadcast Message") },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Tap to send via WhatsApp (${clients.size} active clients):", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                LazyColumn(
                    modifier = Modifier.heightIn(max = 200.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(clients, key = { it.id }) { client ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WhatsAppGreen.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    safeLaunchExternalUri(
                                        context = context,
                                        uri = buildWhatsAppUri(client.mobile, message),
                                        unavailableMessage = "WhatsApp is not installed on this device.",
                                    )
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${client.name} (+91 ${client.mobile})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF065F46),
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Send", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Send WhatsApp", tint = Color(0xFF065F46), modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServicePlanEditorDialog(
    initialPlan: ServicePlan?,
    defaultCategory: String,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: String,
        durationMins: Long,
        priceLabel: String,
        description: String,
        active: Boolean,
    ) -> Unit,
) {
    var category by remember {
        mutableStateOf(initialPlan?.category ?: defaultCategory)
    }
    var title by remember { mutableStateOf(initialPlan?.title ?: "") }
    var durationStr by remember { mutableStateOf((initialPlan?.durationMins ?: 30L).toString()) }
    var priceLabel by remember { mutableStateOf(initialPlan?.priceLabel ?: "") }
    var description by remember { mutableStateOf(initialPlan?.description ?: "") }
    var active by remember { mutableStateOf(initialPlan?.active ?: true) }

    val canSave = title.trim().length >= 2 &&
        (durationStr.toLongOrNull() ?: 0L) in 5L..480L &&
        priceLabel.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    initialPlan != null -> "Edit / Alter ${initialPlan.title}"
                    category == "Membership Plan" -> "Create Membership Plan"
                    else -> "Add Service Item"
                },
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = category == "Membership Plan",
                        onClick = { category = "Membership Plan" },
                        label = { Text("Membership Plan") },
                    )
                    FilterChip(
                        selected = category == "Individual Service",
                        onClick = { category = "Individual Service" },
                        label = { Text("Service Item") },
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (category == "Membership Plan") "Plan Name" else "Service Name (e.g. Hair Cut, Beard Cut)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceLabel,
                        onValueChange = { priceLabel = it },
                        label = { Text("Price Label") },
                        placeholder = { Text(if (category == "Membership Plan") "₹999 / Month" else "₹150 at Salon") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f),
                    )
                    OutlinedTextField(
                        value = durationStr,
                        onValueChange = { durationStr = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Mins") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.7f),
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Benefits") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Visible to Clients", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mins = (durationStr.toLongOrNull() ?: 30L).coerceIn(5L, 480L)
                    onSave(title, category, mins, priceLabel, description, active)
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Text(if (initialPlan == null) "Create Item" else "Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun ConfirmDeletePlanDialog(
    plan: ServicePlan,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete ${plan.title}?", style = MaterialTheme.typography.titleMedium) },
        text = {
            Text(
                "Clients will no longer see \"${plan.title}\" when booking new appointments.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonError, contentColor = PureWhite),
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MemberExpiryEditorDialog(
    targetClient: ClientProfile?,
    clients: List<ClientProfile>,
    plans: List<ServicePlan>,
    onDismiss: () -> Unit,
    onSave: (
        client: ClientProfile,
        activePlanId: String?,
        planExpiryDate: String?,
        planExpired: Boolean,
    ) -> Unit,
) {
    val today = remember { todayIso() }
    var chosenClient by remember { mutableStateOf(targetClient ?: clients.firstOrNull { !it.blocked }) }
    var clientExpanded by remember { mutableStateOf(false) }

    val membershipPlans = remember(plans) {
        val m = plans.filter { it.category == "Membership Plan" }
        if (m.isNotEmpty()) m else plans
    }
    var selectedPlanId by remember {
        mutableStateOf(
            targetClient?.activePlanId ?: membershipPlans.firstOrNull()?.id
        )
    }
    var planExpanded by remember { mutableStateOf(false) }
    var expiryDate by remember {
        mutableStateOf(
            targetClient?.planExpiryDate ?: addDaysIso(today, 30)
        )
    }
    var markExpired by remember { mutableStateOf(targetClient?.planExpired ?: false) }

    val validDateOrBlank = expiryDate.trim().isEmpty() || isValidIsoDate(expiryDate.trim())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (targetClient == null) "Assign Membership & Expiry" else "Manage Member Plan & Expiry",
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (targetClient == null) {
                    ExposedDropdownMenuBox(
                        expanded = clientExpanded,
                        onExpandedChange = { clientExpanded = !clientExpanded },
                    ) {
                        OutlinedTextField(
                            value = chosenClient?.let { "${it.name} (${it.mobile})" } ?: "Select Client",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Client") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clientExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(
                            expanded = clientExpanded,
                            onDismissRequest = { clientExpanded = false },
                        ) {
                            clients.filter { !it.blocked }.forEach { cl ->
                                DropdownMenuItem(
                                    text = { Text("${cl.name} (+91 ${cl.mobile})") },
                                    onClick = {
                                        chosenClient = cl
                                        selectedPlanId = cl.activePlanId ?: membershipPlans.firstOrNull()?.id
                                        expiryDate = cl.planExpiryDate ?: addDaysIso(today, 30)
                                        markExpired = cl.planExpired
                                        clientExpanded = false
                                    },
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "${targetClient.name} • +91 ${targetClient.mobile}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepGold,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = planExpanded,
                    onExpandedChange = { planExpanded = !planExpanded },
                ) {
                    val planTitle = plans.firstOrNull { it.id == selectedPlanId }?.title ?: "No Membership Plan"
                    OutlinedTextField(
                        value = planTitle,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Membership Plan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(
                        expanded = planExpanded,
                        onDismissRequest = { planExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Remove Membership") },
                            onClick = {
                                selectedPlanId = null
                                expiryDate = ""
                                markExpired = false
                                planExpanded = false
                            },
                        )
                        plans.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.title} (${p.priceLabel})") },
                                onClick = {
                                    selectedPlanId = p.id
                                    if (expiryDate.isBlank()) expiryDate = addDaysIso(today, 30)
                                    planExpanded = false
                                },
                            )
                        }
                    }
                }

                if (selectedPlanId != null) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it.take(10) },
                        label = { Text("Plan Expiry Date (YYYY-MM-DD)") },
                        isError = !validDateOrBlank,
                        supportingText = if (!validDateOrBlank) {
                            { Text("Enter date in YYYY-MM-DD format", color = CrimsonError) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("30 Days" to 30, "90 Days" to 90, "1 Year" to 365).forEach { (lbl, days) ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    expiryDate = addDaysIso(today, days)
                                    markExpired = false
                                },
                                label = { Text("+$lbl", fontSize = 11.sp) },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Mark Plan as Expired", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = markExpired, onCheckedChange = { markExpired = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clientObj = chosenClient ?: return@Button
                    val cleanExpiry = if (selectedPlanId == null) null else expiryDate.trim().takeIf { it.isNotBlank() }
                    onSave(clientObj, selectedPlanId, cleanExpiry, markExpired)
                },
                enabled = chosenClient != null && validDateOrBlank,
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Text("Save Membership")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

