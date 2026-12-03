package com.example.data

import com.example.model.ExamLanguage
import com.example.model.ExamQuestion
import com.example.model.ExamScoring
import com.example.model.ExamSection
import com.example.model.QuestionContent
import org.json.JSONArray
import org.json.JSONObject

sealed interface JsonParseResult {
  data class Success(
    val bank: Map<ExamSection, List<ExamQuestion>>,
    val totalImported: Int,
    val warningMessage: String? = null,
  ) : JsonParseResult

  data class Error(val message: String) : JsonParseResult
}

object JsonQuestionParser {

  val sampleSchemaTemplate: String =
    """
    {
      "math": [
        {
          "question": "What is 25% of 240?",
          "question_hi": "240 का 25% क्या है?",
          "question_bn": "240-এর 25% কত?",
          "options": ["50", "60", "70", "80"],
          "correctIndex": 1,
          "explanation": "25% of 240 = (25/100) × 240 = 60."
        }
      ],
      "reasoning": [
        {
          "question": "Complete the series: 2, 6, 12, 20, ?",
          "options": ["28", "30", "32", "26"],
          "correctIndex": 1
        }
      ],
      "gk": [
        {
          "question": "Who is known as the Father of the Indian Constitution?",
          "options": ["Mahatma Gandhi", "B. R. Ambedkar", "Rajendra Prasad", "J. L. Nehru"],
          "correctIndex": 1
        }
      ],
      "hindi": [
        {
          "question": "'अंधे की लाठी' मुहावरे का अर्थ क्या है?",
          "options": ["एकमात्र सहारा", "बेसहारा होना", "अँधेरे में चलना", "कमजोर होना"],
          "correctIndex": 0
        }
      ]
    }
    """
      .trimIndent()

  fun parse(rawJson: String): JsonParseResult {
    val trimmed = rawJson.trim()
    if (trimmed.isEmpty()) {
      return JsonParseResult.Error("JSON input is empty. Paste JSON or select a .json file.")
    }

    return try {
      val parsedMap =
        ExamSection.entries.associateWith { mutableListOf<ExamQuestion>() }.toMutableMap()

      if (trimmed.startsWith("{")) {
        val root = JSONObject(trimmed)
        val keys = root.keys()
        while (keys.hasNext()) {
          val key = keys.next()
          val section = matchSection(key) ?: continue
          val arr =
            root.optJSONArray(key)
              ?: return JsonParseResult.Error("Section '$key' must be a JSON array of questions.")
          for (i in 0 until arr.length()) {
            val obj =
              arr.optJSONObject(i)
                ?: return JsonParseResult.Error("Item #${i + 1} in '$key' must be a JSON object.")
            val q = parseQuestionObject(obj, section, i + 1)
            parsedMap[section]?.add(q)
          }
        }
      } else if (trimmed.startsWith("[")) {
        val arr = JSONArray(trimmed)
        for (i in 0 until arr.length()) {
          val obj =
            arr.optJSONObject(i)
              ?: return JsonParseResult.Error("Item #${i + 1} in array must be a JSON object.")
          val sectionName =
            obj.optString("section", "").ifBlank { obj.optString("subject", "") }
          val section =
            matchSection(sectionName)
              ?: return JsonParseResult.Error(
                "Item #${i + 1} is missing a valid 'section' (Math, Reasoning, GK, or Hindi)."
              )
          val countInSection = (parsedMap[section]?.size ?: 0) + 1
          val q = parseQuestionObject(obj, section, countInSection)
          parsedMap[section]?.add(q)
        }
      } else {
        return JsonParseResult.Error(
          "Invalid JSON format. Must start with '{' (section object) or '[' (question array)."
        )
      }

      val finalMap = mutableMapOf<ExamSection, List<ExamQuestion>>()
      var truncated = false
      var totalCount = 0

      for (section in ExamSection.entries) {
        val list = parsedMap[section].orEmpty()
        if (list.size > ExamScoring.MAX_QUESTIONS_PER_SECTION) {
          truncated = true
        }
        val capped = list.take(ExamScoring.MAX_QUESTIONS_PER_SECTION)
        finalMap[section] = capped
        totalCount += capped.size
      }

      if (totalCount == 0) {
        return JsonParseResult.Error(
          "No valid questions found. Use section keys: math, reasoning, gk, hindi."
        )
      }

      val missingSections =
        ExamSection.entries.filter { finalMap[it].isNullOrEmpty() }.map { it.title }
      val warnings = buildList {
        if (missingSections.isNotEmpty()) {
          add("Empty sections (${missingSections.joinToString(", ")}) will be auto-skipped.")
        }
        if (truncated) {
          add("Sections exceeding ${ExamScoring.MAX_QUESTIONS_PER_SECTION} questions were capped.")
        }
      }

      JsonParseResult.Success(
        bank = finalMap,
        totalImported = totalCount,
        warningMessage = warnings.takeIf { it.isNotEmpty() }?.joinToString(" "),
      )
    } catch (e: IllegalArgumentException) {
      JsonParseResult.Error(e.message ?: "Invalid question format.")
    } catch (e: Exception) {
      JsonParseResult.Error("JSON syntax error: ${e.localizedMessage ?: "Unable to parse JSON"}")
    }
  }

