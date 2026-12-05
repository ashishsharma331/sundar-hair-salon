package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

class SalonRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be authenticated before accessing Firestore." }
        return uid
    }

    fun isBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals("ashish.ashish331@gmail.com", ignoreCase = true) ||
            user.phoneNumber == "+918824445666"
    }

    private fun <T> Flow<T>.guardFirestoreStream(path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, OperationType.LIST, path)
            }
            throw error
        }

    fun observeSalonSettings(): Flow<SalonSettings?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("salon_settings")
                .whereEqualTo("salonId", SALON_ID)
                .snapshots()
                .map { snap ->
                    snap.documents.firstOrNull()?.toObject(
                        SalonSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .guardFirestoreStream("salon_settings", uid)
        )
    }

    fun observeShopHolidays(): Flow<List<ShopHoliday>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("shop_holidays")
                .whereEqualTo("salonId", SALON_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ShopHoliday::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.startDate }
                }
                .guardFirestoreStream("shop_holidays", uid)
        )
    }

    fun observeSeats(): Flow<List<SalonSeat>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("seats")
                .whereEqualTo("salonId", SALON_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SalonSeat::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.seatNumber }
                }
                .guardFirestoreStream("seats", uid)
        )
    }

    fun observeStaffStylists(): Flow<List<StaffStylist>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("staff_stylists")
                .whereEqualTo("salonId", SALON_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        StaffStylist::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.staffCode }
                }
                .guardFirestoreStream("staff_stylists", uid)
        )
    }

    fun observePlans(): Flow<List<ServicePlan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("plans")
                .whereEqualTo("salonId", SALON_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ServicePlan::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .guardFirestoreStream("plans", uid)
        )
    }

    fun observeOffers(): Flow<List<PromoOffer>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("offers")
                .whereEqualTo("salonId", SALON_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PromoOffer::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .guardFirestoreStream("offers", uid)
        )
    }

    fun observeBookedSlots(): Flow<List<BookedSlot>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("booked_slots")
                .whereEqualTo("salonId", SALON_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        BookedSlot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .guardFirestoreStream("booked_slots", uid)
        )
    }

    fun observeClients(isOwner: Boolean): Flow<List<ClientProfile>> = flow {
        val uid = requireUserId()
        val query = if (isOwner && isBootstrappedAdmin()) {
            db.collection("clients")
        } else {
            val filterField = if (isOwner) "ownerId" else "userId"
            db.collection("clients").whereEqualTo(filterField, uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        ClientProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name }
                }
                .guardFirestoreStream("clients", uid)
        )
    }

    fun observeAppointments(isOwner: Boolean): Flow<List<Appointment>> = flow {
        val uid = requireUserId()
        val query = if (isOwner && isBootstrappedAdmin()) {
            db.collection("appointments")
        } else {
            val filterField = if (isOwner) "ownerId" else "userId"
            db.collection("appointments").whereEqualTo(filterField, uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        Appointment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareByDescending<Appointment> { it.appointmentDate }.thenBy { it.timeSlot })
                }
                .guardFirestoreStream("appointments", uid)
        )
    }

    fun observeStaffCredentials(): Flow<List<StaffCredential>> = flow {
        val uid = requireUserId()
        val query = if (isBootstrappedAdmin()) {
            db.collection("staff_credentials")
        } else {
            db.collection("staff_credentials").whereEqualTo("ownerId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        StaffCredential::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .guardFirestoreStream("staff_credentials", uid)
        )
    }

    suspend fun getOwnerVault(): Result<OwnerVault?> {
        val path = "salon_vault/owner_auth"
        return try {
            requireUserId()
            val snap = db.collection("salon_vault").document("owner_auth").get().await()
            val vault = snap.toObject(
                OwnerVault::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(vault)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    fun observeOwnerVault(): Flow<OwnerVault?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("salon_vault")
                .document("owner_auth")
                .snapshots()
                .map { snap ->
                    snap.toObject(
                        OwnerVault::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .guardFirestoreStream("salon_vault/owner_auth", uid)
        )
    }

    suspend fun updateOwnerVault(
        email: String,
        phone: String,
        password: String,
        pin: String,
    ): Result<Unit> {
        val path = "salon_vault/owner_auth"
        return try {
            requireUserId()
            db.collection("salon_vault").document("owner_auth").update(
                mapOf(
                    "ownerEmail" to email.trim(),
                    "ownerPhone" to phone.trim(),
                    "ownerPassword" to password,
                    "ownerPin" to pin.trim(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureOwnerVaultReady(): Result<OwnerVault?> {
        val path = "salon_vault/owner_auth"
        return try {
            val uid = requireUserId()
            val vaultRef = db.collection("salon_vault").document("owner_auth")
            val snap = vaultRef.get().await()
            if (snap.exists()) {
                if (snap.getString("ownerEmail") == "owner@sundarsalon.in" ||
                    snap.getString("ownerEmail").isNullOrBlank()
                ) {
                    vaultRef.update(
                        mapOf(
                            "ownerEmail" to "ashish.ashish331@gmail.com",
                            "ownerPhone" to "8824445666",
                            "ownerPassword" to "Ashish@1489",
                            "ownerPin" to "8456",
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                    val refreshed = vaultRef.get().await()
                    return Result.success(
                        refreshed.toObject(
                            OwnerVault::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    )
                }
                return Result.success(
                    snap.toObject(
                        OwnerVault::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                )
            }
            val settingsSnap = runCatching {
                db.collection("salon_settings").document("default").get().await()
            }.getOrNull()
            val settingsOwnerId = settingsSnap?.getString("ownerId")?.takeIf { it.isNotBlank() } ?: uid
            if (settingsOwnerId == uid || isBootstrappedAdmin()) {
                val vaultPayload = mapOf(
                    "ownerId" to settingsOwnerId,
                    "ownerEmail" to "ashish.ashish331@gmail.com",
                    "ownerPhone" to "8824445666",
                    "ownerPassword" to "Ashish@1489",
                    "ownerPin" to "8456",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                vaultRef.set(vaultPayload).await()
                val created = vaultRef.get().await()
                return Result.success(
                    created.toObject(
                        OwnerVault::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                )
            }
            Result.success(null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun seedInitialDataIfNeeded(): Result<Unit> {
        var currentPath = "salon_settings/default"
        return try {
            val uid = requireUserId()
            val existingSettings = db.collection("salon_settings").document("default").get().await()
            if (existingSettings.exists()) {
                val settingsOwnerId = existingSettings.getString("ownerId")?.takeIf { it.isNotBlank() } ?: uid
                val isAuthorizedAdmin = settingsOwnerId == uid || isBootstrappedAdmin()
                if (isAuthorizedAdmin) {
                    val vaultRef = db.collection("salon_vault").document("owner_auth")
                    val vaultSnap = runCatching { vaultRef.get().await() }.getOrNull()
                    if (vaultSnap == null || !vaultSnap.exists()) {
                        val vaultPayload = mapOf(
                            "ownerId" to settingsOwnerId,
                            "ownerEmail" to "ashish.ashish331@gmail.com",
                            "ownerPhone" to "8824445666",
                            "ownerPassword" to "Ashish@1489",
                            "ownerPin" to "8456",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                        runCatching { vaultRef.set(vaultPayload).await() }
                    } else if (vaultSnap.getString("ownerEmail") == "owner@sundarsalon.in" ||
                        vaultSnap.getString("ownerEmail").isNullOrBlank()
                    ) {
                        runCatching {
                            vaultRef.update(
                                mapOf(
                                    "ownerEmail" to "ashish.ashish331@gmail.com",
                                    "ownerPhone" to "8824445666",
                                    "ownerPassword" to "Ashish@1489",
                                    "ownerPin" to "8456",
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            ).await()
                        }
                    }

                    val today = todayIso()
                    runCatching {
                        val pln3 = db.collection("plans").document("pln-3").get().await()
                        if (pln3.exists() && pln3.getString("title") == "Executive Haircut & Wash") {
                            db.collection("plans").document("pln-3").update(
                                mapOf(
                                    "title" to "Hair Cut",
                                    "description" to "Precision scissor & clipper hair cut, wash & styling.",
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            ).await()
                        }
                        val pln4 = db.collection("plans").document("pln-4").get().await()
                        if (pln4.exists() && pln4.getString("title") == "Royal Beard Sculpt & Towel") {
                            db.collection("plans").document("pln-4").update(
                                mapOf(
                                    "title" to "Beard Cut",
                                    "durationMins" to 20L,
                                    "description" to "Sharp beard cut, razor line-up & nourishing beard oil.",
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            ).await()
                        }
                        listOf("cli-1" to 25, "cli-3" to 5).forEach { (cid, days) ->
                            val cSnap = db.collection("clients").document(cid).get().await()
                            if (cSnap.exists() && !cSnap.getString("activePlanId").isNullOrBlank() && cSnap.getString("planExpiryDate").isNullOrBlank()) {
                                db.collection("clients").document(cid).update(
                                    mapOf(
                                        "planExpiryDate" to addDaysIso(today, days),
                                        "planExpired" to false,
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    )
                                ).await()
                            }
                        }
                    }
                }
                return Result.success(Unit)
            }

            // 1. Create salon_settings/default first so isSalonOwner() rules pass on child writes
            val settingsPayload = mapOf(
                "salonId" to SALON_ID,
                "ownerId" to uid,
                "salonName" to "Sundar Hair Salon",
                "address" to "Kota Road, Mandalgarh, Bhilwara (Raj.)",
                "mobile" to "9829054321",
                "openTime" to "09:00",
                "closeTime" to "21:00",
                "appDownloadUrl" to DEFAULT_SALON_APP_URL,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("salon_settings").document("default").set(settingsPayload).await()

            // 2. Create Admin-managed owner vault
            currentPath = "salon_vault/owner_auth"
            val vaultPayload = mapOf(
                "ownerId" to uid,
                "ownerEmail" to "ashish.ashish331@gmail.com",
                "ownerPhone" to "8824445666",
                "ownerPassword" to "Ashish@1489",
                "ownerPin" to "8456",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("salon_vault").document("owner_auth").set(vaultPayload).await()

            // 3. Batch-populate seats, staff, credentials, plans, offers, holidays, clients, appointments
            currentPath = "seed_batch"
            val today = todayIso()
            val tomorrow = addDaysIso(today, 1)
            val holidayDate = addDaysIso(today, 3)
            val batch = db.batch()

            val seatRows = listOf(
                Triple("seat-1", "Seat 1", "VIP Gold Chair"),
                Triple("seat-2", "Seat 2", "Classic Styling Station"),
                Triple("seat-3", "Seat 3", "Beard & Grooming Bay"),
            )
            seatRows.forEach { (id, num, label) ->
                batch.set(
                    db.collection("seats").document(id),
                    mapOf(
                        "salonId" to SALON_ID,
                        "ownerId" to uid,
                        "seatNumber" to num,
                        "label" to label,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            data class SeedStaff(
                val id: String,
                val code: String,
                val name: String,
                val mobile: String,
                val role: String,
                val specialty: String,
                val seatId: String,
                val pin: String,
            )

            val staffRows = listOf(
                SeedStaff("stf-1", "STF01", "Rajesh Kumawat", "9829111222", "Senior Stylist", "Haircut, Fade & Bridal Styling", "seat-1", "1234"),
                SeedStaff("stf-2", "STF02", "Vikram Rathore", "9829333444", "Barber", "Beard Sculpting & Hot Towel Shave", "seat-3", "2345"),
                SeedStaff("stf-3", "STF03", "Pankaj Sharma", "9829555666", "Junior Stylist", "Hair Color, Keratin & Hair Spa", "seat-2", "3456"),
            )
            staffRows.forEach { st ->
                batch.set(
                    db.collection("staff_stylists").document(st.id),
                    mapOf(
                        "salonId" to SALON_ID,
                        "ownerId" to uid,
                        "userId" to uid,
                        "staffCode" to st.code,
                        "fullName" to st.name,
                        "role" to st.role,
                        "specialty" to st.specialty,
                        "seatId" to st.seatId,
                        "available" to true,
                        "leaveDates" to emptyList<String>(),
                        "blockedWindows" to emptyList<Map<String, String>>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.set(
                    db.collection("staff_credentials").document(st.id),
                    mapOf(
                        "ownerId" to uid,
                        "staffId" to st.id,
                        "staffCode" to st.code,
                        "mobile" to st.mobile,
                        "pin" to st.pin,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            data class SeedPlan(
                val id: String,
                val title: String,
                val category: String,
                val mins: Long,
                val price: String,
                val desc: String,
            )

            val planRows = listOf(
                SeedPlan("pln-1", "Royal Gold Monthly Pass", "Membership Plan", 45L, "₹999 / Month", "Unlimited classic hair cuts, beard grooming & 1 head massage per month."),
                SeedPlan("pln-2", "Groom & Bridal Signature", "Membership Plan", 60L, "₹2,499 Package", "Complete keratin facial, hair styling, detan & luxury beard spa."),
                SeedPlan("pln-3", "Hair Cut", "Individual Service", 30L, "₹150 at Salon", "Precision scissor & clipper hair cut, wash & styling."),
                SeedPlan("pln-4", "Beard Cut", "Individual Service", 20L, "₹100 at Salon", "Sharp beard cut, razor line-up & nourishing beard oil."),
                SeedPlan("pln-5", "Loreal Hair Color & Spa", "Individual Service", 60L, "₹650 at Salon", "Ammonia-free rich color with deep conditioning hair spa."),
            )
            planRows.forEach { pl ->
                batch.set(
                    db.collection("plans").document(pl.id),
                    mapOf(
                        "salonId" to SALON_ID,
                        "ownerId" to uid,
                        "title" to pl.title,
                        "category" to pl.category,
                        "durationMins" to pl.mins,
                        "priceLabel" to pl.price,
                        "description" to pl.desc,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            batch.set(
                db.collection("offers").document("off-1"),
                mapOf(
                    "salonId" to SALON_ID,
                    "ownerId" to uid,
                    "title" to "Festive Grooming Combo — 25% OFF",
                    "subtitle" to "Haircut + Beard Sculpt + Charcoal Detan at special Mandalgarh rates.",
                    "badge" to "LIMITED OFFER",
                    "validTill" to addDaysIso(today, 20),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("offers").document("off-2"),
                mapOf(
                    "salonId" to SALON_ID,
                    "ownerId" to uid,
                    "title" to "Free Hair Spa on Gold Pass",
                    "subtitle" to "Upgrade to Royal Gold Monthly Pass and enjoy a complimentary keratin spa.",
                    "badge" to "MEMBERSHIP",
                    "validTill" to addDaysIso(today, 30),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            batch.set(
                db.collection("shop_holidays").document("hol-1"),
                mapOf(
                    "salonId" to SALON_ID,
                    "ownerId" to uid,
                    "holidayType" to "full_day",
                    "startDate" to holidayDate,
                    "endDate" to holidayDate,
                    "reason" to "Mandalgarh Local Fair & Shop Maintenance",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            data class SeedClient(val id: String, val name: String, val mobile: String, val planId: String?, val expiryDate: String?, val visits: Long)
            val clientRows = listOf(
                SeedClient("cli-1", "Aarav Meena", "9828012345", "pln-1", addDaysIso(today, 25), 7L),
                SeedClient("cli-2", "Devendra Singh", "9929098765", null, null, 3L),
                SeedClient("cli-3", "Harshvardhan Jain", "9414056789", "pln-2", addDaysIso(today, 5), 5L),
            )
            clientRows.forEach { cl ->
                val map = mutableMapOf<String, Any>(
                    "ownerId" to uid,
                    "userId" to uid,
                    "name" to cl.name,
                    "mobile" to cl.mobile,
                    "planExpired" to false,
                    "totalVisits" to cl.visits,
                    "blocked" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cl.planId != null) map["activePlanId"] = cl.planId
                if (cl.expiryDate != null) map["planExpiryDate"] = cl.expiryDate
                batch.set(db.collection("clients").document(cl.id), map)
            }

            data class SeedApt(
                val id: String,
                val clientId: String,
                val clientName: String,
                val clientMobile: String,
                val stylistId: String,
                val stylistName: String,
                val seatNum: String,
                val planId: String,
                val serviceName: String,
                val date: String,
                val slot: String,
                val status: String,
            )

            val aptRows = listOf(
                SeedApt("apt-1", "cli-1", "Aarav Meena", "9828012345", "stf-1", "Rajesh Kumawat", "Seat 1", "pln-3", "Hair Cut", today, "10:00", "booked"),
                SeedApt("apt-2", "cli-2", "Devendra Singh", "9929098765", "stf-2", "Vikram Rathore", "Seat 3", "pln-4", "Beard Cut", today, "11:00", "completed"),
                SeedApt("apt-3", "cli-3", "Harshvardhan Jain", "9414056789", "stf-3", "Pankaj Sharma", "Seat 2", "pln-5", "Loreal Hair Color & Spa", tomorrow, "15:00", "booked"),
                SeedApt("apt-4", "cli-1", "Aarav Meena", "9828012345", "stf-1", "Rajesh Kumawat", "Seat 1", "pln-1", "Royal Gold Monthly Pass", holidayDate, "12:00", "booked"),
            )
            aptRows.forEach { a ->
                batch.set(
                    db.collection("appointments").document(a.id),
                    mapOf(
                        "salonId" to SALON_ID,
                        "ownerId" to uid,
                        "userId" to uid,
                        "clientId" to a.clientId,
                        "clientName" to a.clientName,
                        "clientMobile" to a.clientMobile,
                        "stylistId" to a.stylistId,
                        "stylistName" to a.stylistName,
                        "seatNumber" to a.seatNum,
                        "planId" to a.planId,
                        "serviceName" to a.serviceName,
                        "appointmentDate" to a.date,
                        "timeSlot" to a.slot,
                        "status" to a.status,
                        "bookingFee" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.set(
                    db.collection("booked_slots").document(a.id),
                    mapOf(
                        "salonId" to SALON_ID,
                        "ownerId" to uid,
                        "userId" to uid,
                        "appointmentId" to a.id,
                        "stylistId" to a.stylistId,
                        "appointmentDate" to a.date,
                        "timeSlot" to a.slot,
                        "status" to a.status,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun updateSalonSettings(
        salonName: String,
        address: String,
        mobile: String,
        openTime: String,
        closeTime: String,
        weeklyOffDay: Long?,
    ): Result<Unit> {
        val path = "salon_settings/default"
        return try {
            requireUserId()
            db.collection("salon_settings").document("default").update(
                mapOf(
                    "salonName" to salonName.trim(),
                    "address" to address.trim(),
                    "mobile" to mobile.trim(),
                    "openTime" to openTime.trim(),
                    "closeTime" to closeTime.trim(),
                    "weeklyOffDay" to weeklyOffDay,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppDownloadUrl(appDownloadUrl: String): Result<Unit> {
        val path = "salon_settings/default"
        return try {
            requireUserId()
            db.collection("salon_settings").document("default").update(
                mapOf(
                    "appDownloadUrl" to appDownloadUrl.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addShopHoliday(
        holidayType: String,
        startDate: String,
        endDate: String,
        startTime: String,
        endTime: String,
        reason: String,
    ): Result<Unit> {
        val id = "hol-${UUID.randomUUID().toString().take(8)}"
        val path = "shop_holidays/$id"
        return try {
            val uid = requireUserId()
            val payload = mutableMapOf<String, Any>(
                "salonId" to SALON_ID,
                "ownerId" to uid,
                "holidayType" to holidayType,
                "startDate" to startDate,
                "endDate" to endDate,
                "reason" to reason.trim(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (holidayType == "half_day") {
                payload["startTime"] = startTime
                payload["endTime"] = endTime
            }
            db.collection("shop_holidays").document(id).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteShopHoliday(holidayId: String): Result<Unit> {
        val path = "shop_holidays/$holidayId"
        return try {
            requireUserId()
            db.collection("shop_holidays").document(holidayId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSeat(seatId: String?, seatNumber: String, label: String): Result<Unit> {
        val id = seatId ?: "seat-${UUID.randomUUID().toString().take(8)}"
        val path = "seats/$id"
        return try {
            val uid = requireUserId()
            if (seatId == null) {
                db.collection("seats").document(id).set(
                    mapOf(
                        "salonId" to SALON_ID,
                        "ownerId" to uid,
                        "seatNumber" to seatNumber.trim(),
                        "label" to label.trim().ifBlank { "Styling Chair" },
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                db.collection("seats").document(id).update(
                    mapOf(
                        "seatNumber" to seatNumber.trim(),
                        "label" to label.trim().ifBlank { "Styling Chair" },
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSeat(seatId: String, staffToUnassign: List<StaffStylist>): Result<Unit> {
        val path = "seats/$seatId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("seats").document(seatId))
            staffToUnassign.filter { it.seatId == seatId }.forEach { st ->
                batch.update(
                    db.collection("staff_stylists").document(st.id),
                    mapOf("seatId" to "", "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStaff(
        staffId: String?,
        staffCode: String,
        fullName: String,
        mobile: String,
        role: String,
        specialty: String,
        seatId: String,
        pin: String,
    ): Result<Unit> {
        val id = staffId ?: "stf-${UUID.randomUUID().toString().take(8)}"
        val path = "staff_stylists/$id"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            if (staffId == null) {
                batch.set(
                    db.collection("staff_stylists").document(id),
                    mapOf(
                        "salonId" to SALON_ID,
                        "ownerId" to uid,
                        "userId" to uid,
                        "staffCode" to staffCode.trim(),
                        "fullName" to fullName.trim(),
                        "role" to role,
                        "specialty" to specialty.trim(),
                        "seatId" to seatId,
                        "available" to true,
                        "leaveDates" to emptyList<String>(),
                        "blockedWindows" to emptyList<Map<String, String>>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.set(
                    db.collection("staff_credentials").document(id),
                    mapOf(
                        "ownerId" to uid,
                        "staffId" to id,
                        "staffCode" to staffCode.trim(),
                        "mobile" to mobile.trim(),
                        "pin" to pin.trim(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else {
                batch.update(
                    db.collection("staff_stylists").document(id),
                    mapOf(
                        "fullName" to fullName.trim(),
                        "role" to role,
                        "specialty" to specialty.trim(),
                        "seatId" to seatId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.update(
                    db.collection("staff_credentials").document(id),
                    mapOf(
                        "mobile" to mobile.trim(),
                        "pin" to pin.trim(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStaffAvailability(
        staffId: String,
        available: Boolean? = null,
        leaveDates: List<String>? = null,
        blockedWindows: List<BlockedWindow>? = null,
    ): Result<Unit> {
        val path = "staff_stylists/$staffId"
        return try {
            requireUserId()
            val payload = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (available != null) payload["available"] = available
            if (leaveDates != null) payload["leaveDates"] = leaveDates
            if (blockedWindows != null) {
                payload["blockedWindows"] = blockedWindows.map {
                    mapOf(
                        "id" to it.id,
                        "date" to it.date,
                        "startTime" to it.startTime,
                        "endTime" to it.endTime,
                        "reason" to it.reason,
                    )
                }
            }
            db.collection("staff_stylists").document(staffId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStaff(staffId: String): Result<Unit> {
        val path = "staff_stylists/$staffId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("staff_stylists").document(staffId))
            batch.delete(db.collection("staff_credentials").document(staffId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveOffer(
        offerId: String?,
        title: String,
        subtitle: String,
        badge: String,
        validTill: String,
    ): Result<Unit> {
        val id = offerId ?: "off-${UUID.randomUUID().toString().take(8)}"
        val path = "offers/$id"
        return try {
            val uid = requireUserId()
            if (offerId == null) {
                val payload = mutableMapOf<String, Any>(
                    "salonId" to SALON_ID,
                    "ownerId" to uid,
                    "title" to title.trim(),
                    "subtitle" to subtitle.trim(),
                    "badge" to badge.trim().ifBlank { "OFFER" },
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (validTill.isNotBlank()) payload["validTill"] = validTill.trim()
                db.collection("offers").document(id).set(payload).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "title" to title.trim(),
                    "subtitle" to subtitle.trim(),
                    "badge" to badge.trim().ifBlank { "OFFER" },
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (validTill.isNotBlank()) payload["validTill"] = validTill.trim()
                db.collection("offers").document(id).update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOffer(offerId: String): Result<Unit> {
        val path = "offers/$offerId"
        return try {
            requireUserId()
            db.collection("offers").document(offerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun savePlan(
        planId: String?,
        title: String,
        category: String,
        durationMins: Long,
        priceLabel: String,
        description: String,
        active: Boolean = true,
    ): Result<Unit> {
        val id = planId ?: "pln-${UUID.randomUUID().toString().take(8)}"
        val path = "plans/$id"
        val cleanTitle = title.trim().take(80)
        val cleanCategory = if (category == "Membership Plan") "Membership Plan" else "Individual Service"
        val cleanDuration = durationMins.coerceIn(5L, 480L)
        val cleanPrice = priceLabel.trim().ifBlank { "₹0 at Salon" }.take(40)
        val cleanDesc = description.trim().ifBlank { "$cleanTitle service" }.let {
            if (it.length < 2) "$it Service" else it
        }.take(200)
        return try {
            val uid = requireUserId()
            if (planId == null) {
                db.collection("plans").document(id).set(
                    mapOf(
                        "salonId" to SALON_ID,
                        "ownerId" to uid,
                        "title" to cleanTitle,
                        "category" to cleanCategory,
                        "durationMins" to cleanDuration,
                        "priceLabel" to cleanPrice,
                        "description" to cleanDesc,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                db.collection("plans").document(id).update(
                    mapOf(
                        "title" to cleanTitle,
                        "category" to cleanCategory,
                        "durationMins" to cleanDuration,
                        "priceLabel" to cleanPrice,
                        "description" to cleanDesc,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePlanActive(planId: String, active: Boolean): Result<Unit> {
        val path = "plans/$planId"
        return try {
            requireUserId()
            db.collection("plans").document(planId).update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlan(planId: String): Result<Unit> {
        val path = "plans/$planId"
        return try {
            requireUserId()
            db.collection("plans").document(planId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertClientOnLogin(
        ownerId: String,
        mobile: String,
        name: String,
        existingClients: List<ClientProfile>,
    ): Result<ClientProfile> {
        val path = "clients"
        return try {
            val uid = requireUserId()
            val match = existingClients.firstOrNull { it.mobile == mobile }
            if (match != null) {
                if (match.blocked) {
                    return Result.failure(IllegalStateException("This account has been blocked by the Salon Owner."))
                }
                return Result.success(match)
            }
            val id = "cli-${UUID.randomUUID().toString().take(8)}"
            val cleanName = name.trim().ifBlank { "Guest ${mobile.takeLast(4)}" }
            val payload = mapOf(
                "ownerId" to ownerId.ifBlank { uid },
                "userId" to uid,
                "name" to cleanName,
                "mobile" to mobile,
                "planExpired" to false,
                "totalVisits" to 0L,
                "blocked" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("clients").document(id).set(payload).await()
            Result.success(
                ClientProfile(
                    id = id,
                    ownerId = ownerId.ifBlank { uid },
                    userId = uid,
                    name = cleanName,
                    mobile = mobile,
                    activePlanId = null,
                    planExpiryDate = null,
                    planExpired = false,
                    totalVisits = 0L,
                    blocked = false,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateClient(
        clientId: String,
        name: String,
        mobile: String,
        activePlanId: String?,
        planExpiryDate: String?,
        planExpired: Boolean,
        blocked: Boolean,
    ): Result<Unit> {
        val path = "clients/$clientId"
        return try {
            requireUserId()
            val cleanExpiry = planExpiryDate?.trim()?.takeIf { it.isNotBlank() }
            db.collection("clients").document(clientId).update(
                mapOf(
                    "name" to name.trim(),
                    "mobile" to mobile.trim(),
                    "activePlanId" to activePlanId?.takeIf { it.isNotBlank() },
                    "planExpiryDate" to cleanExpiry,
                    "planExpired" to planExpired,
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMemberPlanExpiry(
        clientId: String,
        activePlanId: String?,
        planExpiryDate: String?,
        planExpired: Boolean,
    ): Result<Unit> {
        val path = "clients/$clientId"
        return try {
            requireUserId()
            val cleanExpiry = planExpiryDate?.trim()?.takeIf { it.isNotBlank() }
            db.collection("clients").document(clientId).update(
                mapOf(
                    "activePlanId" to activePlanId?.takeIf { it.isNotBlank() },
                    "planExpiryDate" to cleanExpiry,
                    "planExpired" to planExpired,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markMemberExpired(
        clientId: String,
        expired: Boolean,
    ): Result<Unit> {
        val path = "clients/$clientId"
        return try {
            requireUserId()
            db.collection("clients").document(clientId).update(
                mapOf(
                    "planExpired" to expired,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteClient(clientId: String, clientAppointments: List<Appointment>): Result<Unit> {
        val path = "clients/$clientId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("clients").document(clientId))
            clientAppointments.filter { it.clientId == clientId }.forEach { apt ->
                batch.delete(db.collection("appointments").document(apt.id))
                batch.delete(db.collection("booked_slots").document(apt.id))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createAppointment(
        ownerId: String,
        clientId: String,
        clientName: String,
        clientMobile: String,
        stylist: StaffStylist,
        seatNumber: String,
        plan: ServicePlan,
        appointmentDate: String,
        timeSlot: String,
    ): Result<Appointment> {
        val id = "apt-${UUID.randomUUID().toString().take(8)}"
        val path = "appointments/$id"
        return try {
            val uid = requireUserId()
            val effectiveOwnerId = ownerId.ifBlank { uid }
            val batch = db.batch()
            batch.set(
                db.collection("appointments").document(id),
                mapOf(
                    "salonId" to SALON_ID,
                    "ownerId" to effectiveOwnerId,
                    "userId" to uid,
                    "clientId" to clientId,
                    "clientName" to clientName,
                    "clientMobile" to clientMobile,
                    "stylistId" to stylist.id,
                    "stylistName" to stylist.fullName,
                    "seatNumber" to seatNumber,
                    "planId" to plan.id,
                    "serviceName" to plan.title,
                    "appointmentDate" to appointmentDate,
                    "timeSlot" to timeSlot,
                    "status" to "booked",
                    "bookingFee" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("booked_slots").document(id),
                mapOf(
                    "salonId" to SALON_ID,
                    "ownerId" to effectiveOwnerId,
                    "userId" to uid,
                    "appointmentId" to id,
                    "stylistId" to stylist.id,
                    "appointmentDate" to appointmentDate,
                    "timeSlot" to timeSlot,
                    "status" to "booked",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(
                Appointment(
                    id = id,
                    salonId = SALON_ID,
                    ownerId = effectiveOwnerId,
                    userId = uid,
                    clientId = clientId,
                    clientName = clientName,
                    clientMobile = clientMobile,
                    stylistId = stylist.id,
                    stylistName = stylist.fullName,
                    seatNumber = seatNumber,
                    planId = plan.id,
                    serviceName = plan.title,
                    appointmentDate = appointmentDate,
                    timeSlot = timeSlot,
                    status = "booked",
                    bookingFee = 0L,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentStatus(
        appointment: Appointment,
        newStatus: String,
    ): Result<Unit> {
        val path = "appointments/${appointment.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("appointments").document(appointment.id),
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("booked_slots").document(appointment.id),
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (newStatus == "completed" && appointment.status != "completed" && appointment.clientId.isNotBlank()) {
                batch.update(
                    db.collection("clients").document(appointment.clientId),
                    mapOf(
                        "totalVisits" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rescheduleAppointment(
        appointmentId: String,
        newDate: String,
        newTimeSlot: String,
    ): Result<Unit> {
        val path = "appointments/$appointmentId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("appointments").document(appointmentId),
                mapOf(
                    "appointmentDate" to newDate,
                    "timeSlot" to newTimeSlot,
                    "status" to "booked",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("booked_slots").document(appointmentId),
                mapOf(
                    "appointmentDate" to newDate,
                    "timeSlot" to newTimeSlot,
                    "status" to "booked",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun assignStylistToSeat(
        seatId: String,
        targetStylistId: String?,
        updatedSpecialty: String? = null,
        allStaff: List<StaffStylist>,
    ): Result<Unit> {
        val path = "staff_stylists"
        return try {
            requireUserId()
            val batch = db.batch()
            allStaff.filter { it.seatId == seatId && it.id != targetStylistId }.forEach { previous ->
                batch.update(
                    db.collection("staff_stylists").document(previous.id),
                    mapOf(
                        "seatId" to "",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            if (!targetStylistId.isNullOrBlank()) {
                val updates = mutableMapOf<String, Any>(
                    "seatId" to seatId,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                val cleanSpecialty = updatedSpecialty?.trim()?.take(120)
                if (!cleanSpecialty.isNullOrBlank() && cleanSpecialty.length >= 2) {
                    updates["specialty"] = cleanSpecialty
                }
                batch.update(db.collection("staff_stylists").document(targetStylistId), updates)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentAllocation(
        appointmentId: String,
        newDate: String,
        newTimeSlot: String,
        stylistId: String,
        stylistName: String,
        seatNumber: String,
        planId: String,
        serviceName: String,
    ): Result<Unit> {
        val path = "appointments/$appointmentId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("appointments").document(appointmentId),
                mapOf(
                    "appointmentDate" to newDate,
                    "timeSlot" to newTimeSlot,
                    "stylistId" to stylistId,
                    "stylistName" to stylistName,
                    "seatNumber" to seatNumber,
                    "planId" to planId,
                    "serviceName" to serviceName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("booked_slots").document(appointmentId),
                mapOf(
                    "appointmentDate" to newDate,
                    "timeSlot" to newTimeSlot,
                    "stylistId" to stylistId,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
