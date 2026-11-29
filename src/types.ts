export type AppTab = 'home' | 'order' | 'track' | 'account' | 'admin';

export type ServiceCategory = 'all' | 'printing' | 'photo' | 'documents' | 'online';

export type OrderStatus = 'موصول ہو گیا' | 'تیاری جاری ہے' | 'تیار ہے' | 'مکمل ہو گیا' | 'منسوخ';

export interface ShopService {
  id: string;
  titleUrdu: string;
  subtitleUrdu: string;
  category: Exclude<ServiceCategory, 'all'>;
}

export interface StudioOrder {
  id: string;
  customerName: string;
  customerPhone: string;
  serviceName: string;
  quantity: number;
  rateBoxNote: string;
  confirmedRate: string;
  fileName: string;
  notes: string;
  status: OrderStatus;
  createdAt: string;
}

export interface RateInquiry {
  id: string;
  customerName: string;
  customerPhone: string;
  serviceName: string;
  quantity: number;
  details: string;
  quotedRate: string;
  createdAt: string;
}

export interface CustomerProfile {
  fullName: string;
  phone: string;
  isLoggedIn: boolean;
}
