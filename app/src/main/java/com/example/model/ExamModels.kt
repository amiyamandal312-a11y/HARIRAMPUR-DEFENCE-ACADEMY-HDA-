package com.example.model

enum class ExamLanguage(
  val code: String,
  val nativeName: String,
  val shortLabel: String,
) {
  ENGLISH("en", "English", "EN"),
  HINDI("hi", "हिन्दी", "हि"),
  BENGALI("bn", "বাংলা", "বা"),
}

data class QuestionContent(
  val text: String,
  val options: List<String>,
  val explanation: String = "",
)

enum class ExamSection(
  val title: String,
  val fullTitle: String,
  val maxCapacity: Int = 20,
  val durationSeconds: Int = 15 * 60,
) {
  MATH("Math", "Quantitative Aptitude"),
  REASONING("Reasoning", "General Intelligence & Reasoning"),
  GK("GK", "General Awareness"),
  HINDI("Hindi", "General Hindi"),
  ;

  fun localizedTitle(lang: ExamLanguage): String =
    when (this) {
      MATH ->
        when (lang) {
          ExamLanguage.ENGLISH -> "Math"
          ExamLanguage.HINDI -> "गणित"
          ExamLanguage.BENGALI -> "গণিত"
        }
      REASONING ->
        when (lang) {
          ExamLanguage.ENGLISH -> "Reasoning"
          ExamLanguage.HINDI -> "तर्कशक्ति"
          ExamLanguage.BENGALI -> "রিজনিং"
        }
      GK ->
        when (lang) {
          ExamLanguage.ENGLISH -> "GK"
          ExamLanguage.HINDI -> "सामान्य ज्ञान"
          ExamLanguage.BENGALI -> "সাধারণ জ্ঞান"
        }
      HINDI ->
        when (lang) {
          ExamLanguage.ENGLISH -> "Hindi"
          ExamLanguage.HINDI -> "हिन्दी"
          ExamLanguage.BENGALI -> "হিন্দি"
        }
    }

  fun localizedFullTitle(lang: ExamLanguage): String =
    when (this) {
      MATH ->
        when (lang) {
          ExamLanguage.ENGLISH -> "Quantitative Aptitude"
          ExamLanguage.HINDI -> "संख्यात्मक अभियोग्यता (गणित)"
          ExamLanguage.BENGALI -> "গাণিতিক দক্ষতা (গণিত)"
        }
      REASONING ->
        when (lang) {
          ExamLanguage.ENGLISH -> "General Intelligence & Reasoning"
          ExamLanguage.HINDI -> "सामान्य बुद्धिमत्ता एवं तर्कशक्ति"
          ExamLanguage.BENGALI -> "সাধারণ বুদ্ধিমত্তা ও রিজনিং"
        }
      GK ->
        when (lang) {
          ExamLanguage.ENGLISH -> "General Awareness"
          ExamLanguage.HINDI -> "सामान्य जागरूकता एवं सामान्य ज्ञान"
          ExamLanguage.BENGALI -> "সাধারণ সচেতনতা ও সাধারণ জ্ঞান"
        }
      HINDI ->
        when (lang) {
          ExamLanguage.ENGLISH -> "General Hindi"
          ExamLanguage.HINDI -> "सामान्य हिन्दी"
          ExamLanguage.BENGALI -> "সাধারণ হিন্দি"
        }
    }
}

enum class QuestionStatus {
  NOT_VISITED,
  NOT_ANSWERED,
  ANSWERED,
  MARKED_FOR_REVIEW,
}

data class ExamQuestion(
  val id: String,
  val section: ExamSection,
  val text: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String = "",
  val translations: Map<ExamLanguage, QuestionContent> = emptyMap(),
) {
  fun contentFor(language: ExamLanguage): QuestionContent {
    val localized = translations[language]
    if (localized != null) return localized
    val en = translations[ExamLanguage.ENGLISH]
    if (en != null) return en
    return QuestionContent(text = text, options = options, explanation = explanation)
  }
}

data class QuestionResponse(
  val selectedOptionIndex: Int? = null,
  val status: QuestionStatus = QuestionStatus.NOT_VISITED,
)

data class SectionRuntimeState(
  val section: ExamSection,
  val questions: List<ExamQuestion>,
  val responses: Map<String, QuestionResponse>,
  val currentQuestionIndex: Int = 0,
  val remainingSeconds: Int = section.durationSeconds,
  val isLocked: Boolean = false,
  val autoSubmittedByTimer: Boolean = false,
) {
  val currentQuestion: ExamQuestion?
    get() = questions.getOrNull(currentQuestionIndex)
}

enum class ExamPhase {
  INSTRUCTIONS,
  IN_PROGRESS,
  RESULTS,
}

data class SectionSummary(
  val section: ExamSection,
  val totalQuestions: Int,
  val attempted: Int,
  val correct: Int,
  val wrong: Int,
  val unattempted: Int,
  val markedCount: Int,
  val score: Double,
  val maxScore: Double,
  val timeUsedSeconds: Int,
  val autoSubmitted: Boolean,
)

data class QuestionReviewItem(
  val section: ExamSection,
  val questionNumber: Int,
  val question: ExamQuestion,
  val selectedOptionIndex: Int?,
  val status: QuestionStatus,
  val isCorrect: Boolean,
  val isAttempted: Boolean,
  val marksDelta: Double,
)

data class ExamResultSummary(
  val totalQuestions: Int,
  val attempted: Int,
  val correct: Int,
  val wrong: Int,
  val unattempted: Int,
  val totalScore: Double,
  val maxScore: Double,
  val accuracyPercent: Double,
  val totalTimeUsedSeconds: Int,
  val sectionSummaries: List<SectionSummary>,
  val reviewItems: List<QuestionReviewItem>,
)

object ExamScoring {
  const val MARKS_PER_CORRECT = 2.0
  const val NEGATIVE_MARK_PER_WRONG = 0.25
  const val SECTION_DURATION_SECONDS = 15 * 60
  const val MAX_QUESTIONS_PER_SECTION = 20
}
