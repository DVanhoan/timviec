package vku.recruitment.ui.community

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Company
import vku.recruitment.ui.community.post.PostCardItem
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.Empty
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Paging
import vku.recruitment.ui.components.Panel
import vku.recruitment.ui.components.Screen
import vku.recruitment.ui.components.Tag
import vku.recruitment.ui.navigation.Routes
import vku.recruitment.ui.theme.AppDimens

private const val COMPANY_COLUMNS = 2

private enum class CommunityTab(@StringRes val title: Int) {
    Posts(R.string.community_tab_posts),
    Companies(R.string.community_tab_companies),
}

@Composable
fun CommunityScreen(
    vm: CommunityViewModel = koinViewModel(),
    onNavigate: (String) -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(CommunityTab.Posts) }

    LaunchedEffect(tab) {
        when (tab) {
            CommunityTab.Posts -> vm.loadPosts(1)
            CommunityTab.Companies -> vm.loadCompanies(1)
        }
    }

    Screen(
        stringResource(R.string.nav_community),
        actions = {
            IconButton(onClick = { onNavigate(Routes.newPost()) }) {
                Icon(Icons.Outlined.Edit, stringResource(R.string.community_new_post))
            }
        },
        bottom = bottomBar,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd)) {
            CommunityTab.entries.forEach { item -> Tag(stringResource(item.title), tab == item) { tab = item } }
        }
        ErrorText(error)

        when (tab) {
            CommunityTab.Posts -> {
                if (state.posts.isEmpty() && !loading) {
                    Empty(
                        stringResource(R.string.community_empty_title),
                        stringResource(R.string.community_empty_subtitle),
                        R.drawable.empty_messages_art,
                        stringResource(R.string.community_post_action),
                    ) { onNavigate(Routes.newPost()) }
                }
                state.posts.forEach { post ->
                    PostCardItem(post = post, onNavigate = onNavigate, onLike = { vm.toggleLike(post) })
                }
                Paging(state.page, state.lastPage) { vm.loadPosts(it) }
            }
            CommunityTab.Companies -> {
                state.companies.chunked(COMPANY_COLUMNS).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceMd)) {
                        row.forEach { company ->
                            CompanyTile(
                                company = company,
                                modifier = Modifier.weight(1f),
                                onOpen = { onNavigate(Routes.company(company.id)) },
                                onFollow = { vm.toggleFollow(company) },
                            )
                        }
                        repeat(COMPANY_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Paging(state.page, state.lastPage) { vm.loadCompanies(it) }
            }
        }
    }
}

@Composable
private fun CompanyTile(company: Company, modifier: Modifier, onOpen: () -> Unit, onFollow: () -> Unit) {
    val name = company.name.orEmpty()
    Panel(modifier, onClick = onOpen) {
        Avatar(name)
        Text(name, style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.community_followers, company.followersCount),
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedButton(onClick = onFollow) {
            Text(
                stringResource(if (company.following) R.string.company_following else R.string.company_follow),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
