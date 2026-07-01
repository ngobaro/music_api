package com.baro.webnhac_api.module.binhluan.repository;

import com.baro.webnhac_api.module.binhluan.entity.BinhLuan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BinhLuanRepository extends JpaRepository<BinhLuan, Long> {

    List<BinhLuan> findByBaiHatIdAndTrangThaiOrderByCreatedAtAsc(
            Long baiHatId, BinhLuan.TrangThaiBinhLuan trangThai);

    List<BinhLuan> findByAlbumIdAndTrangThaiOrderByCreatedAtAsc(
            Long albumId, BinhLuan.TrangThaiBinhLuan trangThai);
}