package com.baro.webnhac_api.module.playlist.entity;

import com.baro.webnhac_api.module.baihat.entity.BaiHat;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "playlist_bai_hat")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistBaiHat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "playlist_id", nullable = false)
    private Playlist playlist;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bai_hat_id", nullable = false)
    private BaiHat baiHat;

    @Column(name = "thu_tu", nullable = false)
    @Builder.Default
    private Integer thuTu = 0;

    @Column(name = "ngay_them", nullable = false, updatable = false)
    private LocalDateTime ngayThem;

    @PrePersist
    protected void onCreate() {
        ngayThem = LocalDateTime.now();
    }
}