package com.itzhong.server.common.service.impl;

import com.itzhong.model.entity.Grade;
import com.itzhong.server.common.mapper.GradeMapper;
import com.itzhong.server.common.service.IGradeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 年级信息表 服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Service
public class GradeServiceImpl extends ServiceImpl<GradeMapper, Grade> implements IGradeService {

}
