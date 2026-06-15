//导入request.js请求工具
import request from "../utils/request.js";
import { useTokenStore } from "@/stores/token.js";
//新建会话
export const aiLearnService = (docId) => {
  return request.post(`/student/aiLearn/new/${docId}`);
};

//智能学习助手
export const aiLearnAssistantService = (params) => {
  const formData = new URLSearchParams();
  if (params.question) formData.append("question", params.question);
  if (params.chatId) formData.append("chatId", params.chatId);

  const tokenStore = useTokenStore();
  const accessToken = tokenStore.token;

  return fetch("/api/student/aiLearn/chat", {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      "Access-Token": accessToken,
    },
    credentials: "include",
    body: formData,
  });
};

//获取历史聊天
export const aiLearnHistoryService = (id) => {
  return request.get(`/student/aiLearn/history/${id}`).then((response) => {
    if (Array.isArray(response.data)) {
      return response.data;
    }
    return [response.data];
  });
};

//获取所有Id
export const aiLearnAllIdService = () => {
  return request.get(`/student/aiLearn/getIds`);
};

//删除会话
export const deleteChat = (chatId) => {
  return request.delete(`/student/aiLearn/delete/${chatId}`);
};

//分页查看考核
export const queryAssessment = (params) => {
  return request.get("/student/homework/page", { params });
};

//保存答题记录
export const saveAnswer = (params) => {
  return request.post("/student/question-records/save", params);
};

//批改试卷
export const gradePaper = (homeworkId) => {
  return request.post(`/student/correct/${homeworkId}`);
};

//查询答题记录
export const queryAnswerRecord = (id) => {
  return request.get(`/student/question-records/${id}`);
};

//获取做题解析
export const queryAnswerAnalysis = (questionId) => {
  const tokenStore = useTokenStore();
  const accessToken = tokenStore.token;

  return fetch(`/api/student/question-records/${questionId}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      "Access-Token": accessToken,
    },
    credentials: "include",
  });
};

//添加错题
export const addErrorQuestion = (questionId) => {
  return request.post(`/student/error-book/${questionId}`);
};

//查询错题
export const queryErrorQuestion = (questionId) => {
  return request.get(`/student/error-book/${questionId}`);
};

//删除错题
export const deleteErrorQuestion = (questionId) => {
  return request.delete(`/student/error-book/${questionId}`);
};

//分页查询错题
export const queryErrorQuestionPage = (params) => {
  return request.get("/student/error-book", { params });
};

// 生成自测题
export const generateTest = (params) => {
  return request.post("/student/selfTest", null, {
    params: {
      need: params.need,
      homeworkId: params.homeworkId,
    },
  });
};
//创建题库
export const createQuestionBank = (params) => {
  return request.post("/student/homework", params);
};

//更改题库
export const updateQuestionBank = (params) => {
  return request.put("/student/homework", params);
};

//删除题库
export const deleteQuestionBank = (id) => {
  return request.delete(`/student/homework/${id}`);
};

//分页查询题库
export const queryQuestionBank = (params) => {
  return request.get("/student/homework/pageMy", { params });
};
