package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExamStrings
import com.example.data.JsonQuestionParser
import com.example.model.ExamLanguage
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SscBlue
import com.example.ui.theme.SscNavy
import com.example.ui.theme.StatusAnsweredGreen
import com.example.ui.theme.StatusAnsweredGreenSoft
import com.example.ui.theme.StatusNotAnsweredRed
import com.example.ui.theme.StatusNotAnsweredRedSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JsonImportSheet(
  selectedLanguage: ExamLanguage,
  isPublishing: Boolean,
  onPublishCloudSet: suspend (title: String, description: String, rawJson: String) -> Result<String>,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val scope = rememberCoroutineScope()
  val strings = ExamStrings.forLanguage(selectedLanguage)

  var setTitle by remember { mutableStateOf("") }
  var setDescription by remember { mutableStateOf("") }
  var jsonText by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }
  var statusNote by remember { mutableStateOf<String?>(null) }

  val filePickerLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        try {
          val text =
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
              it.readText()
            }
          if (text != null) {
            jsonText = text
            errorMsg = null
            statusNote = "File loaded into editor. Enter a Set Title and tap Publish."
          } else {
            errorMsg = "Could not read selected file."
          }
        } catch (e: Exception) {
          errorMsg = "Failed to open file: ${e.localizedMessage ?: "Unknown error"}"
        }
      }
    }

  ModalBottomSheet(
    onDismissRequest = { if (!isPublishing) onDismiss() },
    sheetState = sheetState,
    containerColor = Color.White,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 20.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = strings.publishSheetTitle,
        style = MaterialTheme.typography.titleLarge,
        color = SscNavy,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = strings.publishSheetSubtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )

      OutlinedTextField(
        value = setTitle,
        onValueChange = {
          if (it.length <= 100) setTitle = it
          errorMsg = null
        },
        label = { Text(strings.setTitleLabel) },
        placeholder = { Text(strings.setTitleHint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("admin_set_title_input"),
        shape = RoundedCornerShape(10.dp),
      )

      OutlinedTextField(
        value = setDescription,
        onValueChange = {
          if (it.length <= 300) setDescription = it
          errorMsg = null
        },
        label = { Text(strings.setDescLabel) },
        placeholder = { Text(strings.setDescHint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("admin_set_desc_input"),
        shape = RoundedCornerShape(10.dp),
      )

      // File upload & template actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = {
            filePickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
          },
          enabled = !isPublishing,
          modifier = Modifier.weight(1f).height(48.dp).testTag("upload_json_file_button"),
          shape = RoundedCornerShape(10.dp),
        ) {
          Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Upload .json")
        }

        OutlinedButton(
          onClick = {
            jsonText = JsonQuestionParser.sampleSchemaTemplate
            if (setTitle.isBlank()) {
              setTitle = "SSC CBT Practice Set"
            }
            errorMsg = null
            statusNote = "Sample template inserted. Edit and tap Publish."
          },
          enabled = !isPublishing,
          modifier = Modifier.weight(1f).height(48.dp).testTag("load_json_template_button"),
          shape = RoundedCornerShape(10.dp),
        ) {
          Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Sample Format")
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "JSON Input",
          style = MaterialTheme.typography.labelLarge,
          color = TextPrimary,
        )
        TextButton(
          onClick = {
            clipboardManager.setText(AnnotatedString(JsonQuestionParser.sampleSchemaTemplate))
            statusNote = "Sample JSON format copied to clipboard."
            errorMsg = null
          }
        ) {
          Icon(
            Icons.Default.ContentCopy,
            contentDescription = "Copy schema",
            modifier = Modifier.size(16.dp),
            tint = SscBlue,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Copy Schema", color = SscBlue)
        }
      }

      OutlinedTextField(
        value = jsonText,
        onValueChange = {
          jsonText = it
          errorMsg = null
        },
        modifier =
          Modifier
            .fillMaxWidth()
            .height(190.dp)
            .testTag("json_paste_input"),
        placeholder = {
          Text(
            text = """{"math": [{"question": "...", "options": ["A","B","C","D"], "correctIndex": 0}], ...}""",
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
          )
        },
        textStyle = TextStyle(fontFamily = JetBrainsMono, fontSize = 12.sp, color = TextPrimary),
        shape = RoundedCornerShape(10.dp),
      )

      if (errorMsg != null) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(StatusNotAnsweredRedSoft)
              .border(1.dp, StatusNotAnsweredRed, RoundedCornerShape(8.dp))
              .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = StatusNotAnsweredRed,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = errorMsg.orEmpty(), color = StatusNotAnsweredRed, fontSize = 13.sp)
        }
      }

      if (statusNote != null && errorMsg == null) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(StatusAnsweredGreenSoft)
              .border(1.dp, StatusAnsweredGreen, RoundedCornerShape(8.dp))
              .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = StatusAnsweredGreen,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = statusNote.orEmpty(), color = StatusAnsweredGreen, fontSize = 13.sp)
        }
      }

      Button(
        onClick = {
          val cleanTitle = setTitle.trim()
          if (cleanTitle.length < 2) {
            errorMsg = "Please enter a Question Set Title (at least 2 characters)."
            return@Button
          }
          scope.launch {
            val res = onPublishCloudSet(cleanTitle, setDescription.trim(), jsonText)
            res.fold(
              onSuccess = { onDismiss() },
              onFailure = { err ->
                errorMsg = err.localizedMessage ?: "Failed to publish question set."
                statusNote = null
              },
            )
          }
        },
        enabled = !isPublishing,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("publish_cloud_set_button"),
        colors = ButtonDefaults.buttonColors(containerColor = StatusAnsweredGreen),
        shape = RoundedCornerShape(10.dp),
      ) {
        if (isPublishing) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = Color.White,
            strokeWidth = 2.dp,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.publishingLabel, fontWeight = FontWeight.SemiBold)
        } else {
          Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.publishToAllUsersButton, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}
