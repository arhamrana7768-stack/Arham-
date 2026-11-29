import React, {useEffect, useMemo, useRef, useState} from 'react';
import {
  Camera,
  CheckCircle2,
  ClipboardList,
  FileText,
  Globe,
  Home,
  LogOut,
  MapPin,
  MessageCircle,
  Paperclip,
  Phone,
  Plus,
  Printer,
  Search,
  ShieldCheck,
  Trash2,
  User,
  Wallet,
} from 'lucide-react';
import {
  buildWhatsAppUrl,
  CATEGORY_LABELS,
  DEFAULT_SERVICES,
  ORDER_STATUSES,
  SHOP_INFO,
} from './data/shopData';
import {
  AppTab,
  CustomerProfile,
  OrderStatus,
  RateInquiry,
  ServiceCategory,
  ShopService,
  StudioOrder,
} from './types';

function readStorage<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function categoryIcon(category: Exclude<ServiceCategory, 'all'>) {
  switch (category) {
    case 'printing':
      return <Printer className="h-5 w-5 text-[#0759A6]" />;
    case 'photo':
      return <Camera className="h-5 w-5 text-[#0759A6]" />;
    case 'documents':
      return <FileText className="h-5 w-5 text-[#0759A6]" />;
    case 'online':
      return <Globe className="h-5 w-5 text-[#0759A6]" />;
  }
}

