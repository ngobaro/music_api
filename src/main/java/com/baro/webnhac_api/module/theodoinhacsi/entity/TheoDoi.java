package com.baro.webnhac_api.module.theodoinhacsi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "theo_doi_nhac_si")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(TheoDoi.TheoDoiId.class)
public class TheoDoi {

    @Id
    @Column(name = "nguoi_dung_id")
    private Long nguoiDungId;

    @Id
    @Column(name = "nhac_si_id")
    private Long nhacSiId;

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
    public static class TheoDoiId implements Serializable {
        private Long nguoiDungId;
        private Long nhacSiId;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TheoDoiId that)) return false;
            return Objects.equals(nguoiDungId, that.nguoiDungId) && Objects.equals(nhacSiId, that.nhacSiId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(nguoiDungId, nhacSiId);
        }
    }
}