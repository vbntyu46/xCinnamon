@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.features.phone.presentation.logs

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.core.ui.style.styleColors
import com.sosauce.cinnamon.core.ui.style.styleError
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.datastore.rememberCallLogSwipeLeft
import com.sosauce.cinnamon.core.datastore.rememberCallLogSwipeRight
import com.sosauce.cinnamon.core.datastore.rememberConfirmBeforeCall
import com.sosauce.cinnamon.core.datastore.rememberSortLogsAscending
import com.sosauce.cinnamon.core.ui.components.NoResult
import com.sosauce.cinnamon.core.ui.components.SelectedBarAction
import com.sosauce.cinnamon.core.ui.components.SelectedBarActions
import com.sosauce.cinnamon.core.ui.components.SelectedBarSurface
import com.sosauce.cinnamon.core.ui.components.dialogs.ConfirmCallDialog
import com.sosauce.cinnamon.core.ui.components.dialogs.PendingCall
import com.sosauce.cinnamon.core.ui.components.menus.SortingDropdownMenu
import com.sosauce.cinnamon.core.ui.components.pagingLoadStates
import com.sosauce.cinnamon.core.ui.components.searchbars.MainSearchbar
import com.sosauce.cinnamon.core.ui.glass.GlassMenuItem
import com.sosauce.cinnamon.core.ui.glass.GlassPillButton
import com.sosauce.cinnamon.core.ui.glass.GlassScaffold
import com.sosauce.cinnamon.core.ui.glass.GlassSortingMenu
import com.sosauce.cinnamon.core.ui.glass.MainGlassTopBar
import com.sosauce.cinnamon.core.ui.miuix.LoadingBox
import com.sosauce.cinnamon.core.ui.miuix.NoXFound
import com.sosauce.cinnamon.core.utils.LazyListKeys
import com.sosauce.cinnamon.core.utils.PermissionUtils
import com.sosauce.cinnamon.core.utils.selfAlignHorizontally
import com.sosauce.cinnamon.features.phone.domain.CallPresentation
import com.sosauce.cinnamon.features.phone.domain.CallTrigger
import com.sosauce.cinnamon.features.phone.domain.CuteCallLog
import com.sosauce.cinnamon.setup.SetupDefaultDialerScreen
import com.sosauce.sweetselect.rememberSweetSelectState
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.rememberMainTopBarScrollBehavior

private val callLogFilters = listOf(
    CallLogsFilter.ALL to R.string.all,
    CallLogsFilter.CONTACTS to R.string.contacts,
    CallLogsFilter.INCOMING to R.string.incoming,
    CallLogsFilter.OUTGOING to R.string.outgoing,
    CallLogsFilter.MISSED to R.string.missed
)

