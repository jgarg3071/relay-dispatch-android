package com.relayoperations.dispatch.data

enum class OperationalTone {
    Neutral,
    Info,
    Success,
    Warning,
    Critical,
}

data class Technician(
    val id: String,
    val initials: String,
    val name: String,
    val specialty: String,
    val assignmentId: String?,
    val assignmentLabel: String,
    val status: String,
    val tone: OperationalTone,
    val district: String,
    val distance: String,
    val jobsCompleted: Int,
    val onTimeRate: Int,
)

data class DispatchJob(
    val id: String,
    val customer: String,
    val site: String,
    val issue: String,
    val technician: String,
    val schedule: String,
    val status: String,
    val priority: String,
    val tone: OperationalTone,
)

data class Incident(
    val id: String,
    val severity: String,
    val affectedJob: String,
    val customer: String,
    val summary: String,
    val owner: String,
    val status: String,
    val started: String,
    val tone: OperationalTone,
)

data class ShiftMetric(
    val label: String,
    val value: String,
    val detail: String,
)
