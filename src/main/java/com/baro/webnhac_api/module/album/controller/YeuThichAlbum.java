package com.baro.webnhac_api.module.album.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "yeu_thich_album")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(YeuThichAlbum.YeuThichAlbumId.class)
public class YeuThichAlbum {

    @Id
    @Column(name = "nguoi_dung_id")
    private Long nguoiDungId;

    @Id
    @Column(name = "album_id")
    private Long albumId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class YeuThichAlbumId implements Serializable {
        private Long nguoiDungId;
        private Long albumId;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof YeuThichAlbumId that)) return false;
            return Objects.equals(nguoiDungId, that.nguoiDungId) && Objects.equals(albumId, that.albumId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(nguoiDungId, albumId);
        }
    }
}