package com.baro.webnhac_api.module.cauhinhhethong.repository;

import com.baro.webnhac_api.module.cauhinhhethong.entity.CauHinhHeThong;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CauHinhHeThongRepository extends JpaRepository<CauHinhHeThong, Long> {
    Optional<CauHinhHeThong> findByMaCauHinh(String maCauHinh);
}