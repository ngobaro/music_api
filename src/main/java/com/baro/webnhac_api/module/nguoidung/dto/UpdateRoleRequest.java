package com.baro.webnhac_api.module.nguoidung.dto;

import com.baro.webnhac_api.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRoleRequest {

    @NotNull(message = "vaiTro không được để trống")
    private Role vaiTro;
}