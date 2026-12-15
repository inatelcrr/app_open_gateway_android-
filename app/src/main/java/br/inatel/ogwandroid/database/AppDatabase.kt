package br.inatel.ogwandroid.database

import androidx.room.Database
import androidx.room.RoomDatabase
import br.inatel.ogwandroid.database.dao.KycMatchInfoDao
import br.inatel.ogwandroid.database.dao.OpenGatewayOperationDao
import br.inatel.ogwandroid.database.dao.UserPhoneInfoDao
import br.inatel.ogwandroid.database.entity.KycMatchInfoEntity
import br.inatel.ogwandroid.database.entity.OpenGatewayLogEntity
import br.inatel.ogwandroid.database.entity.OpenGatewayOperationEntity
import br.inatel.ogwandroid.database.entity.UserPhoneInfoEntity

//About migrations with Room: https://developer.android.com/training/data-storage/room/migrating-db-versions

@Database(
    entities = [
        UserPhoneInfoEntity::class,
        KycMatchInfoEntity::class,
        OpenGatewayOperationEntity::class,
        OpenGatewayLogEntity::class,
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userPhoneInfoDao(): UserPhoneInfoDao
    abstract fun kycMatchInfoDao(): KycMatchInfoDao
    abstract fun openGatewayOperationDao(): OpenGatewayOperationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ogw_app_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

