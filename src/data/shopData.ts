import {OrderStatus, ServiceCategory, ShopService} from '../types';

export const SHOP_INFO = {
  nameUrdu: 'رانا راحیل فوٹو اسٹیٹ اینڈ فوٹو اسٹوڈیو ہرنولی',
  shortNameUrdu: 'رانا راحیل فوٹو اسٹیٹ',
  locationUrdu: 'ہرنولی، ضلع میانوالی، پاکستان',
  phonePrimary: '03006087768',
  phoneSecondary: '03005709121',
  whatsappIntl: '923006087768',
  adminPasscode: '786302',
};

export const CATEGORY_LABELS: Record<ServiceCategory, string> = {
  all: 'تمام خدمات',
  printing: 'فوٹو کاپی و پرنٹنگ',
  photo: 'فوٹو اسٹوڈیو',
  documents: 'دستاویزات و کمپوزنگ',
  online: 'آن لائن و سرکاری خدمات',
};

export const ORDER_STATUSES: OrderStatus[] = [
  'موصول ہو گیا',
  'تیاری جاری ہے',
  'تیار ہے',
  'مکمل ہو گیا',
  'منسوخ',
];

export const DEFAULT_SERVICES: ShopService[] = [
  {
    id: 'srv_1',
    titleUrdu: 'بلیک اینڈ وائٹ فوٹو کاپی',
    subtitleUrdu: 'صاف اور تیز فوٹو کاپی تمام سائز میں',
    category: 'printing',
  },
  {
    id: 'srv_2',
    titleUrdu: 'کلر فوٹو کاپی',
    subtitleUrdu: 'اعلیٰ معیار کی رنگین فوٹو کاپی',
    category: 'printing',
  },
  {
    id: 'srv_3',
    titleUrdu: 'کلر پرنٹنگ',
    subtitleUrdu: 'لیزر کلر پرنٹنگ دستاویزات اور تصاویر',
    category: 'printing',
  },
  {
    id: 'srv_4',
    titleUrdu: 'بلیک اینڈ وائٹ پرنٹنگ',
    subtitleUrdu: 'پی ڈی ایف، ورڈ اور تعلیمی نوٹس پرنٹنگ',
    category: 'printing',
  },
  {
    id: 'srv_5',
    titleUrdu: 'پاسپورٹ سائز تصاویر',
    subtitleUrdu: 'فوری اسٹوڈیو کوالٹی تصاویر سفید یا نیلے پس منظر میں',
    category: 'photo',
  },
  {
    id: 'srv_6',
    titleUrdu: 'ارجنٹ فوٹو پرنٹنگ',
    subtitleUrdu: 'موبائل یا کیمرے کی تصاویر کا فوری پرنٹ',
    category: 'photo',
  },
  {
    id: 'srv_7',
    titleUrdu: 'دستاویزات کی اسکیننگ',
    subtitleUrdu: 'صاف پی ڈی ایف اور جے پی جی اسکیننگ',
    category: 'documents',
  },
  {
    id: 'srv_8',
    titleUrdu: 'دستاویزات کی لیمینیشن',
    subtitleUrdu: 'شناختی کارڈ، اسناد اور کاغذات کی مضبوط لیمینیشن',
    category: 'documents',
  },
  {
    id: 'srv_9',
    titleUrdu: 'اردو اور انگلش کمپوزنگ',
    subtitleUrdu: 'ان پیج اردو اور ایم ایس ورڈ میں پروفیشنل ٹائپنگ',
    category: 'documents',
  },
  {
    id: 'srv_10',
    titleUrdu: 'سی وی (CV) اور ریزیومے بنانا',
    subtitleUrdu: 'ملازمت اور ویزا کے لیے جدید سی وی ڈیزائن',
    category: 'documents',
  },
  {
    id: 'srv_11',
    titleUrdu: 'آن لائن فارم پُر کرنا',
    subtitleUrdu: 'داخلہ فارم، امتحان اور دیگر آن لائن اندراج',
    category: 'online',
  },
  {
    id: 'srv_12',
    titleUrdu: 'آن لائن نوکری کی درخواستیں',
    subtitleUrdu: 'سرکاری و نجی ملازمتوں کے آن لائن اپلائی کی سہولت',
    category: 'online',
  },
  {
    id: 'srv_13',
    titleUrdu: 'سرکاری فیسوں کی ادائیگی',
    subtitleUrdu: 'چالان فارم، تعلیمی بورڈ اور سرکاری فیسیں',
    category: 'online',
  },
  {
    id: 'srv_14',
    titleUrdu: 'ڈرائیونگ لائسنس سروسز',
    subtitleUrdu: 'لرنر، تجدید اور آن لائن اپائنٹمنٹ کی سہولت',
    category: 'online',
  },
  {
    id: 'srv_15',
    titleUrdu: 'گاڑی کا ٹوکن ٹیکس',
    subtitleUrdu: 'ایکسائز اینڈ ٹیکسیشن ٹوکن ٹیکس کی ادائیگی',
    category: 'online',
  },
  {
    id: 'srv_16',
    titleUrdu: 'نادرا ای سہولت',
    subtitleUrdu: 'بایومیٹرک تصدیق اور نادرا آن لائن خدمات',
    category: 'online',
  },
  {
    id: 'srv_17',
    titleUrdu: 'جاز کیش اور ایزی پیسہ',
    subtitleUrdu: 'رقم کی ترسیل، بل ادائیگی اور موبائل لوڈ',
    category: 'online',
  },
];

export function buildWhatsAppUrl(message: string): string {
  return `https://wa.me/${SHOP_INFO.whatsappIntl}?text=${encodeURIComponent(message)}`;
}
