package com.ozbound.app.di

import android.content.Context
import androidx.room.Room
import com.ozbound.app.data.local.room.JobDao
import com.ozbound.app.data.local.room.OzBoundDatabase
import com.ozbound.app.data.local.room.InterviewPrepDao
import com.ozbound.app.data.local.room.ReferralDao
import com.ozbound.app.data.local.room.ReminderDao
import com.ozbound.app.data.local.room.CompanyNoteDao
import com.ozbound.app.data.local.room.SyncQueueDao
import com.ozbound.app.data.local.room.SettlingChecklistDao
import com.ozbound.app.data.repository.CompanyNoteRepositoryImpl
import com.ozbound.app.data.repository.InterviewPrepRepositoryImpl
import com.ozbound.app.data.repository.JobRepositoryImpl
import com.ozbound.app.data.repository.ReferralRepositoryImpl
import com.ozbound.app.data.repository.ReminderRepositoryImpl
import com.ozbound.app.data.repository.SettlingChecklistRepositoryImpl
import com.ozbound.app.domain.repository.CompanyNoteRepository
import com.ozbound.app.domain.repository.InterviewPrepRepository
import com.ozbound.app.domain.repository.JobRepository
import com.ozbound.app.domain.repository.ReferralRepository
import com.ozbound.app.domain.repository.ReminderRepository
import com.ozbound.app.domain.repository.SettlingChecklistRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): OzBoundDatabase {
        return Room.databaseBuilder(
            context,
            OzBoundDatabase::class.java,
            "ozbound.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideJobDao(database: OzBoundDatabase): JobDao = database.jobDao()

    @Provides
    fun provideReferralDao(database: OzBoundDatabase): ReferralDao = database.referralDao()

    @Provides
    fun provideReminderDao(database: OzBoundDatabase): ReminderDao = database.reminderDao()

    @Provides
    fun provideInterviewPrepDao(database: OzBoundDatabase): InterviewPrepDao = database.interviewPrepDao()

    @Provides
    fun provideCompanyNoteDao(database: OzBoundDatabase): CompanyNoteDao = database.companyNoteDao()

    @Provides
    fun provideSyncQueueDao(database: OzBoundDatabase): SyncQueueDao = database.syncQueueDao()

    @Provides
    fun provideSettlingChecklistDao(database: OzBoundDatabase): SettlingChecklistDao = database.settlingChecklistDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindJobRepository(impl: JobRepositoryImpl): JobRepository

    @Binds
    abstract fun bindReferralRepository(impl: ReferralRepositoryImpl): ReferralRepository

    @Binds
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    abstract fun bindInterviewPrepRepository(impl: InterviewPrepRepositoryImpl): InterviewPrepRepository

    @Binds
    abstract fun bindCompanyNoteRepository(impl: CompanyNoteRepositoryImpl): CompanyNoteRepository

    @Binds
    abstract fun bindSettlingChecklistRepository(impl: SettlingChecklistRepositoryImpl): SettlingChecklistRepository
}
