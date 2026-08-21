package com.baro.webnhac_api.module.theodoinhacsi.mapper;

import com.baro.webnhac_api.module.album.dto.AlbumResponse;
import com.baro.webnhac_api.module.album.mapper.AlbumMapper;
import com.baro.webnhac_api.module.baihat.dto.SongResponse;
import com.baro.webnhac_api.module.baihat.mapper.SongMapper;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistDashboardResponse;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistProfileResponse;
import com.baro.webnhac_api.module.theodoinhacsi.dto.ArtistSummaryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring", uses = {SongMapper.class, AlbumMapper.class})
public interface ArtistMapper {

    @Mapping(target = "id", source = "nhacSi.id")
    @Mapping(target = "hoTen", source = "nhacSi.hoTen")
    @Mapping(target = "anhDaiDien", source = "nhacSi.anhDaiDien")
    ArtistProfileResponse toProfileResponse(
            NguoiDung nhacSi,
            long soNguoiTheoDoi,
            long tongLuotNghe,
            List<SongResponse> baiHatNoiBat,
            List<SongResponse> baiHatGanDay,
            List<AlbumResponse> albums
    );

    @Mapping(target = "id", source = "nhacSi.id")
    @Mapping(target = "hoTen", source = "nhacSi.hoTen")
    @Mapping(target = "anhDaiDien", source = "nhacSi.anhDaiDien")
    ArtistSummaryResponse toSummaryResponse(
            NguoiDung nhacSi,
            long soNguoiTheoDoi,
            long tongLuotNghe
    );

    // toDashboardResponse không cần @Mapping vì tên param khớp field 1-1
    ArtistDashboardResponse toDashboardResponse(
            long soNguoiTheoDoi,
            long tongLuotNghe,
            long tongBaiHat,
            long baiHatChoDuyet,
            BigDecimal soDuVi,
            List<SongResponse> baiHatMoiNhat
    );
}
