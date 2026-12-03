package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExamCloudRepository
import com.example.data.ExamStrings
import com.example.data.JsonParseResult
import com.example.data.JsonQuestionParser
import com.example.data.SampleQuestions
import com.example.model.CloudExamAttempt
import com.example.model.CloudQuestionSet
import com.example.model.CloudUiState
import com.example.model.DEFAULT_SAMPLE_SET_ID
import com.example.model.ExamLanguage
import com.example.model.ExamPhase
import com.example.model.ExamQuestion
import com.example.model.ExamResultSummary
import com.example.model.ExamScoring
import com.example.model.ExamSection
import com.example.model.QuestionResponse
import com.example.model.QuestionReviewItem
import com.example.model.QuestionStatus
import com.example.model.SectionRuntimeState
import com.example.model.SectionSummary
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExamUiState(
  val phase: ExamPhase = ExamPhase.INSTRUCTIONS,
  val selectedLanguage: ExamLanguage = ExamLanguage.ENGLISH,
  val questionBank: Map<ExamSection, List<ExamQuestion>> = SampleQuestions.defaultBank,
  val activeQuestionSetId: String = DEFAULT_SAMPLE_SET_ID,
  val activeQuestionSetTitle: String = "Default Sample Set",
  val isCustomBankLoaded: Boolean = false,
  val customImportNote: String? = null,
  val isSyncingSets: Boolean = false,
  val isPublishingSet: Boolean = false,
  val isAdmin: Boolean = false,
  val userDisplayName: String = "",
  val userEmail: String = "",
  val sections: List<SectionRuntimeState> = emptyList(),
  val currentSectionIndex: Int = 0,
  val selectedOptionPending: Int? = null,
  val fontSizeOffsetSp: Int = 0,
  val sectionBannerMessage: String? = null,
  val resultSummary: ExamResultSummary? = null,
) {
  val currentSection: SectionRuntimeState?
    get() = sections.getOrNull(currentSectionIndex)

  val totalLoadedQuestions: Int
    get() = questionBank.values.sumOf { it.size }
}

