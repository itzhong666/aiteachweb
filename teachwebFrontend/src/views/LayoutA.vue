<script setup>
  import router from "@/router";
  import {
    DataAnalysis,
    User,
    ArrowDownBold,
    Files,
    Notification,
    Connection,
    Collection,
  } from "@element-plus/icons-vue";
  import { useTokenStore } from "@/stores/token";
  import { useRoute } from "vue-router";
  import { computed } from "vue";
  const route = useRoute();
  const tokenStore = useTokenStore();

  const activeMenu = computed(() => {
    if (["/admin/viewQuestion"].includes(route.path)) {
      return "/admin/questionManage";
    }
    return route.path;
  });
  // 获取用户信息存储
  const logout = () => {
    tokenStore.removeToken();
    router.push("/loginAdmin");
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
        <el-menu-item index="/admin/overview">
          <el-icon>
            <DataAnalysis />
          </el-icon>
          <span>大屏概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/lessonManage">
          <el-icon>
            <Connection />
          </el-icon>
          <span>课件管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/questionManage">
          <el-icon>
            <Collection />
          </el-icon>
          <span>题目管理</span>
        </el-menu-item>
        <el-sub-menu index="/admin/studentManage">
          <template #title>
            <el-icon>
              <User />
            </el-icon>
            <span style="font-size: 16px">用户管理</span>
          </template>
          <el-menu-item index="/admin/studentManage">
            <span>学生管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/teacherManage">
            <span>老师管理</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/admin/adminManage">
          <el-icon>
            <Notification />
          </el-icon>
          <span>管理员管理</span>
        </el-menu-item>

        <el-menu-item index="/admin/ziyuanA">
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
            <el-icon>
              <ArrowDownBold />
            </el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu style="text-align: center">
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
  }
</style>
