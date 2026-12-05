package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class WeekdayOption(val value: Long, val label: String)

val SALON_WEEKDAYS = listOf(
    WeekdayOption(0L, "Sunday"),
    WeekdayOption(1L, "Monday"),
    WeekdayOption(2L, "Tuesday"),
    WeekdayOption(3L, "Wednesday"),
    WeekdayOption(4L, "Thursday"),
    WeekdayOption(5L, "Friday"),
    WeekdayOption(6L, "Saturday"),
)

data class ShopDayStatus(
    val isFullClosed: Boolean,
    val reason: String,
    val halfDayClosures: List<ShopHoliday>,
)

data class SlotAvailability(
    val available: Boolean,
    val reason: String,
)

fun todayIso(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Calendar.getInstance().time)
}

fun addDaysIso(baseDateIso: String, days: Int): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = sdf.parse(baseDateIso) ?: cal.time
    cal.add(Calendar.DAY_OF_MONTH, days)
    return sdf.format(cal.time)
}

fun formatDisplayDate(dateIso: String): String {
    if (dateIso.length != 10) return dateIso
    return try {
        val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outFmt = SimpleDateFormat("EEE, d MMM yyyy", Locale.ENGLISH)
        val parsed = inFmt.parse(dateIso) ?: return dateIso
        outFmt.format(parsed)
    } catch (_: Exception) {
        dateIso
    }
}

fun formatShortDayLabel(dateIso: String): Pair<String, String> {
    return try {
        val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = inFmt.parse(dateIso) ?: return "" to dateIso
        val dayFmt = SimpleDateFormat("EEE", Locale.ENGLISH)
        val numFmt = SimpleDateFormat("d", Locale.ENGLISH)
        dayFmt.format(parsed) to numFmt.format(parsed)
    } catch (_: Exception) {
        "" to dateIso
    }
}

fun formatTime12h(time24: String): String {
    val parts = time24.split(":")
    if (parts.size != 2) return time24
    val hour = parts[0].toIntOrNull() ?: return time24
    val minute = parts[1]
    val ampm = if (hour >= 12) "PM" else "AM"
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    return String.format(Locale.US, "%02d:%s %s", h12, minute, ampm)
}

fun timeToMinutes(timeStr: String): Int {
    val parts = timeStr.split(":")
    if (parts.size != 2) return 0
    val h = parts[0].toIntOrNull() ?: 0
    val m = parts[1].toIntOrNull() ?: 0
    return h * 60 + m
}

fun minutesToTime(totalMins: Int): String {
    val h = totalMins / 60
    val m = totalMins % 60
    return String.format(Locale.US, "%02d:%02d", h, m)
}

fun generateHourlySlots(openTime: String = "09:00", closeTime: String = "21:00"): List<String> {
    val start = timeToMinutes(openTime)
    val end = timeToMinutes(closeTime)
    if (end <= start) return emptyList()
    val slots = mutableListOf<String>()
    var t = start
    while (t <= end - 60) {
        slots.add(minutesToTime(t))
        t += 60
    }
    return slots
}

fun getDayOfWeekIndex(dateIso: String): Int? {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        cal.time = sdf.parse(dateIso) ?: return null
        // Calendar.SUNDAY = 1..Calendar.SATURDAY = 7 -> convert to 0..6
        cal.get(Calendar.DAY_OF_WEEK) - 1
    } catch (_: Exception) {
        null
    }
}

fun getShopDayStatus(
    dateIso: String,
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
): ShopDayStatus {
    if (dateIso.isBlank()) return ShopDayStatus(false, "", emptyList())

    val fullHoliday = holidays.firstOrNull {
        it.holidayType == "full_day" && dateIso >= it.startDate && dateIso <= it.endDate
    }
    if (fullHoliday != null) {
        return ShopDayStatus(
            isFullClosed = true,
            reason = fullHoliday.reason,
            halfDayClosures = emptyList(),
        )
    }

    val offDay = salonSettings.weeklyOffDay
    if (offDay != null) {
        val dow = getDayOfWeekIndex(dateIso)
        if (dow != null && dow.toLong() == offDay) {
            val label = SALON_WEEKDAYS.firstOrNull { it.value == offDay }?.label ?: "Weekly Off"
            return ShopDayStatus(
                isFullClosed = true,
                reason = "Weekly Off (Every $label)",
                halfDayClosures = emptyList(),
            )
        }
    }

    val halfDays = holidays.filter {
        it.holidayType == "half_day" && dateIso >= it.startDate && dateIso <= it.endDate
    }
    return ShopDayStatus(
        isFullClosed = false,
        reason = "",
        halfDayClosures = halfDays,
    )
}

fun isTimeInRange(slotTime: String, startTime: String, endTime: String): Boolean {
    val s = timeToMinutes(slotTime)
    val start = timeToMinutes(startTime)
    val end = timeToMinutes(endTime)
    return s in start until end
}

