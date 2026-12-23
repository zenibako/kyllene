package dev.hermeskotlin.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import dev.hermeskotlin.designsystem.components.SidebarState
import kotlinx.coroutines.launch

/**
 * Back on a phone, where the chat list is the drawer over the chat (#560). In the chat ([chatShown]: no room, page or
 * Settings over it), Back opens the list, as the swipe right does; with gesture navigation the two swipes are easily
 * mixed up. On a list that Back opened nothing here takes Back, so the system leaves the app with its predictive
 * animation: closing it again would only send Back round in a loop. A list opened any other way (its button, a swipe)
 * lies over the chat or room the user was in, so Back closes it and shows that again. Whatever is open
 * in front (a sheet, a dialog, a menu, the sidebar's search, pages and filters, the chat's own modes) is composed
 * after this and takes Back first.
 *
 * Where the sidebar is docked beside the chat, and on a desktop (whose Back is Escape), this does nothing.
 */
@Composable
internal fun ChatListBackHandler(sidebar: SidebarState, chatShown: Boolean, desktop: Boolean = isDesktop) {
    val scope = rememberCoroutineScope()
    val drawer = !desktop && !sidebar.docked
    var openedByBack by remember { mutableStateOf(false) }
    LaunchedEffect(sidebar.isOpen) { if (!sidebar.isOpen) openedByBack = false }
    PlatformBackHandler(enabled = drawer && !sidebar.isOpen && chatShown) {
        openedByBack = true
        scope.launch { sidebar.open() }
    }
    PlatformBackHandler(enabled = drawer && sidebar.isOpen && !openedByBack) {
        scope.launch { sidebar.close() }
    }
}
