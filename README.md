# Smart House — CICI

Aplicativo Android para monitoramento residencial inteligente de **água**, **energia elétrica**, **geração solar**, **clima** e **sensores IoT** em tempo real.

<p align="center">
  <img width="640" alt="Smart House CICI Banner" src="https://github.com/user-attachments/assets/d52599bd-69da-47b0-8947-21db7008ddd4" />
</p>

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.vald3nir.cici">
    <img src="https://img.shields.io/badge/Google_Play-Baixar_Smart_House_CICI-34A853?style=for-the-badge&logo=google-play&logoColor=white" alt="Disponível na Google Play" />
  </a>
</p>

> **Disponível na Google Play:** [Acesse a página oficial do CICI na Google Play Store](https://play.google.com/store/apps/details?id=com.vald3nir.cici)

---

## Principais Funcionalidades

### Monitoramento em Tempo Real (Ao Vivo)
Acompanhamento instantâneo das leituras de cada sensor conectado via **Firebase Realtime Database**, exibindo status de conectividade (*online/offline*), consumo elétrico (W), temperatura (ºC), umidade (%) e nível da caixa d'água (%). Também conta com alertas em background para notificar quando algum sensor fica offline.

<img width="230" alt="Monitoramento em tempo real" src="https://github.com/user-attachments/assets/260a2a16-ea5d-4a31-844f-48abee6790ab" />

---

### Histórico de Consumo de Energia Elétrica
Visualização detalhada do consumo em **kWh** por sensor, com gráficos de consumo total, últimos 7 dias, últimas 24 horas e tabela comparativa mensal entre anos consecutivos.

<img width="230" alt="Histórico de consumo de energia elétrica" src="https://github.com/user-attachments/assets/d826db66-a204-4093-963f-cfd211983930" />

---

### Histórico de Clima, Temperatura e Umidade do Ar
Gráficos multilinha comparando a variação de temperatura e umidade por sensor, com filtro de data interativo via seletor de calendário.

<img width="230" alt="Histórico de clima, temperatura e umidade do ar" src="https://github.com/user-attachments/assets/dcecd4a1-de2a-4326-bdde-523a93e5792d" />

---

### Histórico de Consumo de Água
Acompanhamento do consumo hídrico em **litros**, com seleção de sensor, gráficos de consumo total e dos últimos 7 dias, além de tabela comparativa anual mês a mês.

<img width="230" alt="Histórico de consumo de água" src="https://github.com/user-attachments/assets/68755d24-ee6a-41af-a309-5f0cb1b610e9" />

---

### Histórico e Registro de Geração de Energia Solar
Gráfico de geração solar ao longo do ano em **kWh**, comparativo anual em tabela e fluxo dedicado para cadastrar ou atualizar manualmente os valores de geração diária por sensor.

<img width="230" alt="Histórico de geração de energia solar" src="https://github.com/user-attachments/assets/b094fb05-f806-4182-8fca-51bca3e0e01d" />

---

### Gestão e Listagem de Sensores Cadastrados
Catálogo completo dos sensores residenciais com acesso a detalhes técnicos (ID, tipo, rede Wi-Fi, endereço IP, endereço MAC e qualidade de sinal), edição de apelido, remoção e cadastro de novos dispositivos.

<img width="230" alt="Listagem de sensores cadastrados" src="https://github.com/user-attachments/assets/70519c93-e199-4a8e-9828-029a958a1102" />

---

## Arquitetura do Projeto (MVVM)

O aplicativo segue o padrão arquitetural **MVVM (Model-View-ViewModel)** aliado a **fluxo de dados unidirecional (UDF)**, orientação **offline-first** com cache local em Room e modularização via submódulo `toolkit`:

```text
┌──────────────────────────────────────────────────────────────────────┐
│                        Presentation (UI / View)                      │
│   Jetpack Compose Screens • Routers • Componentes • Material 3       │
└───────────────────────────────┬──────────────────────────────────────┘
                                │ observa StateFlow<UiModel / BaseUiState>
                                ▼
┌──────────────────────────────────────────────────────────────────────┐
│                             ViewModel                                │
│   HiltViewModels (herdam de BaseViewModel) • Transformação de estado │
└───────────────────────────────┬──────────────────────────────────────┘
                                │ aciona UseCases / observa Flows
                                ▼
┌──────────────────────────────────────────────────────────────────────┐
│                        Domain & Repository                           │
│   UseCases • DTOs / Enums • ApiDataSource (Retrofit) • Room DAOs     │
└───────────────┬───────────────────────────────────┬──────────────────┘
                │                                   │
                ▼                                   ▼
   ┌─────────────────────────┐         ┌─────────────────────────┐
   │   Remoto & Background   │         │    Persistência Local   │
   │  • REST API (Retrofit)  │         │  • Room (AppDatabase)   │
   │  • Firebase Realtime DB │         │  • DataStore            │
   │  • WorkManager Workers  │         └─────────────────────────┘
   └─────────────────────────┘
```

### Fluxo entre Camadas
- **Presentation (`presentation/`):** Telas declarativas em Jetpack Compose que consomem estados reativos (`StateFlow`) expostos pelos ViewModels (`BaseViewModel` e `BaseUiState`). A navegação principal usa `ToolkitNavigationSuiteScaffold` para alternar entre abas e `NavHost` type-safe nos fluxos internos (`SolarRouter` e `SensorsRouter`).
- **Domain (`domain/`):** Modelos de transferência (`DTOs`), enumeradores (`SensorTypeEnum`, `TimelineTypeEnum`) e provedores de dados desacoplados da camada de persistência e rede.
- **Repository (`repository/`):**
  - **UseCases:** Orquestram a sincronização entre a API REST (`ApiDataSource`) e o banco local (`AppDatabase`), expondo `Flow` reativos diretamente dos DAOs para os ViewModels.
  - **Database (Room):** Cache local (`RealtimeEntity`, `EnergyEntity`, `WaterEntity`, `ClimateEntity`, `SolarEntity`, `SensorEntity`) garantindo reatividade e funcionamento offline.
  - **API (Retrofit/OkHttp):** Comunicação HTTP com suporte a interceptor de mocks (`debug/assets/mocks/*.json`) em ambiente de desenvolvimento.
- **Core (`core/`):** Serviços transversais como `RealTimeWorker` (escuta em tempo real no Firebase Realtime Database), `OfflineSensorNotificationWorker` (verificação periódica de sensores offline com disparo de notificações) e módulo de Analytics (`AnalyticsModule`).

---

## Principais Tecnologias Utilizadas

| Categoria | Tecnologias e Bibliotecas |
|---|---|
| **Linguagem & Build** | Kotlin `2.4.0`, Gradle Kotlin DSL, Version Catalog (`libs.versions.toml`), Convention Plugins (`toolkit/build-logic`), KSP |
| **Interface (UI)** | Jetpack Compose (BOM `2026.06.00`), Material 3, Material 3 Adaptive (`NavigationSuiteScaffold`), Design System próprio (`:toolkit:designsystem`) |
| **Arquitetura & Estado** | MVVM, Kotlin Coroutines & `Flow` / `StateFlow`, `BaseViewModel` & `BaseUiState`, Lifecycle Compose |
| **Navegação** | Navigation Compose (`2.9.8`) com rotas Type-Safe (`kotlinx-serialization-json`) |
| **Injeção de Dependência** | Dagger Hilt (`2.60`) e `HiltWorkerFactory` |
| **Persistência Local** | Room (`2.8.4`) e Jetpack DataStore Preferences |
| **Rede & Tempo Real** | Retrofit (`3.0.0`), OkHttp (`5.4.0`), Gson / Kotlinx Serialization, Firebase Realtime Database |
| **Background & Alertas** | WorkManager (`2.11.2`) integrado ao Hilt (`@HiltWorker`) e notificações locais |
| **Observabilidade & Dist.** | Firebase Analytics, Firebase Crashlytics, Firebase App Distribution, Baseline Profiles |
| **Testes Unitários** | JUnit 5 (Jupiter `6.1.1`), MockK (`1.14.11`), `kotlinx-coroutines-test` |

---

## Organização das Pastas e Arquivos

```text
appSmartHouse/
├── app/                                      # Módulo principal da aplicação (:app)
│   ├── build.gradle.kts                      # Configuração do app (plugins toolkit, flavors, signing)
│   └── src/
│       ├── debug/assets/mocks/               # JSONs mockados para testes locais da API
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── res/                          # Strings, temas, ícones e network_security_config
│       │   └── java/com/vald3nir/cici/
│       │       ├── core/
│       │       │   ├── analytics/            # AnalyticsModule (integração de logs e eventos)
│       │       │   └── sync/                 # RealTimeWorker e OfflineSensorNotificationWorker
│       │       ├── domain/
│       │       │   ├── dtos/                 # DTOs (RealTime, Energy, Water, Climate, Solar, Sensor)
│       │       │   ├── enums/                # SensorTypeEnum, TimelineTypeEnum
│       │       │   └── providers/            # Provedores auxiliares de domínio
│       │       ├── repository/
│       │       │   ├── api/                  # ApiService, ApiDataSource e ApiModels
│       │       │   ├── database/             # AppDatabase, DatabaseConverters e DAOs Room
│       │       │   ├── di/                   # Módulos Hilt (DatabaseModule, NetworkModule, RepositoryModule)
│       │       │   └── usecases/             # Regras de sincronização e leitura reativa (UseCases)
│       │       └── presentation/
│       │           ├── main/                 # MainApplication, MainActivity e MainViewModel
│       │           ├── components/           # Gráficos (AppCharts, SensorValueChart), ComparisonTable, SensorSelector
│       │           └── features/
│       │               ├── app/              # AppScreen (navegação por abas) e AppViewModel
│       │               ├── realtime/         # Dashboard em tempo real
│       │               ├── energy/           # Consumo de energia elétrica
│       │               ├── climate/          # Temperatura e umidade do ar
│       │               ├── water/            # Consumo de água
│       │               ├── solar/            # SolarRouter, histórico solar (home) e registro (input)
│       │               └── sensors/          # SensorsRouter, listagem (home), detalhes e cadastro
│       └── test/java/com/vald3nir/cici/      # Testes unitários de DataSources e UseCases
├── toolkit/                                  # Submódulo compartilhado com infraestrutura e UI reutilizável
│   ├── build-logic/convention/               # Convention Plugins Gradle (application, module, hilt, room, network, firebase)
│   ├── core/                                 # Classes base MVVM, clientes REST/MQTT, workers e utilitários
│   ├── designsystem/                         # Componentes Compose, gráficos, diálogos, temas e templates
│   └── libs/                                 # Bibliotecas modulares (auth, camera, servicelocation)
├── docs/                                     # Documentação legal (AppTermsUse.md e PrivacyPolicy.md)
├── gradle/                                   # Gradle Wrapper e libs.versions.toml
├── build.gradle.kts                          # Configuração raiz do Gradle
└── settings.gradle.kts                       # Declaração dos módulos e includeBuild("toolkit/build-logic")
```

---

## Requisitos de Ambiente

| Configuração | Valor |
|---|---|
| `minSdk` | 26 (Android 8.0) |
| `targetSdk` | 37 |
| `compileSdk` | 37 |
| `JDK` | 17+ |
