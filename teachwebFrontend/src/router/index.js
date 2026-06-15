import { createRouter, createWebHistory } from "vue-router";

//引入路由组件
import LoginAdminVue from "@/views/LoginAdmin.vue";
import LoginVue from "@/views/Login.vue";
import LayoutTVue from "@/views/LayoutT.vue";
// import UserInfo from "@/views/user/UserInfo.vue";
// import UserAvater from "@/views/user/UserAvater.vue";

import LayoutSVue from "@/views/LayoutS.vue";
import zhushou from "@/views/student/zhushou.vue";
import userInfoStudentVue from "@/views/student/userInfo.vue";
import teacherInfoVue from "@/views/teacher/teacherInfo.vue";
import ziyuanAVue from "@/views/admin/ziyuanA.vue";
import LayoutAVue from "@/views/LayoutA.vue";
//创建路由实例
const router = createRouter({
  //使用history模式
  history: createWebHistory(),
  //配置路由
  routes: [
    { path: "/", redirect: "/login" },
    {
      path: "/login",
      name: "Login",
      component: LoginVue,
    },
    {
      path: "/loginAdmin",
      name: "LoginA",
      component: LoginAdminVue,
    },

    //管理员
    {
      path: "/admin",
      name: "LayoutA",
      component: LayoutAVue,
      redirect: "/admin/overview",
      children: [
        //大屏
        {
          path: "/admin/overview",
          component: () => import("@/views/admin/over.vue"),
        },
        //课件
        {
          path: "/admin/lessonManage",
          component: () => import("@/views/admin/lessm.vue"),
        },
        //题目
        {
          path: "/admin/questionManage",
          component: () => import("@/views/admin/quem.vue"),
        },
        {
          path: "/admin/viewQuestion",
          component: () => import("@/views/admin/viewque.vue"),
        },

        //学生
        {
          path: "/admin/studentManage",
          component: () => import("@/views/admin/stum.vue"),
        },
        //老师
        {
          path: "/admin/teacherManage",
          component: () => import("@/views/admin/team.vue"),
        },

        //管理员
        {
          path: "/admin/adminManage",
          component: () => import("@/views/admin/admm.vue"),
        },
        //资源
        {
          path: "/admin/ziyuanA",
          component: ziyuanAVue,
        },
      ],
    },
    //老师
    {
      path: "/teacher",
      name: "LayoutT",
      component: LayoutTVue,
      redirect: "/teacher/courseware",
      // 嵌套子路由
      children: [
        //老师信息
        { path: "/teacher/teacherInfo", component: teacherInfoVue },
        //我的学生
        {
          path: "/teacher/myStudent",
          component: () => import("@/views/teacher/mystudent.vue"),
        },
        //考题管理
        {
          path: "/teacher/examManage",
          component: () => import("@/views/teacher/examManage.vue"),
        },

        //资源管理
        {
          path: "/teacher/ziyuan",
          component: () => import("@/views/teacher/ziyuan.vue"),
        },
        //考核评估
        {
          path: "/teacher/examReview",
          component: () => import("@/views/teacher/mainkaohe.vue"),
        },
        {
          path: "/teacher/checkAnswer",
          component: () => import("@/views/teacher/checkanswer.vue"),
        },
        //课件生成
        {
          path: "/teacher/courseware",
          component: () => import("@/views/teacher/gercourse.vue"),
        },
        {
          path: "/teacher/pptDocument",
          component: () => import("@/views/teacher/pptdoc.vue"),
        },
        //查看PPT
        {
          path: "/teacher/viewPPT",
          component: () => import("@/views/teacher/viewppt.vue"),
        },
      ],
    },
    //学生
    {
      path: "/student",
      name: "LayoutS",
      component: LayoutSVue,
      redirect: "/student/zhushou",
      // 嵌套子路由
      children: [
        //助手
        { path: "/student/zhushou", component: zhushou },
        //用户信息
        { path: "/student/userInfo", component: userInfoStudentVue },
        //资源
        {
          path: "/student/ziyuan",
          component: () => import("@/views/student/ziyuan.vue"),
        },
        //我的考核
        {
          path: "/student/myExam",
          component: () => import("@/views/student/mainkaohe.vue"),
        },
        {
          path: "/student/exam",
          component: () => import("@/views/student/myassessment.vue"),
        },
        {
          path: "/student/anwserRecord",
          component: () => import("@/views/student/answerrecord.vue"),
        },
        //我的老师
        {
          path: "/student/myTeacher",
          component: () => import("@/views/student/myteacher.vue"),
        },

        //错题本
        {
          path: "/student/wrongAnswerBook",
          component: () => import("@/views/student/wronganswerbook.vue"),
        },
        {
          path: "/student/wrongAnswer",
          component: () => import("@/views/student/wrong.vue"),
        },
        //实时评估
        {
          path: "/student/realTimeAssessment",
          component: () => import("@/views/student/realtime.vue"),
        },
        {
          path: "/student/realTimeAssessment/question",
          component: () => import("@/views/student/ziceti.vue"),
        },
      ],
    },
  ],
});

export default router;
