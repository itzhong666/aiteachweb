package com.itzhong.common.result;

import lombok.Getter;

/**
 * 统一返回结果状态信息类
 */
@Getter
public enum ResultCodeEnum {

    SUCCESS(200, "成功"),
    FAIL(201, "失败"),
    PARAM_ERROR(202, "参数不正确"),
    SERVICE_ERROR(203, "服务异常"),
    DATA_ERROR(204, "数据异常"),
    ILLEGAL_REQUEST(205, "非法请求"),
    REPEAT_SUBMIT(206, "重复提交"),
    DELETE_ERROR(207, "请先删除子集"),

    ACCOUNT_EXIST_ERROR(301, "账号已存在，请前往登录"),
    CAPTCHA_CODE_ERROR(302, "图形验证码错误"),
    CAPTCHA_CODE_EXPIRED(303, "图形验证码已过期"),
    CAPTCHA_CODE_NOT_FOUND(304, "未输入图形验证码"),


    LOGIN_AUTH(305, "未登陆"),
    ACCOUNT_NOT_EXIST_ERROR(306, "账号不存在"),
    ACCOUNT_ERROR(307, "用户名或密码错误"),
    ACCOUNT_DISABLED_ERROR(308, "该用户已被禁用"),
    ACCESS_FORBIDDEN(309, "无访问权限"),
    LOGIN_PHONE_EMPTY(310, "手机号码为空"),
    LOGIN_CODE_EMPTY(311, "验证码为空"),
    SEND_SMS_TOO_OFTEN(312, "验证法发送过于频繁"),
    LOGIN_CODE_EXPIRED(313, "验证码已过期"),
    LOGIN_CODE_ERROR(314, "验证码错误"),

    PASSWORD_LENGTH_ERROR(501, "密码长度在6到16之间"),
    ROLE_NOT_EXIST(502, "该身份不存在 "),
    PHONE_LENGTH_ERROR(503, "手机号不合法"),
    PHONE_NOT_EXIST_ERROR(504, "该账号不存在,请前往注册"),
    PASSWORD_NOT_SAME(505, "两次密码不一致"),
    ID_IS_BLANK(506, "id为空，无法查询"),
    UPDATE_ERROR(507, "更新失败"),
    SAVE_ERROR(508, "保存失败"),
    PASSWORD_UNLIKE_ERROR(509, "两次密码不一致"),
    FILES_FORM_ERROR(510, "暂不支持该文件格式"),
    GRADE_NULL(511, "请先选择年级"),
    DOC_NOT_EXIST(512, "文档不存在"),
    GENERATE_TEST_ERROR(513, "题目正在生成中，请勿重复生成"),
    GENERATE_EVALUATE_ERROR(514, "评语正在生成中，请勿重复生成"),
    GENERATE_QUESTIONS_STATUS1(515 , "题目生成中"),
    GENERATE_QUESTIONS_STATUS2(516 , "暂无题目,请前往生成"),
    GENERATE_EVALUATE_STATUS1(517 , "评语生成中"),
    GENERATE_EVALUATE_STATUS2(518 , "暂无评语,请前往生成"),
    SCHOOL_NOT_EXIST(519 , "请先去个人信息中完善学校信息"),
    GENERATE_COURSE_ERROR(520, "课件正在生成中，请勿重复生成"),
    GENERATE_COURSE_STATUS1(521, "课件生成中"),
    GENERATE_COURSE_STATUS2(522, "暂无课件,请前往生成"),
    MY_TEACHER_EXIST(523, "该老师您已绑定，请勿重复绑定"),
    MY_STUDENT_EXIST(524, "该学生您已绑定，请勿重复绑定"),
    EXPORT_ERROR(525, "导出内容不能为空"),
    SAVE_RECORD_ERROR(526, "您已提交过考核，请勿重复提交"),
    QUESTION_NOT_EXIST(527, "该考核无题目，无法发布"),


    TOKEN_EXPIRED(601, "token过期"),
    TOKEN_INVALID(602, "token非法");


    private final Integer code;

    private final String message;

    ResultCodeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
