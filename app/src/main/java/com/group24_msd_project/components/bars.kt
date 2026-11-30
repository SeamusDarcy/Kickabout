package com.group24_msd_project.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.group24_msd_project.R

// The bar along the top of every main page. Shows the page title in the middle,
// the app name on the left (unless a page passes its own, like a back arrow) and any buttons on the right.
// A sand line along its bottom edge (the theme's primary colour), the same colour as the dialog borders
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    navigationIcon: @Composable () -> Unit = { AppNameText() },
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column {
        CenterAlignedTopAppBar(
            title = { Text(title) },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            navigationIcon = navigationIcon,
            actions = actions
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.primary)
    }
}

// Small "Kickabout" text shown on the left of the top bar
@Composable
fun AppNameText() {
    Text(
        stringResource(R.string.app_name),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 16.dp)
    )
}

// Tabs along the top of a page, like Upcoming and Past on My Bookings.
// selected is the position of the open tab, onSelect gets the position of the tapped one
@Composable
fun AppTabs(titles: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    TabRow(selectedTabIndex = selected) {
        // forEachIndexed gives the position as well as the title, like a for loop with i in java
        titles.forEachIndexed { index, title ->
            Tab(
                selected = index == selected,
                onClick = { onSelect(index) },
                text = { Text(title) },
                // normal text colour for both tabs, the default button colour is too faint on the light background
                selectedContentColor = MaterialTheme.colorScheme.onSurface,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// The bar of tabs along the bottom. Put AppNavBarItems inside it.
// A sand line along its top edge, matching the one under the top bar
@Composable
fun AppBottomBar(content: @Composable RowScope.() -> Unit) {
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.primary)
        NavigationBar(content = content)
    }
}

// One tab in the bottom bar. The label is also used as the icon's description for TalkBack
@Composable
fun RowScope.AppNavBarItem(text: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = text) },
        label = { Text(text, textAlign = TextAlign.Center) }
    )
}
