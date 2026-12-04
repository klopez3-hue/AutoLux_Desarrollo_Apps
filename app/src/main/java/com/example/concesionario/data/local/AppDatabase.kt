package com.example.concesionario.data.local

import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.concesionario.model.DemoUsers

@Database(
    entities = [
        FavoriteEntity::class,
        FinanceSimulationEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao

    abstract fun financeSimulationDao(): FinanceSimulationDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val legacyUserId = DemoUsers.LEGACY_DATA_USER_ID

                db.execSQL(
                    """
                    CREATE TABLE favorites_new (
                        vehicleId INTEGER NOT NULL,
                        userId TEXT NOT NULL,
                        addedAt INTEGER NOT NULL,
                        PRIMARY KEY(vehicleId, userId)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO favorites_new (vehicleId, userId, addedAt)
                    SELECT vehicleId, '$legacyUserId', addedAt FROM favorites
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE favorites")
                db.execSQL("ALTER TABLE favorites_new RENAME TO favorites")

                db.execSQL(
                    """
                    CREATE TABLE test_drives_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        vehicleId INTEGER NOT NULL,
                        userId TEXT NOT NULL,
                        customerName TEXT NOT NULL,
                        customerPhone TEXT NOT NULL,
                        customerEmail TEXT NOT NULL,
                        appointmentDate TEXT NOT NULL,
                        appointmentTime TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO test_drives_new (
                        id, vehicleId, userId, customerName, customerPhone,
                        customerEmail, appointmentDate, appointmentTime, createdAt
                    )
                    SELECT
                        id, vehicleId, '$legacyUserId', customerName, customerPhone,
                        customerEmail, appointmentDate, appointmentTime, createdAt
                    FROM test_drives
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE test_drives")
                db.execSQL("ALTER TABLE test_drives_new RENAME TO test_drives")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS finance_simulations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        vehicleId INTEGER NOT NULL,
                        vehicleBrand TEXT NOT NULL,
                        vehicleModel TEXT NOT NULL,
                        vehiclePrice INTEGER NOT NULL,
                        userId TEXT NOT NULL,
                        downPayment INTEGER NOT NULL,
                        monthlyRatePercent REAL NOT NULL,
                        termMonths INTEGER NOT NULL,
                        financedAmount INTEGER NOT NULL,
                        monthlyPayment INTEGER NOT NULL,
                        totalInterest INTEGER NOT NULL,
                        totalPaid INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Las pruebas ahora se administran exclusivamente en el servidor.
                db.execSQL("DROP TABLE IF EXISTS test_drives")
            }
        }

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autolux_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
