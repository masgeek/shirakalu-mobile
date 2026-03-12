package com.shirakalu.manager.data.network

import com.shirakalu.manager.data.network.model.*
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // ── Lookups ───────────────────────────────────────────────────────────────
    @GET("expense-categories")
    suspend fun getCategories(): List<ExpenseCategory>

    @GET("seasons")
    suspend fun getSeasons(): List<Season>

    @GET("machines")
    suspend fun getAssets(): List<Asset>

    /** All active dropdown options grouped by type — keys: payment_method, rate_type, etc. */
    @GET("lookups")
    suspend fun getLookupValues(): Map<String, List<LookupOption>>

    // ── Expense ───────────────────────────────────────────────────────────────
    @POST("expenses")
    suspend fun createExpense(@Body request: CreateExpenseRequest): Any

    // ── Machinery Income ──────────────────────────────────────────────────────
    @POST("machinery-income")
    suspend fun createIncome(@Body request: CreateIncomeRequest): Any

    // ── Produce Sale ──────────────────────────────────────────────────────────
    @POST("sales")
    suspend fun createProduceSale(@Body request: CreateProduceSaleRequest): Any

    // ── Repair ────────────────────────────────────────────────────────────────
    @POST("repairs")
    suspend fun createRepair(@Body request: CreateRepairRequest): Any
}
