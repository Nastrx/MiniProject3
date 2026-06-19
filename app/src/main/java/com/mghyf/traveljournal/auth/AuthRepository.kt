package com.mghyf.traveljournal.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.mghyf.traveljournal.R
import com.mghyf.traveljournal.model.AppUser
import com.mghyf.traveljournal.model.SupabaseSession
import com.mghyf.traveljournal.network.IdTokenRequest
import com.mghyf.traveljournal.network.SupabaseApiService
import com.mghyf.traveljournal.preferences.UserPreferencesRepository

class AuthRepository(
    private val preferencesRepository: UserPreferencesRepository,
    private val credentialManager: CredentialManager,
    private val supabaseApi: SupabaseApiService,
    private val supabaseKey: String
) {
    suspend fun signIn(context: Context): AppUser {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .setServerClientId(context.getString(R.string.default_web_client_id))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = try {
            credentialManager.getCredential(context, request)
        } catch (_: NoCredentialException) {
            error("Akun Google tidak tersedia. Tambahkan akun Google di perangkat dan pastikan Google Play Services aktif.")
        } catch (error: GetCredentialException) {
            error("Login Google ditolak. Periksa koneksi, Google Play Services, serta OAuth package dan SHA-1 aplikasi.")
        }
        val credentialData = when (val credential = result.credential) {
            is CustomCredential -> credential.data
            else -> error("Credential Google tidak valid.")
        }
        val credential = GoogleIdTokenCredential.createFrom(credentialData)
        val user = AppUser(
            name = credential.displayName ?: credential.id,
            email = credential.id,
            photoUrl = credential.profilePictureUri?.toString()
        )
        preferencesRepository.saveUser(user)
        return user
    }

    suspend fun signOut() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
        preferencesRepository.clearUser()
    }

    suspend fun saveGoogleUser(name: String?, email: String?, photoUrl: String?, idToken: String?) {
        val validEmail = email?.takeIf { it.isNotBlank() }
            ?: error("Email akun Google tidak tersedia.")
        val validIdToken = idToken?.takeIf { it.isNotBlank() }
            ?: error("Token Google tidak tersedia.")
        val response = supabaseApi.signInWithGoogle(supabaseKey, IdTokenRequest(idToken = validIdToken))
        val auth = response.body()
        if (!response.isSuccessful || auth == null) {
            error("Supabase menolak login Google (${response.code()}). Aktifkan provider Google di Supabase.")
        }
        preferencesRepository.saveSession(
            SupabaseSession(auth.accessToken, auth.refreshToken, auth.user.id)
        )
        preferencesRepository.saveUser(
            AppUser(
                name = name?.takeIf { it.isNotBlank() } ?: validEmail,
                email = validEmail,
                photoUrl = photoUrl
            )
        )
    }
}
