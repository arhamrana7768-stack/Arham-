package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.StudioOrder
import com.example.ui.components.OrderStatusRow
import com.example.ui.components.StudioFooter
import com.example.ui.components.studioInputColors
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDeepBlue
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSky
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceAlt
import com.example.ui.theme.WhatsAppGreen

@Composable
fun TrackScreen(
  orders: List<StudioOrder>,
  initialTrackId: String,
  onContactOrderWhatsApp: (StudioOrder) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchId by remember(initialTrackId) { mutableStateOf(initialTrackId) }
  var activeSearchId by remember(initialTrackId) { mutableStateOf(initialTrackId) }

  val matchedOrder =
    remember(orders, activeSearchId) {
      val clean = activeSearchId.trim().uppercase()
      if (clean.isBlank()) null else orders.find { it.id.uppercase() == clean }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Text(
        text = "اپنا آرڈر معلوم کریں",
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
            value = searchId,
            onValueChange = { searchId = it },
            label = { Text("آرڈر نمبر درج کریں") },
            placeholder = { Text("مثال: RR123456") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = studioInputColors(),
          )

          Button(
            onClick = { activeSearchId = searchId.trim().uppercase() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
          ) {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(text = "اسٹیٹس چیک کریں")
          }

          if (orders.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "آپ کے حالیہ آرڈرز:",
                style = MaterialTheme.typography.labelLarge,
                color = StudioMuted,
              )
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                orders.take(6).forEach { o ->
                  Surface(
                    modifier =
                      Modifier.clip(RoundedCornerShape(10.dp)).clickable {
                        searchId = o.id
                        activeSearchId = o.id
                      },
                    shape = RoundedCornerShape(10.dp),
                    color = StudioSky,
                    border = BorderStroke(1.dp, StudioBorder),
                  ) {
                    Text(
                      text = "${o.id} · ${o.serviceName}",
                      style = MaterialTheme.typography.labelMedium,
                      color = StudioDeepBlue,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    if (activeSearchId.isNotBlank()) {
      item {
        if (matchedOrder == null) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = StudioSurfaceAlt,
            border = BorderStroke(1.dp, StudioBorder),
          ) {
            Text(
              text = "اس فون میں \"$activeSearchId\" نمبر سے کوئی آرڈر موجود نہیں ہے۔ براہِ کرم درست آرڈر نمبر درج کریں یا واٹس ایپ پر دکان سے رابطہ کریں۔",
              style = MaterialTheme.typography.bodyMedium,
              color = StudioMuted,
              modifier = Modifier.padding(18.dp),
            )
          }
        } else {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioBorder),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "آرڈر نمبر: ${matchedOrder.id}",
                  style = MaterialTheme.typography.titleLarge,
                  color = StudioDeepBlue,
                )
                OrderStatusRow(status = matchedOrder.status)
              }

              HorizontalDivider(color = StudioBorder)

              DetailLine(label = "سروس", value = matchedOrder.serviceName)
              DetailLine(label = "تعداد", value = matchedOrder.quantity.toString())
              DetailLine(label = "کسٹمر", value = "${matchedOrder.customerName} (${matchedOrder.customerPhone})")
              DetailLine(label = "منسلک فائل", value = matchedOrder.fileName)
              if (matchedOrder.notes.isNotBlank()) {
                DetailLine(label = "ہدایات", value = matchedOrder.notes)
              }
              val rateDisplay =
                when {
                  matchedOrder.confirmedRate.isNotBlank() -> "${matchedOrder.confirmedRate} (دکان سے طے شدہ)"
                  matchedOrder.rateBoxNote.isNotBlank() -> "${matchedOrder.rateBoxNote} (کسٹمر نوٹ)"
                  else -> "حتمی ریٹ دکان سے تصدیق ہوگا"
                }
              DetailLine(label = "ریٹ کی تفصیل", value = rateDisplay)
              DetailLine(label = "تاریخ و وقت", value = matchedOrder.createdAt)

              Button(
                onClick = { onContactOrderWhatsApp(matchedOrder) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Outlined.Chat,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = "اس آرڈر کے لیے واٹس ایپ پر رابطہ کریں")
              }
            }
          }
        }
      }
    }

    item { StudioFooter() }
  }
}

@Composable
private fun DetailLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top,
  ) {
    Text(
      text = "$label:",
      style = MaterialTheme.typography.bodyMedium,
      color = StudioMuted,
      modifier = Modifier.weight(0.36f),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = StudioInk,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.weight(0.64f),
    )
  }
}
