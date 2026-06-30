package com.baro.webnhac_api.module.theloai.service.impl;

import com.baro.webnhac_api.exception.AppException;
import com.baro.webnhac_api.exception.ErrorCode;
import com.baro.webnhac_api.module.theloai.dto.TheLoaiRequest;
import com.baro.webnhac_api.module.theloai.dto.TheLoaiResponse;
import com.baro.webnhac_api.module.theloai.entity.TheLoai;
import com.baro.webnhac_api.module.theloai.mapper.TheLoaiMapper;
import com.baro.webnhac_api.module.theloai.repository.TheLoaiRepository;
import com.baro.webnhac_api.module.theloai.service.TheLoaiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TheLoaiServiceImpl implements TheLoaiService {

    private final TheLoaiRepository theLoaiRepository;
    private final TheLoaiMapper theLoaiMapper;

    @Override
    public List<TheLoaiResponse> getAll() {
        return theLoaiRepository.findAll().stream()
                .map(theLoaiMapper::toResponse)
                .toList();
    }

    @Override
    public TheLoaiResponse create(TheLoaiRequest request) {
        if (theLoaiRepository.existsByTenTheLoai(request.getTenTheLoai())) {
            throw new AppException(ErrorCode.THE_LOAI_ALREADY_EXISTS);
        }

        TheLoai theLoai = TheLoai.builder()
                .tenTheLoai(request.getTenTheLoai())
                .anhDaiDien(request.getAnhDaiDien())
                .build();

        return theLoaiMapper.toResponse(theLoaiRepository.save(theLoai));
    }

    @Override
    public TheLoaiResponse update(Long id, TheLoaiRequest request) {
        TheLoai theLoai = theLoaiRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.THE_LOAI_NOT_FOUND));

        theLoai.setTenTheLoai(request.getTenTheLoai());
        theLoai.setAnhDaiDien(request.getAnhDaiDien());

        return theLoaiMapper.toResponse(theLoaiRepository.save(theLoai));
    }

    @Override
    public void delete(Long id) {
        if (!theLoaiRepository.existsById(id)) {
            throw new AppException(ErrorCode.THE_LOAI_NOT_FOUND);
        }
        theLoaiRepository.deleteById(id);
    }
}