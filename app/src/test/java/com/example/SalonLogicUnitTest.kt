package com.example

import com.example.data.Appointment
import com.example.data.BlockedWindow
import com.example.data.BookedSlot
import com.example.data.ClientProfile
import com.example.data.DEFAULT_SALON_APP_URL
import com.example.data.MemberPlanStatus
import com.example.data.SalonSettings
import com.example.data.ShopHoliday
import com.example.data.StaffStylist
import com.example.data.formatTime12h
import com.example.data.generateHourlySlots
import com.example.data.getAppointmentHolidayImpact
import com.example.data.getMemberPlanStatus
import com.example.data.getShopDayStatus
import com.example.data.getSlotAvailability
import com.example.data.isValidIsoDate
import com.example.data.isValidTime24h
import com.example.util.QrCodeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SalonLogicUnitTest {

    @Test
    fun `date and 24h time validation rules accept valid inputs and reject invalid`() {
        assertTrue(isValidIsoDate("2026-12-04"))
        assertFalse(isValidIsoDate("2026-02-30"))
        assertFalse(isValidIsoDate("04-12-2026"))

        assertTrue(isValidTime24h("09:00"))
        assertTrue(isValidTime24h("21:30"))
        assertFalse(isValidTime24h("9:00"))
        assertFalse(isValidTime24h("25:00"))
    }

    @Test
    fun `hourly slot generation and 12h formatting match salon hours`() {
        val slots = generateHourlySlots("09:00", "13:00")
        assertEquals(listOf("09:00", "10:00", "11:00", "12:00"), slots)
        assertEquals("09:00 AM", formatTime12h("09:00"))
        assertEquals("01:00 PM", formatTime12h("13:00"))
    }

    @Test
    fun `slot availability enforces holidays leaves breaks and double bookings`() {
        val settings = SalonSettings(openTime = "09:00", closeTime = "21:00", weeklyOffDay = 2L) // Tuesday off
        val stylist = StaffStylist(
            id = "stf-1",
            fullName = "Sundar",
            available = true,
            leaveDates = listOf("2026-12-10"),
            blockedWindows = listOf(BlockedWindow("blk-1", "2026-12-11", "13:00", "14:00", "Lunch")),
        )
        val holidays = listOf(
            ShopHoliday(
                id = "hol-1",
                holidayType = "full_day",
                startDate = "2026-12-12",
                endDate = "2026-12-12",
                reason = "Festival",
            ),
            ShopHoliday(
                id = "hol-2",
                holidayType = "half_day",
                startDate = "2026-12-11",
                endDate = "2026-12-11",
                startTime = "17:00",
                endTime = "21:00",
                reason = "Maintenance",
            ),
        )
        val booked = listOf(
            BookedSlot(
                appointmentId = "apt-1",
                stylistId = "stf-1",
                appointmentDate = "2026-12-11",
                timeSlot = "10:00",
                status = "booked",
            )
        )

        // 2026-12-08 is a Tuesday -> Weekly Off
        assertTrue(getShopDayStatus("2026-12-08", settings, holidays).isFullClosed)
        assertFalse(getSlotAvailability("2026-12-10", "10:00", stylist, settings, holidays, booked).available)
        assertFalse(getSlotAvailability("2026-12-11", "13:00", stylist, settings, holidays, booked).available)
        assertFalse(getSlotAvailability("2026-12-11", "18:00", stylist, settings, holidays, booked).available)
        assertFalse(getSlotAvailability("2026-12-12", "10:00", stylist, settings, holidays, booked).available)

        // Conflict when booking new, allowed when rescheduling the same appointment
        assertFalse(getSlotAvailability("2026-12-11", "10:00", stylist, settings, holidays, booked).available)
        assertTrue(getSlotAvailability("2026-12-11", "10:00", stylist, settings, holidays, booked, excludeAppointmentId = "apt-1").available)
        assertTrue(getSlotAvailability("2026-12-11", "11:00", stylist, settings, holidays, booked).available)

        // Holiday impact flags booked appointment on closed day
        val impactedApt = Appointment(id = "apt-9", appointmentDate = "2026-12-12", timeSlot = "11:00", status = "booked")
        assertEquals("Festival", getAppointmentHolidayImpact(impactedApt, settings, holidays))
        val safeApt = Appointment(id = "apt-10", appointmentDate = "2026-12-11", timeSlot = "11:00", status = "booked")
        assertNull(getAppointmentHolidayImpact(safeApt, settings, holidays))
    }

    @Test
    fun `member plan status computes active expiring soon and expired accurately`() {
        val today = "2026-12-04"
        assertEquals(MemberPlanStatus.NONE, getMemberPlanStatus(ClientProfile(), today))
        assertEquals(
            MemberPlanStatus.EXPIRED,
            getMemberPlanStatus(ClientProfile(activePlanId = "plan-1", planExpiryDate = "2026-12-20", planExpired = true), today),
        )
        assertEquals(
            MemberPlanStatus.EXPIRED,
            getMemberPlanStatus(ClientProfile(activePlanId = "plan-1", planExpiryDate = "2026-12-03", planExpired = false), today),
        )
        assertEquals(
            MemberPlanStatus.EXPIRING_SOON,
            getMemberPlanStatus(ClientProfile(activePlanId = "plan-1", planExpiryDate = "2026-12-10", planExpired = false), today),
        )
        assertEquals(
            MemberPlanStatus.ACTIVE,
            getMemberPlanStatus(ClientProfile(activePlanId = "plan-1", planExpiryDate = "2026-12-25", planExpired = false), today),
        )
    }

    @Test
    fun `qr code generator produces valid ISO matrix structure across versions`() {
        val payloads = listOf(
            "https://hi.co",
            DEFAULT_SALON_APP_URL,
            "https://sundarhairsalon.example.com/download/sundar-salon-latest-release-universal-v2.apk?salon=mandalgarh&referral=VIP2026&utm_source=qr",
        )

        val matrices = payloads.map { QrCodeGenerator.encodeMatrix(it) }
        assertEquals(21, matrices[0].size) // Version 1
        assertTrue(matrices[1].size >= 37) // Default URL fits Version 5+
        assertTrue(matrices[2].size >= 45) // Long APK URL uses Version 7+ with version info

        matrices.forEach { m ->
            val n = m.size
            assertTrue(m.all { row -> row.size == n })

            // Verify all three 7x7 finder patterns
            val origins = listOf(0 to 0, 0 to (n - 7), (n - 7) to 0)
            origins.forEach { (top, left) ->
                for (dy in 0 until 7) {
                    for (dx in 0 until 7) {
                        val dist = maxOf(kotlin.math.abs(dy - 3), kotlin.math.abs(dx - 3))
                        val expectedDark = dist == 0 || dist == 1 || dist == 3
                        assertEquals("Finder mismatch at ($top,$left)+($dy,$dx)", expectedDark, m[top + dy][left + dx])
                    }
                }
            }

            // Verify dark module at (n - 8, 8)
            assertTrue(m[n - 8][8])

            // Verify timing patterns alternate at row 6 and col 6
            for (i in 8 until n - 8) {
                val expectedDark = i % 2 == 0
                assertEquals(expectedDark, m[6][i])
                assertEquals(expectedDark, m[i][6])
            }
        }
    }
}
