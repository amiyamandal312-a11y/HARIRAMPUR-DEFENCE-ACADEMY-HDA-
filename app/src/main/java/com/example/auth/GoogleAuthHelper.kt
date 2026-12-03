package com.example.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.ExamStrings
import com.example.model.ExamLanguage
import com.example.ui.components.LanguageSelectorSegmented
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.SscBlue
import com.example.ui.theme.SscBlueLight
import com.example.ui.theme.SscNavy
import com.example.ui.theme.SscNavyDark
import com.example.ui.theme.StatusNotAnsweredRed
import com.example.ui.theme.StatusNotAnsweredRedSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

fun attemptAutoSignIn(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onUnauthenticated: () -> Unit,
  scope: CoroutineScope,
) {
  if (Firebase.auth.currentUser != null) {
    onAuthSuccess()
    return
  }
  val clientId =
    try {
      context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
      onUnauthenticated()
      return
    }
  val googleIdOption =
    GetGoogleIdOption.Builder()
      .setFilterByAuthorizedAccounts(true)
      .setServerClientId(clientId)
      .setAutoSelectEnabled(true)
      .build()
  val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
  scope.launch {
    try {
      val cred = credentialManager.getCredential(context, request).credential
      if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onUnauthenticated()
      }
    } catch (_: Exception) {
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
  onAuthCancelled: () -> Unit = {},
) {
  val clientId =
    try {
      context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
      onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
      return
    }
  val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
  val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
  scope.launch {
    try {
      val activityContext = context as? Activity ?: context
      val cred = credentialManager.getCredential(activityContext, request).credential
      if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onAuthError("Unexpected credential type returned by Google Sign-In.")
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      onAuthCancelled()
    } catch (e: Exception) {
      Log.e("Auth", "Google Sign-In failed", e)
      onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
    }
  }
}

fun signOutUser(
  credentialManager: CredentialManager,
  scope: CoroutineScope,
  onSignOutComplete: () -> Unit = {},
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

@Composable
fun AuthScreen(
  selectedLanguage: ExamLanguage,
  onLanguageSelected: (ExamLanguage) -> Unit,
  onAuthSuccess: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  var isLoading by remember { mutableStateOf(false) }
  var isAutoChecking by remember { mutableStateOf(true) }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val strings = ExamStrings.forLanguage(selectedLanguage)

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = {
        isAutoChecking = false
        onAuthSuccess()
      },
      onUnauthenticated = {
        isAutoChecking = false
      },
      scope = scope,
    )
  }

  Column(modifier = Modifier.fillMaxSize().background(CanvasBackground)) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(Brush.verticalGradient(listOf(SscNavy, SscNavyDark)))
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
      Column(modifier = Modifier.widthIn(max = 560.dp).align(Alignment.Center)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            color = Color.White,
            shape = CircleShape,
            shadowElevation = 4.dp,
            modifier = Modifier.size(56.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.hda_logo),
              contentDescription = "Harirampur Defence Academy Logo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize().clip(CircleShape).padding(2.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(6.dp)) {
              Text(
                text = strings.portalBadge,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = strings.authWelcomeTitle,
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = strings.authWelcomeSubtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.86f),
        )
      }
    }

    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 560.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Card(
          colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, BorderSlate),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = strings.selectLanguageTitle,
              style = MaterialTheme.typography.titleMedium,
              color = SscNavy,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LanguageSelectorSegmented(
              selectedLanguage = selectedLanguage,
              onLanguageSelected = onLanguageSelected,
            )
          }
        }

        Card(
          colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, BorderSlate),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AuthFeatureRow(
              icon = Icons.Default.CloudSync,
              title = strings.authFeatureSyncTitle,
              desc = strings.authFeatureSyncDesc,
            )
            AuthFeatureRow(
              icon = Icons.Default.LockOpen,
              title = strings.authFeatureScoreTitle,
              desc = strings.authFeatureScoreDesc,
            )
            AuthFeatureRow(
              icon = Icons.Default.VerifiedUser,
              title = strings.authFeatureAdminTitle,
              desc = strings.authFeatureAdminDesc,
            )

            if (errorMsg != null) {
              Surface(
                color = StatusNotAnsweredRedSoft,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, StatusNotAnsweredRed),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = StatusNotAnsweredRed,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = errorMsg.orEmpty(),
                    color = StatusNotAnsweredRed,
                    style = MaterialTheme.typography.bodyMedium,
                  )
                }
              }
            }

            Button(
              onClick = {
                errorMsg = null
                isLoading = true
                onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                  },
                  onAuthError = { msg ->
                    isLoading = false
                    errorMsg = msg
                  },
                  scope = scope,
                  onAuthCancelled = { isLoading = false },
                )
              },
              enabled = !isLoading && !isAutoChecking,
              colors = ButtonDefaults.buttonColors(containerColor = SscNavy),
              shape = RoundedCornerShape(12.dp),
              modifier =
                Modifier.fillMaxWidth().height(52.dp).testTag("google_sign_in_button"),
            ) {
              if (isLoading || isAutoChecking) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  color = Color.White,
                  strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
              }
              Text(
                text = strings.signInWithGoogle,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AuthFeatureRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  desc: String,
) {
  Row(verticalAlignment = Alignment.Top) {
    Surface(color = SscBlueLight, shape = RoundedCornerShape(10.dp)) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = SscBlue,
        modifier = Modifier.padding(8.dp).size(20.dp),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(text = title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
      Text(text = desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
  }
}
