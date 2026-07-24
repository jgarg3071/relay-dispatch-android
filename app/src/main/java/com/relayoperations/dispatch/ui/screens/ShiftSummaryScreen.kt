package com.relayoperations.dispatch.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.relayoperations.dispatch.data.DispatchData
import com.relayoperations.dispatch.data.Incident
import com.relayoperations.dispatch.data.OperationalTone
import com.relayoperations.dispatch.data.ShiftMetric
import com.relayoperations.dispatch.data.Technician
import com.relayoperations.dispatch.ui.components.InitialAvatar
import com.relayoperations.dispatch.ui.components.PageTitle
import com.relayoperations.dispatch.ui.components.PanelDivider
import com.relayoperations.dispatch.ui.components.PrimaryAction
import com.relayoperations.dispatch.ui.components.ProductHeader
import com.relayoperations.dispatch.ui.components.RelayPanel
import com.relayoperations.dispatch.ui.components.RelayProgress
import com.relayoperations.dispatch.ui.components.ScreenHorizontalPadding
import com.relayoperations.dispatch.ui.components.SectionHeader
import com.relayoperations.dispatch.ui.components.StatusPill
import com.relayoperations.dispatch.ui.components.tonePalette

@Composable
fun ShiftSummaryScreen(
    technicians: List<Technician>,
    incidents: List<Incident>,
    handoffNotes: String,
    published: Boolean,
    onHandoffChanged: (String, Boolean) -> Unit,
    onOpenIncidents: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val checks = remember { mutableStateListOf(true, true, true) }
    var confirmsReset by remember { mutableStateOf(false) }
    val unresolved = incidents.filter { it.status != "Resolved" }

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
            eyebrow = "Day shift · 06:00–14:00",
            title = "Shift summary",
            subtitle = "${unresolved.size} unresolved · Prepared for Morgan Lee",
            trailing = {
                StatusPill(
                    text = if (published) "Published" else "Draft",
                    tone = if (published) {
                        OperationalTone.Success
                    } else {
                        OperationalTone.Info
                    },
                )
            },
        )

        Spacer(Modifier.height(20.dp))
        RelayPanel {
            Column(Modifier.padding(16.dp)) {
                RelayProgress(
                    progress = 0.86f,
                    label = "Planned work complete",
                    detail = "24 of 28 jobs",
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        text = "86% complete",
                        tone = OperationalTone.Success,
                        showDot = false,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "4 jobs continue into next shift",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Performance")
        Spacer(Modifier.height(10.dp))
        RelayPanel {
            DispatchData.shiftMetrics.chunked(2).forEachIndexed { rowIndex, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    row.forEachIndexed { columnIndex, metric ->
                        ShiftMetricCell(
                            metric = metric,
                            emphasized = rowIndex == 0 && columnIndex == 0,
                            modifier = Modifier.weight(1f),
                        )
                        if (columnIndex == 0) {
                            Box(
                                Modifier
                                    .width(1.dp)
                                    .height(92.dp)
                                    .align(Alignment.CenterVertically)
                                    .background(MaterialTheme.colorScheme.outlineVariant),
                            )
                        }
                    }
                }
                if (rowIndex == 0) {
                    PanelDivider()
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(
            title = "Unresolved incidents",
            actionLabel = "Open queue",
            onAction = onOpenIncidents,
        )
        Spacer(Modifier.height(10.dp))
        RelayPanel {
            if (unresolved.isEmpty()) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CheckCircle, null, tint = tonePalette(OperationalTone.Success).foreground)
                    Spacer(Modifier.width(10.dp))
                    Text("All incidents resolved for this shift", style = MaterialTheme.typography.titleMedium)
                }
            } else Column(Modifier.padding(16.dp)) {
                unresolved.take(3).forEachIndexed { index, incident ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = tonePalette(incident.tone).foreground,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(incident.id, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                StatusPill(incident.status, incident.tone, showDot = false)
                            }
                            Spacer(Modifier.height(5.dp))
                            Text("${incident.customer} · ${incident.summary}", style = MaterialTheme.typography.titleMedium)
                            Text("Owner ${incident.owner}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (index != unresolved.take(3).lastIndex) {
                        Spacer(Modifier.height(14.dp))
                        PanelDivider()
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Team performance")
        Spacer(Modifier.height(10.dp))
        RelayPanel {
            technicians.take(4).forEachIndexed { index, technician ->
                PerformanceRow(technician)
                if (index != technicians.take(4).lastIndex) {
                    PanelDivider(Modifier.padding(start = 16.dp))
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Next-shift handoff")
        Spacer(Modifier.height(10.dp))
        RelayPanel {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "14:00–22:00 · Lead Morgan Lee",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Confirm the operating picture before publishing.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                val labels = listOf(
                    "Open incidents have named owners",
                    "Continuing jobs have updated ETAs",
                    "Next-shift lead has been notified",
                )
                labels.forEachIndexed { index, label ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                checks[index] = !checks[index]
                                onHandoffChanged(handoffNotes, false)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = checks[index],
                            onCheckedChange = {
                                checks[index] = it
                                onHandoffChanged(handoffNotes, false)
                            },
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = handoffNotes,
                    onValueChange = {
                        onHandoffChanged(it, false)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    label = { Text("Handoff notes") },
                    shape = RoundedCornerShape(10.dp),
                )
                Spacer(Modifier.height(14.dp))
                PrimaryAction(
                    text = if (published) "Handoff published" else "Publish handoff",
                    onClick = { onHandoffChanged(handoffNotes, true) },
                    enabled = checks.all { it },
                    modifier = Modifier.fillMaxWidth(),
                )
                AnimatedVisibility(published) {
                    Row(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = tonePalette(OperationalTone.Success).foreground,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Published locally · sync queued for 13:40",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        TextButton(
            onClick = { confirmsReset = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Reset sample operations", color = MaterialTheme.colorScheme.error)
        }
    }

    if (confirmsReset) {
        AlertDialog(
            onDismissRequest = { confirmsReset = false },
            title = { Text("Reset local operations?") },
            text = { Text("Assignments, incidents and handoff notes will return to their original sample state.") },
            confirmButton = {
                TextButton(onClick = {
                    onReset()
                    confirmsReset = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmsReset = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ShiftMetricCell(
    metric: ShiftMetric,
    emphasized: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(16.dp)) {
        Text(
            text = metric.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = metric.value,
            style = MaterialTheme.typography.headlineMedium,
            color = if (emphasized) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = metric.detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PerformanceRow(technician: Technician) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InitialAvatar(technician.initials, size = 40.dp)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = technician.name,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${technician.jobsCompleted} jobs completed",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            Icons.AutoMirrored.Outlined.TrendingUp,
            contentDescription = null,
            tint = tonePalette(OperationalTone.Success).foreground,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${technician.onTimeRate}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
            )
            Text(
                text = "on time",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
