package com.shirakalu.manager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.shirakalu.manager.data.network.model.ExpenseCategory

@Entity(tableName = "expense_categories")
data class ExpenseCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
)

fun ExpenseCategoryEntity.toModel() = ExpenseCategory(id = id, name = name)
fun ExpenseCategory.toEntity() = ExpenseCategoryEntity(id = id, name = name)
