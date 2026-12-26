# Vita Care

> Literacia e segurança do doente, acessíveis em cada etapa dos cuidados.

Aplicação Android nativa desenvolvida no âmbito da unidade curricular de **Projeto Aplicado** (3.º ano · 2026/2027) da **Licenciatura em Engenharia de Sistemas Informáticos — IPCA (Escola Superior de Tecnologia)**, em colaboração com a **ULS Barcelos/Esposende (ULSBE)**.

A aplicação é direcionada principalmente ao utente idoso com baixa literacia em saúde e digital (persona prioritária: **D. Maria, 78 anos**), funcionando totalmente **offline**, sem publicidade, sem compras e sem transmissão automática de dados pessoais para servidores externos.

> **Nota clínica:** A Vita Care tem caráter exclusivamente **informativo e educativo**. Não faz diagnósticos, não recomenda alterações de dose e não acede ao processo clínico. Os conteúdos clínicos ainda não validados encontram-se marcados com `[a confirmar com a ULSBE]`.

---

## Equipa

| Nome | N.º |
| --- | --- |
| Afonso Macedo | 31554 |
| Diogo Rocha | 29339 |
| Henrique Ribeiro | 29325 |
| Rafael Matos | 29343 |

**Docente:** Patrícia Leite  
**Entidade:** ULS Barcelos/Esposende (ULSBE)

---

## Funcionalidades Obrigatórias (MVP — 13 requisitos Must)

Esta versão implementa os **13 requisitos obrigatórios (Must)** definidos para o MVP. Cada instalação guarda os dados de **um único utente** no próprio telemóvel (sem perfis múltiplos e sem módulo de cirurgia nesta fase).

| ID | Requisito | Descrição |
| --- | --- | --- |
| **RF01** | Ecrã inicial | Acesso rápido aos módulos principais e apresentação da próxima toma programada. |
| **RF02** | Identificação inequívoca | Explicação de nome completo, data de nascimento, pulseira e confirmação correta da identidade. |
| **RF03** | Perguntas para o profissional | Lista de perguntas prontas e personalizadas, persistidas localmente em Room, com filtro de selecionadas. |
| **RF05** | A minha unidade | Serviços disponíveis, morada, horário e contacto da unidade de saúde (ULSBE). |
| **RF07** | Contactos | Acesso rápido num toque (marcador do telemóvel) para **112**, **SNS 24** e **Gabinete do Cidadão**. |
| **RF08** | Áudio | Leitura dos textos em voz alta usando `TextToSpeech` local em português europeu (offline). |
| **RF09** | Adicionar medicamento | Pesquisa por nome na base local ou leitura de código QR/de barras com **ML Kit** e **CameraX** no dispositivo (sem Internet). |
| **RF10** | Informação dos medicamentos | Finalidade, forma de tomar, conservação, eliminação (Valormed), embalagem e folheto, com áudio. |
| **RF11** | Lista de medicação | Adicionar, editar (hora, minutos, quantidade por toma e dias da semana) e remover horários programados. |
| **RF12** | Lembretes | Notificações locais com som/vibração/luz, ações **"Já tomei"** e **"Mais tarde"** (adiamento de 10 min) e reagendamento após reinício. |
| **RF13** | Princípios ativos repetidos | Aviso informativo antes de guardar quando o medicamento partilha substância ativa com outro já registado. |
| **RF28** | Comunicação com profissionais | Orientações sobre como fazer perguntas, dizer que não compreendeu, comunicar alergias e alterações de saúde. |
| **RF30** | Erros de medicação | Conteúdos educativos sobre dose duplicada, confusão de caixas, esquecimentos e atuação perante suspeita de erro. |

---

## Navegação e Acessibilidade

- **Barra inferior:** `Início` · `Remédio` · `Pergunta` · `Unidade` · `Ajuda` (abre Contactos: 112 / SNS 24 / Gabinete do Cidadão).
- **Barra superior:** título, botão voltar (nos ecrãs internos), botão **Ouvir** e **Definições** (no ecrã inicial).
- **Boas-vindas (`WelcomeView`):** na primeira abertura permite escolher o tamanho da letra (`Normal (A)` / `Grande (A+)`) e o áudio.
- **Alvos de toque e legibilidade:** botões `>= 48 dp`, tipografia escalável (`>= 16 sp`), paleta de alto contraste alinhada com os mockups do relatório (`Navy #133A5E`, `Teal #0E7C70`, `Background #F3F7FA`, `Red #B3261E`, `Pink #FFDAD6`).
- **Ícones:** vetoriais em `res/drawable/` com `painterResource`, sem emojis na interface.

---

## Arquitetura Técnica

A aplicação segue uma **Single-Activity Architecture** com **MVVM**, injeção de dependências com **Hilt** e persistência local com **Room/SQLite**.

```text
View (Jetpack Compose) -> ViewModel (StateFlow) -> Repository (ResultWrapper) -> DAO -> Room / SQLite
```

### Tecnologias e Versões

