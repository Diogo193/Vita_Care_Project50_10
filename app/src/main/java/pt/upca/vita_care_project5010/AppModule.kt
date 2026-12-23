package pt.upca.vita_care_project5010

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import pt.upca.vita_care_project5010.data.local.AppDatabase
import pt.upca.vita_care_project5010.data.model.MedicationDao
import pt.upca.vita_care_project5010.data.model.QuestionDao
import pt.upca.vita_care_project5010.data.model.UserMedDao
import pt.upca.vita_care_project5010.utils.Speaker
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getInstance(context)

    @Provides
    fun provideMedicationDao(db: AppDatabase): MedicationDao =
        db.medicationDao()

    @Provides
    fun provideUserMedDao(db: AppDatabase): UserMedDao =
        db.userMedDao()

    @Provides
    fun provideQuestionDao(db: AppDatabase): QuestionDao =
        db.questionDao()

    @Provides
    @Singleton
    fun provideSpeaker(@ApplicationContext context: Context): Speaker =
        Speaker(context)
}
