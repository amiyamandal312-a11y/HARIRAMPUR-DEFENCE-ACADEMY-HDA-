package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.ExamCloudRepository
import com.example.model.ExamLanguage
import com.example.model.ExamPhase
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.InstructionsScreen
import com.example.ui.screens.JsonImportSheet
import com.example.ui.screens.ScorecardScreen
import com.example.ui.theme.SscCbtTheme
import com.example.viewmodel.ExamViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SscCbtTheme {
        SscCbtAppRoot()
      }
    }
  }
}

@Composable
fun SscCbtAppRoot() {
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  var preAuthLanguage by remember { mutableStateOf(ExamLanguage.ENGLISH) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(
      selectedLanguage = preAuthLanguage,
      onLanguageSelected = { preAuthLanguage = it },
      onAuthSuccess = { currentUser = Firebase.auth.currentUser },
    )
  } else {
    val uid = user.uid
    val appContext = LocalContext.current.applicationContext
    key(uid) {
      val examViewModel: ExamViewModel =
        viewModel(
          key = uid,
          factory =
            viewModelFactory {
              initializer {
                ExamViewModel(ExamCloudRepository(appContext))
              }
            },
        )
      SscCbtAuthenticatedApp(
        examViewModel = examViewModel,
        initialLanguage = preAuthLanguage,
      )
    }
  }
}

@Composable
private fun SscCbtAuthenticatedApp(
  examViewModel: ExamViewModel,
  initialLanguage: ExamLanguage,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  DisposableEffect(initialLanguage) {
    examViewModel.setLanguage(initialLanguage)
    onDispose {}
  }

  val uiState by examViewModel.uiState.collectAsStateWithLifecycle()
  val cloudSetsState by examViewModel.cloudQuestionSetsState.collectAsStateWithLifecycle()
  val attemptsState by examViewModel.userAttemptsState.collectAsStateWithLifecycle()
  var showAdminPublishSheet by remember { mutableStateOf(false) }

  when (uiState.phase) {
    ExamPhase.INSTRUCTIONS -> {
      InstructionsScreen(
        selectedLanguage = uiState.selectedLanguage,
        questionBank = uiState.questionBank,
        activeQuestionSetId = uiState.activeQuestionSetId,
        isCustomBankLoaded = uiState.isCustomBankLoaded,
        customImportNote = uiState.customImportNote,
        isAdmin = uiState.isAdmin,
        userDisplayName = uiState.userDisplayName,
        userEmail = uiState.userEmail,
        isSyncingSets = uiState.isSyncingSets,
        cloudQuestionSetsState = cloudSetsState,
        userAttemptsState = attemptsState,
        onLanguageSelected = { examViewModel.setLanguage(it) },
        onSyncUpdates = { examViewModel.refreshCloudQuestionSets() },
        onSelectDefaultSet = { examViewModel.resetToDefaultQuestions() },
        onSelectCloudSet = { examViewModel.selectCloudQuestionSet(it) },
        onDeleteCloudSet = { examViewModel.deleteCloudQuestionSet(it) },
        onOpenAdminPublish = {
          if (uiState.isAdmin) showAdminPublishSheet = true
        },
        onSignOut = {
          signOutUser(
            credentialManager = credentialManager,
            scope = scope,
          )
        },
        onStartExam = { examViewModel.startExam() },
      )
    }

    ExamPhase.IN_PROGRESS -> {
      ExamScreen(
        uiState = uiState,
        onSelectLanguage = { examViewModel.setLanguage(it) },
        onSelectOption = { examViewModel.selectOption(it) },
        onSaveAndNext = { examViewModel.saveAndNext() },
        onMarkForReviewAndNext = { examViewModel.markForReviewAndNext() },
        onClearResponse = { examViewModel.clearResponse() },
        onPreviousQuestion = { examViewModel.previousQuestion() },
        onJumpToQuestion = { examViewModel.jumpToQuestion(it) },
        onSubmitSection = { examViewModel.submitCurrentSection(autoByTimer = false) },
        onAdjustFontSize = { examViewModel.adjustFontSize(it) },
        onDismissBanner = { examViewModel.dismissBanner() },
        onExitExam = { examViewModel.returnToInstructions() },
      )
    }

    ExamPhase.RESULTS -> {
      val summary = uiState.resultSummary
      if (summary != null) {
        ScorecardScreen(
          summary = summary,
          selectedLanguage = uiState.selectedLanguage,
          isAdmin = uiState.isAdmin,
          onSelectLanguage = { examViewModel.setLanguage(it) },
          onRetakeExam = { examViewModel.startExam() },
          onOpenJsonImport = {
            if (uiState.isAdmin) {
              examViewModel.returnToInstructions()
              showAdminPublishSheet = true
            }
          },
          onBackHome = { examViewModel.returnToInstructions() },
        )
      }
    }
  }

  if (showAdminPublishSheet && uiState.isAdmin) {
    JsonImportSheet(
      selectedLanguage = uiState.selectedLanguage,
      isPublishing = uiState.isPublishingSet,
      onPublishCloudSet = { title, desc, rawJson ->
        examViewModel.publishCloudQuestionSet(title, desc, rawJson)
      },
      onDismiss = { showAdminPublishSheet = false },
    )
  }
}
