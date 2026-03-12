package com.shirakalu.manager.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.shirakalu.manager.data.local.dao.AssetDao
import com.shirakalu.manager.data.local.dao.ExpenseCategoryDao
import com.shirakalu.manager.data.local.dao.LookupValueDao
import com.shirakalu.manager.data.local.dao.PendingOperationDao
import com.shirakalu.manager.data.local.dao.SeasonDao
import com.shirakalu.manager.data.local.entity.AssetEntity
import com.shirakalu.manager.data.local.entity.ExpenseCategoryEntity
import com.shirakalu.manager.data.local.entity.LookupValueEntity
import com.shirakalu.manager.data.local.entity.PendingOperationEntity
import com.shirakalu.manager.data.local.entity.SeasonEntity

// ── Default lookup values ──────────────────────────────────────────────────────
// These are seeded into the DB on creation and on the v1→v2 migration so the app
// works immediately even before the first successful API sync.

private data class LookupSeed(val type: String, val value: String, val label: String, val sortOrder: Int)

private val DEFAULT_LOOKUPS = listOf(
    // Payment methods
    LookupSeed("payment_method", "cash",          "Cash",          0),
    LookupSeed("payment_method", "mpesa",         "M-Pesa",        1),
    LookupSeed("payment_method", "bank_transfer", "Bank Transfer", 2),
    // Rate types
    LookupSeed("rate_type", "hourly", "Per hour", 0),
    LookupSeed("rate_type", "daily",  "Per day",  1),
    LookupSeed("rate_type", "per_km", "Per km",   2),
    // Produce categories
    LookupSeed("produce_category", "crops",     "Crops",     0),
    LookupSeed("produce_category", "livestock", "Livestock", 1),
    LookupSeed("produce_category", "eggs",      "Eggs",      2),
    LookupSeed("produce_category", "dairy",     "Dairy",     3),
    LookupSeed("produce_category", "honey",     "Honey",     4),
    LookupSeed("produce_category", "other",     "Other",     5),
    // Repair statuses
    LookupSeed("repair_status", "pending",     "Pending",     0),
    LookupSeed("repair_status", "in_progress", "In Progress", 1),
    LookupSeed("repair_status", "completed",   "Completed",   2),
)

private fun SupportSQLiteDatabase.seedLookups() {
    for (seed in DEFAULT_LOOKUPS) {
        execSQL(
            "INSERT OR IGNORE INTO lookup_values (type, value, label, sortOrder) VALUES (?, ?, ?, ?)",
            arrayOf(seed.type, seed.value, seed.label, seed.sortOrder),
        )
    }
}

// ── Migrations ────────────────────────────────────────────────────────────────

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS `lookup_values` (
                `id`        INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `type`      TEXT    NOT NULL,
                `value`     TEXT    NOT NULL,
                `label`     TEXT    NOT NULL,
                `sortOrder` INTEGER NOT NULL DEFAULT 0
            )"""
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_lookup_values_type_value` ON `lookup_values` (`type`, `value`)"
        )
        db.seedLookups()
    }
}

// ── Database ──────────────────────────────────────────────────────────────────

@Database(
    entities = [
        ExpenseCategoryEntity::class,
        SeasonEntity::class,
        AssetEntity::class,
        PendingOperationEntity::class,
        LookupValueEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseCategoryDao(): ExpenseCategoryDao
    abstract fun seasonDao(): SeasonDao
    abstract fun assetDao(): AssetDao
    abstract fun pendingOperationDao(): PendingOperationDao
    abstract fun lookupValueDao(): LookupValueDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shirakalu.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        // Seed default lookup values on fresh DB creation (new installs)
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.seedLookups()
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
