package com.safenest.child.monitoring.contacts

import android.content.Context
import android.provider.ContactsContract
import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.safenest.child.core.supabase.SupabaseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactsSync @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseRepo: SupabaseRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun syncOnce() {
        scope.launch {
            try {
                val cursor = context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null, null, null
                ) ?: return@launch

                var count = 0
                cursor.use { c ->
                    while (c.moveToNext()) {
                        val name = c.getString(0) ?: continue
                        val number = c.getString(1) ?: continue
                        val normalized = normalizePhoneNumber(number)

//                         supabaseRepo.upsertContact(
//                             name = name,
//                             phone = normalized,
//                             isInPhoneBook = true,
                            platform = "contacts"
//                         )
                        count++
                    }
                }

                Log.d(TAG, "Synced $count contacts to Firebase")
            } catch (e: SecurityException) {
                Log.w(TAG, "Contacts permission not granted")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing contacts", e)
                FirebaseCrashlytics.getInstance().recordException(e)
            }
        }
    }

    private fun normalizePhoneNumber(number: String): String {
        val cleaned = number.replace(Regex("[\\s\\-\\(\\)]"), "")
        return if (cleaned.startsWith("+")) cleaned else "+91$cleaned"
    }

    companion object {
        private const val TAG = "ContactsSync"
    }
}
