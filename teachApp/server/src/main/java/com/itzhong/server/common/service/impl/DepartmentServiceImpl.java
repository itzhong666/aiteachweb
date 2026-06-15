package com.itzhong.server.common.service.impl;

import com.itzhong.model.entity.Department;
import com.itzhong.server.common.mapper.DepartmentMapper;
import com.itzhong.server.common.service.IDepartmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 大学院系信息表 服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements IDepartmentService {

}
