package com.bahagroup.ads.controller;

import com.bahagroup.ads.model.TelegramLogEntry;
import com.bahagroup.ads.security.JwtService;
import com.bahagroup.ads.service.StorageService;
import com.bahagroup.ads.service.TelegramService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/telegram/test")
public class TelegramController {

    private final TelegramService telegramService;
    private final StorageService storageService;

    public TelegramController(TelegramService telegramService, StorageService storageService) {
        this.telegramService = telegramService;
        this.storageService = storageService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> testTelegram(Authentication auth) {
        String ownerId = (auth != null && auth.getPrincipal() instanceof JwtService.JwtClaims claims)
                ? claims.userId()
                : "usr_owner_1";

        String nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy"));
        String customText = String.join("\n",
                "🔔 KIỂM TRA KẾT NỐI TELEGRAM THÀNH CÔNG",
                "────────────────────────",
                "• Hệ thống: BAHA Ads Assistant (Spring Boot + ReactJS)",
                "• Thời gian: " + nowStr,
                "• Trạng thái: Sẵn sàng nhận thông báo chiến dịch."
        );

        TelegramLogEntry log = telegramService.sendNotification(null, "TEST", customText, null);
        storageService.appendTelegramLog(log, ownerId);

        if (!log.isSuccess()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", log.getErrorMessage() != null ? log.getErrorMessage() : "Không gửi được tin nhắn Telegram",
                    "telegramLog", log
            ));
        }

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "telegramLog", log,
                "message", "Đã gửi tin nhắn kiểm tra tới Telegram thành công!"
        ));
    }
}
