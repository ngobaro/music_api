package com.baro.webnhac_api.module.wallet.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "giao_dich_vi")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GiaoDichVi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vi_nhac_si_id", nullable = false)
    private ViNhacSi viNhacSi;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_giao_dich", nullable = false)
    private LoaiGiaoDich loaiGiaoDich;

    @Column(name = "so_tien", nullable = false, precision = 14, scale = 2)
    private BigDecimal soTien;

    @Column(name = "bai_hat_id")
    private Long baiHatId;

    @Column(name = "mo_ta", length = 255)
    private String moTa;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum LoaiGiaoDich {
        CONG_TIEN_VIEW,
        RUT_TIEN,
        DIEU_CHINH
    }
}