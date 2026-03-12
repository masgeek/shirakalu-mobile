package com.shirakalu.manager.ui.repair

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.shirakalu.manager.ShirakaluApp
import kotlinx.coroutines.launch
import com.shirakalu.manager.data.network.model.CreateRepairRequest
import com.shirakalu.manager.ui.common.*
import java.time.LocalDate

private val STATUSES = listOf(
    "pending"     to "Pending",
    "in_progress" to "In Progress",
    "completed"   to "Completed",
)

@Composable
fun RepairScreen(formDataVm: FormDataViewModel, padding: PaddingValues) {
    val app = LocalContext.current.applicationContext as ShirakaluApp
    val formData by formDataVm.data.collectAsState()

    var date             by remember { mutableStateOf(LocalDate.now().toString()) }
    var assetId          by remember { mutableStateOf("") }
    var faultDescription by remember { mutableStateOf("") }
    var workDone         by remember { mutableStateOf("") }
    var mechanicName     by remember { mutableStateOf("") }
    var labourCost       by remember { mutableStateOf("") }
    var status           by remember { mutableStateOf("pending") }
    var loading          by remember { mutableStateOf(false) }
    var message          by remember { mutableStateOf<String?>(null) }

    fun reset() {
        date = LocalDate.now().toString(); assetId = ""; faultDescription = ""
        workDone = ""; mechanicName = ""; labourCost = ""; status = "pending"
    }

    FormScaffold(title = "Log Repair", padding = padding) {
        if (formData.loading) { CircularProgressIndicator(); return@FormScaffold }

        message?.let {
            Text(it, color = if (it.startsWith("Error")) MaterialTheme.colorScheme.error
                             else MaterialTheme.colorScheme.primary)
        }

        FieldLabel("Date", required = true)
        OutlinedTextField(value = date, onValueChange = { date = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("YYYY-MM-DD") },
            colors = formTextFieldColors())

        DropdownField(label = "Asset", value = assetId, required = true,
            options = formData.assets.map { it.id to it.name }, onSelect = { assetId = it })

        FieldLabel("Fault Description", required = true)
        OutlinedTextField(value = faultDescription, onValueChange = { faultDescription = it },
            modifier = Modifier.fillMaxWidth(), minLines = 2,
            placeholder = { Text("Describe the fault or issue") },
            colors = formTextFieldColors())

        FieldLabel("Work Done (optional)")
        OutlinedTextField(value = workDone, onValueChange = { workDone = it },
            modifier = Modifier.fillMaxWidth(), minLines = 2,
            placeholder = { Text("Describe the work carried out") },
            colors = formTextFieldColors())

        FieldLabel("Mechanic Name (optional)")
        OutlinedTextField(value = mechanicName, onValueChange = { mechanicName = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Mechanic / technician name") },
            colors = formTextFieldColors())

        FieldLabel("Labour Cost (KES, optional)")
        OutlinedTextField(value = labourCost, onValueChange = { labourCost = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("0.00") },
            colors = formTextFieldColors())

        DropdownField(label = "Status", value = status, required = true,
            options = STATUSES, onSelect = { status = it })

        SaveButton(loading = loading, label = "Save Repair") {
            if (assetId.isBlank() || faultDescription.isBlank()) {
                message = "Error: Asset and fault description are required."; return@SaveButton
            }
            loading = true; message = null
            kotlinx.coroutines.MainScope().launch {
                try {
                    app.api.createRepair(CreateRepairRequest(
                        date = date, machineId = assetId,
                        faultDescription = faultDescription.trim(),
                        workDone = workDone.ifBlank { null },
                        mechanicName = mechanicName.ifBlank { null },
                        labourCost = labourCost.toDoubleOrNull(),
                        status = status,
                    ))
                    message = "Repair logged successfully."; reset()
                } catch (e: Exception) { message = "Error: ${e.message}" }
                finally { loading = false }
            }
        }
    }
}
