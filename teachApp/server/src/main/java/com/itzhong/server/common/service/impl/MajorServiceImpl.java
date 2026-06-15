package com.itzhong.server.common.service.impl;

import com.itzhong.model.entity.Major;
import com.itzhong.server.common.mapper.MajorMapper;
import com.itzhong.server.common.service.IMajorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 大学专业信息表 服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Service
public class MajorServiceImpl extends ServiceImpl<MajorMapper, Major> implements IMajorService {

}
