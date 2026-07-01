package com.baro.webnhac_api.module.binhluan.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentRequest {

    @NotBlank(message = "Nội dung bình luận không được để trống")
    private String noiDung;

    private Long baiHatId;
    private Long albumId;
    private Long binhLuanChaId; // null nếu là comment gốc, có giá trị nếu là reply

    @AssertTrue(message = "Phải truyền đúng 1 trong 2: baiHatId hoặc albumId")
    private boolean isValidTarget() {
        return (baiHatId != null) ^ (albumId != null); // XOR: bắt buộc đúng 1 cái có giá trị
    }
}