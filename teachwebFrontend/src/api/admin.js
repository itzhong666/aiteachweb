import request from "../utils/request.js";

//上传课件
export const uploadCourseService = (file) => {
  return request.post("/admin/class/upload", file);
};

//向量化课件
export const vectorCourseService = (id, file) => {
  return request.post(`/admin/class/vector/${id}`, file);
};

//更改课件
export const editCourseService = (params) => {
  return request.post(`/admin/class/update`, params);
};

//保存课件
export const saveCourseService = (params) => {
  return request.post(`/admin/class/save`, params);
};

//删除课件
export const deleteCourseService = (id) => {
  return request.delete(`/admin/class/delete/${id}`);
};

//封禁账号
export const banAccountService = (userId) => {
  return request.put(`/admin/user/${userId}`);
};

//修改密码
export const updatePasswordService = (params) => {
  return request.put(`/admin/user/password`, params);
};

//获取教师
export const getTeacherService = (params) => {
  return request.get(`/admin/user/teacherList`, { params });
};

//获取学生
export const getStudentService = (params) => {
  return request.get(`/admin/user/studentList`, { params });
};

//获取管理员
export const getAdminService = (params) => {
  return request.get(`/admin/user/adminList`, { params });
};

//导出课件
export const exportCoursewareService = (params) => {
  return request.post(`/admin/course`, params);
};

//分页查询课件
export const queryCoursewarePageService = (params) => {
  return request.get(`/admin/course/page`, { params });
};

//查看课件
export const queryCoursewareService = (id) => {
  return request.get(`/admin/course/detail/${id}`);
};

//删除课件
export const deleteCoursewareService = (id) => {
  return request.delete(`/admin/course/delete/${id}`);
};

//导出问题
export const exportQuestionService = (params) => {
  return request.post(`/admin/question/export`, { params });
};

//获取问题信息
export const getQuestionService = (id) => {
  return request.get(`/admin/question/${id}`);
};

//分页查看考核信息
export const queryAssessmentPageService = (params) => {
  return request.get(`/admin/question/page`, params);
};

//获取问题id
export const getQuestionIdService = (id) => {
  return request.get(`/admin/question/getIds/${id}`);
};

//删除问题
export const deleteQuestionService = (homeworkId) => {
  return request.delete(`/admin/question/${homeworkId}`);
};

//老师柱状图
export const getTeacherOperationLog = (type) => {
  return request.get(
    `/admin/user-operation-log/getTeacherOperationLog/${type}`
  );
};

//学生柱状图
export const getStudentOperationLog = (type) => {
  return request.get(
    `/admin/user-operation-log/getStudentOperationLog/${type}`
  );
};
