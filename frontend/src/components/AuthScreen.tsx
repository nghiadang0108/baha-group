import { useState } from "react";
import {
  CheckCircle2,
  Lock,
  Mail,
  Megaphone,
  ShieldCheck,
  Sparkles,
  Store,
  User,
} from "lucide-react";
import type { UserInfo } from "../types";
import { apiUrl, setAuthToken } from "../utils/api";

interface AuthScreenProps {
  onAuthenticated: (user: UserInfo) => void;
}

export function AuthScreen({ onAuthenticated }: AuthScreenProps) {
  const [mode, setMode] = useState<"login" | "register">("login");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [fullName, setFullName] = useState("");
  const [shopName, setShopName] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const endpoint = mode === "login" ? "/api/auth/login" : "/api/auth/register";
      const payload =
        mode === "login"
          ? { email, password }
          : { email, password, fullName, shopName };

      const res = await fetch(apiUrl(endpoint), {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      const data = await res.json().catch(() => ({}));
      if (res.status === 404) {
        setError(
          "Backend Spring Boot chưa có API xác thực mới. Vui lòng tắt và chạy lại `mvn spring-boot:run` trong thư mục backend/."
        );
        return;
      }
      if (!res.ok || !data.ok) {
        setError(data.error || "Đăng nhập / Đăng ký thất bại.");
        return;
      }
      setAuthToken(data.token);
      onAuthenticated(data.user);
    } catch {
      const targetUrl = apiUrl("/api/auth");
      setError(
        `Không kết nối được tới máy chủ Backend (${targetUrl}). Nếu mới mở lại Render, hãy đợi ~30 giây rồi bấm lại.`
      );
    } finally {
      setLoading(false);
    }
  };

  const quickLogin = (demoEmail: string) => {
    setMode("login");
    setEmail(demoEmail);
    setPassword("123456");
  };

  return (
    <div className="grid min-h-screen bg-slate-50 lg:grid-cols-12">
      {/* Cột trái: Giới thiệu trực quan */}
      <div className="relative hidden flex-col justify-between overflow-hidden bg-slate-950 p-12 text-white lg:col-span-5 lg:flex">
        <div className="pointer-events-none absolute -left-24 -top-24 h-80 w-80 rounded-full bg-blue-600/25 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-24 -right-24 h-80 w-80 rounded-full bg-indigo-500/25 blur-3xl" />

        <div className="relative z-10 flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-blue-600 shadow-lg shadow-blue-600/30">
            <Megaphone className="h-6 w-6 text-white" />
          </div>
          <div>
            <div className="text-lg font-bold tracking-tight">BAHA Ads</div>
            <div className="text-xs text-slate-400">Trợ lý Quảng cáo cho Chủ cửa hàng</div>
          </div>
        </div>

        <div className="relative z-10 space-y-6">
          <div className="inline-flex items-center gap-2 rounded-full border border-blue-500/30 bg-blue-500/10 px-3 py-1 text-xs font-medium text-blue-300">
            <Sparkles className="h-3.5 w-3.5" />
            Thiết lập quảng cáo không cần biết kỹ thuật
          </div>
          <h2 className="text-3xl font-bold leading-tight">
            Tạo chiến dịch quảng cáo chuyên nghiệp chỉ trong 5 phút.
          </h2>
          <p className="text-sm leading-relaxed text-slate-300">
            Dành riêng cho chủ cửa hàng, spa, nhà hàng và doanh nghiệp bán lẻ: hướng dẫn từng bước bằng tiếng Việt dễ hiểu, xem trước mẫu quảng cáo trực tiếp và nhận báo cáo tức thì qua Telegram.
          </p>

          <div className="space-y-3 pt-2 text-sm text-slate-200">
            <div className="flex items-center gap-3">
              <CheckCircle2 className="h-5 w-5 shrink-0 text-emerald-400" />
              <span>Không thuật ngữ khó hiểu (CPC, CPM, CTR)</span>
            </div>
            <div className="flex items-center gap-3">
              <ShieldCheck className="h-5 w-5 shrink-0 text-blue-400" />
              <span>Kiểm soát ngân sách & yêu cầu duyệt khi vượt ngưỡng</span>
            </div>
            <div className="flex items-center gap-3">
              <CheckCircle2 className="h-5 w-5 shrink-0 text-emerald-400" />
              <span>Kết nối Meta Ads thật (PAUSED an toàn) & Telegram tức thì</span>
            </div>
          </div>
        </div>

        <div className="relative z-10 text-xs text-slate-500">
          © 2026 BAHA GROUP • Nền tảng hỗ trợ quảng cáo trả phí tự động
        </div>
      </div>

      {/* Cột phải: Form Đăng nhập / Đăng ký */}
      <div className="flex items-center justify-center px-6 py-12 lg:col-span-7">
        <div className="w-full max-w-md">
          <div className="mb-8 lg:hidden flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-600 text-white">
              <Megaphone className="h-5 w-5" />
            </div>
            <div>
              <h1 className="text-lg font-bold text-slate-900">BAHA Ads</h1>
              <p className="text-xs text-slate-500">Trợ lý Quảng cáo Trả phí</p>
            </div>
          </div>

          <div className="rounded-3xl border border-slate-200/80 bg-white p-8 shadow-xl shadow-slate-200/50">
            <div className="mb-6">
              <h2 className="text-2xl font-bold text-slate-900">
                {mode === "login" ? "Chào mừng trở lại" : "Tạo tài khoản cửa hàng"}
              </h2>
              <p className="mt-1 text-sm text-slate-500">
                {mode === "login"
                  ? "Đăng nhập để quản lý và theo dõi chiến dịch quảng cáo của bạn."
                  : "Chỉ mất 30 giây để bắt đầu thiết lập chiến dịch đầu tiên."}
              </p>
            </div>

            <div className="mb-6 grid grid-cols-2 rounded-xl bg-slate-100 p-1 text-sm font-semibold">
              <button
                type="button"
                onClick={() => {
                  setMode("login");
                  setError(null);
                }}
                className={`rounded-lg py-2 transition ${
                  mode === "login"
                    ? "bg-white text-slate-900 shadow-xs"
                    : "text-slate-600 hover:text-slate-900"
                }`}
              >
                Đăng nhập
              </button>
              <button
                type="button"
                onClick={() => {
                  setMode("register");
                  setError(null);
                }}
                className={`rounded-lg py-2 transition ${
                  mode === "register"
                    ? "bg-white text-slate-900 shadow-xs"
                    : "text-slate-600 hover:text-slate-900"
                }`}
              >
                Đăng ký mới
              </button>
            </div>

            {error && (
              <div className="mb-4 rounded-xl border border-rose-200 bg-rose-50 p-3.5 text-sm text-rose-800">
                {error}
              </div>
            )}

            <form onSubmit={handleSubmit} className="space-y-4">
              {mode === "register" && (
                <>
                  <div>
                    <label className="mb-1.5 block text-xs font-semibold text-slate-700">
                      Họ và tên của bạn
                    </label>
                    <div className="relative">
                      <User className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
                      <input
                        type="text"
                        required
                        value={fullName}
                        onChange={(e) => setFullName(e.target.value)}
                        className="w-full rounded-xl border border-slate-300 py-2.5 pl-10 pr-3.5 text-sm transition focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20 focus:outline-none"
                      />
                    </div>
                  </div>

                  <div>
                    <label className="mb-1.5 block text-xs font-semibold text-slate-700">
                      Tên cửa hàng / Spa / Doanh nghiệp
                    </label>
                    <div className="relative">
                      <Store className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
                      <input
                        type="text"
                        required
                        value={shopName}
                        onChange={(e) => setShopName(e.target.value)}
                        className="w-full rounded-xl border border-slate-300 py-2.5 pl-10 pr-3.5 text-sm transition focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20 focus:outline-none"
                      />
                    </div>
                  </div>
                </>
              )}

              <div>
                <label className="mb-1.5 block text-xs font-semibold text-slate-700">
                  Địa chỉ Email
                </label>
                <div className="relative">
                  <Mail className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    className="w-full rounded-xl border border-slate-300 py-2.5 pl-10 pr-3.5 text-sm transition focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20 focus:outline-none"
                  />
                </div>
              </div>

              <div>
                <label className="mb-1.5 block text-xs font-semibold text-slate-700">
                  Mật khẩu (tối thiểu 6 ký tự)
                </label>
                <div className="relative">
                  <Lock className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
                  <input
                    type="password"
                    required
                    minLength={6}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="w-full rounded-xl border border-slate-300 py-2.5 pl-10 pr-3.5 text-sm transition focus:border-blue-500 focus:ring-2 focus:ring-blue-500/20 focus:outline-none"
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={loading}
                className="w-full rounded-xl bg-blue-600 py-3 text-sm font-semibold text-white shadow-md shadow-blue-600/20 transition hover:bg-blue-700 disabled:opacity-50"
              >
                {loading
                  ? "Đang xử lý..."
                  : mode === "login"
                    ? "Đăng nhập vào hệ thống"
                    : "Tạo tài khoản & Bắt đầu"}
              </button>
            </form>

            <div className="mt-6 border-t border-slate-100 pt-5">
              <p className="mb-2.5 text-xs font-medium text-slate-500">
                Truy cập nhanh với tài khoản khởi tạo sẵn:
              </p>
              <div className="grid grid-cols-2 gap-2.5">
                <button
                  type="button"
                  onClick={() => quickLogin("owner@bahagroup.vn")}
                  className="rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-100"
                >
                  Chủ cửa hàng (Owner)
                </button>
                <button
                  type="button"
                  onClick={() => quickLogin("admin@bahagroup.vn")}
                  className="rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-100"
                >
                  Quản lý duyệt (Admin)
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
