package vku.recruitment.di

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import vku.recruitment.data.local.Session

/** App-wide singletons that are not part of the network stack. */
val appModule = module {
    single { Session(androidContext()) }

    // Search filters shared between Home, Search and Filter screens.
    single<SnapshotStateMap<String, String>> { mutableStateMapOf() }
}

val appModules = listOf(
    appModule,
    networkModule,
    dataSourceModule,
    repositoryModule,
    viewModelModule,
)
