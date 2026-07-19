package com.safenest.child.core.supabase

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import kotlinx.serialization.json.JsonElement

@Singleton
class SupabaseManager @Inject constructor() {
    private val primaryUrl = "https://aqwpueqonazrpvplmaoe.supabase.co"
    private val primaryAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFxd3B1ZXFvbmF6cnB2cGxtYW9lIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMwODU2NzksImV4cCI6MjA5ODY2MTY3OX0.6i2jKyhsofRi8KNiUWkL9hxzVbwkgXJKMd1vy9wwQb4"
    val primaryServiceRole = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFxd3B1ZXFvbmF6cnB2cGxtYW9lIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc4MzA4NTY3OSwiZXhwIjoyMDk4NjYxNjc5fQ.MXibwGKLnXWrdvcJ-uFJlaWgkdfO0XvetnckG7aQIg0"
    
    private val backupUrl = "https://fjlxomrzpadrzqujnbnr.supabase.co"
    private val backupAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZqbHhvbXJ6cGFkcnpxdWpuYm5yIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMwODY3OTUsImV4cCI6MjA5ODY2Mjc5NX0.mt6scL76eyJ7y8XOqocqQBCqoBPnhyeaL8lZqzBh8gI"
    val backupServiceRole = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZqbHhvbXJ6cGFkcnpxdWpuYm5yIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc4MzA4Njc5NSwiZXhwIjoyMDk4NjYyNzk1fQ.Ki15B2Xf4B8wFEeU2Aa2G_LS0Ev2KlU5krzAL5LEauM"
    
    val primaryClient: SupabaseClient = createSupabaseClient(
        supabaseUrl = primaryUrl,
        supabaseKey = primaryAnonKey
    ) {
        install(Postgrest)
        install(Realtime)
    }

    val backupClient: SupabaseClient = createSupabaseClient(
        supabaseUrl = backupUrl,
        supabaseKey = backupAnonKey
    ) {
        install(Postgrest)
        install(Realtime)
    }

    suspend inline fun <reified T : Any> syncPrimary(table: String, data: T) {
        try {
            primaryClient.postgrest[table].upsert(data)
            Log.d("Supabase", "Successfully synced to primary table: $table")
        } catch (e: Exception) {
            Log.e("Supabase", "Failed to sync to primary: ${e.message}")
            syncBackup(table, data)
        }
    }
    
    suspend inline fun <reified T : Any> syncBackup(table: String, data: T) {
        try {
            backupClient.postgrest[table].upsert(data)
            Log.d("Supabase", "Successfully synced to backup table: $table")
        } catch (e: Exception) {
            Log.e("Supabase", "Failed to sync to backup: ${e.message}")
        }
    }
}
