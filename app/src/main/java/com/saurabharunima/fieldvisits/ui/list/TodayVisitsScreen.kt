package com.saurabharunima.fieldvisits.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.saurabharunima.fieldvisits.data.local.Outcome
import com.saurabharunima.fieldvisits.data.local.SyncStatus
import com.saurabharunima.fieldvisits.data.local.VisitEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayVisitsScreen(
    viewModel: TodayVisitsViewModel,
    onNavigateToForm: () -> Unit
) {
    val visits by viewModel.todayVisits.collectAsState()
    var isOffline by remember { mutableStateOf(viewModel.isOffline) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today's Visits") },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Offline", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = isOffline,
                            onCheckedChange = { checked ->
                                isOffline = checked
                                viewModel.setSimulateOffline(checked)
                            },
                            modifier = Modifier.scale(0.8f)
                        )
                    }
                    IconButton(onClick = { viewModel.syncNow() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sync Now")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToForm) {
                Icon(Icons.Default.Add, contentDescription = "Log Visit")
            }
        }
    ) { paddingValues ->
        if (visits.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No visits logged today.\nTap + to add one.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(visits, key = { it.id }) { visit ->
                    VisitItemCard(visit = visit)
                }
            }
        }
    }
}

@Composable
fun VisitItemCard(visit: VisitEntity) {
    val timeFormatted = remember(visit.createdAt) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(visit.createdAt))
    }

    val outcomeText = when (visit.outcome) {
        Outcome.ORDER_PLACED -> "Order Placed"
        Outcome.NO_ORDER -> "No Order"
        Outcome.SHOP_CLOSED -> "Shop Closed"
        Outcome.FOLLOW_UP -> "Follow Up"
    }

    val (statusLabel, statusColor) = when (visit.syncStatus) {
        SyncStatus.PENDING -> "Pending" to MaterialTheme.colorScheme.secondary
        SyncStatus.SYNCING -> "Syncing..." to MaterialTheme.colorScheme.tertiary
        SyncStatus.SYNCED -> "Synced" to Color(0xFF2E7D32) // Dark Green
        SyncStatus.FAILED -> "Failed (Retrying)" to MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = visit.shopName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = timeFormatted,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Outcome: $outcomeText",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = statusLabel,
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (visit.note.isNotBlank()) {
                Text(
                    text = "Note: ${visit.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!visit.photoPath.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    AsyncImage(
                        model = File(visit.photoPath),
                        contentDescription = "Shop Front Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            if (visit.syncStatus == SyncStatus.FAILED && !visit.lastError.isNullOrBlank()) {
                Text(
                    text = "Error: ${visit.lastError}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
