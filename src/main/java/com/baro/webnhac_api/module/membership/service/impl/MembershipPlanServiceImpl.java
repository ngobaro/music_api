package com.baro.webnhac_api.module.membership.service.impl;

import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.membership.dto.MembershipPlanResponse;
import com.baro.webnhac_api.module.membership.dto.UpdatePlanRequest;
import com.baro.webnhac_api.module.membership.entity.GoiThanhVienEntity;
import com.baro.webnhac_api.module.membership.mapper.MembershipPlanMapper;
import com.baro.webnhac_api.module.membership.repository.GoiThanhVienRepository;
import com.baro.webnhac_api.module.membership.service.MembershipPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final GoiThanhVienRepository goiThanhVienRepository;
    private final MembershipPlanMapper mapper;

    @Override
    public List<MembershipPlanResponse> getAll() {
        return goiThanhVienRepository.findByLaHoatDongTrue()
                .stream().map(mapper::toResponse).toList();
    }

    @Override
    public MembershipPlanResponse update(Long id, UpdatePlanRequest request) {
        GoiThanhVienEntity goi = goiThanhVienRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PLAN_NOT_FOUND));

        if (request.getGia() != null) goi.setGia(request.getGia());
        if (request.getBitrateToidDa() != null) goi.setBitrateToidDa(request.getBitrateToidDa());
        if (request.getCoQuangCao() != null) goi.setCoQuangCao(request.getCoQuangCao());
        if (request.getGioiHanDownload() != null) goi.setGioiHanDownload(request.getGioiHanDownload());
        if (request.getMoTa() != null) goi.setMoTa(request.getMoTa());
        if (request.getLaHoatDong() != null) goi.setLaHoatDong(request.getLaHoatDong());

        return mapper.toResponse(goiThanhVienRepository.save(goi));
    }
}