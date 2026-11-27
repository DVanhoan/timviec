package vku.recruitment.ui.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import vku.recruitment.R
import vku.recruitment.data.source.remote.ApiException
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.main.MainViewModel
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize
import vku.recruitment.utils.Constants.Network
import vku.recruitment.utils.UiText
import kotlinx.coroutines.launch

/** Splash: decides between welcome, login and home, and offers a retry when offline. */
@Composable
fun StartScreen(vm: MainViewModel, onNavigate: (String) -> Unit) {
    var error by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    val networkError = UiText.Res(R.string.error_network).asString()

    LaunchedEffect(retry) {
        error = null
        if (vm.session.token == null) {
            onNavigate(if (vm.session.welcomed) Routes.LOGIN else Routes.WELCOME)
            return@LaunchedEffect
        }
        try {
            vm.reloadUser()
            onNavigate(Routes.HOME)
        } catch (e: ApiException) {
            if (e.status == Network.HTTP_UNAUTHORIZED) onNavigate(Routes.LOGIN) else error = e.message
        } catch (e: Exception) {
            error = e.message ?: networkError
        }
    }

    val message = error
    if (message == null) {
        Splash()
    } else {
        Screen(stringResource(R.string.start_title)) {
            Text(message)
            Action(stringResource(R.string.start_retry), { retry++ })
            Action(
                stringResource(R.string.start_other_account),
                {
                    vm.session.token = null
                    onNavigate(Routes.LOGIN)
                },
                secondary = true,
            )
        }
    }
}

private const val SPLASH_START_SCALE = 0.6f
private const val SPLASH_TEXT_DELAY = 180
private const val SPLASH_TEXT_MILLIS = 450

/** Splash: the brand gradient, the logo springs in and the name fades up under it. */
@Composable
private fun Splash() {
    val still = LocalInspectionMode.current
    val scale = remember { Animatable(if (still) 1f else SPLASH_START_SCALE) }
    val text = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)) }
        text.animateTo(1f, tween(SPLASH_TEXT_MILLIS, delayMillis = SPLASH_TEXT_DELAY))
    }
    val rise = dimensionResource(R.dimen.appear_offset)
    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(JobspotColors.NavyGradStart, JobspotColors.NavyGradEnd))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painterResource(R.drawable.brand_mark),
            null,
            Modifier
                .size(dimensionResource(R.dimen.splash_logo))
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    alpha = scale.value.coerceIn(0f, 1f)
                },
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.splash_logo_gap)))
        Text(
            stringResource(R.string.app_name),
            modifier = Modifier.graphicsLayer {
                alpha = text.value
                translationY = (1f - text.value) * rise.toPx()
            },
            color = JobspotColors.OnPrimary,
            fontSize = textSize(R.dimen.text_splash_brand),
            fontWeight = FontWeight.Bold,
        )
    }
}
