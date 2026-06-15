package com.itzhong.server.common.service.impl;

import com.itzhong.model.entity.School;
import com.itzhong.server.common.mapper.SchoolMapper;
import com.itzhong.server.common.service.ISchoolService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 学校信息表 服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Service
public class SchoolServiceImpl extends ServiceImpl<SchoolMapper, School> implements ISchoolService {

}
