package com.baro.webnhac_api.module.binhluan.repository;

import com.baro.webnhac_api.module.binhluan.entity.BinhLuan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BinhLuanRepository extends JpaRepository<BinhLuan, Long> {

    Page<BinhLuan> findByBaiHatIdAndTrangThaiOrderByCreatedAtAsc(
            Long baiHatId, BinhLuan.TrangThaiBinhLuan trangThai, Pageable pageable);

    Page<BinhLuan> findByAlbumIdAndTrangThaiOrderByCreatedAtAsc(
            Long albumId, BinhLuan.TrangThaiBinhLuan trangThai, Pageable pageable);
}