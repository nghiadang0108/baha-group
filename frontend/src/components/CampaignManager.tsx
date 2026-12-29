import { useMemo, useState } from "react";
import {
  BarChart3,
  CheckCircle2,
  Clock,
  Code2,
  Edit3,
  PauseCircle,
  PlayCircle,
  RefreshCw,
  Search,
  Send,
  ShieldAlert,
  Trash2,
  XCircle,
} from "lucide-react";
import type { CampaignDraft, CampaignStatus, TelegramLogEntry } from "../types";
import { estimateBudget, formatVnd } from "../utils/budget";

interface CampaignManagerProps {
  campaigns: CampaignDraft[];
  telegramLogs: TelegramLogEntry[];
  telegramConfigured: boolean;
  showOnlyTelegram?: boolean;
  onApprove: (id: string) => Promise<void>;
  onReject: (id: string) => Promise<void>;
  onToggleStatus: (id: string, activate: boolean) => Promise<void>;
  onSyncInsights: (id: string) => Promise<void>;
  onEdit: (campaign: CampaignDraft) => void;
  onDelete: (id: string) => Promise<void>;
  onTestTelegram: () => Promise<void>;
}

const STATUS_BADGE: Record<CampaignStatus, string> = {
  "Bản nháp": "bg-slate-100 text-slate-700 border-slate-200",
  "Chờ phê duyệt": "bg-amber-50 text-amber-800 border-amber-200",
  "Mô phỏng": "bg-indigo-50 text-indigo-700 border-indigo-200",
  "Đã gửi nền tảng": "bg-sky-50 text-sky-700 border-sky-200",
  "Đang chạy thực tế": "bg-emerald-50 text-emerald-700 border-emerald-200",
  "Đã từ chối": "bg-rose-50 text-rose-700 border-rose-200",
};

const FILTER_OPTIONS: ("Tất cả" | CampaignStatus)[] = [
  "Tất cả",
  "Đang chạy thực tế",
  "Đã gửi nền tảng",
  "Chờ phê duyệt",
  "Mô phỏng",
  "Bản nháp",
  "Đã từ chối",
];

