package vku.recruitment

import android.app.Application
import android.content.Context
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.KoinTest
import org.koin.test.get
import vku.recruitment.data.repository.InterviewRepository
import vku.recruitment.di.appModules
import vku.recruitment.ui.interview.InterviewRoomScreen
import vku.recruitment.ui.interview.InterviewViewModel
import vku.recruitment.ui.auth.forgot.ForgotScreen
import vku.recruitment.ui.auth.forgot.ForgotViewModel
import vku.recruitment.ui.auth.login.LoginScreen
import vku.recruitment.ui.auth.login.LoginViewModel
import vku.recruitment.ui.auth.passwordsuccess.PasswordSuccessScreen
import vku.recruitment.ui.auth.signup.SignupScreen
import vku.recruitment.ui.auth.signup.SignupViewModel
import vku.recruitment.ui.auth.welcome.WelcomeScreen
import vku.recruitment.ui.components.Empty
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.search.filter.FilterScreen
import vku.recruitment.ui.search.filter.FilterViewModel
import vku.recruitment.ui.theme.JobspotTheme

/** Actual Compose rendering at 375 × 812 dp; does not exercise API or device interactions. */
open class DesignSnapshotsTest : KoinTest {
    /** Dark-mode run: [DarkDesignSnapshotsTest] repeats every snapshot with the dark palette. */
    protected open val dark: Boolean = false

    @get:Rule
    val paparazzi =
        Paparazzi(
            deviceConfig =
                DeviceConfig.NEXUS_5.copy(
                    screenWidth = 750,
                    screenHeight = 1624,
                    xdpi = 320,
                    ydpi = 320,
                    density = Density.XHIGH,
                ),
            theme = "android:Theme.Material.Light.NoActionBar",
            showSystemUi = false,
        )

    private class PreviewApplication(context: Context) : Application() {
        init {
            attachBaseContext(context)
        }
    }

    private fun app() = PreviewApplication(paparazzi.context)

