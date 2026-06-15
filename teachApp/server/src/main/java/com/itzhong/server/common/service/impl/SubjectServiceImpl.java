package com.itzhong.server.common.service.impl;

import com.itzhong.model.entity.Subject;
import com.itzhong.server.common.mapper.SubjectMapper;
import com.itzhong.server.common.service.ISubjectService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 学科信息表 服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Service
public class SubjectServiceImpl extends ServiceImpl<SubjectMapper, Subject> implements ISubjectService {

}
