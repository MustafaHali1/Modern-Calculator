package com.example.calculator.di

import android.content.Context
import androidx.room.Room
import com.example.calculator.data.local.AppDatabase
import com.example.calculator.data.local.CalculationDao
import com.example.calculator.data.repository.HistoryRepositoryImpl
import com.example.calculator.domain.repository.HistoryRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "calculator_db"
        ).build()
    }

    @Provides
    fun provideCalculationDao(database: AppDatabase): CalculationDao {
        return database.calculationDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(
        historyRepositoryImpl: HistoryRepositoryImpl
    ): HistoryRepository
}