package com.baro.webnhac_api.module.payment.entity;

import com.baro.webnhac_api.module.membership.entity.GoiThanhVienEntity;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "giao_dich_thanh_toan")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GiaoDichThanhToan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_dung_id", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "goi_thanh_vien_id", nullable = false)
    private GoiThanhVienEntity goiThanhVien;

    @Column(name = "ma_giao_dich", nullable = false, unique = true, length = 100)
    private String maGiaoDich;

    @Column(name = "ma_giao_dich_vnpay", length = 100)
    private String maGiaoDichVnpay;

    @Column(name = "so_tien", nullable = false)
    private Long soTien;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    @Builder.Default
    private TrangThaiThanhToan trangThai = TrangThaiThanhToan.CHO_THANH_TOAN;

    @Column(name = "noi_dung_phan_hoi", length = 255)
    private String noiDungPhanHoi;

    @Column(name = "ngay_thanh_toan")
    private LocalDateTime ngayThanhToan;

    @Column(name = "ngay_bat_dau_goi")
    private LocalDateTime ngayBatDauGoi;

    @Column(name = "ngay_ket_thuc_goi")
    private LocalDateTime ngayKetThucGoi;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum TrangThaiThanhToan {
        CHO_THANH_TOAN,
        THANH_CONG,
        THAT_BAI,
        HUY
    }
}