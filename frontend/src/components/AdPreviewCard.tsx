import {
  Battery,
  Globe,
  MessageCircle,
  MoreHorizontal,
  Share2,
  Signal,
  Sparkles,
  ThumbsUp,
  Wifi,
} from "lucide-react";
import type { CampaignDraft } from "../types";

interface AdPreviewCardProps {
  draft: CampaignDraft;
  compact?: boolean;
}

export function AdPreviewCard({ draft, compact = false }: AdPreviewCardProps) {
  const shopName = draft.productName.trim() || "Tên cửa hàng của bạn";
  const bodyText =
    draft.adPrimaryText.trim() ||
    "Nội dung giới thiệu sản phẩm/dịch vụ sẽ hiển thị tại đây để khách hàng đọc và bấm liên hệ với cửa hàng.";
  const headline = draft.adHeadline.trim() || "Tiêu đề ưu đãi nổi bật";
  const cta = draft.callToAction.trim() || "Nhắn tin tư vấn ngay";

  return (
    <div
      className={`mx-auto overflow-hidden rounded-[2rem] border-[6px] border-slate-900 bg-slate-100 shadow-2xl ${
        compact ? "max-w-[340px]" : "max-w-[380px]"
      }`}
    >
      {/* Thanh trạng thái điện thoại */}
      <div className="flex items-center justify-between bg-white px-5 pb-1.5 pt-2.5 text-[11px] font-semibold text-slate-900">
        <span>09:41</span>
        <div className="h-3.5 w-20 rounded-full bg-slate-900" />
        <div className="flex items-center gap-1">
          <Signal className="h-3 w-3" />
          <Wifi className="h-3 w-3" />
          <Battery className="h-3.5 w-3.5" />
        </div>
      </div>

      {/* Thanh ứng dụng Facebook */}
      <div className="flex items-center justify-between border-b border-slate-100 bg-white px-4 py-2">
        <span className="text-sm font-bold text-blue-600">facebook</span>
        <span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-semibold text-slate-600">
          Xem trước trên di động
        </span>
      </div>

      {/* Thẻ bài quảng cáo */}
      <div className="bg-white">
        <div className="flex items-center gap-2.5 p-3.5">
          <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-blue-600 to-indigo-600 text-sm font-bold text-white shadow-xs">
            {shopName.slice(0, 1).toUpperCase()}
          </div>
          <div className="min-w-0 flex-1">
            <div className="truncate text-[13px] font-bold text-slate-900">
              {shopName}
            </div>
            <div className="flex items-center gap-1 text-[11px] text-slate-500">
              <span>Được tài trợ</span>
              <span>•</span>
              <Globe className="h-3 w-3" />
              <span className="truncate">{draft.location || "TP.HCM"}</span>
            </div>
          </div>
          <MoreHorizontal className="h-4 w-4 text-slate-400" />
        </div>

        <div className="whitespace-pre-line px-3.5 pb-3 text-[13px] leading-relaxed text-slate-800">
          {bodyText}
        </div>

        {draft.media?.previewUrl ? (
          draft.media.type === "video" ? (
            <video
              src={draft.media.previewUrl}
              controls
              className="max-h-60 w-full bg-black object-cover"
            />
          ) : (
            <img
              src={draft.media.previewUrl}
              alt={draft.media.name}
              className="max-h-60 w-full object-cover"
            />
          )
        ) : (
          <div className="flex h-44 flex-col items-center justify-center bg-gradient-to-br from-blue-50 via-indigo-50 to-sky-100 px-6 text-center">
            <div className="mb-2 flex h-10 w-10 items-center justify-center rounded-2xl bg-white/80 shadow-xs">
              <Sparkles className="h-5 w-5 text-blue-600" />
            </div>
            <p className="text-xs font-bold text-slate-800">{shopName}</p>
            <p className="mt-1 text-[11px] text-slate-500">
              Ảnh hoặc video sản phẩm của bạn sẽ hiển thị tại đây
            </p>
          </div>
        )}

        <div className="flex items-center justify-between gap-2.5 border-t border-slate-100 bg-slate-50 px-3.5 py-2.5">
          <div className="min-w-0 flex-1">
            <div className="truncate text-[10px] font-semibold uppercase tracking-wider text-slate-500">
              {draft.platform === "meta"
                ? "MESSENGER • FACEBOOK"
                : draft.platform.toUpperCase()}
            </div>
            <div className="truncate text-[13px] font-bold text-slate-900">
              {headline}
            </div>
          </div>
          <button
            type="button"
            className="shrink-0 rounded-lg bg-blue-600 px-3 py-1.5 text-[11px] font-bold text-white shadow-xs"
          >
            {cta}
          </button>
        </div>

        <div className="grid grid-cols-3 border-t border-slate-100 py-2 text-[11px] font-semibold text-slate-500">
          <div className="flex items-center justify-center gap-1">
            <ThumbsUp className="h-3.5 w-3.5" /> Thích
          </div>
          <div className="flex items-center justify-center gap-1">
            <MessageCircle className="h-3.5 w-3.5" /> Bình luận
          </div>
          <div className="flex items-center justify-center gap-1">
            <Share2 className="h-3.5 w-3.5" /> Chia sẻ
          </div>
        </div>
      </div>

      {/* Thanh Home Indicator iPhone */}
      <div className="flex justify-center bg-white pb-2 pt-1">
        <div className="h-1 w-24 rounded-full bg-slate-300" />
      </div>
    </div>
  );
}
