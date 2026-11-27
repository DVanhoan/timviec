package vku.recruitment.ui.interview

import vku.recruitment.ui.components.softCard
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.LocalInterviewRoomColors

private const val TIP_COLUMNS = 2
private const val MIC_OK_BACKGROUND_ALPHA = 0.12f

/** S-04: kiểm tra thiết bị trước khi vào phòng. */
@Composable
fun InterviewCheckScreen(micOk: Boolean, onRequestMic: () -> Unit, onStart: () -> Unit, onBack: () -> Unit) {
    var camera by remember { mutableStateOf(true) }
    val cardShape = RoundedCornerShape(AppDimens.RadiusLg)
    val smallShape = RoundedCornerShape(AppDimens.RadiusMd)

    Screen(
        title = stringResource(R.string.interview_check_title),
        back = onBack,
        bottom = {
            Column(Modifier.padding(AppDimens.SpaceLg)) {
                Action(stringResource(R.string.interview_enter), onStart, enabled = micOk)
                Text(
                    stringResource(R.string.interview_enter_hint),
                    modifier = Modifier.fillMaxWidth().padding(top = AppDimens.SpaceSm),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = JobspotColors.Subtle,
                )
            }
        },
    ) {
        Text(stringResource(R.string.interview_check_intro), color = JobspotColors.Muted)
        Text(
            stringResource(
                R.string.interview_check_summary,
                InterviewDraft.role,
                InterviewDraft.level,
                InterviewDraft.count,
                stringResource(languageLabel(InterviewDraft.language)),
            ),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )

        // Camera preview placeholder (CameraX arrives with the room slice).
        Box(
            Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.interview_camera_height))
                .background(LocalInterviewRoomColors.current.panel, cardShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                stringResource(if (camera) R.string.interview_camera_preview else R.string.interview_camera_off),
                color = JobspotColors.OnPrimary,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .softCard(smallShape)
                .padding(dimensionResource(R.dimen.search_list_gap)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.interview_camera), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.interview_camera_hint), style = MaterialTheme.typography.bodySmall, color = JobspotColors.Muted)
            }
            Switch(checked = camera, onCheckedChange = { camera = it })
        }

        Column(
            Modifier
                .fillMaxWidth()
                .softCard(cardShape)
                .padding(AppDimens.SpaceLg),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
        ) {
            Text(stringResource(R.string.interview_mic_test), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.interview_mic_read), color = JobspotColors.Muted)
            if (micOk) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(JobspotColors.Green.copy(alpha = MIC_OK_BACKGROUND_ALPHA), RoundedCornerShape(dimensionResource(R.dimen.search_gap)))
                        .padding(AppDimens.SpaceMd),
                ) { Text(stringResource(R.string.interview_mic_ok), color = JobspotColors.Green, fontWeight = FontWeight.Bold) }
            } else {
                Action(stringResource(R.string.interview_mic_allow), onRequestMic, secondary = true)
            }
        }

        Text(stringResource(R.string.interview_tips_title), style = MaterialTheme.typography.titleMedium)
        stringArrayResource(R.array.interview_tips).toList().chunked(TIP_COLUMNS).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap))) {
                pair.forEach { tip ->
                    Box(Modifier.weight(1f).background(JobspotColors.LavenderLight, smallShape).padding(AppDimens.SpaceMd)) {
                        Text(tip, style = MaterialTheme.typography.bodySmall, color = JobspotColors.OnLavender)
                    }
                }
            }
        }
    }
}