| Componente | Versão |
| --- | --- |
| Gradle Wrapper | `8.13` |
| Android Gradle Plugin (AGP) | `8.13.2` |
| Kotlin | `2.1.10` |
| KSP | `2.1.10-1.0.31` |
| Jetpack Compose BOM | `2025.02.00` |
| Navigation Compose | `2.8.7` |
| Hilt / Hilt Navigation Compose | `2.55` / `1.2.0` |
| Room (com `@TypeConverters`) | `2.6.1` |
| CameraX | `1.4.1` |
| ML Kit Barcode Scanning | `17.3.0` |
| Core KTX / Lifecycle Runtime KTX / Activity Compose | `1.15.0` / `2.8.7` / `1.10.0` |
| Android SDK (`minSdk` / `compileSdk` / `targetSdk`) | `24` / `35` / `35` |
| Java / Kotlin Target | `JVM 17` |

### Estrutura de Pastas

```text
app/src/main/java/pt/upca/vita_care_project5010/
├── MainActivity.kt              # Single Activity, tema, Scaffold, MyTopBar, MyBottomBar e AppNavHost
├── VitaCareApp.kt               # @HiltAndroidApp Application
├── AppModule.kt                 # @Module Hilt (AppDatabase, DAOs e Speaker)
├── Helpers.kt                   # encodeURL(), decodeURL(), formatTime(), formatDate()
├── data/
│   ├── local/AppDatabase.kt     # Base de dados Room ("database-vita-care")
│   ├── model/                   # Entidades e DAOs no mesmo ficheiro
│   │   ├── Converters.kt        # @TypeConverter para List<String> e List<Int>
│   │   ├── Medication.kt        # Base local de referência (Medication + MedicationDao)
│   │   ├── UserMed.kt           # Registos do utente (UserMed + UserMedDao + ReminderStatus)
│   │   └── Question.kt          # Perguntas persistentes (Question + QuestionDao)
│   └── repository/
│       ├── ResultWrapper.kt     # Estados Loading / Success / Error
│       ├── MedRepository.kt     # Pesquisa, duplicados, CRUD e seedIfNeeded()
│       ├── QuestionRepository.kt
│       └── SettingsRepository.kt # SharedPreferences + StateFlow
├── notifications/
│   ├── Reminders.kt             # Canal, cálculo da próxima ocorrência, schedule/snooze/cancel
│   ├── ReminderReceiver.kt      # Disparo da notificação e ações ACTION_TAKEN / ACTION_SNOOZE
│   └── BootReceiver.kt          # Reagendamento após reinício (BOOT_COMPLETED)
├── utils/
│   └── Speaker.kt               # Wrapper local de TextToSpeech (pt-PT)
└── ui/
    ├── components/              # MyTopBar, MyBottomBar, AppCard, SpeakButton, StepHeader, BottomActions
    ├── navigation/              # Screen.kt (sealed class) e AppNavHost.kt (encode/decode URL)
    ├── theme/                   # Color.kt, Theme.kt, Type.kt
    └── screens/
        ├── welcome/
        ├── home/
        ├── identity/
        ├── questions/
        ├── unit/
        ├── contacts/
        ├── communication/
        ├── settings/
        └── medication/
            ├── add/             # AddView, AddNameView, AlertView
            ├── detail/          # MedDetailView
            ├── remind/          # RemindView
            └── errors/          # MedErrorsView
```

---

## Base Local de Medicamentos (Offline)

A base de referência reside em [`app/src/main/assets/medications.json`](app/src/main/assets/medications.json) e contém **10 medicamentos de teste** marcados `[a confirmar com a ULSBE]` (incluindo pares com o mesmo princípio ativo para testar o RF13, como *Paracetamol 1000mg* / *Ben-u-ron 500mg* e *Ibuprofeno 400mg* / *Brufen 600mg*).

- Na primeira execução (ou quando o campo `version` do JSON aumenta), `MedRepository.seedIfNeeded()` carrega os dados de referência para a tabela `medications` **sem apagar** os registos pessoais do utente (`user_meds`).
- Não existe qualquer ligação a APIs externas nem ao INFARMED.

---

## Permissões e Lembretes Android

A aplicação **não declara a permissão `INTERNET`**. As permissões usadas no [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml) são:

- `POST_NOTIFICATIONS` — pedida em runtime no Android 13+.
- `SCHEDULE_EXACT_ALARM` — verifica `canScheduleExactAlarms()`, usando agendamento alternativo (`setAndAllowWhileIdle`) caso não seja concedida.
- `RECEIVE_BOOT_COMPLETED` — reagenda os lembretes através do `BootReceiver`.
- `VIBRATE` — vibração nas notificações de toma.
- `CAMERA` — leitura local de códigos QR/de barras (opcional: `required="false"`).

Cada horário (`UserMed`) agenda **apenas a próxima ocorrência válida** dos `daysOfWeek` selecionados (sem `setRepeating`). Ao desligar/ligar os lembretes nas **Definições**, todos os alarmes são cancelados ou reagendados em conformidade.

---

## Como Compilar e Executar

### Pré-requisitos
- **Android Studio** (compatível com AGP `8.13.2`)
- **JDK 17**
- Dispositivo físico ou emulador Android (`API 24+`)

### Linha de comandos

Na raiz do repositório:

```powershell
# Windows (PowerShell)
.\gradlew.bat assembleDebug
```

```bash
# Linux / macOS
./gradlew assembleDebug
```

O APK de debug é gerado em `app/build/outputs/apk/debug/app-debug.apk`.
