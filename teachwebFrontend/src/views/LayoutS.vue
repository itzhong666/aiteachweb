<script setup>
  import router from "@/router";
  import {
    Monitor,
    Timer,
    DataLine,
    Notebook,
    ArrowDownBold,
    Files,
    UserFilled,
  } from "@element-plus/icons-vue";
  import { useUserInfoStore } from "@/stores/userInfo.js";
  import { useTokenStore } from "@/stores/token";
  import { useExamStore } from "@/stores/examStore";

  import { computed } from "vue";
  import { useRoute } from "vue-router";

  const route = useRoute();

  const activeMenu = computed(() => {
    if (
      ["/student/exam", "/student/anwserRecord", "/student/myExam"].includes(
        route.path
      )
    ) {
      return "/student/myExam";
    }
    if (
      ["/student/wrongAnswerBook", "/student/wrongAnswer"].includes(route.path)
    ) {
      return "/student/wrongAnswerBook";
    }
    if (["/student/realTimeAssessment/question"].includes(route.path)) {
      return "/student/realTimeAssessment";
    }
    return route.path;
  });

  // 获取用户信息存储
  const userInfoStore = useUserInfoStore();
  const tokenStore = useTokenStore();
  const examStore = useExamStore();

  const checkInfo = () => {
    router.push("/student/userInfo");
  };

  //退出登录
  const logout = () => {
    tokenStore.removeToken();
    userInfoStore.removeInfo();
    examStore.clearAnswers();
    router.push("/");
  };
</script>

<template>
  <el-container class="layout-container">
    <!-- 左侧菜单 -->
    <el-aside width="200px">
      <div class="el-aside__logo"></div>
      <el-menu
        active-text-color="#ffd04b"
        background-color="rgb(2, 102, 203)"
        text-color="#fff"
        router
        :default-active="activeMenu"
      >
        <el-menu-item index="/student/zhushou">
          <el-icon>
            <Monitor />
          </el-icon>
          <span>智能学习助手</span>
        </el-menu-item>
        <el-menu-item index="/student/realTimeAssessment">
          <el-icon>
            <Timer />
          </el-icon>
          <span>实时练习测评</span>
        </el-menu-item>
        <el-menu-item index="/student/myTeacher">
          <el-icon>
            <Notebook />
          </el-icon>
          <span>我的老师</span>
        </el-menu-item>
        <el-sub-menu index="/student/myExam">
          <template #title>
            <el-icon>
              <DataLine />
            </el-icon>
            <span style="font-size: 16px">考核</span>
          </template>
          <el-menu-item index="/student/myExam">
            <span>我的考核</span>
          </el-menu-item>
          <el-menu-item index="/student/wrongAnswerBook">
            <span>错题本</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/student/ziyuan">
          <el-icon>
            <Files />
          </el-icon>
          <span>资源大全</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <!-- 右侧主区域 -->
    <el-container>
      <!-- 头部区域 -->
      <el-header>
        <div></div>
        <el-dropdown placement="bottom-end">
          <span class="el-dropdown__box">
            <el-avatar
              v-if="userInfoStore.info?.avatarUrl"
              :src="userInfoStore.info.avatarUrl"
            />
            <el-avatar
              v-else
              :icon="UserFilled"
            />
            <span style="margin-left: 10px">{{
              userInfoStore.info?.realName || "用户"
            }}</span>
            <el-icon>
              <ArrowDownBold />
            </el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu style="text-align: center">
              <el-dropdown-item
                command="profile"
                @click="checkInfo"
                >个人信息</el-dropdown-item
              >
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item
                command="logout"
                @click="logout"
                >退出登录</el-dropdown-item
              >
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <!-- 中间区域 -->
      <el-main>
        <div
          style="
            width: 100%;
            height: 100%;
            background-color: rgb(240, 240, 240);
          "
        >
          <router-view></router-view>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<style lang="scss" scoped>
  .layout-container {
    height: 100vh;

    .el-aside {
      background-color: rgb(2, 102, 203);

      &__logo {
        height: 60px;
      }

      .el-menu {
        border-right: none;
      }
      .el-menu-item {
        font-size: 16px;
      }
      .el-menu-item.is-active {
        background-color: rgb(240, 240, 240);
        color: rgb(2, 102, 203);
      }
    }

    .el-header {
      background-color: #fff;
      display: flex;
      align-items: center;
      justify-content: space-between;

      .el-dropdown__box {
        display: flex;
        align-items: center;

        .el-icon {
          color: #999;
          margin-left: 10px;
        }

        &:active,
        &:focus {
          outline: none;
        }
      }
    }
    .el-main {
      padding: 0;
      background-color: rgb(240, 240, 240);
    }
    // .el-footer {
    //   display: flex;
    //   align-items: center;
    //   justify-content: center;
    //   font-size: 14px;
    //   color: #666;
    // }
  }
</style>
