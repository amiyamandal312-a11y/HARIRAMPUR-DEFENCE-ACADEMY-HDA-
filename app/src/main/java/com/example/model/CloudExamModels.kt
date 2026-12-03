package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "amiyamandal312@gmail.com"
const val DEFAULT_SAMPLE_SET_ID = "default_sample"

sealed interface CloudUiState<out T> {
  data object Loading : CloudUiState<Nothing>

  data class Success<T>(val data: T) : CloudUiState<T>

  data class Error(val message: String) : CloudUiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class CloudQuestionSet(
  @DocumentId val id: String = "",
  val title: String = "",
  val description: String = "",
  val published: Boolean = true,
  val questionCount: Long = 0L,
  val createdByUid: String = "",
  val createdByEmail: String = "",
  val questions: List<Map<String, Any>> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toQuestionBank(): Map<ExamSection, List<ExamQuestion>> {
    val grouped = ExamSection.entries.associateWith { mutableListOf<ExamQuestion>() }

    questions.forEachIndexed { index, raw ->
      val sectionName = raw["section"]?.toString()?.trim().orEmpty()
      val section =
        enumValues<ExamSection>().firstOrNull {
          it.name.equals(sectionName, ignoreCase = true) ||
            it.title.equals(sectionName, ignoreCase = true)
        } ?: return@forEachIndexed

      val text = raw["text"]?.toString()?.trim().orEmpty()
      val rawOptions = raw["options"] as? List<*> ?: emptyList<Any>()
      val options = rawOptions.mapNotNull { it?.toString()?.trim() }.filter { it.isNotEmpty() }
      if (text.isBlank() || options.size < 2) return@forEachIndexed

      val correctIdx =
        ((raw["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, options.lastIndex)
      val explanation = raw["explanation"]?.toString()?.trim().orEmpty()
      val qId =
        raw["id"]?.toString()?.takeIf { it.isNotBlank() }
          ?: "${section.name.lowercase()}_${index + 1}"

      val translationsMap = mutableMapOf<ExamLanguage, QuestionContent>()
      val rawTranslations = raw["translations"] as? Map<*, *>
      if (rawTranslations != null) {
        ExamLanguage.entries.forEach { lang ->
          val langEntry = rawTranslations[lang.code] as? Map<*, *>
          if (langEntry != null) {
            val lText = langEntry["text"]?.toString()?.trim().orEmpty()
            val lRawOpts = langEntry["options"] as? List<*> ?: emptyList<Any>()
            val lOpts = lRawOpts.mapNotNull { it?.toString()?.trim() }.filter { it.isNotEmpty() }
            val lExp = langEntry["explanation"]?.toString()?.trim().orEmpty()
            if (lText.isNotBlank() && lOpts.size >= 2) {
              translationsMap[lang] =
                QuestionContent(
                  text = lText,
                  options = lOpts,
                  explanation = lExp.ifBlank { explanation },
                )
            }
          }
        }
      }

      val targetList = grouped[section] ?: return@forEachIndexed
      if (targetList.size < ExamScoring.MAX_QUESTIONS_PER_SECTION) {
        targetList.add(
          ExamQuestion(
            id = qId,
            section = section,
            text = text,
            options = options,
            correctIndex = correctIdx,
            explanation = explanation,
            translations = translationsMap,
          )
        )
      }
    }

    return grouped.mapValues { it.value.toList() }
  }
}

fun questionBankToFirestoreList(
  bank: Map<ExamSection, List<ExamQuestion>>
): List<Map<String, Any>> {
  val list = mutableListOf<Map<String, Any>>()
  ExamSection.entries.forEach { section ->
    val sectionQuestions = bank[section].orEmpty()
    sectionQuestions.forEach { q ->
      val translationsPayload =
        buildMap<String, Map<String, Any>> {
          q.translations.forEach { (lang, content) ->
            put(
              lang.code,
              mapOf(
                "text" to content.text,
                "options" to content.options,
                "explanation" to content.explanation,
              ),
            )
          }
        }

      val qMap =
        buildMap<String, Any> {
          put("id", q.id)
          put("section", section.name)
          put("text", q.text)
          put("options", q.options)
          put("correctIndex", q.correctIndex)
          if (q.explanation.isNotBlank()) {
            put("explanation", q.explanation)
          }
          if (translationsPayload.isNotEmpty()) {
            put("translations", translationsPayload)
          }
        }
      list.add(qMap)
    }
  }
  return list
}

@Keep
@IgnoreExtraProperties
data class CloudExamAttempt(
  @DocumentId val id: String = "",
  val userId: String = "",
  val questionSetId: String = "",
  val questionSetTitle: String = "",
  val totalQuestions: Long = 0L,
  val attempted: Long = 0L,
  val correct: Long = 0L,
  val wrong: Long = 0L,
  val unattempted: Long = 0L,
  val totalScore: Double = 0.0,
  val maxScore: Double = 0.0,
  val accuracyPercent: Double = 0.0,
  val totalTimeUsedSeconds: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
)
