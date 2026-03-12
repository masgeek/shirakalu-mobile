package com.shirakalu.manager.ui.produce

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shirakalu.manager.ShirakaluApp
import com.shirakalu.manager.data.network.model.CreateProduceSaleRequest
import com.shirakalu.manager.data.repository.SaveResult
import com.shirakalu.manager.ui.common.*
import java.time.LocalDate

@Composable
fun ProduceScreen(formDataVm: FormDataViewModel, padding: PaddingValues) {
    val app = LocalContext.current.applicationContext as ShirakaluApp
    val scope = rememberCoroutineScope()
    val formData by formDataVm.data.collectAsState()

    var date            by remember { mutableStateOf(LocalDate.now().toString()) }
    var produceCategory by remember { mutableStateOf("") }
    var produceName     by remember { mutableStateOf("") }
    var quantity        by remember { mutableStateOf("") }
    var unit            by remember { mutableStateOf("") }
    var unitPrice       by remember { mutableStateOf("") }
    var buyerName       by remember { mutableStateOf("") }
    var paymentMethod   by remember { mutableStateOf("") }
    var seasonId        by remember { mutableStateOf("") }
    var notes           by remember { mutableStateOf("") }
    var loading         by remember { mutableStateOf(false) }
    var message         by remember { mutableStateOf<String?>(null) }

    val total = quantity.toDoubleOrNull()?.let { q -> unitPrice.toDoubleOrNull()?.let { p -> q * p } }

    // Dropdown option lists from the database
    val categoryOptions = formData.produceCategories
    val paymentOptions  = listOf("" to "Select payment…") + formData.paymentMethods

    fun reset() {
        date = LocalDate.now().toString(); produceCategory = ""; produceName = ""
        quantity = ""; unit = ""; unitPrice = ""; buyerName = ""
        paymentMethod = ""; seasonId = ""; notes = ""
    }

    FormScaffold(title = "Log Produce Sale", padding = padding) {
        if (formData.loading) { CircularProgressIndicator(); return@FormScaffold }

        message?.let {
            Text(it, color = if (it.startsWith("Error")) MaterialTheme.colorScheme.error
                             else MaterialTheme.colorScheme.primary)
        }

        FieldLabel("Date", required = true)
        OutlinedTextField(value = date, onValueChange = { date = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("YYYY-MM-DD") },
            colors = formTextFieldColors())

        DropdownField(label = "Category", value = produceCategory, required = true,
            options = categoryOptions, onSelect = { produceCategory = it })

        FieldLabel("Produce Name", required = true)
        OutlinedTextField(value = produceName, onValueChange = { produceName = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g. Maize, Milk, Tomatoes") },
            colors = formTextFieldColors())

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                FieldLabel("Quantity", required = true)
                OutlinedTextField(value = quantity, onValueChange = { quantity = it },
                    modifier = Modifier.fillMaxWidth(), placeholder = { Text("0") },
                    colors = formTextFieldColors())
            }
            Column(Modifier.weight(1f)) {
                FieldLabel("Unit", required = true)
                OutlinedTextField(value = unit, onValueChange = { unit = it },
                    modifier = Modifier.fillMaxWidth(), placeholder = { Text("kg / bags / litres") },
                    colors = formTextFieldColors())
            }
        }

        FieldLabel("Unit Price (KES)", required = true)
        OutlinedTextField(value = unitPrice, onValueChange = { unitPrice = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("0.00") },
            colors = formTextFieldColors())

        if (total != null) {
            Surface(
                color    = MaterialTheme.colorScheme.primaryContainer,
                shape    = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier              = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Total", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "KES %,.2f".format(total),
                        fontSize   = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        FieldLabel("Buyer Name (optional)")
        OutlinedTextField(value = buyerName, onValueChange = { buyerName = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Customer / buyer") },
            colors = formTextFieldColors())

        DropdownField(label = "Payment Method (optional)", value = paymentMethod,
            options = paymentOptions, onSelect = { paymentMethod = it })

        DropdownField(label = "Season (optional)", value = seasonId,
            options = listOf("" to "No season") + formData.seasons.map { it.id to it.name },
            onSelect = { seasonId = it })

        FieldLabel("Notes (optional)")
        OutlinedTextField(value = notes, onValueChange = { notes = it },
            modifier = Modifier.fillMaxWidth(), minLines = 2,
            placeholder = { Text("Any additional notes") },
            colors = formTextFieldColors())

        SaveButton(loading = loading, label = "Save Sale") {
            val qty   = quantity.toDoubleOrNull()
            val price = unitPrice.toDoubleOrNull()
            if (produceCategory.isBlank() || produceName.isBlank() || qty == null || qty <= 0
                || unit.isBlank() || price == null || price < 0) {
                message = "Error: Category, name, quantity, unit, and price are required."
                return@SaveButton
            }
            loading = true; message = null
            scope.launchApi(onError = { message = "Error: $it"; loading = false }) {
                val result = app.operationRepo.createProduceSale(
                    CreateProduceSaleRequest(
                        date            = date,
                        produceCategory = produceCategory,
                        produceName     = produceName.trim(),
                        quantity        = qty,
                        unit            = unit.trim(),
                        unitPrice       = price,
                        buyerName       = buyerName.ifBlank { null },
                        paymentMethod   = paymentMethod.ifBlank { null },
                        seasonId        = seasonId.ifBlank { null },
                        notes           = notes.ifBlank { null },
                    )
                )
                message = if (result == SaveResult.Queued)
                    "Saved offline — will sync when connected."
                else
                    "Produce sale saved successfully."
                reset()
                loading = false
            }
        }
    }
}