fun getSlotAvailability(
    dateIso: String,
    slotTime: String,
    stylist: StaffStylist?,
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
    bookedSlots: List<BookedSlot>,
    excludeAppointmentId: String? = null,
): SlotAvailability {
    val dayStatus = getShopDayStatus(dateIso, salonSettings, holidays)
    if (dayStatus.isFullClosed) {
        return SlotAvailability(false, "Shop Closed: ${dayStatus.reason}")
    }

    val halfClose = dayStatus.halfDayClosures.firstOrNull {
        isTimeInRange(slotTime, it.startTime, it.endTime)
    }
    if (halfClose != null) {
        return SlotAvailability(false, "Shop Closed (${halfClose.reason})")
    }

    if (stylist == null || !stylist.available) {
        return SlotAvailability(false, "Stylist Currently Unavailable")
    }

    if (stylist.leaveDates.contains(dateIso)) {
        return SlotAvailability(false, "Stylist on Leave")
    }

    val blockedWin = stylist.blockedWindows.firstOrNull {
        it.date == dateIso && isTimeInRange(slotTime, it.startTime, it.endTime)
    }
    if (blockedWin != null) {
        return SlotAvailability(false, blockedWin.reason.ifBlank { "Stylist Break" })
    }

    val conflict = bookedSlots.any { slot ->
        slot.appointmentId != excludeAppointmentId &&
            slot.status == "booked" &&
            slot.stylistId == stylist.id &&
            slot.appointmentDate == dateIso &&
            slot.timeSlot == slotTime
    }
    if (conflict) {
        return SlotAvailability(false, "Already Booked")
    }

    return SlotAvailability(true, "")
}

fun getAppointmentHolidayImpact(
    apt: Appointment,
    salonSettings: SalonSettings,
    holidays: List<ShopHoliday>,
): String? {
    if (apt.status != "booked") return null
    val dayStatus = getShopDayStatus(apt.appointmentDate, salonSettings, holidays)
    if (dayStatus.isFullClosed) return dayStatus.reason
    val halfClose = dayStatus.halfDayClosures.firstOrNull {
        isTimeInRange(apt.timeSlot, it.startTime, it.endTime)
    }
    if (halfClose != null) return "Emergency/Half-Day Closure: ${halfClose.reason}"
    return null
}

fun buildWhatsAppUri(mobile: String, message: String = ""): Uri {
    val digits = mobile.filter { it.isDigit() }
    val formatted = if (digits.length == 10) "91$digits" else digits
    return Uri.parse("https://wa.me/$formatted?text=${Uri.encode(message)}")
}

fun buildPhoneUri(mobile: String): Uri {
    val digits = mobile.filter { it.isDigit() }
    val formatted = if (digits.length == 10) "+91$digits" else "+$digits"
    return Uri.parse("tel:$formatted")
}

fun buildMapsUri(salonName: String, address: String): Uri {
    val query = Uri.encode("$salonName, $address")
    return Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
}

fun safeLaunchExternalUri(
    context: Context,
    uri: Uri,
    action: String = Intent.ACTION_VIEW,
    unavailableMessage: String = "No app found to handle this action.",
) {
    runCatching {
        context.startActivity(Intent(action, uri))
    }.onFailure {
        Toast.makeText(context, unavailableMessage, Toast.LENGTH_SHORT).show()
    }
}

fun isValidIsoDate(dateStr: String): Boolean {
    if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateStr)) return false
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        sdf.parse(dateStr) != null
    } catch (_: Exception) {
        false
    }
}

fun isValidTime24h(timeStr: String): Boolean =
    Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(timeStr.trim())

fun daysBetweenIso(fromIso: String, toIso: String): Int? {
    if (!isValidIsoDate(fromIso) || !isValidIsoDate(toIso)) return null
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val fromDate = sdf.parse(fromIso) ?: return null
        val toDate = sdf.parse(toIso) ?: return null
        ((toDate.time - fromDate.time) / 86_400_000L).toInt()
    } catch (_: Exception) {
        null
    }
}

enum class MemberPlanStatus {
    NONE,
    ACTIVE,
    EXPIRING_SOON,
    EXPIRED,
}

fun getMemberPlanStatus(
    client: ClientProfile,
    today: String = todayIso(),
): MemberPlanStatus {
    if (client.activePlanId.isNullOrBlank()) return MemberPlanStatus.NONE
    if (client.planExpired) return MemberPlanStatus.EXPIRED
    val exp = client.planExpiryDate
    if (!exp.isNullOrBlank() && isValidIsoDate(exp)) {
        if (exp < today) return MemberPlanStatus.EXPIRED
        val daysLeft = daysBetweenIso(today, exp) ?: return MemberPlanStatus.ACTIVE
        if (daysLeft in 0..7) return MemberPlanStatus.EXPIRING_SOON
    }
    return MemberPlanStatus.ACTIVE
}

