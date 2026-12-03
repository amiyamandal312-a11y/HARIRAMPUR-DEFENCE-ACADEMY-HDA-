package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExamLanguage
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.SscBlue
import com.example.ui.theme.SscNavy
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary

@Composable
fun LanguageSelectorSegmented(
  selectedLanguage: ExamLanguage,
  onLanguageSelected: (ExamLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    ExamLanguage.entries.forEach { lang ->
      val isSelected = lang == selectedLanguage
      Surface(
        modifier =
          Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onLanguageSelected(lang) }
            .testTag("lang_option_${lang.code}"),
        color = if (isSelected) SscNavy else SurfaceWhite,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) SscNavy else BorderSlate),
      ) {
        Box(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = lang.nativeName,
            color = if (isSelected) Color.White else TextPrimary,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun CompactLanguageSwitcher(
  selectedLanguage: ExamLanguage,
  onLanguageSelected: (ExamLanguage) -> Unit,
  darkSurface: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(8.dp))
        .background(if (darkSurface) Color.White.copy(alpha = 0.14f) else Color(0xFFF1F5F9))
        .padding(3.dp),
    horizontalArrangement = Arrangement.spacedBy(3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    ExamLanguage.entries.forEach { lang ->
      val isSelected = lang == selectedLanguage
      val bg =
        when {
          isSelected && darkSurface -> Color.White
          isSelected -> SscBlue
          else -> Color.Transparent
        }
      val fg =
        when {
          isSelected && darkSurface -> SscNavy
          isSelected -> Color.White
          darkSurface -> Color.White.copy(alpha = 0.88f)
          else -> TextPrimary
        }

      Box(
        modifier =
          Modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable { onLanguageSelected(lang) }
            .padding(horizontal = 9.dp, vertical = 6.dp)
            .testTag("compact_lang_${lang.code}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = lang.nativeName,
          color = fg,
          fontSize = 11.sp,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
        )
      }
    }
  }
}
