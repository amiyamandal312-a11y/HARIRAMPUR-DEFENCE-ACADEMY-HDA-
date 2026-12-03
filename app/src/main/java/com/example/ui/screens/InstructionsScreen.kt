package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExamStrings
import com.example.data.LocalizedExamStrings
import com.example.model.CloudExamAttempt
import com.example.model.CloudQuestionSet
import com.example.model.CloudUiState
import com.example.model.DEFAULT_SAMPLE_SET_ID
import com.example.model.ExamLanguage
import com.example.model.ExamQuestion
import com.example.model.ExamScoring
import com.example.model.ExamSection
import com.example.ui.components.LanguageSelectorSegmented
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
import com.example.ui.theme.StatusNotAnsweredRed
import com.example.ui.theme.StatusNotAnsweredRedSoft
import com.example.ui.theme.StatusNotVisitedBorder
import com.example.ui.theme.StatusNotVisitedWhite
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun InstructionsScreen(
  selectedLanguage: ExamLanguage,
  questionBank: Map<ExamSection, List<ExamQuestion>>,
  activeQuestionSetId: String,
  isCustomBankLoaded: Boolean,
  customImportNote: String?,
  isAdmin: Boolean,
  userDisplayName: String,
  userEmail: String,
  isSyncingSets: Boolean,
  cloudQuestionSetsState: CloudUiState<List<CloudQuestionSet>>,
  userAttemptsState: CloudUiState<List<CloudExamAttempt>>,
  onLanguageSelected: (ExamLanguage) -> Unit,
  onSyncUpdates: () -> Unit,
  onSelectDefaultSet: () -> Unit,
  onSelectCloudSet: (CloudQuestionSet) -> Unit,
  onDeleteCloudSet: (String) -> Unit,
  onOpenAdminPublish: () -> Unit,
  onSignOut: () -> Unit,
  onStartExam: () -> Unit,
) {
  val strings = ExamStrings.forLanguage(selectedLanguage)
  val totalLoaded = questionBank.values.sumOf { it.size }
  val maxCapacity = ExamSection.entries.sumOf { it.maxCapacity }
  var pendingDeleteSet by remember { mutableStateOf<CloudQuestionSet?>(null) }

  Column(modifier = Modifier.fillMaxSize().background(CanvasBackground)) {
    // Institutional SSC CBT Top Header with User / Admin Identity & Sign-Out
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Brush.verticalGradient(listOf(SscNavy, SscNavyDark)))
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
      Column(modifier = Modifier.widthIn(max = 640.dp).align(Alignment.Center)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = Color.White.copy(alpha = 0.14f),
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = strings.portalBadge,
              color = Color.White,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.8.sp,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            if (isAdmin) {
              Surface(
                color = StatusAnsweredGreen,
                shape = RoundedCornerShape(6.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp),
                  )
                  Spacer(modifier = Modifier.width(3.dp))
                  Text(
                    text = strings.adminBadge,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
              Spacer(modifier = Modifier.width(6.dp))
            }
            IconButton(
              onClick = onSignOut,
              modifier = Modifier.size(48.dp).testTag("sign_out_button"),
            ) {
              Icon(
                Icons.AutoMirrored.Filled.Logout,
                contentDescription = strings.signOutLabel,
                tint = Color.White,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            color = Color.White,
            shape = CircleShape,
            shadowElevation = 3.dp,
            modifier = Modifier.size(48.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.hda_logo),
              contentDescription = "Harirampur Defence Academy Logo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize().clip(CircleShape).padding(2.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.instructionsTitle,
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text =
                if (userEmail.isNotBlank()) "$userDisplayName • $userEmail"
                else strings.instructionsSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    // Main Scrollable Content
    Column(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 640.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Language Selector Card (English / Hindi / Bengali)
        Card(
          colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, BorderSlate),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Default.Language,
                contentDescription = null,
                tint = SscNavy,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = strings.selectLanguageTitle,
                style = MaterialTheme.typography.titleMedium,
                color = SscNavy,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = strings.selectLanguageSubtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            LanguageSelectorSegmented(
              selectedLanguage = selectedLanguage,
              onLanguageSelected = onLanguageSelected,
            )
          }
        }

        // Cloud Question Sets Card (Visible to ALL users + Admin Publish Action ONLY for Admin)
        CloudQuestionSetsCard(
          strings = strings,
          activeQuestionSetId = activeQuestionSetId,
          isAdmin = isAdmin,
          isSyncingSets = isSyncingSets,
          customImportNote = customImportNote,
          cloudQuestionSetsState = cloudQuestionSetsState,
          onSyncUpdates = onSyncUpdates,
          onSelectDefaultSet = onSelectDefaultSet,
          onSelectCloudSet = onSelectCloudSet,
          onRequestDeleteCloudSet = { pendingDeleteSet = it },
          onOpenAdminPublish = onOpenAdminPublish,
        )

        // Active Question Bank Section Breakdown Card
        Card(
          colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, BorderSlate),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                  Icons.AutoMirrored.Filled.Assignment,
                  contentDescription = null,
                  tint = SscNavy,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = strings.examSectionsHeader,
                  style = MaterialTheme.typography.titleMedium,
                  color = SscNavy,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Surface(
                color = if (isCustomBankLoaded) StatusAnsweredGreenSoft else SscBlueLight,
                shape = RoundedCornerShape(20.dp),
              ) {
                Text(
                  text = "$totalLoaded / $maxCapacity ${strings.qsShort}",
                  color = if (isCustomBankLoaded) StatusAnsweredGreen else SscNavy,
                  fontFamily = JetBrainsMono,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2x2 Section Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                SectionInfoChip(
                  section = ExamSection.MATH,
                  selectedLanguage = selectedLanguage,
                  loadedCount = questionBank[ExamSection.MATH]?.size ?: 0,
                  qsShort = strings.qsShort,
                  minsShort = strings.minsShort,
                  modifier = Modifier.weight(1f),
                )
                SectionInfoChip(
                  section = ExamSection.REASONING,
                  selectedLanguage = selectedLanguage,
                  loadedCount = questionBank[ExamSection.REASONING]?.size ?: 0,
                  qsShort = strings.qsShort,
                  minsShort = strings.minsShort,
                  modifier = Modifier.weight(1f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                SectionInfoChip(
                  section = ExamSection.GK,
                  selectedLanguage = selectedLanguage,
                  loadedCount = questionBank[ExamSection.GK]?.size ?: 0,
                  qsShort = strings.qsShort,
                  minsShort = strings.minsShort,
                  modifier = Modifier.weight(1f),
                )
                SectionInfoChip(
                  section = ExamSection.HINDI,
                  selectedLanguage = selectedLanguage,
                  loadedCount = questionBank[ExamSection.HINDI]?.size ?: 0,
                  qsShort = strings.qsShort,
                  minsShort = strings.minsShort,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }

        // Personal Recent Attempts (if any exist)
        if (userAttemptsState is CloudUiState.Success && userAttemptsState.data.isNotEmpty()) {
          RecentAttemptsCard(
            strings = strings,
            attempts = userAttemptsState.data.take(3),
          )
        }

        // Strict Timing & Marking Scheme Card
        Card(
          colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, BorderSlate),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Default.Timer,
                contentDescription = null,
                tint = SscNavy,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = strings.markingRulesTitle,
                style = MaterialTheme.typography.titleMedium,
                color = SscNavy,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MarkingRulePill(
                title = "+${ExamScoring.MARKS_PER_CORRECT}",
                subtitle = strings.correctLabel,
                bg = StatusAnsweredGreenSoft,
                fg = StatusAnsweredGreen,
                modifier = Modifier.weight(1f),
              )
              MarkingRulePill(
                title = "−${ExamScoring.NEGATIVE_MARK_PER_WRONG}",
                subtitle = strings.negativeLabel,
                bg = StatusNotAnsweredRedSoft,
                fg = StatusNotAnsweredRed,
                modifier = Modifier.weight(1f),
              )
              MarkingRulePill(
                title = "15:00",
                subtitle = strings.perSectionLabel,
                bg = SscBlueLight,
                fg = SscNavy,
                modifier = Modifier.weight(1f),
              )
            }

            HorizontalDivider(color = BorderSlate)

            Text(
              text = strings.ruleTimerText,
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
            )
            Text(
              text = strings.ruleLockText,
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
            )
            Text(
              text = strings.ruleMarkedText,
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
            )
          }
        }

        // Question Palette Legend Card
        Card(
          colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, BorderSlate),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = strings.paletteColorTitle,
              style = MaterialTheme.typography.titleMedium,
              color = SscNavy,
            )
            PaletteLegendRow(
              color = StatusAnsweredGreen,
              borderColor = StatusAnsweredGreen,
              textColor = Color.White,
              symbol = "1",
              title = strings.answeredTitle,
              desc = strings.answeredDesc,
            )
            PaletteLegendRow(
              color = StatusNotAnsweredRed,
              borderColor = StatusNotAnsweredRed,
              textColor = Color.White,
              symbol = "2",
              title = strings.notAnsweredTitle,
              desc = strings.notAnsweredDesc,
            )
            PaletteLegendRow(
              color = StatusMarkedPurple,
              borderColor = StatusMarkedPurple,
              textColor = Color.White,
              symbol = "3",
              title = strings.markedTitle,
              desc = strings.markedDesc,
            )
            PaletteLegendRow(
              color = StatusNotVisitedWhite,
              borderColor = StatusNotVisitedBorder,
              textColor = TextPrimary,
              symbol = "4",
              title = strings.notVisitedTitle,
              desc = strings.notVisitedDesc,
            )
          }
        }
      }
    }

    // Bottom Start Exam CTA
    Surface(
      color = SurfaceWhite,
      shadowElevation = 8.dp,
      border = BorderStroke(1.dp, BorderSlate),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
      ) {
        Button(
          onClick = onStartExam,
          enabled = totalLoaded > 0,
          modifier =
            Modifier
              .widthIn(max = 640.dp)
              .fillMaxWidth()
              .height(52.dp)
              .testTag("start_exam_button"),
          colors = ButtonDefaults.buttonColors(containerColor = StatusAnsweredGreen),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(
            text = strings.readyToBegin(totalLoaded),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
      }
    }
  }

  pendingDeleteSet?.let { setToDelete ->
    AlertDialog(
      onDismissRequest = { pendingDeleteSet = null },
      title = { Text(strings.deleteSetConfirmTitle, color = SscNavy) },
      text = { Text(strings.deleteSetConfirmBody(setToDelete.title)) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteCloudSet(setToDelete.id)
            pendingDeleteSet = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = StatusNotAnsweredRed),
        ) {
          Text(strings.deleteLabel)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteSet = null }) {
          Text(strings.cancel)
        }
      },
    )
  }
}

