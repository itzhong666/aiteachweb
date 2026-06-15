<script setup>
  import router from "@/router";
  import {
    Connection,
    DataLine,
    ArrowDownBold,
    Files,
    User,
    View,
  } from "@element-plus/icons-vue";
  import { useUserInfoStore } from "@/stores/userInfo.js";
  import { useTokenStore } from "@/stores/token";
  import { computed } from "vue";
  import { useRoute } from "vue-router";

  const route = useRoute();

  const activeMenu = computed(() => {
    if (["/teacher/checkAnswer"].includes(route.path)) {
      return "/teacher/examReview";
    }
    if (["/teacher/pptDocument"].includes(route.path)) {
      return "/teacher/courseware";
    }
    return route.path;
  });

  // 获取用户信息存储
  const userInfoStore = useUserInfoStore();
  const tokenStore = useTokenStore();

  const checkInfo = () => {
    router.push("/teacher/teacherInfo");
  };
  const logout = () => {
    tokenStore.removeToken();
    userInfoStore.removeInfo();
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
        <el-menu-item index="/teacher/courseware">
          <el-icon>
            <Connection />
          </el-icon>
          <span>课件生成</span>
        </el-menu-item>
        <el-menu-item index="/teacher/viewPPT">
          <el-icon>
            <View />
          </el-icon>
          <span>查看PPT</span>
        </el-menu-item>
        <el-menu-item index="/teacher/myStudent">
          <el-icon>
            <User />
          </el-icon>
          <span>我的学生</span>
        </el-menu-item>
        <el-sub-menu index="/teacher/examManage">
          <template #title>
            <el-icon>
              <DataLine />
            </el-icon>
            <span style="font-size: 16px">考核</span>
          </template>
          <el-menu-item index="/teacher/examManage">
            <span>考题管理</span>
          </el-menu-item>
          <el-menu-item index="/teacher/examReview">
            <span>考核评估</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/teacher/ziyuan">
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
      <!-- 底部区域 -->
      <!-- <el-footer>大事件 ©2023 Created by 黑马程序员</el-footer> -->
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
