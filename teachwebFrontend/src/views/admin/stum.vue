<script setup>
  // 原有代码保持不变
  import { ref, onMounted } from "vue";
  import { Search, Lock, Hide } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { userDepartmentService, userMajorService } from "../../api/user.js";
  import {
    banAccountService,
    getStudentService,
    updatePasswordService,
  } from "../../api/admin";

  const pageSize = ref(13);
  const pageSizes = ref([10, 13, 20, 50, 100]);
  const current = ref(1);
  const searchName = ref("");
  const searchWorkId = ref("");
  const selectedDepartmentId = ref("");
  const selectedMajorId = ref("");
  const loading = ref(false);
  const resources = ref([]);
  const total = ref(0);

  const departments = ref([]);
  const majors = ref([]);

  // 获取学院数据
  const fetchDepartments = async () => {
    try {
      const res = await userDepartmentService({
        currentPage: 1,
        pageSize: 1000,
      });
      if (res.data.code === 200) {
        departments.value = res.data.data.map((item) => ({
          value: item.id,
          label: item.departmentName,
        }));
      }
    } catch (error) {
      console.error("获取学院数据失败", error);
      // ElMessage.error("获取学院数据失败");
    }
  };

  // 获取专业数据
  const fetchMajors = async (departmentId) => {
    if (!departmentId) {
      majors.value = [];
      selectedMajorId.value = "";
      return;
    }

    try {
      const res = await userMajorService({
        currentPage: 1,
        pageSize: 1000,
        departmentId: departmentId,
      });
      if (res.data.code === 200) {
        majors.value = res.data.data.map((item) => ({
          value: item.id,
          label: item.majorName,
        }));
      }
    } catch (error) {
      console.error("获取专业数据失败", error);
      // ElMessage.error("获取专业数据失败");
    }
  };

  // 学院选择变化时触发
  const handleDepartmentChange = (val) => {
    selectedMajorId.value = "";
    fetchMajors(val);
  };
  // 获取学生列表
  const fetchData = async () => {
    loading.value = true;
    try {
      const res = await getStudentService({
        realName: searchName.value,
        workId: searchWorkId.value,
        departmentId: selectedDepartmentId.value,
        majorId: selectedMajorId.value,
        current: current.value,
        pageSize: pageSize.value,
      });

      if (res.data.code === 200) {
        resources.value = res.data.data;
        total.value = res.data.data.total || 0;
      }
    } catch (error) {
      console.error("获取学生数据失败", error);
      // ElMessage.error("获取学生数据失败");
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
    fetchDepartments();
  });
  const handleSearch = () => {
    current.value = 1;
    fetchData();
  };

  // 重置功
  const handleReset = () => {
    searchName.value = "";
    searchWorkId.value = "";
    selectedDepartmentId.value = "";
    selectedMajorId.value = "";
    current.value = 1;
    fetchData();
  };

  // 分页
  const handleCurrentChange = (val) => {
    current.value = val;
    fetchData();
  };

  // 页面大小变化处理
  const handleSizeChange = (size) => {
    pageSize.value = size;
    current.value = 1;
    fetchData();
  };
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

  // 密码校验规则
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
      const id = row.id;
      const res = await banAccountService(id);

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
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->