@Composable
private fun CloudQuestionSetsCard(
  strings: LocalizedExamStrings,
  activeQuestionSetId: String,
  isAdmin: Boolean,
  isSyncingSets: Boolean,
  customImportNote: String?,
  cloudQuestionSetsState: CloudUiState<List<CloudQuestionSet>>,
  onSyncUpdates: () -> Unit,
  onSelectDefaultSet: () -> Unit,
  onSelectCloudSet: (CloudQuestionSet) -> Unit,
  onRequestDeleteCloudSet: (CloudQuestionSet) -> Unit,
  onOpenAdminPublish: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, BorderSlate),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(
            Icons.Default.CloudDone,
            contentDescription = null,
            tint = SscNavy,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.questionSetsCardTitle,
            style = MaterialTheme.typography.titleMedium,
            color = SscNavy,
          )
        }

        OutlinedButton(
          onClick = onSyncUpdates,
          enabled = !isSyncingSets,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, SscBlue),
          modifier = Modifier.height(40.dp).testTag("sync_question_sets_button"),
        ) {
          if (isSyncingSets) {
            CircularProgressIndicator(
              modifier = Modifier.size(14.dp),
              color = SscBlue,
              strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.syncingLabel, fontSize = 12.sp, color = SscBlue)
          } else {
            Icon(
              Icons.Default.Sync,
              contentDescription = null,
              tint = SscBlue,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(strings.syncUpdatesButton, fontSize = 12.sp, color = SscBlue, fontWeight = FontWeight.SemiBold)
          }
        }
      }

      if (customImportNote != null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = StatusAnsweredGreen,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = customImportNote,
            style = MaterialTheme.typography.bodyMedium,
            color = StatusAnsweredGreen,
          )
        }
      }

      // Built-in default starter set
      QuestionSetOptionRow(
        title = strings.builtInSampleTitle,
        subtitle = strings.builtInSampleDesc,
        questionCount = 20,
        isSelected = activeQuestionSetId == DEFAULT_SAMPLE_SET_ID,
        activeBadge = strings.activeBadge,
        qsShort = strings.qsShort,
        showDelete = false,
        onClick = onSelectDefaultSet,
        onDeleteClick = {},
      )

      when (cloudQuestionSetsState) {
        is CloudUiState.Loading -> {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.syncingLabel, color = TextSecondary, fontSize = 13.sp)
          }
        }

        is CloudUiState.Error -> {
          Text(
            text = cloudQuestionSetsState.message,
            color = StatusNotAnsweredRed,
            style = MaterialTheme.typography.bodyMedium,
          )
        }

        is CloudUiState.Success -> {
          val sets = cloudQuestionSetsState.data
          if (sets.isEmpty()) {
            Text(
              text = strings.noPublishedSetsYet,
              color = TextSecondary,
              style = MaterialTheme.typography.bodyMedium,
            )
          } else {
            sets.forEach { cloudSet ->
              QuestionSetOptionRow(
                title = cloudSet.title,
                subtitle = cloudSet.description.ifBlank { "Published by ${cloudSet.createdByEmail}" },
                questionCount = cloudSet.questionCount.toInt(),
                isSelected = activeQuestionSetId == cloudSet.id,
                activeBadge = strings.activeBadge,
                qsShort = strings.qsShort,
                showDelete = isAdmin,
                onClick = { onSelectCloudSet(cloudSet) },
                onDeleteClick = { onRequestDeleteCloudSet(cloudSet) },
              )
            }
          }
        }
      }

      // ONLY the verified Admin sees this button to publish new question sets to Firestore
      if (isAdmin) {
        Button(
          onClick = onOpenAdminPublish,
          colors = ButtonDefaults.buttonColors(containerColor = SscNavy),
          shape = RoundedCornerShape(10.dp),
          modifier =
            Modifier.fillMaxWidth().height(48.dp).testTag("open_admin_publish_button"),
        ) {
          Icon(
            Icons.Default.AddCircleOutline,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = strings.addNewSetAdminButton, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun QuestionSetOptionRow(
  title: String,
  subtitle: String,
  questionCount: Int,
  isSelected: Boolean,
  activeBadge: String,
  qsShort: String,
  showDelete: Boolean,
  onClick: () -> Unit,
  onDeleteClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .background(if (isSelected) SscBlueLight else Color(0xFFF8FAFC))
        .border(
          width = if (isSelected) 1.5.dp else 1.dp,
          color = if (isSelected) SscBlue else BorderSlate,
          shape = RoundedCornerShape(10.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = SscNavy,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.weight(1f, fill = false),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (isSelected) {
          Spacer(modifier = Modifier.width(6.dp))
          Surface(color = StatusAnsweredGreen, shape = RoundedCornerShape(6.dp)) {
            Text(
              text = activeBadge,
              color = Color.White,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Spacer(modifier = Modifier.width(8.dp))

    Surface(color = Color.White, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, BorderSlate)) {
      Text(
        text = "$questionCount $qsShort",
        fontFamily = JetBrainsMono,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = SscNavy,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
    }

    if (showDelete) {
      IconButton(
        onClick = onDeleteClick,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          Icons.Default.DeleteOutline,
          contentDescription = "Delete question set",
          tint = StatusNotAnsweredRed,
        )
      }
    }
  }
}

@Composable
private fun RecentAttemptsCard(
  strings: LocalizedExamStrings,
  attempts: List<CloudExamAttempt>,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, BorderSlate),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Default.History,
          contentDescription = null,
          tint = SscNavy,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = strings.recentAttemptsTitle,
          style = MaterialTheme.typography.titleMedium,
          color = SscNavy,
        )
      }

      attempts.forEach { attempt ->
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xFFF8FAFC))
              .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
              .padding(horizontal = 10.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = attempt.questionSetTitle,
              style = MaterialTheme.typography.labelLarge,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "✓ ${attempt.correct} • ✗ ${attempt.wrong} • ${String.format(Locale.US, "%.1f%%", attempt.accuracyPercent)}",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }
          Text(
            text = "${String.format(Locale.US, "%.2f", attempt.totalScore)}/${String.format(Locale.US, "%.0f", attempt.maxScore)}",
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = SscNavy,
          )
        }
      }
    }
  }
}

