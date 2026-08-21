package com.baro.webnhac_api.module.nguoidung.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.module.nguoidung.dto.UpdateRoleRequest;
import com.baro.webnhac_api.module.nguoidung.dto.UpdateStatusRequest;
import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;
import com.baro.webnhac_api.module.nguoidung.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    @GetMapping
    public ApiResponse<PageResponse<UserResponse>> getAllUsers(
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Role vaiTro
    ) {
        return ApiResponse.success(userService.getAllUsers(page, limit, search, vaiTro));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUserById(@PathVariable Long id) {
        return ApiResponse.success(userService.getUserById(id));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<UserResponse> updateStatus(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateStatusRequest request) {
        return ApiResponse.success("Cập nhật trạng thái thành công",
                userService.updateStatus(id, request.getLaHoatDong()));
    }

    @PatchMapping("/{id}/role")
    public ApiResponse<UserResponse> updateRole(@PathVariable Long id,
                                                @Valid @RequestBody UpdateRoleRequest request) {
        return ApiResponse.success("Cập nhật vai trò thành công",
                userService.updateRole(id, request.getVaiTro()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ApiResponse.success("Xóa tài khoản thành công", null);
    }
}
