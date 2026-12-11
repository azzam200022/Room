package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.R
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun extractGoogleIdToken(cred: androidx.credentials.Credential): String? {
    return when {
        cred is GoogleIdTokenCredential -> cred.idToken
        cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL ->
            GoogleIdTokenCredential.createFrom(cred.data).idToken
        else -> null
    }
}

internal fun formatAuthError(error: Throwable): String {
    val causeChain = generateSequence(error) { it.cause }.toList()
    val firebaseAuthError = causeChain.filterIsInstance<FirebaseAuthException>().firstOrNull()
    if (firebaseAuthError != null) {
        val hint = if (firebaseAuthError.errorCode == "ERROR_OPERATION_NOT_ALLOWED") {
            " — تأكد من تفعيل Google Sign-In في Firebase Console."
        } else {
            ""
        }
        return "خطأ Firebase (${firebaseAuthError.errorCode}): ${firebaseAuthError.localizedMessage ?: firebaseAuthError.message ?: "فشل التحقق"}$hint"
    }

    val apiError = causeChain.filterIsInstance<ApiException>().firstOrNull()
    if (apiError != null) {
        val statusLabel = CommonStatusCodes.getStatusCodeString(apiError.statusCode)
        val hint = if (apiError.statusCode == 10) {
            " — تحقق من تطابق بصمة SHA-1 واسم الحزمة وWeb Client ID في Firebase Console."
        } else {
            ""
        }
        return "خطأ Google Play (statusCode=${apiError.statusCode} / $statusLabel): ${apiError.localizedMessage ?: apiError.message ?: ""}$hint"
    }

    if (error is GoogleIdTokenParsingException) {
        return "تعذر قراءة رمز Google ID Token (${error.javaClass.simpleName}): ${error.localizedMessage ?: error.message ?: ""}"
    }

    if (error is GetCredentialCancellationException) {
        val detail = error.errorMessage?.toString()?.takeIf { it.isNotBlank() }
            ?: error.localizedMessage?.takeIf { it.isNotBlank() }
            ?: "CANCELLED"
        return "تم إلغاء تسجيل الدخول أو رفضه (${error.javaClass.simpleName}: $detail). إذا اخترت الحساب وعاد مباشرة، تأكد من مطابقة بصمة SHA-1 في Firebase Console وتفعيل Google Sign-In."
    }

    if (error is GetCredentialException) {
        val detail = error.errorMessage?.toString()?.takeIf { it.isNotBlank() }
            ?: error.localizedMessage
            ?: error.message
            ?: "فشل Credential Manager"
        return "خطأ Credential Manager (${error.javaClass.simpleName} / ${error.type}): $detail"
    }

    return "فشل تسجيل الدخول (${error.javaClass.simpleName}): ${error.localizedMessage ?: error.message ?: "خطأ غير معروف"}"
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    if (clientId.isBlank()) {
        onUnauthenticated()
        return
    }
    val activityContext = context.findActivity() ?: context
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activityContext, request).credential
            val token = extractGoogleIdToken(cred)
            if (!token.isNullOrBlank()) {
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Silent auto sign-in skipped: ${formatAuthError(e)}")
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: (String) -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (e: Exception) {
        Log.e("Auth", "Missing default_web_client_id", e)
        onAuthError("تعذر العثور على Web Client ID (default_web_client_id): ${e.localizedMessage ?: ""}")
        return
    }
    if (clientId.isBlank()) {
        onAuthError("قيمة default_web_client_id فارغة — تحقق من client_type: 3 في google-services.json")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val activityContext = context.findActivity()
                ?: throw IllegalStateException("يتطلب تسجيل الدخول سياق Activity")
            val cred = credentialManager.getCredential(activityContext, request).credential
            val token = extractGoogleIdToken(cred)
            if (!token.isNullOrBlank()) {
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .await()
                if (authResult.user != null) {
                    onAuthSuccess()
                } else {
                    onAuthError("فشل Firebase Auth: لم يتم إرجاع بيانات المستخدم بعد التحقق من الرمز.")
                }
            } else {
                onAuthError("نوع بيانات الاعتماد غير متوقع (${cred.type}): لم يتم استلام Google ID Token.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.errorMessage ?: e.message}", e)
            onAuthCancelled(formatAuthError(e))
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(formatAuthError(e))
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
