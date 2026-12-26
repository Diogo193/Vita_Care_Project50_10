package pt.upca.vita_care_project5010.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import pt.upca.vita_care_project5010.data.model.Medication
import pt.upca.vita_care_project5010.data.model.MedicationDao
import pt.upca.vita_care_project5010.data.model.ReminderStatus
import pt.upca.vita_care_project5010.data.model.UserMed
import pt.upca.vita_care_project5010.data.model.UserMedDao
import java.util.Calendar
import javax.inject.Inject

class MedRepository @Inject constructor(
    private val medicationDao: MedicationDao,
    private val userMedDao: UserMedDao,
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val context: Context
) {
    fun fetchUserMeds(): Flow<ResultWrapper<List<UserMed>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            userMedDao.getAll().collect { meds ->
                checkAndResetTakenStatus(meds)
                emit(ResultWrapper.Success(meds))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao carregar medicamentos do utente"))
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun checkAndResetTakenStatus(meds: List<UserMed>) {
        val todayCal = Calendar.getInstance()
        for (med in meds) {
            if (med.reminderStatus == ReminderStatus.TAKEN && med.lastTakenAt != null) {
                val takenCal = Calendar.getInstance().apply { timeInMillis = med.lastTakenAt }
                if (todayCal.get(Calendar.DAY_OF_YEAR) != takenCal.get(Calendar.DAY_OF_YEAR) ||
                    todayCal.get(Calendar.YEAR) != takenCal.get(Calendar.YEAR)) {
                    userMedDao.update(med.copy(reminderStatus = ReminderStatus.SCHEDULED))
                }
            }
        }
    }

    fun searchMedications(query: String): Flow<ResultWrapper<List<Medication>>> = flow {
        try {
            emit(ResultWrapper.Loading())
            medicationDao.searchByName(query).collect { emit(ResultWrapper.Success(it)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ResultWrapper.Error(e.localizedMessage ?: "Erro ao pesquisar medicamentos"))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getMedicationById(id: String): Medication? = withContext(Dispatchers.IO) {
        medicationDao.getById(id)
    }

    suspend fun getMedicationByBarcode(barcode: String): Medication? = withContext(Dispatchers.IO) {
        medicationDao.getByBarcode(barcode)
    }

    suspend fun getUserMedById(id: Long): UserMed? = withContext(Dispatchers.IO) {
        userMedDao.getById(id)
    }

    suspend fun getUserMedsByMedication(medicationId: String): List<UserMed> =
        withContext(Dispatchers.IO) {
            userMedDao.getByMedicationId(medicationId)
        }

    suspend fun addUserMed(userMed: UserMed): Long = withContext(Dispatchers.IO) {
        userMedDao.insert(userMed)
    }

    suspend fun updateUserMed(userMed: UserMed) = withContext(Dispatchers.IO) {
        userMedDao.update(userMed)
    }

    suspend fun markTaken(id: Long) = withContext(Dispatchers.IO) {
        val current = userMedDao.getById(id) ?: return@withContext
        val updated = current.copy(
            reminderStatus = ReminderStatus.TAKEN,
            lastTakenAt = System.currentTimeMillis()
        )
        userMedDao.update(updated)
    }

    suspend fun snoozeUserMed(id: Long, minutes: Int = 10) = withContext(Dispatchers.IO) {
        val current = userMedDao.getById(id) ?: return@withContext
        val postponedUntil = System.currentTimeMillis() + (minutes * 60 * 1000)
        val updated = current.copy(
            reminderStatus = ReminderStatus.POSTPONED,
            postponedUntilAt = postponedUntil
        )
        userMedDao.update(updated)
    }

    suspend fun removeUserMed(id: Long) = withContext(Dispatchers.IO) {
        userMedDao.deleteById(id)
    }

    suspend fun findDuplicateIngredient(medication: Medication): String? = withContext(Dispatchers.IO) {
        val userMeds = userMedDao.getByMedicationId(medication.id)
        if (userMeds.isNotEmpty()) return@withContext null

        var duplicate: String? = null
        val currentList = userMedDao.getAll().first()
        for (userMed in currentList) {
            if (userMed.medicationId != medication.id) {
                val common = userMed.ingredients.intersect(medication.ingredients.toSet())
                if (common.isNotEmpty()) {
                    duplicate = common.first()
                    break
                }
            }
        }
        duplicate
    }

    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.assets.open("medications.json").bufferedReader().use { it.readText() }
            val savedVersion = settingsRepository.getMedicationDbVersion()

            var fileVersion = 1
            lateinit var jsonArray: JSONArray

            try {
                val jsonObject = JSONObject(jsonString)
                fileVersion = jsonObject.optInt("version", 1)
                jsonArray = jsonObject.getJSONArray("medications")
            } catch (ex: Exception) {
                jsonArray = JSONArray(jsonString)
            }

            if (medicationDao.getCount() == 0 || fileVersion > savedVersion) {
                val medications = mutableListOf<Medication>()
                for (i in 0 until jsonArray.length()) {
                    val jsonObject = jsonArray.getJSONObject(i)
                    medications.add(Medication.fromJson(jsonObject))
                }
                medicationDao.insertAll(medications)
                settingsRepository.updateMedicationDbVersion(fileVersion)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}