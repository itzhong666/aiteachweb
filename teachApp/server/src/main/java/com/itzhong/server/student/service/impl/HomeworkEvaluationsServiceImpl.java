package com.itzhong.server.student.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.common.exception.TeachException;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.common.result.ResultCodeEnum;
import com.itzhong.model.entity.HomeworkEvaluations;
import com.itzhong.model.entity.User;
import com.itzhong.model.vo.HomeworkEvaluationsVo;
import com.itzhong.server.common.service.IMajorService;
import com.itzhong.server.common.service.IStudentTeacherService;
import com.itzhong.server.common.service.IUserService;
import com.itzhong.server.student.mapper.HomeworkEvaluationsMapper;
import com.itzhong.server.student.service.IHomeworkEvaluationsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static com.itzhong.common.constant.RedisConstant.GENERATE_EVALUATE_PREFIX;

/**
 * <p>
 * 作业评测记录表 服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-21
 */
@Service
@RequiredArgsConstructor
public class HomeworkEvaluationsServiceImpl extends ServiceImpl<HomeworkEvaluationsMapper, HomeworkEvaluations> implements IHomeworkEvaluationsService {



    private final IStudentTeacherService studentTeacherService;

    private final IUserService userService;

    private final IMajorService majorService;

    private final StringRedisTemplate redisTemplate;

    @Override
    public List<HomeworkEvaluationsVo> getStudentRecord(Long homeworkId) {
        List<Long> myStudentIds = studentTeacherService.MyStudentIds(LoginUserHolder.getLoginUser().getUserId());
        List<HomeworkEvaluations> list = list(new LambdaQueryWrapper<HomeworkEvaluations>()
                .eq(HomeworkEvaluations::getHomeworkId, homeworkId)
                .in(CollectionUtil.isNotEmpty(myStudentIds), HomeworkEvaluations::getUserId, myStudentIds));
        ArrayList<HomeworkEvaluationsVo> homeworkEvaluationsVos = new ArrayList<>();
        for (HomeworkEvaluations homeworkEvaluations : list) {
            HomeworkEvaluationsVo homeworkEvaluationsVo = BeanUtil.copyProperties(homeworkEvaluations, HomeworkEvaluationsVo.class);
            User user = userService.getById(homeworkEvaluations.getUserId());
            homeworkEvaluationsVo.setClassName(user.getStudentClass());
            homeworkEvaluationsVo.setRealName(user.getRealName());
            homeworkEvaluationsVo.setMajorName(majorService.getById(userService.getById(homeworkEvaluations.getUserId()).getMajorId()).getMajorName());
            homeworkEvaluationsVos.add(homeworkEvaluationsVo);
        }
        return homeworkEvaluationsVos;
    }

    @Override
    public String getEvaluation(Long homeworkId) {
        HomeworkEvaluations one = getOne(new LambdaQueryWrapper<HomeworkEvaluations>()
                .eq(HomeworkEvaluations::getHomeworkId, homeworkId)
                .eq(HomeworkEvaluations::getUserId, LoginUserHolder.getLoginUser().getUserId()));
        String key = GENERATE_EVALUATE_PREFIX + homeworkId + ":" + LoginUserHolder.getLoginUser().getUserId();
        if (one == null){
            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                throw new TeachException(ResultCodeEnum.GENERATE_EVALUATE_STATUS1);
            }
            throw new TeachException(ResultCodeEnum.GENERATE_EVALUATE_STATUS2);
        }
        return one.getComment();
    }

    @Override
    public HomeworkEvaluations getHomeWorkEvaluation(Long homeworkId) {
        return getOne(new LambdaQueryWrapper<HomeworkEvaluations>()
                .eq(HomeworkEvaluations::getHomeworkId, homeworkId)
                .eq(HomeworkEvaluations::getUserId, LoginUserHolder.getLoginUser().getUserId()));
    }
}
