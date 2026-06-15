package com.itzhong.server.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.common.constant.RedisConstant;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.common.utils.JwtUtil;
import com.itzhong.model.entity.User;
import com.itzhong.model.enums.BaseStatus;
import com.itzhong.model.vo.CaptchaVo;
import com.itzhong.model.vo.LoginVo;
import com.itzhong.server.common.service.ILoginService;
import com.itzhong.server.common.service.IUserService;
import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.itzhong.common.constant.RedisConstant.LOGIN_CAPTCHA_TTL_SEC;
import static com.itzhong.common.constant.RedisConstant.LOGIN_PREFIX;
import static com.itzhong.common.result.ResultCodeEnum.*;


@Service
public class LoginServiceImpl implements ILoginService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private IUserService userService;

    @Override
    public CaptchaVo getCaptcha() {
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 4);
        specCaptcha.setCharType(Captcha.TYPE_DEFAULT);

        String code = specCaptcha.text().toLowerCase();
        String key = LOGIN_PREFIX + UUID.randomUUID();

        stringRedisTemplate.opsForValue().set(key,code,LOGIN_CAPTCHA_TTL_SEC, TimeUnit.SECONDS);

        return new CaptchaVo(specCaptcha.toBase64(),key);
    }

    @Override
    public String login(LoginVo loginVo) {
        /*//判断是否输了验证码
        if (!StringUtils.hasText(loginVo.getCaptchaCode())) {
            throw new TeachException(CAPTCHA_CODE_NOT_FOUND);
        }
        //校验验证码
        String code = stringRedisTemplate.opsForValue().get(loginVo.getCaptchaKey());
        if (code==null) {
            throw new TeachException(CAPTCHA_CODE_EXPIRED);
        }
        if (!code.equals(loginVo.getCaptchaCode().toLowerCase())) {
            throw new TeachException(CAPTCHA_CODE_ERROR);
        }*/
        //校验用户是否存在
        User user = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, loginVo.getPhone()));

        if (user==null){
            throw new TeachException(ACCOUNT_NOT_EXIST_ERROR);
        }
        //判断用户账号状态
        if (user.getStatusId().equals(BaseStatus.BANNED)) {
            throw new TeachException(ACCOUNT_DISABLED_ERROR);
        }
        //校验密码
        if (!user.getPasswordHash().equals(DigestUtils.md5Hex(loginVo.getPassword()))) {
            throw new TeachException(ACCOUNT_ERROR);
        }
        //返回token
        return JwtUtil.createToken(user.getId(),user.getPasswordHash());
    }

    @Override
    public String loginByPhone(LoginVo loginVo) {
        //1.判断手机号和验证码是否为空
        if (!StringUtils.hasText(loginVo.getPhone())) {
            throw new TeachException(ResultCodeEnum.LOGIN_PHONE_EMPTY);
        }
        if (!StringUtils.hasText(loginVo.getCode())) {
            throw new TeachException(ResultCodeEnum.LOGIN_CODE_EMPTY);
        }

        //2.校验验证码
        String key = RedisConstant.LOGIN_CODE_PREFIX + loginVo.getPhone();
        String code = stringRedisTemplate.opsForValue().get(key);
        if (code == null){
            throw new TeachException(ResultCodeEnum.LOGIN_CODE_EXPIRED);
        }
        if (!code.equals(loginVo.getCode())) {
            throw new TeachException(ResultCodeEnum.LOGIN_CODE_ERROR);
        }
        //3.判断用户是否存在，若不存在不给登录
        User userInfo = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, loginVo.getPhone()));
        if (userInfo == null){
            throw new TeachException(PHONE_NOT_EXIST_ERROR);
        }
        //4.判断用户状态
        if (userInfo.getStatusId().equals(BaseStatus.BANNED)) {
            throw new TeachException(ResultCodeEnum.ACCOUNT_DISABLED_ERROR);
        }
        //5.创建并返回TOKEN
        return JwtUtil.createToken(userInfo.getId(), loginVo.getPhone());
    }

}
