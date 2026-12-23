@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.features.messaging.presentation.conversation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import com.sosauce.cinnamon.core.ui.style.StyledUnreadBadge
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import com.sosauce.cinnamon.core.ui.miuix.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.components.DefaultGroupChatIcon
import com.sosauce.cinnamon.core.ui.components.dialogs.BlockUnblockDialog
import com.sosauce.cinnamon.core.ui.components.items.CuteListItem
import com.sosauce.cinnamon.core.utils.unblock
import com.sosauce.cinnamon.features.messaging.domain.CuteConversation
import com.sosauce.cinnamon.core.ui.style.StyledSelectedIcon
import com.sosauce.cinnamon.core.ui.style.styleColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun Conversation(
    modifier: Modifier = Modifier,
    conversation: CuteConversation,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    isSelected: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showUnblockDialog by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = 1f
    )



    if (showUnblockDialog) {

        // Can only block individual chats, not group chats
        val blockedParticipant = conversation.participants.firstOrNull() ?: return

        BlockUnblockDialog(
            displayName = blockedParticipant.displayName,
            isBlocked = true,
            onDismissRequest = { showUnblockDialog = false },
            onConfirm = {
                scope.launch(Dispatchers.IO) {
                    context.unblock(blockedParticipant.rawNumber)
                }
                showUnblockDialog = false
            }
        )
    }

    CuteListItem(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        leadingContent = {
            StyledSelectedIcon(
                isSelected = isSelected
            ) {
                if (conversation.isGroupChat) {
                    DefaultGroupChatIcon()
                } else {
                    ConversationIcon(conversation)
                }
            }
        },
        trailingContent = {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(end = 5.dp)
            ) {

                if (conversation.isAnyBlocked && !conversation.isGroupChat) {
                    IconButton(
                        onClick = { showUnblockDialog = true },
                        shapes = IconButtonDefaults.shapes()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.block),
                            contentDescription = stringResource(R.string.unblock),
                        )
                    }
                } else {
                    Text(
                        text = conversation.date,
                        style = MaterialTheme.typography.bodySmallEmphasized.copy(
                            color = if (conversation.read) styleColors().onSurfaceVariant else styleColors().onBackground
                        )
                    )
                    if (!conversation.read) {
                        StyledUnreadBadge(
                            text = if (conversation.unreadCount > 99) {
                                stringResource(R.string.unread_count_overflow)
                            } else {
                                conversation.unreadCount.toString()
                            }
                        )
                    }
                }


            }
        }
    ) {
        Text(
            text = conversation.name,
            style = MaterialTheme.typography.titleMediumEmphasized,
            maxLines = 1,
            modifier = Modifier.basicMarquee()
        )

        val matchingMessages = if (conversation.matchingMessagesCount > 0) {
            pluralStringResource(
                R.plurals.matching_messages,
                conversation.matchingMessagesCount,
                conversation.matchingMessagesCount
            )
        } else null

        val text = when {
            // searching through messages, show how many matched instead of the snippet
            matchingMessages != null -> AnnotatedString(matchingMessages)

            conversation.isAnyBlocked && !conversation.isGroupChat -> {
                buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontStyle = FontStyle.Italic
                        )
                    ) {
                        append(stringResource(R.string.you_blocked_this_no))
                    }
                }
            }

            conversation.draft.isNotEmpty() -> {
                buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = styleColors().primary,
                            fontStyle = FontStyle.Italic
                        )
                    ) { append(stringResource(R.string.draft_prefix)) }
                    append(" ")
                    append(conversation.draft)
                }
            }

            else -> AnnotatedString(conversation.snippet)
        }


        AnimatedContent(text) {
            Text(
                text = it,
                maxLines = if (conversation.read) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMediumEmphasized.copy(
                    color = if (conversation.read) styleColors().onSurfaceVariant else styleColors().onBackground,
                )
            )
        }
    }

}



