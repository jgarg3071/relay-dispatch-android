package com.relayoperations.dispatch.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

enum class DispatchLoadState {
    Loading,
    Ready,
    Empty,
    Failure,
}

class DispatchStore(context: Context) {
    private val preferences = context.getSharedPreferences("relay_dispatch_phase2", Context.MODE_PRIVATE)
    private val snapshotKey = "operational_snapshot_v1"

    val jobs = mutableStateListOf<DispatchJob>()
    val technicians = mutableStateListOf<Technician>()
    val incidents = mutableStateListOf<Incident>()

    var loadState by mutableStateOf(DispatchLoadState.Loading)
        private set
    var assignmentNotes by mutableStateOf("")
        private set
    var handoffNotes by mutableStateOf("")
        private set
    var handoffPublished by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    init {
        restoreOrSeed()
    }

    suspend fun activate(forcedState: String? = null) {
        delay(420)
        loadState = when (forcedState) {
            "failure" -> DispatchLoadState.Failure
            "empty" -> DispatchLoadState.Empty
            else -> DispatchLoadState.Ready
        }
    }

    fun retry() {
        loadState = DispatchLoadState.Ready
        message = "Operations restored from this device"
    }

    fun job(id: String): DispatchJob = jobs.firstOrNull { it.id == id } ?: jobs.first()

    fun availableTechnicians(): List<Technician> = technicians.filter { it.status == "Available" }

    fun reassign(jobId: String, technicianId: String) {
        val jobIndex = jobs.indexOfFirst { it.id == jobId }
        val newIndex = technicians.indexOfFirst { it.id == technicianId }
        if (jobIndex < 0 || newIndex < 0) return

        val job = jobs[jobIndex]
        val previousIndex = technicians.indexOfFirst { it.name == job.technician }
        val newTechnician = technicians[newIndex]

        if (previousIndex >= 0) {
            val previous = technicians[previousIndex]
            technicians[previousIndex] = previous.copy(
                assignmentId = null,
                assignmentLabel = "Ready for assignment",
                status = "Available",
                tone = OperationalTone.Success,
            )
        }

        jobs[jobIndex] = job.copy(
            technician = newTechnician.name,
            status = "Reassigned · ready",
            tone = OperationalTone.Info,
        )
        technicians[newIndex] = newTechnician.copy(
            assignmentId = job.id,
            assignmentLabel = job.customer,
            status = "Assigned",
            tone = OperationalTone.Info,
        )
        message = "${job.id} reassigned to ${newTechnician.name}"
        persist()
    }

    fun saveAssignmentNotes(notes: String) {
        assignmentNotes = notes
        message = "Assignment notes saved locally"
        persist()
    }

    fun createIncident() {
        val nextNumber = (incidents.mapNotNull { it.id.substringAfter("INC-").toIntOrNull() }.maxOrNull() ?: 127) + 1
        incidents.add(
            0,
            Incident(
                id = "INC-$nextNumber",
                severity = "Medium",
                affectedJob = "RS-2839",
                customer = "Meridian Health",
                summary = "Generator inspection access window is at risk.",
                owner = "Aisha Khan",
                status = "New",
                started = "Created now",
                tone = OperationalTone.Warning,
            ),
        )
        message = "INC-$nextNumber created"
        persist()
    }

    fun updateIncident(
        id: String,
        owner: String? = null,
        severity: String? = null,
        status: String? = null,
    ) {
        val index = incidents.indexOfFirst { it.id == id }
        if (index < 0) return
        val current = incidents[index]
        val nextSeverity = severity ?: current.severity
        val nextStatus = status ?: current.status
        incidents[index] = current.copy(
            owner = owner ?: current.owner,
            severity = nextSeverity,
            status = nextStatus,
            tone = toneFor(nextSeverity, nextStatus),
        )
        message = "$id updated"
        persist()
    }

    fun resolveIncident(id: String) {
        updateIncident(id = id, status = "Resolved")
        message = "$id resolved · shift summary updated"
    }

    fun reopenIncident(id: String) {
        updateIncident(id = id, status = "Investigating")
        message = "$id reopened"
    }

    fun updateHandoff(notes: String, published: Boolean) {
        handoffNotes = notes
        handoffPublished = published
        message = if (published) "Next-shift handoff published locally" else "Handoff draft saved"
        persist()
    }

    fun resetSampleData() {
        preferences.edit().remove(snapshotKey).apply()
        applySample()
        loadState = DispatchLoadState.Ready
        message = "Sample operations restored"
        persist()
    }

