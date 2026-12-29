import type { CampaignDraft, CampaignObjectiveId } from "../types";

export const MIN_DAILY_BUDGET_VND = 30_000;

export const OBJECTIVE_INFO: Record<
  CampaignObjectiveId,
  { title: string; simpleDesc: string; resultUnit: string; defaultCta: string }
> = {
  messages: {
    title: "Có thêm khách hàng liên hệ tư vấn",
    simpleDesc:
      "Khách hàng bấm nút Nhắn tin hoặc Gọi điện để hỏi trực tiếp về sản phẩm, dịch vụ của bạn.",
    resultUnit: "lượt nhắn tin/liên hệ mỗi ngày",
    defaultCta: "Nhắn tin tư vấn ngay",
  },
  traffic: {
    title: "Tăng lượt khách xem trang / cửa hàng",
    simpleDesc:
      "Đưa nhiều người ở gần khu vực của bạn vào xem trang giới thiệu hoặc website cửa hàng.",
    resultUnit: "lượt ghé xem mỗi ngày",
    defaultCta: "Tìm hiểu thêm",
  },
  sales: {
    title: "Tăng đơn hàng & đặt lịch trực tiếp",
    simpleDesc:
      "Tập trung tìm những khách hàng có nhu cầu đặt lịch hẹn hoặc mua hàng cao.",
    resultUnit: "lượt đặt lịch/mua hàng mỗi ngày",
    defaultCta: "Đặt lịch ngay",
  },
};

export function formatVnd(amount: number): string {
  if (!Number.isFinite(amount)) return "0 đ";
  return `${Math.round(Math.max(0, amount)).toLocaleString("vi-VN")} đ`;
}

export function estimateBudget(
  draft: Pick<CampaignDraft, "budgetType" | "budgetAmount" | "durationDays" | "objective">,
  approvalThresholdVnd = 2_000_000
) {
  const days = Math.max(1, Math.floor(draft.durationDays || 1));
  const raw = Math.max(0, Number(draft.budgetAmount || 0));
  const dailyBudget = draft.budgetType === "daily" ? raw : Math.round(raw / days);
  const totalBudget = draft.budgetType === "daily" ? Math.round(raw * days) : raw;

  const factor = dailyBudget / 100_000;
  const reachMin = Math.max(0, Math.round(factor * 1200));
  const reachMax = Math.max(0, Math.round(factor * 2500));

  const rates =
    draft.objective === "traffic"
      ? [15, 32]
      : draft.objective === "sales"
        ? [2, 6]
        : [4, 9];

  const resultsMin = Math.max(0, Math.round(factor * rates[0]));
  const resultsMax = Math.max(0, Math.round(factor * rates[1]));

  return {
    dailyBudget,
    totalBudget,
    reachMin,
    reachMax,
    resultsMin,
    resultsMax,
    resultUnit: OBJECTIVE_INFO[draft.objective].resultUnit,
    requiresManagerApproval: dailyBudget >= approvalThresholdVnd,
  };
}

export function validateDraftClient(
  draft: CampaignDraft,
  approvalThresholdVnd = 2_000_000
): string[] {
  const errors: string[] = [];
  if (!draft.productName.trim()) {
    errors.push("Bước 1: Vui lòng nhập tên sản phẩm hoặc dịch vụ.");
  }
  if (!draft.location.trim()) {
    errors.push("Bước 3: Vui lòng nhập khu vực muốn quảng cáo (ví dụ: TP.HCM).");
  }
  if (draft.ageMin < 18 || draft.ageMax > 65 || draft.ageMin > draft.ageMax) {
    errors.push("Bước 3: Độ tuổi khách hàng phải nằm trong khoảng 18 - 65.");
  }
  const est = estimateBudget(draft, approvalThresholdVnd);
  if (draft.budgetAmount <= 0 || est.dailyBudget < MIN_DAILY_BUDGET_VND) {
    errors.push(
      `Bước 4: Ngân sách mỗi ngày tối thiểu nên từ ${formatVnd(MIN_DAILY_BUDGET_VND)}.`
    );
  }
  if (draft.durationDays < 1 || draft.durationDays > 90) {
    errors.push("Bước 4: Số ngày chạy dự kiến phải từ 1 đến 90 ngày.");
  }
  if (!draft.startDate) {
    errors.push("Bước 4: Vui lòng chọn ngày bắt đầu dự kiến.");
  }
  if (!draft.adHeadline.trim()) {
    errors.push("Bước 5: Vui lòng nhập tiêu đề quảng cáo.");
  }
  if (!draft.adPrimaryText.trim()) {
    errors.push("Bước 5: Vui lòng nhập nội dung quảng cáo.");
  }
  return errors;
}
