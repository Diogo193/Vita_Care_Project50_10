package pt.upca.vita_care_project5010.data.model

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey val id: String,
    val name: String,
    val ingredients: List<String>,
    val strength: String = "",
    val pharmaceuticalForm: String = "",
    val purpose: String = "",
    val howToTake: String = "",
    val storage: String = "",
    val disposal: String = "",
    val leafletInfo: String = "",
    val image: String? = null,
    val barcodes: List<String> = emptyList()
) {
    companion object {
        fun fromJson(json: JSONObject): Medication {
            val ingredientsList = mutableListOf<String>()
            val ingredientsArray = json.optJSONArray("ingredients")
            if (ingredientsArray != null) {
                for (i in 0 until ingredientsArray.length()) {
                    ingredientsList.add(ingredientsArray.getString(i))
                }
            }

            val barcodesList = mutableListOf<String>()
            val barcodesArray = json.optJSONArray("barcodes")
            if (barcodesArray != null) {
                for (i in 0 until barcodesArray.length()) {
                    barcodesList.add(barcodesArray.getString(i))
                }
            }

            return Medication(
                id = json.getString("id"),
                name = json.getString("name"),
                ingredients = ingredientsList,
                strength = json.optString("strength", ""),
                pharmaceuticalForm = json.optString("pharmaceuticalForm", ""),
                purpose = json.optString("purpose", ""),
                howToTake = json.optString("howToTake", ""),
                storage = json.optString("storage", ""),
                disposal = json.optString("disposal", ""),
                leafletInfo = json.optString("leafletInfo", ""),
                image = if (json.isNull("image")) null else json.optString("image"),
                barcodes = barcodesList
            )
        }
    }
}

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medications ORDER BY name ASC")
    fun getAll(): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE name LIKE '%' || :query || '%' OR ingredients LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchByName(query: String): Flow<List<Medication>>

    @Query("SELECT * FROM medications WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): Medication?

    @Query("SELECT * FROM medications WHERE barcodes LIKE '%' || :barcode || '%' LIMIT 1")
    suspend fun getByBarcode(barcode: String): Medication?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(medications: List<Medication>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medication: Medication)

    @Query("SELECT COUNT(*) FROM medications")
    suspend fun getCount(): Int
}
