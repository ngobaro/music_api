package com.baro.webnhac_api.module.thongbao.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.thongbao.dto.ThongBaoResponse;
import com.baro.webnhac_api.module.thongbao.dto.WebSocketEvent;
import com.baro.webnhac_api.module.thongbao.entity.ThongBao;
import com.baro.webnhac_api.module.thongbao.mapper.ThongBaoMapper;
import com.baro.webnhac_api.module.thongbao.repository.ThongBaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final ThongBaoRepository thongBaoRepository;
    private final ThongBaoMapper thongBaoMapper;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Tạo thông báo trong DB và push realtime qua WebSocket tới user cụ thể.
     * FE subscribe tại: /user/{userId}/queue/notifications
     */
    public void sendToUser(NguoiDung nguoiDung, ThongBao.LoaiThongBao loai,
                           String noiDung, Long lienQuanId) {
        ThongBao thongBao = ThongBao.builder()
                .nguoiDung(nguoiDung)
                .loai(loai)
                .noiDung(noiDung)
                .lienQuanId(lienQuanId)
                .daDoc(false)
                .build();

        ThongBao saved = thongBaoRepository.save(thongBao);

        // Push qua WebSocket → FE nhận ngay nếu đang online
        WebSocketEvent event = WebSocketEvent.builder()
                .event(loai.name().toLowerCase())
                .payload(thongBaoMapper.toResponse(saved))
                .build();

        messagingTemplate.convertAndSendToUser(
                String.valueOf(nguoiDung.getId()),
                "/queue/notifications",
                event
        );
    }

    /**
     * Push event không lưu DB — dùng cho các event tạm thời như wallet_updated.
     */
    public void pushEvent(Long userId, String eventName, Object payload) {
        WebSocketEvent event = WebSocketEvent.builder()
                .event(eventName)
                .payload(payload)
                .build();

        messagingTemplate.convertAndSendToUser(
                String.valueOf(userId),
                "/queue/notifications",
                event
        );
    }

    public PageResponse<ThongBaoResponse> getMyNotifications(Long userId, int page, int limit) {
        return PageResponse.from(thongBaoRepository
                .findByNguoiDungIdOrderByCreatedAtDesc(userId, PagingConstants.of(page, limit))
                .map(thongBaoMapper::toResponse));
    }

    public long countUnread(Long userId) {
        return thongBaoRepository.countByNguoiDungIdAndDaDoc(userId, false);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        thongBaoRepository.markAllAsRead(userId);
    }

    public List<ThongBaoResponse> getLatest(Long userId) {
        return thongBaoRepository
                .findByNguoiDungIdOrderByCreatedAtDesc(userId, PageRequest.of(0, 10))
                .getContent()
                .stream()
                .map(thongBaoMapper::toResponse)
                .toList();
    }
}