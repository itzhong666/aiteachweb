package com.itzhong.server.teacher.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.common.result.Result;
import com.itzhong.model.dto.HomeworkDto;
import com.itzhong.model.entity.Homework;
import com.itzhong.model.vo.HomeworkDetailVo;
import com.itzhong.model.vo.HomeworkVo;

import java.util.List;

/**
 * <p>
 * 作业信息表 服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-18
 */
public interface IHomeworkService extends IService<Homework> {

    Result<List<HomeworkVo>> pageHomework(Integer current, Integer pageSize, Long subjectId, String name);

    void addHomework(HomeworkDto homeworkDto);

    Result<List<HomeworkVo>> studentHomework(Integer current, Integer pageSize, Long subjectId, String name);

    void updateHomework(HomeworkDto homeworkDto);

    HomeworkDetailVo getHomeworkDetail(Long id);

    List<HomeworkVo> adminPageHomework(Integer current, Integer pageSize, Long subjectId);

    Result<List<HomeworkVo>> studentMyHomework(Integer current, Integer pageSize, Long subjectId, String name);

    void publishHomework(Long homeworkId);
}
