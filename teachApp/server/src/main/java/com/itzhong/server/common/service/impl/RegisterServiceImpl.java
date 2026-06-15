package com.itzhong.server.common.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.common.constant.RedisConstant;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.common.utils.VerifyCodeUtil;
import com.itzhong.model.dto.RegisterDto;
import com.itzhong.model.entity.User;
import com.itzhong.model.enums.BaseStatus;
import com.itzhong.model.enums.GenderEnum;
import com.itzhong.server.common.service.IRegisterService;
import com.itzhong.server.common.service.IUserService;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

import static com.itzhong.common.constant.RedisConstant.LOGIN_CODE_PREFIX;
import static com.itzhong.common.result.ResultCodeEnum.LOGIN_PHONE_EMPTY;

@Service
public class RegisterServiceImpl implements IRegisterService{

    @Autowired
    private IUserService userService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void register(RegisterDto registerDto) {
        // 检查注册码是否有效，如果无效则抛出异常
        /*if (!checkCode(registerDto)){
            throw new TeachException(ResultCodeEnum.LOGIN_CODE_ERROR);
        }*/
// 检查两次输入的密码是否一致，如果不一致则抛出异常
        if (!registerDto.getPasswordHash().equals(registerDto.getRePasswordHash())){
            throw new TeachException(ResultCodeEnum.PASSWORD_NOT_SAME);
        }
// 检查密码长度是否符合要求（6-16字符），如果不符合则抛出异常
        if(!StringUtils.hasText(registerDto.getPasswordHash()) || registerDto.getPasswordHash().length()<6 || registerDto.getPasswordHash().length()>16){
            throw new TeachException(ResultCodeEnum.PASSWORD_LENGTH_ERROR);
        }
// 检查用户角色是否有效，如果无效则抛出异常
        if(registerDto.getRoleId()==null || registerDto.getRoleId().getCode()==0 || registerDto.getRoleId().getCode() > 2 ){
            throw new TeachException(ResultCodeEnum.ROLE_NOT_EXIST);
        }
// 检查手机号是否已注册，如果已注册则抛出异常
        if (userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, registerDto.getPhone())) != null){
            throw new TeachException(ResultCodeEnum.ACCOUNT_EXIST_ERROR);
        }
// 对密码进行MD5加密处理
        registerDto.setPasswordHash(DigestUtils.md5Hex(registerDto.getPasswordHash()));
// 将注册信息转换为User对象
        User user = BeanUtil.copyProperties(registerDto, User.class);
// 设置默认性别为未知
        user.setGenderId(GenderEnum.UNKNOWN);
// 设置用户状态为激活
        user.setStatusId(BaseStatus.ACTIVE);
// 保存用户信息到数据库
        userService.save(user);
    }

    @Override
    public void getSMSCode(String phone) {
        //1.检查手机号是否为空
        if (!StringUtils.hasText(phone)) {
            throw new TeachException(LOGIN_PHONE_EMPTY);
        }
        //2.检查redis是否有验证码
        if (stringRedisTemplate.hasKey(LOGIN_CODE_PREFIX + phone)) {
            //若存在，检查其时间
            Long expire = stringRedisTemplate.getExpire(LOGIN_CODE_PREFIX + phone);
            if (RedisConstant.LOGIN_CODE_TTL_SEC - expire < RedisConstant.LOGIN_CODE_RESEND_TIME_SEC) {
                //若存在时间不足一分钟，响应发送过于频繁
                throw new TeachException(ResultCodeEnum.SEND_SMS_TOO_OFTEN);
            }
        }
        //3.发送验证码，并将验证码存储至redis中
        String verifyCode = VerifyCodeUtil.getVerifyCode(6);
//TODO        smsService.sendCode(phone,verifyCode);
        stringRedisTemplate.opsForValue().set(LOGIN_CODE_PREFIX + phone,verifyCode
                ,RedisConstant.LOGIN_CODE_TTL_SEC, TimeUnit.SECONDS);
    }

    //校验验证码
    private boolean checkCode(RegisterDto registerDto){
        //1.判断手机号和验证码是否为空
        if (!StringUtils.hasText(registerDto.getPhone())) {
            throw new TeachException(ResultCodeEnum.LOGIN_PHONE_EMPTY);
        }
        if (!StringUtils.hasText(registerDto.getCode())) {
            throw new TeachException(ResultCodeEnum.LOGIN_CODE_EMPTY);
        }

        //2.校验验证码
        String key = RedisConstant.LOGIN_PREFIX + registerDto.getPhone();
        String code = stringRedisTemplate.opsForValue().get(key);
        if (code == null){
            throw new TeachException(ResultCodeEnum.LOGIN_CODE_EXPIRED);
        }
        if (!code.equals(registerDto.getCode())) {
            throw new TeachException(ResultCodeEnum.LOGIN_CODE_ERROR);
        }
        return true;
    }

}
