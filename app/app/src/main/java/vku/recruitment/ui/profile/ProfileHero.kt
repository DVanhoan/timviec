package vku.recruitment.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import vku.recruitment.R
import vku.recruitment.data.models.ProfileStats
import vku.recruitment.data.models.User
import vku.recruitment.data.source.remote.ApiEndpoints
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors

private const val AVATAR_BORDER_ALPHA = 0.6f
private const val SUBTITLE_ALPHA = 0.8f
private const val CAPTION_ALPHA = 0.7f
private const val EDIT_BUTTON_ALPHA = 0.18f

/** Dark header with avatar, name, location and the edit button. */
@Composable
fun ProfileHero(user: User, stats: ProfileStats? = null, onNavigate: (String) -> Unit) {
    val onHero = JobspotColors.OnPrimary
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppDimens.RadiusXl),
        color = Color.Transparent,
        shadowElevation = AppDimens.ElevationMd,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(JobspotColors.NavyGradStart, JobspotColors.NavyGradEnd)))
                .padding(AppDimens.SpaceXl),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_list_gap)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ProfileAvatar(user)
                IconButton(onClick = { onNavigate(Routes.SETTINGS) }) {
                    Icon(Icons.Outlined.Settings, stringResource(R.string.settings_title), tint = onHero)
                }
            }

            Column {
                Text(text = user.name, color = onHero, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(AppDimens.SpaceXxs))
                Text(
                    text = user.location?.ifBlank { null } ?: stringResource(R.string.profile_no_location),
                    color = onHero.copy(alpha = SUBTITLE_ALPHA),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceLg)) {
                    stats?.let {
                        HeroStat(it.followingCompanies.toString(), stringResource(R.string.profile_following_companies))
                        HeroStat(it.applications.toString(), stringResource(R.string.profile_applications_count))
                    }
                }
                Surface(
                    shape = RoundedCornerShape(AppDimens.RadiusSm),
                    color = onHero.copy(alpha = EDIT_BUTTON_ALPHA),
                    modifier = Modifier.clip(RoundedCornerShape(AppDimens.RadiusSm)),
                ) {
                    TextButton(
                        onClick = { onNavigate(Routes.PROFILE_EDIT) },
                        contentPadding = PaddingValues(horizontal = AppDimens.SpaceMd, vertical = dimensionResource(R.dimen.profile_edit_padding_v)),
                    ) {
                        Text(
                            text = stringResource(R.string.profile_edit),
                            color = onHero,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(user: User) {
    if (!user.hasAvatar) {
        Avatar(user.name, AppDimens.AvatarLg)
        return
    }
    AsyncImage(
        model = ApiEndpoints.userAvatarUrl(user.id, user.updatedAt),
        contentDescription = null,
        modifier = Modifier
            .size(AppDimens.AvatarLg)
            .clip(CircleShape)
            .border(dimensionResource(R.dimen.profile_avatar_border), JobspotColors.OnPrimary.copy(alpha = AVATAR_BORDER_ALPHA), CircleShape),
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun HeroStat(value: String, caption: String) {
    Column {
        Text(text = value, color = JobspotColors.OnPrimary, style = MaterialTheme.typography.titleMedium)
        Text(
            text = caption,
            color = JobspotColors.OnPrimary.copy(alpha = CAPTION_ALPHA),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
