package com.ifixpedia.app.di

import android.content.Context
import androidx.room.Room
import com.ifixpedia.app.data.local.AppLocalDao
import com.ifixpedia.app.data.local.IFixPediaDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalDatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): IFixPediaDatabase =
        Room.databaseBuilder(
            context,
            IFixPediaDatabase::class.java,
            "ifixpedia_local.db"
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideAppLocalDao(db: IFixPediaDatabase): AppLocalDao = db.appLocalDao()
}
