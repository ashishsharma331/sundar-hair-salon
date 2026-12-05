package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val SALON_ID = "sundar_hair_salon"
const val DEFAULT_SALON_APP_URL = "https://ais-pre-qp4wt33re7oq37ce3k2ef7-928046478036.asia-east1.run.app"

@Keep
@IgnoreExtraProperties
data class SalonSettings(
    @DocumentId val id: String = "",
    val salonId: String = SALON_ID,
    val ownerId: String = "",
    val salonName: String = "Sundar Hair Salon",
    val address: String = "Kota Road, Mandalgarh, Bhilwara (Raj.)",
    val mobile: String = "9829054321",
    val openTime: String = "09:00",
    val closeTime: String = "21:00",
    val weeklyOffDay: Long? = null,
    val appDownloadUrl: String = DEFAULT_SALON_APP_URL,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OwnerVault(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerEmail: String = "",
    val ownerPhone: String = "",
    val ownerPassword: String = "",
    val ownerPin: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ShopHoliday(
    @DocumentId val id: String = "",
    val salonId: String = SALON_ID,
    val ownerId: String = "",
    val holidayType: String = "full_day",
    val startDate: String = "",
    val endDate: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SalonSeat(
    @DocumentId val id: String = "",
    val salonId: String = SALON_ID,
    val ownerId: String = "",
    val seatNumber: String = "",
    val label: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BlockedWindow(
    val id: String = "",
    val date: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val reason: String = "",
)

@Keep
@IgnoreExtraProperties
data class StaffStylist(
    @DocumentId val id: String = "",
    val salonId: String = SALON_ID,
    val ownerId: String = "",
    val userId: String = "",
    val staffCode: String = "",
    val fullName: String = "",
    val role: String = "Senior Stylist",
    val specialty: String = "",
    val seatId: String = "",
    val available: Boolean = true,
    val leaveDates: List<String> = emptyList(),
    val blockedWindows: List<BlockedWindow> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StaffCredential(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val staffId: String = "",
    val staffCode: String = "",
    val mobile: String = "",
    val pin: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ServicePlan(
    @DocumentId val id: String = "",
    val salonId: String = SALON_ID,
    val ownerId: String = "",
    val title: String = "",
    val category: String = "Individual Service",
    val durationMins: Long = 30L,
    val priceLabel: String = "",
    val description: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PromoOffer(
    @DocumentId val id: String = "",
    val salonId: String = SALON_ID,
    val ownerId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badge: String = "OFFER",
    val validTill: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ClientProfile(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val userId: String = "",
    val name: String = "",
    val mobile: String = "",
    val activePlanId: String? = null,
    val planExpiryDate: String? = null,
    val planExpired: Boolean = false,
    val totalVisits: Long = 0L,
    val blocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Appointment(
    @DocumentId val id: String = "",
    val salonId: String = SALON_ID,
    val ownerId: String = "",
    val userId: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val clientMobile: String = "",
    val stylistId: String = "",
    val stylistName: String = "",
    val seatNumber: String = "",
    val planId: String = "",
    val serviceName: String = "",
    val appointmentDate: String = "",
    val timeSlot: String = "",
    val status: String = "booked",
    val bookingFee: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BookedSlot(
    @DocumentId val id: String = "",
    val salonId: String = SALON_ID,
    val ownerId: String = "",
    val userId: String = "",
    val appointmentId: String = "",
    val stylistId: String = "",
    val appointmentDate: String = "",
    val timeSlot: String = "",
    val status: String = "booked",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface PortalSession {
    data object LoggedOut : PortalSession
    data class Client(val clientId: String, val name: String, val mobile: String) : PortalSession
    data class Stylist(val staffId: String, val name: String) : PortalSession
    data object Owner : PortalSession
}