  private fun parseQuestionObject(
    obj: JSONObject,
    section: ExamSection,
    indexInSection: Int,
  ): ExamQuestion {
    val text =
      listOf("question", "text", "q", "prompt", "question_en")
        .firstNotNullOfOrNull { key -> obj.optString(key, "").takeIf { it.isNotBlank() } }
        ?: throw IllegalArgumentException(
          "${section.title} Q$indexInSection is missing 'question' text."
        )

    val optionsArr =
      obj.optJSONArray("options")
        ?: obj.optJSONArray("choices")
        ?: obj.optJSONArray("options_en")
        ?: throw IllegalArgumentException(
          "${section.title} Q$indexInSection is missing 'options' array."
        )

    val options = parseOptionsArray(optionsArr, "${section.title} Q$indexInSection")
    val correctIndex = parseCorrectIndex(obj, options.size, section, indexInSection)
    val explanation =
      listOf("explanation", "solution", "note", "explanation_en")
        .firstNotNullOfOrNull { key -> obj.optString(key, "").takeIf { it.isNotBlank() } }
        .orEmpty()
    val customId = obj.optString("id", "").ifBlank { "${section.name.lowercase()}_$indexInSection" }

    // Optional multilingual variants (question_hi / question_bn / translations)
    val translations = mutableMapOf<ExamLanguage, QuestionContent>()
    val translationsObj = obj.optJSONObject("translations")

    ExamLanguage.entries.forEach { lang ->
      val code = lang.code
      val nested = translationsObj?.optJSONObject(code)
      val langText =
        nested?.optString("question", "")?.takeIf { it.isNotBlank() }
          ?: obj.optString("question_$code", "").takeIf { it.isNotBlank() }
      val langOptionsArr =
        nested?.optJSONArray("options") ?: obj.optJSONArray("options_$code")
      val langOptions =
        if (langOptionsArr != null && langOptionsArr.length() >= 2) {
          parseOptionsArray(langOptionsArr, "${section.title} Q$indexInSection ($code)")
        } else {
          options
        }
      val langExp =
        nested?.optString("explanation", "")?.takeIf { it.isNotBlank() }
          ?: obj.optString("explanation_$code", "").takeIf { it.isNotBlank() }
          ?: explanation

      if (langText != null || langOptionsArr != null) {
        translations[lang] =
          QuestionContent(
            text = (langText ?: text).trim(),
            options = langOptions,
            explanation = langExp.trim(),
          )
      }
    }

    return ExamQuestion(
      id = customId,
      section = section,
      text = text.trim(),
      options = options,
      correctIndex = correctIndex,
      explanation = explanation.trim(),
      translations = translations,
    )
  }

  private fun parseOptionsArray(optionsArr: JSONArray, contextLabel: String): List<String> {
    if (optionsArr.length() < 2) {
      throw IllegalArgumentException("$contextLabel must have at least 2 options.")
    }
    return buildList {
      for (i in 0 until minOf(optionsArr.length(), 4)) {
        val optText = optionsArr.optString(i, "").trim()
        if (optText.isEmpty()) {
          throw IllegalArgumentException("$contextLabel option ${i + 1} cannot be blank.")
        }
        add(optText)
      }
    }
  }

  private fun parseCorrectIndex(
    obj: JSONObject,
    optionCount: Int,
    section: ExamSection,
    indexInSection: Int,
  ): Int {
    if (obj.has("correctIndex") && !obj.isNull("correctIndex")) {
      val idx = obj.optInt("correctIndex", -1)
      if (idx in 0 until optionCount) return idx
      throw IllegalArgumentException(
        "${section.title} Q$indexInSection has out-of-range 'correctIndex' ($idx)."
      )
    }

    val rawAnswer =
      listOf("correct", "answer", "ans")
        .firstOrNull { obj.has(it) && !obj.isNull(it) }
        ?.let { obj.get(it) }
        ?: throw IllegalArgumentException(
          "${section.title} Q$indexInSection is missing 'correctIndex' (0-${optionCount - 1})."
        )

    return when (rawAnswer) {
      is Number -> {
        val num = rawAnswer.toInt()
        when {
          num in 0 until optionCount -> num
          num == optionCount -> num - 1
          else ->
            throw IllegalArgumentException(
              "${section.title} Q$indexInSection has invalid answer index ($num)."
            )
        }
      }
      is String -> {
        val clean = rawAnswer.trim().uppercase()
        when (clean) {
          "A" -> 0
          "B" -> 1
          "C" -> 2
          "D" -> 3
          else -> {
            val parsedInt = clean.toIntOrNull()
            if (parsedInt != null && parsedInt in 0 until optionCount) {
              parsedInt
            } else {
              throw IllegalArgumentException(
                "${section.title} Q$indexInSection has invalid answer '$rawAnswer'. Use 0-${optionCount - 1} or A-D."
              )
            }
          }
        }
      }
      else ->
        throw IllegalArgumentException(
          "${section.title} Q$indexInSection has invalid answer format."
        )
    }
  }

  private fun matchSection(rawKey: String): ExamSection? {
    return when (rawKey.trim().lowercase()) {
      "math", "maths", "mathematics", "quant", "quantitative aptitude" -> ExamSection.MATH
      "reasoning", "reas", "general intelligence", "general intelligence & reasoning" ->
        ExamSection.REASONING
      "gk", "ga", "general awareness", "general knowledge" -> ExamSection.GK
      "hindi", "general hindi", "हिन्दी", "हिंदी" -> ExamSection.HINDI
      else -> null
    }
  }
}
