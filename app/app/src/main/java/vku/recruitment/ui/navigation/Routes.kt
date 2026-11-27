package vku.recruitment.ui.navigation

/**
 * Every navigation destination. Screens call the helper functions (`Routes.job(id)`)
 * instead of building route strings by hand, so a route is changed in one place.
 */
object Routes {
    // Arguments
    const val ARG_ID = "id"
    const val ARG_JOB = "job"
    const val ARG_JOB_ID = "jobId"
    const val ARG_EMAIL = "email"
    const val ARG_INDEX = "i"
    const val ARG_KIND = "kind"
    const val ARG_ENTRY_ID = "entryId"

    // Start and auth
    const val START = "start"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val FORGOT = "forgot"
    const val CHECK_EMAIL = "check-email/{$ARG_EMAIL}"
    const val PASSWORD_SUCCESS = "password-success"

    // Main tabs
    const val HOME = "home"
    const val COMMUNITY = "community"
    const val MESSAGES = "messages"
    const val SAVED = "saved"

    // Jobs
    const val SEARCH = "search"
    const val CATEGORIES = "categories"
    const val FILTER = "filter"
    const val RECOMMENDATIONS = "recommendations"
    const val JOB = "job/{$ARG_ID}"
    const val MATCH = "match/{$ARG_ID}"
    const val APPLY = "apply/{$ARG_ID}"
    const val APPLIED = "applied/{$ARG_ID}"
    const val APPLICATIONS = "applications"
    const val APPLICATION = "application/{$ARG_ID}"
    const val NOTIFICATIONS = "notifications"

    // Profile
    const val PROFILE = "profile"
    const val PROFILE_EDIT = "profile-edit"
    const val ABOUT = "about"
    const val SKILLS = "skills"
    const val LANGUAGES = "languages"
    const val RESUMES = "resumes"
    const val RESUME = "resume/{$ARG_ID}"
    const val SETTINGS = "settings"
    const val PASSWORD = "password"
    const val JOB_PREFERENCES = "job-preferences"
    const val ENTRY = "entry/{$ARG_KIND}?$ARG_ENTRY_ID={$ARG_ENTRY_ID}"

    // Community and chat
    const val POST = "post/{$ARG_ID}"
    const val POST_NEW = "post-new?$ARG_JOB_ID={$ARG_JOB_ID}"
    const val COMPANY = "company/{$ARG_ID}"
    const val CHAT = "chat/{$ARG_ID}"

    // Interview practice
    const val INTERVIEW_SETUP = "interview-setup?$ARG_JOB={$ARG_JOB}"
    const val INTERVIEW_CHECK = "interview-check"
    const val INTERVIEW_PREPARE = "interview-prepare"
    const val INTERVIEW_ROOM = "interview-room"
    const val INTERVIEW_GRADING = "interview-grading"
    const val INTERVIEW_RESULT = "interview-result"
    const val INTERVIEW_QUESTION = "interview-q/{$ARG_INDEX}"
    const val INTERVIEW_HISTORY = "interview-history"

    fun checkEmail(email: String) = "check-email/${android.net.Uri.encode(email)}"
    fun job(id: Long) = "job/$id"
    fun match(id: Long) = "match/$id"
    fun apply(id: Long) = "apply/$id"
    fun applied(id: Long) = "applied/$id"
    fun application(id: Long) = "application/$id"
    fun resume(id: Long) = "resume/$id"
    fun entry(kind: String, entryId: Long = 0) = "entry/$kind?$ARG_ENTRY_ID=$entryId"
    fun post(id: Long) = "post/$id"
    fun newPost(jobId: Long = 0) = "post-new?$ARG_JOB_ID=$jobId"
    fun company(id: Long) = "company/$id"
    fun chat(id: Long) = "chat/$id"
    fun interviewSetup(jobId: Long = 0) = "interview-setup?$ARG_JOB=$jobId"
    fun interviewQuestion(index: Int) = "interview-q/$index"

    /** Destinations that clear the whole back stack. */
    val ROOTS = setOf(HOME, LOGIN, WELCOME)

    /** Bottom-bar tabs: they keep their state when switching. */
    val TABS = setOf(COMMUNITY, MESSAGES, PROFILE)
}
