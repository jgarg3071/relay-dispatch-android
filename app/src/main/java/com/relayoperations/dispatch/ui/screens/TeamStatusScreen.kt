package com.relayoperations.dispatch.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NearMe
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.relayoperations.dispatch.data.Technician
import com.relayoperations.dispatch.ui.components.ActiveRailRow
import com.relayoperations.dispatch.ui.components.Chevron
import com.relayoperations.dispatch.ui.components.FilterTabs
import com.relayoperations.dispatch.ui.components.InitialAvatar
import com.relayoperations.dispatch.ui.components.MapPreview
import com.relayoperations.dispatch.ui.components.PageTitle
import com.relayoperations.dispatch.ui.components.PanelDivider
import com.relayoperations.dispatch.ui.components.ProductHeader
import com.relayoperations.dispatch.ui.components.RelayPanel
import com.relayoperations.dispatch.ui.components.ScreenHorizontalPadding
import com.relayoperations.dispatch.ui.components.SectionHeader
import com.relayoperations.dispatch.ui.components.StatusPill

@Composable
fun TeamStatusScreen(
    technicians: List<Technician>,
    onOpenAssignment: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf("All") }
    val visibleTechnicians = when (filter) {
        "Available" -> technicians.filter { it.status == "Available" }
        "On job" -> technicians.filter { it.assignmentId != null }
        else -> technicians
    }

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
            eyebrow = "Live workforce",
            title = "Team status",
            subtitle = "${technicians.count { it.assignmentId != null }} active · ${technicians.count { it.status == "Available" }} available · ${technicians.count { it.assignmentId == null && it.status != "Available" }} off route",
        )
        Spacer(Modifier.height(18.dp))
        FilterTabs(
            options = listOf("All", "On job", "Available"),
            selected = filter,
            onSelected = { filter = it },
        )

        Spacer(Modifier.height(20.dp))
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
                            text = "Coverage balanced",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Nearest available technician · 2.6 km",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill(
                        text = "Live",
                        tone = com.relayoperations.dispatch.data.OperationalTone.Success,
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionHeader(title = "Technicians · ${visibleTechnicians.size} shown")
        Spacer(Modifier.height(10.dp))
        if (visibleTechnicians.isEmpty()) {
            RelayPanel {
                Column(Modifier.fillMaxWidth().padding(24.dp)) {
                    Text("No technicians in this view", style = MaterialTheme.typography.titleMedium)
                    Text("Choose another availability filter.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else RelayPanel {
            visibleTechnicians.forEachIndexed { index, technician ->
                TechnicianRow(
                    technician = technician,
                    active = technician.assignmentId != null,
                    onClick = technician.assignmentId?.let { assignmentId ->
                        { onOpenAssignment(assignmentId) }
                    },
                )
                if (index != visibleTechnicians.lastIndex) {
                    PanelDivider(Modifier.padding(start = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun TechnicianRow(
    technician: Technician,
    active: Boolean,
    onClick: (() -> Unit)?,
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    ActiveRailRow(
        active = active,
        modifier = clickModifier,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = 13.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            InitialAvatar(
                initials = technician.initials,
                emphasized = active,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = technician.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusPill(
                        text = technician.status,
                        tone = technician.tone,
                        showDot = false,
                    )
                }
                Text(
                    text = technician.specialty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (technician.assignmentId != null) {
                        "${technician.assignmentId} · ${technician.assignmentLabel}"
                    } else {
                        technician.assignmentLabel
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (technician.assignmentId != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.NearMe,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "${technician.district} · ${technician.distance}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (onClick != null) {
            Chevron(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(end = 10.dp),
            )
        } else {
            Spacer(Modifier.width(12.dp))
        }
    }
}
