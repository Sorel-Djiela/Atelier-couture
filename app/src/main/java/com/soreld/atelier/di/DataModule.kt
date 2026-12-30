package com.soreld.atelier.di

import android.content.Context
import androidx.room.Room
import com.soreld.atelier.data.local.AtelierDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    // Pas de fallbackToDestructiveMigration : un couturier ne doit jamais perdre ses données.
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AtelierDatabase =
        Room.databaseBuilder(context, AtelierDatabase::class.java, "atelier.db").build()

    @Provides
    fun dashboardDao(db: AtelierDatabase) = db.dashboardDao()
}