@Composable
fun SharedTransitionScope.CallLogsScreen(
    state: CallLogsState,
    callLogs: LazyPagingItems<CallLogsListItem>,
    textFieldState: TextFieldState,
    onNavigate: (Screen) -> Unit,
    onHandleCallLogsActions: (CallLogsAction) -> Unit
) {
    val sweetSelectState = rememberSweetSelectState<CuteCallLog>()
    var sortLogsAscending by rememberSortLogsAscending()
    var confirmBeforeCall by rememberConfirmBeforeCall()
    var pendingCall by remember { mutableStateOf<PendingCall?>(null) }
    val listState = rememberLazyListState()
    val swipeRight by rememberCallLogSwipeRight()
    val swipeLeft by rememberCallLogSwipeLeft()

    // every call started from here goes through the confirmation, unless it was turned off
    val placeCall: (CuteCallLog, CallTrigger) -> Unit = { log, trigger ->
        if (confirmBeforeCall) {
            pendingCall = PendingCall(log.number, log.displayName)
        } else {
            onHandleCallLogsActions(CallLogsAction.CallNumber(log.number, trigger))
        }
    }

    // ids waiting for the user's confirmation before they're removed from the call log
    var pendingDeletion by remember { mutableStateOf<List<Long>?>(null) }

    pendingDeletion?.let { ids ->
        DeleteCallLogsDialog(
            count = ids.size,
            onDismissRequest = { pendingDeletion = null },
            onDelete = {
                pendingDeletion = null
                onHandleCallLogsActions(CallLogsAction.DeleteLogs(ids))
                sweetSelectState.clearSelected()
            }
        )
    }

    pendingCall?.let { call ->
        ConfirmCallDialog(
            call = call,
            onDismissRequest = { pendingCall = null },
            onConfirm = {
                pendingCall = null
                onHandleCallLogsActions(CallLogsAction.CallNumber(call.number, CallTrigger.EXPLICIT))
            }
        )
    }
    val scrollBehavior = rememberMainTopBarScrollBehavior()
    val isDefaultDialer by PermissionUtils.observeHasDefaultApp(PermissionUtils.DIALER)
    val pullToRefreshState = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }
    val refreshState by remember(callLogs) { derivedStateOf { callLogs.loadState.refresh } }

    LaunchedEffect(isDefaultDialer) {
        onHandleCallLogsActions(CallLogsAction.DefaultDialerChanged(isDefaultDialer))
    }

    LaunchedEffect(refreshState) {
        if (isRefreshing && refreshState !is LoadState.Loading) {
            isRefreshing = false
        }
    }

    val filterOptions = callLogFilters.map { (filter, text) ->
        GlassMenuItem(
            text = stringResource(text),
            selected = filter == state.filter,
            onClick = { onHandleCallLogsActions(CallLogsAction.ChangeFilter(filter)) }
        )
    }

    val material = isMaterial()
    val callLogsTopBar: @Composable () -> Unit = {
        MainGlassTopBar(
            title = stringResource(R.string.calls),
            isContentScrolled = listState.canScrollBackward,
            scrollBehavior = scrollBehavior,
            onNavigate = onNavigate,
            actions = {
                GlassSortingMenu(
                    isSortedAscending = sortLogsAscending,
                    onChangeSorting = { sortLogsAscending = it },
                    options = filterOptions
                )
            }
        )
    }

    val callLogsBottomBar: @Composable () -> Unit = {
        MainSearchbar(
            textFieldState = textFieldState,
            isInSelectionMode = sweetSelectState.isInSelectionMode,
            sharedTransitionScope = this,
            sortingMenu = if (material) {
                {
                    SortingDropdownMenu(
                        isSortedAscending = sortLogsAscending,
                        onChangeSorting = { sortLogsAscending = it }
                    ) {
                        callLogFilters.forEach { (filter, text) ->
                            SelectableDropdownMenuItem(
                                selected = filter == state.filter,
                                onClick = {
                                    onHandleCallLogsActions(
                                        CallLogsAction.ChangeFilter(filter)
                                    )
                                },
                                shapes = MenuDefaults.itemShapes(),
                                text = {
                                    Text(text = stringResource(text))
                                }
                            )
                        }
                    }
                }
            } else null,
            // dialing has its own tab, see Screen.Dialer
            fab = null,
            selectedBar = {
                // loaded logs only
                val items = callLogs.itemSnapshotList.items.mapNotNull {
                    (it as? CallLogsListItem.Log)?.log
                }
                SelectedBarSurface(
                    modifier = Modifier.selfAlignHorizontally(),
                    items = items,
                    multiSelectState = sweetSelectState
                ) {
                    SelectedBarActions(
                        actions = listOf(
                            SelectedBarAction(
                                icon = R.drawable.delete_filled,
                                tint = styleError(),
                                onClick = {
                                    val logs = sweetSelectState.selectedItems.map { it.id }
                                    // the selection is kept until the deletion is confirmed
                                    if (logs.isNotEmpty()) pendingDeletion = logs
                                }
                            )
                        )
                    )
                }
            },
            onNavigate = onNavigate
        )
    }

    val callLogsContent: @Composable (PaddingValues) -> Unit = { paddingValues ->
        if (!isDefaultDialer) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                SetupDefaultDialerScreen(
                    onNext = { }
                )
            }
        } else {
            LoadingBox(
                isLoading = state.isLoading
            ) {
                PullToRefreshBox(
                    modifier = Modifier.fillMaxSize(),
                    isRefreshing = isRefreshing,
                    state = pullToRefreshState,
                    indicator = {
                        PullToRefreshDefaults.LoadingIndicator(
                            state = pullToRefreshState,
                            isRefreshing = isRefreshing,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    },
                    onRefresh = {
                        isRefreshing = true
                        callLogs.refresh()
                    }
                ) {
                    LazyColumn(
                        state = listState,
                        contentPadding = paddingValues,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (material) Modifier else Modifier.nestedScroll(scrollBehavior.nestedScrollConnection))
                    ) {
                        item(LazyListKeys.VOICEMAIL) {
                            GlassPillButton(
                                text = stringResource(R.string.voicemail),
                                icon = R.drawable.voicemail,
                                onClick = { onNavigate(Screen.Voicemail) },
                                modifier = Modifier
                                    .animateItem()
                                    .selfAlignHorizontally()
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        if (callLogs.itemCount == 0 && callLogs.loadState.refresh is LoadState.NotLoading && !state.isLoading) {
                            item(LazyListKeys.EMPTY_STATE) {
                                if (state.isSearching) {
                                    NoResult()
                                } else {
                                    NoXFound(
                                        headlineText = R.string.no_calls_found,
                                        bodyText = R.string.no_calls_found_desc,
                                        icon = R.drawable.call_log
                                    )
                                }
                            }
                    } else {
                        items(
                            count = callLogs.itemCount,
                            key = callLogs.itemKey { it.key },
                            contentType = callLogs.itemContentType { it::class }
                        ) { index ->
                            when (val item = callLogs[index]) {
                                is CallLogsListItem.Header -> {
                                    Text(
                                        text = item.date,
                                        style = MaterialTheme.typography.bodyLargeEmphasized.copy(
                                            color = styleColors().primary
                                        ),
                                        modifier = Modifier
                                            .animateItem()
                                            .padding(horizontal = 20.dp, vertical = 10.dp)
                                    )
                                }

                                is CallLogsListItem.Log -> {
                                    val callLog = item.log
                                    val isSelected by sweetSelectState.isSelectedAsState(callLog)
                                    CallLogItem(
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = tween(160),
                                            placementSpec = spring<IntOffset>(stiffness = Spring.StiffnessMediumLow),
                                            fadeOutSpec = tween(160)
                                        ),
                                        callLog = callLog,
                                        isSelected = isSelected,
                                        isInSelectionMode = sweetSelectState.isInSelectionMode,
                                        numberOfAppearance = item.count,
                                        onCallLogsAction = onHandleCallLogsActions,
                                        onNavigate = onNavigate,
                                        onDeleteCallLog = {
                                            pendingDeletion = listOf(callLog.id)
                                        },
                                        onClick = {
                                            if (sweetSelectState.isInSelectionMode) {
                                                sweetSelectState.toggle(callLog)
                                            } else {
                                                if (callLog.presentation == CallPresentation.ALLOWED) {
                                                    placeCall(callLog, CallTrigger.IMPLICIT)
                                                }
                                            }
                                        },
                                        onPlaceCall = { placeCall(callLog, CallTrigger.EXPLICIT) },
                                        onLongClick = { sweetSelectState.toggle(callLog) },
                                        swipeRight = swipeRight,
                                        swipeLeft = swipeLeft
                                    )
                                }

                                null -> Unit // placeholders are disabled
                            }
                        }
                    }

                    pagingLoadStates(callLogs)
                }
            }
        }
    }
    }

    if (material) {
        GlassScaffold(
            sharedTransitionScope = this,
            bottomBar = callLogsBottomBar,
            content = callLogsContent
        )
    } else {
        GlassScaffold(
            sharedTransitionScope = this,
            topBar = callLogsTopBar,
            bottomBar = callLogsBottomBar,
            content = callLogsContent
        )
    }
}
