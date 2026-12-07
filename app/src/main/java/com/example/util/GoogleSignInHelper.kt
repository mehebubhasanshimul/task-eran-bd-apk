package com.example.util

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.ads.AdConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/**
 * Google sign-in via Credential Manager (no Firebase project needed).
 * Returns the Google ID token minted for the Web OAuth client ID; the
 * backend verifies that token and issues the app's own session.
 */
object GoogleSignInHelper {

    suspend fun requestGoogleIdToken(activity: Activity): Result<String> {
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(AdConfig.GOOGLE_WEB_CLIENT_ID)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(googleCredential.idToken)
            } else {
                Result.failure(IllegalStateException("অপ্রত্যাশিত credential ধরন পাওয়া গেছে।"))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(CancelledSignInException())
        } catch (e: NoCredentialException) {
            Result.failure(
                IllegalStateException("ফোনে কোনো Google অ্যাকাউন্ট পাওয়া যায়নি। প্রথমে Google অ্যাকাউন্ট যোগ করুন।"),
            )
        } catch (e: GetCredentialException) {
            Result.failure(
                IllegalStateException("Google সাইন-ইন ব্যর্থ হয়েছে। আবার চেষ্টা করুন। (${e.message})"),
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("Google সাইন-ইন ব্যর্থ হয়েছে। আবার চেষ্টা করুন। (${e.message})"),
            )
        }
    }
}

/** User dismissed the Google account picker — not an error, show nothing. */
class CancelledSignInException : Exception("Google সাইন-ইন বাতিল করা হয়েছে।")
