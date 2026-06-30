package com.baro.webnhac_api.module.baihat.repository;

import com.baro.webnhac_api.module.baihat.entity.LichSuNghe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LichSuNgheRepository extends JpaRepository<LichSuNghe, Long> {
    Page<LichSuNghe> findByNguoiDungIdOrderByCreatedAtDesc(Long nguoiDungId, Pageable pageable);
}