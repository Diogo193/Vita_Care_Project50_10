package pt.upca.vita_care_project5010.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import pt.upca.vita_care_project5010.data.model.Converters
import pt.upca.vita_care_project5010.data.model.Medication
import pt.upca.vita_care_project5010.data.model.MedicationDao
import pt.upca.vita_care_project5010.data.model.Question
import pt.upca.vita_care_project5010.data.model.QuestionDao
import pt.upca.vita_care_project5010.data.model.UserMed
import pt.upca.vita_care_project5010.data.model.UserMedDao

@Database(
    entities = [Medication::class, UserMed::class, Question::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicationDao(): MedicationDao
    abstract fun userMedDao(): UserMedDao
    abstract fun questionDao(): QuestionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "database-vita-care"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
