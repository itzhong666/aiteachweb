package com.itzhong.server.student.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhong.model.dto.StudentQuestionRecordsDto;
import com.itzhong.model.entity.StudentQuestionRecords;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-19
 */
public interface IStudentQuestionRecordsService extends IService<StudentQuestionRecords> {

    void saveRecord(List<StudentQuestionRecordsDto> studentQuestionRecordsDtos);

    List<StudentQuestionRecords> getRecord(Long id,Long userId);

    List<StudentQuestionRecords> getAllRecord(Long homeworkId,Long userId);

    List<StudentQuestionRecords> getMyStudentRecords(Long homeworkId,Long userId);

}
