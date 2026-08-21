package com.baro.webnhac_api.module.theodoinhacsi.repository;

import com.baro.webnhac_api.module.theodoinhacsi.entity.TheoDoi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TheoDoiRepository extends JpaRepository<TheoDoi, TheoDoi.TheoDoiId> {
    boolean existsByNguoiDungIdAndNhacSiId(Long nguoiDungId, Long nhacSiId);
    void deleteByNguoiDungIdAndNhacSiId(Long nguoiDungId, Long nhacSiId);
    long countByNhacSiId(Long nhacSiId);
}