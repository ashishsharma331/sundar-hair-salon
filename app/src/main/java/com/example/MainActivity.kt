package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.GoogleAuthGateScreen
import com.example.auth.authStateFlow
import com.example.auth.signOutWithCleanup
import com.example.data.ClientProfile
import com.example.data.PortalSession
import com.example.data.SalonRepository
import com.example.data.SalonSettings
import com.example.data.UiState
import com.example.ui.SalonViewModel
import com.example.ui.screens.ClientPortalScreen
import com.example.ui.screens.OwnerPortalScreen
import com.example.ui.screens.PortalLoginScreen
import com.example.ui.screens.StylistPortalScreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SundarSalonTheme
import com.example.ui.theme.WarmGold
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SundarSalonTheme {
                SalonRootApp()
            }
        }
    }
}

@Composable
private fun SalonRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user == null) {
        GoogleAuthGateScreen(
            onAuthSuccess = { /* authStateFlow emits signed-in user automatically */ }
        )
    } else {
        key(user.uid) {
            val viewModel: SalonViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val firestore = FirebaseFirestore.getInstance(databaseId)
                        val repo = SalonRepository(
                            db = firestore,
                            auth = Firebase.auth,
                        )
                        SalonViewModel(
                            repository = repo,
                            currentUserId = user.uid,
                        )
                    }
                },
            )

            SalonAuthenticatedShell(
                viewModel = viewModel,
                googleUserLabel = user.email ?: user.displayName ?: "Google Account",
                onSwitchGoogleAccount = {
                    scope.launch {
                        viewModel.signOutPortal()
                        signOutWithCleanup(context)
                    }
                },
            )
        }
    }
}

