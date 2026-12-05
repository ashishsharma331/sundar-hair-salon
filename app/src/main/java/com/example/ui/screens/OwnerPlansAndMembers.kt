package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ChatBubbleOutline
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientProfile
import com.example.data.MemberPlanStatus
import com.example.data.SalonSettings
import com.example.data.ServicePlan
import com.example.data.buildWhatsAppUri
import com.example.data.daysBetweenIso
import com.example.data.formatDisplayDate
import com.example.data.getMemberPlanStatus
import com.example.data.safeLaunchExternalUri
import com.example.data.todayIso
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerPlansContent(
    plans: List<ServicePlan>,
    onAddPlanClick: (defaultCategory: String) -> Unit,
    onEditPlanClick: (ServicePlan) -> Unit,
    onTogglePlanActive: (ServicePlan) -> Unit,
    onDeletePlanClick: (ServicePlan) -> Unit,
) {
    var categoryFilter by remember { mutableStateOf("All") } // All | Membership Plan | Individual Service

    val membershipCount = plans.count { it.category == "Membership Plan" }
    val serviceCount = plans.count { it.category != "Membership Plan" }
    val displayed = remember(plans, categoryFilter) {
        val sorted = plans.sortedWith(
            compareBy<ServicePlan> { if (it.category == "Membership Plan") 0 else 1 }.thenBy { it.title }
        )
        when (categoryFilter) {
            "Membership Plan" -> sorted.filter { it.category == "Membership Plan" }
            "Individual Service" -> sorted.filter { it.category != "Membership Plan" }
            else -> sorted
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Membership Plans & Services", style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Create or alter Membership Plans and Appointment Services (Hair Cut, Beard Cut, Spa). Active items appear immediately on the Client Booking screen.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onAddPlanClick("Membership Plan") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("owner_add_plan_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
            ) {
                Icon(Icons.Default.CardMembership, contentDescription = "Add Membership Plan", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("+ Membership Plan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onAddPlanClick("Individual Service") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("owner_add_service_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = ObsidianBlack),
            ) {
                Icon(Icons.Default.ContentCut, contentDescription = "Add Hair or Beard Service", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("+ Hair / Beard Item", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = categoryFilter == "All",
                onClick = { categoryFilter = "All" },
                label = { Text("All (${plans.size})") },
            )
            FilterChip(
                selected = categoryFilter == "Membership Plan",
                onClick = { categoryFilter = "Membership Plan" },
                label = { Text("Membership Plans ($membershipCount)") },
            )
            FilterChip(
                selected = categoryFilter == "Individual Service",
                onClick = { categoryFilter = "Individual Service" },
                label = { Text("Services ($serviceCount)") },
            )
        }

        if (displayed.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SoftBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("No plans or services in this filter.", color = Color.Gray)
                    Text("Tap + Membership Plan or + Hair / Beard Item above to create one.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        } else {
            displayed.forEach { plan ->
                val isMembership = plan.category == "Membership Plan"
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, if (isMembership) WarmGold.copy(alpha = 0.5f) else SoftBorder),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isMembership) WarmGold.copy(alpha = 0.22f) else WarmSand,
                                    ) {
                                        Text(
                                            text = if (isMembership) "MEMBERSHIP PLAN" else "SERVICE ITEM",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMembership) DeepGold else Color.DarkGray,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("${plan.durationMins} mins", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                                Text(plan.title, style = MaterialTheme.typography.titleMedium)
                                Text(plan.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Text(plan.priceLabel, style = MaterialTheme.typography.labelLarge, color = DeepGold)
                            }
                            Surface(
                                onClick = { onTogglePlanActive(plan) },
                                shape = RoundedCornerShape(20.dp),
                                color = if (plan.active) EmeraldContainer else CrimsonContainer,
                                modifier = Modifier.testTag("toggle_plan_active_${plan.id}"),
                            ) {
                                Text(
                                    text = if (plan.active) "Active" else "Paused",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (plan.active) EmeraldSuccess else CrimsonError,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = SoftBorder)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onEditPlanClick(plan) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("edit_plan_${plan.id}"),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit item", modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Edit / Alter", fontSize = 12.sp)
                            }
                            IconButton(
                                onClick = { onDeletePlanClick(plan) },
                                modifier = Modifier
                                    .background(CrimsonContainer, RoundedCornerShape(10.dp))
                                    .testTag("delete_plan_${plan.id}"),
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete item", tint = CrimsonError, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerMembersContent(
    salonSettings: SalonSettings,
    clients: List<ClientProfile>,
    plans: List<ServicePlan>,
    onAssignMemberClick: () -> Unit,
    onEditMemberExpiryClick: (ClientProfile) -> Unit,
    onMarkMemberExpired: (ClientProfile, Boolean) -> Unit,
    onRenewMemberPlan: (ClientProfile) -> Unit,
) {
    val context = LocalContext.current
    val today = remember { todayIso() }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") } // All | Active | Expiring | Expired

    val members = remember(clients) {
        clients.filter { !it.activePlanId.isNullOrBlank() || !it.planExpiryDate.isNullOrBlank() }
    }
    val activeCount = members.count { getMemberPlanStatus(it, today) == MemberPlanStatus.ACTIVE }
    val expiringCount = members.count { getMemberPlanStatus(it, today) == MemberPlanStatus.EXPIRING_SOON }
    val expiredCount = members.count { getMemberPlanStatus(it, today) == MemberPlanStatus.EXPIRED }

    val filtered = remember(members, searchQuery, statusFilter, today) {
        members.filter { m ->
            val matchesSearch = m.name.contains(searchQuery, ignoreCase = true) || m.mobile.contains(searchQuery)
            val status = getMemberPlanStatus(m, today)
            val matchesStatus = when (statusFilter) {
                "Active" -> status == MemberPlanStatus.ACTIVE
                "Expiring" -> status == MemberPlanStatus.EXPIRING_SOON
                "Expired" -> status == MemberPlanStatus.EXPIRED
                else -> true
            }
            matchesSearch && matchesStatus
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Salon Members", style = MaterialTheme.typography.titleLarge)
                Text("Track plan expiry dates, mark expired, or renew.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Button(
                onClick = onAssignMemberClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                modifier = Modifier.testTag("owner_assign_member_button"),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Assign Membership", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Assign Plan", fontSize = 11.sp)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MemberSummaryPill("Active", activeCount, EmeraldContainer, EmeraldSuccess, Modifier.weight(1f))
            MemberSummaryPill("Expiring ≤7d", expiringCount, AmberContainer, Color(0xFF78350F), Modifier.weight(1f))
            MemberSummaryPill("Expired", expiredCount, CrimsonContainer, CrimsonError, Modifier.weight(1f))
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search member by name or mobile") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search member") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = statusFilter == "All",
                onClick = { statusFilter = "All" },
                label = { Text("All (${members.size})") },
            )
            FilterChip(
                selected = statusFilter == "Active",
                onClick = { statusFilter = "Active" },
                label = { Text("Active ($activeCount)") },
            )
            FilterChip(
                selected = statusFilter == "Expiring",
                onClick = { statusFilter = "Expiring" },
                label = { Text("Expiring Soon ($expiringCount)") },
            )
            FilterChip(
                selected = statusFilter == "Expired",
                onClick = { statusFilter = "Expired" },
                label = { Text("Expired ($expiredCount)") },
            )
        }

        if (filtered.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SoftBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("No members match this view.", color = Color.Gray)
                    Text("Tap Assign Plan to enroll a client in a Membership Plan.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        } else {
            filtered.forEach { member ->
                val plan = plans.firstOrNull { it.id == member.activePlanId }
                val status = getMemberPlanStatus(member, today)
                val (badgeLabel, badgeBg, badgeFg) = when (status) {
                    MemberPlanStatus.EXPIRED -> Triple("EXPIRED", CrimsonContainer, CrimsonError)
                    MemberPlanStatus.EXPIRING_SOON -> Triple("EXPIRING SOON", AmberContainer, Color(0xFF78350F))
                    MemberPlanStatus.ACTIVE -> Triple("ACTIVE", EmeraldContainer, EmeraldSuccess)
                    MemberPlanStatus.NONE -> Triple("NO PLAN", WarmSand, Color.DarkGray)
                }
                val daysLeft = member.planExpiryDate?.let { daysBetweenIso(today, it) }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (status == MemberPlanStatus.EXPIRED) CrimsonContainer.copy(alpha = 0.2f) else PureWhite,
                    ),
                    border = BorderStroke(1.dp, if (status == MemberPlanStatus.EXPIRED) CrimsonError.copy(alpha = 0.4f) else SoftBorder),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(member.name, style = MaterialTheme.typography.titleSmall)
                                Text("+91 ${member.mobile} • ${member.totalVisits} visits", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Text(
                                    text = plan?.let { "${it.title} (${it.priceLabel})" } ?: "Unassigned Plan",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DeepGold,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(14.dp), color = badgeBg) {
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val planTitle = plan?.title ?: "Salon Membership"
                                        val expText = member.planExpiryDate?.let { formatDisplayDate(it) } ?: "soon"
                                        val msg = if (status == MemberPlanStatus.EXPIRED) {
                                            "Namaste ${member.name}, your $planTitle at ${salonSettings.salonName} has expired ($expText). Visit us at ${salonSettings.address} to renew!"
                                        } else {
                                            "Namaste ${member.name}, your $planTitle at ${salonSettings.salonName} is valid till $expText."
                                        }
                                        safeLaunchExternalUri(
                                            context = context,
                                            uri = buildWhatsAppUri(member.mobile, msg),
                                            unavailableMessage = "WhatsApp is not installed on this device.",
                                        )
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(WhatsAppGreen.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                                ) {
                                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "WhatsApp reminder", tint = Color(0xFF065F46), modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(WarmSand, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = member.planExpiryDate?.let { "Plan Expiry: ${formatDisplayDate(it)}" } ?: "Plan Expiry: Not Set",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (daysLeft != null) {
                                Text(
                                    text = when {
                                        status == MemberPlanStatus.EXPIRED && daysLeft < 0 -> "${-daysLeft}d ago"
                                        status == MemberPlanStatus.EXPIRED -> "Marked Expired"
                                        daysLeft == 0 -> "Expires Today"
                                        else -> "$daysLeft days left"
                                    },
                                    fontSize = 11.sp,
                                    color = badgeFg,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onEditMemberExpiryClick(member) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("edit_member_expiry_${member.id}"),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit expiry date", modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit Expiry", fontSize = 11.sp)
                            }
                            if (status == MemberPlanStatus.EXPIRED) {
                                Button(
                                    onClick = { onRenewMemberPlan(member) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("renew_member_${member.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = LightGold),
                                ) {
                                    Icon(Icons.Default.Autorenew, contentDescription = "Renew 30 days", modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Renew +30d", fontSize = 11.sp)
                                }
                            } else {
                                Button(
                                    onClick = { onMarkMemberExpired(member, true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mark_expired_${member.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonContainer, contentColor = CrimsonError),
                                ) {
                                    Icon(Icons.Default.EventBusy, contentDescription = "Mark expired", modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Mark Expired", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun MemberSummaryPill(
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
            Text(count.toString(), style = MaterialTheme.typography.titleLarge, color = fgColor, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fgColor)
        }
    }
}
