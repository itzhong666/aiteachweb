package com.itzhong.server.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.entity.UserOperationLog;
import com.itzhong.model.vo.OperationVo;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-07-16
 */
public interface IUserOperationLogService extends IService<UserOperationLog> {

    List<OperationVo> getStudentOperationLog(Integer  type);

    List<OperationVo> getTeacherOperationLog(Integer  type);
}
