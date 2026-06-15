package com.itzhong.common.constant;


public class RedisConstant {
    public static final String LOGIN_PREFIX = "login:captcha:";
    public static final Integer LOGIN_CAPTCHA_TTL_SEC = 60;
    public static final String LOGIN_CODE_PREFIX = "login:code:";
    public static final Integer LOGIN_CODE_RESEND_TIME_SEC = 60;
    public static final Integer LOGIN_CODE_TTL_SEC = 60;
    public static final String CHAT_PREFIX = "chat:";
    public static final String CHAT_MEMORY_CONVERSATION_ID_KEY = "chat_memory_conversation_id";
    public static final Integer GENERATE_TTL_SEC = 60;
    public static final String GENERATE_TEST_PREFIX = "generate:test:";
    public static final String GENERATE_SELF_PREFIX = "generate:self:";
    public static final String GENERATE_CORRECT_PREFIX = "generate:correct:";
    public static final String GENERATE_EVALUATE_PREFIX = "generate:evaluate:";
    public static final String GENERATE_COURSE_PREFIX = "generate:course:";
    public static final String SAVE_RECORD_PREFIX = "save:record:";


}
