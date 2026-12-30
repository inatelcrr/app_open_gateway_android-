# Sample application demonstrating the use of Open Gateway for Android

🇧🇷 [Leia em português](README.md)

Android demo app for the **Open Gateway** (CAMARA) APIs. It signs users in by phone number (Number Verification, SIM Swap, Device Swap), validates identity data with KYC Match, runs a simulated ride-sharing flow protected by several APIs (including SMS 2FA and Scam Signal), and lists the Open Gateway operations triggered by the app. For it to work, you need the [backend](https://github.com/inatelcrr/app_open_gateway_backend) project, which must be hosted on AWS.

· Developed by xGMobile - EMBRAPII Inatel Competence Center in 5G and 6G Networks.

📖 Do you want to know more about Open Gateway? Discover our **online training courses**:
- [Training in Open Gateway - Android](https://online.inatel.br/curso/capacitacao-em-open-gateway-android/)
- [Training in Open Gateway - iOS](https://online.inatel.br/curso/capacitacao-em-open-gateway-ios/)

Also discover the project for iOS, which can be found in the following repository:
- [iOS App](https://github.com/inatelcrr/app_open_gateway_ios)

· Tags: Open Gateway, Kotlin, Jetpack Compose, Hilt, Room + SQLCipher, Retrofit/OkHttp, AWS Cognito

## Requirements

| Item | Version |
|---|---|
| Android Studio | Recent release that supports AGP 9.2 |
| JDK | 17 |
| Android SDK | Platform 36 (`minSdk` 26) |
| Device | Physical Android 8.0+ phone with a SIM card from a supported carrier and mobile data on |
| Backend | Access to the backend of your environment (dev, qa, staging or prod) |

Emulators and Wi-Fi do not work for the Open Gateway flows: requests are forced through the cellular network.

## Installation

1. Clone the repository and open it in Android Studio.

   ```bash
   git clone <repository-url>
   cd app_open_gateway_android-
   ```

2. Create the environment config file (it is not versioned). The app reads `R.raw.config`, so create one file per flavor, for example `app/src/dev/res/raw/config.json`:

   ```json
   {
     "awsRegion": "<aws-region>",
     "cognitoClientId": "<cognito-app-client-id>",
     "environmentName": "dev",
     "mobileBaseUrl": "https://<mobile-api-host>/",
     "authorizationCodeBaseUrl": "https://<authorization-code-api-host>/",
     "amplifyAppBaseUrl": "https://<amplify-app-host>/",
     "openGatewayConfig": [
       {
         "mobileCarrierName": "<carrier>",
         "openGatewayBaseUrl": "https://<open-gateway-host>/",
         "openGatewayClientId": "<client-id>"
       }
     ]
   }
   ```

3. (Release only) Add the signing data to `local.properties` in the project root:

   ```properties
   RELEASE_STORE_FILE=/path/to/keystore.jks
   RELEASE_STORE_PASSWORD=...
   RELEASE_KEY_ALIAS=...
   RELEASE_KEY_PASSWORD=...
   ```

4. Enable USB debugging on the phone and connect it. Turn off Wi-Fi and keep mobile data on.

5. Build and install:

   ```bash
   ./gradlew installDevDebug        # debug build, dev flavor, on the connected device
   ./gradlew assembleProdRelease    # signed and minified release build
   ./gradlew testDevDebugUnitTest   # unit tests
   ```

   Or pick a build variant (`devDebug`, `qaDebug`, `stagingDebug`, `prodDebug`, ...) in Android Studio and press Run.

## Flavors

| Flavor | App label |
|---|---|
| `dev` | OGW Android DEV |
| `qa` | OGW Android QA |
| `staging` | OGW Android Staging |
| `prod` | Open Gateway xGMobile |

## Project structure

```
app/src/main/java/br/inatel/ogwandroid/
├── AppInit.kt     Application class (Hilt, WorkManager, config bootstrap)
├── database/      Room + SQLCipher: DAOs, entities
├── services/      Managers (auth, KYC, ride sharing, operations, device) and network layer
├── ui/            Compose screens and ViewModels
├── utils/
└── workers/       FetchOperationsWorker (background sync of operations)
```

## Security notes

- Never commit `config.json`, keystores or `local.properties`.
- Cleartext HTTP is blocked and `allowBackup` is off.
- The local database uses SQLCipher with a key protected by the Android Keystore.

