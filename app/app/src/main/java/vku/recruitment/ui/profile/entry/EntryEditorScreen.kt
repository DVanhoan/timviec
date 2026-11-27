package vku.recruitment.ui.profile.entry

import androidx.activity.compose.BackHandler
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.ProfileEntry
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ConfirmSheet
import vku.recruitment.ui.components.DateSheet
import vku.recruitment.ui.components.DiscardChangesSheet
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Picker
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.SettingRow
import vku.recruitment.ui.profile.entryTitle
import vku.recruitment.ui.theme.AppDimens

private const val DESCRIPTION_LINES = 5

/** Fields chosen from a list. */
private enum class PickField(@StringRes val title: Int, @ArrayRes val options: Int?) {
    Level(R.string.entry_level, R.array.entry_levels),
    Institution(R.string.entry_institution, R.array.entry_institutions),
    Field(R.string.entry_field, R.array.entry_fields),
    Language(R.string.entry_language_name, R.array.entry_languages),
    Oral(R.string.entry_oral, null),
    Written(R.string.entry_written, null),
}

private enum class DateField(@StringRes val title: Int) {
    Start(R.string.entry_start_date),
    End(R.string.entry_end_date),
}

private enum class Confirm { Delete, Discard }

@Composable
fun EntryEditorScreen(
    kind: String,
    id: Long,
    vm: EntryEditorViewModel = koinViewModel(),
    onBack: () -> Unit,
) {
    val initial by vm.initial.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    LaunchedEffect(id) { vm.load(id) }

    val kindTitle = stringResource(entryTitle(kind))
    val screenTitle = stringResource(if (id == 0L) R.string.entry_add_title else R.string.entry_edit_title, kindTitle)
    val saved = initial
    if (saved == null) {
        Screen(screenTitle, onBack) { ErrorText(error) }
        return
    }

    var form by remember(saved) { mutableStateOf(saved) }
    var picking by remember { mutableStateOf<PickField?>(null) }
    var dating by remember { mutableStateOf<DateField?>(null) }
    var confirm by remember { mutableStateOf<Confirm?>(null) }

    val leave = { if (form != saved) confirm = Confirm.Discard else onBack() }
    BackHandler(onBack = leave)

    Screen(screenTitle, leave) {
        when (kind) {
            ProfileEntry.EXPERIENCE -> {
                Field(stringResource(R.string.entry_job_title), form.title, { form = form.copy(title = it) })
                Field(stringResource(R.string.entry_company), form.company, { form = form.copy(company = it) })
            }
            ProfileEntry.EDUCATION -> {
                SettingRow(stringResource(R.string.entry_level), form.level) { picking = PickField.Level }
                SettingRow(stringResource(R.string.entry_institution), form.institution) { picking = PickField.Institution }
                SettingRow(stringResource(R.string.entry_field), form.field) { picking = PickField.Field }
            }
            ProfileEntry.AWARD -> {
                Field(stringResource(R.string.entry_award_title), form.title, { form = form.copy(title = it) })
                Field(stringResource(R.string.entry_achievement), form.achievement, { form = form.copy(achievement = it) })
            }
            ProfileEntry.LANGUAGE -> LanguageFields(form, onChange = { form = it }, onPick = { picking = it })
        }
        if (kind != ProfileEntry.LANGUAGE) {
            PeriodFields(kind, form, onChange = { form = it }, onPickDate = { dating = it })
            Field(
                stringResource(R.string.entry_description),
                form.description,
                { form = form.copy(description = it) },
                stringResource(R.string.entry_description_hint),
                lines = DESCRIPTION_LINES,
            )
        }
        ErrorText(error)
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd)) {
            if (id != 0L) {
                Action(stringResource(R.string.action_delete), { confirm = Confirm.Delete }, secondary = true, modifier = Modifier.weight(1f))
            }
            Action(stringResource(R.string.action_save), { vm.save(id, kind, form, onBack) }, modifier = Modifier.weight(1f))
        }
    }

    dating?.let { field ->
        val value = if (field == DateField.Start) form.startDate else form.endDate
        DateSheet(stringResource(field.title), value, { dating = null }) { date ->
            form = if (field == DateField.Start) form.copy(startDate = date) else form.copy(endDate = date)
        }
    }

    picking?.let { field -> FieldPicker(field, form, onChange = { form = it }, dismiss = { picking = null }) }

    when (confirm) {
        Confirm.Delete -> ConfirmSheet(
            title = stringResource(R.string.entry_delete_title, kindTitle),
            description = stringResource(R.string.entry_delete_description),
            dismiss = { confirm = null },
            confirm = { vm.delete(id, onBack) },
            button = stringResource(R.string.action_delete),
        )
        Confirm.Discard -> DiscardChangesSheet(dismiss = { confirm = null }, discard = onBack)
        null -> Unit
    }
}

