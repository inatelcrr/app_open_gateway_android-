package br.inatel.ogwandroid.services.device

import android.os.Build
import android.util.Log
import br.inatel.ogwandroid.services.configuration.AppConfiguration
import br.inatel.ogwandroid.services.network.device.DeviceRetrofitService
import br.inatel.ogwandroid.services.network.device.dto.DeviceInfoApiRequest
import br.inatel.ogwandroid.services.network.device.dto.DeviceManagementApiRequest
import br.inatel.ogwandroid.services.preferences.EncryptedPreferenceKeys
import br.inatel.ogwandroid.services.preferences.EncryptedPreferencesManager
import br.inatel.ogwandroid.utils.AppInfo
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "DeviceManager"

@Singleton
class DeviceManager @Inject constructor(
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val deviceRetrofitService: DeviceRetrofitService
) {
    fun initialize(appConfiguration: AppConfiguration) {
    }

    fun checkDeviceRegistration(phoneNumber: String) {
        var isDeviceRegistered = false
        this.encryptedPreferencesManager
            .getValue(EncryptedPreferenceKeys.IsDeviceRegistered)?.let { isDeviceRegisteredResult ->
                if (isDeviceRegisteredResult == "YES") {
                    Log.d(TAG, "Device already registered")
                    isDeviceRegistered = true
                } else {
                    Log.d(TAG, "Device not registered")
                }
            } ?: {
            Log.d(TAG, "Device not registered")
        }

        if (!isDeviceRegistered) {
            val deviceToken = this.encryptedPreferencesManager.getValue(EncryptedPreferenceKeys.RegistrationToken)
            if (deviceToken != null) {
                runBlocking {
                    scheduleDeviceRegistration(phoneNumber, deviceToken)
                }
            }
        }
    }

    suspend fun scheduleDeviceRegistration(
        phoneNumber: String,
        deviceToken: String,
        persistDeviceToken: Boolean = false) {
        Log.d(TAG, "Scheduling device registration")
        if (persistDeviceToken) {
            this.encryptedPreferencesManager.saveValue(deviceToken, EncryptedPreferenceKeys.RegistrationToken)
        }

        if (!this.registerDevice(phoneNumber, deviceToken)) {
            //schedule a background task to try to register the device again
        }
    }

    private suspend fun registerDevice(phoneNumber: String, deviceToken: String): Boolean {
        Log.d(TAG, "Registering device")

        return try {
            val deviceInfoApiRequest = DeviceInfoApiRequest(
                deviceOsType = "ANDROID",
                osVersion = Build.VERSION.RELEASE,
            )
            val deviceManagementApiRequest = DeviceManagementApiRequest(
                registrationToken = deviceToken,
                appVersion = AppInfo.VERSION,
                deviceInfo = deviceInfoApiRequest
            )
            val response = deviceRetrofitService.retrofitService.registerDevice(
                phoneNumber,
                deviceManagementApiRequest
            )
            Log.d(TAG, "Response: ${response.code()}")

            if (response.isSuccessful) {
                response.body()?.let { deviceRegistrationResponse ->
                    if (deviceRegistrationResponse.message == "OK") {
                        this.encryptedPreferencesManager.saveValue(
                            "YES",
                            EncryptedPreferenceKeys.IsDeviceRegistered
                        )
                        return true
                    }
                }
            }
            false
        } catch (e: Exception) {
            Log.e(TAG, "registerDevice failed", e)
            false
        }
    }

    suspend fun unregister(phoneNumber: String): Boolean {
        Log.d(TAG, "Unregistering device")
        Log.d(TAG, "User phoneNumber: ***${phoneNumber.takeLast(4)}")

        this.encryptedPreferencesManager.saveValue(
            "NO",
            EncryptedPreferenceKeys.IsDeviceRegistered
        )
        this.encryptedPreferencesManager
            .deleteValue(EncryptedPreferenceKeys.RegistrationToken)

        val deviceToken = this.encryptedPreferencesManager
            .getValue(EncryptedPreferenceKeys.RegistrationToken)
        deviceToken?.let {
            return try {
                val response = deviceRetrofitService.retrofitService.unregisterDevice(
                    phoneNumber,
                    it
                )
                Log.d(TAG, "Response: ${response.code()}")

                if (response.isSuccessful) {
                    response.body()?.let { deviceRegistrationResponse ->
                        if (deviceRegistrationResponse.message == "OK") {
                            return true
                        }
                    }
                }
                false
            } catch (e: Exception) {
                Log.e(TAG, "unregister failed", e)
                false
            }
        }

        return false
    }
}