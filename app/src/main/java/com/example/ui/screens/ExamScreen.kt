package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExamStrings
import com.example.data.LocalizedExamStrings
import com.example.model.ExamLanguage
import com.example.model.QuestionStatus
import com.example.model.SectionRuntimeState
import com.example.ui.components.CompactLanguageSwitcher
import com.example.ui.components.QuestionPaletteContent
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SscBlue
import com.example.ui.theme.SscBlueLight
import com.example.ui.theme.SscBlueSurface
import com.example.ui.theme.SscNavy
import com.example.ui.theme.SscNavyDark
import com.example.ui.theme.StatusAnsweredGreen
import com.example.ui.theme.StatusAnsweredGreenSoft
import com.example.ui.theme.StatusMarkedPurple
import com.example.ui.theme.StatusMarkedPurpleSoft
import com.example.ui.theme.StatusNotAnsweredRed
import com.example.ui.theme.StatusNotAnsweredRedSoft
import com.example.ui.theme.StatusNotVisitedBorder
import com.example.ui.theme.StatusNotVisitedWhite
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TimerDangerRed
import com.example.ui.theme.TimerWarningAmber
import com.example.viewmodel.ExamUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamScreen(
  uiState: ExamUiState,
  onSelectLanguage: (ExamLanguage) -> Unit,
  onSelectOption: (Int) -> Unit,
  onSaveAndNext: () -> Unit,
  onMarkForReviewAndNext: () -> Unit,
  onClearResponse: () -> Unit,
  onPreviousQuestion: () -> Unit,
  onJumpToQuestion: (Int) -> Unit,
  onSubmitSection: () -> Unit,
  onAdjustFontSize: (Int) -> Unit,
  onDismissBanner: () -> Unit,
  onExitExam: () -> Unit,
) {
  val activeSection = uiState.currentSection ?: return
  val currentQuestion = activeSection.currentQuestion ?: return
  val isFinalSection = uiState.currentSectionIndex >= uiState.sections.lastIndex
  val lang = uiState.selectedLanguage
  val strings = ExamStrings.forLanguage(lang)
  val localizedContent = currentQuestion.contentFor(lang)

  var showPaletteSheet by remember { mutableStateOf(false) }
  var showSubmitDialog by remember { mutableStateOf(false) }
  var showExitDialog by remember { mutableStateOf(false) }
  var sectionLockNotice by remember { mutableStateOf<String?>(null) }

  BackHandler { showExitDialog = true }

  val currentStatus =
    activeSection.responses[currentQuestion.id]?.status ?: QuestionStatus.NOT_VISITED

  Column(modifier = Modifier.fillMaxSize().background(CanvasBackground)) {
    // 1. Official SSC CBT Top Header Bar
    Surface(color = SscNavy, shadowElevation = 4.dp) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.secPrefix(uiState.currentSectionIndex + 1, uiState.sections.size),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = activeSection.section.localizedFullTitle(lang),
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Strict 15-Minute Countdown Timer Pill
        val timerBg =
          when {
            activeSection.remainingSeconds <= 60 -> TimerDangerRed
            activeSection.remainingSeconds <= 180 -> TimerWarningAmber
            else -> SscNavyDark
          }
        Surface(
          color = timerBg,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
          modifier = Modifier.testTag("section_timer_pill"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              Icons.Default.Timer,
              contentDescription = "Remaining section time",
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = formatSecondsMmSs(activeSection.remainingSeconds),
              color = Color.White,
              fontFamily = JetBrainsMono,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
          onClick = { showSubmitDialog = true },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = Color.White,
              contentColor = SscNavy,
            ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.height(38.dp).testTag("header_submit_button"),
        ) {
          Text(
            text = if (isFinalSection) strings.submitButton else strings.lockSectionButton,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
          )
        }
      }
    }

    // 2. Section Strip (Math | Reasoning | GK | Hindi)
    Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderSlate)) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        uiState.sections.forEachIndexed { idx, secState ->
          val isActive = idx == uiState.currentSectionIndex
          val isLocked = secState.isLocked
          val isUpcoming = idx > uiState.currentSectionIndex
          val chipBg =
            when {
              isActive -> SscBlue
              isLocked -> StatusAnsweredGreenSoft
              else -> Color(0xFFF1F5F9)
            }
          val chipText =
            when {
              isActive -> Color.White
              isLocked -> StatusAnsweredGreen
              else -> TextSecondary
            }
          val chipBorder =
            when {
              isActive -> SscBlue
              isLocked -> StatusAnsweredGreen.copy(alpha = 0.45f)
              else -> BorderSlate
            }

          Row(
            modifier =
              Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(chipBg)
                .border(1.dp, chipBorder, RoundedCornerShape(8.dp))
                .clickable {
                  if (isLocked) {
                    sectionLockNotice =
                      strings.lockedCannotRevisit(secState.section.localizedTitle(lang))
                  } else if (isUpcoming) {
                    sectionLockNotice =
                      strings.completeActiveFirst(activeSection.section.localizedTitle(lang))
                  }
                }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (isLocked) {
              Icon(
                Icons.Default.Lock,
                contentDescription = "Locked",
                tint = chipText,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
            } else if (isUpcoming) {
              Icon(
                Icons.Default.Schedule,
                contentDescription = "Upcoming",
                tint = chipText,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
              text = secState.section.localizedTitle(lang),
              color = chipText,
              fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
              fontSize = 13.sp,
            )
          }
        }
      }
    }

    // Transition or lock notice banner
    val bannerText = uiState.sectionBannerMessage ?: sectionLockNotice
    AnimatedVisibility(visible = bannerText != null) {
      Surface(color = SscBlueLight, border = BorderStroke(1.dp, SscBlue.copy(alpha = 0.4f))) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = bannerText.orEmpty(),
            color = SscNavyDark,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = {
              onDismissBanner()
              sectionLockNotice = null
            },
            modifier = Modifier.size(32.dp),
          ) {
            Icon(
              Icons.Default.Close,
              contentDescription = "Dismiss notification",
              tint = SscNavy,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }

    // 3. Adaptive Main Exam Body + Question Palette
    BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
      val showSidePalette = maxWidth >= 720.dp

      Row(modifier = Modifier.fillMaxSize()) {
        // Left / Primary Question Pane
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          // Question Meta Bar
          Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderSlate)) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text =
                      "Q. ${activeSection.currentQuestionIndex + 1} / ${activeSection.questions.size}",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SscNavy,
                    modifier = Modifier.testTag("question_counter_text"),
                  )
                  QuestionStatusChip(status = currentStatus, strings = strings)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                  TextButton(
                    onClick = { onAdjustFontSize(-1) },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.size(width = 40.dp, height = 36.dp),
                  ) {
                    Text("A-", fontWeight = FontWeight.Bold, color = TextSecondary)
                  }
                  TextButton(
                    onClick = { onAdjustFontSize(1) },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.size(width = 40.dp, height = 36.dp),
                  ) {
                    Text("A+", fontWeight = FontWeight.Bold, color = SscNavy)
                  }

                  if (!showSidePalette) {
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedButton(
                      onClick = { showPaletteSheet = true },
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                      shape = RoundedCornerShape(8.dp),
                      border = BorderStroke(1.dp, SscBlue),
                      modifier = Modifier.height(38.dp).testTag("open_palette_button"),
                    ) {
                      Icon(
                        Icons.Default.GridView,
                        contentDescription = "Open Question Palette",
                        tint = SscBlue,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(
                        text = strings.paletteButton,
                        color = SscBlue,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                      )
                    }
                  }
                }
              }

              // Mid-Exam Language Switcher Strip (English | हिन्दी | বাংলা)
              HorizontalDivider(color = BorderSlate.copy(alpha = 0.6f))
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = strings.viewInLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = TextSecondary,
                  fontWeight = FontWeight.SemiBold,
                )
                CompactLanguageSwitcher(
                  selectedLanguage = lang,
                  onLanguageSelected = onSelectLanguage,
                )
              }
            }
          }

          // Scrollable Question & 4 Options
          Column(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // Marks Pill Row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(color = StatusAnsweredGreenSoft, shape = RoundedCornerShape(6.dp)) {
                Text(
                  text = strings.marksPositiveBadge,
                  color = StatusAnsweredGreen,
                  fontFamily = JetBrainsMono,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              Surface(color = StatusNotAnsweredRedSoft, shape = RoundedCornerShape(6.dp)) {
                Text(
                  text = strings.marksNegativeBadge,
                  color = StatusNotAnsweredRed,
                  fontFamily = JetBrainsMono,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }

            // Question Card
            Card(
              colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, BorderSlate),
            ) {
              Text(
                text = localizedContent.text,
                fontSize = (16 + uiState.fontSizeOffsetSp).sp,
                lineHeight = (24 + uiState.fontSizeOffsetSp).sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                modifier = Modifier.fillMaxWidth().padding(16.dp).testTag("question_text"),
              )
            }

            // Options List
            val optionLabels = listOf("A", "B", "C", "D")
            localizedContent.options.forEachIndexed { idx, optionText ->
              val isSelected = uiState.selectedOptionPending == idx
              val optLabel = optionLabels.getOrElse(idx) { "${idx + 1}" }

              Surface(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectOption(idx) }
                    .testTag("option_card_$idx"),
                color = if (isSelected) SscBlueSurface else SurfaceWhite,
                shape = RoundedCornerShape(12.dp),
                border =
                  BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) SscBlue else BorderSlate,
                  ),
              ) {
                Row(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  RadioButton(
                    selected = isSelected,
                    onClick = { onSelectOption(idx) },
                    colors = RadioButtonDefaults.colors(selectedColor = SscBlue),
                  )
                  Box(
                    modifier =
                      Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) SscBlue else Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = optLabel,
                      color = if (isSelected) Color.White else TextPrimary,
                      fontFamily = JetBrainsMono,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.sp,
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Text(
                    text = optionText,
                    fontSize = (15 + uiState.fontSizeOffsetSp).sp,
                    lineHeight = (21 + uiState.fontSizeOffsetSp).sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
          }

          // 4. Bottom SSC CBT Action Controls
          Surface(
            color = SurfaceWhite,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, BorderSlate),
          ) {
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .navigationBarsPadding()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = onPreviousQuestion,
                  enabled = activeSection.currentQuestionIndex > 0,
                  contentPadding = PaddingValues(horizontal = 8.dp),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.height(48.dp).testTag("prev_question_button"),
                ) {
                  Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous question",
                  )
                }

                OutlinedButton(
                  onClick = onClearResponse,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, BorderSlate),
                  contentPadding = PaddingValues(horizontal = 10.dp),
                  modifier = Modifier.weight(1f).height(48.dp).testTag("clear_response_button"),
                ) {
                  Text(
                    text = strings.clearResponse,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                Button(
                  onClick = onMarkForReviewAndNext,
                  colors = ButtonDefaults.buttonColors(containerColor = StatusMarkedPurple),
                  shape = RoundedCornerShape(10.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp),
                  modifier =
                    Modifier.weight(1.25f).height(48.dp).testTag("mark_review_next_button"),
                ) {
                  Icon(
                    Icons.Default.BookmarkAdd,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = strings.reviewAndNext,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              Button(
                onClick = onSaveAndNext,
                colors = ButtonDefaults.buttonColors(containerColor = StatusAnsweredGreen),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_and_next_button"),
              ) {
                Text(
                  text = strings.saveAndNext,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                  Icons.AutoMirrored.Filled.KeyboardArrowRight,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }

        // Persistent Side Palette on Tablets / Foldables
        if (showSidePalette) {
          Surface(
            modifier = Modifier.width(320.dp).fillMaxHeight(),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderSlate),
          ) {
            QuestionPaletteContent(
              sectionState = activeSection,
              selectedLanguage = lang,
              isFinalSection = isFinalSection,
              onQuestionSelected = { idx -> onJumpToQuestion(idx) },
              onSubmitSectionClick = { showSubmitDialog = true },
            )
          }
        }
      }
    }
  }

  // Mobile Question Palette Bottom Sheet
  if (showPaletteSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showPaletteSheet = false },
      sheetState = sheetState,
      containerColor = SurfaceWhite,
    ) {
      Box(modifier = Modifier.navigationBarsPadding()) {
        QuestionPaletteContent(
          sectionState = activeSection,
          selectedLanguage = lang,
          isFinalSection = isFinalSection,
          onQuestionSelected = { idx ->
            onJumpToQuestion(idx)
            showPaletteSheet = false
          },
          onSubmitSectionClick = {
            showPaletteSheet = false
            showSubmitDialog = true
          },
        )
      }
    }
  }

  // Submit Section / Exam Confirmation Dialog
  if (showSubmitDialog) {
    SectionSubmitConfirmDialog(
      sectionState = activeSection,
      selectedLanguage = lang,
      strings = strings,
      isFinalSection = isFinalSection,
      onConfirm = {
        showSubmitDialog = false
        onSubmitSection()
      },
      onDismiss = { showSubmitDialog = false },
    )
  }

  // Exit Exam Confirmation Dialog
  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      title = { Text(strings.exitExamTitle) },
      text = { Text(strings.exitExamBody) },
      confirmButton = {
        Button(
          onClick = {
            showExitDialog = false
            onExitExam()
          },
          colors = ButtonDefaults.buttonColors(containerColor = StatusNotAnsweredRed),
        ) {
          Text(strings.exitExamConfirm)
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitDialog = false }) { Text(strings.continueTest) }
      },
    )
  }
}

