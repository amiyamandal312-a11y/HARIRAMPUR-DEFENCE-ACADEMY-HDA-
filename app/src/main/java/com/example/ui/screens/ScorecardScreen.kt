package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExamStrings
import com.example.data.LocalizedExamStrings
import com.example.model.ExamLanguage
import com.example.model.ExamResultSummary
import com.example.model.ExamScoring
import com.example.model.ExamSection
import com.example.model.QuestionReviewItem
import com.example.model.QuestionStatus
import com.example.model.SectionSummary
import com.example.ui.components.CompactLanguageSwitcher
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SscBlue
import com.example.ui.theme.SscBlueLight
import com.example.ui.theme.SscNavy
import com.example.ui.theme.SscNavyDark
import com.example.ui.theme.StatusAnsweredGreen
import com.example.ui.theme.StatusAnsweredGreenSoft
import com.example.ui.theme.StatusMarkedPurple
import com.example.ui.theme.StatusMarkedPurpleSoft
import com.example.ui.theme.StatusNotAnsweredRed
import com.example.ui.theme.StatusNotAnsweredRedSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TimerWarningAmber
import java.util.Locale
import kotlinx.coroutines.launch

enum class ReviewFilter {
  ALL,
  WRONG,
  CORRECT,
  UNATTEMPTED,
  MARKED,
  ;

  fun label(strings: LocalizedExamStrings): String =
    when (this) {
      ALL -> strings.filterAll
      WRONG -> strings.filterWrong
      CORRECT -> strings.filterCorrect
      UNATTEMPTED -> strings.filterUnattempted
      MARKED -> strings.filterMarked
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ScorecardScreen(
  summary: ExamResultSummary,
  selectedLanguage: ExamLanguage,
  isAdmin: Boolean,
  onSelectLanguage: (ExamLanguage) -> Unit,
  onRetakeExam: () -> Unit,
  onOpenJsonImport: () -> Unit,
  onBackHome: () -> Unit,
) {
  BackHandler { onBackHome() }

  val strings = ExamStrings.forLanguage(selectedLanguage)
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Scorecard, 1 = Answer Key
  var selectedOutcomeFilter by remember { mutableStateOf(ReviewFilter.ALL) }
  var selectedSectionFilter by remember { mutableStateOf<ExamSection?>(null) }

  val answerKeyListState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  val filteredReviewItems =
    remember(summary.reviewItems, selectedOutcomeFilter, selectedSectionFilter) {
      summary.reviewItems.filter { item ->
        val matchesSection =
          selectedSectionFilter == null || item.section == selectedSectionFilter
        val matchesOutcome =
          when (selectedOutcomeFilter) {
            ReviewFilter.ALL -> true
            ReviewFilter.WRONG -> item.isAttempted && !item.isCorrect
            ReviewFilter.CORRECT -> item.isCorrect
            ReviewFilter.UNATTEMPTED -> !item.isAttempted
            ReviewFilter.MARKED -> item.status == QuestionStatus.MARKED_FOR_REVIEW
          }
        matchesSection && matchesOutcome
      }
    }

  val positiveMarks = summary.correct * ExamScoring.MARKS_PER_CORRECT
  val negativeDeduction = summary.wrong * ExamScoring.NEGATIVE_MARK_PER_WRONG

  Column(modifier = Modifier.fillMaxSize().background(CanvasBackground)) {
    // 1. Top Score Hero Header
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Brush.verticalGradient(listOf(SscNavy, SscNavyDark)))
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
      Column(modifier = Modifier.widthIn(max = 720.dp).align(Alignment.Center)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.scorecardTitle,
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          CompactLanguageSwitcher(
            selectedLanguage = selectedLanguage,
            onLanguageSelected = onSelectLanguage,
            darkSurface = true,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column {
            Text(
              text =
                "${formatScore(summary.totalScore)} / ${formatScore(summary.maxScore)}",
              color = Color.White,
              fontFamily = JetBrainsMono,
              fontWeight = FontWeight.Bold,
              fontSize = 28.sp,
              modifier = Modifier.testTag("final_score_text"),
            )
            Text(
              text = strings.netScoreNote,
              color = Color.White.copy(alpha = 0.8f),
              fontSize = 12.sp,
            )
          }

          Surface(
            color = Color.White.copy(alpha = 0.14f),
            shape = RoundedCornerShape(10.dp),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalAlignment = Alignment.End,
            ) {
              Text(
                text = String.format(Locale.US, "%.1f%%", summary.accuracyPercent),
                color = Color.White,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
              )
              Text(
                text = strings.accuracyLabel,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 11.sp,
              )
            }
          }
        }
      }
    }

