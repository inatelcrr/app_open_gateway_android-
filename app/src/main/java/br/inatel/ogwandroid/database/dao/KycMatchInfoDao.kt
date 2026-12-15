package br.inatel.ogwandroid.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.inatel.ogwandroid.database.entity.KycMatchInfoEntity

@Dao
interface KycMatchInfoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(kycMatchInfo: KycMatchInfoEntity)

    @Query("SELECT * FROM kyc_match_info WHERE id = :userName")
    suspend fun getById(userName: String): KycMatchInfoEntity?

    @Query("DELETE FROM kyc_match_info WHERE id = :userName")
    suspend fun deleteById(userName: String)
}