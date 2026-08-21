package com.baro.webnhac_api.module.nguoidung.service;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;

public interface UserService {

    PageResponse<UserResponse> getAllUsers(int page, int limit, String search, Role vaiTro);

    UserResponse getUserById(Long id);

    UserResponse updateStatus(Long id, Boolean laHoatDong);

    UserResponse updateRole(Long id, Role vaiTro);

    void deleteUser(Long id);
}
