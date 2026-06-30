package com.baro.webnhac_api.module.playlist.repository;

import com.baro.webnhac_api.module.playlist.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    List<Playlist> findByNguoiDungIdOrderByCreatedAtDesc(Long nguoiDungId);
}