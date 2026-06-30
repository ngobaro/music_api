package com.baro.webnhac_api.module.wallet.repository;

import com.baro.webnhac_api.module.wallet.entity.ViNhacSi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ViNhacSiRepository extends JpaRepository<ViNhacSi, Long> {
    Optional<ViNhacSi> findByNhacSiId(Long nhacSiId);
    boolean existsByNhacSiId(Long nhacSiId);
}