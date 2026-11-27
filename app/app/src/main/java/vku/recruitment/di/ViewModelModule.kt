package vku.recruitment.di

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import vku.recruitment.utils.Constants.Koin
import vku.recruitment.ui.applications.ApplicationsViewModel
import vku.recruitment.ui.applications.detail.ApplicationDetailViewModel
import vku.recruitment.ui.auth.checkemail.CheckEmailViewModel
import vku.recruitment.ui.auth.forgot.ForgotViewModel
import vku.recruitment.ui.auth.login.LoginViewModel
import vku.recruitment.ui.auth.signup.SignupViewModel
import vku.recruitment.ui.community.CommunityViewModel
import vku.recruitment.ui.community.company.CompanyDetailViewModel
import vku.recruitment.ui.community.new_post.NewPostViewModel
import vku.recruitment.ui.community.post.PostDetailViewModel
import vku.recruitment.ui.home.HomeViewModel
import vku.recruitment.ui.interview.InterviewViewModel
import vku.recruitment.ui.job.applied.AppliedViewModel
import vku.recruitment.ui.job.apply.ApplyViewModel
import vku.recruitment.ui.job.detail.JobDetailViewModel
import vku.recruitment.ui.job.match.MatchViewModel
import vku.recruitment.ui.job.recommendations.RecommendationsViewModel
import vku.recruitment.ui.main.MainViewModel
import vku.recruitment.ui.messages.MessagesViewModel
import vku.recruitment.ui.messages.chat.ChatViewModel
import vku.recruitment.ui.notifications.NotificationsViewModel
import vku.recruitment.ui.profile.ProfileViewModel
import vku.recruitment.ui.profile.about.AboutViewModel
import vku.recruitment.ui.profile.edit.ProfileEditViewModel
import vku.recruitment.ui.profile.entry.EntryEditorViewModel
import vku.recruitment.ui.profile.languages.LanguagesViewModel
import vku.recruitment.ui.profile.password.PasswordViewModel
import vku.recruitment.ui.profile.preferences.JobPreferencesViewModel
import vku.recruitment.ui.profile.resume_detail.ResumeDetailViewModel
import vku.recruitment.ui.profile.resumes.ResumesViewModel
import vku.recruitment.ui.profile.settings.SettingsViewModel
import vku.recruitment.ui.profile.skills.SkillsViewModel
import vku.recruitment.ui.saved.SavedJobsViewModel
import vku.recruitment.ui.search.SearchViewModel
import vku.recruitment.ui.search.categories.CategoriesViewModel
import vku.recruitment.ui.search.filter.FilterViewModel

val viewModelModule = module {
    viewModel { MainViewModel(get(), get(), get(named(Koin.TOKEN_EXPIRED_EVENT))) }
    viewModel { LoginViewModel(get()) }
    viewModel { SignupViewModel(get()) }
    viewModel { ForgotViewModel(get()) }
    viewModel { CheckEmailViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { SearchViewModel(get(), get()) }
    viewModel { FilterViewModel(get()) }
    viewModel { CategoriesViewModel(get()) }
    viewModel { RecommendationsViewModel(get()) }
    viewModel { JobDetailViewModel(get()) }
    viewModel { MatchViewModel(get()) }
    viewModel { ApplyViewModel(get(), get(), get(), get()) }
    viewModel { JobPreferencesViewModel(get()) }
    viewModel { AppliedViewModel(get()) }
    viewModel { SavedJobsViewModel(get(), get(), get()) }
    viewModel { NotificationsViewModel(get()) }
    viewModel { ApplicationsViewModel(get()) }
    viewModel { ApplicationDetailViewModel(get()) }
    viewModel { MessagesViewModel(get()) }
    viewModel { ChatViewModel(get(), get(), get()) }
    viewModel { CommunityViewModel(get(), get()) }
    viewModel { PostDetailViewModel(get()) }
    viewModel { NewPostViewModel(get(), get(), get()) }
    viewModel { CompanyDetailViewModel(get(), get(), get(), get()) }
    viewModel { ProfileViewModel(get()) }
    viewModel { ProfileEditViewModel(get()) }
    viewModel { AboutViewModel(get()) }
    viewModel { EntryEditorViewModel(get()) }
    viewModel { SkillsViewModel(get()) }
    viewModel { LanguagesViewModel(get()) }
    viewModel { ResumesViewModel(get(), get()) }
    viewModel { ResumeDetailViewModel(get()) }
    viewModel { SettingsViewModel(get(), get(), get()) }
    viewModel { PasswordViewModel(get()) }
    viewModel { InterviewViewModel(get()) }
}


