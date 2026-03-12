package com.shirakalu.manager.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Cached row from GET /lookups — one selectable option for a dropdown.
 *
 * [type]      — lookup category key, e.g. "payment_method", "rate_type"
 * [value]     — the raw value submitted to the API
 * [label]     — human-readable display string shown in the UI
 * [sortOrder] — ordering within the type group
 */
@Entity(
    tableName = "lookup_values",
    indices = [Index(value = ["type", "value"], unique = true)],
)
data class LookupValueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val value: String,
    val label: String,
    val sortOrder: Int = 0,
)
