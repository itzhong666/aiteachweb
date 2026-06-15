package com.itzhong.server.common.service;

public interface SmsService {

    void sendCode(String phone, String code);
}
