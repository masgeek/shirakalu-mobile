package com.shirakalu.manager.ui.expense

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shirakalu.manager.ShirakaluApp
import com.shirakalu.manager.data.network.model.CreateExpenseRequest
import com.shirakalu.manager.data.repository.SaveResult
import com.shirakalu.manager.ui.common.*
import java.time.LocalDate

@Composable
fun ExpenseScreen(formDataVm: FormDataViewModel, padding: PaddingValues) {
    val app = LocalContext.current.applicationContext as ShirakaluApp
    val scope = rememberCoroutineScope()
    val formData by formDataVm.data.collectAsState()

    var date        by remember { mutableStateOf(LocalDate.now().toString()) }
    var amount      by remember { mutableStateOf("") }
    var categoryId  by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var assetId     by remember { mutableStateOf("") }
    var seasonId    by remember { mutableStateOf("") }
    var loading     by remember { mutableStateOf(false) }
    var message     by remember { mutableStateOf<String?>(null) }

    fun reset() {
        date = LocalDate.now().toString(); amount = ""; categoryId = ""
        description = ""; assetId = ""; seasonId = ""
    }

    FormScaffold(title = "Log Expense", padding = padding) {
        if (formData.loading) {
            CircularProgressIndicator(modifier = Modifier.padding(8.dp))
            return@FormScaffold
        }

        message?.let {
            Text(it, color = if (it.startsWith("Error")) MaterialTheme.colorScheme.error
                             else MaterialTheme.colorScheme.primary)
        }

        FieldLabel("Date", required = true)
        OutlinedTextField(value = date, onValueChange = { date = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("YYYY-MM-DD") },
            colors = formTextFieldColors())

        DropdownField(
            label = "Category", value = categoryId, required = true,
            options = formData.categories.map { it.id to it.name },
            onSelect = { categoryId = it },
        )

        FieldLabel("Amount (KES)", required = true)
        OutlinedTextField(value = amount, onValueChange = { amount = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("0.00") },
            colors = formTextFieldColors())

        FieldLabel("Description")
        OutlinedTextField(value = description, onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth(), placeholder = { Text("Optional description") },
            colors = formTextFieldColors())

        DropdownField(
            label = "Asset (optional)", value = assetId,
            options = listOf("" to "None") + formData.assets.map { it.id to it.name },
            onSelect = { assetId = it },
        )

        DropdownField(
            label = "Season (optional)", value = seasonId,
            options = listOf("" to "No season") + formData.seasons.map { it.id to it.name },
            onSelect = { seasonId = it },
        )

        SaveButton(loading = loading) {
            val amt = amount.toDoubleOrNull()
            if (categoryId.isBlank() || amt == null || amt <= 0) {
                message = "Error: Category and a valid amount are required."
                return@SaveButton
            }
            loading = true
            message = null
            scope.launchApi(onError = { message = "Error: $it"; loading = false }) {
                val result = app.operationRepo.createExpense(
                    CreateExpenseRequest(
                        date        = date,
                        amount      = amt,
                        categoryId  = categoryId,
                        description = description.ifBlank { null },
                        machineId   = assetId.ifBlank { null },
                        seasonId    = seasonId.ifBlank { null },
                    )
                )
                message = if (result == SaveResult.Queued)
                    "Saved offline — will sync when connected."
                else
                    "Expense saved successfully."
                reset()
                loading = false
            }
        }
    }
}
