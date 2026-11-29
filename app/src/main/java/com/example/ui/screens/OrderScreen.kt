package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ShopService
import com.example.model.StudioOrder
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
import com.example.ui.theme.StudioSky
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceAlt
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenSoft

@Composable
fun OrderScreen(
  services: List<ShopService>,
  preselectedService: String,
  defaultName: String,
  defaultPhone: String,
  onSubmitOrder: (
    name: String,
    phone: String,
    serviceName: String,
    quantity: Int,
    rateBoxNote: String,
    fileName: String,
    notes: String,
  ) -> StudioOrder,
  onSendWhatsAppOrder: (
    name: String,
    phone: String,
    serviceName: String,
    quantity: Int,
    rateBoxNote: String,
    fileName: String,
    notes: String,
  ) -> Unit,
  onTrackOrder: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var customerName by remember(defaultName) { mutableStateOf(defaultName) }
  var customerPhone by remember(defaultPhone) { mutableStateOf(defaultPhone) }
  var selectedService by remember(preselectedService, services) {
    mutableStateOf(
      preselectedService.ifBlank { services.firstOrNull()?.titleUrdu ?: "فوٹو کاپی" }
    )
  }
  var quantityText by remember { mutableStateOf("1") }
  var rateBoxNote by remember { mutableStateOf("") }
  var attachedFileName by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var serviceMenuExpanded by remember { mutableStateOf(false) }
  var validationError by remember { mutableStateOf<String?>(null) }
  var submittedOrder by remember { mutableStateOf<StudioOrder?>(null) }

  val filePickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
      if (uri != null) {
        attachedFileName = resolveFileName(context, uri)
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = "آن لائن آرڈر کریں",
        style = MaterialTheme.typography.headlineSmall,
        color = StudioDeepBlue,
      )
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
          OutlinedTextField(
            value = customerName,
            onValueChange = {
              customerName = it
              validationError = null
            },
            label = { Text("کسٹمر کا نام *") },
            placeholder = { Text("اپنا نام لکھیں") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = studioInputColors(),
          )

          OutlinedTextField(
            value = customerPhone,
            onValueChange = {
              customerPhone = it
              validationError = null
            },
            label = { Text("موبائل نمبر *") },
            placeholder = { Text("03XXXXXXXXX") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = studioInputColors(),
          )

          // Service selector (strictly NO prices shown)
          Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 54.dp)
                  .clickable { serviceMenuExpanded = true },
              shape = RoundedCornerShape(12.dp),
              color = StudioSurfaceAlt,
              border = BorderStroke(1.dp, StudioBorder),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "سروس منتخب کریں",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioMuted,
                  )
                  Text(
                    text = selectedService,
                    style = MaterialTheme.typography.bodyLarge,
                    color = StudioInk,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                Icon(
                  imageVector = Icons.Outlined.KeyboardArrowDown,
                  contentDescription = "سروس منتخب کریں",
                  tint = StudioBlue,
                )
              }
            }

            DropdownMenu(
              expanded = serviceMenuExpanded,
              onDismissRequest = { serviceMenuExpanded = false },
            ) {
              services.forEach { srv ->
                DropdownMenuItem(
                  text = { Text(text = srv.titleUrdu, style = MaterialTheme.typography.bodyMedium) },
                  onClick = {
                    selectedService = srv.titleUrdu
                    serviceMenuExpanded = false
                  },
                )
              }
            }
          }

          OutlinedTextField(
            value = quantityText,
            onValueChange = { input ->
              quantityText = input.filter { it.isDigit() }
            },
            label = { Text("کاپیوں کی تعداد / مقدار") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = studioInputColors(),
          )

          // Dedicated Rate Box inside the Order Form (blank by default, no fixed prices visible)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = StudioSky.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, StudioBlue.copy(alpha = 0.25f)),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Payments,
                  contentDescription = null,
                  tint = StudioDeepBlue,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = "ریٹ والا ڈبہ",
                  style = MaterialTheme.typography.titleSmall,
                  color = StudioDeepBlue,
                )
              }
              Text(
                text = "یہاں چیزوں کے ریٹ درج نہیں ہیں۔ اگر دکان سے ریٹ طے ہو چکا ہے تو نیچے لکھ دیں، ورنہ خالی چھوڑ دیں — حتمی ریٹ دکان سے تصدیق ہوگا۔",
                style = MaterialTheme.typography.bodySmall,
                color = StudioMuted,
              )
              OutlinedTextField(
                value = rateBoxNote,
                onValueChange = { rateBoxNote = it },
                label = { Text("طے شدہ یا متوقع ریٹ (اختیاری)") },
                placeholder = { Text("مثلاً: طے شدہ ریٹ یا خالی چھوڑ دیں") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = studioInputColors(),
              )
            }
          }

          // Document Attachment
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  filePickerLauncher.launch(
                    arrayOf(
                      "application/pdf",
                      "image/*",
                      "application/msword",
                      "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    )
                  )
                },
            shape = RoundedCornerShape(12.dp),
            color = StudioSurfaceAlt,
            border = BorderStroke(1.dp, StudioBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.AttachFile,
                contentDescription = null,
                tint = StudioBlue,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "دستاویز یا تصویر منسلک کریں (اختیاری)",
                  style = MaterialTheme.typography.labelLarge,
                  color = StudioDeepBlue,
                )
                Text(
                  text =
                    if (attachedFileName.isBlank()) {
                      "پی ڈی ایف، تصویر یا ورڈ فائل منتخب کرنے کے لیے ٹچ کریں"
                    } else {
                      "منتخب شدہ فائل: $attachedFileName"
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = if (attachedFileName.isBlank()) StudioMuted else WhatsAppGreen,
                )
              }
            }
          }

          OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("مزید ہدایات") },
            placeholder = { Text("کوئی خاص تفصیل یہاں لکھیں...") },
            minLines = 3,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = studioInputColors(),
          )

          if (validationError != null) {
            Text(
              text = validationError!!,
              style = MaterialTheme.typography.bodySmall,
              color = StatusDanger,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = {
                val n = customerName.trim()
                val p = customerPhone.trim()
                if (n.isBlank() || p.isBlank()) {
                  validationError = "براہِ کرم کسٹمر کا نام اور موبائل نمبر درج کریں۔"
                  return@Button
                }
                val qty = quantityText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                val file = attachedFileName.ifBlank { "کوئی فائل منسلک نہیں" }
                submittedOrder =
                  onSubmitOrder(
                    n,
                    p,
                    selectedService,
                    qty,
                    rateBoxNote.trim(),
                    file,
                    notes.trim(),
                  )
              },
              modifier = Modifier.weight(1f).heightIn(min = 48.dp),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
            ) {
              Text(
                text = "آرڈر جمع کریں",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Button(
              onClick = {
                val qty = quantityText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                val file = attachedFileName.ifBlank { "فائل واٹس ایپ پر منسلک کی جائے گی" }
                onSendWhatsAppOrder(
                  customerName.trim(),
                  customerPhone.trim(),
                  selectedService,
                  qty,
                  rateBoxNote.trim(),
                  file,
                  notes.trim(),
                )
              },
              modifier = Modifier.weight(1.1f).heightIn(min = 48.dp),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.Chat,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = "واٹس ایپ پر بھیجیں",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          if (submittedOrder != null) {
            val order = submittedOrder!!
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = WhatsAppGreenSoft,
              border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.3f)),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = WhatsAppGreen,
                  )
                  Text(
                    text = "آرڈر جمع ہو گیا ہے!",
                    style = MaterialTheme.typography.titleMedium,
                    color = WhatsAppGreen,
                  )
                }
                Text(
                  text = "آپ کا آرڈر نمبر: ${order.id}\nاس نمبر کو محفوظ کر لیں تاکہ آپ اپنے آرڈر کا اسٹیٹس معلوم کر سکیں۔",
                  style = MaterialTheme.typography.bodyMedium,
                  color = StudioInk,
                )
                OutlinedButton(
                  onClick = { onTrackOrder(order.id) },
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, WhatsAppGreen),
                ) {
                  Text(text = "ابھی آرڈر ٹریک کریں", color = WhatsAppGreen)
                }
              }
            }
          }
        }
      }
    }

    // How it works card
    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "آرڈر کرنے کا طریقہ کار",
            style = MaterialTheme.typography.titleMedium,
            color = StudioDeepBlue,
          )
          Text("1. اپنی مطلوبہ سروس اور کاپیوں کی تعداد منتخب کریں۔", style = MaterialTheme.typography.bodyMedium, color = StudioInk)
          Text("2. ضرورت ہو تو دستاویز یا تصویر منسلک کریں۔", style = MaterialTheme.typography.bodyMedium, color = StudioInk)
          Text("3. آرڈر جمع کر کے اپنا آرڈر نمبر محفوظ کریں۔", style = MaterialTheme.typography.bodyMedium, color = StudioInk)
          Text("4. تصدیق اور فائل بھیجنے کے لیے واٹس ایپ بٹن دبائیں۔", style = MaterialTheme.typography.bodyMedium, color = StudioInk)

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = StatusWarningSoft,
            border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.25f)),
          ) {
            Text(
              text = "اہم اطلاع: منتخب کی گئی دستاویز براہِ راست سرور پر اپ لوڈ نہیں ہوتی؛ آرڈر کی تصدیق کے وقت واٹس ایپ چیٹ میں اپنی فائل ضرور منسلک کریں۔",
              style = MaterialTheme.typography.bodySmall,
              color = StatusWarning,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }
    }

    item { StudioFooter() }
  }
}

private fun resolveFileName(context: Context, uri: Uri): String {
  context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
    if (nameIndex >= 0 && cursor.moveToFirst()) {
      return cursor.getString(nameIndex) ?: "منسلک دستاویز"
    }
  }
  return uri.lastPathSegment ?: "منسلک دستاویز"
}
