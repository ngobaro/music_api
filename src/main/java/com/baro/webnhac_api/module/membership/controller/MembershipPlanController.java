package com.baro.webnhac_api.module.membership.controller;

import com.baro.webnhac_api.common.dto.ApiResponse;
import com.baro.webnhac_api.module.membership.dto.MembershipPlanResponse;
import com.baro.webnhac_api.module.membership.dto.UpdatePlanRequest;
import com.baro.webnhac_api.module.membership.service.MembershipPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/membership-plans")
@RequiredArgsConstructor
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    @GetMapping
    public ApiResponse<List<MembershipPlanResponse>> getAll() {
        return ApiResponse.success(membershipPlanService.getAll());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MembershipPlanResponse> update(@PathVariable Long id,
                                                      @RequestBody UpdatePlanRequest request) {
        return ApiResponse.success("Cập nhật gói thành công", membershipPlanService.update(id, request));
    }
}