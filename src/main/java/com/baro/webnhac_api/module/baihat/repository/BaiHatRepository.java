package com.baro.webnhac_api.module.baihat.repository;

import com.baro.webnhac_api.enums.TrangThaiDuyet;
import com.baro.webnhac_api.module.baihat.entity.BaiHat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BaiHatRepository extends JpaRepository<BaiHat, Long> {

    Page<BaiHat> findByTrangThai(TrangThaiDuyet trangThai, Pageable pageable);

    @Query("""
            SELECT b FROM BaiHat b
            WHERE b.trangThai = :trangThai
              AND (:search IS NULL OR :search = '' OR LOWER(b.tenBaiHat) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:theLoaiId IS NULL OR b.theLoai.id = :theLoaiId)
            """)
    Page<BaiHat> searchApprovedSongs(@Param("trangThai") TrangThaiDuyet trangThai,
                                     @Param("search") String search,
                                     @Param("theLoaiId") Long theLoaiId,
                                     Pageable pageable);

    List<BaiHat> findByAlbumIdAndTrangThai(Long albumId, TrangThaiDuyet trangThai);

    Page<BaiHat> findByNhacSiId(Long nhacSiId, Pageable pageable);
}