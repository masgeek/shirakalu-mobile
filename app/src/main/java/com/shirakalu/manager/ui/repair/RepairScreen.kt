package com.shirakalu.manager.ui.repair

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.shirakalu.manager.ShirakaluApp
import com.shirakalu.manager.data.network.model.CreateRepairRequest
import com.shirakalu.manager.data.repository.SaveResult
import com.shirakalu.manager.ui.common.*
import java.time.LocalDate

@Composable
fun RepairScreen(formDataVm: FormDataViewModel, padding: PaddingValues) {
    val app = LocalContext.current.applicationContext as ShirakaluApp
    val scope = rememberCoroutineScope()
    val formData by formDataVm.data.collectAsState()

    var date             by remember { mutableStateOf(LocalDate.now().toString()) }
    var assetId          by remember { mutableStateOf("") }
    var faultDescription by remember { mutableStateOf("") }
    var workDone         by remember { mutableStateOf("") }
    var mechanicName     by remember { mutableStateOf("") }
    var labourCost       by remember { mutableStateOf("") }
    // Default to first status in the list; falls back to "pending" until DB loads
    var status           by remember { mutableStateOf("pending") }
    var loading          by remember { mutableStateOf(false) }
    var message          by remember { mutableStateOf<String?>(null) }

    // Keep status in sync with the first available option when DB loads
    val statusOptions = formData.repairStatuses
    LaunchedEffect(statusOptions) {
        if (statusOptions.isNotEmpty() && statusOptions.none { it.first == status }) {
            status = statusOptions.first().first
        }
    }

    fun reset() {
        date = LocalDate.now().toString(); assetId = ""; faultDescription = ""
        workDone = ""; mechanicName = ""; labourCost = ""
        status = statusOptions.firstOrNull()?.first ?: "pending"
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
            options = statusOptions, onSelect = { status = it })

        SaveButton(loading = loading, label = "Save Repair") {
            if (assetId.isBlank() || faultDescription.isBlank()) {
                message = "Error: Asset and fault description are required."; return@SaveButton
            }
            loading = true; message = null
            scope.launchApi(onError = { message = "Error: $it"; loading = false }) {
                val result = app.operationRepo.createRepair(
                    CreateRepairRequest(
                        date             = date,
                        machineId        = assetId,
                        faultDescription = faultDescription.trim(),
                        workDone         = workDone.ifBlank { null },
                        mechanicName     = mechanicName.ifBlank { null },
                        labourCost       = labourCost.toDoubleOrNull(),
                        status           = status,
                    )
                )
                message = if (result == SaveResult.Queued)
                    "Saved offline — will sync when connected."
                else
                    "Repair logged successfully."
                reset()
                loading = false
            }
        }
    }
}
