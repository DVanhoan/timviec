package vku.recruitment.ui.community.new_post

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.JobCard
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Section
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens

private const val BODY_LINES = 6
private const val IMAGE_TYPES = "image/*"

@Composable
fun NewPostScreen(
    jobId: Long,
    vm: NewPostViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val author by vm.author.collectAsStateWithLifecycle()
    val job by vm.job.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    var image by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { image = it }

    LaunchedEffect(jobId) { vm.load(jobId) }

    Screen(stringResource(if (jobId > 0) R.string.new_post_share_job else R.string.new_post_title), onBack) {
        author?.let { user ->
            Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd), verticalAlignment = Alignment.CenterVertically) {
                Avatar(user.name)
                Column {
                    Text(user.name, style = MaterialTheme.typography.titleMedium)
                    Text(user.role.orEmpty(), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Field(stringResource(R.string.new_post_title_label), title, { title = it }, stringResource(R.string.new_post_title_hint))
        Field(stringResource(R.string.new_post_body), body, { body = it }, stringResource(R.string.new_post_body_hint), lines = BODY_LINES)

        job?.let {
            Section(stringResource(R.string.new_post_attached_job))
            JobCard(it, go = onNavigate)
        }
        image?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.new_post_image_height)),
            )
        }
        Button(
            onClick = { picker.launch(IMAGE_TYPES) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        ) {
            Icon(Icons.Outlined.Photo, contentDescription = null)
            Spacer(Modifier.width(AppDimens.SpaceSm))
            Text(stringResource(R.string.new_post_add_image), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        ErrorText(error)
        Spacer(Modifier.height(AppDimens.SpaceLg))
        Action(
            stringResource(R.string.new_post_title),
            { vm.submit(title, body, jobId, image) { postId -> onNavigate(Routes.post(postId)) } },
            enabled = title.isNotBlank() && body.isNotBlank() && !loading,
        )
    }
}
