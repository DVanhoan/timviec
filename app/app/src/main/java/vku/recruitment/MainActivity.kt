package vku.recruitment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.ui.main.MainViewModel
import vku.recruitment.ui.navigation.AppNavHost
import vku.recruitment.ui.navigation.CreateSheet
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.navigation.go
import vku.recruitment.ui.theme.JobspotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JobspotApp() }
    }
}

/** Root of the app: theme, navigation, global snackbar and the session-expired redirect. */
@Composable
fun JobspotApp(vm: MainViewModel = koinViewModel()) {
    val dark by vm.dark.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val expired by vm.expired.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    var showCreate by remember { mutableStateOf(false) }
    val expiredText = stringResource(R.string.session_expired)

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.setMessage(null)
        }
    }

    LaunchedEffect(expired) {
        if (expired) {
            nav.go(Routes.LOGIN)
            vm.expired.value = false
            vm.setMessage(expiredText)
        }
    }

    JobspotTheme(dark) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize()) {
                AppNavHost(nav = nav, main = vm, onCreate = { showCreate = true })
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
                SnackbarHost(
                    snackbar,
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = dimensionResource(R.dimen.snackbar_bottom_offset)),
                )
            }
            if (showCreate) CreateSheet(dismiss = { showCreate = false }, onNavigate = { nav.go(it) })
        }
    }
}
