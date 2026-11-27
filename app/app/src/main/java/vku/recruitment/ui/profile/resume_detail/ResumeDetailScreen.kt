package vku.recruitment.ui.profile.resume_detail

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Resume
import vku.recruitment.extension.compactText
import vku.recruitment.extension.openFile
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ConfirmSheet
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.ResumeStatusLabels
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.label
import vku.recruitment.ui.theme.JobspotColors

private const val SKILLS_LINES = 4

@Composable
fun ResumeDetailScreen(
    id: Long,
    vm: ResumeDetailViewModel = koinViewModel(),
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val resume by vm.resume.collectAsStateWithLifecycle()
    val saved by vm.saved.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val chooserTitle = stringResource(R.string.resume_open_chooser)

    LaunchedEffect(id) { vm.load(id) }

    Screen(stringResource(R.string.resume_title), onBack) {
        ErrorText(error)
        resume?.let { cv ->
            Text(cv.filename, style = MaterialTheme.typography.titleLarge)
            Text(label(ResumeStatusLabels, cv.status))
            if (cv.isReady) AnalysisEditor(cv, saved) { skills, years -> vm.saveAnalysis(id, skills, years) }
            Action(
                stringResource(R.string.resume_open),
                { vm.openFile(cv) { file -> context.openFile(file, chooserTitle) } },
                secondary = true,
            )
            Action(stringResource(R.string.resume_delete_file), { confirmDelete = true }, secondary = true)
        }
    }

    if (confirmDelete) {
        ConfirmSheet(
            stringResource(R.string.resume_delete_title),
            stringResource(R.string.resume_delete_description),
            { confirmDelete = false },
            { vm.delete(id, onBack) },
            stringResource(R.string.action_delete),
        )
    }
}

/** Lets the candidate correct the skills and years the AI read from the CV. */
@Composable
private fun AnalysisEditor(cv: Resume, saved: Boolean, onSave: (skills: String, years: String) -> Unit) {
    val separator = stringResource(R.string.separator_comma)
    var skills by remember(cv) { mutableStateOf(cv.analysis?.skills.orEmpty().joinToString(separator)) }
    var years by remember(cv) { mutableStateOf(cv.analysis?.experienceYears?.compactText().orEmpty()) }

    Field(
        stringResource(R.string.resume_skills),
        skills,
        { skills = it },
        stringResource(R.string.resume_skills_hint),
        lines = SKILLS_LINES,
    )
    Field(stringResource(R.string.resume_years), years, { years = it }, keyboard = KeyboardType.Decimal)
    Text(stringResource(R.string.resume_review_hint), style = MaterialTheme.typography.bodyMedium)
    if (saved) Text(stringResource(R.string.resume_saved), color = JobspotColors.Green)
    Action(stringResource(R.string.resume_save), { onSave(skills, years) })
}
