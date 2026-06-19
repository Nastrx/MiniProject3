package com.mghyf.traveljournal.data

import android.content.Context
import androidx.credentials.CredentialManager
import com.mghyf.traveljournal.auth.AuthRepository
import com.mghyf.traveljournal.BuildConfig
import com.mghyf.traveljournal.database.JournalDatabase
import com.mghyf.traveljournal.network.TravelApiService
import com.mghyf.traveljournal.network.SupabaseApiService
import com.mghyf.traveljournal.preferences.UserPreferencesRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class AppContainer(context: Context) {
    private val database = JournalDatabase.getDatabase(context)

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val travelApiService: TravelApiService = retrofit.create(TravelApiService::class.java)
    private val supabaseRetrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.SUPABASE_URL)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
    val supabaseApiService: SupabaseApiService = supabaseRetrofit.create(SupabaseApiService::class.java)
    val journalRepository = JournalRepository(database.journalDao(), supabaseApiService, BuildConfig.SUPABASE_KEY)
    val preferencesRepository = UserPreferencesRepository(context)
    val authRepository = AuthRepository(
        preferencesRepository = preferencesRepository,
        credentialManager = CredentialManager.create(context),
        supabaseApi = supabaseApiService,
        supabaseKey = BuildConfig.SUPABASE_KEY
    )
}
