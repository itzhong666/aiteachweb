//导入request.js请求工具
import request from "../utils/request.js";

//图形验证码
export const userCaptchaService = () => {
  return request.get("/common/login/captcha");
};

//提供调用获取用户信息接口的函数
export const userRegisterService = (registerData) => {
  // 借助urlsearchparams完成传递
  const params = new URLSearchParams();
  for (let key in registerData) {
    params.append(key, registerData[key]);
  }
  return request.post("/common/register", registerData);
};

//提供调用登录接口的函数
export const userLoginService = (loginData) => {
  // 借助urlsearchparams完成传递
  const params = new URLSearchParams();
  for (const key in loginData) {
    params.append(key, loginData[key]);
  }
  return request.post("/common/login", loginData);
};

//提供调用获取用户信息接口的函数
export const userInfoService = () => {
  return request.post("/common/userInfo");
};

//修改个人信息
export const userInfoUpdateService = (userInfoData) => {
  return request.put("/common/userInfo", userInfoData);
};

//上传文件
export const userAvatarUpdateService = (avatarData) => {
  return request.post("/common/upload", avatarData);
};

//查询学校
export const userSchoolService = (params) => {
  return request.get("/common/school/pageList", params);
};

//查询学院
export const userDepartmentService = (params) => {
  return request.get("/common/department/pageList", params);
};

//查询专业
export const userMajorService = (params) => {
  return request.get("/common/major/pageList", { params });
};

//查询年级
export const userGradeService = (typeId) => {
  return request.get("/common/grade/pageList", typeId);
};

//分页查询课程
export const userCourseService = (params) => {
  return request.get("/common/class/page", { params });
};

//老师职称
export const userTitleService = (params) => {
  return request.get("/common/teacher-title/pageList", params);
};

//学科
export const userSubjectService = (params) => {
  return request.get("/common/subject/pageList", { params });
};

//绑定我的学生或老师
export const userBindService = (id) => {
  return request.post(`/common/TeacherAndStudent/AddMyTeacherOrStudent/${id}`);
};

//分页查询我的老师或学生
export const userMyService = (params) => {
  return request.get("/common/TeacherAndStudent/MyTeacherOrStudent", {
    params,
  });
};

//取消绑定我的学生或老师
export const userUnbindService = (id) => {
  return request.delete(
    `/common/TeacherAndStudent/DeleteMyTeacherOrStudent/${id}`
  );
};

//查看我的老师或学生列表
export const userMyListService = (params) => {
  return request.post("/common/TeacherAndStudent/TeacherOrStudentList", params);
};

//查看作业详情
export const queryHomework = (id) => {
  return request.get(`/common/homework/${id}`);
};

//获取问题信息
export const queryQuestion = (id) => {
  return request.get(`/common/question/${id}`);
};

//获取问题的id
export const queryQuestionId = (id) => {
  return request.get(`/common/question/getIds/${id}`);
};
