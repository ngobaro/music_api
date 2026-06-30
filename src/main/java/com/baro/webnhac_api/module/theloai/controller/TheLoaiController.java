package com.baro.webnhac_api.module.theloai.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.module.theloai.dto.TheLoaiRequest;
import com.baro.webnhac_api.module.theloai.dto.TheLoaiResponse;
import com.baro.webnhac_api.module.theloai.service.TheLoaiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/genres")
@RequiredArgsConstructor
public class TheLoaiController {

    private final TheLoaiService theLoaiService;

    @GetMapping
    public ApiResponse<List<TheLoaiResponse>> getAll() {
        return ApiResponse.success(theLoaiService.getAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<TheLoaiResponse> create(@Valid @RequestBody TheLoaiRequest request) {
        return ApiResponse.success("Tạo thể loại thành công", theLoaiService.create(request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<TheLoaiResponse> update(@PathVariable Long id, @Valid @RequestBody TheLoaiRequest request) {
        return ApiResponse.success("Cập nhật thành công", theLoaiService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        theLoaiService.delete(id);
        return ApiResponse.success("Xóa thành công", null);
    }
}