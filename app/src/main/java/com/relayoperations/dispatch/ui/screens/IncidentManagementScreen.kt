package com.relayoperations.dispatch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.relayoperations.dispatch.data.Incident
import com.relayoperations.dispatch.data.OperationalTone
import com.relayoperations.dispatch.ui.components.ActiveRailRow
import com.relayoperations.dispatch.ui.components.FilterTabs
import com.relayoperations.dispatch.ui.components.PageTitle
import com.relayoperations.dispatch.ui.components.PanelDivider
import com.relayoperations.dispatch.ui.components.ProductHeader
import com.relayoperations.dispatch.ui.components.RelayPanel
import com.relayoperations.dispatch.ui.components.ScreenHorizontalPadding
import com.relayoperations.dispatch.ui.components.SectionHeader
import com.relayoperations.dispatch.ui.components.StatusPill
import com.relayoperations.dispatch.ui.components.tonePalette

@Composable
fun IncidentManagementScreen(
    incidents: List<Incident>,
    owners: List<String>,
    onOpenAssignment: (String) -> Unit,
    onCreateIncident: () -> Unit,
    onUpdateIncident: (String, String?, String?, String?) -> Unit,
    onResolveIncident: (String) -> Unit,
    onReopenIncident: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf("Open") }
    var selectedId by remember(incidents.size) { mutableStateOf(incidents.firstOrNull()?.id) }
    val visibleIncidents = when (filter) {
        "Urgent" -> incidents.filter {
            it.status != "Resolved" && (it.severity == "Critical" || it.severity == "Medium")
        }
        "Resolved" -> incidents.filter { it.status == "Resolved" }
        else -> incidents.filter { it.status != "Resolved" }
    }
    val openCount = incidents.count { it.status != "Resolved" }
    val criticalCount = incidents.count { it.status != "Resolved" && it.severity == "Critical" }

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
            eyebrow = "Operational risk",
            title = "Incidents",
            subtitle = "$openCount require action · ${incidents.count { it.status == "Resolved" }} resolved",
            trailing = {
                StatusPill("$criticalCount critical", if (criticalCount > 0) OperationalTone.Critical else OperationalTone.Success)
            },
        )

        Spacer(Modifier.height(18.dp))
        RelayPanel {
            Row(Modifier.fillMaxWidth()) {
                IncidentSummaryCell("$criticalCount", "Critical", OperationalTone.Critical, Modifier.weight(1f))
                IncidentSummaryCell("${incidents.count { it.status != "Resolved" && it.severity == "Medium" }}", "Medium", OperationalTone.Warning, Modifier.weight(1f))
                IncidentSummaryCell("${incidents.count { it.status == "Resolved" }}", "Resolved", OperationalTone.Success, Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(16.dp))
        FilterTabs(
            options = listOf("Open", "Urgent", "Resolved"),
            selected = filter,
            onSelected = { filter = it },
        )

        Spacer(Modifier.height(24.dp))
        SectionHeader(
            title = "Incident queue",
            actionLabel = "Create incident",
            onAction = {
                onCreateIncident()
                filter = "Open"
            },
        )
        Spacer(Modifier.height(10.dp))

        if (visibleIncidents.isEmpty()) {
            RelayPanel {
                Column(
                    Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = tonePalette(OperationalTone.Success).foreground,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Nothing in this queue", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Incident updates will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            visibleIncidents.forEachIndexed { index, incident ->
                IncidentCard(
                    incident = incident,
                    expanded = selectedId == incident.id,
                    owners = owners,
                    onSelect = { selectedId = incident.id },
                    onUpdate = { owner, severity, status ->
                        onUpdateIncident(incident.id, owner, severity, status)
                    },
                    onResolve = {
                        if (incident.status == "Resolved") onReopenIncident(incident.id)
                        else onResolveIncident(incident.id)
                    },
                    onOpenAssignment = { onOpenAssignment(incident.affectedJob) },
                )
                if (index != visibleIncidents.lastIndex) Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun IncidentSummaryCell(
    value: String,
    label: String,
    tone: OperationalTone,
    modifier: Modifier = Modifier,
) {
    val palette = tonePalette(tone)
    Row(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(9.dp).background(palette.foreground, RoundedCornerShape(3.dp)))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(value, style = MaterialTheme.typography.titleMedium)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun IncidentCard(
    incident: Incident,
    expanded: Boolean,
    owners: List<String>,
    onSelect: () -> Unit,
    onUpdate: (String?, String?, String?) -> Unit,
    onResolve: () -> Unit,
    onOpenAssignment: () -> Unit,
) {
    RelayPanel {
        ActiveRailRow(
            active = expanded && incident.status != "Resolved",
            modifier = Modifier.clickable(onClick = onSelect),
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(start = 13.dp, end = 16.dp, top = 15.dp, bottom = 15.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(incident.id, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    StatusPill(
                        text = if (incident.status == "Resolved") "Resolved" else incident.severity,
                        tone = incident.tone,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(incident.summary, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${incident.affectedJob} · ${incident.customer}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenAssignment)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.PersonOutline, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(5.dp))
                        Text(incident.owner, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(5.dp))
                        Text(incident.started, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (expanded) {
            PanelDivider()
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("Owner", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(incident.owner, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        val current = owners.indexOf(incident.owner).coerceAtLeast(0)
                        onUpdate(owners[(current + 1) % owners.size], null, null)
                    }) { Text("Change owner") }
                }

                Spacer(Modifier.height(10.dp))
                Text("Severity", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                FilterTabs(
                    options = listOf("Low", "Medium", "Critical"),
                    selected = incident.severity,
                    onSelected = { onUpdate(null, it, null) },
                )

                if (incident.status != "Resolved") {
                    Spacer(Modifier.height(14.dp))
                    Text("Resolution status", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    FilterTabs(
                        options = listOf("New", "Investigating", "Monitoring"),
                        selected = incident.status,
                        onSelected = { onUpdate(null, null, it) },
                    )
                } else {
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CheckCircle, null, tint = tonePalette(OperationalTone.Success).foreground)
                        Spacer(Modifier.width(8.dp))
                        Text("Incident closed and shift log updated", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            PanelDivider()
            TextButton(
                onClick = onResolve,
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (incident.status == "Resolved") "Reopen incident" else "Resolve incident")
            }
        }
    }
}
