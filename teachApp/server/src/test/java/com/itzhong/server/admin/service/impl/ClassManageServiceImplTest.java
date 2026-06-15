package com.itzhong.server.admin.service.impl;

import com.itzhong.server.admin.service.ClassManageService;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ClassManageServiceImplTest {

    @Autowired
    private ClassManageService classManageService;

    @Test
    void removeResource() {
        classManageService.removeResource(1L);
    }
}