package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocalPrintshop
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppDestination
import com.example.model.OrderStatus
import com.example.model.ServiceCategory
import com.example.model.ShopDefaults
import com.example.model.ShopService
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerSoft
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioTopBar(
  currentDestination: AppDestination,
  onAdminClick: () -> Unit,
  onCloseAdmin: () -> Unit,
) {
  TopAppBar(
    title = {
      Text(
        text =
          if (currentDestination == AppDestination.ADMIN) {
            "ایڈمن پینل"
          } else {
            ShopDefaults.SHOP_SHORT_URDU
          },
        style = MaterialTheme.typography.titleLarge,
        color = StudioDeepBlue,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    actions = {
      if (currentDestination == AppDestination.ADMIN) {
        IconButton(onClick = onCloseAdmin, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = "ایڈمن پینل بند کریں",
            tint = StudioDeepBlue,
          )
        }
      } else {
        IconButton(onClick = onAdminClick, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Outlined.AdminPanelSettings,
            contentDescription = "ایڈمن پینل",
            tint = StudioBlue,
          )
        }
      }
    },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = StudioSurface,
        titleContentColor = StudioDeepBlue,
      ),
  )
}

@Composable
fun StudioBottomNavBar(
  currentDestination: AppDestination,
  onSelect: (AppDestination) -> Unit,
) {
  val items =
    listOf(
      AppDestination.HOME to Icons.Outlined.Home,
      AppDestination.ORDER to Icons.Outlined.Assignment,
      AppDestination.TRACK to Icons.Outlined.Search,
      AppDestination.ACCOUNT to Icons.Outlined.AccountCircle,
    )

  NavigationBar(
    containerColor = StudioSurface,
    tonalElevation = 0.dp,
  ) {
    items.forEach { (dest, icon) ->
      val selected = currentDestination == dest
      NavigationBarItem(
        selected = selected,
        onClick = { onSelect(dest) },
        icon = {
          Icon(
            imageVector = icon,
            contentDescription = dest.labelUrdu,
          )
        },
        label = {
          Text(
            text = dest.labelUrdu,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelMedium,
          )
        },
        colors =
          NavigationBarItemDefaults.colors(
            selectedIconColor = StudioBlue,
            selectedTextColor = StudioBlue,
            indicatorColor = StudioSky,
            unselectedIconColor = StudioMuted,
            unselectedTextColor = StudioMuted,
          ),
      )
    }
  }
}

fun categoryIcon(category: ServiceCategory): ImageVector =
  when (category) {
    ServiceCategory.PRINTING -> Icons.Outlined.LocalPrintshop
    ServiceCategory.PHOTO -> Icons.Outlined.CameraAlt
    ServiceCategory.DOCUMENTS -> Icons.Outlined.Description
    ServiceCategory.ONLINE -> Icons.Outlined.Public
    ServiceCategory.ALL -> Icons.Outlined.Description
  }