export default function App() {
  const [activeTab, setActiveTab] = useState<AppTab>('home');
  const [services, setServices] = useState<ShopService[]>(() =>
    readStorage('rr_services_v2', DEFAULT_SERVICES),
  );
  const [orders, setOrders] = useState<StudioOrder[]>(() => readStorage('rr_orders_v2', []));
  const [inquiries, setInquiries] = useState<RateInquiry[]>(() =>
    readStorage('rr_inquiries_v2', []),
  );
  const [profile, setProfile] = useState<CustomerProfile>(() =>
    readStorage('rr_profile_v2', {fullName: '', phone: '', isLoggedIn: false}),
  );

  // Toast feedback
  const [toastMsg, setToastMsg] = useState<string | null>(null);
  const showToast = (msg: string) => {
    setToastMsg(msg);
    setTimeout(() => {
      setToastMsg((prev) => (prev === msg ? null : prev));
    }, 3500);
  };

  useEffect(() => {
    localStorage.setItem('rr_services_v2', JSON.stringify(services));
  }, [services]);

  useEffect(() => {
    localStorage.setItem('rr_orders_v2', JSON.stringify(orders));
  }, [orders]);

  useEffect(() => {
    localStorage.setItem('rr_inquiries_v2', JSON.stringify(inquiries));
  }, [inquiries]);

  useEffect(() => {
    localStorage.setItem('rr_profile_v2', JSON.stringify(profile));
  }, [profile]);

  // Home state
  const [selectedCategory, setSelectedCategory] = useState<ServiceCategory>('all');
  const [searchQuery, setSearchQuery] = useState('');
  const rateBoxRef = useRef<HTMLDivElement | null>(null);

  // Rate Inquiry Box state (where customer checks rate without placing an order)
  const [rateService, setRateService] = useState<string>(
    services[0]?.titleUrdu || 'بلیک اینڈ وائٹ فوٹو کاپی',
  );
  const [rateQty, setRateQty] = useState<string>('1');
  const [rateName, setRateName] = useState<string>(profile.fullName);
  const [ratePhone, setRatePhone] = useState<string>(profile.phone);
  const [rateDetails, setRateDetails] = useState<string>('');
  const [savedInquiryId, setSavedInquiryId] = useState<string | null>(null);

  // Order Form state
  const [orderName, setOrderName] = useState<string>(profile.fullName);
  const [orderPhone, setOrderPhone] = useState<string>(profile.phone);
  const [orderService, setOrderService] = useState<string>(
    services[0]?.titleUrdu || 'بلیک اینڈ وائٹ فوٹو کاپی',
  );
  const [orderQty, setOrderQty] = useState<string>('1');
  const [orderRateBox, setOrderRateBox] = useState<string>('');
  const [orderFileName, setOrderFileName] = useState<string>('');
  const [orderNotes, setOrderNotes] = useState<string>('');
  const [orderError, setOrderError] = useState<string | null>(null);
  const [lastOrder, setLastOrder] = useState<StudioOrder | null>(null);

  // Track state
  const [trackInput, setTrackInput] = useState<string>('');
  const [trackedId, setTrackedId] = useState<string>('');

  // Account state
  const [accountMode, setAccountMode] = useState<'login' | 'register'>('login');
  const [loginPhone, setLoginPhone] = useState<string>(profile.phone);
  const [loginPass, setLoginPass] = useState<string>('');
  const [loginMsg, setLoginMsg] = useState<string | null>(null);
  const [regName, setRegName] = useState<string>(profile.fullName);
  const [regPhone, setRegPhone] = useState<string>(profile.phone);
  const [regCnic, setRegCnic] = useState<string>('');
  const [regDob, setRegDob] = useState<string>('');
  const [regPass, setRegPass] = useState<string>('');
  const [regPass2, setRegPass2] = useState<string>('');
  const [regMsg, setRegMsg] = useState<{text: string; isError: boolean} | null>(null);

  // Admin state
  const [isAdminAuth, setIsAdminAuth] = useState<boolean>(
    () => sessionStorage.getItem('rr_admin') === 'yes',
  );
  const [adminPassInput, setAdminPassInput] = useState<string>('');
  const [adminLoginError, setAdminLoginError] = useState<string | null>(null);
  const [adminSection, setAdminSection] = useState<'orders' | 'inquiries' | 'services'>('orders');
  const [newServiceTitle, setNewServiceTitle] = useState<string>('');
  const [newServiceSub, setNewServiceSub] = useState<string>('');
  const [newServiceCat, setNewServiceCat] = useState<Exclude<ServiceCategory, 'all'>>('printing');
  const [orderRateDrafts, setOrderRateDrafts] = useState<Record<string, string>>({});
  const [inquiryQuoteDrafts, setInquiryQuoteDrafts] = useState<Record<string, string>>({});

  // Sync saved customer profile into empty fields
  useEffect(() => {
    if (profile.fullName && !orderName) setOrderName(profile.fullName);
    if (profile.phone && !orderPhone) setOrderPhone(profile.phone);
    if (profile.fullName && !rateName) setRateName(profile.fullName);
    if (profile.phone && !ratePhone) setRatePhone(profile.phone);
  }, [profile]);

  const filteredServices = useMemo(() => {
    return services.filter((srv) => {
      const catOk = selectedCategory === 'all' || srv.category === selectedCategory;
      const q = searchQuery.trim();
      const qOk =
        !q ||
        srv.titleUrdu.includes(q) ||
        srv.subtitleUrdu.includes(q);
      return catOk && qOk;
    });
  }, [services, selectedCategory, searchQuery]);

  const matchedOrder = useMemo(() => {
    const clean = trackedId.trim().toUpperCase();
    if (!clean) return null;
    return orders.find((o) => o.id.toUpperCase() === clean) || null;
  }, [orders, trackedId]);

  const handleOrderThisService = (titleUrdu: string) => {
    setOrderService(titleUrdu);
    setActiveTab('order');
    window.scrollTo({top: 0, behavior: 'smooth'});
  };

  const handleAskRateThisService = (titleUrdu: string) => {
    setRateService(titleUrdu);
    setSavedInquiryId(null);
    rateBoxRef.current?.scrollIntoView({behavior: 'smooth', block: 'center'});
  };

  const handleSaveInquiry = () => {
    const qty = Math.max(1, Number(rateQty) || 1);
    const id = 'RT' + Date.now().toString().slice(-6);
    const item: RateInquiry = {
      id,
      customerName: rateName.trim(),
      customerPhone: ratePhone.trim(),
      serviceName: rateService,
      quantity: qty,
      details: rateDetails.trim(),
      quotedRate: '',
      createdAt: new Date().toLocaleString('en-PK'),
    };
    setInquiries((prev) => [item, ...prev]);
    setSavedInquiryId(id);
    showToast(`ریٹ کی درخواست محفوظ ہو گئی (${id})`);
  };

  const getRateWhatsAppUrl = () => {
    const qty = Math.max(1, Number(rateQty) || 1);
    const lines = [
      `السلام علیکم! ${SHOP_INFO.nameUrdu}`,
      'براہِ کرم اس سروس کا ریٹ بتا دیں:',
      `سروس: ${rateService}`,
      `تعداد: ${qty}`,
    ];
    if (rateDetails.trim()) lines.push(`تفصیل: ${rateDetails.trim()}`);
    return buildWhatsAppUrl(lines.join('\n'));
  };

  const handleSubmitOrder = (e: React.FormEvent) => {
    e.preventDefault();
    const name = orderName.trim();
    const phone = orderPhone.trim();
    if (!name || !phone) {
      setOrderError('براہِ کرم کسٹمر کا نام اور موبائل نمبر درج کریں۔');
      return;
    }
    setOrderError(null);
    const qty = Math.max(1, Number(orderQty) || 1);
    const id = 'RR' + Date.now().toString().slice(-6);
    const newOrder: StudioOrder = {
      id,
      customerName: name,
      customerPhone: phone,
      serviceName: orderService,
      quantity: qty,
      rateBoxNote: orderRateBox.trim(),
      confirmedRate: '',
      fileName: orderFileName || 'کوئی فائل منسلک نہیں',
      notes: orderNotes.trim(),
      status: 'موصول ہو گیا',
      createdAt: new Date().toLocaleString('en-PK'),
    };
    setOrders((prev) => [newOrder, ...prev]);
    setLastOrder(newOrder);
    showToast(`آرڈر جمع ہو گیا: ${id}`);
  };

  const getOrderWhatsAppUrl = () => {
    const qty = Math.max(1, Number(orderQty) || 1);
    const lines = [`نیا آرڈر - ${SHOP_INFO.nameUrdu}`];
    if (orderName.trim()) lines.push(`نام: ${orderName.trim()}`);
    if (orderPhone.trim()) lines.push(`موبائل: ${orderPhone.trim()}`);
    lines.push(`سروس: ${orderService}`);
    lines.push(`تعداد: ${qty}`);
    if (orderRateBox.trim()) lines.push(`ریٹ نوٹ: ${orderRateBox.trim()}`);
    lines.push(`فائل: ${orderFileName || 'فائل واٹس ایپ پر منسلک کی جائے گی'}`);
    if (orderNotes.trim()) lines.push(`ہدایات: ${orderNotes.trim()}`);
    return buildWhatsAppUrl(lines.join('\n'));
  };

  const handleAdminLogin = (e: React.FormEvent) => {
    e.preventDefault();
    if (adminPassInput === SHOP_INFO.adminPasscode) {
      sessionStorage.setItem('rr_admin', 'yes');
      setIsAdminAuth(true);
      setAdminPassInput('');
      setAdminLoginError(null);
    } else {
      setAdminLoginError('غلط ایڈمن پاس ورڈ۔');
    }
  };

  const handleAdminLogout = () => {
    sessionStorage.removeItem('rr_admin');
    setIsAdminAuth(false);
  };

  const handleAddService = (e: React.FormEvent) => {
    e.preventDefault();
    const title = newServiceTitle.trim();
    if (!title) return;
    const item: ShopService = {
      id: `srv_${Date.now()}`,
      titleUrdu: title,
      subtitleUrdu: newServiceSub.trim(),
      category: newServiceCat,
    };
    setServices((prev) => [...prev, item]);
    setNewServiceTitle('');
    setNewServiceSub('');
    showToast('نئی سروس شامل کر دی گئی');
  };

  return (
    <div dir="rtl" className="min-h-screen flex flex-col bg-[#F5F8FC] text-[#14273D] pb-20 md:pb-6">
      {/* 3-Zone Top Bar */}
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur-md border-b border-[#D6E3F0]">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 h-14 flex items-center justify-between gap-8">
          <button
            type="button"
            onClick={() => setActiveTab('home')}
            className="text-lg font-bold text-[#073B70] whitespace-nowrap shrink-0 cursor-pointer hover:text-[#0759A6] transition-colors"
          >
            {SHOP_INFO.shortNameUrdu}
          </button>

          <nav className="hidden md:flex items-center gap-6 text-sm font-semibold text-[#5D7085]">
            <button
              type="button"
              onClick={() => setActiveTab('home')}
              className={`whitespace-nowrap shrink-0 py-1 cursor-pointer transition-colors ${
                activeTab === 'home' ? 'text-[#0759A6] border-b-2 border-[#0759A6]' : 'hover:text-[#14273D]'
              }`}
            >
              ہوم
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('order')}
              className={`whitespace-nowrap shrink-0 py-1 cursor-pointer transition-colors ${
                activeTab === 'order' ? 'text-[#0759A6] border-b-2 border-[#0759A6]' : 'hover:text-[#14273D]'
              }`}
            >
              آرڈر کریں
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('track')}
              className={`whitespace-nowrap shrink-0 py-1 cursor-pointer transition-colors ${
                activeTab === 'track' ? 'text-[#0759A6] border-b-2 border-[#0759A6]' : 'hover:text-[#14273D]'
              }`}
            >
              ٹریک کریں
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('account')}
              className={`whitespace-nowrap shrink-0 py-1 cursor-pointer transition-colors ${
                activeTab === 'account' ? 'text-[#0759A6] border-b-2 border-[#0759A6]' : 'hover:text-[#14273D]'
              }`}
            >
              اکاؤنٹ
            </button>
          </nav>

          <div className="shrink-0">
            <button
              type="button"
              onClick={() => setActiveTab(activeTab === 'admin' ? 'home' : 'admin')}
              className={`px-3.5 py-2 text-xs sm:text-sm font-semibold rounded-lg whitespace-nowrap shrink-0 cursor-pointer flex items-center gap-1.5 transition-colors ${
                activeTab === 'admin'
                  ? 'bg-[#073B70] text-white'
                  : 'bg-[#EAF4FF] text-[#073B70] hover:bg-[#D6E9FF]'
              }`}
            >
              <ShieldCheck className="h-4 w-4" />
              <span>{activeTab === 'admin' ? 'بند کریں' : 'ایڈمن پینل'}</span>
            </button>
          </div>
        </div>
      </header>

      {toastMsg && (
        <div className="fixed top-16 left-4 right-4 z-40 max-w-md mx-auto bg-[#073B70] text-white text-sm px-4 py-3 rounded-xl shadow-lg text-center">
          {toastMsg}
        </div>
      )}

      <main className="flex-1 max-w-6xl w-full mx-auto px-4 sm:px-6 py-6 space-y-6">
        {/* HOME TAB */}
        {activeTab === 'home' && (
          <>
            {/* Hero Section */}
            <section className="bg-white border border-[#D6E3F0] rounded-2xl overflow-hidden grid grid-cols-1 lg:grid-cols-12 items-stretch">
              <div className="lg:col-span-7 p-6 sm:p-8 flex flex-col justify-between gap-5">
                <div className="space-y-3">
                  <h1 className="text-2xl sm:text-3xl font-bold text-[#073B70] leading-snug text-balance">
                    {SHOP_INFO.nameUrdu}
                  </h1>
                  <p className="text-sm sm:text-base text-[#5D7085] leading-relaxed">
                    ہرنولی میں معیاری بلیک اینڈ وائٹ اور کلر فوٹو کاپی، لیزر پرنٹنگ، فوری پاسپورٹ سائز تصاویر، دستاویزی کام اور تمام آن لائن سرکاری و نجی خدمات۔
                  </p>
                  <div className="flex flex-wrap items-center gap-x-4 gap-y-2 text-sm text-[#14273D] pt-1">
                    <span className="inline-flex items-center gap-1.5">
                      <MapPin className="h-4 w-4 text-[#0759A6]" />
                      {SHOP_INFO.locationUrdu}
                    </span>
                    <span className="text-[#D6E3F0]">·</span>
                    <a
                      href={`tel:${SHOP_INFO.phonePrimary}`}
                      className="inline-flex items-center gap-1.5 font-medium text-[#0759A6] hover:underline"
                      dir="ltr"
                    >
                      <Phone className="h-4 w-4" />
                      {SHOP_INFO.phonePrimary}
                    </a>
                    <span className="text-[#D6E3F0]">·</span>
                    <a
                      href={`tel:${SHOP_INFO.phoneSecondary}`}
                      className="inline-flex items-center gap-1.5 font-medium text-[#0759A6] hover:underline"
                      dir="ltr"
                    >
                      <Phone className="h-4 w-4" />
                      {SHOP_INFO.phoneSecondary}
                    </a>
                  </div>
                </div>

                <div className="flex flex-wrap items-center gap-3 pt-2">
                  <button
                    type="button"
                    onClick={() => handleOrderThisService(services[0]?.titleUrdu || '')}
                    className="px-5 py-3 rounded-xl bg-[#0759A6] text-white font-semibold text-sm hover:bg-[#073B70] transition-colors inline-flex items-center gap-2 cursor-pointer"
                  >
                    <ClipboardList className="h-4 w-4" />
                    <span>ابھی آرڈر کریں</span>
                  </button>
                  <a
                    href={buildWhatsAppUrl(
                      `السلام علیکم! ${SHOP_INFO.nameUrdu}، مجھے سروس کے بارے میں معلومات درکار ہیں۔`,
                    )}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="px-5 py-3 rounded-xl bg-[#15803D] text-white font-semibold text-sm hover:bg-[#166534] transition-colors inline-flex items-center gap-2"
                  >
                    <MessageCircle className="h-4 w-4" />
                    <span>واٹس ایپ رابطہ</span>
                  </a>
                </div>
              </div>

              <div className="lg:col-span-5 min-h-[220px] relative bg-[#EAF4FF]">
                <img
                  src="/src/assets/images/hero_photo_studio_1795943217107.jpg"
                  alt={SHOP_INFO.nameUrdu}
                  referrerPolicy="no-referrer"
                  className="w-full h-full object-cover"
                />
              </div>
            </section>

            {/* Dedicated Rate Inquiry Box (Without placing an order, NO rates displayed) */}
            <section
              ref={rateBoxRef}
              className="bg-white border-2 border-[#0759A6]/25 rounded-2xl p-5 sm:p-6 space-y-4"
            >
              <div className="flex items-start gap-3">
                <div className="h-11 w-11 rounded-xl bg-[#EAF4FF] flex items-center justify-center shrink-0">
                  <Wallet className="h-5 w-5 text-[#0759A6]" />
                </div>
                <div>
                  <h2 className="text-lg font-bold text-[#073B70]">
                    ریٹ والا ڈبہ (بغیر آرڈر ریٹ معلوم کریں)
                  </h2>
                  <p className="text-xs sm:text-sm text-[#5D7085]">
                    یہاں چیزوں کے ریٹ درج نہیں ہوتے — اپنی مطلوبہ سروس اور تعداد لکھ کر دکان سے فوری ریٹ پوچھیں۔
                  </p>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
                <div className="md:col-span-2">
                  <label className="block text-xs font-semibold text-[#5D7085] mb-1">
                    سروس منتخب کریں
                  </label>
                  <select
                    value={rateService}
                    onChange={(e) => {
                      setRateService(e.target.value);
                      setSavedInquiryId(null);
                    }}
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-[#F0F5FB] text-[#14273D] text-sm focus:outline-none focus:border-[#0759A6]"
                  >
                    {services.map((srv) => (
                      <option key={srv.id} value={srv.titleUrdu}>
                        {srv.titleUrdu}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-[#5D7085] mb-1">
                    تعداد / کاپیاں
                  </label>
                  <input
                    type="number"
                    min={1}
                    value={rateQty}
                    onChange={(e) => {
                      setRateQty(e.target.value);
                      setSavedInquiryId(null);
                    }}
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-[#14273D] text-sm tabular-nums focus:outline-none focus:border-[#0759A6]"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-[#5D7085] mb-1">
                    موبائل نمبر (اختیاری)
                  </label>
                  <input
                    type="tel"
                    placeholder="03XXXXXXXXX"
                    value={ratePhone}
                    onChange={(e) => setRatePhone(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-[#14273D] text-sm focus:outline-none focus:border-[#0759A6]"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-[#5D7085] mb-1">
                    آپ کا نام (اختیاری)
                  </label>
                  <input
                    type="text"
                    placeholder="اپنا نام لکھیں"
                    value={rateName}
                    onChange={(e) => setRateName(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-[#14273D] text-sm focus:outline-none focus:border-[#0759A6]"
                  />
                </div>
                <div className="md:col-span-2">
                  <label className="block text-xs font-semibold text-[#5D7085] mb-1">
                    تفصیل لکھیں (مثلاً: یکطرفہ یا دوطرفہ کاپی، پیپر سائز)
                  </label>
                  <input
                    type="text"
                    placeholder="اپنی ضرورت کی مختصر تفصیل..."
                    value={rateDetails}
                    onChange={(e) => {
                      setRateDetails(e.target.value);
                      setSavedInquiryId(null);
                    }}
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-[#14273D] text-sm focus:outline-none focus:border-[#0759A6]"
                  />
                </div>
              </div>

              {savedInquiryId && (
                <div className="p-3 rounded-xl bg-[#EAF8EF] border border-[#15803D]/25 text-xs sm:text-sm text-[#15803D]">
                  ریٹ کی درخواست محفوظ ہو گئی ہے (نمبر: <strong>{savedInquiryId}</strong>)۔ دکاندار جلد رابطہ کرے گا یا آپ واٹس ایپ پر فوری پوچھ سکتے ہیں۔
                </div>
              )}

              <div className="flex flex-wrap items-center gap-3">
                <a
                  href={getRateWhatsAppUrl()}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="px-5 py-2.5 rounded-xl bg-[#15803D] text-white font-semibold text-sm hover:bg-[#166534] transition-colors inline-flex items-center gap-2"
                >
                  <MessageCircle className="h-4 w-4" />
                  <span>واٹس ایپ پر ریٹ پوچھیں</span>
                </a>
                <button
                  type="button"
                  onClick={handleSaveInquiry}
                  className="px-5 py-2.5 rounded-xl border border-[#0759A6] text-[#0759A6] font-semibold text-sm hover:bg-[#EAF4FF] transition-colors cursor-pointer"
                >
                  ریٹ کی درخواست محفوظ کریں
                </button>
              </div>
            </section>

            {/* Studio Feature Strip */}
            <section className="bg-white border border-[#D6E3F0] rounded-2xl p-4 sm:p-5 flex flex-col sm:flex-row items-center gap-4">
              <img
                src="/src/assets/images/service_studio_portrait_1795943217658.jpg"
                alt="پاسپورٹ سائز اور اسٹوڈیو تصاویر"
                referrerPolicy="no-referrer"
                className="w-full sm:w-44 h-32 object-cover rounded-xl shrink-0"
              />
              <div className="space-y-1.5 flex-1">
                <h2 className="text-lg font-bold text-[#073B70]">
                  ارجنٹ پاسپورٹ اور اسٹوڈیو تصاویر
                </h2>
                <p className="text-sm text-[#5D7085]">
                  اسٹوڈیو لائٹنگ میں صاف اور معیاری تصاویر، شناختی کارڈ، پاسپورٹ اور ویزا سائز پرنٹنگ چند منٹوں میں تیار کی جاتی ہے۔
                </p>
              </div>
            </section>

            {/* Services Catalog (STRICTLY ZERO RATES) */}
            <section className="space-y-4">
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                <h2 className="text-xl font-bold text-[#073B70]">ہماری اہم خدمات</h2>
                <div className="relative w-full sm:w-72">
                  <Search className="h-4 w-4 text-[#5D7085] absolute right-3 top-1/2 -translate-y-1/2" />
                  <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    placeholder="سروس تلاش کریں..."
                    className="w-full pr-9 pl-3 py-2 rounded-xl border border-[#D6E3F0] bg-white text-sm focus:outline-none focus:border-[#0759A6]"
                  />
                </div>
              </div>

              <div className="flex items-center gap-2 overflow-x-auto pb-1">
                {(Object.keys(CATEGORY_LABELS) as ServiceCategory[]).map((cat) => (
                  <button
                    key={cat}
                    type="button"
                    onClick={() => setSelectedCategory(cat)}
                    className={`px-3.5 py-2 rounded-xl text-xs sm:text-sm font-semibold whitespace-nowrap shrink-0 cursor-pointer border transition-colors ${
                      selectedCategory === cat
                        ? 'bg-[#0759A6] text-white border-[#0759A6]'
                        : 'bg-white text-[#14273D] border-[#D6E3F0] hover:bg-[#F0F5FB]'
                    }`}
                  >
                    {CATEGORY_LABELS[cat]}
                  </button>
                ))}
              </div>

              {filteredServices.length === 0 ? (
                <div className="bg-white border border-[#D6E3F0] rounded-2xl p-6 text-center text-sm text-[#5D7085]">
                  اس تلاش کے مطابق کوئی سروس نہیں ملی۔
                </div>
              ) : (
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                  {filteredServices.map((srv) => (
                    <div
                      key={srv.id}
                      className="bg-white border border-[#D6E3F0] rounded-2xl p-4 flex flex-col justify-between gap-4"
                    >
                      <div className="flex items-start gap-3">
                        <div className="h-11 w-11 rounded-xl bg-[#EAF4FF] flex items-center justify-center shrink-0">
                          {categoryIcon(srv.category)}
                        </div>
                        <div className="space-y-1">
                          <h3 className="font-bold text-[#14273D] text-base leading-snug">
                            {srv.titleUrdu}
                          </h3>
                          {srv.subtitleUrdu && (
                            <p className="text-xs text-[#5D7085] leading-relaxed">
                              {srv.subtitleUrdu}
                            </p>
                          )}
                        </div>
                      </div>

                      <div className="grid grid-cols-2 gap-2">
                        <button
                          type="button"
                          onClick={() => handleAskRateThisService(srv.titleUrdu)}
                          className="py-2 px-3 rounded-xl border border-[#D6E3F0] text-[#073B70] text-xs font-semibold hover:bg-[#F0F5FB] transition-colors cursor-pointer whitespace-nowrap"
                        >
                          ریٹ معلوم کریں
                        </button>
                        <button
                          type="button"
                          onClick={() => handleOrderThisService(srv.titleUrdu)}
                          className="py-2 px-3 rounded-xl bg-[#0759A6] text-white text-xs font-semibold hover:bg-[#073B70] transition-colors cursor-pointer whitespace-nowrap"
                        >
                          آرڈر کریں
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </section>
          </>
        )}

        {/* ORDER TAB */}
        {activeTab === 'order' && (
          <section className="space-y-5">
            <h1 className="text-2xl font-bold text-[#073B70]">آن لائن آرڈر کریں</h1>

            <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
              <form
                onSubmit={handleSubmitOrder}
                className="lg:col-span-7 bg-white border border-[#D6E3F0] rounded-2xl p-5 sm:p-6 space-y-4"
              >
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-semibold text-[#14273D] mb-1">
                      کسٹمر کا نام *
                    </label>
                    <input
                      type="text"
                      value={orderName}
                      onChange={(e) => {
                        setOrderName(e.target.value);
                        setOrderError(null);
                      }}
                      placeholder="اپنا نام لکھیں"
                      className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-sm focus:outline-none focus:border-[#0759A6]"
                    />
                  </div>
                  <div>
                    <label className="block text-sm font-semibold text-[#14273D] mb-1">
                      موبائل نمبر *
                    </label>
                    <input
                      type="tel"
                      value={orderPhone}
                      onChange={(e) => {
                        setOrderPhone(e.target.value);
                        setOrderError(null);
                      }}
                      placeholder="03XXXXXXXXX"
                      className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-sm focus:outline-none focus:border-[#0759A6]"
                    />
                  </div>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                  <div className="sm:col-span-2">
                    <label className="block text-sm font-semibold text-[#14273D] mb-1">
                      سروس منتخب کریں (بغیر ریٹ)
                    </label>
                    <select
                      value={orderService}
                      onChange={(e) => setOrderService(e.target.value)}
                      className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-[#F0F5FB] text-sm focus:outline-none focus:border-[#0759A6]"
                    >
                      {services.map((srv) => (
                        <option key={srv.id} value={srv.titleUrdu}>
                          {srv.titleUrdu}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div>
                    <label className="block text-sm font-semibold text-[#14273D] mb-1">
                      کاپیوں کی تعداد
                    </label>
                    <input
                      type="number"
                      min={1}
                      value={orderQty}
                      onChange={(e) => setOrderQty(e.target.value)}
                      className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-sm tabular-nums focus:outline-none focus:border-[#0759A6]"
                    />
                  </div>
                </div>

                {/* Dedicated Rate Box inside Order Form */}
                <div className="rounded-xl bg-[#EAF4FF]/70 border border-[#0759A6]/25 p-4 space-y-2">
                  <div className="flex items-center gap-2 text-sm font-bold text-[#073B70]">
                    <Wallet className="h-4 w-4" />
                    <span>ریٹ والا ڈبہ</span>
                  </div>
                  <p className="text-xs text-[#5D7085]">
                    چیزوں کے ریٹ یہاں ظاہر نہیں کیے گئے۔ اگر دکان سے ریٹ طے ہو چکا ہے تو نیچے لکھ دیں، ورنہ خالی چھوڑ دیں — حتمی ریٹ دکان سے تصدیق ہوگا۔
                  </p>
                  <input
                    type="text"
                    value={orderRateBox}
                    onChange={(e) => setOrderRateBox(e.target.value)}
                    placeholder="طے شدہ یا متوقع ریٹ (اختیاری)"
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-sm focus:outline-none focus:border-[#0759A6]"
                  />
                </div>

                <div>
                  <label className="block text-sm font-semibold text-[#14273D] mb-1">
                    دستاویز یا تصویر منسلک کریں (اختیاری)
                  </label>
                  <label className="flex items-center gap-3 px-4 py-3 rounded-xl border border-[#D6E3F0] bg-[#F0F5FB] cursor-pointer hover:bg-[#E4EFFA] transition-colors">
                    <Paperclip className="h-4 w-4 text-[#0759A6] shrink-0" />
                    <span className="text-xs sm:text-sm text-[#14273D] truncate">
                      {orderFileName
                        ? `منتخب شدہ فائل: ${orderFileName}`
                        : 'پی ڈی ایف، تصویر یا ورڈ فائل منتخب کریں'}
                    </span>
                    <input
                      type="file"
                      accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
                      className="hidden"
                      onChange={(e) => {
                        const file = e.target.files?.[0];
                        setOrderFileName(file ? file.name : '');
                      }}
                    />
                  </label>
                </div>

                <div>
                  <label className="block text-sm font-semibold text-[#14273D] mb-1">
                    مزید ہدایات
                  </label>
                  <textarea
                    rows={3}
                    value={orderNotes}
                    onChange={(e) => setOrderNotes(e.target.value)}
                    placeholder="کوئی خاص تفصیل یا ہدایت یہاں لکھیں..."
                    className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-sm focus:outline-none focus:border-[#0759A6]"
                  />
                </div>

                {orderError && <p className="text-xs text-[#BE2E3C] font-medium">{orderError}</p>}

                <div className="flex flex-wrap gap-3 pt-1">
                  <button
                    type="submit"
                    className="flex-1 min-w-[150px] py-3 px-4 rounded-xl bg-[#0759A6] text-white font-semibold text-sm hover:bg-[#073B70] transition-colors cursor-pointer"
                  >
                    آرڈر جمع کریں
                  </button>
                  <a
                    href={getOrderWhatsAppUrl()}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="flex-1 min-w-[150px] py-3 px-4 rounded-xl bg-[#15803D] text-white font-semibold text-sm hover:bg-[#166534] transition-colors inline-flex items-center justify-center gap-2"
                  >
                    <MessageCircle className="h-4 w-4" />
                    <span>واٹس ایپ پر بھیجیں</span>
                  </a>
                </div>

                {lastOrder && (
                  <div className="p-4 rounded-xl bg-[#EAF8EF] border border-[#15803D]/30 space-y-2">
                    <div className="flex items-center gap-2 text-[#15803D] font-bold text-sm">
                      <CheckCircle2 className="h-5 w-5" />
                      <span>آرڈر جمع ہو گیا ہے!</span>
                    </div>
                    <p className="text-xs sm:text-sm text-[#14273D]">
                      آپ کا آرڈر نمبر: <strong dir="ltr">{lastOrder.id}</strong> — اسے محفوظ کر لیں تاکہ آپ اسٹیٹس چیک کر سکیں۔
                    </p>
                    <button
                      type="button"
                      onClick={() => {
                        setTrackInput(lastOrder.id);
                        setTrackedId(lastOrder.id);
                        setActiveTab('track');
                      }}
                      className="px-3.5 py-1.5 rounded-lg border border-[#15803D] text-[#15803D] text-xs font-semibold hover:bg-white transition-colors cursor-pointer"
                    >
                      ابھی آرڈر ٹریک کریں
                    </button>
                  </div>
                )}
              </form>

              <div className="lg:col-span-5 bg-white border border-[#D6E3F0] rounded-2xl p-5 sm:p-6 space-y-3">
                <h2 className="text-lg font-bold text-[#073B70]">آرڈر کرنے کا طریقہ کار</h2>
                <ol className="space-y-2 text-sm text-[#14273D] list-decimal list-inside">
                  <li>اپنی مطلوبہ سروس اور کاپیوں کی تعداد منتخب کریں۔</li>
                  <li>ضرورت ہو تو دستاویز یا تصویر منسلک کریں۔</li>
                  <li>آرڈر جمع کر کے اپنا آرڈر نمبر محفوظ کریں۔</li>
                  <li>تصدیق اور فائل بھیجنے کے لیے واٹس ایپ پر رابطہ کریں۔</li>
                </ol>
                <div className="p-3 rounded-xl bg-[#FFF6E5] border border-[#B45309]/25 text-xs text-[#B45309]">
                  اہم اطلاع: منتخب کی گئی دستاویز سرور پر اپ لوڈ نہیں ہوتی؛ آرڈر کی تصدیق کے وقت واٹس ایپ چیٹ میں اپنی فائل ضرور منسلک کریں۔
                </div>
              </div>
            </div>
          </section>
        )}

        {/* TRACK TAB */}
        {activeTab === 'track' && (
          <section className="space-y-5 max-w-3xl">
            <h1 className="text-2xl font-bold text-[#073B70]">اپنا آرڈر معلوم کریں</h1>

            <div className="bg-white border border-[#D6E3F0] rounded-2xl p-5 sm:p-6 space-y-4">
              <div className="flex flex-col sm:flex-row gap-3">
                <input
                  type="text"
                  value={trackInput}
                  onChange={(e) => setTrackInput(e.target.value)}
                  placeholder="آرڈر نمبر درج کریں (مثال: RR123456)"
                  className="flex-1 px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-white text-sm focus:outline-none focus:border-[#0759A6]"
                />
                <button
                  type="button"
                  onClick={() => setTrackedId(trackInput.trim().toUpperCase())}
                  className="px-5 py-2.5 rounded-xl bg-[#0759A6] text-white font-semibold text-sm hover:bg-[#073B70] transition-colors inline-flex items-center justify-center gap-2 cursor-pointer"
                >
                  <Search className="h-4 w-4" />
                  <span>اسٹیٹس چیک کریں</span>
                </button>
              </div>

              {orders.length > 0 && (
                <div className="space-y-2">
                  <p className="text-xs font-semibold text-[#5D7085]">آپ کے حالیہ آرڈرز:</p>
                  <div className="flex flex-wrap gap-2">
                    {orders.slice(0, 6).map((o) => (
                      <button
                        key={o.id}
                        type="button"
                        onClick={() => {
                          setTrackInput(o.id);
                          setTrackedId(o.id);
                        }}
                        className="px-3 py-1.5 rounded-lg bg-[#EAF4FF] border border-[#D6E3F0] text-xs font-semibold text-[#073B70] hover:bg-[#D6E9FF] cursor-pointer"
                      >
                        {o.id} · {o.serviceName}
                      </button>
                    ))}
                  </div>
                </div>
              )}
            </div>

            {trackedId && (
              <div className="bg-white border border-[#D6E3F0] rounded-2xl p-5 sm:p-6">
                {!matchedOrder ? (
                  <p className="text-sm text-[#5D7085]">
                    اس براؤزر میں <strong>{trackedId}</strong> نمبر سے کوئی آرڈر موجود نہیں ہے۔ براہِ کرم درست آرڈر نمبر درج کریں یا واٹس ایپ پر دکان سے رابطہ کریں۔
                  </p>
                ) : (
                  <div className="space-y-3 text-sm">
                    <div className="flex flex-wrap items-center justify-between gap-2 pb-3 border-b border-[#D6E3F0]">
                      <h2 className="text-lg font-bold text-[#073B70]">
                        آرڈر نمبر: <span dir="ltr">{matchedOrder.id}</span>
                      </h2>
                      <span className="px-3 py-1 rounded-lg bg-[#EAF4FF] text-[#073B70] text-xs font-bold">
                        {matchedOrder.status}
                      </span>
                    </div>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                      <p>
                        <span className="text-[#5D7085]">سروس:</span>{' '}
                        <strong>{matchedOrder.serviceName}</strong>
                      </p>
                      <p>
                        <span className="text-[#5D7085]">تعداد:</span>{' '}
                        <strong className="tabular-nums">{matchedOrder.quantity}</strong>
                      </p>
                      <p>
                        <span className="text-[#5D7085]">کسٹمر:</span>{' '}
                        <strong>
                          {matchedOrder.customerName} ({matchedOrder.customerPhone})
                        </strong>
                      </p>
                      <p>
                        <span className="text-[#5D7085]">فائل:</span>{' '}
                        <strong>{matchedOrder.fileName}</strong>
                      </p>
                      <p className="sm:col-span-2">
                        <span className="text-[#5D7085]">ریٹ کی تفصیل:</span>{' '}
                        <strong>
                          {matchedOrder.confirmedRate
                            ? `${matchedOrder.confirmedRate} (دکان سے طے شدہ)`
                            : matchedOrder.rateBoxNote
                              ? `${matchedOrder.rateBoxNote} (کسٹمر نوٹ)`
                              : 'حتمی ریٹ دکان سے تصدیق ہوگا'}
                        </strong>
                      </p>
                      {matchedOrder.notes && (
                        <p className="sm:col-span-2">
                          <span className="text-[#5D7085]">ہدایات:</span> {matchedOrder.notes}
                        </p>
                      )}
                      <p className="sm:col-span-2 text-xs text-[#5D7085]">
                        تاریخ: {matchedOrder.createdAt}
                      </p>
                    </div>
                    <div className="pt-2">
                      <a
                        href={buildWhatsAppUrl(
                          `السلام علیکم! میرا آرڈر نمبر ${matchedOrder.id} (${matchedOrder.serviceName} × ${matchedOrder.quantity}) ہے۔ براہِ کرم اس کی تفصیل اور ریٹ بتا دیں۔`,
                        )}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#15803D] text-white text-xs sm:text-sm font-semibold hover:bg-[#166534]"
                      >
                        <MessageCircle className="h-4 w-4" />
                        <span>اس آرڈر کے لیے واٹس ایپ پر رابطہ کریں</span>
                      </a>
                    </div>
                  </div>
                )}
              </div>
            )}
          </section>
        )}

        {/* ACCOUNT TAB */}
        {activeTab === 'account' && (
          <section className="space-y-5 max-w-2xl">
            <h1 className="text-2xl font-bold text-[#073B70]">کسٹمر اکاؤنٹ</h1>

            {profile.isLoggedIn && profile.fullName && (
              <div className="bg-[#EAF8EF] border border-[#15803D]/25 rounded-2xl p-4 flex flex-wrap items-center justify-between gap-3">
                <div className="text-sm">
                  <p className="font-bold text-[#15803D]">محفوظ شدہ کسٹمر تفصیلات</p>
                  <p className="text-[#14273D]">
                    {profile.fullName} · <span dir="ltr">{profile.phone}</span>
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => {
                    setProfile({fullName: '', phone: '', isLoggedIn: false});
                    showToast('تفصیلات صاف کر دی گئیں');
                  }}
                  className="px-3.5 py-2 rounded-xl border border-[#BE2E3C] text-[#BE2E3C] text-xs font-semibold cursor-pointer hover:bg-white"
                >
                  تفصیلات صاف کریں
                </button>
              </div>
            )}

            <div className="bg-white border border-[#D6E3F0] rounded-2xl p-5 sm:p-6 space-y-4">
              <div className="grid grid-cols-2 p-1 rounded-xl bg-[#F0F5FB] border border-[#D6E3F0]">
                <button
                  type="button"
                  onClick={() => setAccountMode('login')}
                  className={`py-2 rounded-lg text-sm font-semibold cursor-pointer transition-colors ${
                    accountMode === 'login' ? 'bg-[#0759A6] text-white' : 'text-[#14273D]'
                  }`}
                >
                  کسٹمر لاگ اِن
                </button>
                <button
                  type="button"
                  onClick={() => setAccountMode('register')}
                  className={`py-2 rounded-lg text-sm font-semibold cursor-pointer transition-colors ${
                    accountMode === 'register' ? 'bg-[#0759A6] text-white' : 'text-[#14273D]'
                  }`}
                >
                  نیا اکاؤنٹ بنائیں
                </button>
              </div>

              <div className="p-3 rounded-xl bg-[#FFF6E5] border border-[#B45309]/25 text-xs text-[#B45309]">
                رازداری اور حفاظت کی اطلاع: یہ ایپ شناختی کارڈ نمبر، تاریخِ پیدائش یا پاس ورڈ کسی سرور پر محفوظ نہیں کرتی۔ براہِ کرم یہاں اصل شناختی کارڈ یا حساس معلومات درج نہ کریں۔
              </div>

              {accountMode === 'login' ? (
                <div className="space-y-3">
                  <div>
                    <label className="block text-sm font-semibold mb-1">موبائل نمبر</label>
                    <input
                      type="tel"
                      value={loginPhone}
                      onChange={(e) => {
                        setLoginPhone(e.target.value);
                        setLoginMsg(null);
                      }}
                      placeholder="03XXXXXXXXX"
                      className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                    />
                  </div>
                  <div>
                    <label className="block text-sm font-semibold mb-1">پاس ورڈ (ڈیمو)</label>
                    <input
                      type="password"
                      value={loginPass}
                      onChange={(e) => {
                        setLoginPass(e.target.value);
                        setLoginMsg(null);
                      }}
                      className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                    />
                  </div>
                  <button
                    type="button"
                    onClick={() =>
                      setLoginMsg(
                        'کسٹمر لاگ اِن ایک مقامی ڈیمو سہولت ہے؛ اصل اکاؤنٹ سیکیورٹی کے لیے سرور بیک اینڈ درکار ہوتا ہے۔ آپ بغیر لاگ اِن بھی براہِ راست آرڈر کر سکتے ہیں۔',
                      )
                    }
                    className="w-full py-2.5 rounded-xl bg-[#0759A6] text-white font-semibold text-sm cursor-pointer hover:bg-[#073B70]"
                  >
                    لاگ اِن کریں
                  </button>
                  {loginMsg && <p className="text-xs text-[#5D7085]">{loginMsg}</p>}
                </div>
              ) : (
                <div className="space-y-3">
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                      <label className="block text-sm font-semibold mb-1">مکمل نام *</label>
                      <input
                        type="text"
                        value={regName}
                        onChange={(e) => setRegName(e.target.value)}
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-semibold mb-1">موبائل نمبر *</label>
                      <input
                        type="tel"
                        value={regPhone}
                        onChange={(e) => setRegPhone(e.target.value)}
                        placeholder="03XXXXXXXXX"
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                      />
                    </div>
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                      <label className="block text-sm font-semibold mb-1">
                        شناختی کارڈ (صرف ڈیمو فیلڈ)
                      </label>
                      <input
                        type="text"
                        maxLength={15}
                        value={regCnic}
                        onChange={(e) => setRegCnic(e.target.value)}
                        placeholder="XXXXX-XXXXXXX-X"
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-semibold mb-1">
                        تاریخِ پیدائش (صرف ڈیمو فیلڈ)
                      </label>
                      <input
                        type="date"
                        value={regDob}
                        onChange={(e) => setRegDob(e.target.value)}
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                      />
                    </div>
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                      <label className="block text-sm font-semibold mb-1">پاس ورڈ بنائیں</label>
                      <input
                        type="password"
                        value={regPass}
                        onChange={(e) => setRegPass(e.target.value)}
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-semibold mb-1">
                        پاس ورڈ دوبارہ درج کریں
                      </label>
                      <input
                        type="password"
                        value={regPass2}
                        onChange={(e) => setRegPass2(e.target.value)}
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                      />
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      const n = regName.trim();
                      const p = regPhone.trim();
                      if (!n || !p) {
                        setRegMsg({
                          text: 'براہِ کرم اپنا نام اور موبائل نمبر درج کریں۔',
                          isError: true,
                        });
                        return;
                      }
                      if (regPass !== regPass2) {
                        setRegMsg({
                          text: 'دونوں پاس ورڈ آپس میں نہیں مل رہے۔',
                          isError: true,
                        });
                        return;
                      }
                      setProfile({fullName: n, phone: p, isLoggedIn: true});
                      setRegMsg({
                        text: 'آپ کا نام اور موبائل نمبر اس براؤزر میں آرڈر فارم خودکار پُر کرنے کے لیے محفوظ کر لیا گیا ہے۔ شناختی کارڈ یا پاس ورڈ محفوظ نہیں کیا گیا۔',
                        isError: false,
                      });
                    }}
                    className="w-full py-2.5 rounded-xl bg-[#0759A6] text-white font-semibold text-sm cursor-pointer hover:bg-[#073B70]"
                  >
                    رجسٹر / تفصیلات محفوظ کریں
                  </button>
                  {regMsg && (
                    <p
                      className={`text-xs ${
                        regMsg.isError ? 'text-[#BE2E3C]' : 'text-[#15803D]'
                      }`}
                    >
                      {regMsg.text}
                    </p>
                  )}
                </div>
              )}
            </div>
          </section>
        )}

        {/* ADMIN TAB */}
        {activeTab === 'admin' && (
          <section className="space-y-5">
            {!isAdminAuth ? (
              <form
                onSubmit={handleAdminLogin}
                className="max-w-md bg-white border border-[#D6E3F0] rounded-2xl p-6 space-y-4"
              >
                <h1 className="text-xl font-bold text-[#073B70]">ایڈمن ڈیش بورڈ لاگ اِن</h1>
                <p className="text-sm text-[#5D7085]">ایڈمن پینل کھولنے کے لیے پاس ورڈ درج کریں۔</p>
                <input
                  type="password"
                  value={adminPassInput}
                  onChange={(e) => {
                    setAdminPassInput(e.target.value);
                    setAdminLoginError(null);
                  }}
                  placeholder="ایڈمن پاس ورڈ"
                  className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                />
                {adminLoginError && <p className="text-xs text-[#BE2E3C]">{adminLoginError}</p>}
                <button
                  type="submit"
                  className="w-full py-2.5 rounded-xl bg-[#0759A6] text-white font-semibold text-sm cursor-pointer hover:bg-[#073B70]"
                >
                  ایڈمن لاگ اِن کریں
                </button>
                <p className="text-xs text-[#5D7085]">
                  اس پروٹوٹائپ کا ڈیمو پاس ورڈ: {SHOP_INFO.adminPasscode}
                </p>
              </form>
            ) : (
              <>
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <h1 className="text-2xl font-bold text-[#073B70]">ایڈمن ڈیش بورڈ</h1>
                  <button
                    type="button"
                    onClick={handleAdminLogout}
                    className="px-4 py-2 rounded-xl border border-[#BE2E3C] text-[#BE2E3C] text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer hover:bg-[#FDECEF]"
                  >
                    <LogOut className="h-4 w-4" />
                    <span>لاگ آؤٹ</span>
                  </button>
                </div>

                <div className="flex flex-wrap gap-2">
                  {(
                    [
                      ['orders', `آرڈرز (${orders.length})`],
                      ['inquiries', `ریٹ کی درخواستیں (${inquiries.length})`],
                      ['services', `خدمات کا انتظام (${services.length})`],
                    ] as const
                  ).map(([key, label]) => (
                    <button
                      key={key}
                      type="button"
                      onClick={() => setAdminSection(key)}
                      className={`px-4 py-2 rounded-xl text-xs sm:text-sm font-semibold border cursor-pointer ${
                        adminSection === key
                          ? 'bg-[#0759A6] text-white border-[#0759A6]'
                          : 'bg-white text-[#14273D] border-[#D6E3F0]'
                      }`}
                    >
                      {label}
                    </button>
                  ))}
                </div>

                {adminSection === 'orders' && (
                  <div className="space-y-3">
                    {orders.length === 0 ? (
                      <div className="bg-white border border-[#D6E3F0] rounded-2xl p-6 text-sm text-[#5D7085]">
                        ابھی تک کوئی آرڈر موصول نہیں ہوا۔
                      </div>
                    ) : (
                      orders.map((order) => (
                        <div
                          key={order.id}
                          className="bg-white border border-[#D6E3F0] rounded-2xl p-4 sm:p-5 space-y-3"
                        >
                          <div className="flex flex-wrap items-center justify-between gap-2">
                            <p className="font-bold text-[#073B70]">
                              <span dir="ltr">{order.id}</span> · {order.customerName} (
                              <span dir="ltr">{order.customerPhone}</span>)
                            </p>
                            <span className="px-2.5 py-1 rounded-lg bg-[#EAF4FF] text-[#073B70] text-xs font-semibold">
                              {order.status}
                            </span>
                          </div>
                          <p className="text-sm">
                            {order.serviceName} × {order.quantity} ·{' '}
                            <span className="text-[#5D7085] text-xs">
                              فائل: {order.fileName} · {order.createdAt}
                            </span>
                          </p>
                          {order.rateBoxNote && (
                            <p className="text-xs text-[#073B70]">
                              کسٹمر کا ریٹ نوٹ: {order.rateBoxNote}
                            </p>
                          )}
                          {order.notes && (
                            <p className="text-xs text-[#5D7085]">ہدایات: {order.notes}</p>
                          )}

                          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2 border-t border-[#D6E3F0]">
                            <select
                              value={order.status}
                              onChange={(e) => {
                                const val = e.target.value as OrderStatus;
                                setOrders((prev) =>
                                  prev.map((x) => (x.id === order.id ? {...x, status: val} : x)),
                                );
                                showToast('آرڈر اسٹیٹس اپ ڈیٹ ہو گیا');
                              }}
                              className="px-3 py-2 rounded-xl border border-[#D6E3F0] bg-[#F0F5FB] text-sm"
                            >
                              {ORDER_STATUSES.map((st) => (
                                <option key={st} value={st}>
                                  {st}
                                </option>
                              ))}
                            </select>

                            <div className="flex gap-2">
                              <input
                                type="text"
                                value={
                                  orderRateDrafts[order.id] ?? order.confirmedRate ?? ''
                                }
                                onChange={(e) =>
                                  setOrderRateDrafts((prev) => ({
                                    ...prev,
                                    [order.id]: e.target.value,
                                  }))
                                }
                                placeholder="حتمی ریٹ درج کریں (روپے)"
                                className="flex-1 px-3 py-2 rounded-xl border border-[#D6E3F0] text-sm"
                              />
                              <button
                                type="button"
                                onClick={() => {
                                  const rate = (
                                    orderRateDrafts[order.id] ?? order.confirmedRate ?? ''
                                  ).trim();
                                  setOrders((prev) =>
                                    prev.map((x) =>
                                      x.id === order.id ? {...x, confirmedRate: rate} : x,
                                    ),
                                  );
                                  showToast('حتمی ریٹ محفوظ ہو گیا');
                                }}
                                className="px-4 py-2 rounded-xl bg-[#0759A6] text-white text-xs font-semibold cursor-pointer"
                              >
                                محفوظ
                              </button>
                            </div>
                          </div>
                        </div>
                      ))
                    )}
                  </div>
                )}

                {adminSection === 'inquiries' && (
                  <div className="space-y-3">
                    {inquiries.length === 0 ? (
                      <div className="bg-white border border-[#D6E3F0] rounded-2xl p-6 text-sm text-[#5D7085]">
                        ابھی تک کوئی ریٹ کی درخواست محفوظ نہیں ہوئی۔
                      </div>
                    ) : (
                      inquiries.map((inq) => {
                        const quote = inquiryQuoteDrafts[inq.id] ?? inq.quotedRate ?? '';
                        const replyUrl = buildWhatsAppUrl(
                          [
                            `السلام علیکم! ${SHOP_INFO.nameUrdu}`,
                            `آپ کی ریٹ درخواست (${inq.id}) کی تفصیل:`,
                            `سروس: ${inq.serviceName} (تعداد: ${inq.quantity})`,
                            quote ? `متوقع / طے شدہ ریٹ: ${quote}` : '',
                          ]
                            .filter(Boolean)
                            .join('\n'),
                        );
                        return (
                          <div
                            key={inq.id}
                            className="bg-white border border-[#D6E3F0] rounded-2xl p-4 sm:p-5 space-y-2.5"
                          >
                            <p className="font-bold text-[#073B70]">
                              <span dir="ltr">{inq.id}</span> · {inq.serviceName} (تعداد:{' '}
                              {inq.quantity})
                            </p>
                            {(inq.customerName || inq.customerPhone) && (
                              <p className="text-xs text-[#14273D]">
                                کسٹمر: {inq.customerName || 'نام درج نہیں'} ·{' '}
                                <span dir="ltr">{inq.customerPhone}</span>
                              </p>
                            )}
                            {inq.details && (
                              <p className="text-xs text-[#5D7085]">تفصیل: {inq.details}</p>
                            )}
                            <div className="flex flex-wrap gap-2 pt-1">
                              <input
                                type="text"
                                value={quote}
                                onChange={(e) =>
                                  setInquiryQuoteDrafts((prev) => ({
                                    ...prev,
                                    [inq.id]: e.target.value,
                                  }))
                                }
                                placeholder="ریٹ جواب لکھیں (اختیاری)"
                                className="flex-1 min-w-[180px] px-3 py-2 rounded-xl border border-[#D6E3F0] text-sm"
                              />
                              <a
                                href={replyUrl}
                                target="_blank"
                                rel="noopener noreferrer"
                                onClick={() => {
                                  setInquiries((prev) =>
                                    prev.map((x) =>
                                      x.id === inq.id ? {...x, quotedRate: quote} : x,
                                    ),
                                  );
                                }}
                                className="px-4 py-2 rounded-xl bg-[#15803D] text-white text-xs font-semibold inline-flex items-center gap-1.5"
                              >
                                <MessageCircle className="h-4 w-4" />
                                <span>واٹس ایپ پر ریٹ بھیجیں</span>
                              </a>
                            </div>
                          </div>
                        );
                      })
                    )}
                  </div>
                )}

                {adminSection === 'services' && (
                  <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-start">
                    <form
                      onSubmit={handleAddService}
                      className="lg:col-span-5 bg-white border border-[#D6E3F0] rounded-2xl p-5 space-y-3"
                    >
                      <h2 className="text-base font-bold text-[#073B70]">
                        نئی سروس شامل کریں (بغیر ریٹ)
                      </h2>
                      <input
                        type="text"
                        value={newServiceTitle}
                        onChange={(e) => setNewServiceTitle(e.target.value)}
                        placeholder="سروس کا نام (اردو میں)"
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                      />
                      <input
                        type="text"
                        value={newServiceSub}
                        onChange={(e) => setNewServiceSub(e.target.value)}
                        placeholder="مختصر تفصیل (اختیاری)"
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] text-sm"
                      />
                      <select
                        value={newServiceCat}
                        onChange={(e) =>
                          setNewServiceCat(e.target.value as Exclude<ServiceCategory, 'all'>)
                        }
                        className="w-full px-3.5 py-2.5 rounded-xl border border-[#D6E3F0] bg-[#F0F5FB] text-sm"
                      >
                        <option value="printing">{CATEGORY_LABELS.printing}</option>
                        <option value="photo">{CATEGORY_LABELS.photo}</option>
                        <option value="documents">{CATEGORY_LABELS.documents}</option>
                        <option value="online">{CATEGORY_LABELS.online}</option>
                      </select>
                      <button
                        type="submit"
                        className="w-full py-2.5 rounded-xl bg-[#0759A6] text-white font-semibold text-sm inline-flex items-center justify-center gap-1.5 cursor-pointer"
                      >
                        <Plus className="h-4 w-4" />
                        <span>سروس شامل کریں</span>
                      </button>
                    </form>

                    <div className="lg:col-span-7 space-y-2">
                      {services.map((srv) => (
                        <div
                          key={srv.id}
                          className="bg-white border border-[#D6E3F0] rounded-xl px-4 py-3 flex items-center justify-between gap-3"
                        >
                          <div>
                            <p className="font-semibold text-sm text-[#14273D]">{srv.titleUrdu}</p>
                            <p className="text-xs text-[#5D7085]">
                              {CATEGORY_LABELS[srv.category]}
                            </p>
                          </div>
                          <button
                            type="button"
                            onClick={() => {
                              setServices((prev) => prev.filter((x) => x.id !== srv.id));
                              showToast('سروس حذف کر دی گئی');
                            }}
                            className="p-2 rounded-lg text-[#BE2E3C] hover:bg-[#FDECEF] cursor-pointer"
                            aria-label="حذف کریں"
                          >
                            <Trash2 className="h-4 w-4" />
                          </button>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </>
            )}
          </section>
        )}
      </main>

      {/* Quiet Footer */}
      <footer className="max-w-6xl w-full mx-auto px-4 sm:px-6 py-6 border-t border-[#D6E3F0] text-center text-xs sm:text-sm text-[#5D7085] space-y-1">
        <p className="font-semibold text-[#073B70]">{SHOP_INFO.nameUrdu}</p>
        <p>
          {SHOP_INFO.locationUrdu} ·{' '}
          <span dir="ltr">
            {SHOP_INFO.phonePrimary} | {SHOP_INFO.phoneSecondary}
          </span>
        </p>
      </footer>

      {/* Mobile Bottom Navigation Bar */}
      <nav className="md:hidden fixed bottom-0 left-0 right-0 z-30 bg-white/95 backdrop-blur-md border-t border-[#D6E3F0] grid grid-cols-4 h-16">
        {(
          [
            ['home', 'ہوم', Home],
            ['order', 'آرڈر کریں', ClipboardList],
            ['track', 'ٹریک کریں', Search],
            ['account', 'اکاؤنٹ', User],
          ] as const
        ).map(([tab, label, IconComp]) => {
          const active = activeTab === tab;
          return (
            <button
              key={tab}
              type="button"
              onClick={() => setActiveTab(tab)}
              className={`flex flex-col items-center justify-center gap-0.5 text-[11px] font-semibold cursor-pointer ${
                active ? 'text-[#0759A6]' : 'text-[#5D7085]'
              }`}
            >
              <IconComp className="h-5 w-5" />
              <span>{label}</span>
            </button>
          );
        })}
      </nav>
    </div>
  );
}
