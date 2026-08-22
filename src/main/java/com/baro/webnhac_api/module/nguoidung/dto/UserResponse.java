package com.baro.webnhac_api.module.nguoidung.dto;

import com.baro.webnhac_api.enums.GoiThanhVien;
import com.baro.webnhac_api.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long id;
    private String hoTen;
    private String email;
    private String soDienThoai;
    private String anhDaiDien;
    private String tieuSu;
    private Role vaiTro;
    private GoiThanhVien goiThanhVien;
    private LocalDateTime ngayHetHanGoi;
    private Boolean laHoatDong;
    private Boolean daXacThuc;
    private LocalDateTime createdAt;
}