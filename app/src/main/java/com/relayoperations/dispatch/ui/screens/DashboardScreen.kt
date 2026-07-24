package com.relayoperations.dispatch.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.relayoperations.dispatch.data.DispatchJob
import com.relayoperations.dispatch.data.Incident
import com.relayoperations.dispatch.data.OperationalTone
import com.relayoperations.dispatch.data.Technician
import com.relayoperations.dispatch.ui.components.ActiveRailRow
import com.relayoperations.dispatch.ui.components.Chevron
import com.relayoperations.dispatch.ui.components.MapPreview
import com.relayoperations.dispatch.ui.components.MetricCell
import com.relayoperations.dispatch.ui.components.FilterTabs
import com.relayoperations.dispatch.ui.components.PageTitle
import com.relayoperations.dispatch.ui.components.PanelDivider
import com.relayoperations.dispatch.ui.components.ProductHeader
import com.relayoperations.dispatch.ui.components.RelayPanel
import com.relayoperations.dispatch.ui.components.RelayProgress
import com.relayoperations.dispatch.ui.components.ScreenHorizontalPadding
import com.relayoperations.dispatch.ui.components.SectionHeader
import com.relayoperations.dispatch.ui.components.StatusPill

@Composable
fun DashboardScreen(
    jobs: List<DispatchJob>,
    technicians: List<Technician>,
    incidents: List<Incident>,
    onOpenAssignment: (String) -> Unit,
    onOpenTeam: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf("All") }
    val visibleJobs = when (filter) {
        "Delayed" -> jobs.filter { it.tone == OperationalTone.Critical || it.tone == OperationalTone.Warning }
        "Active" -> jobs.filter { it.status != "Complete" }
        else -> jobs
    }
    val delayedCount = jobs.count { it.tone == OperationalTone.Critical || it.tone == OperationalTone.Warning }
    val availableCount = technicians.count { it.status == "Available" }
    val openIncidents = incidents.count { it.status != "Resolved" }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenHorizontalPadding)
            .padding(top = 18.dp, bottom = 32.dp),
    ) {
        ProductHeader()
        Spacer(Modifier.height(26.dp))
        PageTitle(
            eyebrow = "Thursday · 10:40",
            title = "Operations",
            subtitle = "Day shift · 06:00–14:00",
            trailing = {
                StatusPill(
                    text = "Live",
                    tone = OperationalTone.Success,
                )
            },
        )
        Spacer(Modifier.height(20.dp))

        RelayPanel {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                MetricCell(
                    label = "ACTIVE JOBS",
                    value = "${jobs.size + 15}",
                    detail = "${jobs.size} in priority queue",
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .width(1.dp)
                        .height(92.dp)
                        .align(Alignment.CenterVertically)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                MetricCell(
                    label = "DELAYED",
                    value = "$delayedCount",
                    detail = if (delayedCount == 1) "1 requires action" else "$delayedCount require action",
                    tone = OperationalTone.Warning,
                    modifier = Modifier.weight(1f),
                )
            }
            PanelDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
            ) {
                MetricCell(
                    label = "TEAM AVAILABLE",
                    value = "$availableCount/${technicians.size}",
                    detail = "$availableCount ready now",
                    tone = OperationalTone.Success,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .width(1.dp)
                        .height(92.dp)
                        .align(Alignment.CenterVertically)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                MetricCell(
                    label = "INCIDENTS",
                    value = "$openIncidents",
                    detail = "${incidents.count { it.severity == "Critical" && it.status != "Resolved" }} critical",
                    tone = OperationalTone.Critical,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        RelayPanel {
            RelayProgress(
                progress = 0.68f,
                label = "Shift completion",
                detail = "68% · 24 of 35",
                modifier = Modifier.padding(16.dp),
            )
        }

        Spacer(Modifier.height(24.dp))
        SectionHeader(
            title = "Priority queue",
            actionLabel = "View team",
            onAction = onOpenTeam,
        )
        Spacer(Modifier.height(10.dp))
        FilterTabs(
            options = listOf("All", "Delayed", "Active"),
            selected = filter,
            onSelected = { filter = it },
        )
        Spacer(Modifier.height(10.dp))
        if (visibleJobs.isEmpty()) {
            RelayPanel {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("No jobs in this view", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Try another operations filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else RelayPanel {
            visibleJobs.forEachIndexed { index, job ->
                JobQueueRow(
                    job = job,
                    active = index == 0,
                    onClick = { onOpenAssignment(job.id) },
                )
                if (index != visibleJobs.lastIndex) {
                    PanelDivider(Modifier.padding(start = 16.dp))
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionHeader(title = "Live coverage")
        Spacer(Modifier.height(10.dp))
        RelayPanel {
            Column(Modifier.padding(12.dp)) {
                MapPreview()
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "North region",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Median travel time · 14 min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill("Coverage healthy", OperationalTone.Success)
                }
            }
        }
    }
}

@Composable
private fun JobQueueRow(
    job: DispatchJob,
    active: Boolean,
    onClick: () -> Unit,
) {
    ActiveRailRow(
        active = active,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 13.dp, top = 14.dp, bottom = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = job.id,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                StatusPill(
                    text = job.priority,
                    tone = job.tone,
                    showDot = false,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = job.customer,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = job.issue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Assigned · ${job.technician}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = job.schedule,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = job.site.substringAfter("·").trim(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(end = 12.dp, top = 14.dp),
            horizontalAlignment = Alignment.End,
        ) {
            StatusPill(
                text = job.status,
                tone = job.tone,
                showDot = false,
            )
            Spacer(Modifier.height(26.dp))
            Chevron()
        }
    }
}
