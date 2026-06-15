package com.itzhong.server.student.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itzhong.common.login.LoginUserHolder;
import com.itzhong.model.entity.ErrorBook;
import com.itzhong.model.vo.ErrorBookVo;
import com.itzhong.server.student.mapper.ErrorBookMapper;
import com.itzhong.server.student.service.IErrorBookService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhong.server.student.service.IQuestionsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 错题本 服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-07-07
 */
@Service
@RequiredArgsConstructor
public class ErrorBookServiceImpl extends ServiceImpl<ErrorBookMapper, ErrorBook> implements IErrorBookService {

    private final IQuestionsService questionsService;

    @Override
    public List<ErrorBookVo> pageErrorBook(Long subjectId, Integer days, String homeworkId) {
        LocalDateTime creationTime = null;
        if (days != null){
            creationTime = LocalDateTime.now().minusDays(days);
        }
        List<ErrorBook> list = list(new LambdaQueryWrapper<ErrorBook>()
                .eq(ErrorBook::getUserId, LoginUserHolder.getLoginUser().getUserId())
                .ge(creationTime != null,ErrorBook::getCreatedAt, creationTime));
        //获取问题id
        List<Long> questionIds = list.stream().map(ErrorBook::getQuestionId).toList();
        if (questionIds.isEmpty()){
            return List.of();
        }
        return questionsService.getErrorBook(questionIds, subjectId, homeworkId);
    }
}
