package com.baro.webnhac_api.module.baihat.entity;

import com.baro.webnhac_api.enums.TrangThaiDuyet;
import com.baro.webnhac_api.module.album.entity.Album;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.theloai.entity.TheLoai;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bai_hat")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaiHat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_bai_hat", nullable = false, length = 200)
    private String tenBaiHat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nhac_si_id", nullable = false)
    private NguoiDung nhacSi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "album_id")
    private Album album;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "the_loai_id")
    private TheLoai theLoai;

    @Column(name = "file_audio_id", nullable = false, length = 150)
    private String fileAudioId;

    @Column(name = "file_audio_url", nullable = false, length = 500)
    private String fileAudioUrl;

    @Column(name = "anh_cover_id", length = 150)
    private String anhCoverId;

    @Column(name = "anh_cover_url", length = 500)
    private String anhCoverUrl;

    @Column(name = "loi_bai_hat", columnDefinition = "TEXT")
    private String loiBaiHat;

    @Column(name = "thoi_luong_giay")
    private Integer thoiLuongGiay;

    @Column(name = "luot_nghe", nullable = false)
    @Builder.Default
    private Long luotNghe = 0L;

    @Column(name = "luot_thich", nullable = false)
    @Builder.Default
    private Long luotThich = 0L;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    @Builder.Default
    private TrangThaiDuyet trangThai = TrangThaiDuyet.CHO_DUYET;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_duyet_id")
    private NguoiDung nguoiDuyet;

    @Column(name = "ly_do_tu_choi", length = 500)
    private String lyDoTuChoi;

    @Column(name = "ngay_phat_hanh")
    private LocalDate ngayPhatHanh;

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