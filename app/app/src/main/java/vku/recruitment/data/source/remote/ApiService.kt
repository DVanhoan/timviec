package vku.recruitment.data.source.remote

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap
import retrofit2.http.Streaming
import vku.recruitment.data.models.AppNotification
import vku.recruitment.data.models.AnswerRequest
import vku.recruitment.data.models.Application
import vku.recruitment.data.models.CreateInterviewRequest
import vku.recruitment.data.models.Interview
import vku.recruitment.data.models.AuthResponse
import vku.recruitment.data.models.ForgotPasswordRequest
import vku.recruitment.data.models.GoogleSignInRequest
import vku.recruitment.data.models.LoginRequest
import vku.recruitment.data.models.RegisterRequest
import vku.recruitment.data.models.ResetPasswordRequest
import vku.recruitment.data.models.ApplyRequest
import vku.recruitment.data.models.Comment
import vku.recruitment.data.models.CommentRequest
import vku.recruitment.data.models.Company
import vku.recruitment.data.models.CompanyPhoto
import vku.recruitment.data.models.CreatePostRequest
import vku.recruitment.data.models.FollowRequest
import vku.recruitment.data.models.LikeRequest
import vku.recruitment.data.models.Post
import vku.recruitment.data.models.Conversation
import vku.recruitment.data.models.Dashboard
import vku.recruitment.data.models.InterviewResponseRequest
import vku.recruitment.data.models.Job
import vku.recruitment.data.models.JobMatch
import vku.recruitment.data.models.Message
import vku.recruitment.data.models.Page
import vku.recruitment.data.models.SendMessageRequest
import vku.recruitment.data.models.Recommendation
import vku.recruitment.data.models.Resume
import vku.recruitment.data.models.ResumeAnalysisRequest
import vku.recruitment.data.models.SaveState
import vku.recruitment.data.models.StartConversationRequest
import vku.recruitment.data.models.User
import vku.recruitment.data.models.UserPreferences
import vku.recruitment.data.models.DiscoverableRequest
import vku.recruitment.data.models.PasswordRequest
import vku.recruitment.data.models.JobPreferences
import vku.recruitment.data.models.Profile
import vku.recruitment.data.models.ProfileEntry
import vku.recruitment.data.models.EntryRequest
import vku.recruitment.data.models.ProfileInfoRequest
import vku.recruitment.data.models.ProfileSummaryRequest
import vku.recruitment.data.models.ProfileSkillsRequest
import vku.recruitment.data.source.remote.ApiEndpoints

/**
 * Retrofit description of the Laravel API. Paths are relative to BuildConfig.API_BASE_URL.
 * Every call goes through a remote data source, which wraps it in safeApiCall.
 */
interface ApiService {

    // Auth
    @POST(ApiEndpoints.LOGIN)
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST(ApiEndpoints.REGISTER)
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST(ApiEndpoints.AUTH_GOOGLE)
    suspend fun googleSignIn(@Body body: GoogleSignInRequest): AuthResponse

    @POST(ApiEndpoints.LOGOUT)
    suspend fun logout(): Response<Unit>