    @Before
    fun setUp() {
        stopKoin()
        startKoin {
            androidContext(app())
            modules(appModules)
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun welcome() {
        paparazzi.snapshot { Snap(dark) { WelcomeScreen {} } }
    }

    @Test
    fun login() {
        val vm: LoginViewModel = get()
        paparazzi.snapshot { Snap(dark) { LoginScreen(vm = vm, onNavigate = {}) } }
    }

    @Test
    fun signup() {
        val vm: SignupViewModel = get()
        paparazzi.snapshot { Snap(dark) { SignupScreen(vm = vm, onNavigate = {}) } }
    }

    @Test
    fun forgotPassword() {
        val vm: ForgotViewModel = get()
        paparazzi.snapshot { Snap(dark) { ForgotScreen(vm = vm, onNavigate = {}) } }
    }

    @Test
    fun passwordSuccess() {
        paparazzi.snapshot { Snap(dark) { PasswordSuccessScreen {} } }
    }

    @Test
    fun filter() {
        val vm: FilterViewModel = get()
        paparazzi.snapshot { Snap(dark) { FilterScreen(vm = vm, onNavigateToSearch = {}, onBack = {}) } }
    }

    @Test
    fun emptySaved() {
        paparazzi.snapshot {
            Snap(dark) {
                Screen("Việc làm đã lưu") {
                    Empty(
                        "Chưa lưu việc làm nào",
                        "Chưa có công việc được lưu.",
                        R.drawable.empty_saved_art,
                        "Tìm việc",
                    ) {}
                }
            }
        }
    }

    /** Account API answering from memory. */
    private class FakeUserSource(
        private val user: vku.recruitment.data.models.User = vku.recruitment.data.models.User(),
        private val jobPreferences: vku.recruitment.data.models.JobPreferences = vku.recruitment.data.models.JobPreferences(),
    ) : vku.recruitment.data.source.remote.UserRemoteDataSource {
        override suspend fun getMe() = user
        override suspend fun updatePreferences(preferences: vku.recruitment.data.models.UserPreferences) = preferences
        override suspend fun updateDiscoverable(discoverable: Boolean) = user
        override suspend fun updatePassword(request: vku.recruitment.data.models.PasswordRequest) {}
        override suspend fun getJobPreferences() = jobPreferences
        override suspend fun updateJobPreferences(preferences: vku.recruitment.data.models.JobPreferences) = preferences
    }

    /** Job API answering from memory. */
    private class FakeJobSource(
        private val jobs: List<vku.recruitment.data.models.Job>,
        private val dashboard: vku.recruitment.data.models.Dashboard = vku.recruitment.data.models.Dashboard(),
    ) : vku.recruitment.data.source.remote.JobRemoteDataSource {
        override suspend fun getSavedJobs() = jobs
        override suspend fun getDashboard() = dashboard
        override suspend fun searchJobs(query: Map<String, String>) = vku.recruitment.data.models.Page(jobs)
        override suspend fun getJob(id: Long) = jobs.first { it.id == id }
        override suspend fun getMatch(id: Long) = vku.recruitment.data.models.JobMatch()
        override suspend fun getRecommendations() = emptyList<vku.recruitment.data.models.Recommendation>()
        override suspend fun apply(id: Long, request: vku.recruitment.data.models.ApplyRequest) =
            vku.recruitment.data.models.Application()
        override suspend fun clearSavedJobs() {}
        override suspend fun setSaved(jobId: Long, saved: Boolean) = saved
    }

    private val sampleJob =
        com.google.gson.Gson().fromJson(
            """
            {"id":16,"company_id":3,"title":"Kỹ sư DevOps","location":"Đà Nẵng","category":"Technology",
             "employment_type":"full_time","workplace":"hybrid","level":"Senior","salary_min":20000000,"salary_max":35000000,
             "currency":"VND","experience_years":2,"skills":["Linux","Docker","Kubernetes"],"saved":true,
             "description":"Vận hành hạ tầng CI/CD và Kubernetes cho các sản phẩm SaaS.",
             "requirements":"Ít nhất 2 năm làm DevOps.","created_at":"","application_id":null,
             "company":{"id":3,"user_id":9,"name":"Kiaisoft","industry":"Phần mềm"}}
            """.trimIndent(),
            vku.recruitment.data.models.Job::class.java,
        )

    @Test
    fun jobDetail() {
        val vm = vku.recruitment.ui.job.detail.JobDetailViewModel(
            vku.recruitment.data.repository.JobRepositoryImpl(FakeJobSource(listOf(sampleJob)), get()),
        )
        vm.loadJob(16)
        paparazzi.snapshot {
            Snap(dark) { vku.recruitment.ui.job.detail.JobDetailScreen(16, vm, onNavigate = {}, onBack = {}) }
        }
    }

    @Test
    fun home() {
        val users = FakeUserSource(vku.recruitment.data.models.User(name = "Thịnh"))
        val jobs = FakeJobSource(listOf(sampleJob), vku.recruitment.data.models.Dashboard(remote = 44_500, fullTime = 66_800, partTime = 38_900))
        val vm = vku.recruitment.ui.home.HomeViewModel(
            vku.recruitment.data.repository.JobRepositoryImpl(jobs, get()),
            vku.recruitment.data.repository.UserRepositoryImpl(users, get()),
            get(),
        )
        paparazzi.snapshot { Snap(dark) { vku.recruitment.ui.home.HomeScreen(vm, onNavigate = {}) } }
    }

    @Test
    fun profile() {
        val profile =
            com.google.gson.Gson().fromJson(
                """
                {"user":{"id":5,"name":"Nguyễn Đức Thịnh","email":"thinh@example.com","location":"Đà Nẵng",
                  "summary":"Lập trình viên Android 2 năm kinh nghiệm.","skills":["Kotlin","Jetpack Compose","Git"]},
                 "entries":[
                  {"id":1,"kind":"experience","data":{"title":"Lập trình viên Android","company":"Kiaisoft","start_date":"2023-01-01","current":true}},
                  {"id":2,"kind":"language","data":{"name":"Tiếng Anh","first_language":false,"oral":7,"written":8}}],
                 "stats":{"following_companies":4,"applications":3}}
                """.trimIndent(),
                vku.recruitment.data.models.Profile::class.java,
            )
        val source =
            object : vku.recruitment.data.source.remote.ProfileRemoteDataSource {
                override suspend fun getProfile() = profile
                override suspend fun updateInfo(request: vku.recruitment.data.models.ProfileInfoRequest) = profile.user
                override suspend fun updateSummary(request: vku.recruitment.data.models.ProfileSummaryRequest) = profile.user
                override suspend fun updateSkills(request: vku.recruitment.data.models.ProfileSkillsRequest) = profile.user
                override suspend fun uploadAvatar(uri: android.net.Uri) = profile.user
                override suspend fun addEntry(request: vku.recruitment.data.models.EntryRequest) = profile.entries.first()
                override suspend fun updateEntry(id: Long, request: vku.recruitment.data.models.EntryRequest) = profile.entries.first()
                override suspend fun deleteEntry(id: Long) {}
            }
        val vm = vku.recruitment.ui.profile.ProfileViewModel(
            vku.recruitment.data.repository.ProfileRepositoryImpl(source),
        )
        vm.loadProfile()
        paparazzi.snapshot { Snap(dark) { vku.recruitment.ui.profile.ProfileScreen(vm, onNavigate = {}, onBack = {}) } }
    }

    /** Saved jobs list through the typed data layer (Job model + BaseViewModel). */
    @Test
    fun savedJobsList() {
        val json =
            """
            [{"id":16,"company_id":3,"title":"Kỹ sư DevOps","location":"Đà Nẵng","category":"Technology",
              "employment_type":"full_time","level":"Senior","salary_min":20000000,"salary_max":35000000,
              "currency":"VND","deadline":null,"created_at":"","company":{"id":3,"name":"Kiaisoft"}},
             {"id":17,"company_id":4,"title":"Lập trình viên Android","location":"Hà Nội","category":"Technology",
              "employment_type":"part_time","level":"Junior","salary_min":null,"salary_max":null,
              "currency":"VND","deadline":null,"created_at":"","company":{"id":4,"name":"FPT Software"}}]
            """.trimIndent()
        val jobs = com.google.gson.Gson().fromJson(json, Array<vku.recruitment.data.models.Job>::class.java).toList()
        val jobSource = FakeJobSource(jobs)
        val vm =
            vku.recruitment.ui.saved.SavedJobsViewModel(
                vku.recruitment.data.repository.JobRepositoryImpl(jobSource, get()),
                get(),
                get(),
            )
        paparazzi.snapshot { Snap(dark) { vku.recruitment.ui.saved.SavedJobsScreen(vm, onNavigate = {}) } }
    }

    /** S-05 on a follow-up turn, from the same JSON shape the API returns. */
    @Test
    fun interviewRoomFollowUp() {
        val json =
            """
            {"id":1,"role":"Kỹ sư DevOps","level":"Junior","language":"vi","mode":"practice","status":"in_progress",
             "question_count":3,"answered":1,"overall_score":null,"label":null,"created_at":"",
             "job":{"id":16,"title":"Kỹ sư DevOps","company":"Kiaisoft"},
             "skills":{"matched":["Linux"],"missing":["CI/CD","Docker","Kubernetes"]},
             "plan_groups":["culture","technical","behavior"],"done":false,"evaluation":null,"error":null,
             "turns":[
              {"position":0,"kind":"main","main_index":0,"group":"culture",
               "question":"Bạn hãy giới thiệu ngắn gọn về bản thân và lý do bạn ứng tuyển vị trí Kỹ sư DevOps.",
               "say":"Chào bạn. Bạn hãy giới thiệu ngắn gọn về bản thân và lý do bạn ứng tuyển vị trí Kỹ sư DevOps.",
               "answer":"Tôi là sinh viên năm cuối ngành công nghệ thông tin."},
              {"position":1,"kind":"follow_up","main_index":0,"group":"culture",
               "question":"Bạn có thể nói rõ hơn một chút được không? Cụ thể bạn đã làm những gì?",
               "say":"Mình hiểu rồi. Bạn có thể nói rõ hơn một chút được không? Cụ thể bạn đã làm những gì?",
               "answer":null}
             ]}
            """.trimIndent()
        val session = com.google.gson.Gson().fromJson(json, vku.recruitment.data.models.Interview::class.java)
        val repo =
            object : InterviewRepository {
                override suspend fun create(role: String, level: String, language: String, mode: String, count: Int, jobId: Long?) = session
                override suspend fun list() = listOf(session)
                override suspend fun get(id: Long) = session
                override suspend fun answer(id: Long, position: Int, text: String) = session
                override suspend fun finish(id: Long) = session
                override suspend fun delete(id: Long) {}
            }
        val vm = InterviewViewModel(repo)
        kotlinx.coroutines.runBlocking { vm.open(1) }
        paparazzi.snapshot { Snap(dark) { InterviewRoomScreen(vm, onFinish = {}, onExit = {}) } }
    }

    /** Application with an interview invitation the candidate has not answered yet (RS-06). */
    @Test
    fun applicationInterviewInvite() {
        val json =
            """
            {"id":7,"status":"interview","created_at":"2026-11-18T02:00:00Z","updated_at":"2026-11-21T03:00:00Z",
             "interview_at":"2026-11-25T02:30:00Z","interview_mode":"online",
             "interview_location":"https://meet.google.com/abc-defg-hij","interview_note":"Chuẩn bị giới thiệu một dự án bạn tâm đắc.",
             "interview_response":"pending","resume_id":3,"cover_letter":"Em rất mong có cơ hội trao đổi thêm.",
             "resume":{"filename":"CV - Nguyễn Đức Thịnh.txt"},"analysis_snapshot":{"score":86.3},
             "job":{"id":16,"title":"Kỹ sư DevOps","location":"Đà Nẵng","level":"Senior","employment_type":"full_time",
                    "company":{"name":"Kiaisoft"}}}
            """.trimIndent()
        val application = com.google.gson.Gson().fromJson(json, vku.recruitment.data.models.Application::class.java)
        val source =
            object : vku.recruitment.data.source.remote.ApplicationRemoteDataSource {
                override suspend fun getApplications() = listOf(application)
                override suspend fun getApplication(id: Long) = application
                override suspend fun respondInterview(id: Long, response: String) = application
            }
        val vm =
            vku.recruitment.ui.applications.detail.ApplicationDetailViewModel(
                vku.recruitment.data.repository.ApplicationRepositoryImpl(source),
            )
        paparazzi.snapshot {
            Snap(dark) { vku.recruitment.ui.applications.detail.ApplicationDetailScreen(7, vm, onNavigate = {}, onBack = {}) }
        }
    }

    /** RS-07: job preferences with alerts on. */
    @Test
    fun jobPreferences() {
        val saved =
            com.google.gson.Gson().fromJson(
                """{"roles":["Android","Lập trình viên di động"],"locations":["Đà Nẵng"],"employment_types":["full_time"],
                    "workplaces":["hybrid","remote"],"salary_min":15,"alert":true}""",
                vku.recruitment.data.models.JobPreferences::class.java,
            )
        val users = FakeUserSource(jobPreferences = saved)
        val vm = vku.recruitment.ui.profile.preferences.JobPreferencesViewModel(
            vku.recruitment.data.repository.UserRepositoryImpl(users, get()),
        )
        paparazzi.snapshot { Snap(dark) { vku.recruitment.ui.profile.preferences.JobPreferencesScreen(vm, onBack = {}) } }
    }
}


/** The app theme in inspection mode, so entrance and idle animations show their final frame. */
@androidx.compose.runtime.Composable
private fun Snap(dark: Boolean, content: @androidx.compose.runtime.Composable () -> Unit) =
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalInspectionMode provides true) {
        vku.recruitment.ui.theme.JobspotTheme(dark, content)
    }
