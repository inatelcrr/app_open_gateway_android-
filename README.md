# Aplicativo de exemplo de utilização do Open Gateway para Android

🇺🇸 [Read in English](README.en.md)

Aplicativo Android de demonstração das APIs do **Open Gateway** (CAMARA). Ele autentica o usuário pelo número de telefone (Number Verification, SIM Swap, Device Swap), valida dados de identidade com KYC Match, executa um fluxo simulado de carona compartilhada protegido por várias APIs (incluindo SMS 2FA e Scam Signal) e lista as operações do Open Gateway disparadas pelo app. Para que ele funcione, é necessário o projeto de [backend](https://github.com/inatelcrr/app_open_gateway_backend), que deve ser hospedado na AWS.

· Desenvolvido pelo xGMobile - Centro de Competência EMBRAPII Inatel em Redes 5G e 6G.

📖 Deseja conhecer mais sobre Open Gateway? Conheça nossos **cursos de capacitação online**:
- [Capacitação em Open Gateway - Android](https://online.inatel.br/curso/capacitacao-em-open-gateway-android/)
- [Capacitação em Open Gateway - iOS](https://online.inatel.br/curso/capacitacao-em-open-gateway-ios/)

Conheça também o projeto para iOS, que se encontra no seguinte repositório:
- [Aplicativo iOS](https://github.com/inatelcrr/app_open_gateway_ios)

· Tags: Open Gateway, Kotlin, Jetpack Compose, Hilt, Room + SQLCipher, Retrofit/OkHttp, AWS Cognito

## Requisitos

| Item | Versão |
|---|---|
| Android Studio | Versão recente com suporte ao AGP 9.2 |
| JDK | 17 |
| Android SDK | Plataforma 36 (`minSdk` 26) |
| Dispositivo | Celular Android 8.0+ físico, com chip de uma operadora compatível e dados móveis ativos |
| Backend | Acesso ao backend do seu ambiente (dev, qa, staging ou prod) |

Emuladores e Wi-Fi não funcionam nos fluxos do Open Gateway, pois as requisições são forçadas pela rede celular.

## Instalação

1. Clone o repositório e abra no Android Studio.

   ```bash
   git clone <url-do-repositorio>
   cd app_open_gateway_android-
   ```

2. Crie o arquivo de configuração do ambiente (não é versionado). O app lê `R.raw.config`, então crie um arquivo por flavor, por exemplo `app/src/dev/res/raw/config.json`:

   ```json
   {
     "awsRegion": "<regiao-aws>",
     "cognitoClientId": "<cognito-app-client-id>",
     "environmentName": "dev",
     "mobileBaseUrl": "https://<host-da-api-mobile>/",
     "authorizationCodeBaseUrl": "https://<host-da-api-authorization-code>/",
     "amplifyAppBaseUrl": "https://<host-do-amplify>/",
     "openGatewayConfig": [
       {
         "mobileCarrierName": "<operadora>",
         "openGatewayBaseUrl": "https://<host-do-open-gateway>/",
         "openGatewayClientId": "<client-id>"
       }
     ]
   }
   ```

3. (Somente release) Adicione os dados de assinatura ao `local.properties` na raiz do projeto:

   ```properties
   RELEASE_STORE_FILE=/caminho/para/keystore.jks
   RELEASE_STORE_PASSWORD=...
   RELEASE_KEY_ALIAS=...
   RELEASE_KEY_PASSWORD=...
   ```

4. Ative a depuração USB no celular e conecte-o. Desligue o Wi-Fi e mantenha os dados móveis ligados.

5. Compile e instale:

   ```bash
   ./gradlew installDevDebug        # build debug, flavor dev, no dispositivo conectado
   ./gradlew assembleProdRelease    # release assinado e minificado
   ./gradlew testDevDebugUnitTest   # testes unitários
   ```

   Ou escolha uma build variant (`devDebug`, `qaDebug`, `stagingDebug`, `prodDebug`, ...) no Android Studio e clique em Run.

## Flavors

| Flavor | Nome do app |
|---|---|
| `dev` | OGW Android DEV |
| `qa` | OGW Android QA |
| `staging` | OGW Android Staging |
| `prod` | Open Gateway xGMobile |

## Estrutura do projeto

```
app/src/main/java/br/inatel/ogwandroid/
├── AppInit.kt     Classe Application (Hilt, WorkManager, config inicial)
├── database/      Room + SQLCipher: DAOs, entidades
├── services/      Managers (auth, KYC, carona, operações, dispositivo) e camada de rede
├── ui/            Telas Compose e ViewModels
├── utils/
└── workers/       FetchOperationsWorker (sincronização das operações em segundo plano)
```

## Notas de segurança

- Nunca versione `config.json`, keystores ou `local.properties`.
- Tráfego HTTP sem TLS é bloqueado e `allowBackup` está desligado.
- O banco local usa SQLCipher com chave protegida pelo Android Keystore.
