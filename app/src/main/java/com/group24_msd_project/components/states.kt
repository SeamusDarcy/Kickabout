package com.group24_msd_project.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Draws a spinner in the middle while items is null (still loading),
// or emptyText if it loaded with nothing in it. Draws nothing once there are items to show.
// Use inside a Box, drawn on top of whatever list or map shows the items
@Composable
fun BoxScope.LoadingOrEmpty(items: List<*>?, emptyText: String) {
    when {
        items == null -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        items.isEmpty() -> Text(
            text = emptyText,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.align(Alignment.Center).padding(16.dp)
        )
    }
}
