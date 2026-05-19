export type Role = 'USER' | 'MERCHANT' | 'ADMIN'
export type ServiceType = 'SHORT_RENT' | 'LONG_RENT' | 'AIRPORT_TRANSFER' | 'CORPORATE_RENT'

export interface User {
  id: number
  username: string
  nickname: string
  phone?: string
  email?: string
  role: Role
  status: string
}

export interface AuthResponse {
  token: string
  user: User
}

export interface ServiceProduct {
  id: number
  type: ServiceType
  name: string
  subtitle?: string
  description?: string
  icon?: string
  status: string
  sortOrder: number
}

export interface StoreService {
  id: number
  storeId: number
  serviceType: ServiceType
  businessHours?: string
  selfService?: boolean
  description?: string
}

export interface Store {
  id: number
  merchantId: number
  name: string
  city: string
  address: string
  phone?: string
  services?: StoreService[]
}

export interface Car {
  id: number
  merchantId: number
  storeId: number
  city: string
  brand: string
  model: string
  plateNo: string
  carType: string
  energyType: string
  seats: number
  dailyPrice: number
  deposit: number
  tags?: string
  imageUrl?: string
  description?: string
  status: string
  auditStatus: string
  availableStock?: number
  rating?: number
}

export interface Order {
  id: number
  orderNo: string
  userId: number
  merchantId: number
  carId: number
  startTime: string
  endTime: string
  days: number
  totalAmount: number
  deposit: number
  serviceType?: ServiceType
  couponId?: number
  discountAmount?: number
  pickupStoreId?: number
  returnStoreId?: number
  protectionPlan?: string
  status: string
  pickupCity?: string
  pickupAddress?: string
  returnAddress?: string
  createdAt: string
  carName?: string
  carImageUrl?: string
}

export interface Coupon {
  id: number
  title: string
  description?: string
  type: string
  discountAmount: number
  thresholdAmount: number
  totalQuantity: number
  claimedQuantity: number
  startAt?: string
  endAt?: string
  status: string
}

export interface UserCoupon {
  id: number
  userId: number
  couponId: number
  status: string
  claimedAt: string
  usedAt?: string
}

export interface ContentArticle {
  id: number
  title: string
  category: string
  summary?: string
  coverUrl?: string
  status: string
  publishedAt?: string
}

export interface Faq {
  id: number
  question: string
  answer: string
  category?: string
  sortOrder: number
  status: string
}

export interface ServiceRequest {
  id: number
  userId?: number
  merchantId?: number
  serviceType: ServiceType
  name: string
  phone: string
  city?: string
  startTime?: string
  endTime?: string
  passengers?: number
  budget?: number
  companyName?: string
  routeFrom?: string
  routeTo?: string
  requirements?: string
  status: string
  remark?: string
  createdAt: string
}

export interface HomeSummary {
  serviceProducts: ServiceProduct[]
  popularCars: Car[]
  stores: Store[]
  coupons: Coupon[]
  articles: ContentArticle[]
  faqs: Faq[]
}

export interface AiRecommendation {
  car: Car
  score: number
  reason: string
}

export interface AiRecommendResponse {
  mode: string
  summary: string
  recommendations: AiRecommendation[]
}

export interface AdminStatistics {
  userCount: number
  merchantCount: number
  carCount: number
  orderCount: number
  paidAmount: number
}

export interface Merchant {
  id: number
  userId: number
  companyName: string
  contactName: string
  phone?: string
  licenseNo?: string
  status: string
}

