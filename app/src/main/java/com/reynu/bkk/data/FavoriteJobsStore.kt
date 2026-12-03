package com.reynu.bkk.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.favoriteJobsDataStore by preferencesDataStore(name = "favorite_jobs")

/** Menyimpan ringkasan lowongan favorit secara lokal menggunakan Preferences DataStore. */
object FavoriteJobsStore {
    private val favoritesKey = stringPreferencesKey("jobs_json")
    private val gson = Gson()
    private val listType = object : TypeToken<List<Lowongan>>() {}.type

    fun observe(context: Context): Flow<List<Lowongan>> =
        context.applicationContext.favoriteJobsDataStore.data.map { preferences ->
            decode(preferences[favoritesKey])
        }

    suspend fun contains(context: Context, jobId: Int): Boolean =
        observe(context).first().any { it.id == jobId }

    /** Mengembalikan true jika lowongan ditambahkan, false jika dihapus. */
    suspend fun toggle(context: Context, job: Lowongan): Boolean {
        var added = false
        context.applicationContext.favoriteJobsDataStore.edit { preferences ->
            val current = decode(preferences[favoritesKey])
            added = current.none { it.id == job.id }
            val updated = if (added) {
                current + job.toFavoritePreview()
            } else {
                current.filterNot { it.id == job.id }
            }
            preferences[favoritesKey] = gson.toJson(updated, listType)
        }
        return added
    }

    private fun decode(json: String?): List<Lowongan> = runCatching {
        if (json.isNullOrBlank()) emptyList()
        else gson.fromJson<List<Lowongan>>(json, listType).orEmpty()
    }.getOrDefault(emptyList())

    // Detail HTML tidak perlu disimpan; detail akan dimuat ulang dari API saat dibuka.
    private fun Lowongan.toFavoritePreview() = Lowongan(
        id = id,
        slug = slug,
        url = url,
        title = title,
        company = company,
        type = type,
        location = location,
        field = field,
        salaryText = salaryText,
        deadline = deadline,
        isOpen = isOpen,
        imageUrl = imageUrl,
        createdAt = createdAt,
        summary = summary
    )
}
