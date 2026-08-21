package com.baro.webnhac_api.module.binhluan.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.common.dto.PageResponse;
import com.baro.webnhac_api.common.paging.PagingConstants;
import com.baro.webnhac_api.module.binhluan.dto.CommentRequest;
import com.baro.webnhac_api.module.binhluan.dto.CommentResponse;
import com.baro.webnhac_api.module.binhluan.service.CommentService;
import com.baro.webnhac_api.module.nguoidung.entity.NguoiDung;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public ApiResponse<PageResponse<CommentResponse>> getComments(
            @RequestParam(required = false) Long songId,
            @RequestParam(required = false) Long albumId,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = PagingConstants.DEFAULT_LIMIT) int limit
    ) {
        return ApiResponse.success(commentService.getComments(songId, albumId, page, limit));
    }

    @PostMapping
    public ApiResponse<CommentResponse> create(@Valid @RequestBody CommentRequest request,
                                               @AuthenticationPrincipal NguoiDung currentUser) {
        return ApiResponse.success("Bình luận thành công", commentService.create(request, currentUser));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, @AuthenticationPrincipal NguoiDung currentUser) {
        commentService.delete(id, currentUser);
        return ApiResponse.success("Xóa bình luận thành công", null);
    }
}