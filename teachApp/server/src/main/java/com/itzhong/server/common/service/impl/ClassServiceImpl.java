package com.itzhong.server.common.service.impl;


import com.itzhong.model.entity.ClassInfo;
import com.itzhong.server.common.mapper.ClassMapper;
import com.itzhong.server.common.service.IClassService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-15
 */
@Service
public class ClassServiceImpl extends ServiceImpl<ClassMapper, ClassInfo> implements IClassService {

}
