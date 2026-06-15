package com.itzhong.server.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itzhong.model.vo.UserInfoVo;

public interface UserInfoMapper extends BaseMapper<UserInfoVo> {

    UserInfoVo getUserInfo(Long id);
}
