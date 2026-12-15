package br.inatel.ogwandroid.database

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.room.Room
import br.inatel.ogwandroid.database.dao.KycMatchInfoDao
import br.inatel.ogwandroid.database.dao.OpenGatewayOperationDao
import br.inatel.ogwandroid.database.dao.UserPhoneInfoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Singleton

private const val KEYSTORE_ALIAS = "ogw_db_key"
private const val ANDROID_KEYSTORE = "AndroidKeyStore"
private const val PREFS_NAME = "ogw_db_prefs"
private const val PREF_ENCRYPTED_PASSPHRASE = "encrypted_passphrase"
private const val PREF_PASSPHRASE_IV = "passphrase_iv"

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        System.loadLibrary("sqlcipher")

        val passphrase = getOrCreateDatabasePassphrase(context)
        val factory = SupportOpenHelperFactory(passphrase.toByteArray())

        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "ogw_app_database"
        )
            .openHelperFactory(factory)
            .build()
    }

    @Provides
    fun provideUserPhoneInfoDao(appDatabase: AppDatabase): UserPhoneInfoDao {
        return appDatabase.userPhoneInfoDao()
    }

    @Provides
    fun provideKycMatchInfoDao(appDatabase: AppDatabase): KycMatchInfoDao {
        return appDatabase.kycMatchInfoDao()
    }

    @Provides
    fun provideOpenGatewayOperationDao(appDatabase: AppDatabase): OpenGatewayOperationDao {
        return appDatabase.openGatewayOperationDao()
    }

    private fun getOrCreateDatabasePassphrase(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val encryptedPassphrase = prefs.getString(PREF_ENCRYPTED_PASSPHRASE, null)
        val iv = prefs.getString(PREF_PASSPHRASE_IV, null)

        if (encryptedPassphrase != null && iv != null) {
            return decryptPassphrase(
                Base64.decode(encryptedPassphrase, Base64.NO_WRAP),
                Base64.decode(iv, Base64.NO_WRAP)
            )
        }

        val newPassphrase = generateRandomPassphrase()
        val (encrypted, newIv) = encryptPassphrase(newPassphrase)

        prefs.edit()
            .putString(PREF_ENCRYPTED_PASSPHRASE, Base64.encode(encrypted, Base64.NO_WRAP).decodeToString())
            .putString(PREF_PASSPHRASE_IV, Base64.encode(newIv, Base64.NO_WRAP).decodeToString())
            .apply()

        return newPassphrase
    }

    private fun generateRandomPassphrase(): String {
        val bytes = ByteArray(32)
        java.security.SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun getOrCreateKeystoreKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)

        keyStore.getEntry(KEYSTORE_ALIAS, null)?.let { entry ->
            return (entry as KeyStore.SecretKeyEntry).secretKey
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return keyGenerator.generateKey()
    }

    private fun encryptPassphrase(passphrase: String): Pair<ByteArray, ByteArray> {
        val key = getOrCreateKeystoreKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val encrypted = cipher.doFinal(passphrase.toByteArray(Charsets.UTF_8))
        return encrypted to cipher.iv
    }

    private fun decryptPassphrase(encryptedData: ByteArray, iv: ByteArray): String {
        val key = getOrCreateKeystoreKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        val decrypted = cipher.doFinal(encryptedData)
        return String(decrypted, Charsets.UTF_8)
    }
}