<template>
  <div class="resource-container">
    <div class="top-area">
      <div class="resource-header">
        <div class="filter-area">
          <span class="show-text">展示：</span>
          <div class="display-selector">
            <el-select
              v-model="pageSize"
              class="size-select"
              popper-class="size-select-popper"
              @change="handleSizeChange"
            >
              <el-option
                v-for="size in pageSizes"
                :key="size"
                :label="size"
                :value="size"
              />
            </el-select>
          </div>

          <el-input
            v-model="searchName"
            placeholder="搜索姓名"
            class="search-input"
            :prefix-icon="Search"
            style="margin-right: 10px; margin-left: 10px"
            @keyup.enter.native="handleSearch"
          />

          <el-input
            v-model="searchWorkId"
            placeholder="搜索学工号"
            class="search-input"
            :prefix-icon="Search"
            style="margin-right: 10px"
            @keyup.enter.native="handleSearch"
          />

          <el-select
            v-model="selectedDepartmentId"
            placeholder="选择学院"
            class="subject-select"
            style="margin-right: 10px"
            @change="handleDepartmentChange"
            clearable
          >
            <el-option
              v-for="dept in departments"
              :key="dept.value"
              :label="dept.label"
              :value="dept.value"
            />
          </el-select>

          <el-select
            v-model="selectedMajorId"
            placeholder="选择专业"
            class="subject-select"
            style="margin-right: 10px"
            :disabled="!selectedDepartmentId"
            clearable
          >
            <el-option
              v-for="major in majors"
              :key="major.value"
              :label="major.label"
              :value="major.value"
            />
          </el-select>

          <el-button
            type="primary"
            class="search-btn"
            color="rgb(2, 102, 203)"
            @click="handleSearch"
            >确定</el-button
          >
          <el-button
            class="reset-btn"
            color="rgb(255, 255, 255)"
            @click="handleReset"
            >重置</el-button
          >
        </div>
      </div>
    </div>

    <div style="background-color: rgb(246, 247, 249); height: 95%">
      <el-table
        :data="resources"
        border
        empty-text="暂无数据"
        style="width: 100%"
        class="resource-table"
        v-loading="loading"
      >
        <el-table-column
          label="序号"
          width="70"
          align="center"
        >
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column
          prop="realName"
          label="姓名"
          width="150"
          align="left"
        />
        <el-table-column
          prop="workId"
          label="学工号"
          width="200"
          align="left"
        />
        <el-table-column
          prop="phone"
          label="手机号码"
          width="200"
          align="left"
        />
        <el-table-column
          prop="genderId"
          label="性别"
          width="150"
          align="left"
        >
          <template #default="{ row }">
            {{ row.genderId === 0 ? "男" : row.genderId === 1 ? "女" : "未知" }}
          </template>
        </el-table-column>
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
          prop="statusId"
          label="账号状态"
          width="150"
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
                  background: transparent;
                  width: 80px;
                  height: 30px;
                  border-radius: 30px;
                  margin-right: 0px;
                  font-size: 16px;
                  color: rgb(2, 102, 203);
                  border: rgb(85, 169, 253) 1.5px solid;
                  cursor: default;
                "
                v-if="row.statusId === 0"
                >正常
              </el-button>
              <el-button
                type="text"
                size="16"
                style="
                  background: transparent;
                  width: 80px;
                  height: 30px;
                  border-radius: 30px;
                  margin-right: 0px;
                  font-size: 16px;
                  color: rgb(255, 64, 66);
                  border: rgb(254, 200, 213) 1.5px solid;
                  cursor: default;
                "
                v-else-if="row.statusId === 2"
                >封禁
              </el-button>
            </div>
          </template></el-table-column
        >
        <el-table-column
          prop="statusId"
          label="操作"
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
                  width: 110px;
                  height: 30px;
                  border-radius: 30px;
                  margin-right: 0px;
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
                  color: rgb(255, 64, 66);
                  background: rgb(254, 200, 213);
                  width: 110px;
                  height: 30px;
                  border-radius: 30px;
                  margin-right: 0px;
                  font-size: 16px;
                "
                @click="banAccount(row)"
              >
                封禁帐号
              </el-button>
            </div>
          </template></el-table-column
        >
      </el-table>
      <div class="pagination-area">
        <el-pagination
          :page-size="pageSize"
          :current-page="current"
          :total="total"
          :pager-count="10"
          layout="prev, pager, next,jumper"
          background
          class="custom-pagination"
          @current-change="handleCurrentChange"
        />
      </div>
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
  .pagination-area {
    display: flex;
    justify-content: center;

    :deep(.custom-pagination) {
      .el-pager {
        li.is-active {
          color: black;
          background-color: rgb(240, 242, 245);
          border-bottom: 3px solid rgb(2, 102, 203);
        }
      }

      .btn-prev,
      .btn-next {
        &:hover {
          color: rgb(2, 102, 203);
        }
      }
    }
  }
</style>
