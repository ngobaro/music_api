package com.baro.webnhac_api.module.baocaovipham.entity;

import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "bao_cao_vi_pham")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaoCaoViPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_bao_cao_id", nullable = false)
    private NguoiDung nguoiBaoCao;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai_doi_tuong", nullable = false)
    private LoaiDoiTuong loaiDoiTuong;

    @Column(name = "doi_tuong_id", nullable = false)
    private Long doiTuongId;

    @Column(name = "ly_do", nullable = false, length = 500)
    private String lyDo;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    @Builder.Default
    private TrangThaiBaoCao trangThai = TrangThaiBaoCao.CHO_XU_LY;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_xu_ly_id")
    private NguoiDung nguoiXuLy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum LoaiDoiTuong {
        BINH_LUAN,
        BAI_HAT,
        ALBUM
    }

    public enum TrangThaiBaoCao {
        CHO_XU_LY,
        DA_XU_LY,
        BO_QUA
    }
}