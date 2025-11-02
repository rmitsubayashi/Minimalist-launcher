package com.minimalistlauncher.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.minimalistlauncher.data.RoomDatabaseImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Singleton
    @Provides
    fun provideRoomDatabase(
        @ApplicationContext context: Context
    ): RoomDatabaseImpl = Room.databaseBuilder(context, RoomDatabaseImpl::class.java, RoomDatabaseImpl.DATABASE_NAME).build()

    @Singleton
    @Provides
    fun provideAppListDao(db: RoomDatabaseImpl) = db.getAppListDao()

    @Singleton
    @Provides
    fun provideHiddenAppDao(db: RoomDatabaseImpl) = db.getHiddenAppDao()

    val Context.datastore: DataStore<Preferences> by preferencesDataStore("com.minimalistlauncher.preferences")

    @Singleton
    @Provides
    fun providePreferenceDatastore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.datastore
}