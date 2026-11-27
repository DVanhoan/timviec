package vku.recruitment.di

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import vku.recruitment.data.local.FileCache
import vku.recruitment.data.local.UploadFileReader
import vku.recruitment.data.source.remote.ApplicationRemoteDataSource
import vku.recruitment.data.source.remote.AuthRemoteDataSource
import vku.recruitment.data.source.remote.AuthRemoteDataSourceImpl
import vku.recruitment.data.source.remote.ApplicationRemoteDataSourceImpl
import vku.recruitment.data.source.remote.CompanyRemoteDataSource
import vku.recruitment.data.source.remote.CompanyRemoteDataSourceImpl
import vku.recruitment.data.source.remote.ConversationRemoteDataSource
import vku.recruitment.data.source.remote.ConversationRemoteDataSourceImpl
import vku.recruitment.data.source.remote.InterviewRemoteDataSource
import vku.recruitment.data.source.remote.InterviewRemoteDataSourceImpl
import vku.recruitment.data.source.remote.JobRemoteDataSource
import vku.recruitment.data.source.remote.JobRemoteDataSourceImpl
import vku.recruitment.data.source.remote.NotificationRemoteDataSource
import vku.recruitment.data.source.remote.NotificationRemoteDataSourceImpl
import vku.recruitment.data.source.remote.PostRemoteDataSource
import vku.recruitment.data.source.remote.PostRemoteDataSourceImpl
import vku.recruitment.data.source.remote.ProfileRemoteDataSource
import vku.recruitment.data.source.remote.ProfileRemoteDataSourceImpl
import vku.recruitment.data.source.remote.ResumeRemoteDataSource
import vku.recruitment.data.source.remote.ResumeRemoteDataSourceImpl
import vku.recruitment.data.source.remote.UserRemoteDataSource
import vku.recruitment.data.source.remote.UserRemoteDataSourceImpl

/** One data source per API area; repositories combine them. */
val dataSourceModule = module {
    single { UploadFileReader(androidContext()) }
    single { FileCache(androidContext()) }

    single<AuthRemoteDataSource> { AuthRemoteDataSourceImpl(api = get(), gson = get()) }
    single<UserRemoteDataSource> { UserRemoteDataSourceImpl(api = get(), gson = get()) }
    single<JobRemoteDataSource> { JobRemoteDataSourceImpl(api = get(), gson = get()) }
    single<ApplicationRemoteDataSource> { ApplicationRemoteDataSourceImpl(api = get(), gson = get()) }
    single<ProfileRemoteDataSource> { ProfileRemoteDataSourceImpl(api = get(), files = get(), gson = get()) }
    single<ResumeRemoteDataSource> { ResumeRemoteDataSourceImpl(api = get(), files = get(), gson = get()) }
    single<PostRemoteDataSource> { PostRemoteDataSourceImpl(api = get(), files = get(), gson = get()) }
    single<CompanyRemoteDataSource> { CompanyRemoteDataSourceImpl(api = get(), gson = get()) }
    single<InterviewRemoteDataSource> { InterviewRemoteDataSourceImpl(api = get(), gson = get()) }
    single<NotificationRemoteDataSource> { NotificationRemoteDataSourceImpl(api = get(), gson = get()) }
    single<ConversationRemoteDataSource> { ConversationRemoteDataSourceImpl(api = get(), gson = get()) }
}
