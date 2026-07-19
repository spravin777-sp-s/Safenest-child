package com.safenest.child.pairing

import com.safenest.child.constants.FirebaseConstants
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PairingManager @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    data class PairResult(val childId: String, val parentId: String)

    suspend fun pairDevice(code: String, childName: String): Result<PairResult> {
        return try {
            Log.d(TAG, "Attempting to pair device with code: $code")

            val user = auth.currentUser
            if (user == null) {
                return Result.failure(Exception("Not logged in. Please sign in first."))
            }
            Log.d(TAG, "Authenticated as uid=${user.uid}, email=${user.email}")

            firestore.enableNetwork().await()
            delay(500)

            // Get FCM token early so it can be included in the profile
            val fcmToken = try {
                FirebaseMessaging.getInstance().token.await()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to get FCM token during pairing", e)
                ""
            }

            // Parent app stores code as DOCUMENT ID, field is "consumed" (not "isConsumed")
            val codeDoc = firestore.collection(FirebaseConstants.Collections.PAIRING_CODES).document(code).get().await()

            if (!codeDoc.exists()) {
                return Result.failure(Exception("Invalid pairing code. Make sure parent generated it first."))
            }

            val consumed = codeDoc.getBoolean("consumed") ?: false
            if (consumed) {
                return Result.failure(Exception("This pairing code has already been used."))
            }

            val parentId = codeDoc.getString("parentId")
                ?: return Result.failure(Exception("Corrupted pairing code. No parentId found."))

            Log.d(TAG, "Code found. parentId=$parentId, consumed=$consumed")

            val newChildRef = firestore.collection(FirebaseConstants.Collections.CHILDREN).document(user.uid)
            val childId = user.uid

            val childData = hashMapOf(
                "parentId" to parentId,
                "name" to childName,
                "status" to "online",
                "childAuthId" to user.uid,
                "email" to (user.email ?: ""),
                "deviceModel" to android.os.Build.MODEL,
                "androidVersion" to android.os.Build.VERSION.RELEASE,
                "age" to 0,
                "avatar" to "👦",
                "phoneNumber" to "",
                "monitoringActive" to true,
                "agentVersion" to "1.0.0",
                "fcmToken" to fcmToken,
                "createdAt" to System.currentTimeMillis()
            )

            val batch = firestore.batch()
            batch.set(newChildRef, childData)
            batch.update(codeDoc.reference, mapOf(
                "consumed" to true,
                "childId" to childId,
                "consumedByChildId" to childId,
                "consumedAt" to System.currentTimeMillis()
            ))

            batch.commit().await()

            Log.d(TAG, "Pairing successful! childId=$childId, parentId=$parentId")

            Result.success(PairResult(childId, parentId))

        } catch (e: Exception) {
            Log.e(TAG, "Pairing process failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "PairingManager"
    }
}
