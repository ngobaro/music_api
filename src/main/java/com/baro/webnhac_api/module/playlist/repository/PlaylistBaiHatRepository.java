package com.baro.webnhac_api.module.playlist.repository;

import com.baro.webnhac_api.module.playlist.entity.PlaylistBaiHat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlaylistBaiHatRepository extends JpaRepository<PlaylistBaiHat, Long> {

    List<PlaylistBaiHat> findByPlaylistIdOrderByThuTuAsc(Long playlistId);

    Optional<PlaylistBaiHat> findByPlaylistIdAndBaiHatId(Long playlistId, Long baiHatId);

    boolean existsByPlaylistIdAndBaiHatId(Long playlistId, Long baiHatId);

    long countByPlaylistId(Long playlistId);

    void deleteByPlaylistIdAndBaiHatId(Long playlistId, Long baiHatId);
}