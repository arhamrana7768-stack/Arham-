package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.ShopRepository
import com.example.model.AppDestination
import com.example.model.CustomerProfile
import com.example.model.OrderStatus
import com.example.model.RateInquiry
import com.example.model.ShopDefaults
import com.example.model.ShopService
import com.example.model.StudioOrder
import com.example.ui.components.StudioBottomNavBar
import com.example.ui.components.StudioTopBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderScreen
import com.example.ui.screens.TrackScreen
import com.example.ui.theme.RanaRaheelStudioTheme
import com.example.ui.theme.StudioCanvas
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      RanaRaheelStudioTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          RanaRaheelStudioApp()
        }
      }
    }
  }
}

@Composable
fun RanaRaheelStudioApp() {
  val context = LocalContext.current
  val repository = remember { ShopRepository(context) }
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
  var previousDestination by remember { mutableStateOf(AppDestination.HOME) }

  var services by remember { mutableStateOf(repository.loadServices()) }
  var orders by remember { mutableStateOf(repository.loadOrders()) }
  var inquiries by remember { mutableStateOf(repository.loadInquiries()) }
  var profile by remember { mutableStateOf(repository.loadProfile()) }
  var isAdminLoggedIn by remember { mutableStateOf(false) }

  var preselectedOrderService by remember { mutableStateOf("") }
  var initialTrackOrderId by remember { mutableStateOf("") }

  BackHandler(enabled = currentDestination != AppDestination.HOME) {
    currentDestination =
      if (currentDestination == AppDestination.ADMIN) previousDestination else AppDestination.HOME
  }

  fun showToastMessage(msg: String) {
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(msg)
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = StudioCanvas,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      StudioTopBar(
        currentDestination = currentDestination,
        onAdminClick = {
          previousDestination = currentDestination
          currentDestination = AppDestination.ADMIN
        },
        onCloseAdmin = {
          currentDestination =
            if (previousDestination == AppDestination.ADMIN) AppDestination.HOME
            else previousDestination
        },
      )
    },
    bottomBar = {
      if (currentDestination != AppDestination.ADMIN) {
        StudioBottomNavBar(
          currentDestination = currentDestination,
          onSelect = { dest -> currentDestination = dest },
        )
      }
    },
  ) { innerPadding ->
    Crossfade(
      targetState = currentDestination,
      label = "main_tab_crossfade",
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) { destination ->
      when (destination) {
        AppDestination.HOME ->
          HomeScreen(
            services = services,
            defaultCustomerName = profile.fullName,
            defaultCustomerPhone = profile.phone,
            onOrderService = { srvName ->
              preselectedOrderService = srvName
              currentDestination = AppDestination.ORDER
            },
            onOpenWhatsAppGeneral = {
              repository.openWhatsApp(
                "السلام علیکم! ${ShopDefaults.SHOP_NAME_URDU}، مجھے سروس کے بارے میں معلومات درکار ہیں۔"
              )
            },
            onAskRateWhatsApp = { serviceName, qty, details ->
              val msg = buildString {
                append("السلام علیکم! ${ShopDefaults.SHOP_NAME_URDU}\n")
                append("براہِ کرم اس سروس کا ریٹ بتا دیں:\n")
                append("سروس: $serviceName\n")
                append("تعداد: $qty\n")
                if (details.isNotBlank()) append("تفصیل: $details")
              }
              repository.openWhatsApp(msg)
            },
            onSaveRateInquiry = { name, phone, serviceName, qty, details ->
              val inquiry =
                RateInquiry(
                  id = repository.generateInquiryId(),
                  customerName = name,
                  customerPhone = phone,
                  serviceName = serviceName,
                  quantity = qty,
                  details = details,
                  quotedRate = "",
                  createdAt = repository.currentTimestampUrdu(),
                )
              inquiries = listOf(inquiry) + inquiries
              repository.saveInquiries(inquiries)
              inquiry.id
            },
            onCallPhone = { phone -> repository.dialPhone(phone) },
          )

        AppDestination.ORDER ->
          OrderScreen(
            services = services,
            preselectedService = preselectedOrderService,
            defaultName = profile.fullName,
            defaultPhone = profile.phone,
            onSubmitOrder = { name, phone, serviceName, qty, rateNote, fileName, notes ->
              val newOrder =
                StudioOrder(
                  id = repository.generateOrderId(),
                  customerName = name,
                  customerPhone = phone,
                  serviceName = serviceName,
                  quantity = qty,
                  rateBoxNote = rateNote,
                  confirmedRate = "",
                  fileName = fileName,
                  notes = notes,
                  status = OrderStatus.RECEIVED,
                  createdAt = repository.currentTimestampUrdu(),
                )
              orders = listOf(newOrder) + orders
              repository.saveOrders(orders)
              showToastMessage("آرڈر جمع ہو گیا: ${newOrder.id}")
              newOrder
            },
            onSendWhatsAppOrder = { name, phone, serviceName, qty, rateNote, fileName, notes ->
              val msg = buildString {
                append("نیا آرڈر - ${ShopDefaults.SHOP_NAME_URDU}\n")
                if (name.isNotBlank()) append("نام: $name\n")
                if (phone.isNotBlank()) append("موبائل: $phone\n")
                append("سروس: $serviceName\n")
                append("تعداد: $qty\n")
                if (rateNote.isNotBlank()) append("ریٹ نوٹ: $rateNote\n")
                append("فائل: $fileName\n")
                if (notes.isNotBlank()) append("ہدایات: $notes")
              }
              repository.openWhatsApp(msg)
            },
            onTrackOrder = { id ->
              initialTrackOrderId = id
              currentDestination = AppDestination.TRACK
            },
          )

        AppDestination.TRACK ->
          TrackScreen(
            orders = orders,
            initialTrackId = initialTrackOrderId,
            onContactOrderWhatsApp = { order ->
              val msg =
                "السلام علیکم! میرا آرڈر نمبر ${order.id} (${order.serviceName} × ${order.quantity}) ہے۔ براہِ کرم اس کی تفصیل اور ریٹ بتا دیں۔"
              repository.openWhatsApp(msg)
            },
          )

        AppDestination.ACCOUNT ->
          AccountScreen(
            profile = profile,
            onSaveQuickProfile = { name, phone ->
              val updated = CustomerProfile(fullName = name, phone = phone, isLoggedIn = true)
              profile = updated
              repository.saveProfile(updated)
              showToastMessage("کسٹمر کی تفصیلات محفوظ ہو گئیں")
            },
            onClearProfile = {
              val cleared = CustomerProfile()
              profile = cleared
              repository.saveProfile(cleared)
              showToastMessage("تفصیلات صاف کر دی گئیں")
            },
          )

        AppDestination.ADMIN ->
          AdminScreen(
            isAuthenticated = isAdminLoggedIn,
            services = services,
            orders = orders,
            inquiries = inquiries,
            onLoginSuccess = { isAdminLoggedIn = true },
            onLogout = { isAdminLoggedIn = false },
            onAddService = { title, subtitle, category ->
              val created =
                ShopService(
                  id = "srv_${System.currentTimeMillis()}",
                  titleUrdu = title,
                  subtitleUrdu = subtitle,
                  category = category,
                )
              services = services + created
              repository.saveServices(services)
              showToastMessage("نئی سروس شامل کر دی گئی")
            },
            onDeleteService = { id ->
              services = services.filterNot { it.id == id }
              repository.saveServices(services)
              showToastMessage("سروس حذف کر دی گئی")
            },
            onUpdateOrderStatus = { orderId, status ->
              orders = orders.map { if (it.id == orderId) it.copy(status = status) else it }
              repository.saveOrders(orders)
              showToastMessage("آرڈر اسٹیٹس اپ ڈیٹ ہو گیا")
            },
            onUpdateOrderConfirmedRate = { orderId, confirmedRate ->
              orders =
                orders.map {
                  if (it.id == orderId) it.copy(confirmedRate = confirmedRate) else it
                }
              repository.saveOrders(orders)
              showToastMessage("آرڈر کا حتمی ریٹ محفوظ ہو گیا")
            },
            onReplyInquiryWhatsApp = { inquiry, quote ->
              val updated =
                inquiries.map {
                  if (it.id == inquiry.id) it.copy(quotedRate = quote) else it
                }
              inquiries = updated
              repository.saveInquiries(updated)
              val msg = buildString {
                append("السلام علیکم! ${ShopDefaults.SHOP_NAME_URDU}\n")
                append("آپ کی ریٹ درخواست (${inquiry.id}) کی تفصیل:\n")
                append("سروس: ${inquiry.serviceName} (تعداد: ${inquiry.quantity})\n")
                if (quote.isNotBlank()) append("متوقع / طے شدہ ریٹ: $quote")
              }
              repository.openWhatsApp(msg)
            },
          )
      }
    }
  }
}
