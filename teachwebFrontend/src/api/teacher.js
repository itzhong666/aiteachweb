import request from "../utils/request.js";
import { useTokenStore } from "@/stores/token.js";

//分页查看考核
export const viewAssessmentService = (params) => {
  return request.get("/teacher/homework/page", { params });
};

//添加作业
export const addAssessmentService = (params) => {
  return request.post("/teacher/homework", params);
};

//更改作业
export const updateAssessmentService = (params) => {
  return request.put("/teacher/homework", params);
};
//发布作业
export const releaseAssessmentService = (id) => {
  return request.put(`/teacher/homework/${id}`);
};

//查看作业
export const getStudentRecordService = (id) => {
  return request.get(`/teacher/homework/getStudentRecord/${id}`);
};

//生成做题评估
export const evaluateAssessmentService = (params) => {
  return request.post("/teacher/homework/evaluate", null, {
    params: {
      homeworkId: params.homeworkId,
    },
  });
};
//删除作业
export const deleteAssessmentService = (id) => {
  return request.delete(`/teacher/homework/${id}`);
};
//老师查看总评
export const getEvaluationAssessmentService = (id) => {
  return request.get(`/teacher/homework/getEvaluation/${id}`);
};

//生成并保存考题
export const generateTestService = (params) => {
  return request.post("/teacher/test/generateTest", params);
};

//保存ppt
export const savePPTService = (params) => {
  return request.post("/teacher/ppt-info/savePPT", params);
};

//生成ppt
export const generatePPTService = (params) => {
  return request.post("/teacher/ppt-info/generatePPT", params);
};

//分页查询ppt
export const queryPPTService = (params) => {
  return request.get("/teacher/ppt-info", { params });
};

//生成文档
export const generatePPTDocService = (courseId, need) => {
  const tokenStore = useTokenStore();
  const accessToken = tokenStore.token;
  const formData = new URLSearchParams();
  formData.append("courseId", courseId);
  formData.append("need", need);
  return fetch("/api/teacher/ppt-info/generateDocument", {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      "Access-Token": accessToken,
    },
    body: formData,
    credentials: "include",
  });
};

//删除ppt
export const deletePPTService = (pptId) => {
  return request.delete(`/teacher/ppt-info/${pptId}`);
};

//修改课件
export const updateCoursewareService = (params) => {
  return request.put("/teacher/course/update", params);
};

//生成课件
export const generateCoursewareService = (params) => {
  return request.post("/teacher/course/generate", params);
};

//分页查看课件
export const queryCoursewarePageService = (params) => {
  return request.get("/teacher/course/page", {
    params,
  });
};

//查看课件详情
export const queryCoursewareService = (id) => {
  return request.get(`/teacher/course/detail/${id}`);
};

//删除课件
export const deleteCoursewareService = (id) => {
  return request.delete(`/teacher/course/delete/${id}`);
};