@Composable
private fun LanguageFields(form: EntryForm, onChange: (EntryForm) -> Unit, onPick: (PickField) -> Unit) {
    SettingRow(stringResource(R.string.entry_language_name), form.name) { onPick(PickField.Language) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(form.firstLanguage, { onChange(form.copy(firstLanguage = it)) })
        Text(stringResource(R.string.entry_first_language))
    }
    SettingRow(stringResource(R.string.entry_oral), stringResource(R.string.language_level, form.oral)) { onPick(PickField.Oral) }
    SettingRow(stringResource(R.string.entry_written), stringResource(R.string.language_level, form.written)) {
        onPick(PickField.Written)
    }
    Text(stringResource(R.string.entry_level_scale), style = MaterialTheme.typography.bodySmall)
}

/** Start/end dates and "I work here now"; awards only have an end date. */
@Composable
private fun PeriodFields(kind: String, form: EntryForm, onChange: (EntryForm) -> Unit, onPickDate: (DateField) -> Unit) {
    val isAward = kind == ProfileEntry.AWARD
    if (!isAward) {
        SettingRow(stringResource(R.string.entry_start_date), form.startDate, Icons.Outlined.CalendarMonth) {
            onPickDate(DateField.Start)
        }
    }
    if (!form.current || isAward) {
        SettingRow(stringResource(R.string.entry_end_date), form.endDate, Icons.Outlined.CalendarMonth) {
            onPickDate(DateField.End)
        }
    }
    if (!isAward) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(form.current, { onChange(form.copy(current = it)) })
            Text(stringResource(R.string.entry_current), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun FieldPicker(field: PickField, form: EntryForm, onChange: (EntryForm) -> Unit, dismiss: () -> Unit) {
    val title = stringResource(field.title)
    val options = field.options?.let { stringArrayResource(it).toList() }
    if (options == null) {
        // Oral / written level 0–10.
        val levels = (0..EntryForm.MAX_LEVEL).map { it.toString() }
        val labels = levels.associateWith { stringResource(R.string.language_level, it.toInt()) }
        val selected = if (field == PickField.Oral) form.oral else form.written
        Picker(
            title = title,
            values = levels,
            selected = selected.toString(),
            dismiss = dismiss,
            choose = { value ->
                val level = value.toInt()
                onChange(if (field == PickField.Oral) form.copy(oral = level) else form.copy(written = level))
            },
            searchable = false,
            label = { labels[it] ?: it },
        )
        return
    }
    val selected = when (field) {
        PickField.Level -> form.level
        PickField.Institution -> form.institution
        PickField.Field -> form.field
        else -> form.name
    }
    Picker(
        title = title,
        values = options,
        selected = selected,
        dismiss = dismiss,
        choose = { value ->
            onChange(
                when (field) {
                    PickField.Level -> form.copy(level = value)
                    PickField.Institution -> form.copy(institution = value)
                    PickField.Field -> form.copy(field = value)
                    else -> form.copy(name = value)
                },
            )
        },
        fullScreen = true,
    )
}
