package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.OrderStatus
import com.example.model.RateInquiry
import com.example.model.ServiceCategory
import com.example.model.ShopDefaults
import com.example.model.ShopService
import com.example.model.StudioOrder
import com.example.ui.components.OrderStatusRow
import com.example.ui.components.studioInputColors
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StudioBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDeepBlue
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceAlt
import com.example.ui.theme.WhatsAppGreen

@Composable
fun AdminScreen(
  isAuthenticated: Boolean,
  services: List<ShopService>,
  orders: List<StudioOrder>,
  inquiries: List<RateInquiry>,
  onLoginSuccess: () -> Unit,
  onLogout: () -> Unit,
  onAddService: (titleUrdu: String, subtitleUrdu: String, category: ServiceCategory) -> Unit,
  onDeleteService: (String) -> Unit,
  onUpdateOrderStatus: (orderId: String, status: OrderStatus) -> Unit,
  onUpdateOrderConfirmedRate: (orderId: String, confirmedRate: String) -> Unit,
  onReplyInquiryWhatsApp: (RateInquiry, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var password by remember { mutableStateOf("") }
  var loginError by remember { mutableStateOf<String?>(null) }

  var selectedSection by remember { mutableStateOf(0) } // 0: Orders, 1: Inquiries, 2: Services

  // New Service Form
  var newServiceTitle by remember { mutableStateOf("") }
  var newServiceSubtitle by remember { mutableStateOf("") }
  var newServiceCategory by remember { mutableStateOf(ServiceCategory.PRINTING) }
  var categoryMenuExpanded by remember { mutableStateOf(false) }

  if (!isAuthenticated) {
    LazyColumn(
      modifier = modifier.fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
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
            Text(
              text = "ایڈمن ڈیش بورڈ لاگ اِن",
              style = MaterialTheme.typography.titleLarge,
              color = StudioDeepBlue,
            )
            Text(
              text = "ایڈمن پینل کھولنے کے لیے پاس ورڈ درج کریں۔",
              style = MaterialTheme.typography.bodyMedium,
              color = StudioMuted,
            )
            OutlinedTextField(
              value = password,
              onValueChange = {
                password = it
                loginError = null
              },
              label = { Text("ایڈمن پاس ورڈ") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = studioInputColors(),
            )
            if (loginError != null) {
              Text(
                text = loginError!!,
                style = MaterialTheme.typography.bodySmall,
                color = StatusDanger,
              )
            }
            Button(
              onClick = {
                if (password == ShopDefaults.ADMIN_PASSCODE) {
                  password = ""
                  onLoginSuccess()
                } else {
                  loginError = "غلط ایڈمن پاس ورڈ۔"
                }
              },
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
            ) {
              Text(text = "ایڈمن لاگ اِن کریں")
            }
            Text(
              text = "اس پروٹوٹائپ کا ڈیمو پاس ورڈ: ${ShopDefaults.ADMIN_PASSCODE}",
              style = MaterialTheme.typography.bodySmall,
              color = StudioMuted,
            )
          }
        }
      }
    }
    return
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "ایڈمن ڈیش بورڈ",
          style = MaterialTheme.typography.headlineSmall,
          color = StudioDeepBlue,
        )
        OutlinedButton(
          onClick = onLogout,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, StatusDanger),
        ) {
          Icon(
            imageVector = Icons.Outlined.Logout,
            contentDescription = null,
            tint = StatusDanger,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(text = "لاگ آؤٹ", color = StatusDanger)
        }
      }
    }

    // Admin Section Tabs
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val tabs =
          listOf(
            "آرڈرز (${orders.size})",
            "ریٹ کی درخواستیں (${inquiries.size})",
            "خدمات کا انتظام (${services.size})",
          )
        tabs.forEachIndexed { index, label ->
          val active = selectedSection == index
          Surface(
            modifier =
              Modifier.heightIn(min = 42.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { selectedSection = index },
            shape = RoundedCornerShape(10.dp),
            color = if (active) StudioBlue else StudioSurface,
            border = BorderStroke(1.dp, if (active) StudioBlue else StudioBorder),
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) Color.White else StudioInk,
              )
            }
          }
        }
      }
    }

    when (selectedSection) {
      0 -> {
        if (orders.isEmpty()) {
          item {
            EmptyAdminNotice("ابھی تک کوئی آرڈر موصول نہیں ہوا۔")
          }
        } else {
          items(orders, key = { it.id }) { order ->
            AdminOrderCard(
              order = order,
              onUpdateStatus = { onUpdateOrderStatus(order.id, it) },
              onUpdateConfirmedRate = { onUpdateOrderConfirmedRate(order.id, it) },
            )
          }
        }
      }
      1 -> {
        if (inquiries.isEmpty()) {
          item {
            EmptyAdminNotice("ابھی تک کوئی ریٹ کی درخواست محفوظ نہیں ہوئی۔")
          }
        } else {
          items(inquiries, key = { it.id }) { item ->
            AdminInquiryCard(
              inquiry = item,
              onReplyWhatsApp = { quote -> onReplyInquiryWhatsApp(item, quote) },
            )
          }
        }
      }
      2 -> {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioBorder),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "نئی سروس شامل کریں (بغیر ریٹ)",
                style = MaterialTheme.typography.titleMedium,
                color = StudioDeepBlue,
              )
              OutlinedTextField(
                value = newServiceTitle,
                onValueChange = { newServiceTitle = it },
                label = { Text("سروس کا نام (اردو میں)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = studioInputColors(),
              )
              OutlinedTextField(
                value = newServiceSubtitle,
                onValueChange = { newServiceSubtitle = it },
                label = { Text("مختصر تفصیل (اختیاری)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = studioInputColors(),
              )
              Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .clickable { categoryMenuExpanded = true },
                  shape = RoundedCornerShape(12.dp),
                  color = StudioSurfaceAlt,
                  border = BorderStroke(1.dp, StudioBorder),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = "کیٹیگری: ${newServiceCategory.labelUrdu}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = StudioInk,
                    )
                    Icon(
                      imageVector = Icons.Outlined.KeyboardArrowDown,
                      contentDescription = null,
                      tint = StudioBlue,
                    )
                  }
                }
                DropdownMenu(
                  expanded = categoryMenuExpanded,
                  onDismissRequest = { categoryMenuExpanded = false },
                ) {
                  ServiceCategory.entries
                    .filter { it != ServiceCategory.ALL }
                    .forEach { cat ->
                      DropdownMenuItem(
                        text = { Text(cat.labelUrdu) },
                        onClick = {
                          newServiceCategory = cat
                          categoryMenuExpanded = false
                        },
                      )
                    }
                }
              }
              Button(
                onClick = {
                  val t = newServiceTitle.trim()
                  if (t.isNotBlank()) {
                    onAddService(t, newServiceSubtitle.trim(), newServiceCategory)
                    newServiceTitle = ""
                    newServiceSubtitle = ""
                  }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
              ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(text = "سروس شامل کریں")
              }
            }
          }
        }

        items(services, key = { it.id }) { srv ->
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioBorder),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = srv.titleUrdu,
                  style = MaterialTheme.typography.titleSmall,
                  color = StudioInk,
                )
                Text(
                  text = srv.category.labelUrdu,
                  style = MaterialTheme.typography.bodySmall,
                  color = StudioMuted,
                )
              }
              IconButton(
                onClick = { onDeleteService(srv.id) },
                modifier = Modifier.size(44.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.DeleteOutline,
                  contentDescription = "حذف کریں",
                  tint = StatusDanger,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminOrderCard(
  order: StudioOrder,
  onUpdateStatus: (OrderStatus) -> Unit,
  onUpdateConfirmedRate: (String) -> Unit,
) {
  var statusMenuExpanded by remember { mutableStateOf(false) }
  var rateInput by remember(order.id, order.confirmedRate) { mutableStateOf(order.confirmedRate) }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = StudioSurface,
    border = BorderStroke(1.dp, StudioBorder),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${order.id} · ${order.customerName}",
          style = MaterialTheme.typography.titleMedium,
          color = StudioDeepBlue,
        )
        OrderStatusRow(status = order.status)
      }

      Text(
        text = "${order.serviceName} × ${order.quantity} · موبائل: ${order.customerPhone}",
        style = MaterialTheme.typography.bodyMedium,
        color = StudioInk,
      )
      Text(
        text = "فائل: ${order.fileName} · ${order.createdAt}",
        style = MaterialTheme.typography.bodySmall,
        color = StudioMuted,
      )
      if (order.rateBoxNote.isNotBlank()) {
        Text(
          text = "کسٹمر کا ریٹ نوٹ: ${order.rateBoxNote}",
          style = MaterialTheme.typography.bodySmall,
          color = StudioDeepBlue,
        )
      }
      if (order.notes.isNotBlank()) {
        Text(
          text = "ہدایات: ${order.notes}",
          style = MaterialTheme.typography.bodySmall,
          color = StudioMuted,
        )
      }

      HorizontalDivider(color = StudioBorder)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(modifier = Modifier.weight(1f)) {
          OutlinedButton(
            onClick = { statusMenuExpanded = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, StudioBorder),
          ) {
            Text(text = "اسٹیٹس: ${order.status.labelUrdu}", color = StudioInk)
          }
          DropdownMenu(
            expanded = statusMenuExpanded,
            onDismissRequest = { statusMenuExpanded = false },
          ) {
            OrderStatus.entries.forEach { st ->
              DropdownMenuItem(
                text = { Text(st.labelUrdu) },
                onClick = {
                  onUpdateStatus(st)
                  statusMenuExpanded = false
                },
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = rateInput,
          onValueChange = { rateInput = it },
          label = { Text("حتمی ریٹ درج کریں (روپے)") },
          placeholder = { Text("مثلاً: 250 روپے") },
          singleLine = true,
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(10.dp),
          colors = studioInputColors(),
        )
        Button(
          onClick = { onUpdateConfirmedRate(rateInput.trim()) },
          modifier = Modifier.heightIn(min = 48.dp),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
        ) {
          Text(text = "محفوظ")
        }
      }
    }
  }
}