    @POST(ApiEndpoints.FORGOT_PASSWORD)
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): Response<Unit>

    @POST(ApiEndpoints.RESET_PASSWORD)
    suspend fun resetPassword(@Body body: ResetPasswordRequest): Response<Unit>

    // Account
    @GET(ApiEndpoints.ME)
    suspend fun getMe(): User

    @PUT(ApiEndpoints.ME)
    suspend fun updateDiscoverable(@Body body: DiscoverableRequest): User

    @PUT(ApiEndpoints.PREFERENCES)
    suspend fun updatePreferences(@Body body: UserPreferences): UserPreferences

    @PUT(ApiEndpoints.PASSWORD)
    suspend fun updatePassword(@Body body: PasswordRequest): Response<Unit>

    @GET(ApiEndpoints.JOB_PREFERENCES)
    suspend fun getJobPreferences(): JobPreferences

    @PUT(ApiEndpoints.JOB_PREFERENCES)
    suspend fun updateJobPreferences(@Body body: JobPreferences): JobPreferences

    // Profile
    @GET(ApiEndpoints.PROFILE)
    suspend fun getProfile(): Profile

    @PUT(ApiEndpoints.PROFILE)
    suspend fun updateProfile(@Body body: ProfileInfoRequest): User

    @PUT(ApiEndpoints.PROFILE)
    suspend fun updateSummary(@Body body: ProfileSummaryRequest): User

    @PUT(ApiEndpoints.PROFILE)
    suspend fun updateSkills(@Body body: ProfileSkillsRequest): User

    @Multipart
    @POST(ApiEndpoints.PROFILE_AVATAR)
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): User

    @POST(ApiEndpoints.PROFILE_ENTRIES)
    suspend fun addEntry(@Body body: EntryRequest): ProfileEntry

    @PUT("${ApiEndpoints.PROFILE_ENTRIES}/{id}")
    suspend fun updateEntry(@Path("id") entryId: Long, @Body body: EntryRequest): ProfileEntry

    @DELETE("${ApiEndpoints.PROFILE_ENTRIES}/{id}")
    suspend fun deleteEntry(@Path("id") entryId: Long): Response<Unit>

    // Jobs
    @GET(ApiEndpoints.DASHBOARD)
    suspend fun getDashboard(): Dashboard

    @GET(ApiEndpoints.JOBS)
    suspend fun searchJobs(@QueryMap query: Map<String, String>): Page<Job>

    @GET("${ApiEndpoints.JOBS}/{id}")
    suspend fun getJob(@Path("id") jobId: Long): Job

    @GET("${ApiEndpoints.JOBS}/{id}/match")
    suspend fun getJobMatch(@Path("id") jobId: Long): JobMatch

    @GET(ApiEndpoints.RECOMMENDATIONS)
    suspend fun getRecommendations(): List<Recommendation>

    @POST("${ApiEndpoints.JOBS}/{id}/apply")
    suspend fun applyJob(@Path("id") jobId: Long, @Body body: ApplyRequest): Application

    // Saved jobs
    @GET(ApiEndpoints.SAVED_JOBS)
    suspend fun getSavedJobs(): List<Job>

    @DELETE(ApiEndpoints.SAVED_JOBS)
    suspend fun clearSavedJobs(): Response<Unit>

    @POST("${ApiEndpoints.JOBS}/{id}/save")
    suspend fun saveJob(@Path("id") jobId: Long): SaveState

    @DELETE("${ApiEndpoints.JOBS}/{id}/save")
    suspend fun unsaveJob(@Path("id") jobId: Long): SaveState

    // Applications
    @GET(ApiEndpoints.APPLICATIONS)
    suspend fun getApplications(): List<Application>

    @GET("${ApiEndpoints.APPLICATIONS}/{id}")
    suspend fun getApplication(@Path("id") applicationId: Long): Application

    @POST("${ApiEndpoints.APPLICATIONS}/{id}/interview")
    suspend fun respondInterview(
        @Path("id") applicationId: Long,
        @Body body: InterviewResponseRequest,
    ): Application

    // Resumes
    @GET(ApiEndpoints.RESUMES)
    suspend fun getResumes(): List<Resume>

    @GET("${ApiEndpoints.RESUMES}/{id}")
    suspend fun getResume(@Path("id") resumeId: Long): Resume

    @Multipart
    @POST(ApiEndpoints.RESUMES)
    suspend fun uploadResume(@Part file: MultipartBody.Part): Resume

    @POST("${ApiEndpoints.RESUMES}/{id}/select")
    suspend fun selectResume(@Path("id") resumeId: Long): Resume

    @PUT("${ApiEndpoints.RESUMES}/{id}/analysis")
    suspend fun updateResumeAnalysis(@Path("id") resumeId: Long, @Body body: ResumeAnalysisRequest): Resume

    @DELETE("${ApiEndpoints.RESUMES}/{id}")
    suspend fun deleteResume(@Path("id") resumeId: Long): Response<Unit>

    @Streaming
    @GET("${ApiEndpoints.RESUMES}/{id}/download")
    suspend fun downloadResume(@Path("id") resumeId: Long): ResponseBody

    // Companies
    @GET(ApiEndpoints.COMPANIES)
    suspend fun getCompanies(@Query("page") page: Int): Page<Company>

    @GET("${ApiEndpoints.COMPANIES}/{id}")
    suspend fun getCompany(@Path("id") companyId: Long): Company

    @PUT("${ApiEndpoints.COMPANIES}/{id}/follow")
    suspend fun followCompany(@Path("id") companyId: Long, @Body body: FollowRequest): Response<Unit>

    @GET("${ApiEndpoints.COMPANIES}/{id}/photos")
    suspend fun getCompanyPhotos(@Path("id") companyId: Long): List<CompanyPhoto>

    // Community posts
    @GET(ApiEndpoints.POSTS)
    suspend fun getPosts(@QueryMap query: Map<String, String>): Page<Post>

    @GET("${ApiEndpoints.POSTS}/{id}")
    suspend fun getPost(@Path("id") postId: Long): Post

    @POST(ApiEndpoints.POSTS)
    suspend fun createPost(@Body body: CreatePostRequest): Post

    @Multipart
    @POST("${ApiEndpoints.POSTS}/{id}/image")
    suspend fun uploadPostImage(@Path("id") postId: Long, @Part file: MultipartBody.Part): Response<Unit>

    @PUT("${ApiEndpoints.POSTS}/{id}/like")
    suspend fun likePost(@Path("id") postId: Long, @Body body: LikeRequest): Response<Unit>

    @GET("${ApiEndpoints.POSTS}/{id}/comments")
    suspend fun getComments(@Path("id") postId: Long): Page<Comment>

    @POST("${ApiEndpoints.POSTS}/{id}/comments")
    suspend fun addComment(@Path("id") postId: Long, @Body body: CommentRequest): Response<Unit>

    // Conversations
    @GET(ApiEndpoints.CONVERSATIONS)
    suspend fun getConversations(): List<Conversation>

    @POST(ApiEndpoints.CONVERSATIONS)
    suspend fun startConversation(@Body body: StartConversationRequest): Conversation

    @DELETE("${ApiEndpoints.CONVERSATIONS}/{id}")
    suspend fun hideConversation(@Path("id") conversationId: Long): Response<Unit>

    @GET("${ApiEndpoints.CONVERSATIONS}/{id}/messages")
    suspend fun getMessages(@Path("id") conversationId: Long, @QueryMap query: Map<String, String>): Page<Message>

    @POST("${ApiEndpoints.CONVERSATIONS}/{id}/messages")
    suspend fun sendMessage(@Path("id") conversationId: Long, @Body body: SendMessageRequest): Message

    // Practice interviews
    @GET(ApiEndpoints.INTERVIEWS)
    suspend fun getInterviews(): List<Interview>

    @POST(ApiEndpoints.INTERVIEWS)
    suspend fun createInterview(@Body body: CreateInterviewRequest): Interview

    @GET("${ApiEndpoints.INTERVIEWS}/{id}")
    suspend fun getInterview(@Path("id") interviewId: Long): Interview

    @POST("${ApiEndpoints.INTERVIEWS}/{id}/answers")
    suspend fun answerInterview(@Path("id") interviewId: Long, @Body body: AnswerRequest): Interview

    @POST("${ApiEndpoints.INTERVIEWS}/{id}/finish")
    suspend fun finishInterview(@Path("id") interviewId: Long): Interview

    @DELETE("${ApiEndpoints.INTERVIEWS}/{id}")
    suspend fun deleteInterview(@Path("id") interviewId: Long): Response<Unit>

    // Notifications
    @GET(ApiEndpoints.NOTIFICATIONS)
    suspend fun getNotifications(@Query("page") page: Int): Page<AppNotification>

    @POST("${ApiEndpoints.NOTIFICATIONS}/{id}/read")
    suspend fun markNotificationRead(@Path("id") notificationId: Long): AppNotification

    @POST(ApiEndpoints.NOTIFICATIONS_READ_ALL)
    suspend fun markAllNotificationsRead(): Response<Unit>

    @DELETE("${ApiEndpoints.NOTIFICATIONS}/{id}")
    suspend fun deleteNotification(@Path("id") notificationId: Long): Response<Unit>
}
