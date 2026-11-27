@file:OptIn(ExperimentalMaterial3Api::class)

package vku.recruitment.ui.messages.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import vku.recruitment.R
import vku.recruitment.data.models.Message
import vku.recruitment.data.models.Resume
import vku.recruitment.extension.dateTime
import vku.recruitment.extension.openFile
import vku.recruitment.ui.components.Avatar
import vku.recruitment.ui.components.ErrorText
import vku.recruitment.ui.components.Paging
import vku.recruitment.ui.components.Sheet
import vku.recruitment.ui.theme.AppDimens
import vku.recruitment.ui.theme.JobspotColors
import vku.recruitment.ui.theme.Space

/** How often new messages are fetched while the chat is open. */
private const val POLL_INTERVAL_MS = 5_000L
private const val TIME_LENGTH = 5
private const val ON_DARK_SECONDARY_ALPHA = 0.7f
private const val ATTACHMENT_ON_DARK_ALPHA = 0.15f
private const val DISABLED_CONTAINER_ALPHA = 0.4f
private const val DISABLED_CONTENT_ALPHA = 0.6f

@Composable
fun ChatScreen(
    id: Long,
    vm: ChatViewModel = koinViewModel(),
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val state by vm.uiState.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var attaching by remember { mutableStateOf(false) }
    val chooserTitle = stringResource(R.string.resume_open_chooser)

    LaunchedEffect(id, search) { vm.loadMessages(id, 1, search) }
    LaunchedEffect(id) {
        while (true) {
            delay(POLL_INTERVAL_MS)
            vm.loadMessages(id, state.page, search, quiet = true)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { ChatTopBar(id, onBack, onToggleSearch = { searching = !searching }) },
        bottomBar = {
            Composer(
                text = text,
                onTextChange = { text = it },
                onAttach = {
                    vm.loadResumes()
                    attaching = true
                },
                onSend = { vm.sendText(id, text) { text = "" } },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.Page),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_list_gap)),
        ) {
            if (searching) SearchBox(search) { search = it }
            ErrorText(error)
            Text(
                text = stringResource(R.string.chat_today),
                modifier = Modifier.fillMaxWidth().padding(vertical = AppDimens.SpaceXs),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = JobspotColors.Subtle,
            )
            Paging(state.page, state.lastPage) { vm.loadMessages(id, it, search) }
            state.messages.forEach { message ->
                MessageBubble(
                    message = message,
                    mine = message.userId == state.myUserId,
                    onOpenResume = { vm.openResume(message) { file -> context.openFile(file, chooserTitle) } },
                )
            }
        }
    }

    if (attaching) {
        ResumePicker(
            resumes = state.resumes,
            dismiss = { attaching = false },
            onPick = { resume -> vm.sendResume(id, resume.id) { attaching = false } },
        )
    }
}

@Composable
private fun ChatTopBar(id: Long, onBack: () -> Unit, onToggleSearch: () -> Unit) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
            ) {
                Avatar(name = stringResource(R.string.chat_avatar_name), size = AppDimens.AvatarSm)
                Column {
                    Text(
                        text = stringResource(R.string.chat_title, id),
                        style = MaterialTheme.typography.titleMedium,
                        color = JobspotColors.Ink,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.chat_online_dot))
                                .clip(CircleShape)
                                .background(JobspotColors.Green),
                        )
                        Text(
                            text = stringResource(R.string.chat_online),
                            modifier = Modifier.padding(start = AppDimens.SpaceXs),
                            style = MaterialTheme.typography.bodySmall,
                            color = JobspotColors.Muted,
                        )
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.action_back))
            }
        },
        actions = {
            IconButton(onClick = onToggleSearch) {
                Icon(Icons.Outlined.Search, stringResource(R.string.messages_search))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

private val transparentFieldColors
    @Composable get() = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
    )

@Composable
private fun SearchBox(value: String, onChange: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(AppDimens.IconButton),
        shape = RoundedCornerShape(dimensionResource(R.dimen.search_gap)),
        color = MaterialTheme.colorScheme.surface,
    ) {
        TextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(stringResource(R.string.chat_search_hint), color = JobspotColors.Subtle) },
            modifier = Modifier.fillMaxWidth(),
            colors = transparentFieldColors,
        )
    }
}

