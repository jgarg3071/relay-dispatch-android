package com.relayoperations.dispatch.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.relayoperations.dispatch.data.DispatchLoadState
import com.relayoperations.dispatch.data.DispatchStore
import com.relayoperations.dispatch.ui.components.PrimaryAction
import com.relayoperations.dispatch.ui.screens.AssignmentDetailScreen
import com.relayoperations.dispatch.ui.screens.DashboardScreen
import com.relayoperations.dispatch.ui.screens.IncidentManagementScreen
import com.relayoperations.dispatch.ui.screens.ShiftSummaryScreen
import com.relayoperations.dispatch.ui.screens.TeamStatusScreen

private enum class BaseDestination(
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    Operations("Operations", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    Team("Team", Icons.Filled.Groups, Icons.Outlined.Groups),
    Incidents("Incidents", Icons.Filled.WarningAmber, Icons.Outlined.WarningAmber),
    Shift("Shift", Icons.Filled.Assessment, Icons.Outlined.Assessment),
}

private sealed interface AppDestination {
    data class Base(val destination: BaseDestination) : AppDestination
    data class Assignment(val jobId: String) : AppDestination
}

@Composable
fun RelayDispatchApp() {
    val context = LocalContext.current
    val store = remember { DispatchStore(context.applicationContext) }
    val forcedState = remember {
        (context as? Activity)?.intent?.getStringExtra("sampleState")
    }

    LaunchedEffect(Unit) { store.activate(forcedState) }

    when (store.loadState) {
        DispatchLoadState.Loading -> DispatchStateScreen(
            icon = { Icon(Icons.Outlined.Sync, contentDescription = null) },
            title = "Preparing operations",
            message = "Restoring saved assignments and incidents on this device.",
        )
        DispatchLoadState.Failure -> DispatchStateScreen(
            icon = { Icon(Icons.Outlined.CloudOff, contentDescription = null) },
            title = "Operations unavailable",
            message = "Saved dispatch changes are safe on this device.",
            actionTitle = "Try again",
            onAction = store::retry,
        )
        DispatchLoadState.Empty -> DispatchStateScreen(
            icon = { Icon(Icons.Outlined.Inbox, contentDescription = null) },
            title = "No active operations",
            message = "There are no assignments in this view.",
            actionTitle = "Restore sample operations",
            onAction = store::resetSampleData,
        )
        DispatchLoadState.Ready -> DispatchScaffold(store)
    }
}

@Composable
private fun DispatchScaffold(store: DispatchStore) {
    var baseDestination by remember { mutableStateOf(BaseDestination.Operations) }
    var appDestination: AppDestination by remember {
        mutableStateOf(AppDestination.Base(BaseDestination.Operations))
    }

    fun navigateToBase(destination: BaseDestination) {
        baseDestination = destination
        appDestination = AppDestination.Base(destination)
    }

    fun openAssignment(jobId: String) {
        appDestination = AppDestination.Assignment(jobId)
    }

    BackHandler(enabled = appDestination is AppDestination.Assignment) {
        appDestination = AppDestination.Base(baseDestination)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (appDestination !is AppDestination.Assignment) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    modifier = Modifier.border(
                        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    ),
                ) {
                    BaseDestination.entries.forEach { destination ->
                        val selected = baseDestination == destination
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToBase(destination) },
                            icon = {
                                Icon(
                                    if (selected) destination.selectedIcon else destination.unselectedIcon,
                                    contentDescription = destination.label,
                                )
                            },
                            label = { Text(destination.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = appDestination,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            transitionSpec = { ContentTransform(fadeIn(), fadeOut()) },
            label = "Relay screen transition",
        ) { destination ->
            when (destination) {
                is AppDestination.Base -> when (destination.destination) {
                    BaseDestination.Operations -> DashboardScreen(
                        jobs = store.jobs,
                        technicians = store.technicians,
                        incidents = store.incidents,
                        onOpenAssignment = ::openAssignment,
                        onOpenTeam = { navigateToBase(BaseDestination.Team) },
                    )
                    BaseDestination.Team -> TeamStatusScreen(
                        technicians = store.technicians,
                        onOpenAssignment = ::openAssignment,
                    )
                    BaseDestination.Incidents -> IncidentManagementScreen(
                        incidents = store.incidents,
                        owners = store.technicians.map { it.name },
                        onOpenAssignment = ::openAssignment,
                        onCreateIncident = store::createIncident,
                        onUpdateIncident = store::updateIncident,
                        onResolveIncident = store::resolveIncident,
                        onReopenIncident = store::reopenIncident,
                    )
                    BaseDestination.Shift -> ShiftSummaryScreen(
                        technicians = store.technicians,
                        incidents = store.incidents,
                        handoffNotes = store.handoffNotes,
                        published = store.handoffPublished,
                        onHandoffChanged = store::updateHandoff,
                        onOpenIncidents = { navigateToBase(BaseDestination.Incidents) },
                        onReset = store::resetSampleData,
                    )
                }
                is AppDestination.Assignment -> AssignmentDetailScreen(
                    job = store.job(destination.jobId),
                    technicians = store.technicians,
                    notes = store.assignmentNotes,
                    onReassign = { technicianId -> store.reassign(destination.jobId, technicianId) },
                    onSaveNotes = store::saveAssignmentNotes,
                    onBack = { appDestination = AppDestination.Base(baseDestination) },
                )
            }
        }
    }
}

@Composable
private fun DispatchStateScreen(
    icon: @Composable () -> Unit,
    title: String,
    message: String,
    actionTitle: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(7.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionTitle != null) {
            Spacer(Modifier.height(20.dp))
            PrimaryAction(text = actionTitle, onClick = onAction)
        }
    }
}
