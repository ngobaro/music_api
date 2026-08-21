package com.baro.webnhac_api.module.cauhinhhethong.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "cau_hinh_he_thong")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CauHinhHeThong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_cau_hinh", nullable = false, unique = true, length = 100)
    private String maCauHinh;

    @Column(name = "gia_tri", nullable = false, length = 255)
    private String giaTri;

    @Column(name = "mo_ta", length = 255)
    private String moTa;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}