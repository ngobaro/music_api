package com.baro.webnhac_api.module.thongbao.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.thongbao.dto.ThongBaoResponse;
import com.baro.webnhac_api.module.thongbao.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class ThongBaoController {

    private final NotificationService notificationService;

    @GetMapping
    public ApiResponse<PageResponse<ThongBaoResponse>> getMyNotifications(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @AuthenticationPrincipal NguoiDung currentUser
    ) {
        return ApiResponse.success(notificationService.getMyNotifications(currentUser.getId(), page, limit));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> getUnreadCount(@AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success(Map.of("unreadCount", notificationService.countUnread(currentUser.getId())));
    }

    @PatchMapping("/mark-all-read")
    public ApiResponse<Void> markAllAsRead(@AuthenticationPrincipal NguoiDung currentUser) {
        notificationService.markAllAsRead(currentUser.getId());
        return ApiResponse.success("Đã đánh dấu tất cả là đã đọc", null);
    }
}