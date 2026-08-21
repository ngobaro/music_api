package com.baro.webnhac_api.module.album.repository;

import com.baro.webnhac_api.module.album.entity.YeuThichAlbum;
import org.springframework.data.jpa.repository.JpaRepository;

public interface YeuThichAlbumRepository extends JpaRepository<YeuThichAlbum, YeuThichAlbum.YeuThichAlbumId> {
    boolean existsByNguoiDungIdAndAlbumId(Long nguoiDungId, Long albumId);
    void deleteByNguoiDungIdAndAlbumId(Long nguoiDungId, Long albumId);
}