package vku.recruitment.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.ui.applications.ApplicationsScreen
import vku.recruitment.ui.applications.detail.ApplicationDetailScreen
import vku.recruitment.ui.auth.checkemail.CheckEmailScreen
import vku.recruitment.ui.auth.forgot.ForgotScreen
import vku.recruitment.ui.auth.login.LoginScreen
import vku.recruitment.ui.auth.passwordsuccess.PasswordSuccessScreen
import vku.recruitment.ui.auth.signup.SignupScreen
import vku.recruitment.ui.auth.welcome.WelcomeScreen
import vku.recruitment.ui.community.CommunityScreen
import vku.recruitment.ui.community.company.CompanyDetailScreen
import vku.recruitment.ui.community.new_post.NewPostScreen
import vku.recruitment.ui.community.post.PostDetailScreen
import vku.recruitment.ui.home.HomeScreen
import vku.recruitment.ui.interview.InterviewCheckScreen
import vku.recruitment.ui.interview.InterviewGradingScreen
import vku.recruitment.ui.interview.InterviewHistoryScreen
import vku.recruitment.ui.interview.InterviewPrepareScreen
import vku.recruitment.ui.interview.InterviewQuestionDetailScreen
import vku.recruitment.ui.interview.InterviewResultScreen
import vku.recruitment.ui.interview.InterviewRoomScreen
import vku.recruitment.ui.interview.InterviewSetupScreen
import vku.recruitment.ui.interview.InterviewViewModel
import vku.recruitment.ui.job.applied.AppliedScreen
import vku.recruitment.ui.job.apply.ApplyScreen
import vku.recruitment.ui.job.detail.JobDetailScreen
import vku.recruitment.ui.job.match.MatchScreen
import vku.recruitment.ui.job.recommendations.RecommendationsScreen
import vku.recruitment.ui.main.MainViewModel
import vku.recruitment.ui.messages.MessagesScreen
import vku.recruitment.ui.messages.chat.ChatScreen
import vku.recruitment.ui.notifications.NotificationsScreen
import vku.recruitment.ui.profile.ProfileScreen
import vku.recruitment.ui.profile.about.AboutScreen
import vku.recruitment.ui.profile.edit.ProfileEditScreen
import vku.recruitment.ui.profile.entry.EntryEditorScreen
import vku.recruitment.ui.profile.languages.LanguagesScreen
import vku.recruitment.ui.profile.password.PasswordScreen
import vku.recruitment.ui.profile.preferences.JobPreferencesScreen
import vku.recruitment.ui.profile.resume_detail.ResumeDetailScreen
import vku.recruitment.ui.profile.resumes.ResumesScreen
import vku.recruitment.ui.profile.settings.SettingsScreen
import vku.recruitment.ui.profile.skills.SkillsScreen
import vku.recruitment.ui.saved.SavedJobsScreen
import vku.recruitment.ui.search.SearchScreen
import vku.recruitment.ui.search.categories.CategoriesScreen
import vku.recruitment.ui.search.filter.FilterScreen

/** Navigates with the app's back-stack rules (roots clear the stack, tabs keep state). */
fun NavHostController.go(route: String) = navigate(route) {
    launchSingleTop = true
    when {
        route in Routes.ROOTS -> popUpTo(0) { inclusive = true }
        route == Routes.INTERVIEW_HISTORY -> popUpTo(Routes.HOME)
        route in Routes.TABS -> popUpTo(Routes.HOME) { saveState = true }
    }
}

private fun longArgument(name: String, default: Long? = null) =
    navArgument(name) {
        type = NavType.LongType
        default?.let { defaultValue = it }
    }

private fun NavBackStackEntry.longArg(name: String): Long = arguments?.getLong(name) ?: 0L

/** Destination taking a single `{id}` argument. */
private fun NavGraphBuilder.withId(route: String, content: @Composable (Long) -> Unit) =
    composable(route, arguments = listOf(longArgument(Routes.ARG_ID))) { content(it.longArg(Routes.ARG_ID)) }

private const val TAB_FADE_MILLIS = 180
private const val PUSH_MILLIS = 320
private const val PUSH_FRACTION = 10

private val tabRoutes = Routes.TABS + Routes.HOME