    // 2. Dedicated 2-Tab Bar: Scorecard | Answer Key
    SecondaryTabRow(
      selectedTabIndex = selectedTab,
      containerColor = SurfaceWhite,
      contentColor = SscNavy,
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        modifier = Modifier.testTag("tab_scorecard"),
        text = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.Assessment,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.scorecardTabTitle,
              fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
            )
          }
        },
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        modifier = Modifier.testTag("tab_answer_key"),
        text = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.AutoMirrored.Filled.FactCheck,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.answerKeyTabTitle,
              fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
            )
          }
        },
      )
    }

    // 3. Tab Content
    if (selectedTab == 0) {
      // TAB 1: SCORECARD & SECTION PERFORMANCE
      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Card(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ScoreStatBox(
                  value = summary.correct.toString(),
                  label = strings.correctScoreLabel,
                  bg = StatusAnsweredGreenSoft,
                  fg = StatusAnsweredGreen,
                  modifier = Modifier.weight(1f),
                )
                ScoreStatBox(
                  value = summary.wrong.toString(),
                  label = strings.wrongScoreLabel,
                  bg = StatusNotAnsweredRedSoft,
                  fg = StatusNotAnsweredRed,
                  modifier = Modifier.weight(1f),
                )
                ScoreStatBox(
                  value = summary.unattempted.toString(),
                  label = strings.skippedLabel,
                  bg = Color(0xFFF1F5F9),
                  fg = TextSecondary,
                  modifier = Modifier.weight(1f),
                )
              }

              // Positive vs Negative Marking Breakdown Row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  modifier = Modifier.weight(1f),
                  color = StatusAnsweredGreenSoft.copy(alpha = 0.6f),
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = strings.positiveMarksLabel,
                      fontSize = 11.sp,
                      color = StatusAnsweredGreen,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text = "+${formatScore(positiveMarks)}",
                      fontFamily = JetBrainsMono,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = StatusAnsweredGreen,
                    )
                  }
                }
                Surface(
                  modifier = Modifier.weight(1f),
                  color = StatusNotAnsweredRedSoft.copy(alpha = 0.6f),
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = strings.negativeDeductionLabel,
                      fontSize = 11.sp,
                      color = StatusNotAnsweredRed,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text = "−${formatScore(negativeDeduction)}",
                      fontFamily = JetBrainsMono,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = StatusNotAnsweredRed,
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = strings.attemptedOf(summary.attempted, summary.totalQuestions),
                  style = MaterialTheme.typography.labelLarge,
                  color = TextPrimary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    Icons.Default.Timer,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = strings.totalTimeLabel(formatSecondsMmSs(summary.totalTimeUsedSeconds)),
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = TextSecondary,
                  )
                }
              }
            }
          }
        }

        // Quick Answer Key Status Map Preview + Jump CTA
        item {
          AnswerKeyQuickMapCard(
            reviewItems = summary.reviewItems,
            selectedLanguage = selectedLanguage,
            strings = strings,
            onQuestionTap = { item ->
              selectedOutcomeFilter = ReviewFilter.ALL
              selectedSectionFilter = null
              selectedTab = 1
              val targetIndex = summary.reviewItems.indexOf(item)
              if (targetIndex >= 0) {
                coroutineScope.launch {
                  answerKeyListState.animateScrollToItem(targetIndex + 2)
                }
              }
            },
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          )
        }

        item {
          Button(
            onClick = { selectedTab = 1 },
            colors = ButtonDefaults.buttonColors(containerColor = SscBlue),
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .height(48.dp)
                .testTag("jump_to_answer_key_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = strings.viewFullAnswerKeyCta, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        item {
          Text(
            text = strings.sectionWisePerformance,
            style = MaterialTheme.typography.titleMedium,
            color = SscNavy,
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          )
        }

        itemsIndexed(summary.sectionSummaries, key = { _, sec -> sec.section.name }) { _, secSummary ->
          SectionBreakdownCard(
            summary = secSummary,
            selectedLanguage = selectedLanguage,
            strings = strings,
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          )
        }
      }
    } else {
      // TAB 2: DEDICATED ANSWER KEY & RIGHT/WRONG QUESTION LIST
      LazyColumn(
        state = answerKeyListState,
        modifier = Modifier.weight(1f).fillMaxWidth().testTag("answer_key_list"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Quick Status Map at top of Answer Key
        item {
          AnswerKeyQuickMapCard(
            reviewItems = summary.reviewItems,
            selectedLanguage = selectedLanguage,
            strings = strings,
            onQuestionTap = { item ->
              selectedOutcomeFilter = ReviewFilter.ALL
              selectedSectionFilter = null
              val targetIndex = summary.reviewItems.indexOf(item)
              if (targetIndex >= 0) {
                coroutineScope.launch {
                  answerKeyListState.animateScrollToItem(targetIndex + 2)
                }
              }
            },
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          )
        }

        // Filter Chips
        item {
          Column(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.detailedAnswerReview(filteredReviewItems.size),
              style = MaterialTheme.typography.titleMedium,
              color = SscNavy,
            )

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ReviewFilter.entries.forEach { filter ->
                FilterChip(
                  selected = selectedOutcomeFilter == filter,
                  onClick = { selectedOutcomeFilter = filter },
                  label = { Text(filter.label(strings)) },
                  modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = SscNavy,
                      selectedLabelColor = Color.White,
                    ),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = selectedSectionFilter == null,
                onClick = { selectedSectionFilter = null },
                label = { Text(strings.filterAllSections) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SscBlue,
                    selectedLabelColor = Color.White,
                  ),
              )
              summary.sectionSummaries.forEach { sec ->
                FilterChip(
                  selected = selectedSectionFilter == sec.section,
                  onClick = { selectedSectionFilter = sec.section },
                  label = { Text(sec.section.localizedTitle(selectedLanguage)) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = SscBlue,
                      selectedLabelColor = Color.White,
                    ),
                )
              }
            }
          }
        }

        if (filteredReviewItems.isEmpty()) {
          item {
            Card(
              modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, BorderSlate),
            ) {
              Text(
                text = strings.noMatchingQuestions,
                color = TextSecondary,
                modifier = Modifier.padding(20.dp),
              )
            }
          }
        } else {
          itemsIndexed(
            items = filteredReviewItems,
            key = { _, it -> "${it.section.name}_${it.question.id}_${it.questionNumber}" },
          ) { _, item ->
            AnswerReviewCard(
              item = item,
              selectedLanguage = selectedLanguage,
              strings = strings,
              modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            )
          }
        }
      }
    }

    // 4. Bottom Actions Bar
    Surface(
      color = SurfaceWhite,
      shadowElevation = 8.dp,
      border = BorderStroke(1.dp, BorderSlate),
    ) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onBackHome,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.height(48.dp).testTag("scorecard_home_button"),
        ) {
          Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(18.dp))
        }

        if (isAdmin) {
          OutlinedButton(
            onClick = onOpenJsonImport,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("scorecard_import_json_button"),
          ) {
            Icon(
              Icons.Default.DataObject,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.importJsonButton, maxLines = 1)
          }
        }

        Button(
          onClick = onRetakeExam,
          colors = ButtonDefaults.buttonColors(containerColor = SscNavy),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("retake_exam_button"),
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.retakeExamButton, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnswerKeyQuickMapCard(
  reviewItems: List<QuestionReviewItem>,
  selectedLanguage: ExamLanguage,
  strings: LocalizedExamStrings,
  onQuestionTap: (QuestionReviewItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val grouped = remember(reviewItems) { reviewItems.groupBy { it.section } }

  Card(
    modifier = modifier,
    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, BorderSlate),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(
        text = strings.answerKeyMapTitle,
        style = MaterialTheme.typography.titleMedium,
        color = SscNavy,
      )
      Text(
        text = strings.answerKeyMapHint,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )

      // Compact Legend
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MapLegendDot(color = StatusAnsweredGreen, label = strings.rightBadge)
        MapLegendDot(color = StatusNotAnsweredRed, label = strings.wrongBadge)
        MapLegendDot(color = Color(0xFF94A3B8), label = strings.skippedBadge)
      }

      HorizontalDivider(color = BorderSlate)

      grouped.forEach { (section, items) ->
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = section.localizedTitle(selectedLanguage),
            style = MaterialTheme.typography.labelLarge,
            color = SscNavy,
            fontWeight = FontWeight.Bold,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items.forEach { item ->
              val (bg, fg, symbol) =
                when {
                  !item.isAttempted -> Triple(Color(0xFFF1F5F9), TextSecondary, "—")
                  item.isCorrect -> Triple(StatusAnsweredGreen, Color.White, "✓")
                  else -> Triple(StatusNotAnsweredRed, Color.White, "✗")
                }

              Surface(
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onQuestionTap(item) },
                color = bg,
                shape = RoundedCornerShape(8.dp),
                border =
                  if (!item.isAttempted) BorderStroke(1.dp, BorderSlate) else null,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = "Q${item.questionNumber}",
                    color = fg,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                  )
                  Text(
                    text = symbol,
                    color = fg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier =
        Modifier
          .size(10.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(color)
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(text = label, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
  }
}

@Composable
private fun ScoreStatBox(
  value: String,
  label: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(bg)
        .padding(vertical = 10.dp, horizontal = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = value,
      color = fg,
      fontFamily = JetBrainsMono,
      fontWeight = FontWeight.Bold,
      fontSize = 20.sp,
    )
    Text(
      text = label,
      color = fg,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun SectionBreakdownCard(
  summary: SectionSummary,
  selectedLanguage: ExamLanguage,
  strings: LocalizedExamStrings,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, BorderSlate),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = summary.section.localizedTitle(selectedLanguage),
            style = MaterialTheme.typography.titleMedium,
            color = SscNavy,
          )
          if (summary.autoSubmitted) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = TimerWarningAmber.copy(alpha = 0.14f),
              shape = RoundedCornerShape(6.dp),
            ) {
              Text(
                text = strings.autoSubmittedBadge,
                color = TimerWarningAmber,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }

        Text(
          text = "${formatScore(summary.score)} / ${formatScore(summary.maxScore)}",
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = if (summary.score >= 0) SscNavy else StatusNotAnsweredRed,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text =
            "${summary.attempted}/${summary.totalQuestions} • ✓ ${summary.correct} • ✗ ${summary.wrong}",
          fontSize = 12.sp,
          color = TextSecondary,
        )
        Text(
          text = "${strings.timeShort} ${formatSecondsMmSs(summary.timeUsedSeconds)}",
          fontFamily = JetBrainsMono,
          fontSize = 12.sp,
          color = TextSecondary,
        )
      }
    }
  }
}

@Composable
private fun AnswerReviewCard(
  item: QuestionReviewItem,
  selectedLanguage: ExamLanguage,
  strings: LocalizedExamStrings,
  modifier: Modifier = Modifier,
) {
  val localizedContent = item.question.contentFor(selectedLanguage)
  val optionLabels = listOf("A", "B", "C", "D")

  val (outcomeLabel, outcomeIcon, outcomeBg, outcomeFg) =
    when {
      !item.isAttempted ->
        Quad("${strings.skippedBadge} (0.00)", Icons.Default.RemoveCircleOutline, Color(0xFFF1F5F9), TextSecondary)
      item.isCorrect ->
        Quad("${strings.rightBadge} (+2.00)", Icons.Default.CheckCircle, StatusAnsweredGreenSoft, StatusAnsweredGreen)
      else ->
        Quad("${strings.wrongBadge} (−0.25)", Icons.Default.Cancel, StatusNotAnsweredRedSoft, StatusNotAnsweredRed)
    }

  val userChoiceText =
    item.selectedOptionIndex?.let { idx ->
      val letter = optionLabels.getOrElse(idx) { "${idx + 1}" }
      val opt = localizedContent.options.getOrNull(idx).orEmpty()
      "$letter) $opt"
    } ?: strings.notAttemptedLabel

  val correctChoiceText =
    localizedContent.options.getOrNull(item.question.correctIndex)?.let { opt ->
      val letter = optionLabels.getOrElse(item.question.correctIndex) {
        "${item.question.correctIndex + 1}"
      }
      "$letter) $opt"
    }.orEmpty()

  Card(
    modifier = modifier,
    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
    shape = RoundedCornerShape(12.dp),
    border =
      BorderStroke(
        width = 1.2.dp,
        color =
          when {
            !item.isAttempted -> BorderSlate
            item.isCorrect -> StatusAnsweredGreen.copy(alpha = 0.5f)
            else -> StatusNotAnsweredRed.copy(alpha = 0.5f)
          },
      ),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(color = SscBlueLight, shape = RoundedCornerShape(6.dp)) {
            Text(
              text = "${item.section.localizedTitle(selectedLanguage)} • Q${item.questionNumber}",
              color = SscNavy,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          if (item.status == QuestionStatus.MARKED_FOR_REVIEW) {
            Surface(color = StatusMarkedPurpleSoft, shape = RoundedCornerShape(6.dp)) {
              Text(
                text = strings.filterMarked,
                color = StatusMarkedPurple,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
              )
            }
          }
        }

        Surface(color = outcomeBg, shape = RoundedCornerShape(6.dp)) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              outcomeIcon,
              contentDescription = null,
              tint = outcomeFg,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = outcomeLabel,
              color = outcomeFg,
              fontFamily = JetBrainsMono,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
            )
          }
        }
      }

      Text(
        text = localizedContent.text,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = TextPrimary,
      )

      // Explicit Your Answer vs Correct Answer Key Summary Box
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, BorderSlate, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "${strings.yourAnswerLabel}:",
            fontSize = 12.sp,
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = userChoiceText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color =
              when {
                !item.isAttempted -> TextSecondary
                item.isCorrect -> StatusAnsweredGreen
                else -> StatusNotAnsweredRed
              },
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "${strings.correctAnswerLabel}:",
            fontSize = 12.sp,
            color = StatusAnsweredGreen,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = correctChoiceText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = StatusAnsweredGreen,
            modifier = Modifier.weight(1f),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        localizedContent.options.forEachIndexed { idx, optText ->
          val isCorrectOpt = idx == item.question.correctIndex
          val isUserSelected = idx == item.selectedOptionIndex
          val isWrongSelection = isUserSelected && !isCorrectOpt

          val rowBg =
            when {
              isCorrectOpt -> StatusAnsweredGreenSoft
              isWrongSelection -> StatusNotAnsweredRedSoft
              else -> Color(0xFFF8FAFC)
            }
          val rowBorder =
            when {
              isCorrectOpt -> StatusAnsweredGreen
              isWrongSelection -> StatusNotAnsweredRed
              else -> BorderSlate
            }

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(rowBg)
                .border(1.dp, rowBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${optionLabels.getOrElse(idx) { "${idx + 1}" }}.",
              fontFamily = JetBrainsMono,
              fontWeight = FontWeight.Bold,
              color = TextPrimary,
              fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = optText,
              color = TextPrimary,
              fontSize = 14.sp,
              fontWeight = if (isCorrectOpt || isUserSelected) FontWeight.SemiBold else FontWeight.Normal,
              modifier = Modifier.weight(1f),
            )
            if (isCorrectOpt) {
              Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Correct option",
                tint = StatusAnsweredGreen,
                modifier = Modifier.size(18.dp),
              )
            } else if (isWrongSelection) {
              Icon(
                Icons.Default.Cancel,
                contentDescription = "Your wrong answer",
                tint = StatusNotAnsweredRed,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      if (localizedContent.explanation.isNotBlank()) {
        HorizontalDivider(color = BorderSlate)
        Text(
          text = "${strings.explanationPrefix} ${localizedContent.explanation}",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
    }
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun formatScore(value: Double): String {
  return String.format(Locale.US, "%.2f", value)
}
