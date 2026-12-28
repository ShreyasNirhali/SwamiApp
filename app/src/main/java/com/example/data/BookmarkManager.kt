package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bookmarks")

class BookmarkManager(private val context: Context) {

    private val BOOKMARKED_ADHYAYS = stringSetPreferencesKey("bookmarked_adhyays")

    val bookmarkedAdhyaysFlow: Flow<Set<Int>> = context.dataStore.data.map { preferences ->
        preferences[BOOKMARKED_ADHYAYS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }

    suspend fun toggleBookmark(adhyayIndex: Int) {
        context.dataStore.edit { preferences ->
            val currentSet = preferences[BOOKMARKED_ADHYAYS]?.toMutableSet() ?: mutableSetOf()
            val adhyayStr = adhyayIndex.toString()
            if (currentSet.contains(adhyayStr)) {
                currentSet.remove(adhyayStr)
            } else {
                currentSet.add(adhyayStr)
            }
            preferences[BOOKMARKED_ADHYAYS] = currentSet
        }
    }
    
    suspend fun isBookmarked(adhyayIndex: Int): Boolean {
        // Just a simple helper if needed, but usually we observe the flow.
        return false // We will use Flow instead
    }
}
