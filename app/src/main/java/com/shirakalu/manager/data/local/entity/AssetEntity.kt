package com.shirakalu.manager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.shirakalu.manager.data.network.model.Asset

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
)

fun AssetEntity.toModel() = Asset(id = id, name = name, type = type)
fun Asset.toEntity() = AssetEntity(id = id, name = name, type = type)
