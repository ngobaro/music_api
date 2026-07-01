package com.baro.webnhac_api.module.baocaovipham.repository;

import com.baro.webnhac_api.module.baocaovipham.entity.BaoCaoViPham;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BaoCaoViPhamRepository extends JpaRepository<BaoCaoViPham, Long> {
    Page<BaoCaoViPham> findByTrangThai(BaoCaoViPham.TrangThaiBaoCao trangThai, Pageable pageable);
}