@Composable
private fun QuestionStatusChip(status: QuestionStatus, strings: LocalizedExamStrings) {
  val label = strings.statusLabel(status)
  val (bg, fg, border) =
    when (status) {
      QuestionStatus.ANSWERED ->
        Triple(StatusAnsweredGreenSoft, StatusAnsweredGreen, StatusAnsweredGreen)
      QuestionStatus.NOT_ANSWERED ->
        Triple(StatusNotAnsweredRedSoft, StatusNotAnsweredRed, StatusNotAnsweredRed)
      QuestionStatus.MARKED_FOR_REVIEW ->
        Triple(StatusMarkedPurpleSoft, StatusMarkedPurple, StatusMarkedPurple)
      QuestionStatus.NOT_VISITED ->
        Triple(StatusNotVisitedWhite, TextSecondary, StatusNotVisitedBorder)
    }

  Surface(
    color = bg,
    shape = RoundedCornerShape(6.dp),
    border = BorderStroke(1.dp, border.copy(alpha = 0.5f)),
  ) {
    Text(
      text = label,
      color = fg,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
private fun SectionSubmitConfirmDialog(
  sectionState: SectionRuntimeState,
  selectedLanguage: ExamLanguage,
  strings: LocalizedExamStrings,
  isFinalSection: Boolean,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sectionTitle = sectionState.section.localizedTitle(selectedLanguage)
  val answered = sectionState.responses.values.count { it.status == QuestionStatus.ANSWERED }
  val notAnswered =
    sectionState.responses.values.count { it.status == QuestionStatus.NOT_ANSWERED }
  val marked =
    sectionState.responses.values.count { it.status == QuestionStatus.MARKED_FOR_REVIEW }
  val notVisited =
    sectionState.responses.values.count { it.status == QuestionStatus.NOT_VISITED }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text =
          if (isFinalSection) strings.confirmSubmitExamTitle
          else strings.confirmLockSectionTitle(sectionTitle),
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text =
            if (isFinalSection) {
              strings.confirmSubmitExamBody
            } else {
              strings.confirmLockSectionBody(sectionTitle)
            },
          style = MaterialTheme.typography.bodyMedium,
        )
        HorizontalDivider(color = BorderSlate)
        SummaryStatLine(strings.answeredTitle, answered, StatusAnsweredGreen)
        SummaryStatLine(strings.notAnsweredTitle, notAnswered, StatusNotAnsweredRed)
        SummaryStatLine(strings.markedTitle, marked, StatusMarkedPurple)
        SummaryStatLine(strings.notVisitedTitle, notVisited, TextSecondary)
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = SscNavy),
        modifier = Modifier.testTag("confirm_submit_section_button"),
      ) {
        Text(if (isFinalSection) strings.submitExamAction else strings.lockAndContinue)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )
}

@Composable
private fun SummaryStatLine(label: String, count: Int, color: Color) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(text = label, color = TextPrimary, fontSize = 13.sp)
    Text(
      text = count.toString(),
      color = color,
      fontFamily = JetBrainsMono,
      fontWeight = FontWeight.Bold,
      fontSize = 14.sp,
    )
  }
}

fun formatSecondsMmSs(totalSeconds: Int): String {
  val safe = totalSeconds.coerceAtLeast(0)
  val mins = safe / 60
  val secs = safe % 60
  return String.format(Locale.US, "%02d:%02d", mins, secs)
}
