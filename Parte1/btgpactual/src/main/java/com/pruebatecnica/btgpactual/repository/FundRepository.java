package com.pruebatecnica.btgpactual.repository;

import com.pruebatecnica.btgpactual.model.Fund;

import java.util.List;
import java.util.Optional;

public interface FundRepository {

    Optional<Fund> findById(String fundId);

    List<Fund> findAll();
}
