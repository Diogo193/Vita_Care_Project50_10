# Vita Care — literacia e segurança do doente (ULSBE)

Projeto Aplicado · PDM · 3.º ano ESI 2026-2027 — Afonso Macedo (31554), Diogo Rocha (29339), Henrique Ribeiro (29325), Rafael Matos (29343).

Kotlin + Jetpack Compose (Material 3) + Firebase Auth + Cloud Firestore.

## 1. Pôr a funcionar (Firebase)

1. Consola Firebase → **Adicionar projeto**.
2. Adicionar app **Android** com o nome de pacote `upca.example.vitacare` e descarregar o `google-services.json`.
   Colocá-lo em `app/google-services.json` (sem ele o Gradle falha).
3. **Authentication → Sign-in method**: ativar **Email/palavra-passe** e **Anónimo**.
4. **Firestore Database → Criar base de dados** (região da UE, ex.: `eur3`).
5. **Firestore → Regras**: colar o conteúdo de `firebase/firestore.rules` e publicar.
6. Correr a app e entrar (ou "Continuar sem conta"). Na primeira vez, o `ContentSeeder` carrega
   o conteúdo inicial (perguntas, serviços, contactos, checklist e catálogo de medicamentos).
   Confirmar na consola que as coleções apareceram.
7. **Antes de entregar à ULSBE**: trocar as regras por `firebase/firestore.rules.prod`
   (conteúdo só de leitura na app) e remover a chamada a `ContentSeeder` do `HomeViewModel`.

## 2. Arquitetura (igual ao AnyList do professor)

```
MainActivity.kt          Single Activity: Scaffold + NavHost, `sealed class Screen`, destino inicial
                         conforme exista utilizador autenticado
models/                  data class com campos anuláveis (User, Medicamento, Pergunta, Servico, Contacto, CirurgiaItem)
data/                    FirestoreRefs.kt (nomes das coleções) e ContentSeeder.kt (conteúdo inicial)
ui/<ecrã>/XView.kt       Composable, lê o estado com collectAsState()
ui/<ecrã>/XViewModel.kt  data class XViewState + StateFlow + Firebase (addSnapshotListener)
ui/components/           MyTopBar, MyBottomBar, SpeakButton, ProgressRing, Banners, Modifiers…
ui/theme/                Color, Type, Theme
Helpers.kt, Speaker.kt   funções de extensão (datas, próxima toma) e leitura em voz alta (TextToSpeech)
```

## 3. Dados no Firestore

| Coleção | Conteúdo | Quem escreve |
|---|---|---|
| `perguntas`, `servicos`, `contactos`, `checklistCirurgia`, `catalogoMedicamentos` | Conteúdo da ULSBE (RF28/RF29) | Seeder (dev) → backoffice/consola |
| `users/{uid}` | `name`, `email`, `dataCirurgia`, `perguntasMarcadas[]`, `checklistConcluida[]` | O utilizador |
| `users/{uid}/medicamentos/{id}` | Lista de medicação do utente (nome, princípio ativo, `horas[]`, `suspenderCirurgia`…) | O utilizador |

Cada utente só acede a `users/{o seu uid}` (regras em `firebase/firestore.rules`).
Os ecrãs escutam em tempo real e funcionam offline com a cache do Firestore (RNF07).
Os números de emergência (112, SNS 24…) têm cópia local: nunca dependem da rede.

## 4. Ainda por fazer
- Adicionar medicamento por **fotografia** e por **QR/código de barras** (RF09) — exige CameraX + ML Kit.
- **Lembretes de toma e da cirurgia** com som e luz (RF12, RF19) — AlarmManager/notificações.
- Partilhar a lista em imagem/PDF (RF14), vídeos curtos (RF24), backoffice web (RF28-31).
- Validar os textos de exemplo (medicamentos, checklist) com a ULSBE (RNF15).


## Novidades (alarmes, definições, contactos)

- **Alarmes dos remédios** (`reminders/`): cada hora de toma é um alarme exato (`AlarmManager.setAlarmClock`).
  A notificação tem «Já tomei» e «Adiar X min»; sem resposta, volta a tocar de X em X minutos (10 por defeito)
  até carregar em «Já tomei». Os alarmes ficam guardados no telemóvel e são repostos após reiniciar.
  Em Android 13+ a app pede autorização de notificações.
- **Adicionar remédio** em 3 passos: qual (lista de remédios comuns + pesquisa) → quando (1/2/3 vezes por dia,
  *de X em X horas*, só quando preciso, horas à escolha) → confirmar (com alarme ligado/desligado).
- **Definições**: tamanho da letra, tema claro/escuro, velocidade da voz, alarmes e adiar, conta.
  O idioma está só em português (traduzir exige mover todos os textos para `strings.xml`).
- **Ajuda**: 112, bombeiros, PSP, GNR, INEM, CIAV (intoxicações: 800 250 250), SNS 24, Linha do Medicamento,
  144, APAV, violência doméstica, SOS Voz Amiga. **Validar todos os números com a ULSBE antes de publicar.**
- **Resiliência**: perguntas, serviços, checklist, catálogo e contactos vêm também dentro da app
  (`ContentSeeder`), por isso os ecrãs nunca ficam vazios. O Firestore só acrescenta/atualiza por `id`.
- Se «Os meus remédios» mostrar erro, a mensagem diz a causa real. O mais comum é **não ter publicado
  as regras** (`firebase/firestore.rules`) ou **não ter criado a base de dados Firestore** na consola Firebase.

## Configurar a base de dados de uma vez (opcional, com Firebase CLI)

```
npm install -g firebase-tools
firebase login
firebase use --add          # escolher o projeto Vita Care
firebase deploy --only firestore
```
Isto publica as regras (`firebase/firestore.rules`). Não são precisos índices: todas as consultas são simples.
O conteúdo inicial (perguntas, contactos, serviços, checklist, catálogo) é carregado pela app no primeiro arranque
com sessão iniciada, assim que as regras permitirem escrever.
