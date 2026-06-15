package com.itzhong.common.utils;

import org.junit.jupiter.api.Test;



class JwtUtilTest {

    @Test
    void createToken1() {
        String token = JwtUtil.createToken(1L, "13800000001");
        System.out.println(token);
    }

    @Test
    void createToken2() {
        String token = JwtUtil.createToken(2L, "13800000002");
        System.out.println(token);
    }

    @Test
    void createToken3() {
        String token = JwtUtil.createToken(3L, "13800000003");
        System.out.println(token);
    }

}