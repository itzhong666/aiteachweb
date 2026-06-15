package com.itzhong.server.student.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.entity.HomeworkEvaluations;
import com.itzhong.model.vo.HomeworkEvaluationsVo;

import java.util.List;

/**
 * <p>
 * 作业评测记录表 服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-21
 */
public interface IHomeworkEvaluationsService extends IService<HomeworkEvaluations> {

    List<HomeworkEvaluationsVo> getStudentRecord(Long homeworkId);

    String getEvaluation(Long homeworkId);

    HomeworkEvaluations getHomeWorkEvaluation(Long homeworkId);
}
