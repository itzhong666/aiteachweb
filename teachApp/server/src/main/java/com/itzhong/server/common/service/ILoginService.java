package com.itzhong.server.common.service;

import com.itzhong.model.vo.CaptchaVo;
import com.itzhong.model.vo.LoginVo;

public interface ILoginService {

    CaptchaVo getCaptcha();

    String login(LoginVo loginVo);

    String loginByPhone(LoginVo loginVo);
}
