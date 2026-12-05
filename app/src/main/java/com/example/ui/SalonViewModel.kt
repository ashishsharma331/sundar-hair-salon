package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Appointment
import com.example.data.BlockedWindow
import com.example.data.BookedSlot
import com.example.data.ClientProfile
import com.example.data.OwnerVault
import com.example.data.PortalSession
import com.example.data.PromoOffer
import com.example.data.SalonRepository
import com.example.data.SalonSeat
import com.example.data.SalonSettings
import com.example.data.ServicePlan
import com.example.data.ShopHoliday
import com.example.data.StaffCredential
import com.example.data.StaffStylist
import com.example.data.UiState
import com.example.data.addDaysIso
import com.example.data.isValidIsoDate
import com.example.data.isValidTime24h
import com.example.data.timeToMinutes
import com.example.data.todayIso
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

@OptIn(ExperimentalCoroutinesApi::class)
class SalonViewModel(
    private val repository: SalonRepository,
    private val currentUserId: String,
) : ViewModel() {

    private val _portalSession = MutableStateFlow<PortalSession>(PortalSession.LoggedOut)
    val portalSession: StateFlow<PortalSession> = _portalSession.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _isAuthBusy = MutableStateFlow(false)
    val isAuthBusy: StateFlow<Boolean> = _isAuthBusy.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _seedCompleted = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
            _seedCompleted.value = true
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(tag: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("SalonVM", "Error observing $tag", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val salonSettingsState: StateFlow<UiState<SalonSettings>> =
        repository.observeSalonSettings()
            .map { it ?: SalonSettings() }
            .toUiStateFlow("salon_settings")

    private val isSalonOwnerFlow: Flow<Boolean> =
        salonSettingsState
            .map { state ->
                when (state) {
                    is UiState.Success -> repository.isBootstrappedAdmin() || state.data.ownerId.isBlank() || state.data.ownerId == currentUserId
                    else -> false
                }
            }
            .distinctUntilChanged()

    val holidaysState: StateFlow<UiState<List<ShopHoliday>>> =
        repository.observeShopHolidays().toUiStateFlow("shop_holidays")

    val seatsState: StateFlow<UiState<List<SalonSeat>>> =
        repository.observeSeats().toUiStateFlow("seats")

    val staffState: StateFlow<UiState<List<StaffStylist>>> =
        repository.observeStaffStylists().toUiStateFlow("staff_stylists")

    val plansState: StateFlow<UiState<List<ServicePlan>>> =
        repository.observePlans().toUiStateFlow("plans")

    val offersState: StateFlow<UiState<List<PromoOffer>>> =
        repository.observeOffers().toUiStateFlow("offers")

    val bookedSlotsState: StateFlow<UiState<List<BookedSlot>>> =
        repository.observeBookedSlots().toUiStateFlow("booked_slots")

    val clientsState: StateFlow<UiState<List<ClientProfile>>> =
        isSalonOwnerFlow
            .flatMapLatest { isOwner -> repository.observeClients(isOwner) }
            .toUiStateFlow("clients")

    val appointmentsState: StateFlow<UiState<List<Appointment>>> =
        isSalonOwnerFlow
            .flatMapLatest { isOwner -> repository.observeAppointments(isOwner) }
            .toUiStateFlow("appointments")

    val staffCredentialsState: StateFlow<UiState<List<StaffCredential>>> =
        isSalonOwnerFlow
            .flatMapLatest { isOwner ->
                if (isOwner) repository.observeStaffCredentials()
                else flowOf(emptyList())
            }
            .toUiStateFlow("staff_credentials")

    val ownerVaultState: StateFlow<UiState<OwnerVault?>> =
        _portalSession
            .map { it is PortalSession.Owner }
            .distinctUntilChanged()
            .flatMapLatest { unlocked ->
                if (unlocked) repository.observeOwnerVault()
                else flowOf(null)
            }
            .toUiStateFlow("owner_vault")

    fun notify(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    fun isOwnerAccount(): Boolean {
        if (repository.isBootstrappedAdmin()) return true
        val ownerId = (salonSettingsState.value as? UiState.Success)?.data?.ownerId ?: ""
        return ownerId.isBlank() || ownerId == currentUserId
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun signOutPortal() {
        _authError.value = null
        _isAuthBusy.value = false
        _portalSession.value = PortalSession.LoggedOut
    }

    fun loginClientWithWhatsApp(mobile: String, name: String) {
        viewModelScope.launch {
            _seedCompleted.first { it }
            val loadedSettings = salonSettingsState.first { it !is UiState.Loading }
            val loadedClients = clientsState.first { it !is UiState.Loading }
            val settings = (loadedSettings as? UiState.Success)?.data ?: SalonSettings()
            val existingClients = (loadedClients as? UiState.Success)?.data ?: emptyList()
            val result = repository.upsertClientOnLogin(
                ownerId = settings.ownerId,
                mobile = mobile,
                name = name,
                existingClients = existingClients,
            )
            result.onSuccess { client ->
                _portalSession.value = PortalSession.Client(client.id, client.name, client.mobile)
                notify("Welcome to ${settings.salonName}, ${client.name}!")
            }.onFailure { err ->
                notify(err.message ?: "Unable to sign in.")
            }
        }
    }

    fun loginStylist(identifier: String, pin: String) {
        viewModelScope.launch {
            _seedCompleted.first { it }
            val loadedCreds = staffCredentialsState.first { it !is UiState.Loading }
            val loadedStaff = staffState.first { it !is UiState.Loading }
            val creds = (loadedCreds as? UiState.Success)?.data ?: emptyList()
            val staffList = (loadedStaff as? UiState.Success)?.data ?: emptyList()
            if (creds.isEmpty() && !isOwnerAccount()) {
                val msg = "Stylist PIN sign-in requires the Salon Owner's authorized Google session."
                _authError.value = msg
                notify(msg)
                return@launch
            }
            val cleanIdent = identifier.trim().lowercase()

            val credMatch = creds.firstOrNull {
                it.mobile == cleanIdent || it.staffCode.lowercase() == cleanIdent
            }
            if (credMatch == null) {
                val msg = "Staff ID or Mobile Number not found."
                _authError.value = msg
                notify(msg)
                return@launch
            }
            if (credMatch.pin != pin.trim()) {
                val msg = "Invalid 4-digit Staff PIN."
                _authError.value = msg
                notify(msg)
                return@launch
            }
            val staff = staffList.firstOrNull { it.id == credMatch.staffId }
            if (staff == null) {
                val msg = "Staff profile no longer exists."
                _authError.value = msg
                notify(msg)
                return@launch
            }
            _authError.value = null
            _portalSession.value = PortalSession.Stylist(staff.id, staff.fullName)
            notify("Signed in as ${staff.fullName}")
        }
    }

    fun verifyOwnerStep1(identity: String, password: String, onStep1Ok: () -> Unit) {
        viewModelScope.launch {
            _isAuthBusy.value = true
            _authError.value = null
            try {
                _seedCompleted.first { it }
                val vaultRes = repository.ensureOwnerVaultReady()
                vaultRes.onSuccess { vault ->
                    if (vault == null) {
                        val msg = "Owner vault is locked to the Salon Owner Google account (ashish.ashish331@gmail.com). Tap Switch Google Account below."
                        _authError.value = msg
                        notify(msg)
                        return@onSuccess
                    }
                    val clean = identity.trim().lowercase()
                    val identityDigits = identity.filter { it.isDigit() }
                    val vaultPhoneDigits = vault.ownerPhone.filter { it.isDigit() }
                    val phoneMatches = identityDigits.length >= 10 &&
                        vaultPhoneDigits.length >= 10 &&
                        identityDigits.takeLast(10) == vaultPhoneDigits.takeLast(10)
                    val validId = clean == vault.ownerEmail.trim().lowercase() ||
                        clean == vault.ownerPhone.trim().lowercase() ||
                        phoneMatches
                    val validPassword = password == vault.ownerPassword || password.trim() == vault.ownerPassword
                    if (!validId || !validPassword) {
                        val msg = "Invalid Admin Email/Phone or Password."
                        _authError.value = msg
                        notify(msg)
                        return@onSuccess
                    }
                    _authError.value = null
                    onStep1Ok()
                    notify("Step 1 verified. Enter your 2-Step Security PIN.")
                }.onFailure { err ->
                    val isPerm = (err as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                    val msg = if (isPerm) {
                        "Owner access requires the Salon Owner Google account (ashish.ashish331@gmail.com). Tap Switch Google Account below."
                    } else {
                        err.localizedMessage ?: "Unable to verify Admin credentials."
                    }
                    _authError.value = msg
                    notify(msg)
                }
            } finally {
                _isAuthBusy.value = false
            }
        }
    }

    fun verifyOwnerStep2(pin: String) {
        viewModelScope.launch {
            _isAuthBusy.value = true
            _authError.value = null
            try {
                val vaultRes = repository.ensureOwnerVaultReady()
                vaultRes.onSuccess { vault ->
                    if (vault != null && pin.trim() == vault.ownerPin.trim()) {
                        _authError.value = null
                        _portalSession.value = PortalSession.Owner
                        notify("Owner Dashboard unlocked.")
                    } else if (vault == null) {
                        val msg = "Owner vault unavailable. Switch to the Salon Owner Google account."
                        _authError.value = msg
                        notify(msg)
                    } else {
                        val msg = "Incorrect 2-Step Security PIN."
                        _authError.value = msg
                        notify(msg)
                    }
                }.onFailure { err ->
                    val msg = err.localizedMessage ?: "Unable to verify Security PIN."
                    _authError.value = msg
                    notify(msg)
                }
            } finally {
                _isAuthBusy.value = false
            }
        }
    }

    // ================= MUTATIONS =================

    fun updateSalonSettings(
        salonName: String,
        address: String,
        mobile: String,
        openTime: String,
        closeTime: String,
        weeklyOffDay: Long?,
    ) {
        val cleanName = salonName.trim()
        val cleanAddress = address.trim()
        val cleanMobile = mobile.filter { it.isDigit() }
        val cleanOpen = openTime.trim()
        val cleanClose = closeTime.trim()
        if (cleanName.length < 2 || cleanAddress.length < 3) {
            notify("Enter a valid salon name and address.")
            return
        }
        if (cleanMobile.length !in 10..15) {
            notify("Enter a valid 10-digit salon WhatsApp/phone number.")
            return
        }
        if (!isValidTime24h(cleanOpen) || !isValidTime24h(cleanClose) || timeToMinutes(cleanClose) <= timeToMinutes(cleanOpen)) {
            notify("Use HH:mm 24-hour format (e.g. 09:00 to 21:00) with closing after opening.")
            return
        }
        viewModelScope.launch {
            repository.updateSalonSettings(cleanName, cleanAddress, cleanMobile, cleanOpen, cleanClose, weeklyOffDay)
                .onSuccess { notify("Salon settings synced live!") }
                .onFailure { notify(it.message ?: "Failed to update settings.") }
        }
    }

    fun updateAppDownloadUrl(url: String) {
        val clean = url.trim()
        val isHttp = clean.startsWith("https://", ignoreCase = true) ||
            clean.startsWith("http://", ignoreCase = true)
        if (!isHttp || clean.length < 10 || clean.length > 300) {
            notify("Enter a valid download URL starting with https:// or http:// (max 300 chars).")
            return
        }
        viewModelScope.launch {
            repository.updateAppDownloadUrl(clean)
                .onSuccess { notify("Download link & QR code updated!") }
                .onFailure { notify(it.message ?: "Failed to update download link.") }
        }
    }

    fun updateAdminCredentials(
        email: String,
        phone: String,
        password: String,
        pin: String,
    ) {
        if (email.isBlank() || phone.length < 10 || password.length < 6 || pin.length != 4) {
            notify("Enter valid Admin Email, 10-digit Phone, Password (6+ chars), and 4-digit PIN.")
            return
        }
        viewModelScope.launch {
            repository.updateOwnerVault(email, phone, password, pin)
                .onSuccess { notify("Admin login credentials updated!") }
                .onFailure { notify(it.message ?: "Failed to update Admin credentials.") }
        }
    }

    fun addShopHoliday(
        holidayType: String,
        startDate: String,
        endDate: String,
        startTime: String,
        endTime: String,
        reason: String,
    ) {
        val cleanStart = startDate.trim()
        val cleanEnd = endDate.trim().ifBlank { cleanStart }
        val cleanStartTime = startTime.trim()
        val cleanEndTime = endTime.trim()
        val cleanReason = reason.trim()
        if (!isValidIsoDate(cleanStart) || !isValidIsoDate(cleanEnd)) {
            notify("Use YYYY-MM-DD format for holiday dates.")
            return
        }
        if (cleanReason.isBlank()) {
            notify("Enter a reason for the shop holiday/closure.")
            return
        }
        if (holidayType == "half_day" &&
            (!isValidTime24h(cleanStartTime) || !isValidTime24h(cleanEndTime) || timeToMinutes(cleanEndTime) <= timeToMinutes(cleanStartTime))
        ) {
            notify("Use HH:mm 24-hour format for half-day hours (e.g. 13:00 to 17:00).")
            return
        }
        viewModelScope.launch {
            val resolvedEnd = if (cleanEnd < cleanStart) cleanStart else cleanEnd
            repository.addShopHoliday(holidayType, cleanStart, resolvedEnd, cleanStartTime, cleanEndTime, cleanReason)
                .onSuccess { notify("Shop holiday / closure synced live!") }
                .onFailure { notify(it.message ?: "Failed to save holiday.") }
        }
    }

    fun deleteShopHoliday(holidayId: String) {
        viewModelScope.launch {
            repository.deleteShopHoliday(holidayId)
                .onSuccess { notify("Holiday removed.") }
                .onFailure { notify(it.message ?: "Failed to remove holiday.") }
        }
    }

    fun saveSeat(seatId: String?, seatNumber: String, label: String) {
        if (seatNumber.trim().isEmpty()) {
            notify("Enter a seat number (e.g. Seat 4).")
            return
        }
        viewModelScope.launch {
            repository.saveSeat(seatId, seatNumber.trim(), label.trim())
                .onSuccess { notify("Salon seat saved.") }
                .onFailure { notify(it.message ?: "Failed to save seat.") }
        }
    }

    fun deleteSeat(seatId: String) {
        viewModelScope.launch {
            val staffList = (staffState.value as? UiState.Success)?.data ?: emptyList()
            repository.deleteSeat(seatId, staffList)
                .onSuccess { notify("Seat deleted and unassigned.") }
                .onFailure { notify(it.message ?: "Failed to delete seat.") }
        }
    }

    fun saveStaff(
        staffId: String?,
        fullName: String,
        mobile: String,
        role: String,
        specialty: String,
        seatId: String,
        pin: String,
    ) {
        val cleanDigits = mobile.filter { it.isDigit() }
        val cleanPin = pin.filter { it.isDigit() }
        if (fullName.trim().length < 2 || cleanDigits.length != 10 || cleanPin.length != 4 || specialty.isBlank()) {
            notify("Enter valid Staff Name, 10-digit Mobile, 4-digit PIN, and Specialty.")
            return
        }
        viewModelScope.launch {
            val currentStaff = (staffState.value as? UiState.Success)?.data ?: emptyList()
            val code = if (staffId == null) {
                "STF${(currentStaff.size + 1).toString().padStart(2, '0')}"
            } else {
                currentStaff.firstOrNull { it.id == staffId }?.staffCode ?: "STF00"
            }
            repository.saveStaff(staffId, code, fullName.trim(), cleanDigits, role, specialty.trim(), seatId, cleanPin)
                .onSuccess { notify("Staff profile saved.") }
                .onFailure { notify(it.message ?: "Failed to save staff.") }
        }
    }

    fun toggleStaffAvailability(staff: StaffStylist) {
        viewModelScope.launch {
            repository.updateStaffAvailability(staff.id, available = !staff.available)
                .onSuccess { notify("${staff.fullName} marked ${if (!staff.available) "Available" else "Not Available"}.") }
                .onFailure { notify(it.message ?: "Failed to update availability.") }
        }
    }

    fun addStaffLeaveDate(staff: StaffStylist, dateIso: String) {
        val cleanDate = dateIso.trim()
        if (!isValidIsoDate(cleanDate)) {
            notify("Use YYYY-MM-DD date format (e.g. ${todayIso()}).")
            return
        }
        if (staff.leaveDates.contains(cleanDate)) {
            notify("Date already marked as leave.")
            return
        }
        viewModelScope.launch {
            repository.updateStaffAvailability(staff.id, leaveDates = staff.leaveDates + cleanDate)
                .onSuccess { notify("Leave date added.") }
                .onFailure { notify(it.message ?: "Failed to add leave.") }
        }
    }

    fun removeStaffLeaveDate(staff: StaffStylist, dateIso: String) {
        viewModelScope.launch {
            repository.updateStaffAvailability(staff.id, leaveDates = staff.leaveDates.filterNot { it == dateIso })
                .onSuccess { notify("Leave date removed.") }
                .onFailure { notify(it.message ?: "Failed to remove leave.") }
        }
    }

    fun addStaffBlockedWindow(
        staff: StaffStylist,
        dateIso: String,
        startTime: String,
        endTime: String,
        reason: String,
    ) {
        val cleanDate = dateIso.trim()
        val cleanStart = startTime.trim()
        val cleanEnd = endTime.trim()
        if (!isValidIsoDate(cleanDate)) {
            notify("Use YYYY-MM-DD format for break date.")
            return
        }
        if (!isValidTime24h(cleanStart) || !isValidTime24h(cleanEnd) || timeToMinutes(cleanEnd) <= timeToMinutes(cleanStart)) {
            notify("Use HH:mm 24-hour format (e.g. 13:00 to 14:00).")
            return
        }
        val newWin = BlockedWindow(
            id = "blk-${UUID.randomUUID().toString().take(6)}",
            date = cleanDate,
            startTime = cleanStart,
            endTime = cleanEnd,
            reason = reason.trim().ifBlank { "Unavailable" },
        )
        viewModelScope.launch {
            repository.updateStaffAvailability(staff.id, blockedWindows = staff.blockedWindows + newWin)
                .onSuccess { notify("Time block added.") }
                .onFailure { notify(it.message ?: "Failed to block time.") }
        }
    }

    fun removeStaffBlockedWindow(staff: StaffStylist, windowId: String) {
        viewModelScope.launch {
            repository.updateStaffAvailability(
                staff.id,
                blockedWindows = staff.blockedWindows.filterNot { it.id == windowId }
            ).onSuccess { notify("Time block removed.") }
        }
    }

    fun deleteStaff(staffId: String) {
        viewModelScope.launch {
            repository.deleteStaff(staffId)
                .onSuccess { notify("Staff removed & access revoked.") }
                .onFailure { notify(it.message ?: "Failed to delete staff.") }
        }
    }

    fun saveOffer(offerId: String?, title: String, subtitle: String, badge: String, validTill: String) {
        val cleanValidTill = validTill.trim()
        if (title.trim().isEmpty() || subtitle.trim().isEmpty()) {
            notify("Enter offer title and details.")
            return
        }
        if (cleanValidTill.isNotEmpty() && !isValidIsoDate(cleanValidTill)) {
            notify("Use YYYY-MM-DD format for Valid Till date (or leave blank).")
            return
        }
        viewModelScope.launch {
            repository.saveOffer(offerId, title.trim(), subtitle.trim(), badge.trim(), cleanValidTill)
                .onSuccess { notify("Offer synced to Client App!") }
                .onFailure { notify(it.message ?: "Failed to save offer.") }
        }
    }

    fun deleteOffer(offerId: String) {
        viewModelScope.launch {
            repository.deleteOffer(offerId)
                .onSuccess { notify("Offer deleted.") }
                .onFailure { notify(it.message ?: "Failed to delete offer.") }
        }
    }

    fun savePlan(
        planId: String?,
        title: String,
        category: String,
        durationMins: Long,
        priceLabel: String,
        description: String,
        active: Boolean = true,
    ) {
        if (title.trim().length < 2) {
            notify("Enter a valid plan or service title (2+ chars).")
            return
        }
        viewModelScope.launch {
            repository.savePlan(planId, title, category, durationMins, priceLabel, description, active)
                .onSuccess {
                    val label = if (category == "Membership Plan") "Membership plan" else "Service item"
                    notify(if (planId == null) "$label created & synced!" else "$label updated!")
                }
                .onFailure { notify(it.message ?: "Failed to save plan or service.") }
        }
    }

    fun togglePlanActive(plan: ServicePlan) {
        viewModelScope.launch {
            repository.togglePlanActive(plan.id, !plan.active)
                .onSuccess { notify("${plan.title} marked ${if (!plan.active) "Active" else "Paused"}.") }
                .onFailure { notify(it.message ?: "Failed to update status.") }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            repository.deletePlan(planId)
                .onSuccess { notify("Item deleted.") }
                .onFailure { notify(it.message ?: "Failed to delete item.") }
        }
    }

    fun updateClient(
        clientId: String,
        name: String,
        mobile: String,
        activePlanId: String?,
        planExpiryDate: String?,
        planExpired: Boolean,
        blocked: Boolean,
    ) {
        viewModelScope.launch {
            repository.updateClient(clientId, name, mobile, activePlanId, planExpiryDate, planExpired, blocked)
                .onSuccess { notify("Client updated.") }
                .onFailure { notify(it.message ?: "Failed to update client.") }
        }
    }

    fun updateMemberPlanExpiry(
        client: ClientProfile,
        activePlanId: String?,
        planExpiryDate: String?,
        planExpired: Boolean,
    ) {
        val cleanDate = planExpiryDate?.trim()?.takeIf { it.isNotBlank() }
        if (cleanDate != null && !isValidIsoDate(cleanDate)) {
            notify("Use YYYY-MM-DD date format for expiry date.")
            return
        }
        viewModelScope.launch {
            repository.updateMemberPlanExpiry(client.id, activePlanId, cleanDate, planExpired)
                .onSuccess { notify("Membership updated for ${client.name}.") }
                .onFailure { notify(it.message ?: "Failed to update membership.") }
        }
    }

    fun markMemberExpired(client: ClientProfile, expired: Boolean) {
        viewModelScope.launch {
            repository.markMemberExpired(client.id, expired)
                .onSuccess {
                    notify(
                        if (expired) "${client.name}'s membership marked EXPIRED."
                        else "${client.name}'s membership reactivated."
                    )
                }
                .onFailure { notify(it.message ?: "Failed to update expiry status.") }
        }
    }

    fun renewMemberPlan(client: ClientProfile, addDays: Int = 30) {
        val today = todayIso()
        val existing = client.planExpiryDate?.takeIf { isValidIsoDate(it) && it >= today }
        val baseDate = existing ?: today
        val newExpiry = addDaysIso(baseDate, addDays)
        viewModelScope.launch {
            repository.updateMemberPlanExpiry(client.id, client.activePlanId, newExpiry, false)
                .onSuccess { notify("Membership renewed till $newExpiry.") }
                .onFailure { notify(it.message ?: "Failed to renew membership.") }
        }
    }

    fun deleteClient(clientId: String) {
        viewModelScope.launch {
            val apts = (appointmentsState.value as? UiState.Success)?.data ?: emptyList()
            repository.deleteClient(clientId, apts)
                .onSuccess { notify("Client removed.") }
                .onFailure { notify(it.message ?: "Failed to delete client.") }
        }
    }

    fun createFreeBooking(
        clientId: String,
        clientName: String,
        clientMobile: String,
        stylist: StaffStylist,
        seatNumber: String,
        plan: ServicePlan,
        appointmentDate: String,
        timeSlot: String,
        onBooked: (Appointment) -> Unit,
    ) {
        viewModelScope.launch {
            val settings = (salonSettingsState.value as? UiState.Success)?.data ?: SalonSettings()
            repository.createAppointment(
                ownerId = settings.ownerId,
                clientId = clientId,
                clientName = clientName,
                clientMobile = clientMobile,
                stylist = stylist,
                seatNumber = seatNumber,
                plan = plan,
                appointmentDate = appointmentDate,
                timeSlot = timeSlot,
            ).onSuccess { apt ->
                notify("Free appointment confirmed!")
                onBooked(apt)
            }.onFailure {
                notify(it.message ?: "Failed to book appointment.")
            }
        }
    }

    fun updateAppointmentStatus(appointment: Appointment, newStatus: String) {
        viewModelScope.launch {
            repository.updateAppointmentStatus(appointment, newStatus)
                .onSuccess { notify("Appointment marked $newStatus.") }
                .onFailure { notify(it.message ?: "Failed to update appointment.") }
        }
    }

    fun rescheduleAppointment(appointmentId: String, newDate: String, newTimeSlot: String) {
        val cleanDate = newDate.trim()
        val cleanSlot = newTimeSlot.trim()
        if (!isValidIsoDate(cleanDate) || !isValidTime24h(cleanSlot)) {
            notify("Select a valid date (YYYY-MM-DD) and time (HH:mm).")
            return
        }
        viewModelScope.launch {
            repository.rescheduleAppointment(appointmentId, cleanDate, cleanSlot)
                .onSuccess { notify("Appointment rescheduled!") }
                .onFailure { notify(it.message ?: "Failed to reschedule.") }
        }
    }

    fun assignStylistToSeat(
        seat: SalonSeat,
        targetStylistId: String?,
        updatedSpecialty: String?,
    ) {
        val staffList = (staffState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            repository.assignStylistToSeat(seat.id, targetStylistId, updatedSpecialty, staffList)
                .onSuccess {
                    val stylistName = staffList.firstOrNull { it.id == targetStylistId }?.fullName
                    notify(
                        if (stylistName != null) "${seat.seatNumber} allotted to $stylistName!"
                        else "${seat.seatNumber} cleared to Unassigned."
                    )
                }
                .onFailure { notify(it.message ?: "Failed to update seat allocation.") }
        }
    }

    fun updateAppointmentAllocation(
        appointment: Appointment,
        newDate: String,
        newTimeSlot: String,
        stylist: StaffStylist?,
        seatNumber: String,
        plan: ServicePlan?,
    ) {
        val cleanDate = newDate.trim()
        val cleanSlot = newTimeSlot.trim()
        if (!isValidIsoDate(cleanDate) || !isValidTime24h(cleanSlot)) {
            notify("Use YYYY-MM-DD date and HH:mm 24-hour time format.")
            return
        }
        val resolvedStylistId = stylist?.id ?: appointment.stylistId
        val resolvedStylistName = stylist?.fullName ?: appointment.stylistName
        val resolvedSeat = seatNumber.trim().ifBlank { appointment.seatNumber }
        val resolvedPlanId = plan?.id ?: appointment.planId
        val resolvedServiceName = plan?.title ?: appointment.serviceName
        viewModelScope.launch {
            repository.updateAppointmentAllocation(
                appointmentId = appointment.id,
                newDate = cleanDate,
                newTimeSlot = cleanSlot,
                stylistId = resolvedStylistId,
                stylistName = resolvedStylistName,
                seatNumber = resolvedSeat,
                planId = resolvedPlanId,
                serviceName = resolvedServiceName,
            ).onSuccess {
                notify("Seat, style & slot updated for ${appointment.clientName}!")
            }.onFailure {
                notify(it.message ?: "Failed to update booking allocation.")
            }
        }
    }
}
