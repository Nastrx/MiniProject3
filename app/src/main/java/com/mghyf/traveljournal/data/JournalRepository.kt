package com.mghyf.traveljournal.data

import com.mghyf.traveljournal.database.JournalDao
import com.mghyf.traveljournal.database.JournalEntity
import com.mghyf.traveljournal.model.SupabaseSession
import com.mghyf.traveljournal.network.RemoteJournal
import com.mghyf.traveljournal.network.SupabaseApiService
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class JournalRepository(
    private val journalDao: JournalDao,
    private val api: SupabaseApiService,
    private val apiKey: String
) {
    fun getJournal(email: String): Flow<List<JournalEntity>> = journalDao.getByUser(email)

    suspend fun refresh(session: SupabaseSession, email: String) {
        val response = api.getJournals(apiKey, session.bearer())
        val remote = response.body()
        if (!response.isSuccessful || remote == null) {
            throw IOException("Data Supabase gagal dimuat (${response.code()}).")
        }
        journalDao.upsert(remote.map { it.toEntity(email) })
    }

    suspend fun addJournal(
        session: SupabaseSession,
        email: String,
        title: String,
        note: String,
        destination: String,
        imageUri: String?
    ) {
        val body = RemoteJournal(
            userId = session.userId,
            title = title,
            note = note,
            destination = destination,
            imageUrl = imageUri
        )
        val response = api.insertJournal(apiKey, session.bearer(), journal = body)
        val saved = response.body()?.firstOrNull()
        if (!response.isSuccessful || saved?.id == null) {
            throw IOException("Catatan gagal dikirim ke Supabase (${response.code()}).")
        }
        journalDao.insert(saved.toEntity(email, imageUri))
    }

    suspend fun updateJournal(session: SupabaseSession, item: JournalEntity) {
        val remoteId = item.remoteId ?: throw IOException("ID Supabase catatan tidak tersedia.")
        val response = api.updateJournal(
            apiKey,
            session.bearer(),
            id = "eq.$remoteId",
            journal = mapOf(
                "title" to item.title,
                "note" to item.note,
                "destination" to item.destination,
                "image_url" to item.localImageUri
            )
        )
        if (!response.isSuccessful) throw IOException("Catatan gagal diperbarui (${response.code()}).")
        journalDao.update(item.copy(isSynced = true, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteJournal(session: SupabaseSession, item: JournalEntity) {
        val remoteId = item.remoteId ?: throw IOException("ID Supabase catatan tidak tersedia.")
        val response = api.deleteJournal(apiKey, session.bearer(), id = "eq.$remoteId")
        if (!response.isSuccessful) throw IOException("Catatan gagal dihapus (${response.code()}).")
        journalDao.delete(item)
    }

    private fun SupabaseSession.bearer() = "Bearer $accessToken"

    private fun RemoteJournal.toEntity(email: String, localImage: String? = imageUrl) = JournalEntity(
        remoteId = id,
        userEmail = email,
        title = title,
        note = note,
        destination = destination,
        localImageUri = localImage,
        isSynced = true,
        updatedAt = System.currentTimeMillis()
    )
}
