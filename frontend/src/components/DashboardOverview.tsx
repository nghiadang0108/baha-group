import {
  ArrowRight,
  CheckCircle2,
  Clock,
  Megaphone,
  PlusCircle,
  Send,
  Sparkles,
  TrendingUp,
  Wallet,
} from "lucide-react";
import type { CampaignDraft, TelegramLogEntry, UserInfo } from "../types";
import { estimateBudget, formatVnd } from "../utils/budget";

interface DashboardOverviewProps {
  user: UserInfo;
  campaigns: CampaignDraft[];
  telegramLogs: TelegramLogEntry[];
  telegramConfigured: boolean;
  onStartNew: () => void;
  onStartBeautyDemo: () => void;
  onGoToManager: () => void;
}

export function DashboardOverview({
  user,
  campaigns,
  telegramLogs,
  telegramConfigured,
  onStartNew,
  onStartBeautyDemo,
  onGoToManager,
}: DashboardOverviewProps) {
  const totalBudgetPlanned = campaigns.reduce(
    (sum, c) => sum + estimateBudget(c).totalBudget,
    0
  );
  const pendingCount = campaigns.filter((c) => c.status === "Chờ phê duyệt").length;
  const activeOrSimCount = campaigns.filter(
    (c) =>
      c.status === "Đang chạy thực tế" ||
      c.status === "Đã gửi nền tảng" ||
      c.status === "Mô phỏng"
  ).length;

  return (
    <div className="space-y-6">
      {/* Hero Banner */}
      <div className="relative overflow-hidden rounded-3xl bg-gradient-to-r from-slate-900 via-blue-950 to-indigo-950 p-7 text-white shadow-lg">
        <div className="pointer-events-none absolute -right-12 -top-12 h-56 w-56 rounded-full bg-blue-500/20 blur-2xl" />
        <div className="relative z-10 flex flex-wrap items-center justify-between gap-6">
          <div className="max-w-xl space-y-2">
            <div className="inline-flex items-center gap-1.5 rounded-full bg-white/10 px-3 py-1 text-xs font-medium text-blue-200">
              <Sparkles className="h-3.5 w-3.5" />
              Xin chào, {user.fullName} ({user.shopName || "Cửa hàng của bạn"})
            </div>
            <h2 className="text-2xl font-bold tracking-tight">
              Sẵn sàng thu hút thêm khách hàng mới hôm nay?
            </h2>
            <p className="text-sm text-slate-300">
              Thiết lập quảng cáo trả phí chỉ với 7 bước đơn giản, xem trước trực tiếp trên điện thoại và nhận thông báo tự động qua Telegram.
            </p>
          </div>
          <div className="flex flex-wrap gap-3">
            <button
              type="button"
              onClick={onStartBeautyDemo}
              className="inline-flex items-center gap-2 rounded-xl border border-white/20 bg-white/10 px-4 py-2.5 text-sm font-semibold text-white backdrop-blur transition hover:bg-white/20"
            >
              <Sparkles className="h-4 w-4" />
              Dùng mẫu Spa TP.HCM
            </button>
            <button
              type="button"
              onClick={onStartNew}
              className="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white shadow-md shadow-blue-600/30 transition hover:bg-blue-500"
            >
              <PlusCircle className="h-4 w-4" />
              Tạo quảng cáo mới
            </button>
          </div>
        </div>
      </div>

      {/* 4 Thẻ KPI */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500">
            <span>Tổng chiến dịch</span>
            <Megaphone className="h-4 w-4 text-blue-600" />
          </div>
          <div className="mt-2 text-2xl font-bold text-slate-900">
            {campaigns.length}
          </div>
          <div className="mt-1 text-xs text-slate-500">
            Đã lưu trong hệ thống
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500">
            <span>Đã sẵn sàng / Mô phỏng</span>
            <TrendingUp className="h-4 w-4 text-emerald-600" />
          </div>
          <div className="mt-2 text-2xl font-bold text-emerald-700">
            {activeOrSimCount}
          </div>
          <div className="mt-1 text-xs text-slate-500">
            Hoạt động hoặc sẵn sàng chạy
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500">
            <span>Chờ quản lý duyệt</span>
            <Clock className="h-4 w-4 text-amber-600" />
          </div>
          <div className="mt-2 text-2xl font-bold text-amber-600">
            {pendingCount}
          </div>
          <div className="mt-1 text-xs text-slate-500">
            Chiến dịch ngân sách cao
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
          <div className="flex items-center justify-between text-xs font-semibold text-slate-500">
            <span>Tổng ngân sách dự kiến</span>
            <Wallet className="h-4 w-4 text-indigo-600" />
          </div>
          <div className="mt-2 text-2xl font-bold text-slate-900">
            {formatVnd(totalBudgetPlanned)}
          </div>
          <div className="mt-1 text-xs text-slate-500">
            Cộng dồn các chiến dịch
          </div>
        </div>
      </div>

      {/* 2 Cột: Chiến dịch gần đây & Trạng thái Telegram */}
      <div className="grid gap-6 lg:grid-cols-12">
        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs lg:col-span-7">
          <div className="mb-4 flex items-center justify-between">
            <h3 className="text-base font-bold text-slate-900">
              Chiến dịch gần đây
            </h3>
            <button
              type="button"
              onClick={onGoToManager}
              className="inline-flex items-center gap-1 text-xs font-semibold text-blue-600 hover:text-blue-700"
            >
              Xem tất cả <ArrowRight className="h-3.5 w-3.5" />
            </button>
          </div>

          {campaigns.length === 0 ? (
            <div className="rounded-xl border border-dashed border-slate-200 bg-slate-50 p-6 text-center text-sm text-slate-500">
              Bạn chưa tạo chiến dịch nào. Bấm <strong>Tạo quảng cáo mới</strong> ở trên để bắt đầu!
            </div>
          ) : (
            <div className="divide-y divide-slate-100">
              {campaigns.slice(0, 4).map((c) => {
                const est = estimateBudget(c);
                return (
                  <div
                    key={c.id}
                    className="flex items-center justify-between gap-3 py-3"
                  >
                    <div className="min-w-0">
                      <div className="truncate text-sm font-semibold text-slate-900">
                        {c.campaignName || c.productName}
                      </div>
                      <div className="text-xs text-slate-500">
                        {c.location} • {formatVnd(est.dailyBudget)}/ngày × {c.durationDays} ngày
                      </div>
                    </div>
                    <span className="shrink-0 rounded-full bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-700">
                      {c.status}
                    </span>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs lg:col-span-5">
          <div className="mb-4 flex items-center justify-between">
            <h3 className="text-base font-bold text-slate-900">
              Thông báo Telegram
            </h3>
            <span
              className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                telegramConfigured
                  ? "bg-emerald-50 text-emerald-700"
                  : "bg-amber-50 text-amber-800"
              }`}
            >
              {telegramConfigured ? (
                <>
                  <CheckCircle2 className="h-3 w-3" /> Đã kết nối
                </>
              ) : (
                "Chưa cấu hình .env"
              )}
            </span>
          </div>

          {telegramLogs.length === 0 ? (
            <div className="rounded-xl border border-dashed border-slate-200 bg-slate-50 p-6 text-center text-xs text-slate-500">
              Chưa có thông báo Telegram nào được gửi.
            </div>
          ) : (
            <div className="space-y-3">
              {telegramLogs.slice(0, 3).map((log) => (
                <div
                  key={log.id}
                  className="rounded-xl border border-slate-100 bg-slate-50 p-3 text-xs"
                >
                  <div className="flex items-center justify-between font-semibold text-slate-800">
                    <span className="inline-flex items-center gap-1.5">
                      <Send className="h-3 w-3 text-sky-600" />
                      {log.campaignName}
                    </span>
                    <span
                      className={
                        log.success ? "text-emerald-600" : "text-rose-600"
                      }
                    >
                      {log.success ? "Đã gửi" : "Lỗi"}
                    </span>
                  </div>
                  <div className="mt-1 text-[11px] text-slate-500">
                    {new Date(log.createdAt).toLocaleString("vi-VN")}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