@Composable
private fun Composer(text: String, onTextChange: (String) -> Unit, onAttach: () -> Unit, onSend: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.background) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = AppDimens.SpaceLg, vertical = AppDimens.SpaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
        ) {
            Surface(
                modifier = Modifier.weight(1f).height(AppDimens.ControlHeight),
                shape = RoundedCornerShape(AppDimens.RadiusPill),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = AppDimens.ElevationSm,
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = dimensionResource(R.dimen.search_field_padding)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.SpaceSm),
                ) {
                    IconButton(onClick = onAttach, modifier = Modifier.size(dimensionResource(R.dimen.chat_attach_button))) {
                        Icon(Icons.Outlined.AttachFile, stringResource(R.string.chat_attach_cv), tint = JobspotColors.Muted)
                    }
                    TextField(
                        value = text,
                        onValueChange = onTextChange,
                        placeholder = {
                            Text(stringResource(R.string.chat_input_hint), style = MaterialTheme.typography.bodyMedium, color = JobspotColors.Subtle)
                        },
                        modifier = Modifier.weight(1f),
                        colors = transparentFieldColors,
                        singleLine = true,
                    )
                }
            }
            FilledIconButton(
                onClick = onSend,
                enabled = text.isNotBlank(),
                modifier = Modifier.size(AppDimens.ButtonHeight),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = JobspotColors.PrimaryDark,
                    contentColor = JobspotColors.OnPrimary,
                    disabledContainerColor = JobspotColors.PrimaryDark.copy(alpha = DISABLED_CONTAINER_ALPHA),
                    disabledContentColor = JobspotColors.OnPrimary.copy(alpha = DISABLED_CONTENT_ALPHA),
                ),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Send, stringResource(R.string.chat_send), Modifier.size(dimensionResource(R.dimen.icon_small)))
            }
        }
    }
}

@Composable
private fun MessageBubble(message: Message, mine: Boolean, onOpenResume: () -> Unit) {
    val corner = AppDimens.RadiusLg
    val tail = AppDimens.RadiusXs
    val onBubble = if (mine) JobspotColors.OnPrimary else JobspotColors.Ink
    val secondary = if (mine) JobspotColors.OnPrimary.copy(alpha = ON_DARK_SECONDARY_ALPHA) else JobspotColors.Muted

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Surface(
            shape = RoundedCornerShape(
                topStart = corner,
                topEnd = corner,
                bottomStart = if (mine) corner else tail,
                bottomEnd = if (mine) tail else corner,
            ),
            color = if (mine) JobspotColors.PrimaryDark else JobspotColors.Peach,
            modifier = Modifier.widthIn(max = dimensionResource(R.dimen.chat_bubble_max_width)),
            shadowElevation = AppDimens.ElevationSm,
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.search_list_gap)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.date_sheet_gap)),
            ) {
                message.body?.takeIf { it.isNotBlank() }?.let {
                    Text(text = it, color = onBubble, style = MaterialTheme.typography.bodyMedium)
                }
                if (message.resumeId != null) ResumeAttachment(message, mine, onBubble, secondary, onOpenResume)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text = dateTime(message.createdAt.orEmpty()).takeLast(TIME_LENGTH),
                        style = MaterialTheme.typography.bodySmall,
                        color = secondary,
                    )
                    if (mine) {
                        Text(
                            text = stringResource(R.string.chat_read_mark),
                            modifier = Modifier.padding(start = AppDimens.SpaceXs),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = JobspotColors.Green,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumeAttachment(message: Message, mine: Boolean, onBubble: Color, secondary: Color, onOpen: () -> Unit) {
    val gap = dimensionResource(R.dimen.search_gap)
    Surface(
        shape = RoundedCornerShape(gap),
        color = if (mine) JobspotColors.OnPrimary.copy(alpha = ATTACHMENT_ON_DARK_ALPHA) else JobspotColors.Surface,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
    ) {
        Row(
            modifier = Modifier.padding(gap),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            Surface(shape = RoundedCornerShape(AppDimens.RadiusSm), color = JobspotColors.Red, modifier = Modifier.size(AppDimens.AvatarSm)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.chat_pdf_badge),
                        color = JobspotColors.OnPrimary,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = message.resumeFilename?.ifBlank { null } ?: stringResource(R.string.chat_cv_fallback_name),
                    style = MaterialTheme.typography.labelLarge,
                    color = onBubble,
                    maxLines = 1,
                )
                Text(text = stringResource(R.string.chat_pdf_file), style = MaterialTheme.typography.bodySmall, color = secondary)
            }
        }
    }
}

@Composable
private fun ResumePicker(resumes: List<Resume>, dismiss: () -> Unit, onPick: (Resume) -> Unit) {
    Sheet(stringResource(R.string.chat_pick_cv), stringResource(R.string.chat_pick_cv_hint), dismiss) {
        if (resumes.isEmpty()) Text(stringResource(R.string.chat_no_cv), color = JobspotColors.Muted)
        resumes.forEach { cv ->
            Surface(
                shape = RoundedCornerShape(dimensionResource(R.dimen.search_gap)),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().clickable { onPick(cv) },
            ) {
                Row(
                    modifier = Modifier.padding(dimensionResource(R.dimen.search_list_gap)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.search_gap)),
                ) {
                    Icon(Icons.Outlined.Description, null, tint = JobspotColors.Orange)
                    Text(text = cv.filename, style = MaterialTheme.typography.titleMedium, color = JobspotColors.Ink)
                }
            }
        }
    }
}
