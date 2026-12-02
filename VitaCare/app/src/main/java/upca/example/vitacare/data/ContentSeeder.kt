package upca.example.vitacare.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestore
import upca.example.vitacare.TAG
import upca.example.vitacare.models.CirurgiaItem
import upca.example.vitacare.models.Contacto
import upca.example.vitacare.models.Medicamento
import upca.example.vitacare.models.Pergunta
import upca.example.vitacare.models.Servico

/**
 * Carrega para o Firestore o conteúdo inicial (perguntas, serviços, contactos, checklist e
 * catálogo de medicamentos) quando a coleção "perguntas" está vazia NO SERVIDOR.
 *
 * É a "fase de dados" de desenvolvimento: no produto final este conteúdo é publicado pela ULSBE
 * através do backoffice (RF28/RF29) e esta classe deixa de ser necessária.
 * Os documentos têm IDs fixos, por isso correr o seeder duas vezes não duplica nada.
 *
 * Os textos são de exemplo e têm de ser validados pela ULSBE antes de publicar (RNF15).
 */
object ContentSeeder {

    fun seedIfEmpty() {
        val db = Firebase.firestore
        db.collection(Collections.PERGUNTAS)
            .limit(1)
            .get(Source.SERVER) // só semeia se o servidor confirmar que está vazio
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    Log.d(TAG, "Firestore vazio: a carregar conteúdo inicial")
                    seed()
                }
            }
            .addOnFailureListener { e -> Log.w(TAG, "Seed ignorado (sem ligação?)", e) }
    }

    private fun seed() {
        val db = Firebase.firestore
        val batch = db.batch()

        perguntas.forEach { (id, p) -> batch.set(db.collection(Collections.PERGUNTAS).document(id), p) }
        servicos.forEach { (id, s) -> batch.set(db.collection(Collections.SERVICOS).document(id), s) }
        contactos.forEach { (id, c) -> batch.set(db.collection(Collections.CONTACTOS).document(id), c) }
        checklist.forEach { (id, i) -> batch.set(db.collection(Collections.CHECKLIST_CIRURGIA).document(id), i) }
        catalogo.forEach { (id, m) -> batch.set(db.collection(Collections.CATALOGO).document(id), m) }

        batch.commit()
            .addOnSuccessListener { Log.d(TAG, "Conteúdo inicial carregado") }
            .addOnFailureListener { e -> Log.w(TAG, "Erro a carregar conteúdo inicial", e) }
    }

    // ---------------------------------------------------------------- Perguntas (RF03)
    val perguntas = listOf(
        "p01" to Pergunta(categoria = "Consulta", ordem = 1, texto = "O que significa exatamente o meu diagnóstico, em palavras simples?"),
        "p02" to Pergunta(categoria = "Consulta", ordem = 2, texto = "O que devo fazer em casa se os sintomas continuarem ou piorarem?"),
        "p03" to Pergunta(categoria = "Consulta", ordem = 3, texto = "Quando devo voltar? Preciso de marcar uma nova consulta ou exames?"),
        "p04" to Pergunta(categoria = "Medicação", ordem = 4, texto = "Para que serve este novo medicamento e durante quanto tempo vou tomá-lo?"),
        "p05" to Pergunta(categoria = "Medicação", ordem = 5, texto = "Este novo medicamento substitui algum dos que já tomo em casa?"),
        "p06" to Pergunta(categoria = "Medicação", ordem = 6, texto = "Quais são os efeitos secundários mais comuns e o que faço se os sentir?"),
        "p07" to Pergunta(categoria = "Medicação", ordem = 7, texto = "Posso tomar este medicamento junto com os outros que tomo?"),
        "p08" to Pergunta(categoria = "Cirurgia", ordem = 8, texto = "A que horas tenho de deixar de comer e de beber no dia anterior?"),
        "p09" to Pergunta(categoria = "Cirurgia", ordem = 9, texto = "Tenho de suspender a aspirina ou outro medicamento antes da operação?"),
        "p10" to Pergunta(categoria = "Cirurgia", ordem = 10, texto = "Antes de assinar o consentimento: que riscos tem esta cirurgia e que alternativas existem?"),
        "p11" to Pergunta(categoria = "Cirurgia", ordem = 11, texto = "Depois da operação, vou precisar de ajuda de outra pessoa para os curativos?"),
        // Exames
        "p12" to Pergunta(categoria = "Exames", ordem = 12, texto = "Para que serve este exame e como me devo preparar?"),
        "p13" to Pergunta(categoria = "Exames", ordem = 13, texto = "Preciso de estar em jejum ou de parar algum medicamento antes do exame?"),
        "p14" to Pergunta(categoria = "Exames", ordem = 14, texto = "Quando vou saber o resultado e quem mo vai explicar?"),
        // Em casa
        "p15" to Pergunta(categoria = "Em casa", ordem = 15, texto = "Que sinais de alarme me devem fazer ligar para o SNS 24 ou ir à urgência?"),
        "p16" to Pergunta(categoria = "Em casa", ordem = 16, texto = "Preciso de uma alimentação especial ou há alimentos que devo evitar?"),
        "p17" to Pergunta(categoria = "Em casa", ordem = 17, texto = "A partir de quando posso conduzir, trabalhar ou fazer exercício?"),
        // Mais
        "p18" to Pergunta(categoria = "Medicação", ordem = 18, texto = "O que devo fazer se me esquecer de tomar uma dose?"),
        "p19" to Pergunta(categoria = "Medicação", ordem = 19, texto = "Posso tomar chás, vitaminas ou medicamentos sem receita junto com estes?"),
        "p20" to Pergunta(categoria = "Consulta", ordem = 20, texto = "Pode escrever ou repetir mais devagar o que tenho de fazer?")
    )

    // ---------------------------------------------------------------- Serviços da unidade (RF05, RF06)
    val servicos = listOf(
        "s01" to Servico(
            ordem = 1,
            nome = "Consulta Externa e Exames",
            descricao = "Consultas de várias especialidades médicas e exames complementares de diagnóstico.",
            localizacao = "Piso 1 - Edifício Principal (Barcelos)",
            horario = "Dias úteis das 08:00 às 20:00",
            contacto = "253 809 200",
            telefone = "253809200",
            comoMarcar = "Para marcar ou remarcar uma consulta, ligue para o balcão central. Se não puder ir, desmarque com pelo menos 48 horas de antecedência."
        ),
        "s02" to Servico(
            ordem = 2,
            nome = "Serviço de Urgência",
            descricao = "Atendimento urgente 24 horas por dia.",
            localizacao = "Entrada da Urgência - Campo da República, Barcelos",
            horario = "Aberto 24 horas, todos os dias",
            contacto = "SNS 24: 808 24 24 24",
            telefone = "808242424",
            comoMarcar = "Antes de ir à urgência, ligue primeiro para o SNS 24. Dizem-lhe se precisa de ir e encaminham-no com prioridade."
        ),
        "s03" to Servico(
            ordem = 3,
            nome = "Hospital de Dia e Tratamentos",
            descricao = "Tratamentos que não precisam de ficar internado durante a noite.",
            localizacao = "Piso 2 - Ala Sul",
            horario = "Dias úteis das 08:30 às 17:30",
            contacto = "253 809 250",
            telefone = "253809250",
            comoMarcar = "A marcação é feita diretamente pelo médico especialista depois da sua consulta."
        ),
        "s04" to Servico(
            ordem = 4,
            nome = "Gabinete do Cidadão",
            descricao = "Apoio a dúvidas, direitos e deveres do utente, sugestões ou reclamações.",
            localizacao = "Piso 0 - Entrada Principal",
            horario = "Dias úteis das 09:00 às 16:30",
            contacto = "253 809 220",
            telefone = "253809220",
            comoMarcar = "Atendimento presencial por ordem de chegada ou por telefone."
        )
    )

    // ---------------------------------------------------------------- Contactos (RF07)
    val contactos = listOf(
        "c01" to Contacto(ordem = 1, titulo = "SNS 24", numero = "808 24 24 24", emergencia = false,
            descricao = "Triagem de sintomas antes de ir à urgência. 24 horas por dia."),
        "c02" to Contacto(ordem = 2, titulo = "Emergência Nacional", numero = "112", emergencia = true,
            descricao = "Apenas para perigo de vida ou emergências médicas graves."),
        "c03" to Contacto(ordem = 3, titulo = "Gabinete do Cidadão ULSBE", numero = "253 809 220", emergencia = false,
            descricao = "Apoio a utentes, esclarecimentos e direitos."),
        "c04" to Contacto(ordem = 4, titulo = "Hospital Santa Maria Maior", numero = "253 809 200", emergencia = false,
            descricao = "Linha geral do hospital em Barcelos."),
        "c05" to Contacto(ordem = 5, titulo = "Bombeiros", numero = "112", emergencia = true,
            descricao = "Incêndios, resgates, acidentes e pessoas presas. Em Portugal chamam-se pelo 112."),
        "c06" to Contacto(ordem = 6, titulo = "Polícia (PSP)", numero = "112", emergencia = true,
            descricao = "Roubos, agressões ou ameaças. Ligue 112 e peça a polícia."),
        "c07" to Contacto(ordem = 7, titulo = "Guarda (GNR)", numero = "112", emergencia = true,
            descricao = "Ocorrências fora das cidades e acidentes de estrada. Ligue 112 e peça a GNR."),
        "c08" to Contacto(ordem = 8, titulo = "Ambulância (INEM)", numero = "112", emergencia = true,
            descricao = "Dor forte no peito, desmaio, dificuldade em respirar ou hemorragia."),
        "c09" to Contacto(ordem = 9, titulo = "Intoxicações (CIAV)", numero = "800 250 250", emergencia = true,
            descricao = "Intoxicação alimentar, medicamentos a mais, produtos de limpeza ou plantas. " +
                "Centro de Informação Antivenenos, 24 horas. Se a pessoa estiver inconsciente ou a respirar mal, ligue 112."),
        "c10" to Contacto(ordem = 10, titulo = "Linha do Medicamento (Infarmed)", numero = "800 222 444", emergencia = false,
            descricao = "Dúvidas sobre medicamentos e efeitos secundários."),
        "c11" to Contacto(ordem = 11, titulo = "Emergência Social", numero = "144", emergencia = false,
            descricao = "Apoio social urgente: pessoas em risco, abandonadas ou sem abrigo."),
        "c12" to Contacto(ordem = 12, titulo = "APAV - Apoio à Vítima", numero = "116 006", emergencia = false,
            descricao = "Apoio gratuito e confidencial a vítimas de crime e de violência."),
        "c13" to Contacto(ordem = 13, titulo = "Violência doméstica", numero = "800 202 148", emergencia = false,
            descricao = "Linha gratuita e confidencial de informação a vítimas de violência doméstica."),
        "c14" to Contacto(ordem = 14, titulo = "SOS Voz Amiga", numero = "213 544 545", emergencia = false,
            descricao = "Apoio emocional anónimo para quem se sente sozinho ou em sofrimento.")
    )

    // ---------------------------------------------------------------- Checklist "Vou ser operado" (RF18, RF21-23)
    val checklist = listOf(
        // Antes (em casa)
        "k01" to CirurgiaItem(fase = "Antes", ordem = 1,
            titulo = "Jejum (não comer nem beber)",
            detalhe = "Cumpra a hora de início do jejum que a equipa lhe indicou. Em caso de dúvida, ligue ao serviço de cirurgia."),
        "k02" to CirurgiaItem(fase = "Antes", ordem = 2,
            titulo = "Medicação a suspender",
            detalhe = "Pare só os medicamentos que a equipa lhe disse para parar e na data que lhe indicaram. Pode marcá-los na sua lista de medicação."),
        "k03" to CirurgiaItem(fase = "Antes", ordem = 3,
            titulo = "Banho e higiene",
            detalhe = "Tome banho completo na véspera ou na manhã da cirurgia, como a equipa lhe indicou."),
        "k04" to CirurgiaItem(fase = "Antes", ordem = 4,
            titulo = "Retirar verniz, joias e próteses",
            detalhe = "Retire anéis, brincos, pulseiras, verniz das unhas e próteses removíveis antes de sair de casa."),
        "k05" to CirurgiaItem(fase = "Antes", ordem = 5,
            titulo = "Preparar o que levar e quem o acompanha",
            detalhe = "Documentos, lista de medicação e um acompanhante que o leve a casa depois da cirurgia."),
        "k06" to CirurgiaItem(fase = "Antes", ordem = 6,
            titulo = "Preparar perguntas para o consentimento",
            detalhe = "Antes de assinar, pergunte o que não percebeu. Pode usar as perguntas do separador Perguntas."),
        // No dia
        "k07" to CirurgiaItem(fase = "No Dia", ordem = 7,
            titulo = "Confirmar nome e data na pulseira",
            detalhe = "À chegada, diga o seu nome completo e a data de nascimento e confirme que estão certos na pulseira."),
        "k08" to CirurgiaItem(fase = "No Dia", ordem = 8,
            titulo = "Marcação do local a operar",
            detalhe = "O cirurgião marca a pele no local certo. Confirme se é mesmo esse o local."),
        "k09" to CirurgiaItem(fase = "No Dia", ordem = 9,
            titulo = "O que esperar à chegada",
            detalhe = "Vai ser recebido, vai trocar de roupa e vai esperar pela sua vez. É normal sentir nervosismo: diga à equipa como se sente."),
        // Depois (em casa)
        "k10" to CirurgiaItem(fase = "Depois", ordem = 10,
            titulo = "Manter o penso limpo e seco",
            detalhe = "Não molhe o penso no banho. Troque-o apenas nos dias que a equipa lhe indicou."),
        "k11" to CirurgiaItem(fase = "Depois", ordem = 11,
            titulo = "Repouso e ajuda em casa",
            detalhe = "Descanse e peça ajuda para tarefas pesadas, como lhe indicou a equipa."),
        "k12" to CirurgiaItem(fase = "Depois", ordem = 12,
            titulo = "Sinais de alarme",
            detalhe = "Febre acima de 38 graus, dor muito forte que não passa ou penso com sangue: ligue já ao SNS 24 (808 24 24 24). Em perigo de vida, ligue 112.")
    )

    // ---------------------------------------------------------------- Catálogo de medicamentos (RF09, RF10)
    // Informação geral e simples. A fonte oficial (ex.: INFARMED) está por confirmar com a ULSBE.
    val catalogo = listOf(
        "m01" to Medicamento(nome = "Ben-u-ron 1000 mg", principioAtivo = "Paracetamol", dosagem = "1000 mg", forma = "Comprimido",
            paraQueServe = "Para aliviar dores e baixar a febre.",
            comoTomar = "Tome com um copo de água. Tome só quando tiver dor ou febre e respeite o intervalo que o médico indicou."),
        "m02" to Medicamento(nome = "Paracetamol Generis 500 mg", principioAtivo = "Paracetamol", dosagem = "500 mg", forma = "Comprimido",
            paraQueServe = "Para dores ligeiras e febre.",
            comoTomar = "Tome com água. Não tome junto com outro medicamento que também tenha paracetamol."),
        "m03" to Medicamento(nome = "Metformina 850 mg", principioAtivo = "Metformina", dosagem = "850 mg", forma = "Comprimido",
            paraQueServe = "Para controlar o açúcar no sangue (diabetes).",
            comoTomar = "Tome a meio ou no fim das refeições, com água."),
        "m04" to Medicamento(nome = "Omeprazol 20 mg", principioAtivo = "Omeprazol", dosagem = "20 mg", forma = "Cápsula",
            paraQueServe = "Para proteger o estômago e aliviar a azia.",
            comoTomar = "Engula a cápsula inteira com água, de manhã, em jejum."),
        "m05" to Medicamento(nome = "Aspirina GR 100 mg", principioAtivo = "Ácido acetilsalicílico", dosagem = "100 mg", forma = "Comprimido",
            paraQueServe = "Ajuda o sangue a circular melhor e protege o coração.",
            comoTomar = "Tome depois do almoço, com bastante água. Antes de uma cirurgia, pergunte à equipa se deve parar."),
        "m06" to Medicamento(nome = "Sinvastatina 20 mg", principioAtivo = "Sinvastatina", dosagem = "20 mg", forma = "Comprimido",
            paraQueServe = "Para baixar o colesterol.",
            comoTomar = "Tome ao jantar ou ao deitar, sempre à mesma hora."),
        "m07" to Medicamento(nome = "Atorvastatina 20 mg", principioAtivo = "Atorvastatina", dosagem = "20 mg", forma = "Comprimido",
            paraQueServe = "Para baixar o colesterol.",
            comoTomar = "Tome sempre à mesma hora do dia, com água."),
        "m08" to Medicamento(nome = "Ramipril 5 mg", principioAtivo = "Ramipril", dosagem = "5 mg", forma = "Comprimido",
            paraQueServe = "Para a tensão arterial alta e para proteger o coração.",
            comoTomar = "Tome de manhã, com água, todos os dias à mesma hora."),
        "m09" to Medicamento(nome = "Amlodipina 5 mg", principioAtivo = "Amlodipina", dosagem = "5 mg", forma = "Comprimido",
            paraQueServe = "Para a tensão arterial alta.",
            comoTomar = "Tome todos os dias à mesma hora, com água."),
        "m10" to Medicamento(nome = "Furosemida 40 mg", principioAtivo = "Furosemida", dosagem = "40 mg", forma = "Comprimido",
            paraQueServe = "Ajuda o corpo a eliminar líquidos a mais (inchaço nas pernas, falta de ar).",
            comoTomar = "Tome de manhã, porque vai urinar mais nas horas seguintes."),
        "m11" to Medicamento(nome = "Levotiroxina 50 microgramas", principioAtivo = "Levotiroxina", dosagem = "50 mcg", forma = "Comprimido",
            paraQueServe = "Para a tiroide que trabalha pouco.",
            comoTomar = "Tome em jejum, com água, cerca de meia hora antes do pequeno-almoço."),
        "m12" to Medicamento(nome = "Bisoprolol 5 mg", principioAtivo = "Bisoprolol", dosagem = "5 mg", forma = "Comprimido",
            paraQueServe = "Para a tensão arterial e para o ritmo do coração.",
            comoTomar = "Tome de manhã, com água. Não pare sem falar com o médico.")
    )

    // ---------------------------------------------------------------- Cópia local (a app funciona mesmo sem Firestore)
    val perguntasLocais: List<Pergunta> get() = perguntas.map { (id, p) -> p.copy(id = id) }
    val servicosLocais: List<Servico> get() = servicos.map { (id, v) -> v.copy(id = id) }
    val contactosLocais: List<Contacto> get() = contactos.map { (id, c) -> c.copy(id = id) }
    val checklistLocal: List<CirurgiaItem> get() = checklist.map { (id, c) -> c.copy(id = id) }
    val catalogoLocal: List<Medicamento> get() = catalogo.map { (id, m) -> m.copy(id = id) }
}
