package com.securebank.notification;

import com.securebank.common.ApiResponse;
import com.securebank.common.PageResponse;
import com.securebank.notification.dto.NotificationResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    PageResponse<NotificationResponse> list(Pageable pageable) {
        return PageResponse.from("Notifications retrieved successfully", notificationService.list(pageable));
    }

    @PatchMapping("/{id}/read")
    ApiResponse<NotificationResponse> read(@PathVariable UUID id) {
        return ApiResponse.ok("Notification marked as read", notificationService.markRead(id));
    }
}
