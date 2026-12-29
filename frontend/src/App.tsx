import { useEffect, useMemo, useState } from "react";
import {
  AlertTriangle,
  ArrowLeft,
  ArrowRight,
  Bell,
  CheckCircle2,
  Eye,
  FileCheck2,
  Home,
  ImagePlus,
  LayoutDashboard,
  LogOut,
  Megaphone,
  Menu,
  PlusCircle,
  Save,
  Send,
  Sparkles,
  Users,
  Wallet,
  X,
} from "lucide-react";
import { AdPreviewCard } from "./components/AdPreviewCard";
import { AuthScreen } from "./components/AuthScreen";
import { CampaignManager } from "./components/CampaignManager";
import { DashboardOverview } from "./components/DashboardOverview";
import type {
  AdPlatformId,
  CampaignDraft,
  CampaignObjectiveId,
  HealthInfo,
  SuggestionResult,
  TelegramLogEntry,
  UserInfo,
} from "./types";
import { apiFetch, apiUrl, getAuthToken, setAuthToken } from "./utils/api";
import {
  estimateBudget,
  formatVnd,
  OBJECTIVE_INFO,
  validateDraftClient,
} from "./utils/budget";

const STEPS = [
  { id: 1, label: "B1. Sản phẩm" },
  { id: 2, label: "B2. Kết quả" },
  { id: 3, label: "B3. Khách hàng" },
  { id: 4, label: "B4. Ngân sách" },
  { id: 5, label: "B5. Nội dung" },
  { id: 6, label: "B6. Xem trước" },
  { id: 7, label: "B7. Xác nhận" },
];

type NavTab = "overview" | "wizard" | "manager" | "telegram";

function createEmptyDraft(): CampaignDraft {
  const today = new Date().toISOString().slice(0, 10);
  return {
    id: "",
    platform: "meta",
    campaignName: "",
    productName: "",
    productDescription: "",
    media: null,
    objective: "messages",
    location: "TP.HCM",
    ageMin: 24,
    ageMax: 48,
    gender: "all",
    audienceInterests: ["Mua sắm & Dịch vụ địa phương"],
    budgetType: "daily",
    budgetAmount: 200_000,
    durationDays: 7,
    startDate: today,
    adHeadline: "",
    adPrimaryText: "",
    callToAction: "Nhắn tin tư vấn ngay",
    status: "Bản nháp",
  };
}

