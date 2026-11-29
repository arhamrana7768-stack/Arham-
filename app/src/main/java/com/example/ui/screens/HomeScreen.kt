package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ServiceCategory
import com.example.model.ShopDefaults
import com.example.model.ShopService
import com.example.ui.components.RateInquiryBoxCard
import com.example.ui.components.ServiceItemCard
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
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
  services: List<ShopService>,
  defaultCustomerName: String,
  defaultCustomerPhone: String,
  onOrderService: (String) -> Unit,
  onOpenWhatsAppGeneral: () -> Unit,
  onAskRateWhatsApp: (serviceName: String, quantity: Int, details: String) -> Unit,
  onSaveRateInquiry: (name: String, phone: String, serviceName: String, quantity: Int, details: String) -> String,
  onCallPhone: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember { mutableStateOf(ServiceCategory.ALL) }
  var searchQuery by remember { mutableStateOf("") }
  var rateBoxService by remember(services) {
    mutableStateOf(services.firstOrNull()?.titleUrdu ?: "")
  }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

  val filteredServices =
    remember(services, selectedCategory, searchQuery) {
      services.filter { service ->
        val matchesCategory =
          selectedCategory == ServiceCategory.ALL || service.category == selectedCategory
        val matchesQuery =
          searchQuery.isBlank() ||
            service.titleUrdu.contains(searchQuery.trim(), ignoreCase = true) ||
            service.subtitleUrdu.contains(searchQuery.trim(), ignoreCase = true)
        matchesCategory && matchesQuery
      }
    }

  LazyColumn(
    state = listState,
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Hero Card
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
      ) {
        Column {
          Box(
            modifier = Modifier.fillMaxWidth().height(190.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.hero_photo_studio_1795943217107),
              contentDescription = ShopDefaults.SHOP_NAME_URDU,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors =
                        listOf(
                          Color.Black.copy(alpha = 0.15f),
                          StudioDeepBlue.copy(alpha = 0.88f),
                        )
                    )
                  )
            )
            Column(
              modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = ShopDefaults.SHOP_NAME_URDU,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.LocationOn,
                  contentDescription = null,
                  tint = Color.White.copy(alpha = 0.9f),
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = ShopDefaults.SHOP_LOCATION_URDU,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.92f),
                )
              }
            }
          }

          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text =
                "معیاری فوٹو کاپی، کلر پرنٹنگ، پاسپورٹ سائز تصاویر، دستاویزی کام اور تمام آن لائن سرکاری و نجی خدمات ایک ہی جگہ۔",
              style = MaterialTheme.typography.bodyMedium,
              color = StudioInk,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = { onOrderService(services.firstOrNull()?.titleUrdu ?: "") },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioBlue),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Assignment,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "ابھی آرڈر کریں",
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Button(
                onClick = onOpenWhatsAppGeneral,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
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
                  text = "واٹس ایپ",
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { onCallPhone(ShopDefaults.PHONE_PRIMARY) },
                modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, StudioBorder),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Call,
                  contentDescription = null,
                  tint = StudioBlue,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = ShopDefaults.PHONE_PRIMARY,
                  color = StudioDeepBlue,
                  maxLines = 1,
                )
              }
              OutlinedButton(
                onClick = { onCallPhone(ShopDefaults.PHONE_SECONDARY) },
                modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, StudioBorder),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Call,
                  contentDescription = null,
                  tint = StudioBlue,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = ShopDefaults.PHONE_SECONDARY,
                  color = StudioDeepBlue,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }

    // 2. Dedicated Rate Box (where customer asks rate without placing an order)
    item {
      RateInquiryBoxCard(
        services = services,
        selectedServiceName = rateBoxService,
        onServiceSelected = { rateBoxService = it },
        onAskRateWhatsApp = onAskRateWhatsApp,
        onSaveRateInquiry = onSaveRateInquiry,
        defaultName = defaultCustomerName,
        defaultPhone = defaultCustomerPhone,
      )
    }

    // 3. Studio Portrait Showcase Card (without any rates)
    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.service_studio_portrait_1795943217658),
            contentDescription = "فوٹو اسٹوڈیو ہرنولی",
            contentScale = ContentScale.Crop,
            modifier =
              Modifier.size(92.dp)
                .clip(RoundedCornerShape(14.dp)),
          )
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "ارجنٹ پاسپورٹ اور اسٹوڈیو تصاویر",
              style = MaterialTheme.typography.titleMedium,
              color = StudioDeepBlue,
            )
            Text(
              text = "اسٹوڈیو لائٹنگ میں صاف اور معیاری تصاویر، شناختی کارڈ، پاسپورٹ اور ویزا سائز پرنٹنگ چند منٹوں میں۔",
              style = MaterialTheme.typography.bodySmall,
              color = StudioMuted,
            )
          }
        }
      }
    }

    // 4. Services Heading + Search + Category Tabs (Zero Rates)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "ہماری اہم خدمات",
          style = MaterialTheme.typography.titleLarge,
          color = StudioDeepBlue,
        )
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("سروس تلاش کریں (مثلاً فوٹو کاپی، نادرا، سی وی)...") },
          leadingIcon = {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              tint = StudioMuted,
            )
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          colors = studioInputColors(),
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ServiceCategory.entries.forEach { category ->
            val selected = selectedCategory == category
            Surface(
              modifier =
                Modifier.heightIn(min = 40.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { selectedCategory = category },
              shape = RoundedCornerShape(10.dp),
              color = if (selected) StudioBlue else StudioSurface,
              border = BorderStroke(1.dp, if (selected) StudioBlue else StudioBorder),
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = category.labelUrdu,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) Color.White else StudioInk,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }

    if (filteredServices.isEmpty()) {
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = StudioSurfaceAlt,
          border = BorderStroke(1.dp, StudioBorder),
        ) {
          Text(
            text = "اس تلاش کے مطابق کوئی سروس نہیں ملی۔",
            style = MaterialTheme.typography.bodyMedium,
            color = StudioMuted,
            modifier = Modifier.padding(18.dp),
          )
        }
      }
    } else {
      items(filteredServices, key = { it.id }) { service ->
        ServiceItemCard(
          service = service,
          onOrderClick = { onOrderService(service.titleUrdu) },
          onAskRateClick = {
            rateBoxService = service.titleUrdu
            scope.launch { listState.animateScrollToItem(1) }
          },
        )
      }
    }

    item { StudioFooter() }
  }
}
