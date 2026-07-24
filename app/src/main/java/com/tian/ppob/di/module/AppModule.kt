package com.tian.ppob.di.module

import android.content.Context
import androidx.room.Room
import com.tian.ppob.data.db.ShoppingDao
import com.tian.ppob.data.db.ShoppingDatabase
import com.tian.ppob.data.repository.ShoppingRepository
import com.tian.ppob.data.viewModel.ShoppingViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Provides
    @Singleton
    fun providesDatabase(
        @ApplicationContext app: Context
    ): ShoppingDatabase {
        return Room.databaseBuilder(
            app ,
            ShoppingDatabase::class.java ,
            "ShoppingDatabase.db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun providesDatabaseDao(db:ShoppingDatabase): ShoppingDao = db.getShoppingDao()

}