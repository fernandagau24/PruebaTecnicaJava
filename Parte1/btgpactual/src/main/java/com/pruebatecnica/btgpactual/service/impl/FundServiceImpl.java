package com.pruebatecnica.btgpactual.service.impl;

import com.pruebatecnica.btgpactual.dto.response.FundResponse;
import com.pruebatecnica.btgpactual.model.Fund;
import com.pruebatecnica.btgpactual.repository.FundRepository;
import com.pruebatecnica.btgpactual.service.FundService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FundServiceImpl implements FundService {

    private final FundRepository fundRepository;

    @Override
    public List<FundResponse> getAllFunds() {
        return fundRepository.findAll().stream()
                .map(this::toFundResponse)
                .toList();
    }

    private FundResponse toFundResponse(Fund fund) {
        return new FundResponse(
                fund.getId(),
                fund.getName(),
                fund.getMinimumAmount(),
                fund.getCategory()
        );
    }
}
