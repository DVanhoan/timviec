@file:OptIn(ExperimentalLayoutApi::class)

package vku.recruitment.ui.profile.skills

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Tag
import vku.recruitment.ui.theme.AppDimens

@Composable
fun SkillsScreen(
    vm: SkillsViewModel = koinViewModel(),
    onBack: () -> Unit,
) {
    val user by vm.user.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.load() }

    val current = user
    if (current == null) {
        Screen(stringResource(R.string.skills_title), onBack) { ErrorText(error) }
        return
    }

    val skills = remember(current.id) { mutableStateListOf<String>().apply { addAll(current.skills.orEmpty()) } }
    var query by rememberSaveable { mutableStateOf("") }
    val suggestions = stringArrayResource(R.array.skill_suggestions)
    val addSkill = { skill: String ->
        skills.add(skill.trim())
        query = ""
    }

    Screen(stringResource(R.string.skills_title_count, skills.size), onBack) {
        Field("", query, { query = it }, stringResource(R.string.skills_search))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
            verticalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
        ) {
            skills.forEach { skill -> Tag(stringResource(R.string.skills_remove, skill)) { skills.remove(skill) } }
        }
        if (query.isNotBlank()) {
            suggestions
                .filter { it.contains(query, ignoreCase = true) && it !in skills }
                .forEach { suggestion -> TextButton(onClick = { addSkill(suggestion) }) { Text(suggestion) } }
            if (query !in skills) {
                TextButton(onClick = { addSkill(query) }) { Text(stringResource(R.string.skills_add, query)) }
            }
        }
        ErrorText(error)
        Spacer(Modifier.height(dimensionResource(R.dimen.form_bottom_space_small)))
        Action(stringResource(R.string.action_save), { vm.save(skills.toList(), onBack) })
    }
}
