package com.baro.webnhac_api.module.baihat.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "yeu_thich_bai_hat")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(YeuThichBaiHat.YeuThichBaiHatId.class)
public class YeuThichBaiHat {

    @Id
    @Column(name = "nguoi_dung_id")
    private Long nguoiDungId;

    @Id
    @Column(name = "bai_hat_id")
    private Long baiHatId;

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
    public static class YeuThichBaiHatId implements Serializable {
        private Long nguoiDungId;
        private Long baiHatId;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof YeuThichBaiHatId that)) return false;
            return Objects.equals(nguoiDungId, that.nguoiDungId) && Objects.equals(baiHatId, that.baiHatId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(nguoiDungId, baiHatId);
        }
    }
}