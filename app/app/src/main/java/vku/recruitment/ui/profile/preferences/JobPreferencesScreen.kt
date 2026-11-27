@file:OptIn(ExperimentalLayoutApi::class)

package vku.recruitment.ui.profile.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.SearchableEmploymentLabels
import vku.recruitment.ui.components.Tag
import vku.recruitment.ui.components.WorkplaceLabels
import vku.recruitment.ui.components.resolved
import vku.recruitment.ui.theme.JobspotColors

private const val SALARY_DIGITS = 4

@Composable
fun JobPreferencesScreen(vm: JobPreferencesViewModel = koinViewModel(), onBack: () -> Unit) {
    val loaded by vm.form.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val saved by vm.saved.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.load() }
    var form by remember(loaded) { mutableStateOf(loaded ?: JobPreferencesForm()) }

    Screen(stringResource(R.string.recommendations_preferences), onBack) {
        Text(stringResource(R.string.preferences_intro), color = JobspotColors.Muted)
        Field(
            stringResource(R.string.preferences_roles),
            form.roles,
            { form = form.copy(roles = it) },
            stringResource(R.string.preferences_roles_hint),
        )
        Field(
            stringResource(R.string.preferences_locations),
            form.locations,
            { form = form.copy(locations = it) },
            stringResource(R.string.preferences_locations_hint),
        )
        Text(stringResource(R.string.filter_job_type), fontWeight = FontWeight.Bold)
        Toggles(SearchableEmploymentLabels.resolved(), form.employmentTypes) { form = form.copy(employmentTypes = it) }
        Text(stringResource(R.string.filter_workplace), fontWeight = FontWeight.Bold)
        Toggles(WorkplaceLabels.resolved(), form.workplaces) { form = form.copy(workplaces = it) }
        Field(
            stringResource(R.string.preferences_salary),
            form.salaryMin,
            { value -> form = form.copy(salaryMin = value.filter(Char::isDigit).take(SALARY_DIGITS)) },
            stringResource(R.string.preferences_salary_hint),
            keyboard = KeyboardType.Number,
        )
        AlertSwitch(form.alert) { form = form.copy(alert = it) }
        ErrorText(error)
        if (saved) Text(stringResource(R.string.preferences_saved), color = JobspotColors.Green)
        Action(stringResource(R.string.action_save_upper), { vm.save(form) }, enabled = !loading)
    }
}

@Composable
private fun AlertSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.preferences_alert), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.preferences_alert_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = JobspotColors.Muted,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                colors = SwitchDefaults.colors(checkedThumbColor = JobspotColors.OnPrimary, checkedTrackColor = JobspotColors.Green),
            )
        }
    }
}

@Composable
private fun Toggles(options: Map<String, String>, selected: Set<String>, onChange: (Set<String>) -> Unit) {
    val gap = dimensionResource(R.dimen.chip_gap)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
        options.forEach { (key, label) ->
            Tag(label, key in selected) { onChange(if (key in selected) selected - key else selected + key) }
        }
    }
}
