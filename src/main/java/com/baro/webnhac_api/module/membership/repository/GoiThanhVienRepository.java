package com.baro.webnhac_api.module.membership.repository;

import com.baro.webnhac_api.enums.GoiThanhVien;
import com.baro.webnhac_api.module.membership.entity.GoiThanhVienEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GoiThanhVienRepository extends JpaRepository<GoiThanhVienEntity, Long> {
    List<GoiThanhVienEntity> findByLaHoatDongTrue();
    Optional<GoiThanhVienEntity> findByTenGoi(GoiThanhVien tenGoi);
}