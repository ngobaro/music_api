package com.baro.webnhac_api.module.baihat.entity;

import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "lich_su_nghe")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LichSuNghe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_dung_id", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bai_hat_id", nullable = false)
    private BaiHat baiHat;

    @Column(name = "thoi_gian_nghe_giay")
    private Integer thoiGianNgheGiay;

    @Column(name = "da_tinh_view", nullable = false)
    @Builder.Default
    private Boolean daTinhView = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}