package com.example

import com.example.data.JsonParseResult
import com.example.data.JsonQuestionParser
import com.example.model.ExamLanguage
import com.example.model.ExamPhase
import com.example.model.ExamSection
import com.example.model.QuestionStatus
import com.example.viewmodel.ExamViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SscCbtExamTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `default question bank has 4 sections with 5 questions each`() {
    val vm = ExamViewModel()
    val bank = vm.uiState.value.questionBank
    assertEquals(4, bank.size)
    ExamSection.entries.forEach { sec ->
      assertEquals(5, bank[sec]?.size)
    }
    assertEquals(20, vm.uiState.value.totalLoadedQuestions)
  }

  @Test
  fun `question palette status transitions and scoring work accurately`() = runTest {
    val vm = ExamViewModel()
    vm.startExam()

    val mathSection = vm.uiState.value.currentSection!!
    assertEquals(ExamSection.MATH, mathSection.section)
    // Q1 visited -> Not Answered; Q2 -> Not Visited
    assertEquals(
      QuestionStatus.NOT_ANSWERED,
      mathSection.responses[mathSection.questions[0].id]?.status,
    )
    assertEquals(
      QuestionStatus.NOT_VISITED,
      mathSection.responses[mathSection.questions[1].id]?.status,
    )

    // Answer Q1 correctly (+2.0) and Save & Next
    val q1Correct = mathSection.questions[0].correctIndex
    vm.selectOption(q1Correct)
    vm.saveAndNext()

    val afterQ1 = vm.uiState.value.currentSection!!
    assertEquals(QuestionStatus.ANSWERED, afterQ1.responses[afterQ1.questions[0].id]?.status)
    assertEquals(1, afterQ1.currentQuestionIndex)

    // Answer Q2 wrongly (-0.25) and Mark for Review & Next
    val q2Wrong = (afterQ1.questions[1].correctIndex + 1) % 4
    vm.selectOption(q2Wrong)
    vm.markForReviewAndNext()

    val afterQ2 = vm.uiState.value.currentSection!!
    assertEquals(
      QuestionStatus.MARKED_FOR_REVIEW,
      afterQ2.responses[afterQ2.questions[1].id]?.status,
    )
    assertEquals(2, afterQ2.currentQuestionIndex)

    // Select option on Q3 then Clear Response
    vm.selectOption(0)
    vm.clearResponse()
    assertNull(vm.uiState.value.selectedOptionPending)

    // Submit remaining sections to reach RESULTS
    vm.submitCurrentSection(autoByTimer = false) // Math -> Reasoning
    assertEquals(ExamSection.REASONING, vm.uiState.value.currentSection?.section)
    assertTrue(vm.uiState.value.sections[0].isLocked)

    vm.submitCurrentSection(autoByTimer = false) // Reasoning -> GK
    vm.submitCurrentSection(autoByTimer = false) // GK -> Hindi
    vm.submitCurrentSection(autoByTimer = false) // Hindi -> RESULTS

    val finalState = vm.uiState.value
    assertEquals(ExamPhase.RESULTS, finalState.phase)
    val summary = finalState.resultSummary
    assertNotNull(summary)
    assertEquals(1, summary!!.correct)
    assertEquals(1, summary.wrong)
    assertEquals(18, summary.unattempted)
    assertEquals(1.75, summary.totalScore, 0.001)
  }

  @Test
  fun `15 minute timer auto-submits and locks current section`() = runTest {
    val vm = ExamViewModel()
    vm.startExam()
    assertEquals(ExamSection.MATH, vm.uiState.value.currentSection?.section)

    // Advance 900 seconds (15 minutes)
    advanceTimeBy(900_000L + 100L)

    val state = vm.uiState.value
    assertTrue(state.sections[0].isLocked)
    assertTrue(state.sections[0].autoSubmittedByTimer)
    assertEquals(ExamSection.REASONING, state.currentSection?.section)
  }

  @Test
  fun `json parser imports section object and array formats`() {
    val result = JsonQuestionParser.parse(JsonQuestionParser.sampleSchemaTemplate)
    assertTrue(result is JsonParseResult.Success)
    val success = result as JsonParseResult.Success
    assertEquals(4, success.totalImported)

    val arrayJson =
      """
      [
        {"section": "Math", "question": "2+2?", "options": ["3","4","5","6"], "answer": "B"},
        {"section": "Hindi", "question": "सही विलोम?", "options": ["अ","ब","स","द"], "correct": 0}
      ]
      """
        .trimIndent()
    val arrResult = JsonQuestionParser.parse(arrayJson)
    assertTrue(arrResult is JsonParseResult.Success)
    val arrSuccess = arrResult as JsonParseResult.Success
    assertEquals(1, arrSuccess.bank[ExamSection.MATH]?.first()?.correctIndex)
    assertEquals(0, arrSuccess.bank[ExamSection.HINDI]?.first()?.correctIndex)
  }

  @Test
  fun `switching language changes question text and options across English Hindi and Bengali`() =
    runTest {
      val vm = ExamViewModel()
      vm.startExam()

      val q1 = vm.uiState.value.currentSection!!.currentQuestion!!
      val enText = q1.contentFor(ExamLanguage.ENGLISH).text
      val hiText = q1.contentFor(ExamLanguage.HINDI).text
      val bnText = q1.contentFor(ExamLanguage.BENGALI).text

      assertTrue(enText.contains("train 180 m", ignoreCase = true))
      assertTrue(hiText.contains("ट्रेन"))
      assertTrue(bnText.contains("ট্রেন"))

      vm.setLanguage(ExamLanguage.HINDI)
      assertEquals(ExamLanguage.HINDI, vm.uiState.value.selectedLanguage)

      vm.setLanguage(ExamLanguage.BENGALI)
      assertEquals(ExamLanguage.BENGALI, vm.uiState.value.selectedLanguage)
    }

  @Test
  fun `json parser parses optional Hindi and Bengali translations`() {
    val result = JsonQuestionParser.parse(JsonQuestionParser.sampleSchemaTemplate)
    assertTrue(result is JsonParseResult.Success)
    val success = result as JsonParseResult.Success
    val mathQ = success.bank[ExamSection.MATH]!!.first()

    assertEquals("What is 25% of 240?", mathQ.contentFor(ExamLanguage.ENGLISH).text)
    assertEquals("240 का 25% क्या है?", mathQ.contentFor(ExamLanguage.HINDI).text)
    assertEquals("240-এর 25% কত?", mathQ.contentFor(ExamLanguage.BENGALI).text)
  }

  @Test
  fun `cloud question set round trip preserves sections answers and translations`() {
    val parsed = JsonQuestionParser.parse(JsonQuestionParser.sampleSchemaTemplate) as JsonParseResult.Success
    val firestoreList = com.example.model.questionBankToFirestoreList(parsed.bank)
    val cloudSet =
      com.example.model.CloudQuestionSet(
        id = "set_1",
        title = "Mock Set 1",
        published = true,
        questionCount = firestoreList.size.toLong(),
        questions = firestoreList,
      )

    val restoredBank = cloudSet.toQuestionBank()
    assertEquals(4, restoredBank.size)
    val mathQ = restoredBank[ExamSection.MATH]!!.first()
    assertEquals(1, mathQ.correctIndex)
    assertEquals("What is 25% of 240?", mathQ.contentFor(ExamLanguage.ENGLISH).text)
    assertEquals("240 का 25% क्या है?", mathQ.contentFor(ExamLanguage.HINDI).text)
    assertEquals("240-এর 25% কত?", mathQ.contentFor(ExamLanguage.BENGALI).text)
  }
}