@Composable
private fun AdminInquiryCard(
  inquiry: RateInquiry,
  onReplyWhatsApp: (String) -> Unit,
) {
  var quoteText by remember(inquiry.id) { mutableStateOf(inquiry.quotedRate) }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = StudioSurface,
    border = BorderStroke(1.dp, StudioBorder),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = "${inquiry.id} · ${inquiry.serviceName} (تعداد: ${inquiry.quantity})",
        style = MaterialTheme.typography.titleMedium,
        color = StudioDeepBlue,
      )
      if (inquiry.customerName.isNotBlank() || inquiry.customerPhone.isNotBlank()) {
        Text(
          text = "کسٹمر: ${inquiry.customerName.ifBlank { "نام درج نہیں" }} · ${inquiry.customerPhone}",
          style = MaterialTheme.typography.bodySmall,
          color = StudioInk,
        )
      }
      if (inquiry.details.isNotBlank()) {
        Text(
          text = "تفصیل: ${inquiry.details}",
          style = MaterialTheme.typography.bodySmall,
          color = StudioMuted,
        )
      }
      Text(
        text = inquiry.createdAt,
        style = MaterialTheme.typography.bodySmall,
        color = StudioMuted,
      )
      OutlinedTextField(
        value = quoteText,
        onValueChange = { quoteText = it },
        label = { Text("ریٹ جواب لکھیں (اختیاری)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = studioInputColors(),
      )
      Button(
        onClick = { onReplyWhatsApp(quoteText.trim()) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.Chat,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(text = "واٹس ایپ پر ریٹ بھیجیں")
      }
    }
  }
}

@Composable
private fun EmptyAdminNotice(message: String) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = StudioSurfaceAlt,
    border = BorderStroke(1.dp, StudioBorder),
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = StudioMuted,
      modifier = Modifier.padding(18.dp),
    )
  }
}