class ExamViewModel(
  private val repository: ExamCloudRepository? = null,
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(
      ExamUiState(
        isAdmin = repository?.isCurrentUserAdmin() == true,
        userDisplayName = repository?.currentUserDisplayName().orEmpty(),
        userEmail = repository?.currentUserEmail().orEmpty(),
      )
    )
  val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()

  val cloudQuestionSetsState: StateFlow<CloudUiState<List<CloudQuestionSet>>> =
    (repository?.observePublishedQuestionSets() ?: flowOf(emptyList()))
      .map<List<CloudQuestionSet>, CloudUiState<List<CloudQuestionSet>>> { sets ->
        CloudUiState.Success(sets)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emit(CloudUiState.Error(rootError.localizedMessage ?: "Failed to sync question sets"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = if (repository == null) CloudUiState.Success(emptyList()) else CloudUiState.Loading,
      )

  val userAttemptsState: StateFlow<CloudUiState<List<CloudExamAttempt>>> =
    (repository?.observeUserAttempts() ?: flowOf(emptyList()))
      .map<List<CloudExamAttempt>, CloudUiState<List<CloudExamAttempt>>> { attempts ->
        CloudUiState.Success(attempts)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emit(CloudUiState.Error(rootError.localizedMessage ?: "Failed to load exam history"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = if (repository == null) CloudUiState.Success(emptyList()) else CloudUiState.Loading,
      )

  private var timerJob: Job? = null

  fun setLanguage(language: ExamLanguage) {
    _uiState.update { it.copy(selectedLanguage = language) }
  }

  fun refreshCloudQuestionSets() {
    val repo = repository ?: return
    if (_uiState.value.isSyncingSets) return
    viewModelScope.launch {
      _uiState.update { it.copy(isSyncingSets = true) }
      val result = repo.refreshPublishedQuestionSets()
      val strings = ExamStrings.forLanguage(_uiState.value.selectedLanguage)
      result.fold(
        onSuccess = { sets ->
          // If currently active cloud set was updated, reload its latest questions automatically
          val activeId = _uiState.value.activeQuestionSetId
          val updatedActive = sets.firstOrNull { it.id == activeId }
          _uiState.update { state ->
            if (updatedActive != null) {
              state.copy(
                isSyncingSets = false,
                questionBank = updatedActive.toQuestionBank(),
                activeQuestionSetTitle = updatedActive.title,
                isCustomBankLoaded = true,
                customImportNote = strings.syncSuccessMessage(sets.size),
              )
            } else {
              state.copy(
                isSyncingSets = false,
                customImportNote = strings.syncSuccessMessage(sets.size),
              )
            }
          }
        },
        onFailure = { error ->
          _uiState.update {
            it.copy(
              isSyncingSets = false,
              customImportNote = error.localizedMessage ?: "Sync failed. Check internet connection.",
            )
          }
        },
      )
    }
  }

  fun selectCloudQuestionSet(cloudSet: CloudQuestionSet) {
    val bank = cloudSet.toQuestionBank()
    val total = bank.values.sumOf { it.size }
    if (total == 0) return
    _uiState.update {
      it.copy(
        questionBank = bank,
        activeQuestionSetId = cloudSet.id,
        activeQuestionSetTitle = cloudSet.title,
        isCustomBankLoaded = true,
        customImportNote = "${cloudSet.title} ($total Qs)",
      )
    }
  }

  suspend fun publishCloudQuestionSet(
    title: String,
    description: String,
    rawJson: String,
  ): Result<String> {
    val repo =
      repository
        ?: return Result.failure(IllegalStateException("Cloud repository unavailable."))
    if (!repo.isCurrentUserAdmin()) {
      return Result.failure(SecurityException("Only the authorized admin can publish question sets."))
    }

    val parseResult = JsonQuestionParser.parse(rawJson)
    if (parseResult is JsonParseResult.Error) {
      return Result.failure(IllegalArgumentException(parseResult.message))
    }
    val success = parseResult as JsonParseResult.Success

    _uiState.update { it.copy(isPublishingSet = true) }
    val publishResult =
      repo.publishQuestionSet(
        title = title,
        description = description,
        bank = success.bank,
      )
    _uiState.update { it.copy(isPublishingSet = false) }

    publishResult.onSuccess { newSetId ->
      val strings = ExamStrings.forLanguage(_uiState.value.selectedLanguage)
      _uiState.update {
        it.copy(
          questionBank = success.bank,
          activeQuestionSetId = newSetId,
          activeQuestionSetTitle = title.trim(),
          isCustomBankLoaded = true,
          customImportNote = strings.publishSuccessMessage(title.trim()),
        )
      }
    }
    return publishResult
  }

  fun deleteCloudQuestionSet(setId: String) {
    val repo = repository ?: return
    if (!repo.isCurrentUserAdmin()) return
    viewModelScope.launch {
      val result = repo.deleteQuestionSet(setId)
      result.onSuccess {
        if (_uiState.value.activeQuestionSetId == setId) {
          resetToDefaultQuestions()
        }
      }
    }
  }

  fun importQuestionsJson(rawJson: String): JsonParseResult {
    val result = JsonQuestionParser.parse(rawJson)
    if (result is JsonParseResult.Success) {
      _uiState.update {
        it.copy(
          questionBank = result.bank,
          activeQuestionSetId = "local_custom",
          activeQuestionSetTitle = "Custom JSON Set",
          isCustomBankLoaded = true,
          customImportNote =
            "Loaded ${result.totalImported} custom questions." +
              (result.warningMessage?.let { w -> " $w" } ?: ""),
        )
      }
    }
    return result
  }

  fun resetToDefaultQuestions() {
    _uiState.update {
      it.copy(
        questionBank = SampleQuestions.defaultBank,
        activeQuestionSetId = DEFAULT_SAMPLE_SET_ID,
        activeQuestionSetTitle = "Default Sample Set",
        isCustomBankLoaded = false,
        customImportNote = null,
      )
    }
  }

  fun startExam() {
    val bank = _uiState.value.questionBank
    val runtimeSections =
      ExamSection.entries.mapNotNull { section ->
        val questions = bank[section].orEmpty()
        if (questions.isEmpty()) return@mapNotNull null
        val initialResponses =
          questions.mapIndexed { idx, q ->
            q.id to
              QuestionResponse(
                selectedOptionIndex = null,
                status =
                  if (idx == 0) QuestionStatus.NOT_ANSWERED else QuestionStatus.NOT_VISITED,
              )
          }.toMap()
        SectionRuntimeState(
          section = section,
          questions = questions,
          responses = initialResponses,
          currentQuestionIndex = 0,
          remainingSeconds = section.durationSeconds,
          isLocked = false,
          autoSubmittedByTimer = false,
        )
      }

    if (runtimeSections.isEmpty()) return

    _uiState.update {
      it.copy(
        phase = ExamPhase.IN_PROGRESS,
        sections = runtimeSections,
        currentSectionIndex = 0,
        selectedOptionPending = null,
        sectionBannerMessage = null,
        resultSummary = null,
      )
    }
    startSectionTimer()
  }

  private fun startSectionTimer() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val state = _uiState.value
          if (state.phase != ExamPhase.IN_PROGRESS) break
          val activeSection = state.currentSection ?: break
          if (activeSection.isLocked) break

          val nextRemaining = activeSection.remainingSeconds - 1
          if (nextRemaining <= 0) {
            updateCurrentSection { it.copy(remainingSeconds = 0) }
            submitCurrentSection(autoByTimer = true)
            break
          } else {
            updateCurrentSection { it.copy(remainingSeconds = nextRemaining) }
          }
        }
      }
  }

  fun selectOption(optionIndex: Int) {
    val active = _uiState.value.currentSection ?: return
    if (active.isLocked) return
    _uiState.update { it.copy(selectedOptionPending = optionIndex) }
  }

  fun clearResponse() {
    val active = _uiState.value.currentSection ?: return
    if (active.isLocked) return
    val currentQ = active.currentQuestion ?: return

    val updatedResponses = active.responses.toMutableMap()
    updatedResponses[currentQ.id] =
      QuestionResponse(selectedOptionIndex = null, status = QuestionStatus.NOT_ANSWERED)

    updateCurrentSection { it.copy(responses = updatedResponses) }
    _uiState.update { it.copy(selectedOptionPending = null) }
  }

  fun saveAndNext() {
    val state = _uiState.value
    val active = state.currentSection ?: return
    if (active.isLocked) return
    val currentQ = active.currentQuestion ?: return

    val pending = state.selectedOptionPending
    val newStatus =
      if (pending != null) QuestionStatus.ANSWERED else QuestionStatus.NOT_ANSWERED

    val updatedResponses = active.responses.toMutableMap()
    updatedResponses[currentQ.id] =
      QuestionResponse(selectedOptionIndex = pending, status = newStatus)

    val strings = ExamStrings.forLanguage(state.selectedLanguage)
    advanceFromCurrentQuestion(
      active,
      updatedResponses,
      feedbackIfLast = strings.savedFinalQuestionBanner,
    )
  }

  fun markForReviewAndNext() {
    val state = _uiState.value
    val active = state.currentSection ?: return
    if (active.isLocked) return
    val currentQ = active.currentQuestion ?: return

    val pending = state.selectedOptionPending
    val updatedResponses = active.responses.toMutableMap()
    updatedResponses[currentQ.id] =
      QuestionResponse(selectedOptionIndex = pending, status = QuestionStatus.MARKED_FOR_REVIEW)

    val strings = ExamStrings.forLanguage(state.selectedLanguage)
    advanceFromCurrentQuestion(
      active,
      updatedResponses,
      feedbackIfLast = strings.markedFinalQuestionBanner,
    )
  }

  private fun advanceFromCurrentQuestion(
    active: SectionRuntimeState,
    updatedResponses: MutableMap<String, QuestionResponse>,
    feedbackIfLast: String,
  ) {
    val currentIdx = active.currentQuestionIndex
    val hasNext = currentIdx + 1 < active.questions.size
    val targetIdx = if (hasNext) currentIdx + 1 else currentIdx

    if (hasNext) {
      val nextQ = active.questions[targetIdx]
      val nextResp = updatedResponses[nextQ.id] ?: QuestionResponse()
      if (nextResp.status == QuestionStatus.NOT_VISITED) {
        updatedResponses[nextQ.id] = nextResp.copy(status = QuestionStatus.NOT_ANSWERED)
      }
      val nextPending = updatedResponses[nextQ.id]?.selectedOptionIndex
      updateCurrentSection {
        it.copy(responses = updatedResponses, currentQuestionIndex = targetIdx)
      }
      _uiState.update { it.copy(selectedOptionPending = nextPending) }
    } else {
      val currentPending = updatedResponses[active.questions[currentIdx].id]?.selectedOptionIndex
      updateCurrentSection { it.copy(responses = updatedResponses) }
      _uiState.update {
        it.copy(selectedOptionPending = currentPending, sectionBannerMessage = feedbackIfLast)
      }
    }
  }

  fun jumpToQuestion(targetIndex: Int) {
    val active = _uiState.value.currentSection ?: return
    if (active.isLocked) return
    if (targetIndex !in active.questions.indices) return
    if (targetIndex == active.currentQuestionIndex) return

    val updatedResponses = active.responses.toMutableMap()
    val currentQ = active.currentQuestion
    if (currentQ != null) {
      val currResp = updatedResponses[currentQ.id] ?: QuestionResponse()
      if (currResp.status == QuestionStatus.NOT_VISITED) {
        updatedResponses[currentQ.id] = currResp.copy(status = QuestionStatus.NOT_ANSWERED)
      }
    }

    val targetQ = active.questions[targetIndex]
    val targetResp = updatedResponses[targetQ.id] ?: QuestionResponse()
    if (targetResp.status == QuestionStatus.NOT_VISITED) {
      updatedResponses[targetQ.id] = targetResp.copy(status = QuestionStatus.NOT_ANSWERED)
    }

    val targetPending = updatedResponses[targetQ.id]?.selectedOptionIndex
    updateCurrentSection {
      it.copy(responses = updatedResponses, currentQuestionIndex = targetIndex)
    }
    _uiState.update { it.copy(selectedOptionPending = targetPending) }
  }

  fun previousQuestion() {
    val active = _uiState.value.currentSection ?: return
    if (active.currentQuestionIndex > 0) {
      jumpToQuestion(active.currentQuestionIndex - 1)
    }
  }

  fun submitCurrentSection(autoByTimer: Boolean = false) {
    timerJob?.cancel()
    val state = _uiState.value
    val activeIdx = state.currentSectionIndex
    val active = state.sections.getOrNull(activeIdx) ?: return

    val lockedSection =
      active.copy(
        isLocked = true,
        autoSubmittedByTimer = autoByTimer,
      )
    val updatedSections = state.sections.toMutableList()
    updatedSections[activeIdx] = lockedSection

    if (activeIdx + 1 < updatedSections.size) {
      val nextIdx = activeIdx + 1
      val nextSection = updatedSections[nextIdx]
      val nextResponses = nextSection.responses.toMutableMap()
      nextSection.questions.firstOrNull()?.let { firstQ ->
        val firstResp = nextResponses[firstQ.id] ?: QuestionResponse()
        if (firstResp.status == QuestionStatus.NOT_VISITED) {
          nextResponses[firstQ.id] = firstResp.copy(status = QuestionStatus.NOT_ANSWERED)
        }
      }
      updatedSections[nextIdx] =
        nextSection.copy(responses = nextResponses, currentQuestionIndex = 0)

      val strings = ExamStrings.forLanguage(state.selectedLanguage)
      val prevTitle = active.section.localizedTitle(state.selectedLanguage)
      val nextTitle = nextSection.section.localizedTitle(state.selectedLanguage)
      val banner =
        if (autoByTimer) {
          strings.timeUpMovedBanner(prevTitle, nextTitle)
        } else {
          strings.sectionLockedBanner(prevTitle, nextTitle)
        }

      _uiState.update {
        it.copy(
          sections = updatedSections,
          currentSectionIndex = nextIdx,
          selectedOptionPending = null,
          sectionBannerMessage = banner,
        )
      }
      startSectionTimer()
    } else {
      val summary = computeResults(updatedSections)
      _uiState.update {
        it.copy(
          phase = ExamPhase.RESULTS,
          sections = updatedSections,
          selectedOptionPending = null,
          sectionBannerMessage = null,
          resultSummary = summary,
        )
      }
      repository?.let { repo ->
        val setId = state.activeQuestionSetId
        val setTitle = state.activeQuestionSetTitle
        viewModelScope.launch {
          repo.saveAttempt(questionSetId = setId, questionSetTitle = setTitle, summary = summary)
        }
      }
    }
  }

  fun dismissBanner() {
    _uiState.update { it.copy(sectionBannerMessage = null) }
  }

  fun adjustFontSize(delta: Int) {
    _uiState.update {
      val next = (it.fontSizeOffsetSp + delta).coerceIn(-2, 6)
      it.copy(fontSizeOffsetSp = next)
    }
  }

  fun returnToInstructions() {
    timerJob?.cancel()
    _uiState.update {
      it.copy(
        phase = ExamPhase.INSTRUCTIONS,
        sections = emptyList(),
        currentSectionIndex = 0,
        selectedOptionPending = null,
        sectionBannerMessage = null,
        resultSummary = null,
      )
    }
  }

  private fun updateCurrentSection(transform: (SectionRuntimeState) -> SectionRuntimeState) {
    _uiState.update { state ->
      val idx = state.currentSectionIndex
      val current = state.sections.getOrNull(idx) ?: return@update state
      val mutable = state.sections.toMutableList()
      mutable[idx] = transform(current)
      state.copy(sections = mutable)
    }
  }

  private fun computeResults(sections: List<SectionRuntimeState>): ExamResultSummary {
    val sectionSummaries = mutableListOf<SectionSummary>()
    val reviewItems = mutableListOf<QuestionReviewItem>()

    var totalQuestions = 0
    var totalAttempted = 0
    var totalCorrect = 0
    var totalWrong = 0
    var totalUnattempted = 0
    var totalScore = 0.0
    var maxScore = 0.0
    var totalTimeUsed = 0

    for (secState in sections) {
      var secAttempted = 0
      var secCorrect = 0
      var secWrong = 0
      var secUnattempted = 0
      var secMarked = 0
      var secScore = 0.0
      val secMaxScore = secState.questions.size * ExamScoring.MARKS_PER_CORRECT
      val secTimeUsed = (secState.section.durationSeconds - secState.remainingSeconds).coerceAtLeast(0)

      secState.questions.forEachIndexed { idx, question ->
        val resp = secState.responses[question.id] ?: QuestionResponse()
        val selected = resp.selectedOptionIndex
        val isAttempted = selected != null
        val isCorrect = isAttempted && selected == question.correctIndex
        if (resp.status == QuestionStatus.MARKED_FOR_REVIEW) {
          secMarked++
        }

        val delta =
          when {
            !isAttempted -> {
              secUnattempted++
              0.0
            }
            isCorrect -> {
              secAttempted++
              secCorrect++
              ExamScoring.MARKS_PER_CORRECT
            }
            else -> {
              secAttempted++
              secWrong++
              -ExamScoring.NEGATIVE_MARK_PER_WRONG
            }
          }
        secScore += delta

        reviewItems.add(
          QuestionReviewItem(
            section = secState.section,
            questionNumber = idx + 1,
            question = question,
            selectedOptionIndex = selected,
            status = resp.status,
            isCorrect = isCorrect,
            isAttempted = isAttempted,
            marksDelta = delta,
          )
        )
      }

      sectionSummaries.add(
        SectionSummary(
          section = secState.section,
          totalQuestions = secState.questions.size,
          attempted = secAttempted,
          correct = secCorrect,
          wrong = secWrong,
          unattempted = secUnattempted,
          markedCount = secMarked,
          score = secScore,
          maxScore = secMaxScore,
          timeUsedSeconds = secTimeUsed,
          autoSubmitted = secState.autoSubmittedByTimer,
        )
      )

      totalQuestions += secState.questions.size
      totalAttempted += secAttempted
      totalCorrect += secCorrect
      totalWrong += secWrong
      totalUnattempted += secUnattempted
      totalScore += secScore
      maxScore += secMaxScore
      totalTimeUsed += secTimeUsed
    }

    val accuracy =
      if (totalAttempted > 0) (totalCorrect.toDouble() / totalAttempted) * 100.0 else 0.0

    return ExamResultSummary(
      totalQuestions = totalQuestions,
      attempted = totalAttempted,
      correct = totalCorrect,
      wrong = totalWrong,
      unattempted = totalUnattempted,
      totalScore = totalScore,
      maxScore = maxScore,
      accuracyPercent = accuracy,
      totalTimeUsedSeconds = totalTimeUsed,
      sectionSummaries = sectionSummaries,
      reviewItems = reviewItems,
    )
  }

  override fun onCleared() {
    timerJob?.cancel()
    super.onCleared()
  }
}
