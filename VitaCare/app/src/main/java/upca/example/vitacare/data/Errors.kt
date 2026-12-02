package upca.example.vitacare.data

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Traduz o erro do Firestore para uma frase que se perceba. Estar "sem internet" quase nunca é o
 * problema (o Firestore funciona offline com a cache); o mais comum é a base de dados não estar
 * criada ou as regras de segurança não estarem publicadas.
 */
fun Throwable.friendlyMessage(): String {
    val code = (this as? FirebaseFirestoreException)?.code
    return when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "A base de dados recusou o acesso, por isso nada fica guardado. Falta publicar as regras: " +
                "Firebase > Firestore Database > Regras > colar o ficheiro firebase/firestore.rules > Publicar."
        FirebaseFirestoreException.Code.UNAUTHENTICATED ->
            "A sessão expirou. Saia e volte a entrar."
        FirebaseFirestoreException.Code.NOT_FOUND,
        FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
            "A base de dados do Firebase ainda não foi criada (Firestore Database > Criar base de dados)."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Sem ligação ao servidor neste momento. Os seus dados voltam quando houver internet."
        else -> "Ocorreu um erro inesperado: ${localizedMessage ?: javaClass.simpleName}"
    }
}

/** Junta duas listas por id; em caso de repetição fica o item da segunda lista. */
fun <T> mergeById(first: List<T>, second: List<T>, idOf: (T) -> String?): List<T> {
    val map = LinkedHashMap<String, T>()
    (first + second).forEachIndexed { i, item -> map[idOf(item) ?: "#$i"] = item }
    return map.values.toList()
}

/** Avisos curtos para o utilizador (a MainActivity mostra-os num Toast). */
object AppMessages {
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()
    fun show(text: String) { _events.tryEmit(text) }
}

/** Escritas no Firestore não esperam pela rede, mas se o servidor as recusar o utilizador tem de saber. */
fun <T> Task<T>.reportFailure(what: String = "guardar"): Task<T> =
    addOnFailureListener { e -> AppMessages.show("Não foi possível $what. ${e.friendlyMessage()}") }
