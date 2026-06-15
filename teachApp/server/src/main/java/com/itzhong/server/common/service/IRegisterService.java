package com.itzhong.server.common.service;

import com.itzhong.model.dto.RegisterDto;

public interface IRegisterService {
    void register(RegisterDto user);

    void getSMSCode(String phone);
}
