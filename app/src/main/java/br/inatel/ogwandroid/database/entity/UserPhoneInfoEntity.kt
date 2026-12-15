package br.inatel.ogwandroid.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import br.inatel.ogwandroid.services.network.userphoneinfo.dto.UserPhoneInfoBlockedReason
import br.inatel.ogwandroid.services.network.userphoneinfo.dto.UserPhoneInfoGrantedScope

@Entity(tableName = "user_phone_info")
data class UserPhoneInfoEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String,
    val phoneNumber: String,
    val mobileCarrier: String,
    val isBlocked: Boolean,
    val blockedReason: UserPhoneInfoBlockedReason,
    val createdAt: Long,
    val grantedScope: UserPhoneInfoGrantedScope?,
    val latestOpenGatewayVerification: Long?,
    val isSimSwapValid: Boolean?,
    val isDeviceSwapValid: Boolean?,
    val isNumberVerificationValid: Boolean?
)