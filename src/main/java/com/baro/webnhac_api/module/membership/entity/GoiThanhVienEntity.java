package com.baro.webnhac_api.module.membership.entity;

import com.baro.webnhac_api.enums.GoiThanhVien;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "goi_thanh_vien")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoiThanhVienEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "ten_goi", nullable = false, unique = true)
    private GoiThanhVien tenGoi;

    @Column(name = "gia", nullable = false)
    private Long gia;

    @Column(name = "thoi_han_ngay", nullable = false)
    private Integer thoiHanNgay;

    @Column(name = "bitrate_toi_da", nullable = false, length = 20)
    private String bitrateToidDa;

    @Column(name = "co_quang_cao", nullable = false)
    private Boolean coQuangCao;

    @Column(name = "gioi_han_download")
    private Integer gioiHanDownload;

    @Column(name = "mo_ta", columnDefinition = "TEXT")
    private String moTa;

    @Column(name = "la_hoat_dong", nullable = false)
    @Builder.Default
    private Boolean laHoatDong = true;
}