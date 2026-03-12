package com.shirakalu.manager.data.network.model

import com.google.gson.annotations.SerializedName

// ── Auth ──────────────────────────────────────────────────────────────────────

data class LoginRequest(
    val username: String,
    val password: String,
)

data class AuthUser(
    val id: String,
    val name: String,
    val username: String,
    val email: String,
    val role: String,
)

data class LoginResponse(
    val token: String,
    val user: AuthUser,
)

// ── Lookups ───────────────────────────────────────────────────────────────────

/** One selectable option from the /lookups endpoint. */
data class LookupOption(
    val value: String,
    val label: String,
)

data class ExpenseCategory(
    val id: String,
    val name: String,
)

data class Season(
    val id: String,
    val name: String,
)

data class Asset(
    val id: String,
    val name: String,
    val type: String,
)

// ── Expense ───────────────────────────────────────────────────────────────────

data class CreateExpenseRequest(
    val date: String,
    val amount: Double,
    @SerializedName("categoryId") val categoryId: String,
    val description: String?,
    @SerializedName("machineId") val machineId: String?,
    @SerializedName("seasonId") val seasonId: String?,
)

// ── Machinery Income ──────────────────────────────────────────────────────────

data class CreateIncomeRequest(
    val date: String,
    @SerializedName("machineId") val machineId: String,
    val serviceType: String,
    val clientName: String?,
    val amount: Double,
    val rate: Double?,
    val rateType: String?,
    @SerializedName("hoursOrDays") val hoursOrDays: Double?,
    val paymentMethod: String?,
    @SerializedName("seasonId") val seasonId: String?,
)

// ── Produce Sale ──────────────────────────────────────────────────────────────

data class CreateProduceSaleRequest(
    val date: String,
    val produceCategory: String,
    val produceName: String,
    val quantity: Double,
    val unit: String,
    val unitPrice: Double,
    val buyerName: String?,
    val paymentMethod: String?,
    @SerializedName("seasonId") val seasonId: String?,
    val notes: String?,
)

// ── Repair ────────────────────────────────────────────────────────────────────

data class CreateRepairRequest(
    val date: String,
    @SerializedName("machineId") val machineId: String,
    val faultDescription: String,
    val workDone: String?,
    val mechanicName: String?,
    val labourCost: Double?,
    val status: String,
)
