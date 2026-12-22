@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.cinnamon.features.contacts.presentation

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.datastore.rememberContactSwipeLeft
import com.sosauce.cinnamon.core.datastore.rememberContactSwipeRight
import com.sosauce.cinnamon.core.datastore.rememberSortContactsAscending
import com.sosauce.cinnamon.core.ui.components.ContactsSelectedBar
import com.sosauce.cinnamon.core.ui.components.menus.SortingDropdownMenu
import com.sosauce.cinnamon.core.ui.components.pagingLoadStates
import com.sosauce.cinnamon.core.ui.components.searchbars.GlassFab
import com.sosauce.cinnamon.core.ui.components.searchbars.MainSearchbar
import com.sosauce.cinnamon.core.ui.glass.GlassMenuItem
import com.sosauce.cinnamon.core.ui.glass.GlassScaffold
import com.sosauce.cinnamon.core.ui.glass.GlassSortingMenu
import com.sosauce.cinnamon.core.ui.glass.MainGlassTopBar
import com.sosauce.cinnamon.core.utils.LazyListKeys
import com.sosauce.cinnamon.core.utils.PermissionUtils
import com.sosauce.cinnamon.core.utils.selfAlignHorizontally
import com.sosauce.cinnamon.features.contacts.domain.CuteContact
import com.sosauce.cinnamon.features.contacts.presentation.components.ContactSwipeBox
import com.sosauce.cinnamon.features.contacts.presentation.components.FavoriteContact
import com.sosauce.cinnamon.setup.SetupDefaultDialerScreen
import com.sosauce.cinnamon.core.ui.miuix.LoadingBox
import com.sosauce.cinnamon.core.ui.miuix.NoXFound
import com.sosauce.nekobites.components.SelectOverlayAction
import com.sosauce.nekobites.components.SelectOverlayItem
import com.sosauce.sweetselect.rememberSweetSelectState
import com.sosauce.cinnamon.core.ui.style.isMaterial
import com.sosauce.cinnamon.core.ui.style.rememberMainTopBarScrollBehavior
import com.sosauce.cinnamon.core.ui.style.styleColors

