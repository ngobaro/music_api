package com.baro.webnhac_api.module.nguoidung.service.impl;

import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.enums.Role;
import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.nguoidung.dto.UserResponse;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import com.baro.webnhac_api.module.nguoidung.mapper.UserMapper;
import com.baro.webnhac_api.module.nguoidung.repository.NguoiDungRepository;
import com.baro.webnhac_api.module.nguoidung.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final NguoiDungRepository nguoiDungRepository;
    private final UserMapper userMapper;

    @Override
    public PageResponse<UserResponse> getAllUsers(int page, int limit, String search, Role vaiTro) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit);
        Page<NguoiDung> userPage = nguoiDungRepository.searchUsers(search, vaiTro, pageable);
        Page<UserResponse> responsePage = userPage.map(userMapper::toUserResponse);
        return PageResponse.from(responsePage);
    }

    @Override
    public UserResponse getUserById(Long id) {
        NguoiDung nguoiDung = findUserOrThrow(id);
        return userMapper.toUserResponse(nguoiDung);
    }

    @Override
    public UserResponse updateStatus(Long id, Boolean laHoatDong) {
        NguoiDung nguoiDung = findUserOrThrow(id);
        nguoiDung.setLaHoatDong(laHoatDong);
        nguoiDungRepository.save(nguoiDung);
        return userMapper.toUserResponse(nguoiDung);
    }

    @Override
    public UserResponse updateRole(Long id, Role vaiTro) {
        NguoiDung nguoiDung = findUserOrThrow(id);
        nguoiDung.setVaiTro(vaiTro);
        nguoiDungRepository.save(nguoiDung);
        return userMapper.toUserResponse(nguoiDung);
    }

    @Override
    public void deleteUser(Long id) {
        NguoiDung nguoiDung = findUserOrThrow(id);
        nguoiDungRepository.delete(nguoiDung);
    }

    private NguoiDung findUserOrThrow(Long id) {
        return nguoiDungRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }
}