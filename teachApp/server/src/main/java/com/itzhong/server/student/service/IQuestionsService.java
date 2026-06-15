package com.itzhong.server.student.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.entity.Questions;
import com.itzhong.model.vo.ErrorBookVo;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-18
 */
public interface IQuestionsService extends IService<Questions> {

    <T extends Questions> List<T> getQuestions(Long id,Long userId);

    List<Long> listIds(Long homeWorkId);

    List<Long> getAllQuestionIds(List<Long> ids);

    <T extends Questions> List<T> getAllQuestions(Long homeWorkId, Long userId);

    <T extends Questions> T getOneQuestion(Long questionId);

    List<ErrorBookVo> getErrorBook(List<Long> questionIds, Long subjectId, String homeworkName);

    String exportQuestions();
}