export function CampaignManager({
  campaigns,
  telegramLogs,
  telegramConfigured,
  showOnlyTelegram = false,
  onApprove,
  onReject,
  onToggleStatus,
  onSyncInsights,
  onEdit,
  onDelete,
  onTestTelegram,
}: CampaignManagerProps) {
  const [expandedPayloadId, setExpandedPayloadId] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);
  const [testingTg, setTestingTg] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [statusFilter, setStatusFilter] = useState<"Tất cả" | CampaignStatus>("Tất cả");

  const filteredCampaigns = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return campaigns.filter((c) => {
      const matchStatus = statusFilter === "Tất cả" || c.status === statusFilter;
      const matchQuery =
        !q ||
        (c.campaignName || "").toLowerCase().includes(q) ||
        (c.productName || "").toLowerCase().includes(q) ||
        (c.location || "").toLowerCase().includes(q);
      return matchStatus && matchQuery;
    });
  }, [campaigns, searchQuery, statusFilter]);

  const handleAction = async (id: string, fn: () => Promise<void>) => {
    setBusyId(id);
    try {
      await fn();
    } finally {
      setBusyId(null);
    }
  };

  const handleTestTg = async () => {
    setTestingTg(true);
    try {
      await onTestTelegram();
    } finally {
      setTestingTg(false);
    }
  };

  return (
    <div className="space-y-6">
      {!showOnlyTelegram && (
        <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
          <div className="mb-5 flex flex-wrap items-center justify-between gap-4">
            <div>
              <h2 className="text-lg font-bold text-slate-900">
                Quản lý chiến dịch quảng cáo ({filteredCampaigns.length}/{campaigns.length})
              </h2>
              <p className="text-sm text-slate-500">
                Theo dõi trạng thái, phê duyệt ngân sách, bật/tắt chạy thật và xem số liệu hiệu quả.
              </p>
            </div>

            <div className="relative w-full sm:w-64">
              <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="w-full rounded-xl border border-slate-200 bg-slate-50 py-2 pl-9 pr-3 text-sm focus:border-blue-500 focus:bg-white focus:outline-none"
              />
            </div>
          </div>

          {/* Bộ lọc trạng thái */}
          <div className="mb-5 flex flex-wrap gap-2">
            {FILTER_OPTIONS.map((st) => {
              const active = statusFilter === st;
              return (
                <button
                  key={st}
                  type="button"
                  onClick={() => setStatusFilter(st)}
                  className={`rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                    active
                      ? "bg-slate-900 text-white"
                      : "bg-slate-100 text-slate-600 hover:bg-slate-200"
                  }`}
                >
                  {st}
                </button>
              );
            })}
          </div>

          {filteredCampaigns.length === 0 ? (
            <div className="rounded-xl border border-dashed border-slate-200 bg-slate-50 p-10 text-center text-sm text-slate-500">
              Không tìm thấy chiến dịch nào phù hợp với bộ lọc hiện tại.
            </div>
          ) : (
            <div className="space-y-4">
              {filteredCampaigns.map((cmp) => {
                const est = estimateBudget(cmp);
                const badgeClass =
                  STATUS_BADGE[cmp.status] || "bg-slate-100 text-slate-700 border-slate-200";
                const isExpanded = expandedPayloadId === cmp.id;
                const isLiveOnPlatform =
                  cmp.status === "Đã gửi nền tảng" || cmp.status === "Đang chạy thực tế";

                return (
                  <div
                    key={cmp.id}
                    className="rounded-2xl border border-slate-200 bg-white p-5 transition hover:border-blue-200 hover:shadow-xs"
                  >
                    <div className="flex flex-wrap items-start justify-between gap-4">
                      <div className="space-y-1.5">
                        <div className="flex flex-wrap items-center gap-2">
                          <h3 className="text-base font-bold text-slate-900">
                            {cmp.campaignName || cmp.productName}
                          </h3>
                          <span
                            className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold ${badgeClass}`}
                          >
                            {cmp.status}
                          </span>
                          <span className="rounded-md bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-600">
                            {cmp.platform === "meta"
                              ? "Meta Ads (FB/IG)"
                              : cmp.platform.toUpperCase()}
                          </span>
                        </div>
                        <p className="text-sm text-slate-600">
                          Dịch vụ: <span className="font-medium text-slate-800">{cmp.productName}</span> • Khu vực:{" "}
                          <span className="font-medium text-slate-800">{cmp.location}</span>
                        </p>
                        <p className="text-sm text-slate-600">
                          Ngân sách:{" "}
                          <span className="font-bold text-blue-700">
                            {formatVnd(est.dailyBudget)}/ngày
                          </span>{" "}
                          × {cmp.durationDays} ngày ={" "}
                          <span className="font-semibold text-slate-900">
                            {formatVnd(est.totalBudget)}
                          </span>{" "}
                          <span className="text-xs text-slate-500">
                            (Bắt đầu: {cmp.startDate})
                          </span>
                        </p>
                        {cmp.externalCampaignId && (
                          <p className="text-xs text-slate-500">
                            Mã chiến dịch:{" "}
                            <code className="rounded bg-slate-100 px-1.5 py-0.5">
                              {cmp.externalCampaignId}
                            </code>
                            {cmp.externalAdId && (
                              <>
                                {" "}• Mã Quảng cáo:{" "}
                                <code className="rounded bg-slate-100 px-1.5 py-0.5">
                                  {cmp.externalAdId}
                                </code>
                              </>
                            )}
                          </p>
                        )}
                        {cmp.approvalNote && (
                          <p className="text-xs text-slate-500">Ghi chú: {cmp.approvalNote}</p>
                        )}
                        {cmp.lastError && (
                          <p className="text-xs font-medium text-rose-600">
                            Lỗi tích hợp: {cmp.lastError}
                          </p>
                        )}
                      </div>

                      <div className="flex flex-wrap items-center gap-2">
                        {cmp.status === "Chờ phê duyệt" && (
                          <>
                            <button
                              type="button"
                              disabled={busyId === cmp.id}
                              onClick={() => handleAction(cmp.id, () => onApprove(cmp.id))}
                              className="inline-flex items-center gap-1.5 rounded-xl bg-emerald-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-emerald-700 disabled:opacity-50"
                            >
                              <CheckCircle2 className="h-3.5 w-3.5" />
                              Phê duyệt
                            </button>
                            <button
                              type="button"
                              disabled={busyId === cmp.id}
                              onClick={() => handleAction(cmp.id, () => onReject(cmp.id))}
                              className="inline-flex items-center gap-1.5 rounded-xl bg-rose-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-rose-700 disabled:opacity-50"
                            >
                              <XCircle className="h-3.5 w-3.5" />
                              Từ chối
                            </button>
                          </>
                        )}

                        {isLiveOnPlatform && (
                          <>
                            {cmp.status === "Đã gửi nền tảng" ? (
                              <button
                                type="button"
                                disabled={busyId === cmp.id}
                                onClick={() =>
                                  handleAction(cmp.id, () => onToggleStatus(cmp.id, true))
                                }
                                className="inline-flex items-center gap-1.5 rounded-xl bg-emerald-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-emerald-700 disabled:opacity-50"
                              >
                                <PlayCircle className="h-3.5 w-3.5" />
                                Kích hoạt chạy thật
                              </button>
                            ) : (
                              <button
                                type="button"
                                disabled={busyId === cmp.id}
                                onClick={() =>
                                  handleAction(cmp.id, () => onToggleStatus(cmp.id, false))
                                }
                                className="inline-flex items-center gap-1.5 rounded-xl bg-amber-600 px-3.5 py-2 text-xs font-semibold text-white hover:bg-amber-700 disabled:opacity-50"
                              >
                                <PauseCircle className="h-3.5 w-3.5" />
                                Tạm dừng
                              </button>
                            )}

                            <button
                              type="button"
                              disabled={busyId === cmp.id}
                              onClick={() =>
                                handleAction(cmp.id, () => onSyncInsights(cmp.id))
                              }
                              className="inline-flex items-center gap-1.5 rounded-xl border border-sky-200 bg-sky-50 px-3.5 py-2 text-xs font-semibold text-sky-700 hover:bg-sky-100 disabled:opacity-50"
                            >
                              <RefreshCw className="h-3.5 w-3.5" />
                              Cập nhật số liệu
                            </button>
                          </>
                        )}

                        {cmp.platformPayloadPreview && (
                          <button
                            type="button"
                            onClick={() =>
                              setExpandedPayloadId(isExpanded ? null : cmp.id)
                            }
                            className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-xs font-medium text-slate-700 hover:bg-slate-100"
                          >
                            <Code2 className="h-3.5 w-3.5" />
                            {isExpanded ? "Ẩn Payload API" : "Payload API"}
                          </button>
                        )}

                        <button
                          type="button"
                          onClick={() => onEdit(cmp)}
                          className="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50"
                        >
                          <Edit3 className="h-3.5 w-3.5" />
                          Sửa
                        </button>

                        <button
                          type="button"
                          disabled={busyId === cmp.id}
                          onClick={() => handleAction(cmp.id, () => onDelete(cmp.id))}
                          className="inline-flex items-center gap-1.5 rounded-xl border border-rose-200 bg-rose-50 px-2.5 py-2 text-xs font-medium text-rose-700 hover:bg-rose-100 disabled:opacity-50"
                        >
                          <Trash2 className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    </div>

                    {cmp.insightsUpdatedAt && (
                      <div className="mt-4 grid gap-3 rounded-xl border border-emerald-200 bg-emerald-50/60 p-4 sm:grid-cols-4">
                        <div className="flex items-center gap-2 text-xs font-semibold text-emerald-900 sm:col-span-4">
                          <BarChart3 className="h-4 w-4" />
                          Số liệu thực tế từ nền tảng (cập nhật lúc{" "}
                          {new Date(cmp.insightsUpdatedAt).toLocaleString("vi-VN")})
                        </div>
                        <div>
                          <div className="text-xs text-slate-500">Số người đã xem</div>
                          <div className="text-base font-bold text-slate-900">
                            {(cmp.insightsReach || 0).toLocaleString("vi-VN")}
                          </div>
                        </div>
                        <div>
                          <div className="text-xs text-slate-500">Lượt hiển thị</div>
                          <div className="text-base font-bold text-slate-900">
                            {(cmp.insightsImpressions || 0).toLocaleString("vi-VN")}
                          </div>
                        </div>
                        <div>
                          <div className="text-xs text-slate-500">Chi phí đã dùng</div>
                          <div className="text-base font-bold text-blue-700">
                            {formatVnd(cmp.insightsSpendVnd || 0)}
                          </div>
                        </div>
                        <div>
                          <div className="text-xs text-slate-500">Lượt khách liên hệ</div>
                          <div className="text-base font-bold text-emerald-700">
                            {(cmp.insightsResults || 0).toLocaleString("vi-VN")}
                          </div>
                        </div>
                      </div>
                    )}

                    {isExpanded && cmp.platformPayloadPreview && (
                      <div className="mt-4 rounded-xl bg-slate-950 p-4 text-xs text-slate-100">
                        <div className="mb-2 flex items-center justify-between text-slate-400">
                          <span>Cấu trúc dữ liệu chuẩn bị gửi tới nền tảng quảng cáo</span>
                          <span>Trạng thái: {cmp.status}</span>
                        </div>
                        <pre className="max-h-72 overflow-auto leading-relaxed">
                          {JSON.stringify(cmp.platformPayloadPreview, null, 2)}
                        </pre>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </section>
      )}

      {/* Nhật ký Telegram */}
      <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="text-lg font-bold text-slate-900">
              Trung tâm Thông báo Telegram
            </h2>
            <p className="text-sm text-slate-500">
              {telegramConfigured
                ? "Bot Telegram đã kết nối và sẵn sàng gửi tin nhắn thật từ Spring Boot."
                : "Chưa cấu hình TELEGRAM_BOT_TOKEN & TELEGRAM_CHAT_ID trong tệp .env."}
            </p>
          </div>
          <button
            type="button"
            disabled={testingTg}
            onClick={handleTestTg}
            className="inline-flex items-center gap-2 rounded-xl bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white shadow-xs transition hover:bg-sky-700 disabled:opacity-50"
          >
            <Send className="h-4 w-4" />
            {testingTg ? "Đang gửi..." : "Gửi tin nhắn kiểm tra Telegram"}
          </button>
        </div>

        {!telegramConfigured && (
          <div className="mb-4 flex items-start gap-2.5 rounded-xl border border-amber-200 bg-amber-50 p-3.5 text-sm text-amber-800">
            <ShieldAlert className="mt-0.5 h-4 w-4 shrink-0" />
            <div>
              Để nhận tin nhắn thật trên Telegram, hãy điền{" "}
              <code className="rounded bg-amber-100 px-1">TELEGRAM_BOT_TOKEN</code> và{" "}
              <code className="rounded bg-amber-100 px-1">TELEGRAM_CHAT_ID</code> vào file{" "}
              <code className="rounded bg-amber-100 px-1">.env</code> rồi khởi động lại backend Spring Boot.
            </div>
          </div>
        )}

        {telegramLogs.length === 0 ? (
          <p className="text-sm text-slate-500">Chưa có lượt gửi thông báo nào.</p>
        ) : (
          <div className="space-y-3">
            {telegramLogs.map((log) => (
              <div
                key={log.id}
                className="rounded-xl border border-slate-200 bg-slate-50 p-4 text-sm"
              >
                <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <span
                      className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                        log.success
                          ? "bg-emerald-100 text-emerald-800"
                          : "bg-rose-100 text-rose-800"
                      }`}
                    >
                      {log.success ? "Gửi Telegram THẬT thành công" : "Gửi thất bại"}
                    </span>
                    <span className="font-semibold text-slate-800">{log.campaignName}</span>
                    {log.telegramMessageId && (
                      <span className="text-xs text-slate-500">
                        (Msg ID: {log.telegramMessageId})
                      </span>
                    )}
                  </div>
                  <span className="inline-flex items-center gap-1 text-xs text-slate-500">
                    <Clock className="h-3 w-3" />
                    {new Date(log.createdAt).toLocaleString("vi-VN")}
                  </span>
                </div>
                <pre className="whitespace-pre-wrap rounded-xl border border-slate-200 bg-white p-3.5 font-sans text-xs leading-relaxed text-slate-700">
                  {log.messageText}
                </pre>
                {log.errorMessage && (
                  <p className="mt-2 text-xs font-medium text-rose-600">
                    Chi tiết lỗi: {log.errorMessage}
                  </p>
                )}
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
