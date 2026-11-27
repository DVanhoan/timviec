@file:OptIn(ExperimentalLayoutApi::class)

package vku.recruitment.ui.profile.edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.DateSheet
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.GenderLabels
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Section
import vku.recruitment.ui.components.SettingRow
import vku.recruitment.ui.components.Tag
import vku.recruitment.ui.components.resolved
import vku.recruitment.ui.profile.ProfileHero
import vku.recruitment.ui.theme.AppDimens

private const val IMAGE_TYPES = "image/*"

@Composable
fun ProfileEditScreen(
    vm: ProfileEditViewModel = koinViewModel(),
    onBack: () -> Unit,
) {
    val user by vm.user.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) vm.uploadAvatar(uri)
    }

    val current = user
    if (current == null) {
        Screen(stringResource(R.string.profile_edit_title), onBack) { ErrorText(error) }
        return
    }

    var form by remember(current.id) { mutableStateOf(ProfileForm.from(current)) }
    var pickDate by remember { mutableStateOf(false) }

    Screen(stringResource(R.string.profile_edit_title), onBack) {
        ProfileHero(current, onNavigate = {})
        TextButton(onClick = { avatarPicker.launch(IMAGE_TYPES) }) { Text(stringResource(R.string.profile_change_photo)) }
        Field(stringResource(R.string.profile_name), form.name, { form = form.copy(name = it) })
        SettingRow(stringResource(R.string.profile_birth_date), form.birthDate, Icons.Outlined.CalendarMonth) {
            pickDate = true
        }
        Section(stringResource(R.string.profile_gender))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
        ) {
            GenderLabels.resolved().forEach { (key, text) ->
                Tag(text, form.gender == key) { form = form.copy(gender = key) }
            }
        }
        Field(stringResource(R.string.profile_email), current.email, {}, keyboard = KeyboardType.Email)
        Text(stringResource(R.string.profile_email_fixed), style = MaterialTheme.typography.bodySmall)
        Field(stringResource(R.string.profile_phone), form.phone, { form = form.copy(phone = it) }, keyboard = KeyboardType.Phone)
        Field(stringResource(R.string.profile_address), form.location, { form = form.copy(location = it) })
        ErrorText(error)
        Action(stringResource(R.string.action_save), { vm.save(form, onBack) })
    }

    if (pickDate) {
        DateSheet(stringResource(R.string.profile_birth_date), form.birthDate, { pickDate = false }) {
            form = form.copy(birthDate = it)
        }
    }
}
