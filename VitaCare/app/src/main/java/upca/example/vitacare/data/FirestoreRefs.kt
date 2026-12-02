package upca.example.vitacare.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.firestore

/**
 * Nomes das coleções do Firestore num só sítio (evita erros de escrita).
 *
 *  Conteúdo da ULSBE (só leitura na app):
 *    perguntas, servicos, contactos, checklistCirurgia, catalogoMedicamentos
 *  Dados do utente (privados):
 *    users/{uid}  e  users/{uid}/medicamentos/{id}
 */
object Collections {
    const val USERS = "users"
    const val MEDICAMENTOS = "medicamentos" // subcoleção de users/{uid}
    const val PERGUNTAS = "perguntas"
    const val SERVICOS = "servicos"
    const val CONTACTOS = "contactos"
    const val CHECKLIST_CIRURGIA = "checklistCirurgia"
    const val CATALOGO = "catalogoMedicamentos"
}

object Refs {
    val uid: String? get() = Firebase.auth.currentUser?.uid

    fun userDoc(uid: String): DocumentReference =
        Firebase.firestore.collection(Collections.USERS).document(uid)

    fun medicamentos(uid: String): CollectionReference =
        userDoc(uid).collection(Collections.MEDICAMENTOS)
}
