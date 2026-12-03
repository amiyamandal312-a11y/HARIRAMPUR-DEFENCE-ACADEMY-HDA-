package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExamStrings
import com.example.model.ExamLanguage
import com.example.model.QuestionResponse
import com.example.model.QuestionStatus
import com.example.model.SectionRuntimeState
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SscNavy
import com.example.ui.theme.StatusAnsweredGreen
import com.example.ui.theme.StatusMarkedPurple
import com.example.ui.theme.StatusNotAnsweredRed
import com.example.ui.theme.StatusNotVisitedBorder
import com.example.ui.theme.StatusNotVisitedWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionPaletteContent(
  sectionState: SectionRuntimeState,
  selectedLanguage: ExamLanguage,
  isFinalSection: Boolean,
  onQuestionSelected: (Int) -> Unit,
  onSubmitSectionClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = ExamStrings.forLanguage(selectedLanguage)
  val sectionTitle = sectionState.section.localizedTitle(selectedLanguage)

  val answeredCount =
    sectionState.responses.values.count { it.status == QuestionStatus.ANSWERED }
  val notAnsweredCount =
    sectionState.responses.values.count { it.status == QuestionStatus.NOT_ANSWERED }
  val markedCount =
    sectionState.responses.values.count { it.status == QuestionStatus.MARKED_FOR_REVIEW }
  val notVisitedCount =
    sectionState.responses.values.count { it.status == QuestionStatus.NOT_VISITED }

  Column(
    modifier = modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())
  ) {
    Text(
      text = "$sectionTitle — ${strings.paletteHeaderSuffix}",
      style = MaterialTheme.typography.titleMedium,
      color = SscNavy,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = strings.paletteHint,
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Legend 2x2 Grid
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PaletteLegendBadge(
          count = answeredCount,
          label = strings.answeredTitle,
          bgColor = StatusAnsweredGreen,
          textColor = Color.White,
          borderColor = StatusAnsweredGreen,
          modifier = Modifier.weight(1f),
        )
        PaletteLegendBadge(
          count = notAnsweredCount,
          label = strings.notAnsweredTitle,
          bgColor = StatusNotAnsweredRed,
          textColor = Color.White,
          borderColor = StatusNotAnsweredRed,
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PaletteLegendBadge(
          count = markedCount,
          label = strings.markedTitle,
          bgColor = StatusMarkedPurple,
          textColor = Color.White,
          borderColor = StatusMarkedPurple,
          modifier = Modifier.weight(1f),
        )
        PaletteLegendBadge(
          count = notVisitedCount,
          label = strings.notVisitedTitle,
          bgColor = StatusNotVisitedWhite,
          textColor = TextPrimary,
          borderColor = StatusNotVisitedBorder,
          modifier = Modifier.weight(1f),
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))
    HorizontalDivider(color = BorderSlate)
    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = strings.questionsCountHeader(sectionState.questions.size),
      style = MaterialTheme.typography.labelLarge,
      color = TextPrimary,
    )
    Spacer(modifier = Modifier.height(10.dp))

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      sectionState.questions.forEachIndexed { idx, question ->
        val response = sectionState.responses[question.id] ?: QuestionResponse()
        val isCurrent = idx == sectionState.currentQuestionIndex
        PaletteNumberTile(
          number = idx + 1,
          status = response.status,
          hasSavedOption = response.selectedOptionIndex != null,
          isCurrent = isCurrent,
          onClick = { onQuestionSelected(idx) },
        )
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Button(
      onClick = onSubmitSectionClick,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("palette_submit_section_button"),
      colors = ButtonDefaults.buttonColors(containerColor = SscNavy),
      shape = RoundedCornerShape(10.dp),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.Send,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text =
          if (isFinalSection) strings.submitExamAction
          else strings.submitSectionAction(sectionTitle),
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
fun PaletteLegendBadge(
  count: Int,
  label: String,
  bgColor: Color,
  textColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(8.dp))
        .background(Color(0xFFF8FAFC))
        .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
        .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier
          .size(26.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(bgColor)
          .border(1.dp, borderColor, RoundedCornerShape(6.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = count.toString(),
        color = textColor,
        fontSize = 12.sp,
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Bold,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = TextPrimary,
      maxLines = 1,
    )
  }
}

@Composable
fun PaletteNumberTile(
  number: Int,
  status: QuestionStatus,
  hasSavedOption: Boolean,
  isCurrent: Boolean,
  onClick: () -> Unit,
) {
  val (bgColor, textColor, borderColor) =
    when (status) {
      QuestionStatus.ANSWERED -> Triple(StatusAnsweredGreen, Color.White, StatusAnsweredGreen)
      QuestionStatus.NOT_ANSWERED ->
        Triple(StatusNotAnsweredRed, Color.White, StatusNotAnsweredRed)
      QuestionStatus.MARKED_FOR_REVIEW ->
        Triple(StatusMarkedPurple, Color.White, StatusMarkedPurple)
      QuestionStatus.NOT_VISITED ->
        Triple(StatusNotVisitedWhite, TextPrimary, StatusNotVisitedBorder)
    }

  Box(
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .size(48.dp)
        .testTag("palette_q_$number"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier
          .size(46.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable(onClick = onClick),
      color = bgColor,
      shape = RoundedCornerShape(10.dp),
      border =
        if (isCurrent) {
          BorderStroke(3.dp, SscNavy)
        } else {
          BorderStroke(1.2.dp, borderColor)
        },
      shadowElevation = if (isCurrent) 3.dp else 0.dp,
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = number.toString(),
          color = textColor,
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          textAlign = TextAlign.Center,
        )
      }
    }

    if (status == QuestionStatus.MARKED_FOR_REVIEW && hasSavedOption) {
      Box(
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .padding(2.dp)
            .size(12.dp)
            .clip(CircleShape)
            .background(StatusAnsweredGreen)
            .border(1.5.dp, Color.White, CircleShape)
      )
    }
  }
}