/** Switching between bottom-bar tabs cross-fades; everything else slides. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch() =
    initialState.destination.route in tabRoutes && targetState.destination.route in tabRoutes

/** A new screen slides in a little from the side while fading in (from the left when going back). */
private fun pushIn(forward: Boolean): EnterTransition =
    fadeIn(tween(PUSH_MILLIS)) +
        slideInHorizontally(tween(PUSH_MILLIS, easing = FastOutSlowInEasing)) { if (forward) it / PUSH_FRACTION else -it / PUSH_FRACTION }

private fun pushOut(forward: Boolean): ExitTransition =
    fadeOut(tween(PUSH_MILLIS)) +
        slideOutHorizontally(tween(PUSH_MILLIS, easing = FastOutSlowInEasing)) { if (forward) -it / PUSH_FRACTION else it / PUSH_FRACTION }

@Composable
fun AppNavHost(
    nav: NavHostController,
    main: MainViewModel,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val go: (String) -> Unit = { nav.go(it) }
    val back: () -> Unit = { if (!nav.popBackStack()) nav.go(Routes.HOME) }
    val barState = rememberBottomBarState()
    val bottom: @Composable () -> Unit = {
        val entry by nav.currentBackStackEntryAsState()
        BottomBar(current = entry?.destination?.route, onNavigate = go, onCreate = onCreate, state = barState)
    }
    // One interview session is shared by every interview step.
    val interviewVm: InterviewViewModel =
        koinViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)

    NavHost(
        navController = nav,
        startDestination = Routes.START,
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        enterTransition = { if (isTabSwitch()) fadeIn(tween(TAB_FADE_MILLIS)) else pushIn(forward = true) },
        exitTransition = { if (isTabSwitch()) fadeOut(tween(TAB_FADE_MILLIS)) else pushOut(forward = true) },
        popEnterTransition = { pushIn(forward = false) },
        popExitTransition = { pushOut(forward = false) },
    ) {
        // Start and auth
        composable(Routes.START) { StartScreen(main, go) }
        composable(Routes.WELCOME) {
            WelcomeScreen {
                main.session.welcomed = true
                go(Routes.LOGIN)
            }
        }
        composable(Routes.LOGIN) { LoginScreen(onNavigate = go) }
        composable(Routes.SIGNUP) { SignupScreen(onNavigate = go) }
        composable(Routes.FORGOT) { ForgotScreen(onNavigate = go) }
        composable(Routes.CHECK_EMAIL) {
            CheckEmailScreen(email = it.arguments?.getString(Routes.ARG_EMAIL).orEmpty(), onNavigate = go)
        }
        composable(Routes.PASSWORD_SUCCESS) { PasswordSuccessScreen(onNavigate = go) }

        // Tabs
        composable(Routes.HOME) { HomeScreen(onNavigate = go, bottomBar = bottom) }
        composable(Routes.COMMUNITY) { CommunityScreen(onNavigate = go, bottomBar = bottom) }
        composable(Routes.MESSAGES) { MessagesScreen(onNavigate = go, bottomBar = bottom) }
        composable(Routes.SAVED) { SavedJobsScreen(onNavigate = go, onBack = back) }

        // Jobs
        composable(Routes.SEARCH) { SearchScreen(onNavigate = go, onBack = back) }
        composable(Routes.CATEGORIES) { CategoriesScreen(onNavigate = go, onBack = back) }
        composable(Routes.FILTER) { FilterScreen(onNavigateToSearch = { go(Routes.SEARCH) }, onBack = back) }
        composable(Routes.RECOMMENDATIONS) { RecommendationsScreen(onNavigate = go, onBack = back) }
        withId(Routes.JOB) { JobDetailScreen(id = it, onNavigate = go, onBack = back) }
        withId(Routes.MATCH) { MatchScreen(id = it, onNavigate = go, onBack = back) }
        withId(Routes.APPLY) { ApplyScreen(id = it, onNavigate = go, onBack = back) }
        withId(Routes.APPLIED) { AppliedScreen(id = it, onNavigate = go) }
        composable(Routes.APPLICATIONS) { ApplicationsScreen(onNavigate = go, onBack = back) }
        withId(Routes.APPLICATION) { ApplicationDetailScreen(id = it, onNavigate = go, onBack = back) }
        composable(Routes.NOTIFICATIONS) { NotificationsScreen(onNavigate = go, onBack = back) }

        // Profile
        composable(Routes.PROFILE) { ProfileScreen(onNavigate = go, bottomBar = bottom) }
        composable(Routes.PROFILE_EDIT) { ProfileEditScreen(onBack = back) }
        composable(Routes.ABOUT) { AboutScreen(onBack = back) }
        composable(Routes.SKILLS) { SkillsScreen(onBack = back) }
        composable(Routes.LANGUAGES) { LanguagesScreen(onNavigate = go, onBack = back) }
        composable(Routes.RESUMES) { ResumesScreen(onNavigate = go, onBack = back) }
        withId(Routes.RESUME) { ResumeDetailScreen(id = it, onBack = back) }
        composable(Routes.SETTINGS) {
            SettingsScreen(onThemeChanged = { main.dark.value = it }, onNavigate = go, onBack = back)
        }
        composable(Routes.PASSWORD) { PasswordScreen(onBack = back) }
        composable(Routes.JOB_PREFERENCES) { JobPreferencesScreen(onBack = back) }
        composable(Routes.ENTRY, arguments = listOf(longArgument(Routes.ARG_ENTRY_ID, default = 0L))) {
            EntryEditorScreen(
                kind = it.arguments?.getString(Routes.ARG_KIND).orEmpty(),
                id = it.longArg(Routes.ARG_ENTRY_ID),
                onBack = back,
            )
        }

        // Community and chat
        withId(Routes.POST) { PostDetailScreen(id = it, onNavigate = go, onBack = back) }
        composable(Routes.POST_NEW, arguments = listOf(longArgument(Routes.ARG_JOB_ID, default = 0L))) {
            NewPostScreen(jobId = it.longArg(Routes.ARG_JOB_ID), onNavigate = go, onBack = back)
        }
        withId(Routes.COMPANY) { CompanyDetailScreen(id = it, onNavigate = go, onBack = back) }
        withId(Routes.CHAT) { ChatScreen(id = it, onBack = back) }

        // Interview practice
        composable(Routes.INTERVIEW_SETUP, arguments = listOf(longArgument(Routes.ARG_JOB, default = 0L))) {
            InterviewSetupScreen(
                it.longArg(Routes.ARG_JOB),
                onContinue = { go(Routes.INTERVIEW_CHECK) },
                onBack = back,
            )
        }
        composable(Routes.INTERVIEW_CHECK) {
            MicrophoneCheck(onReady = { go(Routes.INTERVIEW_PREPARE) }, onBack = back)
        }
        composable(Routes.INTERVIEW_PREPARE) {
            InterviewPrepareScreen(interviewVm, onReady = { go(Routes.INTERVIEW_ROOM) }, onBack = back)
        }
        composable(Routes.INTERVIEW_ROOM) {
            InterviewRoomScreen(interviewVm, onFinish = { go(Routes.INTERVIEW_GRADING) }, onExit = { go(Routes.HOME) })
        }
        composable(Routes.INTERVIEW_GRADING) {
            InterviewGradingScreen(interviewVm, onDone = { go(Routes.INTERVIEW_RESULT) }, onHome = { go(Routes.HOME) })
        }
        composable(Routes.INTERVIEW_RESULT) {
            InterviewResultScreen(
                interviewVm,
                onQuestion = { go(Routes.interviewQuestion(it)) },
                onHome = { go(Routes.HOME) },
            )
        }
        composable(
            Routes.INTERVIEW_QUESTION,
            arguments = listOf(navArgument(Routes.ARG_INDEX) { type = NavType.IntType }),
        ) {
            InterviewQuestionDetailScreen(interviewVm, it.arguments?.getInt(Routes.ARG_INDEX) ?: 0, back)
        }
        composable(Routes.INTERVIEW_HISTORY) {
            val scope = rememberCoroutineScope()
            InterviewHistoryScreen(
                vm = interviewVm,
                onOpen = { session ->
                    scope.launch {
                        runCatching { interviewVm.open(session.id) }
                            .onSuccess { go(Routes.INTERVIEW_RESULT) }
                    }
                },
                onStart = { go(Routes.interviewSetup()) },
                onBack = back,
            )
        }
    }
}

/** Asks for the microphone before the interview starts. */
@Composable
private fun MicrophoneCheck(onReady: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var micGranted by remember {
        mutableStateOf(
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { micGranted = it }
    InterviewCheckScreen(micGranted, { permission.launch(Manifest.permission.RECORD_AUDIO) }, onReady, onBack)
}
