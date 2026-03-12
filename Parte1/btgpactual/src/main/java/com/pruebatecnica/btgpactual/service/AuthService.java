package com.pruebatecnica.btgpactual.service;

import com.pruebatecnica.btgpactual.dto.request.LoginRequest;
import com.pruebatecnica.btgpactual.dto.request.RegisterRequest;
import com.pruebatecnica.btgpactual.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
