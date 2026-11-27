package vku.recruitment.di

import org.koin.dsl.module
import vku.recruitment.data.repository.*

val repositoryModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<UserRepository> { UserRepositoryImpl(get(), get()) }
    single<JobRepository> { JobRepositoryImpl(get(), get()) }
    single<ProfileRepository> { ProfileRepositoryImpl(get()) }
    single<PostRepository> { PostRepositoryImpl(get()) }
    single<MessageRepository> { MessageRepositoryImpl(get()) }
    single<NotificationRepository> { NotificationRepositoryImpl(get()) }
    single<InterviewRepository> { InterviewRepositoryImpl(get()) }
    single<CompanyRepository> { CompanyRepositoryImpl(get()) }
    single<ApplicationRepository> { ApplicationRepositoryImpl(get()) }
    single<ResumeRepository> { ResumeRepositoryImpl(get(), get()) }
}
