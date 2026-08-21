package com.baro.webnhac_api.module.thongbao.repository;

import com.baro.webnhac_api.module.thongbao.entity.ThongBao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Long> {

    Page<ThongBao> findByNguoiDungIdOrderByCreatedAtDesc(Long nguoiDungId, Pageable pageable);

    long countByNguoiDungIdAndDaDoc(Long nguoiDungId, Boolean daDoc);

    @Modifying
    @Query("UPDATE ThongBao t SET t.daDoc = true WHERE t.nguoiDung.id = :nguoiDungId AND t.daDoc = false")
    void markAllAsRead(Long nguoiDungId);
}