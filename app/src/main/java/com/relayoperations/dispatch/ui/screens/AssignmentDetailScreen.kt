package com.relayoperations.dispatch.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.relayoperations.dispatch.data.DispatchJob
import com.relayoperations.dispatch.data.OperationalTone
import com.relayoperations.dispatch.data.Technician
import com.relayoperations.dispatch.ui.components.Chevron
import com.relayoperations.dispatch.ui.components.InitialAvatar
import com.relayoperations.dispatch.ui.components.KeyValueRow
import com.relayoperations.dispatch.ui.components.PanelDivider
import com.relayoperations.dispatch.ui.components.PrimaryAction
import com.relayoperations.dispatch.ui.components.RelayPanel
import com.relayoperations.dispatch.ui.components.RelayTimelineNode
import com.relayoperations.dispatch.ui.components.ScreenHorizontalPadding
import com.relayoperations.dispatch.ui.components.SectionHeader
import com.relayoperations.dispatch.ui.components.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentDetailScreen(
    job: DispatchJob,
    technicians: List<Technician>,
    notes: String,
    onReassign: (String) -> Unit,
    onSaveNotes: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showReassignSheet by remember { mutableStateOf(false) }
    var editedNotes by remember(notes) { mutableStateOf(notes) }
    var saved by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenHorizontalPadding)
            .padding(top = 12.dp, bottom = 32.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(10.dp),
                    ),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "ASSIGNMENT DETAIL",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = job.id,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            StatusPill(
                text = job.status,
                tone = job.tone,
                showDot = false,
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = job.customer,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = job.site,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(20.dp))
        RelayPanel {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Compressor C-04",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Cold room 3 · Asset HC-CR3-C04",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill(job.priority, job.tone)
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = job.issue,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Schedule & status")
        Spacer(Modifier.height(10.dp))
        RelayPanel {
            Column(Modifier.padding(16.dp)) {
                KeyValueRow("Service window", job.schedule)
                Spacer(Modifier.height(12.dp))
                KeyValueRow("Arrival", "09:22 · On time")
                Spacer(Modifier.height(12.dp))
                KeyValueRow(
                    "Job status",
                    job.status,
                    valueColor = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(12.dp))
                KeyValueRow("Site contact", "Nadia Wells · Facilities")
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Progress")
        Spacer(Modifier.height(10.dp))
        RelayPanel {
            Column(Modifier.padding(16.dp)) {
                RelayTimelineNode(
                    title = "Dispatched",
                    detail = "08:54 · Assigned by Alex",
                    complete = true,
                    isLast = false,
                )
                RelayTimelineNode(
                    title = "Arrived on site",
                    detail = "09:22 · Access confirmed",
                    complete = true,
                    isLast = false,
                )
                RelayTimelineNode(
                    title = "Diagnostics in progress",
                    detail = "Pressure test underway",
                    complete = true,
                    isLast = false,
                )
                RelayTimelineNode(
                    title = "Service completion",
                    detail = "Awaiting technician",
                    complete = false,
                    isLast = true,
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Assigned technician")
        Spacer(Modifier.height(10.dp))
        RelayPanel {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val technician = technicians.firstOrNull { it.name == job.technician }
                InitialAvatar(
                    initials = technician?.initials ?: job.technician.take(2).uppercase(),
                    emphasized = true,
                    size = 46.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = job.technician,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = technician?.specialty ?: "Field technician",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(technician?.status ?: "Assigned", technician?.tone ?: OperationalTone.Info)
            }
            PanelDivider()
            TextButton(
                onClick = { showReassignSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    Icons.Outlined.PersonOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Reassign technician")
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = "Dispatch notes")
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = editedNotes,
            onValueChange = {
                editedNotes = it
                saved = false
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            label = { Text("Instructions for technician") },
            leadingIcon = {
                Icon(Icons.Outlined.EditNote, contentDescription = null)
            },
            shape = RoundedCornerShape(10.dp),
        )
        Spacer(Modifier.height(12.dp))
        PrimaryAction(
            text = if (saved) "Notes saved" else "Save assignment notes",
            onClick = {
                onSaveNotes(editedNotes)
                saved = true
            },
            modifier = Modifier.fillMaxWidth(),
        )
        AnimatedVisibility(saved) {
            Row(
                modifier = Modifier.padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Updated locally · ready to sync",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showReassignSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReassignSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = ScreenHorizontalPadding)
                    .padding(bottom = 24.dp),
            ) {
                Text(
                    text = "Reassign technician",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Available within the service area",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(18.dp))
                technicians
                    .filter { it.status == "Available" }
                    .forEachIndexed { index, technician ->
                        ReassignmentOption(
                            technician = technician,
                            onClick = {
                                onReassign(technician.id)
                                showReassignSheet = false
                            },
                        )
                        if (index == 0) {
                            PanelDivider()
                        }
                    }
            }
        }
    }
}

@Composable
private fun ReassignmentOption(
    technician: Technician,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InitialAvatar(technician.initials, size = 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                technician.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "${technician.specialty} · ${technician.distance}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StatusPill("Available", OperationalTone.Success, showDot = false)
        Spacer(Modifier.width(4.dp))
        Chevron()
    }
}
