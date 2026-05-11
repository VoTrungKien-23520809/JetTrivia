package com.kienvo.jettrivia.di

import android.content.Context
import androidx.room.Room
import com.kienvo.jettrivia.data.local.GameStateDao
import com.kienvo.jettrivia.data.local.TriviaDatabase
import com.kienvo.jettrivia.data.local.UserDao
import com.kienvo.jettrivia.network.QuestionApi
import com.kienvo.jettrivia.repository.QuestionRepository
import com.kienvo.jettrivia.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideQuestionRepository(api: QuestionApi) = QuestionRepository(api)


    @Singleton
    @Provides
    fun provideQuestionApi(): QuestionApi {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuestionApi::class.java)
    }

    @Singleton
    @Provides
    fun provideTriviaDatabase(@ApplicationContext context: Context): TriviaDatabase {
        return Room.databaseBuilder(
            context,
            TriviaDatabase::class.java,
            "trivia_database"
        ).fallbackToDestructiveMigration()
         .build()
    }

    @Singleton
    @Provides
    fun provideGameStateDao(database: TriviaDatabase): GameStateDao = database.gameStateDao()

    @Singleton
    @Provides
    fun provideUserDao(database: TriviaDatabase): UserDao = database.userDao()
}