package com.baro.webnhac_api.module.nguoidung.controller;

import com.baro.webnhac_api.common.appwrite.AppwriteFileService;
import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.nguoidung.dto.UpdateProfileRequest;
import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.nguoidung.mapper.UserMapper;
import com.baro.webnhac_api.module.nguoidung.repository.NguoiDungRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Endpoint cho chính user đang đăng nhập tự thao tác trên hồ sơ của mình,
 * tách riêng khỏi UserController (controller đó chỉ dành cho Admin quản lý user khác,
 * vì có @PreAuthorize("hasRole('ADMIN')") ở cấp class).
 */
@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class MeController {

    private final NguoiDungRepository nguoiDungRepository;
    private final UserMapper userMapper;
    private final AppwriteFileService appwriteFileService;

    @GetMapping
    public ApiResponse<UserResponse> getMe(@AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success(userMapper.toUserResponse(currentUser));
    }

    /**
     * Tự cập nhật họ tên + tiểu sử của chính mình.
     */
    @PatchMapping
    public ApiResponse<UserResponse> updateMe(@Valid @RequestBody UpdateProfileRequest request,
                                              @AuthenticationPrincipal NguoiDung currentUser) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(currentUser.getId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        nguoiDung.setHoTen(request.getHoTen());
        nguoiDung.setTieuSu(request.getTieuSu());
        nguoiDungRepository.save(nguoiDung);

        return ApiResponse.success("Cập nhật hồ sơ thành công", userMapper.toUserResponse(nguoiDung));
    }

    /**
     * Tải ảnh đại diện mới. Nếu đã có ảnh cũ (do chính app upload qua Appwrite)
     * thì xóa ảnh cũ trước khi lưu ảnh mới.
     * Postman: Body -> form-data, key "avatar", type File.
     */
    @PatchMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UserResponse> updateAvatar(
            @RequestPart("avatar") MultipartFile avatar,
            @AuthenticationPrincipal NguoiDung currentUser) {

        if (avatar == null || avatar.isEmpty()) {
            throw new AppException(ErrorCode.VALIDATION_ERROR, "Vui lòng chọn ảnh đại diện");
        }

        NguoiDung nguoiDung = nguoiDungRepository.findById(currentUser.getId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        String oldAvatarUrl = nguoiDung.getAnhDaiDien();

        AppwriteFileService.UploadResult uploaded = appwriteFileService.uploadFile(avatar);
        nguoiDung.setAnhDaiDien(uploaded.fileUrl());
        nguoiDungRepository.save(nguoiDung);

        // Chỉ xóa ảnh cũ nếu nó cũng là file được lưu trên chính Appwrite bucket của app
        // (tránh xóa nhầm nếu ảnh cũ là link ngoài, ví dụ ảnh từ Google login)
        if (StringUtils.hasText(oldAvatarUrl) && oldAvatarUrl.contains("/storage/buckets/")) {
            try {
                String oldFileId = oldAvatarUrl.substring(
                        oldAvatarUrl.indexOf("/files/") + "/files/".length(),
                        oldAvatarUrl.indexOf("/view"));
                appwriteFileService.deleteFile(oldFileId);
            } catch (Exception ignored) {
                // không làm fail request chính nếu xóa ảnh cũ thất bại
            }
        }

        return ApiResponse.success("Cập nhật ảnh đại diện thành công", userMapper.toUserResponse(nguoiDung));
    }
}
