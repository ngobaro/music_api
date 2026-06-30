package com.baro.webnhac_api.module.wallet.entity;

import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vi_nhac_si")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ViNhacSi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nhac_si_id", nullable = false, unique = true)
    private NguoiDung nhacSi;

    @Column(name = "so_du", nullable = false, precision = 14, scale = 2)
    @Builder.Default
    private BigDecimal soDu = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}