@Composable
private fun SectionInfoChip(
  section: ExamSection,
  selectedLanguage: ExamLanguage,
  loadedCount: Int,
  qsShort: String,
  minsShort: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(Color(0xFFF8FAFC))
        .border(1.dp, BorderSlate, RoundedCornerShape(10.dp))
        .padding(10.dp)
  ) {
    Text(
      text = section.localizedTitle(selectedLanguage),
      style = MaterialTheme.typography.labelLarge,
      color = SscNavy,
      fontWeight = FontWeight.Bold,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = "$loadedCount / ${section.maxCapacity} $qsShort • $minsShort",
      style = MaterialTheme.typography.labelMedium,
      color = if (loadedCount == 0) StatusNotAnsweredRed else TextSecondary,
      fontFamily = JetBrainsMono,
    )
  }
}

@Composable
private fun MarkingRulePill(
  title: String,
  subtitle: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(bg)
        .padding(vertical = 10.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = title,
      color = fg,
      fontFamily = JetBrainsMono,
      fontWeight = FontWeight.Bold,
      fontSize = 16.sp,
    )
    Text(
      text = subtitle,
      color = fg,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun PaletteLegendRow(
  color: Color,
  borderColor: Color,
  textColor: Color,
  symbol: String,
  title: String,
  desc: String,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier =
        Modifier
          .size(32.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(color)
          .border(1.2.dp, borderColor, RoundedCornerShape(8.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = symbol,
        color = textColor,
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(text = title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
      Text(text = desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
  }
}
