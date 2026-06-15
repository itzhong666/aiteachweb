package com.itzhong.server.student.service.impl;


import com.itzhong.model.entity.Chat;
import com.itzhong.server.student.mapper.ChatMapper;
import com.itzhong.server.student.service.IChatService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author itzhong
 * @since 2025-06-17
 */
@Service
public class ChatServiceImpl extends ServiceImpl<ChatMapper, Chat> implements IChatService {

}
