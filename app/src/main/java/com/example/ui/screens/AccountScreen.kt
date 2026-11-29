package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.CustomerProfile
import com.example.ui.components.StudioFooter
import com.example.ui.components.studioInputColors
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningSoft
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDeepBlue
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceAlt
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenSoft

@Composable
fun AccountScreen(
  profile: CustomerProfile,
  onSaveQuickProfile: (name: String, phone: String) -> Unit,
  onClearProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isRegisterTab by remember { mutableStateOf(false) }

  // Login fields
  var loginPhone by remember(profile.phone) { mutableStateOf(profile.phone) }
  var loginPass by remember { mutableStateOf("") }
  var loginMessage by remember { mutableStateOf<String?>(null) }

  // Registration fields
  var regName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
  var regPhone by remember(profile.phone) { mutableStateOf(profile.phone) }
  var regCnic by remember { mutableStateOf("") }
  var regDob by remember { mutableStateOf("") }
  var regPass by remember { mutableStateOf("") }
  var regPass2 by remember { mutableStateOf("") }
  var regMessage by remember { mutableStateOf<String?>(null) }
  var regIsError by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = "کسٹمر اکاؤنٹ",
        style = MaterialTheme.typography.headlineSmall,
        color = StudioDeepBlue,
      )
    }

    if (profile.isLoggedIn && profile.fullName.isNotBlank()) {
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = WhatsAppGreenSoft,
          border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.25f)),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "محفوظ شدہ کسٹمر تفصیلات (آرڈر میں خودکار بھرنے کے لیے)",
              style = MaterialTheme.typography.titleSmall,
              color = WhatsAppGreen,
            )
            Text(
              text = "نام: ${profile.fullName}\nموبائل نمبر: ${profile.phone}",
              style = MaterialTheme.typography.bodyMedium,
              color = StudioInk,
            )
            OutlinedButton(
              onClick = onClearProfile,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, StatusDanger),
            ) {
              Text(text = "تفصیلات صاف کریں", color = StatusDanger)
            }
          }
        }
      }
    }

    item {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceAlt,
        border = BorderStroke(1.dp, StudioBorder),
      ) {
        Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
          val loginBg = if (!isRegisterTab) StudioBlue else Color.Transparent
          val regBg = if (isRegisterTab) StudioBlue else Color.Transparent
          Surface(
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { isRegisterTab = false },
            shape = RoundedCornerShape(10.dp),
            color = loginBg,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "کسٹمر لاگ اِن",
                style = MaterialTheme.typography.labelLarge,
                color = if (!isRegisterTab) Color.White else StudioInk,
              )
            }
          }
          Surface(
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { isRegisterTab = true },
            shape = RoundedCornerShape(10.dp),
            color = regBg,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "نیا اکاؤنٹ بنائیں",
                style = MaterialTheme.typography.labelLarge,
                color = if (isRegisterTab) Color.White else StudioInk,
              )
            }
          }
        }
      }
    }

    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = StatusWarningSoft,
            border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.25f)),
          ) {
            Text(
              text =
                "رازداری اور حفاظت کی اطلاع: یہ ایپ شناختی کارڈ نمبر، تاریخِ پیدائش یا پاس ورڈ کسی سرور پر محفوظ نہیں کرتی۔ براہِ کرم یہاں اصل شناختی کارڈ یا حساس معلومات درج نہ کریں۔ صرف آپ کا نام اور موبائل نمبر اس فون میں آرڈر آسانی سے پُر کرنے کے لیے محفوظ کیا جاتا ہے۔",
              style = MaterialTheme.typography.bodySmall,
              color = StatusWarning,
              modifier = Modifier.padding(12.dp),
            )
          }

          if (!isRegisterTab) {
            Text(
              text = "کسٹمر لاگ اِن",
              style = MaterialTheme.typography.titleMedium,
              color = StudioDeepBlue,
            )
            OutlinedTextField(
              value = loginPhone,
              onValueChange = {
                loginPhone = it
                loginMessage = null
              },
              label = { Text("موبائل نمبر") },
              placeholder = { Text("03XXXXXXXXX") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            OutlinedTextField(
              value = loginPass,
              onValueChange = {
                loginPass = it
                loginMessage = null
              },
              label = { Text("پاس ورڈ (ڈیمو)") },
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            Button(
              onClick = {
                loginMessage =
                  "کسٹمر لاگ اِن ایک مقامی ڈیمو سہولت ہے؛ اصل اکاؤنٹ سیکیورٹی کے لیے سرور بیک اینڈ درکار ہوتا ہے۔ آرڈر کے لیے آپ بغیر لاگ اِن بھی براہِ راست آرڈر کر سکتے ہیں۔"
              },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
            ) {
              Text(text = "لاگ اِن کریں")
            }
            if (loginMessage != null) {
              Text(
                text = loginMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = StudioMuted,
              )
            }
          } else {
            Text(
              text = "نیا اکاؤنٹ بنائیں",
              style = MaterialTheme.typography.titleMedium,
              color = StudioDeepBlue,
            )
            OutlinedTextField(
              value = regName,
              onValueChange = {
                regName = it
                regMessage = null
              },
              label = { Text("مکمل نام *") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            OutlinedTextField(
              value = regPhone,
              onValueChange = {
                regPhone = it
                regMessage = null
              },
              label = { Text("موبائل نمبر *") },
              placeholder = { Text("03XXXXXXXXX") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            OutlinedTextField(
              value = regCnic,
              onValueChange = { if (it.length <= 15) regCnic = it },
              label = { Text("شناختی کارڈ نمبر (صرف ڈیمو فیلڈ)") },
              placeholder = { Text("XXXXX-XXXXXXX-X") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            OutlinedTextField(
              value = regDob,
              onValueChange = { regDob = it },
              label = { Text("تاریخِ پیدائش (صرف ڈیمو فیلڈ)") },
              placeholder = { Text("DD/MM/YYYY") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            OutlinedTextField(
              value = regPass,
              onValueChange = { regPass = it },
              label = { Text("پاس ورڈ بنائیں") },
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            OutlinedTextField(
              value = regPass2,
              onValueChange = { regPass2 = it },
              label = { Text("پاس ورڈ دوبارہ درج کریں") },
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            Button(
              onClick = {
                val n = regName.trim()
                val p = regPhone.trim()
                if (n.isBlank() || p.isBlank()) {
                  regIsError = true
                  regMessage = "براہِ کرم اپنا نام اور موبائل نمبر درج کریں۔"
                  return@Button
                }
                if (regPass != regPass2) {
                  regIsError = true
                  regMessage = "دونوں پاس ورڈ آپس میں نہیں مل رہے۔"
                  return@Button
                }
                onSaveQuickProfile(n, p)
                regIsError = false
                regMessage =
                  "آپ کا نام اور موبائل نمبر اس فون میں محفوظ کر لیا گیا ہے تاکہ آرڈر فارم خودکار پُر ہو سکے۔ شناختی کارڈ یا پاس ورڈ محفوظ نہیں کیا گیا۔"
              },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
            ) {
              Text(text = "رجسٹر / تفصیلات محفوظ کریں")
            }
            if (regMessage != null) {
              Text(
                text = regMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = if (regIsError) StatusDanger else WhatsAppGreen,
              )
            }
          }
        }
      }
    }

    item { StudioFooter() }
  }
}
