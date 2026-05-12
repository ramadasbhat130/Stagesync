package `in`.snapdreams.stagesync.data.model

import com.google.gson.annotations.SerializedName

// ─── USER ─────────────────────────────────────────────────────────────────────

data class User(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val role: String = "manager",
    val theme: String = "light",
    val phone: String? = null,
    @SerializedName("profile_note") val profileNote: String? = null,
    @SerializedName("avatar_path") val avatarPath: String? = null,
    @SerializedName("gcal_connected") val gcalConnected: Boolean = false,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AuthResponse(val success: Boolean = false, val user: User? = null, val error: String? = null)
data class LoginRequest(val email: String, val password: String)
data class SignupRequest(val name: String, val email: String, val password: String, val confirm: String, val phone: String = "")
data class UpdateProfileRequest(
    val name: String, val email: String, val phone: String,
    @SerializedName("profile_note") val profileNote: String,
    @SerializedName("current_password") val currentPassword: String = "",
    @SerializedName("new_password") val newPassword: String = "",
    @SerializedName("confirm_password") val confirmPassword: String = ""
)
data class ThemeRequest(val theme: String)
data class ThemeResponse(val success: Boolean, val theme: String)

// ─── CONCERT ──────────────────────────────────────────────────────────────────

data class Concert(
    val id: Int = 0,
    @SerializedName("user_id") val userId: Int = 0,
    val artist: String = "",
    @SerializedName("organizer_id") val organizerId: Int? = null,
    @SerializedName("organizer_name") val organizerName: String? = null,
    @SerializedName("concert_date") val concertDate: String = "",
    @SerializedName("concert_time") val concertTime: String? = null,
    val city: String = "",
    val venue: String? = null,
    @SerializedName("venue_address") val venueAddress: String? = null,
    @SerializedName("concert_type") val concertType: String = "Live Concert",
    @SerializedName("amount_agreed") val amountAgreed: Double = 0.0,
    @SerializedName("amount_paid") val amountPaid: Double = 0.0,
    @SerializedName("payment_status") val paymentStatus: String = "pending",
    val notes: String? = null,
    @SerializedName("gcal_event_id") val gcalEventId: String? = null,
    @SerializedName("parent_id") val parentId: Int? = null,
    // joined travel fields
    @SerializedName("travel_mode") val travelMode: String? = null,
    val origin: String? = null,
    val destination: String? = null,
    @SerializedName("distance_text") val distanceText: String? = null,
    @SerializedName("duration_text") val durationText: String? = null
) {
    val balance: Double get() = amountAgreed - amountPaid
    val paymentPercent: Int get() =
        if (amountAgreed > 0) ((amountPaid / amountAgreed) * 100).toInt().coerceIn(0, 100) else 0
}

data class ConcertListResponse(val data: List<Concert> = emptyList(), val pagination: Pagination = Pagination())
data class Pagination(val page: Int = 1, @SerializedName("per_page") val perPage: Int = 20, val total: Int = 0, val pages: Int = 1)
data class BulkSaveRequest(val rows: List<Concert>)
data class BulkSaveResponse(val success: Boolean = false, val saved: Int = 0, val errors: List<String> = emptyList())
data class ReplicateRequest(
    @SerializedName("source_id") val sourceId: Int,
    val dates: List<String>,
    @SerializedName("override_time") val overrideTime: String? = null,
    @SerializedName("reset_payment") val resetPayment: Int = 1
)
data class ReplicateResponse(val success: Boolean = false, val count: Int = 0)
data class DeleteResponse(val success: Boolean = false, val error: String? = null)
data class GenericResponse(val success: Boolean = false, val error: String? = null)

// ─── ORGANIZER ────────────────────────────────────────────────────────────────

data class Organizer(
    val id: Int = 0,
    val name: String = "",
    val contact: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val city: String? = null,
    val notes: String? = null,
    @SerializedName("concert_count") val concertCount: Int = 0,
    @SerializedName("total_agreed") val totalAgreed: Double = 0.0,
    @SerializedName("total_paid") val totalPaid: Double = 0.0
)

data class OrganizerListResponse(val data: List<Organizer> = emptyList(), val pagination: Pagination = Pagination())

// ─── TRAVEL ───────────────────────────────────────────────────────────────────

data class TravelPlan(
    val id: Int = 0,
    @SerializedName("concert_id") val concertId: Int? = null,
    val title: String = "",
    @SerializedName("travel_date") val travelDate: String? = null,
    @SerializedName("travel_time") val travelTime: String? = null,
    val origin: String = "",
    val destination: String = "",
    @SerializedName("travel_mode") val travelMode: String = "driving",
    @SerializedName("distance_text") val distanceText: String? = null,
    @SerializedName("duration_text") val durationText: String? = null,
    @SerializedName("hotel_name") val hotelName: String? = null,
    @SerializedName("hotel_address") val hotelAddress: String? = null,
    @SerializedName("flight_number") val flightNumber: String? = null,
    @SerializedName("train_number") val trainNumber: String? = null,
    val notes: String? = null,
    val status: String = "planning",
    val artist: String? = null,
    @SerializedName("concert_date") val concertDate: String? = null,
    @SerializedName("concert_city") val concertCity: String? = null
)

data class TravelListResponse(val data: List<TravelPlan> = emptyList(), val pagination: Pagination = Pagination())

// ─── IMPORT ───────────────────────────────────────────────────────────────────
data class ImportRequest(val rows: List<Map<String, String>>)
data class ImportResponse(val imported: Int = 0, val total: Int = 0, val errors: List<String> = emptyList())
