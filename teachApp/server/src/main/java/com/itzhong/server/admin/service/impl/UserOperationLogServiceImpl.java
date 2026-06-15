package com.itzhong.server.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.model.entity.UserOperationLog;
import com.itzhong.model.vo.OperationVo;
import com.itzhong.server.admin.mapper.UserOperationLogMapper;
import com.itzhong.server.admin.service.IUserOperationLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-07-16
 */
@Service
@RequiredArgsConstructor
public class UserOperationLogServiceImpl extends ServiceImpl<UserOperationLogMapper, UserOperationLog> implements IUserOperationLogService {

    private final UserOperationLogMapper userOperationLogMapper;

    @Override
    public List<OperationVo> getStudentOperationLog(Integer  type) {
        if (type == 1) {
            // 获取当天的开始时间和结束时间
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
            LocalDateTime todayEnd = LocalDateTime.now().with(LocalTime.MAX);

            ArrayList<OperationVo> operationVos = new ArrayList<>();
            OperationVo operationVo1 = new OperationVo();
            operationVo1.setOperation("智能学习助手");
            Long count1 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能学习助手"));
            operationVo1.setNum(count1);
            operationVos.add(operationVo1);
            OperationVo operationVo2 = new OperationVo();
            operationVo2.setOperation("智能批改");
            Long count2 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能批改"));
            operationVo2.setNum(count2);
            operationVos.add(operationVo2);
            OperationVo operationVo3 = new OperationVo();
            operationVo3.setOperation("智能生成自我检测");
            Long count3 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成自我检测"));
            operationVo3.setNum(count3);
            operationVos.add(operationVo3);
            return operationVos;
        }else {
            // 获取本周一的开始时间（00:00:00）
            LocalDateTime todayStart = LocalDateTime.now()
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    .with(LocalTime.MIN);

            // 获取本周日的结束时间（23:59:59.999999）
            LocalDateTime todayEnd = LocalDateTime.now()
                    .with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                    .with(LocalTime.MAX);

            ArrayList<OperationVo> operationVos = new ArrayList<>();
            OperationVo operationVo1 = new OperationVo();
            operationVo1.setOperation("智能学习助手");
            Long count1 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能学习助手"));
            operationVo1.setNum(count1);
            operationVos.add(operationVo1);
            OperationVo operationVo2 = new OperationVo();
            operationVo2.setOperation("智能批改");
            Long count2 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能批改"));
            operationVo2.setNum(count2);
            operationVos.add(operationVo2);
            OperationVo operationVo3 = new OperationVo();
            operationVo3.setOperation("智能生成自我检测");
            Long count3 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成自我检测"));
            operationVo3.setNum(count3);
            operationVos.add(operationVo3);
            return operationVos;
        }

    }

    @Override
    public List<OperationVo> getTeacherOperationLog(Integer  type) {
        if (type == 1) {
            // 获取当天的开始时间和结束时间
            LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
            LocalDateTime todayEnd = LocalDateTime.now().with(LocalTime.MAX);

            ArrayList<OperationVo> operationVos = new ArrayList<>();
            OperationVo operationVo1 = new OperationVo();
            operationVo1.setOperation("智能生成课件");
            Long count1 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成课件"));
            operationVo1.setNum(count1);
            operationVos.add(operationVo1);
            OperationVo operationVo2 = new OperationVo();
            operationVo2.setOperation("智能生成PPT");
            Long count2 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成PPT"));
            operationVo2.setNum(count2);
            operationVos.add(operationVo2);
            OperationVo operationVo3 = new OperationVo();
            operationVo3.setOperation("智能生成作业评语");
            Long count3 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成作业评语"));
            operationVo3.setNum(count3);
            operationVos.add(operationVo3);
            OperationVo operationVo4 = new OperationVo();
            operationVo4.setOperation("智能生成考核题目");
            Long count4 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成考核题目"));
            operationVo4.setNum(count4);
            operationVos.add(operationVo4);
            return operationVos;
        }else {
            // 获取本周一的开始时间（00:00:00）
            LocalDateTime todayStart = LocalDateTime.now()
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    .with(LocalTime.MIN);

            // 获取本周日的结束时间（23:59:59.999999）
            LocalDateTime todayEnd = LocalDateTime.now()
                    .with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                    .with(LocalTime.MAX);

            ArrayList<OperationVo> operationVos = new ArrayList<>();
            OperationVo operationVo1 = new OperationVo();
            operationVo1.setOperation("智能生成课件");
            Long count1 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成课件"));
            operationVo1.setNum(count1);
            operationVos.add(operationVo1);
            OperationVo operationVo2 = new OperationVo();
            operationVo2.setOperation("智能生成PPT");
            Long count2 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成PPT"));
            operationVo2.setNum(count2);
            operationVos.add(operationVo2);
            OperationVo operationVo3 = new OperationVo();
            operationVo3.setOperation("智能生成作业评语");
            Long count3 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成作业评语"));
            operationVo3.setNum(count3);
            operationVos.add(operationVo3);
            OperationVo operationVo4 = new OperationVo();
            operationVo4.setOperation("智能生成考核题目");
            Long count4 = userOperationLogMapper.selectCount(new LambdaQueryWrapper<UserOperationLog>()
                    .between(UserOperationLog::getCreatedAt, todayStart, todayEnd)
                    .eq(UserOperationLog::getOperationSection, "智能生成考核题目"));
            operationVo4.setNum(count4);
            operationVos.add(operationVo4);
            return operationVos;
        }
    }
}
