<script setup>
  // 原有代码保持不变
  import { ref, onMounted } from "vue";
  import { ElMessage } from "element-plus";
  import { Lock, Hide } from "@element-plus/icons-vue";
  import {
    getAdminService,
    updatePasswordService,
    banAccountService,
  } from "@/api/admin";

  const resources = ref([]);
  const loading = ref(false);

  // 获取管理员列表
  const fetchData = async () => {
    loading.value = true;
    try {
      const res = await getAdminService();

      if (res.data.code === 200) {
        resources.value = res.data.data;
      }
    } catch (error) {
      console.error("获取管理员数据失败", error);
      // ElMessage.error("获取管理员数据失败");
    } finally {
      loading.value = false;
    }
  };
  const formatDate = (dateString) => {
    if (!dateString) return "";
    return dateString.split("T")[0];
  };

  onMounted(() => {
    fetchData();
  });

  // 修改密码
  const dialogVisible = ref(false);
  const currentUserId = ref("");
  const newPassword = ref("");
  const confirmPassword = ref("");

  // 修改密码方法
  const editPassword = (row) => {
    dialogVisible.value = true;
    currentUserId.value = row.id;
    newPassword.value = "";
    confirmPassword.value = "";
  };

  // 提交修改密码
  const validatePassword = (password) => {
    if (!password) {
      return "密码不能为空";
    }
    if (password.length < 8) {
      return "密码长度不能少于8位";
    }
    if (password.length > 16) {
      return "密码长度不能大于16位";
    }
    return "";
  };
  // 提交修改密码
  const handleSubmit = async () => {
    if (newPassword.value !== confirmPassword.value) {
      ElMessage.error("两次输入的密码不一致");
      return;
    }
    const passwordError = validatePassword(newPassword.value);
    if (passwordError) {
      ElMessage.error(passwordError);
      return;
    }
    try {
      const res = await updatePasswordService({
        userId: currentUserId.value,
        newPassword: newPassword.value,
        confirmPassword: confirmPassword.value,
      });

      if (res.data.code === 200) {
        ElMessage.success("密码修改成功");
        dialogVisible.value = false;
      }
    } catch (error) {
      console.error("修改密码失败", error);
      // ElMessage.error("修改密码失败");
    }
  };

  // 封禁账号
  const banAccount = async (row) => {
    try {
      const res = await banAccountService(row.id);

      if (res.data.code === 200) {
        ElMessage.success("账号已封禁");
        fetchData();
      }
    } catch (error) {
      console.error("操作失败", error);
      // ElMessage.error("操作失败");
    }
  };
</script>

<template>
  <div class="resource-container">
    <div style="background-color: rgb(246, 247, 249); height: 95%">
      <el-table
        :data="resources"
        border
        style="width: 100%"
        class="resource-table"
        v-loading="loading"
      >
        <el-table-column
          label="序号"
          width="130"
          align="center"
        >
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column
          prop="realName"
          label="姓名"
          width="220"
          align="left"
        />
        <el-table-column
          prop="username"
          label="用户名"
          width="250"
          align="left"
        />
        <el-table-column
          prop="phone"
          label="手机号码"
          width="250"
          align="left"
        />
        <el-table-column
          prop="lastLogin"
          label="最后登录时间"
          width="200"
          align="left"
        >
          <template #default="{ row }">
            {{ formatDate(row.lastLogin) }}
          </template>
        </el-table-column>
        <el-table-column
          prop="status"
          label="账号状态"
          align="right"
        >
          <template #default="{ row }">
            <div
              style="
                display: flex;
                justify-content: flex-end;
                gap: 12px;
                align-items: center;
              "
            >
              <el-button
                type="text"
                size="16"
                style="
                  background: rgb(196, 235, 252);
                  width: 120px;
                  height: 30px;
                  border-radius: 30px;
                  color: rgb(2, 102, 203);
                  font-size: 16px;
                "
                @click="editPassword(row)"
              >
                修改密码
              </el-button>
              <el-button
                type="text"
                size="16"
                style="
                  width: 120px;
                  height: 30px;
                  border-radius: 30px;
                  color: rgb(255, 64, 66);
                  background: rgb(254, 200, 213);
                  font-size: 16px;
                  margin-left: 0px;
                "
                @click="banAccount(row)"
              >
                封禁账号
              </el-button>
            </div>
          </template></el-table-column
        >
      </el-table>
    </div>
  </div>

  <!-- 修改密码 -->
  <el-dialog
    v-model="dialogVisible"
    title="修改密码"
    width="350px"
    :close-on-click-modal="false"
  >
    <template #title>
      <div class="dialog-title">
        <span
          style="
            display: inline-block;
            height: 16px;
            width: 3px;
            border-radius: 3px;
            background-color: rgb(2, 102, 203);
            vertical-align: middle;
            margin-right: 4px;
          "
        ></span
        >修改密码
      </div>
    </template>
    <el-form>
      <el-form-item>
        <el-input
          v-model="newPassword"
          type="password"
          :prefix-icon="Lock"
          :suffix-icon="Hide"
          placeholder="请输入密码"
        />
      </el-form-item>
      <el-form-item>
        <el-input
          v-model="confirmPassword"
          type="password"
          :prefix-icon="Lock"
          :suffix-icon="Hide"
          placeholder="请再次输入密码"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button
        type="primary"
        @click="handleSubmit"
        color="rgb(2,102,203)"
        >确定</el-button
      >
    </template>
  </el-dialog>
</template>

<style lang="scss" scoped>
  .resource-container {
    padding: 20px;
    background-color: rgb(240, 240, 240);
    border-radius: 4px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
    height: 95%;

    .top-area {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
    }

    .resource-header {
      .filter-area {
        display: flex;
        align-items: center;

        .search-input {
          width: 200px;
          margin-right: 10px;
        }

        .display-selector {
          display: flex;
          align-items: center;
          margin-right: 10px;
          width: 70px;

          .label {
            color: #606266;
            font-size: 14px;
            margin-right: 8px;
          }

          .size-select {
            width: 73px;

            :deep(.el-input__inner) {
              padding-left: 8px;
              padding-right: 25px;
            }
          }
        }

        .show-text {
          display: inline-block;
          width: autos;
          margin-right: 10px;
          color: #666;
        }

        .subject-select {
          width: 180px;
        }
      }
    }

    .resource-table {
      margin-bottom: 20px;
    }
  }
</style>
