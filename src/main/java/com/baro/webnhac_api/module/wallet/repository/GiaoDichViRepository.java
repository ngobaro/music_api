package com.baro.webnhac_api.module.wallet.repository;

import com.baro.webnhac_api.module.wallet.entity.GiaoDichVi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiaoDichViRepository extends JpaRepository<GiaoDichVi, Long> {
    Page<GiaoDichVi> findByViNhacSiIdOrderByCreatedAtDesc(Long viNhacSiId, Pageable pageable);
}