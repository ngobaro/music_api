package com.baro.webnhac_api.module.membership.service;

import com.baro.webnhac_api.module.membership.dto.MembershipPlanResponse;
import com.baro.webnhac_api.module.membership.dto.UpdatePlanRequest;

import java.util.List;

public interface MembershipPlanService {
    List<MembershipPlanResponse> getAll();
    MembershipPlanResponse update(Long id, UpdatePlanRequest request);
}