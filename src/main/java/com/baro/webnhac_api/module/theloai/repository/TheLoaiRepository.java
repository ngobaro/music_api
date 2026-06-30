package com.baro.webnhac_api.module.theloai.repository;

import com.baro.webnhac_api.module.theloai.entity.TheLoai;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TheLoaiRepository extends JpaRepository<TheLoai, Long> {
    boolean existsByTenTheLoai(String tenTheLoai);
}