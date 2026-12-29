export type AdPlatformId = "meta" | "zalo" | "tiktok" | "google";
export type CampaignObjectiveId = "messages" | "traffic" | "sales";
export type CampaignStatus =
  | "Bản nháp"
  | "Chờ phê duyệt"
  | "Mô phỏng"
  | "Đã gửi nền tảng"
  | "Đang chạy thực tế"
  | "Đã từ chối";

export interface UserInfo {
  id: string;
  email: string;
  fullName: string;
  shopName: string;
  role: "OWNER" | "ADMIN";
}

export interface MediaAsset {
  name: string;
  type: "image" | "video";
  previewUrl: string;
}

export interface CampaignDraft {
  id: string;
  ownerId?: string;
  platform: AdPlatformId;
  campaignName: string;
  productName: string;
  productDescription: string;
  media?: MediaAsset | null;
  objective: CampaignObjectiveId;
  location: string;
  ageMin: number;
  ageMax: number;
  gender: "all" | "female" | "male";
  audienceInterests: string[];
  budgetType: "daily" | "total";
  budgetAmount: number;
  durationDays: number;
  startDate: string;
  adHeadline: string;
  adPrimaryText: string;
  callToAction: string;
  status: CampaignStatus;
  simulated?: boolean;
  isSimulated?: boolean;
  requiresApproval?: boolean;
  approvalNote?: string;
  externalCampaignId?: string;
  externalAdSetId?: string;
  externalAdId?: string;
  platformPayloadPreview?: Record<string, unknown>;
  lastError?: string;
  insightsReach?: number;
  insightsImpressions?: number;
  insightsSpendVnd?: number;
  insightsResults?: number;
  insightsUpdatedAt?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface TelegramLogEntry {
  id: string;
  campaignId: string;
  campaignName: string;
  eventType: string;
  success: boolean;
  simulatedFallback: boolean;
  messageText: string;
  telegramMessageId?: number;
  errorMessage?: string;
  createdAt: string;
}

export interface PlatformSummary {
  id: AdPlatformId;
  displayName: string;
  shortDesc: string;
  authMethod: string;
  implemented: boolean;
  hasLiveCredentials: boolean;
}

export interface HealthInfo {
  ok: boolean;
  backend: string;
  telegramConfigured: boolean;
  geminiConfigured: boolean;
  approvalThresholdVnd: number;
  platforms: PlatformSummary[];
}

export interface SuggestionResult {
  source: string;
  campaignName: string;
  audienceInterests: string[];
  recommendedAgeMin: number;
  recommendedAgeMax: number;
  recommendedGender: "all" | "female" | "male";
  recommendedDailyBudget: number;
  adHeadline: string;
  adPrimaryText: string;
  callToAction: string;
  explanationForOwner: string;
}
