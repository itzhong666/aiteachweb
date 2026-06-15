package com.itzhong.server.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.dto.PassWordDto;
import com.itzhong.model.dto.UserInfoDto;
import com.itzhong.model.vo.UserInfoVo;

public interface UserInfoService extends IService<UserInfoVo>{
    <T extends UserInfoVo> T  getUserInfo();

    <T extends UserInfoDto> void updateUserInfo(T userInfoDto);

    void resetPassword(PassWordDto passWordDto);
}
