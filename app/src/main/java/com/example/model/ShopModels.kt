package com.example.model

enum class AppDestination(val labelUrdu: String) {
  HOME("ہوم"),
  ORDER("آرڈر کریں"),
  TRACK("ٹریک کریں"),
  ACCOUNT("اکاؤنٹ"),
  ADMIN("ایڈمن"),
}

enum class ServiceCategory(val labelUrdu: String) {
  ALL("تمام خدمات"),
  PRINTING("فوٹو کاپی و پرنٹنگ"),
  PHOTO("فوٹو اسٹوڈیو"),
  DOCUMENTS("دستاویزات و کمپوزنگ"),
  ONLINE("آن لائن و سرکاری خدمات"),
}

enum class OrderStatus(val labelUrdu: String) {
  RECEIVED("موصول ہو گیا"),
  IN_PROGRESS("تیاری جاری ہے"),
  READY("تیار ہے"),
  COMPLETED("مکمل ہو گیا"),
  CANCELLED("منسوخ"),
}

data class ShopService(
  val id: String,
  val titleUrdu: String,
  val subtitleUrdu: String,
  val category: ServiceCategory,
)

data class StudioOrder(
  val id: String,
  val customerName: String,
  val customerPhone: String,
  val serviceName: String,
  val quantity: Int,
  val rateBoxNote: String,
  val confirmedRate: String,
  val fileName: String,
  val notes: String,
  val status: OrderStatus,
  val createdAt: String,
)

data class RateInquiry(
  val id: String,
  val customerName: String,
  val customerPhone: String,
  val serviceName: String,
  val quantity: Int,
  val details: String,
  val quotedRate: String,
  val createdAt: String,
)

data class CustomerProfile(
  val fullName: String = "",
  val phone: String = "",
  val isLoggedIn: Boolean = false,
)

object ShopDefaults {
  const val SHOP_NAME_URDU = "رانا راحیل فوٹو اسٹیٹ اینڈ فوٹو اسٹوڈیو ہرنولی"
  const val SHOP_SHORT_URDU = "رانا راحیل فوٹو اسٹیٹ"
  const val SHOP_LOCATION_URDU = "ہرنولی، ضلع میانوالی، پاکستان"
  const val PHONE_PRIMARY = "03006087768"
  const val PHONE_SECONDARY = "03005709121"
  const val WHATSAPP_NUMBER_INTL = "923006087768"
  const val ADMIN_PASSCODE = "786302"

  val defaultServices: List<ShopService> =
    listOf(
      ShopService(
        id = "srv_1",
        titleUrdu = "بلیک اینڈ وائٹ فوٹو کاپی",
        subtitleUrdu = "صاف اور تیز فوٹو کاپی تمام سائز میں",
        category = ServiceCategory.PRINTING,
      ),
      ShopService(
        id = "srv_2",
        titleUrdu = "کلر فوٹو کاپی",
        subtitleUrdu = "اعلیٰ معیار کی رنگین فوٹو کاپی",
        category = ServiceCategory.PRINTING,
      ),
      ShopService(
        id = "srv_3",
        titleUrdu = "کلر پرنٹنگ",
        subtitleUrdu = "لیزر کلر پرنٹنگ دستاویزات اور تصاویر",
        category = ServiceCategory.PRINTING,
      ),
      ShopService(
        id = "srv_4",
        titleUrdu = "بلیک اینڈ وائٹ پرنٹنگ",
        subtitleUrdu = "پی ڈی ایف، ورڈ اور تعلیمی نوٹس پرنٹنگ",
        category = ServiceCategory.PRINTING,
      ),
      ShopService(
        id = "srv_5",
        titleUrdu = "پاسپورٹ سائز تصاویر",
        subtitleUrdu = "فوری اسٹوڈیو کوالٹی تصاویر سفید یا نیلے پس منظر میں",
        category = ServiceCategory.PHOTO,
      ),
      ShopService(
        id = "srv_6",
        titleUrdu = "ارجنٹ فوٹو پرنٹنگ",
        subtitleUrdu = "موبائل یا کیمرے کی تصاویر کا فوری پرنٹ",
        category = ServiceCategory.PHOTO,
      ),
      ShopService(
        id = "srv_7",
        titleUrdu = "دستاویزات کی اسکیننگ",
        subtitleUrdu = "صاف پی ڈی ایف اور جے پی جی اسکیننگ",
        category = ServiceCategory.DOCUMENTS,
      ),
      ShopService(
        id = "srv_8",
        titleUrdu = "دستاویزات کی لیمینیشن",
        subtitleUrdu = "شناختی کارڈ، اسناد اور کاغذات کی مضبوط لیمینیشن",
        category = ServiceCategory.DOCUMENTS,
      ),
      ShopService(
        id = "srv_9",
        titleUrdu = "اردو اور انگلش کمپوزنگ",
        subtitleUrdu = "ان پیج اردو اور ایم ایس ورڈ میں پروفیشنل ٹائپنگ",
        category = ServiceCategory.DOCUMENTS,
      ),
      ShopService(
        id = "srv_10",
        titleUrdu = "سی وی (CV) اور ریزیومے بنانا",
        subtitleUrdu = "ملازمت اور ویزا کے لیے جدید سی وی ڈیزائن",
        category = ServiceCategory.DOCUMENTS,
      ),
      ShopService(
        id = "srv_11",
        titleUrdu = "آن لائن فارم پُر کرنا",
        subtitleUrdu = "داخلہ فارم، امتحان اور دیگر آن لائن اندراج",
        category = ServiceCategory.ONLINE,
      ),
      ShopService(
        id = "srv_12",
        titleUrdu = "آن لائن نوکری کی درخواستیں",
        subtitleUrdu = "سرکاری و نجی ملازمتوں کے آن لائن اپلائی کی سہولت",
        category = ServiceCategory.ONLINE,
      ),
      ShopService(
        id = "srv_13",
        titleUrdu = "سرکاری فیسوں کی ادائیگی",
        subtitleUrdu = "چالان فارم، تعلیمی بورڈ اور سرکاری فیسیں",
        category = ServiceCategory.ONLINE,
      ),
      ShopService(
        id = "srv_14",
        titleUrdu = "ڈرائیونگ لائسنس سروسز",
        subtitleUrdu = "لرنر، تجدید اور آن لائن اپائنٹمنٹ کی سہولت",
        category = ServiceCategory.ONLINE,
      ),
      ShopService(
        id = "srv_15",
        titleUrdu = "گاڑی کا ٹوکن ٹیکس",
        subtitleUrdu = "ایکسائز اینڈ ٹیکسیشن ٹوکن ٹیکس کی ادائیگی",
        category = ServiceCategory.ONLINE,
      ),
      ShopService(
        id = "srv_16",
        titleUrdu = "نادرا ای سہولت",
        subtitleUrdu = "بایومیٹرک تصدیق اور نادرا آن لائن خدمات",
        category = ServiceCategory.ONLINE,
      ),
      ShopService(
        id = "srv_17",
        titleUrdu = "جاز کیش اور ایزی پیسہ",
        subtitleUrdu = "رقم کی ترسیل، بل ادائیگی اور موبائل لوڈ",
        category = ServiceCategory.ONLINE,
      ),
    )
}
