package com.shirakalu.manager.ui.income

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shirakalu.manager.ShirakaluApp
import kotlinx.coroutines.launch
import com.shirakalu.manager.data.network.model.CreateIncomeRequest
import com.shirakalu.manager.ui.common.*
import java.time.LocalDate

private val PAYMENT_METHODS = listOf(
    "" to "Select payment…",
    "cash" to "Cash",
    "mpesa" to "M-Pesa",
    "bank_transfer" to "Bank Transfer",
)

private val RATE_TYPES = listOf(
    "" to "Select rate type…",
    "hourly" to "Per hour",
    "daily"  to "Per day",
    "per_km" to "Per km",
)

@Composable
fun IncomeScreen(formDataVm: FormDataViewModel, padding: PaddingValues) {
    val app = LocalContext.current.applicationContext as ShirakaluApp
    val formData by formDataVm.data.collectAsState()

    var date          by remember { mutableStateOf(LocalDate.now().toString()) }
    var assetId       by remember { mutableStateOf("") }
    var serviceType   by remember { mutableStateOf("") }
    var clientName    by remember { mutableStateOf("") }
    var amount        by remember { mutableStateOf("") }
    var rate          by remember { mutableStateOf("") }
    var rateType      by remember { mutableStateOf("") }
    var hoursOrDays   by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("") }
    var seasonId      by remember { mutableStateOf("") }
    var loading       by remember { mutableStateOf(false) }
    var message       by remember { mutableStateOf<String?>(null) }

    fun reset() {
        date = LocalDate.now().toString(); assetId = ""; serviceType = ""
        clientName = ""; amount = ""; rate = ""; rateType = ""; hoursOrDays = ""
        paymentMethod = ""; seasonId = ""
    }

    FormScaffold(title = "Log Income", padding = padding) {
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

        FieldLabel("Service Type", required = true)
        OutlinedTextField(value = serviceType, onValueChange = { serviceType = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. Tractor hire, Transport") },
            colors = formTextFieldColors())

        FieldLabel("Client Name (optional)")
        OutlinedTextField(value = clientName, onValueChange = { clientName = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Customer / client name") },
            colors = formTextFieldColors())

        FieldLabel("Amount (KES)", required = true)
        OutlinedTextField(value = amount, onValueChange = { amount = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("0.00") },
            colors = formTextFieldColors())

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                FieldLabel("Rate (optional)")
                OutlinedTextField(value = rate, onValueChange = { rate = it },
                    modifier = Modifier.fillMaxWidth(), placeholder = { Text("0.00") },
                    colors = formTextFieldColors())
            }
            Column(Modifier.weight(1f)) {
                FieldLabel("Qty (hrs/days/km)")
                OutlinedTextField(value = hoursOrDays, onValueChange = { hoursOrDays = it },
                    modifier = Modifier.fillMaxWidth(), placeholder = { Text("0") },
                    colors = formTextFieldColors())
            }
        }

        DropdownField(label = "Rate Type (optional)", value = rateType,
            options = RATE_TYPES, onSelect = { rateType = it })

        DropdownField(label = "Payment Method (optional)", value = paymentMethod,
            options = PAYMENT_METHODS, onSelect = { paymentMethod = it })

        DropdownField(label = "Season (optional)", value = seasonId,
            options = listOf("" to "No season") + formData.seasons.map { it.id to it.name },
            onSelect = { seasonId = it })

        SaveButton(loading = loading, label = "Save Income") {
            val amt = amount.toDoubleOrNull()
            if (assetId.isBlank() || serviceType.isBlank() || amt == null || amt <= 0) {
                message = "Error: Asset, service type, and amount are required."; return@SaveButton
            }
            loading = true; message = null
            kotlinx.coroutines.MainScope().launch {
                try {
                    app.api.createIncome(CreateIncomeRequest(
                        date = date, machineId = assetId, serviceType = serviceType.trim(),
                        clientName = clientName.ifBlank { null }, amount = amt,
                        rate = rate.toDoubleOrNull(), rateType = rateType.ifBlank { null },
                        hoursOrDays = hoursOrDays.toDoubleOrNull(),
                        paymentMethod = paymentMethod.ifBlank { null },
                        seasonId = seasonId.ifBlank { null },
                    ))
                    message = "Income saved successfully."; reset()
                } catch (e: Exception) { message = "Error: ${e.message}" }
                finally { loading = false }
            }
        }
    }
}
