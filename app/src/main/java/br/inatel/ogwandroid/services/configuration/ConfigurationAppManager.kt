package br.inatel.ogwandroid.services.configuration

import android.content.Context
import android.util.Log
import br.inatel.ogwandroid.R
import br.inatel.ogwandroid.services.authentication.AuthenticationManager
import br.inatel.ogwandroid.services.device.DeviceManager
import br.inatel.ogwandroid.services.network.authentication.AuthenticationRetrofitService
import br.inatel.ogwandroid.services.network.deleteuser.DeleteUserApiService
import br.inatel.ogwandroid.services.network.device.DeviceRetrofitService
import br.inatel.ogwandroid.services.network.kycmatch.KycMatchApiService
import br.inatel.ogwandroid.services.network.operations.OperationsApiService
import br.inatel.ogwandroid.services.network.ridesharing.RideSharingApiService
import br.inatel.ogwandroid.services.network.userphoneinfo.UserPhoneInfoApiService
import br.inatel.ogwandroid.services.preferences.EncryptedPreferencesManager
import com.google.gson.Gson
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.runBlocking
import java.io.BufferedReader
import java.io.InputStreamReader

enum class ConfigurationType {
    AppStartup, BackgroundFetch
}

private const val TAG = "ConfigurationAppManager"

data class OpenGatewayConfig(
    @SerializedName("mobileCarrierName") val mobileCarrierName: String,
    @SerializedName("openGatewayBaseUrl") val openGatewayBaseUrl: String,
    @SerializedName("openGatewayClientId") val openGatewayClientId: String
)

data class AppConfiguration(
    @SerializedName("awsRegion") val awsRegion: String,
    @SerializedName("cognitoClientId") val cognitoClientId: String,
    @SerializedName("environmentName") val environmentName: String,
    @SerializedName("mobileBaseUrl") val mobileBaseUrl: String,
    @SerializedName("authorizationCodeBaseUrl") val authorizationCodeBaseUrl: String,
    @SerializedName("amplifyAppBaseUrl") val amplifyAppBaseUrl: String,
    @SerializedName("openGatewayConfig") val openGatewayConfig: List<OpenGatewayConfig>
)

@Singleton
class ConfigurationAppManager @Inject constructor(
    private val applicationContext: Context,
    private val authenticationManager: AuthenticationManager,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val authenticationRetrofitService: AuthenticationRetrofitService,
    private val userPhoneInfoApiService: UserPhoneInfoApiService,
    private val kycMatchApiService: KycMatchApiService,
    private val deviceRetrofitService: DeviceRetrofitService,
    private val deviceManager: DeviceManager,
    private val operationsRetrofitService: OperationsApiService,
    private val deleteUserApiService: DeleteUserApiService,
    private val rideSharingApiService: RideSharingApiService
) {
    private var _appConfig: AppConfiguration? = null
    val appConfig: AppConfiguration
        get() = _appConfig ?: throw IllegalStateException("App configuration not initialized")

    private val appInitMutex = Mutex()
    private var initializedForAppStartup: Boolean = false

    suspend fun initializeApp(type: ConfigurationType) {
        appInitMutex.withLock {
            this.readCustomConfiguration(applicationContext)
            if (!initializedForAppStartup) {
                Log.d(TAG, "Initializing the configuration manager")

                when (type) {
                    ConfigurationType.AppStartup -> {
                        this.initializeForAppStartup()
                    }

                    ConfigurationType.BackgroundFetch -> {
                        this.initializeForBackgroundFetch()
                    }
                }
            }
        }
    }

    private suspend fun initializeForBackgroundFetch() {
        Log.d(TAG, "Initializing for background fetch")
        this.encryptedPreferencesManager.initialize()
        this.authenticationRetrofitService.initialize(this.appConfig)
        this.deviceRetrofitService.initialize(this.appConfig)
        this.authenticationManager.initialize(this.appConfig)
        this.userPhoneInfoApiService.initialize(this.appConfig)
        this.kycMatchApiService.initialize(this.appConfig)
        this.deviceManager.initialize(this.appConfig)
        this.operationsRetrofitService.initialize(this.appConfig)
        this.deleteUserApiService.initialize(appConfig)
        this.rideSharingApiService.initialize(appConfig)
    }

    private suspend fun initializeForAppStartup() {
        Log.d(TAG, "Initializing for app startup")
        this.encryptedPreferencesManager.initialize()
        this.authenticationRetrofitService.initialize(this.appConfig)
        this.deviceRetrofitService.initialize(this.appConfig)
        this.authenticationManager.initialize(this.appConfig)
        this.userPhoneInfoApiService.initialize(this.appConfig)
        this.kycMatchApiService.initialize(this.appConfig)
        this.deviceManager.initialize(this.appConfig)
        this.authenticationManager.userAuthenticationInfo.phoneNumber?.let { phoneNumber ->
            this.deviceManager.checkDeviceRegistration(phoneNumber)
        }
        this.operationsRetrofitService.initialize(this.appConfig)
        this.deleteUserApiService.initialize(appConfig)
        this.rideSharingApiService.initialize(appConfig)
        this.initializedForAppStartup = true
    }

    private fun readCustomConfiguration(applicationContext: Context) {
        try {
            Log.d(TAG, "Reading custom configuration file for build flavor.")
            val inputStream = applicationContext.resources.openRawResource(R.raw.config)
            val reader = BufferedReader(InputStreamReader(inputStream))
            val jsonString = reader.use { it.readText() }

            val config = Gson().fromJson(jsonString, AppConfiguration::class.java)

            this._appConfig = config

            Log.i(TAG, "Configuration loaded for environment: ${config.environmentName}")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to read or parse configuration file", e)
            throw IllegalStateException("Could not load app configuration.", e)
        }
    }
}