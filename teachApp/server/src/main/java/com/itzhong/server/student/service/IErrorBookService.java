package com.itzhong.server.student.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.entity.ErrorBook;
import com.itzhong.model.vo.ErrorBookVo;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 错题本 服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-07-07
 */
public interface IErrorBookService extends IService<ErrorBook> {

    List<ErrorBookVo> pageErrorBook(Long subjectId, Integer days, String homeworkId);
}