export default function App() {
  const [user, setUser] = useState<UserInfo | null>(null);
  const [checkingAuth, setCheckingAuth] = useState(true);
  const [activeTab, setActiveTab] = useState<NavTab>("overview");
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const [step, setStep] = useState<number>(1);
  const [draft, setDraft] = useState<CampaignDraft>(createEmptyDraft);
  const [confirmedSafe, setConfirmedSafe] = useState(false);

  const [health, setHealth] = useState<HealthInfo | null>(null);
  const [campaigns, setCampaigns] = useState<CampaignDraft[]>([]);
  const [telegramLogs, setTelegramLogs] = useState<TelegramLogEntry[]>([]);

  const [loadingSuggestion, setLoadingSuggestion] = useState(false);
  const [suggestionNote, setSuggestionNote] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [banner, setBanner] = useState<{
    type: "success" | "error" | "info";
    text: string;
  } | null>(null);

  const [interestInput, setInterestInput] = useState("");

  const approvalThreshold = health?.approvalThresholdVnd ?? 2_000_000;
  const budgetEst = useMemo(
    () => estimateBudget(draft, approvalThreshold),
    [draft, approvalThreshold]
  );
  const validationErrors = useMemo(
    () => validateDraftClient(draft, approvalThreshold),
    [draft, approvalThreshold]
  );

  const loadAll = async () => {
    try {
      const [hRes, cRes] = await Promise.all([
        fetch(apiUrl("/api/health")),
        apiFetch("/api/campaigns"),
      ]);
      if (hRes.ok) {
        const hData = await hRes.json();
        setHealth(hData);
      }
      if (cRes.ok) {
        const cData = await cRes.json();
        setCampaigns(cData.campaigns || []);
        setTelegramLogs(cData.telegramLogs || []);
      }
    } catch {
      setBanner({
        type: "error",
        text: "Không kết nối được tới Spring Boot Backend (port 8080). Hãy kiểm tra server đã chạy chưa.",
      });
    }
  };

  useEffect(() => {
    const bootstrap = async () => {
      const token = getAuthToken();
      if (!token) {
        setCheckingAuth(false);
        return;
      }
      try {
        const res = await apiFetch("/api/auth/me");
        if (res.ok) {
          const data = await res.json();
          setUser(data.user);
        } else {
          setAuthToken(null);
        }
      } catch {
        setAuthToken(null);
      } finally {
        setCheckingAuth(false);
      }
    };
    bootstrap();
  }, []);

  useEffect(() => {
    if (user) {
      loadAll();
    }
  }, [user]);

  const applyBeautyDemoScenario = () => {
    const today = new Date().toISOString().slice(0, 10);
    setDraft({
      id: "",
      platform: "meta",
      campaignName: "Chăm sóc sắc đẹp TP.HCM - Thu hút khách tư vấn",
      productName: "Dịch vụ chăm sóc sắc đẹp & trẻ hóa da chuyên sâu",
      productDescription:
        "Liệu trình chăm sóc da mặt thư giãn, làm sạch sâu và phục hồi da tự nhiên tại TP.HCM. Tư vấn 1-1 trước khi làm, chi phí rõ ràng.",
      media: null,
      objective: "messages",
      location: "TP.HCM",
      ageMin: 24,
      ageMax: 48,
      gender: "female",
      audienceInterests: [
        "Chăm sóc da & làm đẹp",
        "Spa & Thư giãn",
        "Mỹ phẩm chính hãng",
      ],
      budgetType: "daily",
      budgetAmount: 200_000,
      durationDays: 7,
      startDate: today,
      adHeadline: "Ưu đãi Chăm sóc sắc đẹp tại TP.HCM – Đặt lịch tư vấn 1-1",
      adPrimaryText:
        "Bạn đang tìm dịch vụ chăm sóc sắc đẹp uy tín, nhẹ nhàng và rõ ràng chi phí ngay tại TP.HCM?\n\nLiệu trình chăm sóc da mặt thư giãn, làm sạch sâu và phục hồi da tự nhiên. Tư vấn 1-1 trước khi làm.\n\nNhấn \"Nhắn tin tư vấn ngay\" để được chuyên viên kiểm tra và giữ suất ưu đãi hôm nay!",
      callToAction: "Nhắn tin tư vấn ngay",
      status: "Bản nháp",
    });
    setStep(1);
    setActiveTab("wizard");
    setConfirmedSafe(false);
    setBanner({
      type: "info",
      text: "Đã điền sẵn tình huống mẫu (Chủ cửa hàng làm đẹp tại TP.HCM - 200.000đ/ngày × 7 ngày). Bạn có thể xem trước mẫu quảng cáo ngay bên phải!",
    });
  };

  const handleRequestSuggestion = async () => {
    setLoadingSuggestion(true);
    setBanner(null);
    try {
      const res = await apiFetch("/api/suggestions", {
        method: "POST",
        body: JSON.stringify({
          productName: draft.productName,
          productDescription: draft.productDescription,
          location: draft.location,
          objective: draft.objective,
        }),
      });
      const data = await res.json();
      if (res.ok && data.suggestion) {
        const s: SuggestionResult = data.suggestion;
        setDraft((prev) => ({
          ...prev,
          campaignName: prev.campaignName || s.campaignName,
          audienceInterests: s.audienceInterests,
          ageMin: s.recommendedAgeMin,
          ageMax: s.recommendedAgeMax,
          gender: s.recommendedGender,
          budgetAmount:
            prev.budgetAmount > 0 ? prev.budgetAmount : s.recommendedDailyBudget,
          adHeadline: s.adHeadline,
          adPrimaryText: s.adPrimaryText,
          callToAction: s.callToAction,
        }));
        setSuggestionNote(s.explanationForOwner);
        setBanner({
          type: "success",
          text: `Đã tạo gợi ý (${s.source === "gemini-ai" ? "Gemini AI" : "Hệ thống thông minh"}) phù hợp với dịch vụ của bạn.`,
        });
      }
    } catch {
      setBanner({
        type: "error",
        text: "Không thể lấy gợi ý tự động lúc này.",
      });
    } finally {
      setLoadingSuggestion(false);
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const isVideo = file.type.startsWith("video/");
      setDraft((prev) => ({
        ...prev,
        media: {
          name: file.name,
          type: isVideo ? "video" : "image",
          previewUrl: String(reader.result || ""),
        },
      }));
    };
    reader.readAsDataURL(file);
  };

  const handleSaveOrSubmit = async (mode: "draft" | "submit") => {
    if (mode === "submit") {
      if (validationErrors.length > 0) {
        setBanner({ type: "error", text: validationErrors[0] });
        return;
      }
      if (!confirmedSafe) {
        setBanner({
          type: "error",
          text: "Vui lòng tích vào ô xác nhận kiểm tra thông tin ở Bước 7 trước khi gửi.",
        });
        return;
      }
    }

    setSubmitting(true);
    setBanner(null);
    try {
      const res = await apiFetch("/api/campaigns", {
        method: "POST",
        body: JSON.stringify({ mode, campaign: draft }),
      });
      const data = await res.json();
      if (!res.ok || !data.ok) {
        setBanner({
          type: "error",
          text: data.error || "Có lỗi xảy ra khi lưu chiến dịch.",
        });
        await loadAll();
        return;
      }

      await loadAll();
      if (mode === "draft") {
        setBanner({
          type: "success",
          text: "Đã lưu bản nháp thành công! Bạn có thể xem lại trong mục Quản lý chiến dịch.",
        });
      } else {
        const tgOk = data.telegramLog?.success;
        setBanner({
          type: "success",
          text: tgOk
            ? `${data.message} Đã gửi thông báo THẬT tới Telegram!`
            : `${data.message} (Lưu ý Telegram: ${data.telegramLog?.errorMessage || "chưa gửi được"})`,
        });
        setDraft(createEmptyDraft());
        setConfirmedSafe(false);
        setStep(1);
        setActiveTab("manager");
      }
    } catch {
      setBanner({
        type: "error",
        text: "Lỗi kết nối tới Spring Boot Backend.",
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleApprove = async (id: string) => {
    const res = await apiFetch(`/api/campaigns/${id}`, {
      method: "PATCH",
      body: JSON.stringify({ action: "approve", note: "Quản lý đã duyệt" }),
    });
    const data = await res.json();
    await loadAll();
    setBanner({
      type: res.ok ? "success" : "error",
      text: data.message || data.error || "Đã xử lý phê duyệt.",
    });
  };

  const handleReject = async (id: string) => {
    const res = await apiFetch(`/api/campaigns/${id}`, {
      method: "PATCH",
      body: JSON.stringify({ action: "reject", note: "Ngân sách chưa phù hợp" }),
    });
    const data = await res.json();
    await loadAll();
    setBanner({
      type: res.ok ? "info" : "error",
      text: data.message || data.error || "Đã từ chối chiến dịch.",
    });
  };

  const handleToggleStatus = async (id: string, activate: boolean) => {
    const res = await apiFetch(`/api/campaigns/${id}/toggle-status`, {
      method: "POST",
      body: JSON.stringify({ activate }),
    });
    const data = await res.json();
    await loadAll();
    setBanner({
      type: res.ok ? "success" : "error",
      text: data.message || data.error || "Đã cập nhật trạng thái chiến dịch.",
    });
  };

  const handleSyncInsights = async (id: string) => {
    const res = await apiFetch(`/api/campaigns/${id}/insights`);
    const data = await res.json();
    await loadAll();
    setBanner({
      type: res.ok ? "success" : "error",
      text: data.message || data.error || "Đã đồng bộ số liệu.",
    });
  };

  const handleDelete = async (id: string) => {
    await apiFetch(`/api/campaigns/${id}`, { method: "DELETE" });
    await loadAll();
  };

  const handleTestTelegram = async () => {
    const res = await apiFetch("/api/telegram/test", { method: "POST" });
    const data = await res.json();
    await loadAll();
    setBanner({
      type: res.ok ? "success" : "error",
      text: res.ok
        ? data.message
        : data.error || "Không gửi được tin nhắn kiểm tra Telegram.",
    });
  };

  const handleLogout = () => {
    setAuthToken(null);
    setUser(null);
    setCampaigns([]);
    setTelegramLogs([]);
  };

  const addInterest = () => {
    const val = interestInput.trim();
    if (!val) return;
    if (!draft.audienceInterests.includes(val)) {
      setDraft((p) => ({ ...p, audienceInterests: [...p.audienceInterests, val] }));
    }
    setInterestInput("");
  };

  if (checkingAuth) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-slate-50 text-sm text-slate-500">
        Đang khởi động hệ thống...
      </div>
    );
  }

  if (!user) {
    return <AuthScreen onAuthenticated={(u) => setUser(u)} />;
  }

  const navItems: { id: NavTab; label: string; icon: typeof Home; badge?: number }[] = [
    { id: "overview", label: "Tổng quan", icon: Home },
    { id: "wizard", label: "Tạo quảng cáo mới", icon: PlusCircle },
    {
      id: "manager",
      label: "Quản lý chiến dịch",
      icon: LayoutDashboard,
      badge: campaigns.length,
    },
    { id: "telegram", label: "Thông báo Telegram", icon: Bell },
  ];

  const metaLive = health?.platforms.find((p) => p.id === "meta")?.hasLiveCredentials;

  return (
    <div className="flex min-h-screen bg-slate-50 text-slate-900">
      {/* Sidebar Desktop */}
      <aside className="hidden w-64 shrink-0 flex-col justify-between bg-slate-950 p-5 text-slate-200 lg:flex">
        <div className="space-y-8">
          <div className="flex items-center gap-3 px-1">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-600 text-white shadow-lg shadow-blue-600/30">
              <Megaphone className="h-5 w-5" />
            </div>
            <div>
              <div className="text-base font-bold text-white">BAHA Ads</div>
              <div className="text-[11px] text-slate-400">Quảng cáo Trả phí</div>
            </div>
          </div>

          <nav className="space-y-1.5">
            {navItems.map((item) => {
              const Icon = item.icon;
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setActiveTab(item.id)}
                  className={`flex w-full items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-medium transition ${
                    active
                      ? "bg-blue-600 text-white shadow-sm"
                      : "text-slate-300 hover:bg-slate-900 hover:text-white"
                  }`}
                >
                  <span className="flex items-center gap-3">
                    <Icon className="h-4 w-4" />
                    {item.label}
                  </span>
                  {item.badge !== undefined && item.badge > 0 && (
                    <span
                      className={`rounded-full px-2 py-0.5 text-[11px] font-bold ${
                        active
                          ? "bg-white/20 text-white"
                          : "bg-slate-800 text-slate-300"
                      }`}
                    >
                      {item.badge}
                    </span>
                  )}
                </button>
              );
            })}
          </nav>

          {/* Trạng thái tích hợp */}
          <div className="space-y-2 rounded-2xl border border-slate-800 bg-slate-900/70 p-3.5 text-xs">
            <div className="font-semibold text-slate-400">Trạng thái kết nối</div>
            <div className="flex items-center justify-between">
              <span className="text-slate-300">Meta Ads</span>
              <span
                className={`rounded-full px-2 py-0.5 text-[10px] font-semibold ${
                  metaLive
                    ? "bg-emerald-500/20 text-emerald-300"
                    : "bg-indigo-500/20 text-indigo-300"
                }`}
              >
                {metaLive ? "API Thật" : "Mô phỏng"}
              </span>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-slate-300">Telegram Bot</span>
              <span
                className={`rounded-full px-2 py-0.5 text-[10px] font-semibold ${
                  health?.telegramConfigured
                    ? "bg-emerald-500/20 text-emerald-300"
                    : "bg-amber-500/20 text-amber-300"
                }`}
              >
                {health?.telegramConfigured ? "Sẵn sàng" : "Chưa cài"}
              </span>
            </div>
          </div>
        </div>

        {/* User Footer */}
        <div className="border-t border-slate-800 pt-4">
          <div className="mb-3 px-1">
            <div className="truncate text-sm font-semibold text-white">
              {user.fullName}
            </div>
            <div className="truncate text-xs text-slate-400">
              {user.shopName || user.email}
            </div>
          </div>
          <button
            type="button"
            onClick={handleLogout}
            className="flex w-full items-center justify-center gap-2 rounded-xl border border-slate-800 bg-slate-900 py-2 text-xs font-semibold text-slate-300 transition hover:bg-slate-800 hover:text-white"
          >
            <LogOut className="h-3.5 w-3.5" />
            Đăng xuất
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex min-w-0 flex-1 flex-col">
        {/* Mobile Header */}
        <header className="sticky top-0 z-20 flex items-center justify-between border-b border-slate-200 bg-white px-4 py-3 lg:hidden">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-blue-600 text-white">
              <Megaphone className="h-4 w-4" />
            </div>
            <span className="font-bold text-slate-900">BAHA Ads</span>
          </div>
          <button
            type="button"
            onClick={() => setMobileMenuOpen((v) => !v)}
            className="rounded-lg border border-slate-200 p-2 text-slate-700"
          >
            {mobileMenuOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
          </button>
        </header>

        {mobileMenuOpen && (
          <div className="border-b border-slate-200 bg-slate-950 p-4 text-white lg:hidden">
            <div className="space-y-1">
              {navItems.map((item) => {
                const Icon = item.icon;
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => {
                      setActiveTab(item.id);
                      setMobileMenuOpen(false);
                    }}
                    className={`flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium ${
                      activeTab === item.id ? "bg-blue-600 text-white" : "text-slate-300"
                    }`}
                  >
                    <Icon className="h-4 w-4" />
                    {item.label}
                  </button>
                );
              })}
              <button
                type="button"
                onClick={handleLogout}
                className="mt-2 flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium text-rose-300"
              >
                <LogOut className="h-4 w-4" />
                Đăng xuất ({user.fullName})
              </button>
            </div>
          </div>
        )}

        <main className="mx-auto w-full max-w-7xl flex-1 px-4 py-6 sm:px-6 lg:px-8">
          {banner && (
            <div
              className={`mb-6 flex items-start justify-between gap-3 rounded-2xl border p-4 text-sm shadow-xs ${
                banner.type === "success"
                  ? "border-emerald-200 bg-emerald-50 text-emerald-900"
                  : banner.type === "error"
                    ? "border-rose-200 bg-rose-50 text-rose-900"
                    : "border-sky-200 bg-sky-50 text-sky-900"
              }`}
            >
              <div className="flex items-start gap-2.5">
                {banner.type === "error" ? (
                  <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0" />
                ) : (
                  <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0" />
                )}
                <span>{banner.text}</span>
              </div>
              <button
                type="button"
                onClick={() => setBanner(null)}
                className="text-xs font-semibold opacity-70 hover:opacity-100"
              >
                Đóng
              </button>
            </div>
          )}

          {activeTab === "overview" && (
            <DashboardOverview
              user={user}
              campaigns={campaigns}
              telegramLogs={telegramLogs}
              telegramConfigured={Boolean(health?.telegramConfigured)}
              onStartNew={() => {
                setDraft(createEmptyDraft());
                setStep(1);
                setActiveTab("wizard");
              }}
              onStartBeautyDemo={applyBeautyDemoScenario}
              onGoToManager={() => setActiveTab("manager")}
            />
          )}

          {(activeTab === "manager" || activeTab === "telegram") && (
            <CampaignManager
              campaigns={campaigns}
              telegramLogs={telegramLogs}
              telegramConfigured={Boolean(health?.telegramConfigured)}
              showOnlyTelegram={activeTab === "telegram"}
              onApprove={handleApprove}
              onReject={handleReject}
              onToggleStatus={handleToggleStatus}
              onSyncInsights={handleSyncInsights}
              onEdit={(cmp) => {
                setDraft(cmp);
                setStep(1);
                setActiveTab("wizard");
              }}
              onDelete={handleDelete}
              onTestTelegram={handleTestTelegram}
            />
          )}

          {activeTab === "wizard" && (
            <div className="space-y-6">
              {/* Thanh tiêu đề + Nút điền mẫu */}
              <div className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-slate-200 bg-white p-4 shadow-xs">
                <div>
                  <h2 className="text-base font-bold text-slate-900">
                    Thiết lập chiến dịch quảng cáo mới
                  </h2>
                  <p className="text-xs text-slate-500">
                    Điền thông tin bên trái — Xem trước mẫu quảng cáo thực tế ngay bên phải
                  </p>
                </div>
                <button
                  type="button"
                  onClick={applyBeautyDemoScenario}
                  className="inline-flex items-center gap-2 rounded-xl border border-blue-200 bg-blue-50 px-3.5 py-2 text-xs font-semibold text-blue-700 transition hover:bg-blue-100"
                >
                  <Sparkles className="h-4 w-4" />
                  Điền nhanh tình huống mẫu: Spa làm đẹp TP.HCM
                </button>
              </div>

              {/* Stepper */}
              <div className="grid grid-cols-2 gap-2 sm:grid-cols-4 xl:grid-cols-7">
                {STEPS.map((s) => {
                  const active = step === s.id;
                  const done = step > s.id;
                  return (
                    <button
                      key={s.id}
                      type="button"
                      onClick={() => setStep(s.id)}
                      className={`rounded-xl border px-3 py-2.5 text-left text-xs font-semibold transition ${
                        active
                          ? "border-blue-600 bg-blue-600 text-white shadow-sm"
                          : done
                            ? "border-emerald-200 bg-emerald-50 text-emerald-800"
                            : "border-slate-200 bg-white text-slate-600 hover:bg-slate-50"
                      }`}
                    >
                      {s.label}
                    </button>
                  );
                })}
              </div>

              {/* Split-screen: Form (trái 7 cột) + Live Preview (phải 5 cột) */}
              <div className="grid items-start gap-6 lg:grid-cols-12">
                {/* Cột trái: Form từng bước */}
                <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs lg:col-span-7">
                  {/* B1 */}
                  {step === 1 && (
                    <div className="space-y-5">
                      <div>
                        <h3 className="text-lg font-bold text-slate-900">
                          Bước 1: Thông tin sản phẩm / dịch vụ
                        </h3>
                        <p className="text-sm text-slate-500">
                          Chọn nền tảng quảng cáo và nhập tên dịch vụ bạn muốn giới thiệu tới khách hàng.
                        </p>
                      </div>

                      <div>
                        <label className="mb-2 block text-sm font-semibold text-slate-800">
                          Chọn nền tảng quảng cáo
                        </label>
                        <div className="grid gap-3 sm:grid-cols-2">
                          {(
                            [
                              {
                                id: "meta",
                                name: "Facebook / Instagram Ads",
                                badge: "Nền tảng chính",
                                desc: "Phù hợp nhất cho cửa hàng dịch vụ, làm đẹp, nhắn tin tư vấn.",
                              },
                              {
                                id: "zalo",
                                name: "Zalo Ads",
                                badge: "Adapter mở rộng",
                                desc: "Quảng cáo trên hệ sinh thái Zalo OA.",
                              },
                              {
                                id: "tiktok",
                                name: "TikTok Ads",
                                badge: "Adapter mở rộng",
                                desc: "Quảng cáo video ngắn trên TikTok.",
                              },
                              {
                                id: "google",
                                name: "Google Ads",
                                badge: "Adapter mở rộng",
                                desc: "Quảng cáo Tìm kiếm & YouTube.",
                              },
                            ] as const
                          ).map((p) => {
                            const selected = draft.platform === p.id;
                            return (
                              <button
                                key={p.id}
                                type="button"
                                onClick={() =>
                                  setDraft((prev) => ({
                                    ...prev,
                                    platform: p.id as AdPlatformId,
                                  }))
                                }
                                className={`rounded-xl border p-3.5 text-left transition ${
                                  selected
                                    ? "border-blue-600 bg-blue-50/70 ring-1 ring-blue-600"
                                    : "border-slate-200 hover:border-slate-300"
                                }`}
                              >
                                <div className="text-sm font-bold text-slate-900">
                                  {p.name}
                                </div>
                                <span className="mt-1 inline-block rounded bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-600">
                                  {p.badge}
                                </span>
                                <p className="mt-1.5 text-xs text-slate-500">{p.desc}</p>
                              </button>
                            );
                          })}
                        </div>
                      </div>

                      <div className="grid gap-4 sm:grid-cols-2">
                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Tên sản phẩm / dịch vụ *
                          </label>
                          <input
                            type="text"
                            value={draft.productName}
                            onChange={(e) =>
                              setDraft((p) => ({ ...p, productName: e.target.value }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          />
                        </div>
                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Tên chiến dịch (để dễ nhớ)
                          </label>
                          <input
                            type="text"
                            value={draft.campaignName}
                            onChange={(e) =>
                              setDraft((p) => ({ ...p, campaignName: e.target.value }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          />
                        </div>
                      </div>

                      <div>
                        <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                          Mô tả ngắn về dịch vụ / ưu đãi
                        </label>
                        <textarea
                          rows={3}
                          value={draft.productDescription}
                          onChange={(e) =>
                            setDraft((p) => ({ ...p, productDescription: e.target.value }))
                          }
                          className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                        />
                      </div>

                      <div>
                        <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                          Hình ảnh hoặc Video quảng cáo
                        </label>
                        <div className="flex flex-wrap items-center gap-4">
                          <label className="inline-flex cursor-pointer items-center gap-2 rounded-xl border border-dashed border-slate-300 bg-slate-50 px-4 py-3 text-sm font-medium text-slate-700 hover:bg-slate-100">
                            <ImagePlus className="h-4 w-4 text-blue-600" />
                            Chọn ảnh hoặc video từ máy
                            <input
                              type="file"
                              accept="image/*,video/*"
                              onChange={handleFileChange}
                              className="hidden"
                            />
                          </label>
                          {draft.media && (
                            <div className="flex items-center gap-2 rounded-lg bg-emerald-50 px-3 py-1.5 text-xs font-medium text-emerald-800">
                              <span>Đã chọn: {draft.media.name}</span>
                              <button
                                type="button"
                                onClick={() => setDraft((p) => ({ ...p, media: null }))}
                                className="text-rose-600 underline"
                              >
                                Gỡ
                              </button>
                            </div>
                          )}
                        </div>
                      </div>
                    </div>
                  )}

                  {/* B2 */}
                  {step === 2 && (
                    <div className="space-y-5">
                      <div>
                        <h3 className="text-lg font-bold text-slate-900">
                          Bước 2: Kết quả bạn mong muốn
                        </h3>
                        <p className="text-sm text-slate-500">
                          Chọn 1 mục tiêu chính để hệ thống tìm đúng người có nhu cầu.
                        </p>
                      </div>

                      <div className="space-y-3">
                        {(Object.keys(OBJECTIVE_INFO) as CampaignObjectiveId[]).map(
                          (objKey) => {
                            const info = OBJECTIVE_INFO[objKey];
                            const selected = draft.objective === objKey;
                            return (
                              <button
                                key={objKey}
                                type="button"
                                onClick={() =>
                                  setDraft((p) => ({
                                    ...p,
                                    objective: objKey,
                                    callToAction: info.defaultCta,
                                  }))
                                }
                                className={`w-full rounded-2xl border p-4 text-left transition ${
                                  selected
                                    ? "border-blue-600 bg-blue-50/70 ring-1 ring-blue-600"
                                    : "border-slate-200 hover:border-slate-300"
                                }`}
                              >
                                <div className="text-base font-bold text-slate-900">
                                  {info.title}
                                </div>
                                <p className="mt-1 text-sm text-slate-600">
                                  {info.simpleDesc}
                                </p>
                              </button>
                            );
                          }
                        )}
                      </div>
                    </div>
                  )}

                  {/* B3 */}
                  {step === 3 && (
                    <div className="space-y-5">
                      <div className="flex flex-wrap items-center justify-between gap-3">
                        <div>
                          <h3 className="text-lg font-bold text-slate-900">
                            Bước 3: Khu vực & Đối tượng khách hàng
                          </h3>
                          <p className="text-sm text-slate-500">
                            Nhập khu vực quảng cáo hoặc bấm nút để hệ thống gợi ý nhóm khách hàng.
                          </p>
                        </div>
                        <button
                          type="button"
                          disabled={loadingSuggestion}
                          onClick={handleRequestSuggestion}
                          className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-4 py-2 text-xs font-semibold text-white hover:bg-indigo-700 disabled:opacity-50"
                        >
                          <Users className="h-4 w-4" />
                          {loadingSuggestion
                            ? "Đang phân tích..."
                            : "Gợi ý khách hàng & nội dung"}
                        </button>
                      </div>

                      {suggestionNote && (
                        <div className="rounded-xl border border-indigo-200 bg-indigo-50 p-3.5 text-sm text-indigo-900">
                          <strong>Gợi ý từ hệ thống:</strong> {suggestionNote}
                        </div>
                      )}

                      <div className="grid gap-4 sm:grid-cols-2">
                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Khu vực muốn quảng cáo *
                          </label>
                          <input
                            type="text"
                            value={draft.location}
                            onChange={(e) =>
                              setDraft((p) => ({ ...p, location: e.target.value }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          />
                        </div>

                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Giới tính khách hàng
                          </label>
                          <select
                            value={draft.gender}
                            onChange={(e) =>
                              setDraft((p) => ({
                                ...p,
                                gender: e.target.value as "all" | "female" | "male",
                              }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          >
                            <option value="all">Tất cả (Nam và Nữ)</option>
                            <option value="female">Ưu tiên Nữ</option>
                            <option value="male">Ưu tiên Nam</option>
                          </select>
                        </div>
                      </div>

                      <div className="grid gap-4 sm:grid-cols-2">
                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Độ tuổi từ
                          </label>
                          <input
                            type="number"
                            min={18}
                            max={65}
                            value={draft.ageMin}
                            onChange={(e) =>
                              setDraft((p) => ({ ...p, ageMin: Number(e.target.value) }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          />
                        </div>
                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Đến tuổi
                          </label>
                          <input
                            type="number"
                            min={18}
                            max={65}
                            value={draft.ageMax}
                            onChange={(e) =>
                              setDraft((p) => ({ ...p, ageMax: Number(e.target.value) }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          />
                        </div>
                      </div>

                      <div>
                        <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                          Sở thích / Nhu cầu của khách hàng
                        </label>
                        <div className="mb-2 flex flex-wrap gap-2">
                          {draft.audienceInterests.map((item) => (
                            <span
                              key={item}
                              className="inline-flex items-center gap-1.5 rounded-full bg-blue-50 px-3 py-1 text-xs font-medium text-blue-800"
                            >
                              {item}
                              <button
                                type="button"
                                onClick={() =>
                                  setDraft((p) => ({
                                    ...p,
                                    audienceInterests: p.audienceInterests.filter(
                                      (x) => x !== item
                                    ),
                                  }))
                                }
                                className="text-blue-500 hover:text-rose-600"
                              >
                                ×
                              </button>
                            </span>
                          ))}
                        </div>
                        <div className="flex gap-2">
                          <input
                            type="text"
                            value={interestInput}
                            onChange={(e) => setInterestInput(e.target.value)}
                            onKeyDown={(e) => {
                              if (e.key === "Enter") {
                                e.preventDefault();
                                addInterest();
                              }
                            }}
                            className="flex-1 rounded-xl border border-slate-300 px-3.5 py-2 text-sm focus:border-blue-500 focus:outline-none"
                          />
                          <button
                            type="button"
                            onClick={addInterest}
                            className="rounded-xl bg-slate-100 px-4 py-2 text-sm font-semibold text-slate-700 hover:bg-slate-200"
                          >
                            Thêm
                          </button>
                        </div>
                      </div>
                    </div>
                  )}

                  {/* B4 */}
                  {step === 4 && (
                    <div className="space-y-5">
                      <div>
                        <h3 className="text-lg font-bold text-slate-900">
                          Bước 4: Dự kiến ngân sách & Thời gian chạy
                        </h3>
                        <p className="text-sm text-slate-500">
                          Chọn mức chi mỗi ngày phù hợp với cửa hàng. Hệ thống tự ước lượng kết quả bên phải.
                        </p>
                      </div>

                      <div className="grid gap-4 sm:grid-cols-2">
                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Cách tính ngân sách
                          </label>
                          <select
                            value={draft.budgetType}
                            onChange={(e) =>
                              setDraft((p) => ({
                                ...p,
                                budgetType: e.target.value as "daily" | "total",
                              }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          >
                            <option value="daily">Ngân sách mỗi ngày</option>
                            <option value="total">Tổng ngân sách cả đợt</option>
                          </select>
                        </div>

                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Số tiền (VNĐ) *
                          </label>
                          <input
                            type="number"
                            step={10000}
                            min={0}
                            value={draft.budgetAmount}
                            onChange={(e) =>
                              setDraft((p) => ({
                                ...p,
                                budgetAmount: Number(e.target.value),
                              }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          />
                        </div>

                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Số ngày chạy dự kiến
                          </label>
                          <input
                            type="number"
                            min={1}
                            max={90}
                            value={draft.durationDays}
                            onChange={(e) =>
                              setDraft((p) => ({
                                ...p,
                                durationDays: Number(e.target.value),
                              }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          />
                        </div>

                        <div>
                          <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                            Ngày bắt đầu
                          </label>
                          <input
                            type="date"
                            value={draft.startDate}
                            onChange={(e) =>
                              setDraft((p) => ({ ...p, startDate: e.target.value }))
                            }
                            className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                          />
                        </div>
                      </div>

                      {budgetEst.requiresManagerApproval && (
                        <div className="flex items-start gap-2.5 rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900">
                          <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0" />
                          <div>
                            <strong>Kiểm soát ngân sách:</strong> Vì mức chi mỗi ngày từ{" "}
                            <strong>{formatVnd(approvalThreshold)}</strong> trở lên, chiến dịch sẽ chuyển sang trạng thái{" "}
                            <strong>Chờ phê duyệt</strong> và gửi thông báo Telegram cho quản lý duyệt.
                          </div>
                        </div>
                      )}
                    </div>
                  )}

                  {/* B5 */}
                  {step === 5 && (
                    <div className="space-y-5">
                      <div className="flex flex-wrap items-center justify-between gap-3">
                        <div>
                          <h3 className="text-lg font-bold text-slate-900">
                            Bước 5: Hoàn thiện nội dung quảng cáo
                          </h3>
                          <p className="text-sm text-slate-500">
                            Gõ nội dung bên dưới và xem thay đổi trực tiếp trên khung điện thoại bên phải.
                          </p>
                        </div>
                        <button
                          type="button"
                          disabled={loadingSuggestion}
                          onClick={handleRequestSuggestion}
                          className="inline-flex items-center gap-2 rounded-xl bg-indigo-600 px-4 py-2 text-xs font-semibold text-white hover:bg-indigo-700 disabled:opacity-50"
                        >
                          <Sparkles className="h-4 w-4" />
                          {loadingSuggestion ? "Đang viết..." : "Đề xuất tiêu đề & nội dung"}
                        </button>
                      </div>

                      <div>
                        <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                          Tiêu đề nổi bật *
                        </label>
                        <input
                          type="text"
                          value={draft.adHeadline}
                          onChange={(e) =>
                            setDraft((p) => ({ ...p, adHeadline: e.target.value }))
                          }
                          className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                        />
                      </div>

                      <div>
                        <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                          Nội dung chính bài quảng cáo *
                        </label>
                        <textarea
                          rows={5}
                          value={draft.adPrimaryText}
                          onChange={(e) =>
                            setDraft((p) => ({ ...p, adPrimaryText: e.target.value }))
                          }
                          className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                        />
                      </div>

                      <div>
                        <label className="mb-1.5 block text-sm font-semibold text-slate-800">
                          Nút kêu gọi hành động
                        </label>
                        <select
                          value={draft.callToAction}
                          onChange={(e) =>
                            setDraft((p) => ({ ...p, callToAction: e.target.value }))
                          }
                          className="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-blue-500 focus:outline-none"
                        >
                          <option value="Nhắn tin tư vấn ngay">Nhắn tin tư vấn ngay</option>
                          <option value="Đặt lịch ngay">Đặt lịch ngay</option>
                          <option value="Tìm hiểu thêm">Tìm hiểu thêm</option>
                          <option value="Nhắn tin đặt món">Nhắn tin đặt món</option>
                        </select>
                      </div>
                    </div>
                  )}

                  {/* B6 */}
                  {step === 6 && (
                    <div className="space-y-4">
                      <div className="flex items-center gap-2">
                        <Eye className="h-5 w-5 text-blue-600" />
                        <div>
                          <h3 className="text-lg font-bold text-slate-900">
                            Bước 6: Kiểm tra hiển thị thực tế
                          </h3>
                          <p className="text-sm text-slate-500">
                            Mẫu quảng cáo của bạn đã sẵn sàng hiển thị trên điện thoại khách hàng tại {draft.location || "khu vực đã chọn"}.
                          </p>
                        </div>
                      </div>
                      <div className="rounded-2xl border border-slate-100 bg-slate-50 p-4 lg:hidden">
                        <AdPreviewCard draft={draft} />
                      </div>
                      <div className="hidden rounded-2xl border border-blue-100 bg-blue-50/60 p-5 text-sm text-blue-900 lg:block">
                        Hãy kiểm tra kỹ hình ảnh, tiêu đề và nút kêu gọi hành động trên khung điện thoại bên phải. Nếu hài lòng, bấm <strong>Tiếp theo</strong> để sang Bước 7 xác nhận.
                      </div>
                    </div>
                  )}

                  {/* B7 */}
                  {step === 7 && (
                    <div className="space-y-5">
                      <div className="flex items-center gap-2">
                        <FileCheck2 className="h-5 w-5 text-blue-600" />
                        <div>
                          <h3 className="text-lg font-bold text-slate-900">
                            Bước 7: Kiểm tra tổng thể & Xác nhận
                          </h3>
                          <p className="text-sm text-slate-500">
                            Hệ thống kiểm tra thiếu/sai dữ liệu và chỉ lưu/gửi khi bạn xác nhận.
                          </p>
                        </div>
                      </div>

                      {validationErrors.length > 0 && (
                        <div className="rounded-xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-900">
                          <div className="mb-1.5 font-bold">
                            Cần bổ sung các thông tin sau trước khi xác nhận:
                          </div>
                          <ul className="list-inside list-disc space-y-1">
                            {validationErrors.map((err) => (
                              <li key={err}>{err}</li>
                            ))}
                          </ul>
                        </div>
                      )}

                      <div className="grid gap-4 rounded-2xl border border-slate-200 bg-slate-50 p-5 sm:grid-cols-2">
                        <div className="space-y-2 text-sm">
                          <div>
                            <span className="text-slate-500">Tên chiến dịch:</span>{" "}
                            <strong>{draft.campaignName || draft.productName || "Chưa đặt"}</strong>
                          </div>
                          <div>
                            <span className="text-slate-500">Nền tảng:</span>{" "}
                            <strong>
                              {draft.platform === "meta"
                                ? "Facebook / Instagram Ads"
                                : draft.platform.toUpperCase()}
                            </strong>
                          </div>
                          <div>
                            <span className="text-slate-500">Mục tiêu:</span>{" "}
                            <strong>{OBJECTIVE_INFO[draft.objective].title}</strong>
                          </div>
                          <div>
                            <span className="text-slate-500">Khu vực & Độ tuổi:</span>{" "}
                            <strong>
                              {draft.location || "Chưa nhập"} ({draft.ageMin}–{draft.ageMax} tuổi)
                            </strong>
                          </div>
                        </div>

                        <div className="space-y-2 text-sm">
                          <div>
                            <span className="text-slate-500">Ngân sách mỗi ngày:</span>{" "}
                            <strong className="text-blue-700">
                              {formatVnd(budgetEst.dailyBudget)}
                            </strong>
                          </div>
                          <div>
                            <span className="text-slate-500">Thời gian dự kiến:</span>{" "}
                            <strong>
                              {draft.durationDays} ngày (Tổng {formatVnd(budgetEst.totalBudget)})
                            </strong>
                          </div>
                          <div>
                            <span className="text-slate-500">Ngày bắt đầu:</span>{" "}
                            <strong>{draft.startDate}</strong>
                          </div>
                          <div>
                            <span className="text-slate-500">Trạng thái sau khi gửi:</span>{" "}
                            <strong className="text-indigo-700">
                              {budgetEst.requiresManagerApproval
                                ? "Chờ phê duyệt"
                                : metaLive
                                  ? "Đã gửi nền tảng (PAUSED)"
                                  : "Mô phỏng (an toàn)"}
                            </strong>
                          </div>
                        </div>
                      </div>

                      <label className="flex cursor-pointer items-start gap-3 rounded-xl border border-slate-200 bg-white p-4 text-sm">
                        <input
                          type="checkbox"
                          checked={confirmedSafe}
                          onChange={(e) => setConfirmedSafe(e.target.checked)}
                          className="mt-1 h-4 w-4 rounded border-slate-300 text-blue-600"
                        />
                        <span className="text-slate-700">
                          Tôi đã kiểm tra kỹ sản phẩm, khu vực, ngân sách{" "}
                          <strong>{formatVnd(budgetEst.dailyBudget)}/ngày</strong> và xác nhận lưu chiến dịch + gửi thông báo tới Telegram.
                        </span>
                      </label>
                    </div>
                  )}

                  {/* Thanh điều hướng dưới form */}
                  <div className="mt-8 flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-5">
                    <div className="flex items-center gap-2">
                      <button
                        type="button"
                        disabled={step <= 1}
                        onClick={() => setStep((s) => Math.max(1, s - 1))}
                        className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50 disabled:opacity-40"
                      >
                        <ArrowLeft className="h-4 w-4" />
                        Quay lại
                      </button>

                      <button
                        type="button"
                        disabled={submitting}
                        onClick={() => handleSaveOrSubmit("draft")}
                        className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-slate-100 px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-200 disabled:opacity-50"
                      >
                        <Save className="h-4 w-4" />
                        Lưu nháp
                      </button>
                    </div>

                    {step < 7 ? (
                      <button
                        type="button"
                        onClick={() => setStep((s) => Math.min(7, s + 1))}
                        className="inline-flex items-center gap-1.5 rounded-xl bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white shadow-xs hover:bg-blue-700"
                      >
                        Tiếp theo
                        <ArrowRight className="h-4 w-4" />
                      </button>
                    ) : (
                      <button
                        type="button"
                        disabled={submitting}
                        onClick={() => handleSaveOrSubmit("submit")}
                        className="inline-flex items-center gap-2 rounded-xl bg-emerald-600 px-6 py-2.5 text-sm font-semibold text-white shadow-xs hover:bg-emerald-700 disabled:opacity-50"
                      >
                        <Send className="h-4 w-4" />
                        {submitting
                          ? "Đang xử lý & gửi Telegram..."
                          : "Xác nhận lưu & Gửi Telegram"}
                      </button>
                    )}
                  </div>
                </div>

                {/* Cột phải: Sticky Live Preview + Ước lượng ngân sách */}
                <div className="space-y-4 lg:sticky lg:top-6 lg:col-span-5">
                  <AdPreviewCard draft={draft} compact />

                  <div className="rounded-2xl border border-slate-200 bg-white p-4 shadow-xs">
                    <div className="mb-3 flex items-center justify-between text-xs font-bold text-slate-800">
                      <span className="flex items-center gap-1.5">
                        <Wallet className="h-4 w-4 text-blue-600" />
                        Ước lượng hiệu quả mỗi ngày
                      </span>
                      <span className="text-blue-700">
                        {formatVnd(budgetEst.dailyBudget)}/ngày
                      </span>
                    </div>
                    <div className="grid grid-cols-2 gap-3 text-xs">
                      <div className="rounded-xl bg-slate-50 p-3">
                        <div className="text-slate-500">Số người nhìn thấy</div>
                        <div className="mt-1 text-sm font-bold text-slate-900">
                          {budgetEst.reachMin.toLocaleString("vi-VN")} –{" "}
                          {budgetEst.reachMax.toLocaleString("vi-VN")}
                        </div>
                      </div>
                      <div className="rounded-xl bg-slate-50 p-3">
                        <div className="text-slate-500">Ước tính kết quả</div>
                        <div className="mt-1 text-sm font-bold text-emerald-700">
                          {budgetEst.resultsMin} – {budgetEst.resultsMax}{" "}
                          <span className="font-normal text-slate-600">lượt/ngày</span>
                        </div>
                      </div>
                    </div>
                    <div className="mt-3 flex items-center justify-between border-t border-slate-100 pt-2.5 text-xs text-slate-600">
                      <span>Tổng chi phí ({draft.durationDays} ngày):</span>
                      <strong className="text-sm text-slate-900">
                        {formatVnd(budgetEst.totalBudget)}
                      </strong>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}
