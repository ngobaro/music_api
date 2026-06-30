package com.baro.webnhac_api.module.playlist.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReorderPlaylistRequest {

    /**
     * Danh sách baiHatId theo đúng thứ tự mới mong muốn.
     * VD: [5, 2, 8] nghĩa là bài 5 đứng đầu, bài 2 thứ 2, bài 8 thứ 3.
     */
    @NotEmpty(message = "Danh sách bài hát không được để trống")
    private List<Long> baiHatIds;
}