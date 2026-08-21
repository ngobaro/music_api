package com.baro.webnhac_api.module.album.repository;

import com.baro.webnhac_api.enums.TrangThaiDuyet;
import com.baro.webnhac_api.module.album.entity.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlbumRepository extends JpaRepository<Album, Long> {

    Page<Album> findByTrangThai(TrangThaiDuyet trangThai, Pageable pageable);

    Page<Album> findByTrangThaiAndTenAlbumContainingIgnoreCase(
            TrangThaiDuyet trangThai, String tenAlbum, Pageable pageable);

    Page<Album> findByNhacSiId(Long nhacSiId, Pageable pageable);

    List<Album> findByNhacSiIdAndTrangThai(Long nhacSiId, TrangThaiDuyet trangThai);
}