package vku.recruitment.ui.community.post

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import vku.recruitment.R
import vku.recruitment.data.models.Post
import vku.recruitment.data.source.remote.ApiEndpoints
import vku.recruitment.extension.timeAgo
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.textSize

private const val PREVIEW_LINES = 4

/** A post in a list: author, title, the start of the text, picture and like/comment counts. */
@Composable
fun PostCardItem(
    post: Post,
    onNavigate: (String) -> Unit,
    onLike: () -> Unit,
) {
    val openPost = { onNavigate(Routes.post(post.id)) }
    Panel(onClick = openPost) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val author = post.authorName.orEmpty()
            Avatar(author, dimensionResource(R.dimen.notification_avatar))
            Column {
                Text(text = author, style = MaterialTheme.typography.titleSmall, color = JobspotColors.Ink)
                Text(text = timeAgo(post.createdAt.orEmpty()), style = MaterialTheme.typography.bodySmall, color = JobspotColors.Subtle)
            }
        }
        Text(text = post.title, style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
        Text(
            text = post.body.orEmpty(),
            maxLines = PREVIEW_LINES,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = textSize(R.dimen.line_title_small)),
            color = JobspotColors.Muted,
        )
        if (post.hasImage) {
            AsyncImage(
                model = ApiEndpoints.postImageUrl(post.id),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.post_image_height)),
                contentScale = ContentScale.Crop,
            )
        }
        post.jobId?.let { jobId ->
            TextButton(onClick = { onNavigate(Routes.job(jobId)) }) { Text(stringResource(R.string.post_attached_job)) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onLike) {
                Icon(
                    if (post.liked) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                    stringResource(R.string.post_like),
                    tint = JobspotColors.Orange,
                )
            }
            Text(post.likesCount.toString())
            IconButton(onClick = openPost) {
                Icon(Icons.Outlined.ChatBubbleOutline, stringResource(R.string.post_comment))
            }
            Text(post.commentsCount.toString())
        }
    }
}
