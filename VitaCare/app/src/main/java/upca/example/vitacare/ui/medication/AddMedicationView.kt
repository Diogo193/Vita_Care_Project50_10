package upca.example.vitacare.ui.medication

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import upca.example.vitacare.formatHorario
import upca.example.vitacare.hourText
import upca.example.vitacare.models.Medicamento
import upca.example.vitacare.reminders.ReminderScheduler
import upca.example.vitacare.toMinutesOfDay
import upca.example.vitacare.ui.components.InfoBanner
import upca.example.vitacare.ui.components.Tone
import upca.example.vitacare.ui.components.bounceClick

private val formas = listOf("Comprimido", "Cápsula", "Xarope", "Gotas", "Injeção", "Pomada")
private val intervalos = listOf(4, 6, 8, 12)

/** Que parte do relógio está aberta: nada, juntar hora, mudar uma hora, ou mudar a 1.ª toma. */
private enum class TimeTarget { None, Add, Edit, Start }

@Composable
fun AddMedicationView(
    modifier: Modifier = Modifier,
    navController: NavController
) {
    val viewModel: AddMedicationViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val focus = LocalFocusManager.current

    LaunchedEffect(Unit) { viewModel.loadCatalog() }

    // O botão "voltar" do telemóvel recua um passo antes de sair do assistente.
    BackHandler(enabled = uiState.step > 0) { viewModel.back() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Cabeçalho: passo X de 3 com barra de progresso animada
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            val progress by animateFloatAsState((uiState.step + 1) / 3f, tween(400), label = "wizardProgress")
            Text(
                "Passo ${uiState.step + 1} de 3",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .heightIn(min = 8.dp)
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = uiState.step,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                label = "wizardStep"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (step) {
                        0 -> StepWhich(uiState, viewModel) { focus.clearFocus() }
                        1 -> StepWhen(uiState, viewModel)
                        else -> StepConfirm(uiState, viewModel)
                    }
                }
            }
        }

        // Botões fixos em baixo
        Surface(tonalElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedVisibility(visible = uiState.error != null) {
                    InfoBanner("⚠️", uiState.error.orEmpty(), null, tone = Tone.Danger)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uiState.step > 0) {
                        OutlinedButton(
                            onClick = viewModel::back,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 60.dp)
                        ) { Text("Voltar", style = MaterialTheme.typography.titleMedium) }
                    }
                    Button(
                        onClick = {
                            focus.clearFocus()
                            if (uiState.step < 2) viewModel.next()
                            else viewModel.save { navController.popBackStack() }
                        },
                        enabled = !uiState.isSaving,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(if (uiState.step > 0) 1.4f else 1f)
                            .heightIn(min = 60.dp)
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 3.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                if (uiState.step < 2) "Continuar" else "Guardar remédio",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

// ================================================================ Passo 1

@Composable
private fun StepWhich(s: AddMedicationViewState, vm: AddMedicationViewModel, onPicked: () -> Unit) {
    var showDetails by rememberSaveable { mutableStateOf(false) }

    Text("Qual é o remédio?", style = MaterialTheme.typography.headlineMedium)
    InfoBanner(
        emoji = "💡",
        title = "Como encontrar o nome",
        text = "Olhe para a caixa: o nome está escrito em letras grandes. " +
            "Escreva só as primeiras letras e toque no remédio certo na lista. " +
            "Se não aparecer, escreva o nome à mesma.",
        tone = Tone.Info
    )

    OutlinedTextField(
        value = s.nome,
        onValueChange = vm::editNome,
        label = { Text("Nome do remédio") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (s.nome.isNotEmpty()) TextButton(onClick = { vm.editNome("") }) { Text("Limpar") }
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.fillMaxWidth()
    )

    if (s.sugestoes.isNotEmpty()) {
        Text(
            if (s.nome.trim().length < 2) "Remédios mais comuns (toque para escolher):" else "Toque para escolher:",
            style = MaterialTheme.typography.titleMedium
        )
        s.sugestoes.forEach { med ->
            SuggestionRow(med) {
                vm.pick(med)
                onPicked()
            }
        }
    } else if (s.nome.trim().length >= 2 && s.principioAtivo.isEmpty()) {
        Text(
            "Não encontrei esse nome na lista. Não faz mal: toque em «Continuar» e eu guardo o que escreveu.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (s.principioAtivo.isNotEmpty() || s.paraQueServe.isNotEmpty()) {
        InfoBanner(
            emoji = "✅",
            title = "Escolheu: ${s.nome}",
            text = listOf(s.principioAtivo, s.dosagem).filter { it.isNotBlank() }.joinToString(" · ").ifEmpty { null },
            tone = Tone.Success
        )
    }

    TextButton(onClick = { showDetails = !showDetails }) {
        Text(
            if (showDetails) "Esconder detalhes" else "Mais detalhes (opcional)",
            style = MaterialTheme.typography.titleMedium
        )
    }
    AnimatedVisibility(
        visible = showDetails,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = s.principioAtivo,
                onValueChange = vm::editPrincipioAtivo,
                label = { Text("Substância ativa (vem na caixa)") },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = s.dosagem,
                onValueChange = vm::editDosagem,
                label = { Text("Dose (ex.: 500 mg)") },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(formas) { forma ->
                    FilterChip(
                        selected = s.forma == forma,
                        onClick = { vm.setForma(forma) },
                        label = { Text(forma, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            OutlinedTextField(
                value = s.paraQueServe,
                onValueChange = vm::editParaQueServe,
                label = { Text("Para que serve") },
                minLines = 2,
                textStyle = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = s.comoTomar,
                onValueChange = vm::editComoTomar,
                label = { Text("Como tomar") },
                minLines = 2,
                textStyle = MaterialTheme.typography.bodyLarge,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ================================================================ Passo 2

private data class FreqOption(val value: Frequencia, val emoji: String, val title: String, val subtitle: String)

private val freqOptions = listOf(
    FreqOption(Frequencia.UMA, "🌅", "1 vez por dia", "De manhã"),
    FreqOption(Frequencia.DUAS, "🌗", "2 vezes por dia", "De manhã e à noite"),
    FreqOption(Frequencia.TRES, "🕑", "3 vezes por dia", "Manhã, tarde e noite"),
    FreqOption(Frequencia.INTERVALO, "⏱️", "De X em X horas", "Por exemplo, de 8 em 8 horas"),
    FreqOption(Frequencia.NECESSIDADE, "🤒", "Só quando preciso", "Sem alarme"),
    FreqOption(Frequencia.MANUAL, "✏️", "Escolher as horas", "Eu decido as horas")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepWhen(s: AddMedicationViewState, vm: AddMedicationViewModel) {
    var dialog by remember { mutableStateOf(TimeTarget.None) }
    var editing by remember { mutableStateOf("") }

    Text("Quando toma este remédio?", style = MaterialTheme.typography.headlineMedium)
    Text(
        "Escolha a opção que o médico lhe disse. Depois pode mudar as horas.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    freqOptions.forEach { opt ->
        FreqCard(opt, selected = s.frequencia == opt.value) { vm.setFrequencia(opt.value) }
    }

    // "De X em X horas": quanto tempo e a que horas começa
    AnimatedVisibility(
        visible = s.frequencia == Frequencia.INTERVALO,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("De quantas em quantas horas?", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    intervalos.forEach { h ->
                        FilterChip(
                            selected = s.intervalo == h,
                            onClick = { vm.setIntervalo(h) },
                            label = { Text("$h em $h horas", style = MaterialTheme.typography.titleMedium) },
                            modifier = Modifier.heightIn(min = 52.dp)
                        )
                    }
                }
                Text("A que horas toma a primeira?", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = { dialog = TimeTarget.Start },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.heightIn(min = 52.dp)
                ) { Text("🕗  ${s.inicio}  (mudar)", style = MaterialTheme.typography.titleMedium) }
            }
        }
    }

    // As horas resultantes: tocar numa hora muda-a
    AnimatedVisibility(
        visible = s.frequencia != null && s.frequencia != Frequencia.NECESSIDADE,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Vai tomar às:", style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                s.horas.forEach { h ->
                    AssistChip(
                        onClick = { editing = h; dialog = TimeTarget.Edit },
                        label = { Text(h, style = MaterialTheme.typography.titleMedium) },
                        modifier = Modifier.heightIn(min = 52.dp)
                    )
                }
                AssistChip(
                    onClick = { dialog = TimeTarget.Add },
                    label = { Text("Juntar hora", style = MaterialTheme.typography.titleMedium) },
                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.heightIn(min = 52.dp)
                )
            }
            if (s.horas.isNotEmpty()) {
                Text(
                    "Toque numa hora para a mudar. " + formatHorario(s.horas) + ".",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    when (dialog) {
        TimeTarget.None -> Unit
        TimeTarget.Add -> TimeStepperDialog(
            title = "Que hora quer juntar?",
            initial = "12:00",
            onDismiss = { dialog = TimeTarget.None },
            onConfirm = { hora -> dialog = TimeTarget.None; vm.addHora(hora) }
        )
        TimeTarget.Edit -> TimeStepperDialog(
            title = "Mudar a hora",
            initial = editing,
            onDismiss = { dialog = TimeTarget.None },
            onConfirm = { hora -> dialog = TimeTarget.None; vm.replaceHora(editing, hora) },
            onRemove = { dialog = TimeTarget.None; vm.removeHora(editing) }
        )
        TimeTarget.Start -> TimeStepperDialog(
            title = "Hora da primeira toma",
            initial = s.inicio,
            onDismiss = { dialog = TimeTarget.None },
            onConfirm = { hora -> dialog = TimeTarget.None; vm.setInicio(hora) }
        )
    }
}


@Composable
private fun FreqCard(opt: FreqOption, selected: Boolean, onClick: () -> Unit) {
    val container by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        tween(250), label = "freqBg"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClickLabel = opt.title, onClick = onClick)
            .animateContentSize(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 1.dp else 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(opt.emoji, style = MaterialTheme.typography.headlineMedium)
            Column(Modifier.weight(1f)) {
                Text(opt.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(opt.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = "Escolhido", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

// ================================================================ Passo 3

@Composable
private fun StepConfirm(s: AddMedicationViewState, vm: AddMedicationViewModel) {
    val context = LocalContext.current
    val notificationsOff = !ReminderScheduler.canNotify(context)

    Text("Está tudo certo?", style = MaterialTheme.typography.headlineMedium)

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("💊 ${s.nome.trim()}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            val sub = listOf(s.principioAtivo, s.dosagem, s.forma).filter { it.isNotBlank() }.joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(sub, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text(
                "⏰ " + vm.horarioTexto(s),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }

    if (s.horas.isNotEmpty()) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = if (s.lembrete) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .toggleable(value = s.lembrete, role = Role.Switch, onValueChange = vm::setLembrete)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text("🔔 Alarme no telemóvel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Toca à hora certa. Pode dizer «Já tomei» ou adiar 10 minutos. " +
                            "Se não responder, volta a tocar até dizer que tomou.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Switch(checked = s.lembrete, onCheckedChange = null)
            }
        }
        if (s.lembrete && notificationsOff) {
            InfoBanner(
                emoji = "🔕",
                title = "As notificações estão desligadas",
                text = "Sem elas o alarme não toca. Toque no botão para as ligar.",
                tone = Tone.Warning
            )
            OutlinedButton(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    )
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) { Text("Ligar notificações", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

// ================================================================ Componentes

@Composable
private fun SuggestionRow(med: Medicamento, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClickLabel = "Escolher ${med.nome.orEmpty()}", onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(med.nome.orEmpty(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(
                med.paraQueServe.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 2
            )
        }
    }
}

/** Seletor de hora com botões grandes (mais fácil com tremor do que o relógio do Material). */
@Composable
private fun TimeStepperDialog(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onRemove: (() -> Unit)? = null
) {
    val start = initial.toMinutesOfDay() ?: (8 * 60)
    var hour by remember { mutableIntStateOf(start / 60) }
    var minute by remember { mutableIntStateOf((start % 60) / 5 * 5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Stepper("%02d".format(hour), { hour = (hour + 1) % 24 }, { hour = (hour + 23) % 24 })
                Text(":", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(horizontal = 10.dp))
                Stepper("%02d".format(minute), { minute = (minute + 5) % 60 }, { minute = (minute + 55) % 60 })
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(hourText(hour, minute)) }) { Text("Confirmar", style = MaterialTheme.typography.titleMedium) }
        },
        dismissButton = {
            Row {
                if (onRemove != null) {
                    TextButton(onClick = onRemove) {
                        Text("Tirar", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancelar", style = MaterialTheme.typography.titleMedium) }
            }
        }
    )
}

@Composable
private fun Stepper(value: String, onUp: () -> Unit, onDown: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalIconButton(onClick = onUp, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Mais")
        }
        Text(value, style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(vertical = 8.dp))
        FilledTonalIconButton(onClick = onDown, modifier = Modifier.size(56.dp)) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Menos")
        }
    }
}
