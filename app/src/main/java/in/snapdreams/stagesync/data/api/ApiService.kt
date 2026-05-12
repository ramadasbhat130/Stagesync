package `in`.snapdreams.stagesync.data.api

import `in`.snapdreams.stagesync.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // AUTH
    @POST("auth.php?action=login")
    suspend fun login(@Body r: LoginRequest): Response<AuthResponse>

    @POST("auth.php?action=signup")
    suspend fun signup(@Body r: SignupRequest): Response<AuthResponse>

    @POST("auth.php?action=logout")
    suspend fun logout(): Response<GenericResponse>

    @GET("auth.php?action=me")
    suspend fun me(): Response<AuthResponse>

    @POST("auth.php?action=update_profile")
    suspend fun updateProfile(@Body r: UpdateProfileRequest): Response<AuthResponse>

    @POST("auth.php?action=theme")
    suspend fun setTheme(@Body r: ThemeRequest): Response<ThemeResponse>

    @Multipart
    @POST("auth.php?action=upload_avatar")
    suspend fun uploadAvatar(@Part avatar: MultipartBody.Part): Response<GenericResponse>

    // CONCERTS
    @GET("concerts.php?action=list")
    suspend fun getConcerts(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("sort") sort: String = "concert_date",
        @Query("dir") dir: String = "DESC",
        @Query("search") search: String = "",
        @Query("status") status: String = ""
    ): Response<ConcertListResponse>

    @GET("concerts.php?action=calendar")
    suspend fun getCalendar(@Query("year") year: Int, @Query("month") month: Int): Response<List<Concert>>

    @GET("concerts.php?action=get")
    suspend fun getConcert(@Query("id") id: Int): Response<Concert>

    @POST("concerts.php?action=create")
    suspend fun createConcert(@Body c: Concert): Response<Concert>

    @POST("concerts.php?action=update")
    suspend fun updateConcert(@Query("id") id: Int, @Body c: Concert): Response<Concert>

    @POST("concerts.php?action=delete")
    suspend fun deleteConcert(@Query("id") id: Int): Response<DeleteResponse>

    @POST("concerts.php?action=bulk_save")
    suspend fun bulkSave(@Body r: BulkSaveRequest): Response<BulkSaveResponse>

    @POST("concerts.php?action=replicate")
    suspend fun replicate(@Body r: ReplicateRequest): Response<ReplicateResponse>

    @GET("concerts.php?action=export_csv")
    suspend fun exportConcerts(): Response<List<Concert>>

    // ORGANIZERS
    @GET("organizers.php?action=list")
    suspend fun getOrganizers(@Query("page") page: Int = 1, @Query("per_page") perPage: Int = 50): Response<OrganizerListResponse>

    @GET("organizers.php?action=all")
    suspend fun getAllOrganizers(): Response<List<Organizer>>

    @POST("organizers.php?action=create")
    suspend fun createOrganizer(@Body o: Organizer): Response<Organizer>

    @POST("organizers.php?action=update")
    suspend fun updateOrganizer(@Query("id") id: Int, @Body o: Organizer): Response<Organizer>

    @POST("organizers.php?action=delete")
    suspend fun deleteOrganizer(@Query("id") id: Int): Response<DeleteResponse>

    @POST("concerts.php?action=import")
    suspend fun importConcerts(@Body r: ImportRequest): Response<ImportResponse>

    // TRAVEL
    @GET("travel.php?action=list")
    suspend fun getTravels(@Query("page") page: Int = 1, @Query("per_page") perPage: Int = 20): Response<TravelListResponse>

    @POST("travel.php?action=create")
    suspend fun createTravel(@Body t: TravelPlan): Response<TravelPlan>

    @POST("travel.php?action=update")
    suspend fun updateTravel(@Query("id") id: Int, @Body t: TravelPlan): Response<TravelPlan>

    @POST("travel.php?action=delete")
    suspend fun deleteTravel(@Query("id") id: Int): Response<DeleteResponse>
}