    private fun toneFor(severity: String, status: String): OperationalTone {
        if (status == "Resolved") return OperationalTone.Success
        return when (severity) {
            "Critical" -> OperationalTone.Critical
            "Medium" -> OperationalTone.Warning
            else -> OperationalTone.Info
        }
    }

    private fun restoreOrSeed() {
        val raw = preferences.getString(snapshotKey, null)
        if (raw == null) {
            applySample()
            return
        }
        runCatching {
            val root = JSONObject(raw)
            jobs.clear()
            technicians.clear()
            incidents.clear()
            root.getJSONArray("jobs").forEachObject { jobs += it.toJob() }
            root.getJSONArray("technicians").forEachObject { technicians += it.toTechnician() }
            root.getJSONArray("incidents").forEachObject { incidents += it.toIncident() }
            assignmentNotes = root.optString("assignmentNotes", Sample.assignmentNotes)
            handoffNotes = root.optString("handoffNotes", Sample.handoffNotes)
            handoffPublished = root.optBoolean("handoffPublished", false)
        }.onFailure {
            applySample()
        }
    }

    private fun applySample() {
        jobs.clear()
        jobs.addAll(DispatchData.jobs)
        technicians.clear()
        technicians.addAll(DispatchData.technicians)
        incidents.clear()
        incidents.addAll(DispatchData.incidents)
        assignmentNotes = Sample.assignmentNotes
        handoffNotes = Sample.handoffNotes
        handoffPublished = false
    }

    private fun persist() {
        val root = JSONObject()
            .put("jobs", JSONArray().apply { jobs.forEach { put(it.toJson()) } })
            .put("technicians", JSONArray().apply { technicians.forEach { put(it.toJson()) } })
            .put("incidents", JSONArray().apply { incidents.forEach { put(it.toJson()) } })
            .put("assignmentNotes", assignmentNotes)
            .put("handoffNotes", handoffNotes)
            .put("handoffPublished", handoffPublished)
        preferences.edit().putString(snapshotKey, root.toString()).apply()
    }
}

private object Sample {
    const val assignmentNotes =
        "Confirm compressor isolation before opening the service panel. Site contact is waiting at cold room 3."
    const val handoffNotes =
        "Cold room incident remains the priority. Lena owns the customer update; Aisha is held available for support."
}

private inline fun JSONArray.forEachObject(block: (JSONObject) -> Unit) {
    for (index in 0 until length()) block(getJSONObject(index))
}

private fun DispatchJob.toJson() = JSONObject()
    .put("id", id).put("customer", customer).put("site", site).put("issue", issue)
    .put("technician", technician).put("schedule", schedule).put("status", status)
    .put("priority", priority).put("tone", tone.name)

private fun JSONObject.toJob() = DispatchJob(
    id = getString("id"),
    customer = getString("customer"),
    site = getString("site"),
    issue = getString("issue"),
    technician = getString("technician"),
    schedule = getString("schedule"),
    status = getString("status"),
    priority = getString("priority"),
    tone = OperationalTone.valueOf(getString("tone")),
)

private fun Technician.toJson() = JSONObject()
    .put("id", id).put("initials", initials).put("name", name).put("specialty", specialty)
    .put("assignmentId", assignmentId ?: JSONObject.NULL).put("assignmentLabel", assignmentLabel)
    .put("status", status).put("tone", tone.name).put("district", district).put("distance", distance)
    .put("jobsCompleted", jobsCompleted).put("onTimeRate", onTimeRate)

private fun JSONObject.toTechnician() = Technician(
    id = getString("id"),
    initials = getString("initials"),
    name = getString("name"),
    specialty = getString("specialty"),
    assignmentId = if (isNull("assignmentId")) null else getString("assignmentId"),
    assignmentLabel = getString("assignmentLabel"),
    status = getString("status"),
    tone = OperationalTone.valueOf(getString("tone")),
    district = getString("district"),
    distance = getString("distance"),
    jobsCompleted = getInt("jobsCompleted"),
    onTimeRate = getInt("onTimeRate"),
)

private fun Incident.toJson() = JSONObject()
    .put("id", id).put("severity", severity).put("affectedJob", affectedJob).put("customer", customer)
    .put("summary", summary).put("owner", owner).put("status", status).put("started", started)
    .put("tone", tone.name)

private fun JSONObject.toIncident() = Incident(
    id = getString("id"),
    severity = getString("severity"),
    affectedJob = getString("affectedJob"),
    customer = getString("customer"),
    summary = getString("summary"),
    owner = getString("owner"),
    status = getString("status"),
    started = getString("started"),
    tone = OperationalTone.valueOf(getString("tone")),
)