@Composable
private fun SalonAuthenticatedShell(
    viewModel: SalonViewModel,
    googleUserLabel: String,
    onSwitchGoogleAccount: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var ownerStep by remember { mutableIntStateOf(1) }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val portalSession by viewModel.portalSession.collectAsStateWithLifecycle()
    val settingsState by viewModel.salonSettingsState.collectAsStateWithLifecycle()
    val holidaysState by viewModel.holidaysState.collectAsStateWithLifecycle()
    val seatsState by viewModel.seatsState.collectAsStateWithLifecycle()
    val staffState by viewModel.staffState.collectAsStateWithLifecycle()
    val credentialsState by viewModel.staffCredentialsState.collectAsStateWithLifecycle()
    val plansState by viewModel.plansState.collectAsStateWithLifecycle()
    val offersState by viewModel.offersState.collectAsStateWithLifecycle()
    val clientsState by viewModel.clientsState.collectAsStateWithLifecycle()
    val appointmentsState by viewModel.appointmentsState.collectAsStateWithLifecycle()
    val bookedSlotsState by viewModel.bookedSlotsState.collectAsStateWithLifecycle()
    val ownerVaultState by viewModel.ownerVaultState.collectAsStateWithLifecycle()
    val isAuthBusy by viewModel.isAuthBusy.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    val salonSettings = (settingsState as? UiState.Success)?.data ?: SalonSettings()
    val holidays = (holidaysState as? UiState.Success)?.data ?: emptyList()
    val seats = (seatsState as? UiState.Success)?.data ?: emptyList()
    val staffStylists = (staffState as? UiState.Success)?.data ?: emptyList()
    val staffCredentials = (credentialsState as? UiState.Success)?.data ?: emptyList()
    val plans = (plansState as? UiState.Success)?.data ?: emptyList()
    val offers = (offersState as? UiState.Success)?.data ?: emptyList()
    val clients = (clientsState as? UiState.Success)?.data ?: emptyList()
    val appointments = (appointmentsState as? UiState.Success)?.data ?: emptyList()
    val bookedSlots = (bookedSlotsState as? UiState.Success)?.data ?: emptyList()
    val ownerVault = (ownerVaultState as? UiState.Success)?.data

    Box(modifier = Modifier.fillMaxSize()) {
        when (val session = portalSession) {
            is PortalSession.LoggedOut -> {
                if (settingsState is UiState.Loading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = WarmGold, trackColor = ObsidianBlack)
                    }
                } else {
                    PortalLoginScreen(
                        salonSettings = salonSettings,
                        googleUserLabel = googleUserLabel,
                        isAuthBusy = isAuthBusy,
                        authError = authError,
                        onClearAuthError = viewModel::clearAuthError,
                        ownerStep = ownerStep,
                        onOwnerStepChange = { ownerStep = it },
                        onClientLogin = viewModel::loginClientWithWhatsApp,
                        onStylistLogin = viewModel::loginStylist,
                        onOwnerStep1 = viewModel::verifyOwnerStep1,
                        onOwnerStep2 = viewModel::verifyOwnerStep2,
                        onNotify = viewModel::notify,
                        onSwitchGoogleAccount = onSwitchGoogleAccount,
                    )
                }
            }

            is PortalSession.Client -> {
                val activeClient = clients.firstOrNull { it.id == session.clientId }
                    ?: ClientProfile(
                        id = session.clientId,
                        name = session.name,
                        mobile = session.mobile,
                    )
                if (activeClient.blocked) {
                    LaunchedEffect(activeClient.id) {
                        viewModel.notify("Your client account has been blocked by salon management.")
                        viewModel.signOutPortal()
                    }
                } else {
                    ClientPortalScreen(
                        client = activeClient,
                        salonSettings = salonSettings,
                        holidays = holidays,
                        offers = offers,
                        plans = plans,
                        staffStylists = staffStylists,
                        seats = seats,
                        appointments = appointments,
                        bookedSlots = bookedSlots,
                        onBookAppointment = { stylist, seatNumber, plan, date, slot, onBooked ->
                            viewModel.createFreeBooking(
                                clientId = activeClient.id,
                                clientName = activeClient.name,
                                clientMobile = activeClient.mobile,
                                stylist = stylist,
                                seatNumber = seatNumber,
                                plan = plan,
                                appointmentDate = date,
                                timeSlot = slot,
                                onBooked = onBooked,
                            )
                        },
                        onCancelAppointment = { apt ->
                            viewModel.updateAppointmentStatus(apt, "cancelled")
                        },
                        onRescheduleAppointment = viewModel::rescheduleAppointment,
                        onNotify = viewModel::notify,
                        onSignOutPortal = viewModel::signOutPortal,
                    )
                }
            }

            is PortalSession.Stylist -> {
                val liveStaff = staffStylists.firstOrNull { it.id == session.staffId }
                if (liveStaff == null) {
                    LaunchedEffect(session.staffId) {
                        viewModel.notify("Staff access revoked or removed.")
                        viewModel.signOutPortal()
                    }
                } else {
                    StylistPortalScreen(
                        stylist = liveStaff,
                        salonSettings = salonSettings,
                        seats = seats,
                        holidays = holidays,
                        appointments = appointments,
                        onToggleAvailability = { viewModel.toggleStaffAvailability(liveStaff) },
                        onAddLeaveDate = { d -> viewModel.addStaffLeaveDate(liveStaff, d) },
                        onRemoveLeaveDate = { d -> viewModel.removeStaffLeaveDate(liveStaff, d) },
                        onAddBlockedWindow = { d, s, e, r ->
                            viewModel.addStaffBlockedWindow(liveStaff, d, s, e, r)
                        },
                        onRemoveBlockedWindow = { winId ->
                            viewModel.removeStaffBlockedWindow(liveStaff, winId)
                        },
                        onMarkAppointment = viewModel::updateAppointmentStatus,
                        onSignOutPortal = viewModel::signOutPortal,
                    )
                }
            }

            is PortalSession.Owner -> {
                OwnerPortalScreen(
                    salonSettings = salonSettings,
                    holidays = holidays,
                    seats = seats,
                    staffStylists = staffStylists,
                    staffCredentials = staffCredentials,
                    plans = plans,
                    offers = offers,
                    clients = clients,
                    appointments = appointments,
                    ownerVault = ownerVault,
                    onUpdateSalonSettings = viewModel::updateSalonSettings,
                    onUpdateAdminCredentials = viewModel::updateAdminCredentials,
                    onAddHoliday = viewModel::addShopHoliday,
                    onDeleteHoliday = viewModel::deleteShopHoliday,
                    onSaveSeat = viewModel::saveSeat,
                    onAssignSeatAllocation = viewModel::assignStylistToSeat,
                    onDeleteSeat = viewModel::deleteSeat,
                    onSaveStaff = viewModel::saveStaff,
                    onToggleStaffAvailability = viewModel::toggleStaffAvailability,
                    onAddStaffLeave = viewModel::addStaffLeaveDate,
                    onRemoveStaffLeave = viewModel::removeStaffLeaveDate,
                    onDeleteStaff = viewModel::deleteStaff,
                    onSaveOffer = viewModel::saveOffer,
                    onDeleteOffer = viewModel::deleteOffer,
                    onSavePlan = viewModel::savePlan,
                    onTogglePlanActive = viewModel::togglePlanActive,
                    onDeletePlan = viewModel::deletePlan,
                    onUpdateClient = viewModel::updateClient,
                    onUpdateMemberPlanExpiry = viewModel::updateMemberPlanExpiry,
                    onMarkMemberExpired = viewModel::markMemberExpired,
                    onRenewMemberPlan = { member -> viewModel.renewMemberPlan(member) },
                    onDeleteClient = viewModel::deleteClient,
                    onMarkAppointment = viewModel::updateAppointmentStatus,
                    onUpdateAppointmentAllocation = viewModel::updateAppointmentAllocation,
                    onUpdateAppDownloadUrl = viewModel::updateAppDownloadUrl,
                    onNotify = viewModel::notify,
                    onSignOutPortal = {
                        ownerStep = 1
                        viewModel.signOutPortal()
                    },
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 84.dp, start = 16.dp, end = 16.dp),
        )
    }
}
