package com.itzhong.server.custom.interceptor;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itzhong.common.login.LoginUser;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.utils.JwtUtil;
import com.itzhong.model.entity.User;
import com.itzhong.model.entity.UserOperationLog;
import com.itzhong.server.admin.service.IUserOperationLogService;
import com.itzhong.server.common.service.IUserService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
@RequiredArgsConstructor
public class AuthenticationInterceptor implements HandlerInterceptor {

    private final IUserService userService;
    
    private final IUserOperationLogService userOperationLogService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestURI = request.getRequestURI();
        
        String token = request.getHeader("access-token");

        Claims claims = JwtUtil.parseToken(token);
        Long userId = claims.get("userId", Long.class);
        String phone = claims.get("phone", String.class);
        LoginUserHolder.setLoginUser(new LoginUser(userId, phone));

        userService.update(new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getLastLogin, DateTime.now()));

        saveLog(requestURI, userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        LoginUserHolder.clear();
    }
    
    private void saveLog(String url,Long userId){
        User user = userService.getById(userId);
        UserOperationLog userOperationLog = new UserOperationLog();
        userOperationLog.setRole(user.getRoleId().getCode());
        userOperationLog.setOperatorId(userId);
        if (user.getRoleId().getCode() == 0){
            return;
        }
        if (user.getRoleId().getCode() == 1){
            if(url.equals("/teacher/course/generate")){
                userOperationLog.setOperationSection("智能生成课件");
                userOperationLogService.save(userOperationLog);
            } else if (url.equals("/teacher/ppt-info/generateDocument") || url.equals("/teacher/ppt-info/generatePPT")) {
                userOperationLog.setOperationSection("智能生成PPT");
                userOperationLogService.save(userOperationLog);
            } else if (url.equals("/teacher/homework/evaluate")) {
                userOperationLog.setOperationSection("智能生成作业评语");
            } else if (url.equals("/teacher/test//generateTest")) {
                userOperationLog.setOperationSection("智能生成考核题目");
                userOperationLogService.save(userOperationLog);
            }
            return;
        }
        if (user.getRoleId().getCode() == 2){
            if (url.equals("/student/aiLearn/chat")){
                userOperationLog.setOperationSection("智能学习助手");
                userOperationLogService.save(userOperationLog);
            } else if (url.equals("/student/correct/**")){
                userOperationLog.setOperationSection("智能批改");
                userOperationLogService.save(userOperationLog);
            } else if (url.equals("/student/selfTest")) {
                userOperationLog.setOperationSection("智能生成自我检测");
                userOperationLogService.save(userOperationLog);
            }
            return;
        }
    }
}