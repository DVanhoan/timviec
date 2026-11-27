package vku.recruitment.ui.community.post

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.ui.components.Action
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Field
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.theme.AppDimens

@Composable
fun PostDetailScreen(
    id: Long,
    vm: PostDetailViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val post by vm.post.collectAsStateWithLifecycle()
    val comments by vm.comments.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var comment by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(id) { vm.load(id) }

    Screen(stringResource(R.string.post_title), onBack) {
        val current = post
        if (current == null) {
            if (error == null) {
                Box(Modifier.fillMaxWidth().padding(AppDimens.SpaceXxxl), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else {
            PostCardItem(post = current, onNavigate = onNavigate, onLike = vm::toggleLike)
            Text(current.body.orEmpty())
        }
        ErrorText(error)

        Field(stringResource(R.string.post_comment), comment, { comment = it }, stringResource(R.string.post_comment_hint))
        Action(stringResource(R.string.chat_send), { vm.addComment(id, comment) { comment = "" } })

        comments.forEach { c ->
            Panel {
                Text(c.authorName.orEmpty(), style = MaterialTheme.typography.labelLarge)
                Text(c.body)
            }
        }
    }
}