@Composable
fun SharedTransitionScope.ContactsScreen(
    state: ContactsState,
    contacts: LazyPagingItems<ContactsListItem>,
    textFieldState: TextFieldState,
    onNavigate: (Screen) -> Unit,
    onHandleContactsAction: (ContactsAction) -> Unit
) {
    var sortContactsAscending by rememberSortContactsAscending()
    val swipeRight by rememberContactSwipeRight()
    val swipeLeft by rememberContactSwipeLeft()
    val sweetSelectState = rememberSweetSelectState<CuteContact>()
    val listState = rememberLazyListState()
    val scrollBehavior = rememberMainTopBarScrollBehavior()
    val isDefaultSmsApp by PermissionUtils.observeHasDefaultApp(PermissionUtils.SMS)
    val isDefaultDialer by PermissionUtils.observeHasDefaultApp(PermissionUtils.DIALER)

    // being either one is enough to access contacts
    val isDefaultApp = isDefaultSmsApp || isDefaultDialer
    val pullToRefreshState = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }
    val refreshState by remember(contacts) { derivedStateOf { contacts.loadState.refresh } }

    LaunchedEffect(isDefaultApp) {
        onHandleContactsAction(ContactsAction.DefaultAppChanged(isDefaultApp))
    }

    LaunchedEffect(refreshState) {
        if (isRefreshing && refreshState !is LoadState.Loading) {
            isRefreshing = false
        }
    }

    // label & account filters, shown under the sort direction in the glass menu
    val labelOptions = buildList {
        if (state.labelsToCount.isNotEmpty()) {
            add(
                GlassMenuItem(
                    text = stringResource(R.string.all),
                    icon = R.drawable.label,
                    selected = state.labelFilter == null,
                    onClick = {
                        onHandleContactsAction(ContactsAction.ChangeLabelFiltering(null))
                    }
                )
            )
            state.labelsToCount.forEach { (label, count) ->
                add(
                    GlassMenuItem(
                        text = label,
                        summary = count.toString(),
                        icon = R.drawable.label,
                        selected = state.labelFilter == label,
                        onClick = {
                            onHandleContactsAction(ContactsAction.ChangeLabelFiltering(label))
                        }
                    )
                )
            }
        }
    }
    val accountOptions = labelOptions + state.accountsToCount.toList().map { (account, count) ->
        GlassMenuItem(
            text = account,
            summary = count.toString(),
            icon = R.drawable.contact,
            selected = state.accountFilter == account,
            onClick = {
                onHandleContactsAction(ContactsAction.ChangeAccountFiltering(account))
            }
        )
    }

    val material = isMaterial()
    val contactsTopBar: @Composable () -> Unit = {
        MainGlassTopBar(
            title = stringResource(R.string.contacts),
            isContentScrolled = listState.canScrollBackward,
            scrollBehavior = scrollBehavior,
            onNavigate = onNavigate,
            actions = {
                GlassSortingMenu(
                    isSortedAscending = sortContactsAscending,
                    onChangeSorting = { sortContactsAscending = it },
                    options = accountOptions
                )
            }
        )
    }

    val contactsBottomBar: @Composable () -> Unit = {
        MainSearchbar(
            textFieldState = textFieldState,
            isInSelectionMode = sweetSelectState.isInSelectionMode,
            sharedTransitionScope = this,
            sortingMenu = if (material) {
                {
                    SortingDropdownMenu(
                        isSortedAscending = sortContactsAscending,
                        onChangeSorting = { sortContactsAscending = it },
                        topContent = if (state.labelsToCount.isNotEmpty()) {
                            {
                                val labelsCount = state.labelsToCount.size + 1
                                SelectableDropdownMenuItem(
                                    selected = state.labelFilter == null,
                                    onClick = {
                                        onHandleContactsAction(ContactsAction.ChangeLabelFiltering(null))
                                    },
                                    shapes = MenuDefaults.itemShape(0, labelsCount),
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(R.drawable.label),
                                            contentDescription = null
                                        )
                                    },
                                    text = { Text(stringResource(R.string.all)) }
                                )
                                state.labelsToCount.entries.forEachIndexed { index, (label, count) ->
                                    SelectableDropdownMenuItem(
                                        selected = state.labelFilter == label,
                                        onClick = {
                                            onHandleContactsAction(ContactsAction.ChangeLabelFiltering(label))
                                        },
                                        shapes = MenuDefaults.itemShape(index + 1, labelsCount),
                                        leadingIcon = {
                                            Icon(
                                                painter = painterResource(R.drawable.label),
                                                contentDescription = null
                                            )
                                        },
                                        text = { Text(label) },
                                        trailingContent = { Text(count.toString()) }
                                    )
                                }
                            }
                        } else null
                    ) {
                        state.accountsToCount.entries.forEachIndexed { index, (account, count) ->
                            SelectableDropdownMenuItem(
                                selected = state.accountFilter == account,
                                onClick = {
                                    onHandleContactsAction(
                                        ContactsAction.ChangeAccountFiltering(account)
                                    )
                                },
                                shapes = MenuDefaults.itemShape(index, state.accountsToCount.size),
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.contact),
                                        contentDescription = null
                                    )
                                },
                                text = { Text(account) },
                                trailingContent = { Text(count.toString()) }
                            )
                        }
                    }
                }
            } else null,
            fab = GlassFab(
                icon = R.drawable.add,
                visible = isDefaultApp,
                onClick = { onNavigate(Screen.ContactEditor(null)) }
            ),
            selectedBar = {
                ContactsSelectedBar(
                    modifier = Modifier.selfAlignHorizontally(),
                    items = state.favorites + contacts.loadedContacts(),
                    multiSelectState = sweetSelectState,
                    onDeleteContacts = {
                        val ids = sweetSelectState.selectedItems.map { it.id }
                        onHandleContactsAction(ContactsAction.DeleteContacts(ids))
                        sweetSelectState.clearSelected()
                    },
                    onToggleFavorite = {
                        val selected = sweetSelectState.selectedItems.toList()
                        onHandleContactsAction(ContactsAction.ToggleFavorite(selected))
                        sweetSelectState.clearSelected()
                    }
                )
            },
            onNavigate = onNavigate
        )
    }

    val contactsContent: @Composable (PaddingValues) -> Unit = { paddingValues ->
        if (!isDefaultApp) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                SetupDefaultDialerScreen(
                    onNext = {},
                    description = R.string.contacts_desc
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
                        contacts.refresh()
                    }
                ) {
                    LazyColumn(
                        state = listState,
                        contentPadding = paddingValues,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (material) Modifier else Modifier.nestedScroll(scrollBehavior.nestedScrollConnection))
                    ) {
                        // selects the contact while in selection mode, opens it otherwise
                        val onContactClick: (CuteContact) -> Unit = { contact ->
                            if (sweetSelectState.isInSelectionMode) {
                                sweetSelectState.toggle(contact)
                            } else {
                                onNavigate(Screen.ContactDetails(contact.id))
                            }
                        }

                        contactsList(
                            favorites = state.favorites,
                            contacts = contacts,
                            emptyState = {
                                NoXFound(
                                    headlineText = R.string.no_contacts_found,
                                    bodyText = R.string.no_contacts_found_desc,
                                    icon = R.drawable.contacts
                                )
                            },
                            favoriteContactItem = { contact ->
                                val isSelected by sweetSelectState.isSelectedAsState(contact)

                                SelectOverlayItem(
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(160),
                                        placementSpec = spring<IntOffset>(stiffness = Spring.StiffnessMediumLow),
                                        fadeOutSpec = tween(160)
                                    ),
                                    enabled = !sweetSelectState.isInSelectionMode,
                                    actions = contactSelectActions(contact, onHandleContactsAction),
                                    onSelect = { sweetSelectState.toggle(contact) }
                                ) { showOverlay ->
                                    FavoriteContact(
                                        contact = contact,
                                        isSelected = isSelected,
                                        onClick = { onContactClick(contact) },
                                        onLongClick = {
                                            if (sweetSelectState.isInSelectionMode) {
                                                sweetSelectState.toggle(contact)
                                            } else {
                                                showOverlay()
                                            }
                                        },
                                        showNumber = false
                                    )
                                }
                            }
                        ) { contact ->
                            val isSelected by sweetSelectState.isSelectedAsState(contact)

                            SelectOverlayItem(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(160),
                                    placementSpec = spring<IntOffset>(stiffness = Spring.StiffnessMediumLow),
                                    fadeOutSpec = tween(160)
                                ),
                                enabled = !sweetSelectState.isInSelectionMode,
                                actions = contactSelectActions(contact, onHandleContactsAction),
                                onSelect = { sweetSelectState.toggle(contact) }
                            ) { showOverlay ->
                                ContactSwipeBox(
                                    contact = contact,
                                    swipeRight = swipeRight,
                                    swipeLeft = swipeLeft,
                                    enabled = !sweetSelectState.isInSelectionMode,
                                    onHandleContactsAction = onHandleContactsAction,
                                    onNavigate = onNavigate
                                ) {
                                    ContactListItem(
                                        contact = contact,
                                        isSelected = isSelected,
                                        onClick = { onContactClick(contact) },
                                        onLongClick = {
                                            if (sweetSelectState.isInSelectionMode) {
                                                sweetSelectState.toggle(contact)
                                            } else {
                                                showOverlay()
                                            }
                                        },
                                        showNumber = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (material) {
        GlassScaffold(
            sharedTransitionScope = this,
            bottomBar = contactsBottomBar,
            content = contactsContent
        )
    } else {
        GlassScaffold(
            sharedTransitionScope = this,
            topBar = contactsTopBar,
            bottomBar = contactsBottomBar,
            content = contactsContent
        )
    }
}

@Composable
private fun contactSelectActions(
    contact: CuteContact,
    onHandleContactsAction: (ContactsAction) -> Unit
): List<SelectOverlayAction> = listOf(
    SelectOverlayAction(
        label = stringResource(if (contact.isFavorite) R.string.remove_favorite else R.string.add_favorite),
        icon = R.drawable.favorite,
        onClick = { onHandleContactsAction(ContactsAction.ToggleFavorite(listOf(contact))) }
    ),
    SelectOverlayAction(
        label = stringResource(R.string.delete),
        icon = R.drawable.delete,
        isDestructive = true,
        onClick = { onHandleContactsAction(ContactsAction.DeleteContacts(listOf(contact.id))) }
    )
)

fun LazyListScope.contactsList(
    favorites: List<CuteContact>,
    contacts: LazyPagingItems<ContactsListItem>,
    emptyState: @Composable LazyItemScope.() -> Unit,
    favoriteContactItem: @Composable LazyItemScope.(CuteContact) -> Unit,
    contactItem: @Composable LazyItemScope.(CuteContact) -> Unit,
) {
    if (favorites.isNotEmpty()) {
        item(LazyListKeys.FAVORITE_CONTACTS) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                items(
                    items = favorites,
                    key = { it.id },
                    contentType = { "favorite" }
                ) { contact -> favoriteContactItem(contact) }
            }
        }
    }

    items(
        count = contacts.itemCount,
        key = contacts.itemKey { it.key },
        contentType = contacts.itemContentType { it::class }
    ) { index ->
        when (val item = contacts[index]) {
            is ContactsListItem.Header -> {
                Text(
                    text = item.letter,
                    style = MaterialTheme.typography.bodyLargeEmphasized.copy(
                        color = styleColors().primary
                    ),
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            is ContactsListItem.Contact -> contactItem(item.contact)
            null -> Unit
        }
    }

    if (favorites.isEmpty() && contacts.itemCount == 0 && contacts.loadState.refresh is LoadState.NotLoading) {
        item(LazyListKeys.EMPTY_STATE) {
            Box {
                emptyState()
            }
        }
    }

    pagingLoadStates(contacts)
}

/**
 * Contacts loaded so far in the paged list
 */
fun LazyPagingItems<ContactsListItem>.loadedContacts(): List<CuteContact> =
    itemSnapshotList.items.mapNotNull { (it as? ContactsListItem.Contact)?.contact }
