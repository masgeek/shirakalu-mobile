package com.shirakalu.manager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.shirakalu.manager.data.network.model.Season

@Entity(tableName = "seasons")
data class SeasonEntity(
    @PrimaryKey val id: String,
    val name: String,
)

fun SeasonEntity.toModel() = Season(id = id, name = name)
fun Season.toEntity() = SeasonEntity(id = id, name = name)