@Composable
fun ServiceItemCard(
  service: ShopService,
  onOrderClick: () -> Unit,
  onAskRateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = StudioSurface,
    border = BorderStroke(1.dp, StudioBorder),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(StudioSky),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = categoryIcon(service.category),
            contentDescription = null,
            tint = StudioBlue,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = service.titleUrdu,
            style = MaterialTheme.typography.titleMedium,
            color = StudioInk,
          )
          if (service.subtitleUrdu.isNotBlank()) {
            Text(
              text = service.subtitleUrdu,
              style = MaterialTheme.typography.bodySmall,
              color = StudioMuted,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onAskRateClick,
          modifier = Modifier.weight(1f).heightIn(min = 44.dp),
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, StudioBorder),
        ) {
          Text(
            text = "ریٹ معلوم کریں",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = StudioDeepBlue,
          )
        }
        Button(
          onClick = onOrderClick,
          modifier = Modifier.weight(1f).heightIn(min = 44.dp),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
        ) {
          Text(
            text = "آرڈر کریں",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun RateInquiryBoxCard(
  services: List<ShopService>,
  selectedServiceName: String,
  onServiceSelected: (String) -> Unit,
  onAskRateWhatsApp: (serviceName: String, quantity: Int, details: String) -> Unit,
  onSaveRateInquiry: (name: String, phone: String, serviceName: String, quantity: Int, details: String) -> String,
  defaultName: String,
  defaultPhone: String,
  modifier: Modifier = Modifier,
) {
  var quantityText by remember { mutableStateOf("1") }
  var details by remember { mutableStateOf("") }
  var customerName by remember(defaultName) { mutableStateOf(defaultName) }
  var customerPhone by remember(defaultPhone) { mutableStateOf(defaultPhone) }
  var dropdownExpanded by remember { mutableStateOf(false) }
  var savedInquiryId by remember { mutableStateOf<String?>(null) }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val effectiveService =
    selectedServiceName.ifBlank { services.firstOrNull()?.titleUrdu ?: "فوٹو کاپی" }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = StudioSurface,
    border = BorderStroke(1.5.dp, StudioBlue.copy(alpha = 0.28f)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(StudioSky),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Payments,
            contentDescription = null,
            tint = StudioBlue,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "ریٹ والا ڈبہ (بغیر آرڈر ریٹ معلوم کریں)",
            style = MaterialTheme.typography.titleMedium,
            color = StudioDeepBlue,
          )
          Text(
            text = "یہاں چیزوں کے ریٹ درج نہیں ہوتے — اپنی ضرورت لکھ کر دکان سے فوری ریٹ پوچھیں۔",
            style = MaterialTheme.typography.bodySmall,
            color = StudioMuted,
          )
        }
      }

      Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 52.dp)
              .clickable { dropdownExpanded = true },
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
                text = effectiveService,
                style = MaterialTheme.typography.bodyLarge,
                color = StudioInk,
                fontWeight = FontWeight.SemiBold,
              )
            }
            Icon(
              imageVector = Icons.Outlined.KeyboardArrowDown,
              contentDescription = "منتخب کریں",
              tint = StudioBlue,
            )
          }
        }

        DropdownMenu(
          expanded = dropdownExpanded,
          onDismissRequest = { dropdownExpanded = false },
        ) {
          services.forEach { srv ->
            DropdownMenuItem(
              text = { Text(text = srv.titleUrdu, style = MaterialTheme.typography.bodyMedium) },
              onClick = {
                onServiceSelected(srv.titleUrdu)
                dropdownExpanded = false
              },
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = quantityText,
          onValueChange = { input ->
            quantityText = input.filter { it.isDigit() }
            savedInquiryId = null
          },
          label = { Text("تعداد / کاپیاں") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(0.9f),
          shape = RoundedCornerShape(12.dp),
          colors = studioInputColors(),
        )
        OutlinedTextField(
          value = customerPhone,
          onValueChange = {
            customerPhone = it
            errorMsg = null
          },
          label = { Text("موبائل نمبر (اختیاری)") },
          placeholder = { Text("03XXXXXXXXX") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.weight(1.3f),
          shape = RoundedCornerShape(12.dp),
          colors = studioInputColors(),
        )
      }

      OutlinedTextField(
        value = customerName,
        onValueChange = { customerName = it },
        label = { Text("آپ کا نام (اختیاری)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = studioInputColors(),
      )

      OutlinedTextField(
        value = details,
        onValueChange = {
          details = it
          savedInquiryId = null
        },
        label = { Text("تفصیل لکھیں (مثلاً: دو طرفہ کاپی، پیپر سائز، یا ضروری کام)") },
        minLines = 2,
        maxLines = 3,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = studioInputColors(),
      )

      if (errorMsg != null) {
        Text(
          text = errorMsg!!,
          style = MaterialTheme.typography.bodySmall,
          color = StatusDanger,
        )
      }

      if (savedInquiryId != null) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = WhatsAppGreenSoft,
          border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.25f)),
        ) {
          Text(
            text = "ریٹ کی درخواست محفوظ ہو گئی ہے (نمبر: $savedInquiryId)۔ دکاندار جلد رابطہ کرے گا یا آپ براہِ راست واٹس ایپ پر پوچھ سکتے ہیں۔",
            style = MaterialTheme.typography.bodySmall,
            color = WhatsAppGreen,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = {
            val qty = quantityText.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val id = onSaveRateInquiry(customerName.trim(), customerPhone.trim(), effectiveService, qty, details.trim())
            savedInquiryId = id
          },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, StudioBlue),
        ) {
          Text(
            text = "درخواست محفوظ کریں",
            color = StudioBlue,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Button(
          onClick = {
            val qty = quantityText.toIntOrNull()?.coerceAtLeast(1) ?: 1
            onAskRateWhatsApp(effectiveService, qty, details.trim())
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
            text = "واٹس ایپ پر ریٹ پوچھیں",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun OrderStatusRow(status: OrderStatus, modifier: Modifier = Modifier) {
  val (bg, fg, icon) =
    when (status) {
      OrderStatus.RECEIVED -> Triple(StudioSky, StudioDeepBlue, Icons.Outlined.ReceiptLong)
      OrderStatus.IN_PROGRESS -> Triple(StatusWarningSoft, StatusWarning, Icons.Outlined.Schedule)
      OrderStatus.READY -> Triple(WhatsAppGreenSoft, WhatsAppGreen, Icons.Outlined.CheckCircle)
      OrderStatus.COMPLETED -> Triple(WhatsAppGreenSoft, WhatsAppGreen, Icons.Outlined.Verified)
      OrderStatus.CANCELLED -> Triple(StatusDangerSoft, StatusDanger, Icons.Outlined.Cancel)
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = bg,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = status.labelUrdu,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
fun StudioFooter() {
  Column(
    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    HorizontalDivider(color = StudioBorder)
    Spacer(Modifier.height(6.dp))
    Text(
      text = ShopDefaults.SHOP_NAME_URDU,
      style = MaterialTheme.typography.titleSmall,
      color = StudioDeepBlue,
    )
    Text(
      text = "${ShopDefaults.SHOP_LOCATION_URDU} · ${ShopDefaults.PHONE_PRIMARY} · ${ShopDefaults.PHONE_SECONDARY}",
      style = MaterialTheme.typography.bodySmall,
      color = StudioMuted,
    )
  }
}

@Composable
fun studioInputColors() =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StudioBlue,
    unfocusedBorderColor = StudioBorder,
    focusedContainerColor = StudioSurface,
    unfocusedContainerColor = StudioSurface,
    focusedLabelColor = StudioBlue,
    unfocusedLabelColor = StudioMuted,
  )
