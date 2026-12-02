package upca.example.vitacare.ui.login

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import upca.example.vitacare.TAG
import upca.example.vitacare.data.Collections

data class LoginViewState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isRegister: Boolean = false,
    val showPassword: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginViewState())
    val uiState: StateFlow<LoginViewState> = _uiState

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name, error = null)
    }

    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email, error = null)
    }

    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun toggleShowPassword() {
        _uiState.value = _uiState.value.copy(showPassword = !_uiState.value.showPassword)
    }

    fun toggleMode() {
        _uiState.value = _uiState.value.copy(isRegister = !_uiState.value.isRegister, error = null)
    }

    /** Entrar (ou criar conta, conforme o modo do ecrã). */
    fun submit(onSuccess: () -> Unit) {
        val state = _uiState.value
        val email = state.email.trim()
        val password = state.password.trim()

        if (email.isEmpty()) return fail("Preencha o email.")
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return fail("Este email não parece certo. Confirme se está bem escrito.")
        if (password.isEmpty()) return fail("Preencha a palavra-passe.")
        if (state.isRegister && password.length < 6) return fail("A palavra-passe precisa de pelo menos 6 letras ou números.")

        _uiState.value = state.copy(isLoading = true, error = null)
        val auth = Firebase.auth

        if (state.isRegister) {
            val name = state.name.trim()
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "createUser:success")
                        val user = auth.currentUser
                        saveUserDoc(name.ifEmpty { null }, email)
                        if (name.isNotEmpty() && user != null) {
                            // Só entra depois de o nome ficar no perfil, para aparecer logo no ecrã inicial.
                            user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name).build())
                                .addOnCompleteListener { finish(onSuccess) }
                        } else {
                            finish(onSuccess)
                        }
                    } else {
                        Log.w(TAG, "createUser:failure", task.exception)
                        fail(messageFor(task.exception))
                    }
                }
        } else {
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "signInWithEmail:success")
                        val user = auth.currentUser
                        saveUserDoc(user?.displayName, user?.email)
                        finish(onSuccess)
                    } else {
                        Log.w(TAG, "signInWithEmail:failure", task.exception)
                        fail(messageFor(task.exception))
                    }
                }
        }
    }

    /** Para quem não quer criar conta: entra com uma conta anónima (os dados ficam ligados a este telemóvel). */
    fun continueWithoutAccount(onSuccess: () -> Unit) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        Firebase.auth.signInAnonymously()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "signInAnonymously:success")
                    saveUserDoc(null, null)
                    finish(onSuccess)
                } else {
                    Log.w(TAG, "signInAnonymously:failure", task.exception)
                    fail(messageFor(task.exception))
                }
            }
    }

    /**
     * Cria/atualiza o documento users/{uid}. Usa merge e só os campos conhecidos para NUNCA apagar
     * a data da cirurgia nem as listas já guardadas (um set() com a data de User a null apagava-as).
     */
    private fun saveUserDoc(name: String?, email: String?) {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val data = hashMapOf<String, Any>()
        name?.let { data["name"] = it }
        email?.let { data["email"] = it }
        Firebase.firestore.collection(Collections.USERS)
            .document(uid)
            .set(data, SetOptions.merge())
            .addOnSuccessListener { Log.d(TAG, "users/$uid escrito") }
            .addOnFailureListener { e -> Log.w(TAG, "Erro a escrever users/$uid", e) }
    }

    private fun finish(onSuccess: () -> Unit) {
        _uiState.value = _uiState.value.copy(isLoading = false, password = "")
        onSuccess()
    }

    private fun fail(message: String) {
        _uiState.value = _uiState.value.copy(isLoading = false, error = message)
    }

    private fun messageFor(e: Exception?): String = when (e) {
        is FirebaseNetworkException -> "Sem ligação à internet. Ligue o Wi-Fi ou os dados e tente outra vez."
        is FirebaseAuthWeakPasswordException -> "A palavra-passe é muito fraca. Use pelo menos 6 letras ou números."
        is FirebaseAuthUserCollisionException -> "Já existe uma conta com este email. Toque em «Já tenho conta»."
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> "Email ou palavra-passe errados. Confirme e tente outra vez."
        else -> "Não foi possível entrar. Tente outra vez dentro de instantes."
    }
}
