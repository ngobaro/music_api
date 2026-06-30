package com.baro.webnhac_api.module.baihat.repository;

import com.baro.webnhac_api.module.baihat.entity.YeuThichBaiHat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface YeuThichBaiHatRepository
        extends JpaRepository<YeuThichBaiHat, YeuThichBaiHat.YeuThichBaiHatId> {

    boolean existsByNguoiDungIdAndBaiHatId(Long nguoiDungId, Long baiHatId);

    void deleteByNguoiDungIdAndBaiHatId(Long nguoiDungId, Long baiHatId);

    @org.springframework.data.jpa.repository.Query("""
            SELECT y.baiHatId FROM YeuThichBaiHat y WHERE y.nguoiDungId = :nguoiDungId
            """)
    Page<Long> findBaiHatIdsByNguoiDungId(Long nguoiDungId, Pageable pageable);
}