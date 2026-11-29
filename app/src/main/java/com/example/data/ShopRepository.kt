package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.CustomerProfile
import com.example.model.OrderStatus
import com.example.model.RateInquiry
import com.example.model.ServiceCategory
import com.example.model.ShopDefaults
import com.example.model.ShopService
import com.example.model.StudioOrder
import java.io.File
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

class ShopRepository(private val context: Context) {

  private val servicesFile = File(context.filesDir, "rr_services.json")
  private val ordersFile = File(context.filesDir, "rr_orders.json")
  private val inquiriesFile = File(context.filesDir, "rr_inquiries.json")
  private val profileFile = File(context.filesDir, "rr_profile.json")

  fun loadServices(): List<ShopService> {
    if (!servicesFile.exists()) {
      saveServices(ShopDefaults.defaultServices)
      return ShopDefaults.defaultServices
    }
    return try {
      val array = JSONArray(servicesFile.readText())
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val category =
            runCatching { ServiceCategory.valueOf(obj.optString("category")) }
              .getOrDefault(ServiceCategory.DOCUMENTS)
          add(
            ShopService(
              id = obj.getString("id"),
              titleUrdu = obj.getString("titleUrdu"),
              subtitleUrdu = obj.optString("subtitleUrdu", ""),
              category = category,
            )
          )
        }
      }
    } catch (_: Exception) {
      ShopDefaults.defaultServices
    }
  }

  fun saveServices(services: List<ShopService>) {
    val array = JSONArray()
    services.forEach { s ->
      array.put(
        JSONObject().apply {
          put("id", s.id)
          put("titleUrdu", s.titleUrdu)
          put("subtitleUrdu", s.subtitleUrdu)
          put("category", s.category.name)
        }
      )
    }
    servicesFile.writeText(array.toString())
  }

  fun loadOrders(): List<StudioOrder> {
    if (!ordersFile.exists()) return emptyList()
    return try {
      val array = JSONArray(ordersFile.readText())
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val status =
            runCatching { OrderStatus.valueOf(obj.optString("status")) }
              .getOrDefault(OrderStatus.RECEIVED)
          add(
            StudioOrder(
              id = obj.getString("id"),
              customerName = obj.getString("customerName"),
              customerPhone = obj.getString("customerPhone"),
              serviceName = obj.getString("serviceName"),
              quantity = obj.optInt("quantity", 1),
              rateBoxNote = obj.optString("rateBoxNote", ""),
              confirmedRate = obj.optString("confirmedRate", ""),
              fileName = obj.optString("fileName", "کوئی فائل منسلک نہیں"),
              notes = obj.optString("notes", ""),
              status = status,
              createdAt = obj.optString("createdAt", ""),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveOrders(orders: List<StudioOrder>) {
    val array = JSONArray()
    orders.forEach { o ->
      array.put(
        JSONObject().apply {
          put("id", o.id)
          put("customerName", o.customerName)
          put("customerPhone", o.customerPhone)
          put("serviceName", o.serviceName)
          put("quantity", o.quantity)
          put("rateBoxNote", o.rateBoxNote)
          put("confirmedRate", o.confirmedRate)
          put("fileName", o.fileName)
          put("notes", o.notes)
          put("status", o.status.name)
          put("createdAt", o.createdAt)
        }
      )
    }
    ordersFile.writeText(array.toString())
  }

  fun loadInquiries(): List<RateInquiry> {
    if (!inquiriesFile.exists()) return emptyList()
    return try {
      val array = JSONArray(inquiriesFile.readText())
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          add(
            RateInquiry(
              id = obj.getString("id"),
              customerName = obj.optString("customerName", ""),
              customerPhone = obj.optString("customerPhone", ""),
              serviceName = obj.getString("serviceName"),
              quantity = obj.optInt("quantity", 1),
              details = obj.optString("details", ""),
              quotedRate = obj.optString("quotedRate", ""),
              createdAt = obj.optString("createdAt", ""),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveInquiries(inquiries: List<RateInquiry>) {
    val array = JSONArray()
    inquiries.forEach { item ->
      array.put(
        JSONObject().apply {
          put("id", item.id)
          put("customerName", item.customerName)
          put("customerPhone", item.customerPhone)
          put("serviceName", item.serviceName)
          put("quantity", item.quantity)
          put("details", item.details)
          put("quotedRate", item.quotedRate)
          put("createdAt", item.createdAt)
        }
      )
    }
    inquiriesFile.writeText(array.toString())
  }

  fun loadProfile(): CustomerProfile {
    if (!profileFile.exists()) return CustomerProfile()
    return try {
      val obj = JSONObject(profileFile.readText())
      CustomerProfile(
        fullName = obj.optString("fullName", ""),
        phone = obj.optString("phone", ""),
        isLoggedIn = obj.optBoolean("isLoggedIn", false),
      )
    } catch (_: Exception) {
      CustomerProfile()
    }
  }

  fun saveProfile(profile: CustomerProfile) {
    val obj =
      JSONObject().apply {
        put("fullName", profile.fullName)
        put("phone", profile.phone)
        put("isLoggedIn", profile.isLoggedIn)
      }
    profileFile.writeText(obj.toString())
  }

  fun currentTimestampUrdu(): String {
    val fmt = SimpleDateFormat("dd/MM/yyyy · hh:mm a", Locale.US)
    return fmt.format(Date())
  }

  fun generateOrderId(): String {
    val suffix = (System.currentTimeMillis() % 1_000_000L).toString().padStart(6, '0')
    return "RR$suffix"
  }

  fun generateInquiryId(): String {
    val suffix = (System.currentTimeMillis() % 1_000_000L).toString().padStart(6, '0')
    return "RT$suffix"
  }

  fun openWhatsApp(message: String) {
    val encoded = URLEncoder.encode(message, "UTF-8")
    val url = "https://wa.me/${ShopDefaults.WHATSAPP_NUMBER_INTL}?text=$encoded"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
  }

  fun dialPhone(phone: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
  }
}
