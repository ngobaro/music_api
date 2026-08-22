package com.baro.webnhac_api.module.thongbao.entity;

import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "thong_bao")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThongBao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_dung_id", nullable = false)
    private NguoiDung nguoiDung;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai", nullable = false)
    private LoaiThongBao loai;

    @Column(name = "noi_dung", nullable = false, length = 500)
    private String noiDung;

    @Column(name = "da_doc", nullable = false)
    @Builder.Default
    private Boolean daDoc = false;

    @Column(name = "lien_quan_id")
    private Long lienQuanId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum LoaiThongBao {
        DUYET_BAI_HAT,
        TU_CHOI_BAI_HAT,
        BINH_LUAN_MOI,
        HE_THONG,
        // ===== Thông báo cho Staff/Admin khi có nội dung mới cần duyệt =====
        BAI_HAT_CHO_DUYET,
        ALBUM_CHO_DUYET,
        BAO_CAO_MOI,
        YEU_CAU_NHAC_SI_MOI
    }
}