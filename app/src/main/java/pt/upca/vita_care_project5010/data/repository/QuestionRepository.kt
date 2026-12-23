package pt.upca.vita_care_project5010.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import pt.upca.vita_care_project5010.data.model.Question
import pt.upca.vita_care_project5010.data.model.QuestionDao
import javax.inject.Inject

class QuestionRepository @Inject constructor(
    private val questionDao: QuestionDao
) {
    fun fetchQuestions(): Flow<ResultWrapper<List<Question>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            questionDao.getAll().collect { emit(ResultWrapper.Success(it)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao carregar perguntas"))
        }
    }.flowOn(Dispatchers.IO)

    fun fetchSelectedQuestions(): Flow<ResultWrapper<List<Question>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            questionDao.getSelected().collect { emit(ResultWrapper.Success(it)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao carregar perguntas selecionadas"))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun toggleSelect(id: Long) = withContext(Dispatchers.IO) {
        val questionsList = questionDao.getAll().first()
        val target = questionsList.firstOrNull { it.id == id } ?: return@withContext
        questionDao.update(target.copy(selected = !target.selected))
    }

    suspend fun addQuestion(text: String, category: String = "Geral"): Long = withContext(Dispatchers.IO) {
        questionDao.insert(Question(text = text, selected = true, isCustom = true, category = category))
    }

    suspend fun removeQuestion(id: Long) = withContext(Dispatchers.IO) {
        questionDao.deleteById(id)
    }

    suspend fun seedInitialQuestionsIfNeeded() = withContext(Dispatchers.IO) {
        if (questionDao.getCount() == 0) {
            val initial = listOf(
                Question(text = "Para que serve exatamente este medicamento?", selected = false, isCustom = false, category = "Geral"),
                Question(text = "Como e a que horas devo tomar cada um?", selected = false, isCustom = false, category = "Geral"),
                Question(text = "O que devo fazer se me esquecer de tomar uma dose?", selected = false, isCustom = false, category = "Geral"),
                Question(text = "Quais os efeitos secundários mais frequentes e o que fazer se surgirem?", selected = false, isCustom = false, category = "Geral"),
                Question(text = "Posso tomar estes medicamentos com alimentos ou outros produtos?", selected = false, isCustom = false, category = "Geral")
            )
            questionDao.insertAll(initial)
        }
    }
}
