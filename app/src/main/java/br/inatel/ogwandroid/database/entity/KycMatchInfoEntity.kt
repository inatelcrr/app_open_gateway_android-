package br.inatel.ogwandroid.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

data class KycMatchDataValidationInfo(
    val content: String,
    val match: Boolean,
    val matchScore: Int,
    val isApproved: Boolean,
    val isChecked: Boolean,
    val isAvailable: Boolean
)

@Entity(tableName = "kyc_match_info")
data class KycMatchInfoEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String,

    val validatedAt: Long,

    @Embedded(prefix = "id_document_")
    val idDocument: KycMatchDataValidationInfo?,

    @Embedded(prefix = "name_")
    val name: KycMatchDataValidationInfo?,

    @Embedded(prefix = "given_name_")
    val givenName: KycMatchDataValidationInfo?,

    @Embedded(prefix = "address_")
    val address: KycMatchDataValidationInfo?,

    @Embedded(prefix = "street_name_")
    val streetName: KycMatchDataValidationInfo?,

    @Embedded(prefix = "street_number_")
    val streetNumber: KycMatchDataValidationInfo?,

    @Embedded(prefix = "postal_code_")
    val postalCode: KycMatchDataValidationInfo?,

    @Embedded(prefix = "region_")
    val region: KycMatchDataValidationInfo?,

    @Embedded(prefix = "locality_")
    val locality: KycMatchDataValidationInfo?,

    @Embedded(prefix = "country_")
    val country: KycMatchDataValidationInfo?,

    @Embedded(prefix = "email_")
    val email: KycMatchDataValidationInfo?,

    @Embedded(prefix = "birthdate_")
    val birthdate: KycMatchDataValidationInfo?,

    @Embedded(prefix = "gender_")
    val gender: KycMatchDataValidationInfo?,

    @Embedded(prefix = "house_number_extension_")
    val houseNumberExtension: KycMatchDataValidationInfo?,

    @Embedded(prefix = "family_name_")
    val familyName: KycMatchDataValidationInfo?,

    @Embedded(prefix = "name_kana_hankaku_")
    val nameKanaHankaku: KycMatchDataValidationInfo?,

    @Embedded(prefix = "name_kana_zenkaku_")
    val nameKanaZenkaku: KycMatchDataValidationInfo?,

    @Embedded(prefix = "middle_names_")
    val middleNames: KycMatchDataValidationInfo?,

    @Embedded(prefix = "family_name_at_birth_")
    val familyNameAtBirth: KycMatchDataValidationInfo?
)