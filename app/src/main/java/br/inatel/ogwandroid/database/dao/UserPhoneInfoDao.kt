package br.inatel.ogwandroid.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.inatel.ogwandroid.database.entity.UserPhoneInfoEntity

@Dao
interface UserPhoneInfoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(userPhoneInfo: UserPhoneInfoEntity)
    @Query("SELECT * FROM user_phone_info WHERE id = :userName")
    suspend fun getById(userName: String): UserPhoneInfoEntity?
    @Query("DELETE FROM user_phone_info WHERE id = :userName")
    suspend fun deleteById(userName: String)
}