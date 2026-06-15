<script setup>
  import { onMounted, ref } from "vue";
  import { CirclePlus, Search } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import {
    userBindService,
    userMyService,
    userUnbindService,
    userMyListService,
    userMajorService,
  } from "@/api/user";
  const selectedSubject = ref("");
  const searchText = ref("");
  const pageSize = ref(13);
  const pageSizes = ref([10, 13, 20, 50, 100]);
  const current = ref(1);
  const loading = ref(false);
  const total = ref(20);

  const subjects = ref([{ value: "", label: "全部专业" }]);

  const resources = ref([]);

  const handleSizeChange = (size) => {
    pageSize.value = size;
    fetchData();
  };

  const handleSearch = () => {
    current.value = 1;
    fetchData();
  };

  const handleReset = () => {
    searchText.value = "";
    selectedSubject.value = "";
    current.value = 1;
    fetchData();
  };

  const handleCurrentChange = (val) => {
    current.value = val;
    fetchData();
  };

  const handleUnbind = async (row) => {
    try {
      const res = await userUnbindService(row.id);
      console.log(row.id);

      console.log("取消绑定结果:", res);

      if (res.data.code === 200) {
        ElMessage.success("取消绑定成功");
        fetchData();
      } else {
        // ElMessage.error(res.data.message || "取消绑定失败");
      }
    } catch (error) {
      console.error("取消绑定请求失败:", error);
      // ElMessage.error("请求失败，请检查网络或联系管理员");
    }
  };

  // 获取学科数据
  const fetchSubjects = async () => {
    try {
      const res = await userMajorService({
        currentPage: 1,
        pageSize: 10000,
      });
      if (res.data.code === 200) {
        subjects.value = res.data.data.map((item) => ({
          value: item.id,
          label: item.majorName,
        }));
      }
    } catch (error) {
      console.error("获取专业数据失败", error);
      // ElMessage.error("获取专业数据失败");
    }
  };
  //分页查询学生
  const fetchData = async () => {
    loading.value = true;
    try {
      const res = await userMyService({
        current: current.value,
        size: pageSize.value,
        realName: searchText.value,
        majorId: selectedSubject.value,
      });

      if (res.data.code === 200) {
        resources.value = res.data.data;
        total.value = res.data.data.total || 0;
      } else {
        // ElMessage.error(res.message || "获取我的学生失败");
      }
    } catch (error) {
      console.error("获取我的学生失败", error);
      // ElMessage.error("获取我的学生失败");
    } finally {
      loading.value = false;
    }
  };
  onMounted(() => {
    fetchData();
    fetchSubjects();
  });

  //绑定弹窗
  const bangdingForm = ref({
    workId: "",
  });

  const bangdingDialogVisible = ref(false);
  const searchResult = ref([]);
  const loadingSearch = ref(false);

  const handleResetBind = async () => {
    bangdingForm.value.workId = "";
    fetchDataList();
  };
  const openDialog = () => {
    bangdingDialogVisible.value = true;
    searchResult.value = [];
    handleSearchStudent();
  };
  //搜索学生
  const handleSearchStudent = async () => {
    loadingSearch.value = true;
    try {
      const res = await userMyListService({
        workId: bangdingForm.value.workId,
      });
      console.log("搜索结果", res);
      if (res.data.code === 200) {
        searchResult.value = res.data.data;
        console.log("搜索结果", searchResult.value);
      } else {
        // ElMessage.error(res.data.message || "获取学生列表失败");
      }
    } catch (error) {
      console.error("获取学生列表失败", error);
      // ElMessage.error("获取学生列表失败");
    } finally {
      loadingSearch.value = false;
    }
  };

  //绑定确定
  const selectedTeacher = ref(null);
  const handleSubmitBind = async () => {
    if (!selectedTeacher.value) {
      ElMessage.warning("请先选择一位老师");
      return;
    }

    try {
      const res = await userBindService(selectedTeacher.value.id);
      if (res.data.code === 200) {
        ElMessage.success("绑定成功");
        fetchData();
        bangdingDialogVisible.value = false;
        selectedTeacher.value = null; // 清空选择
      } else {
        // ElMessage.error(res.data.message || "绑定失败");
      }
    } catch (error) {
      console.error("绑定失败", error);
      // ElMessage.error("绑定失败");
    } finally {
      loadingSearch.value = false;
    }
  };

  const handleRowClick = (row) => {
    selectedTeacher.value = row;
    console.log("选中老师:", row);
  };

  // 动态行类名
  const getRowClassName = ({ row }) => {
    return selectedTeacher.value?.id === row.id ? "selected-row" : "";
  };
</script>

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
            v-model="searchText"
            placeholder="搜索姓名"
            class="search-input"
            :prefix-icon="Search"
            clearable
            style="margin-right: 10px; margin-left: 10px"
          />
          <div style="width: 200px">
            <el-select
              v-model="selectedSubject"
              placeholder="选择专业"
              class="subject-select"
            >
              <el-option
                v-for="item in subjects"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>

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
      <div class="search-area">
        <el-button
          type="primary"
          class="add-btn"
          color="rgb(2, 102, 203)"
          @click="openDialog"
          ><el-icon><CirclePlus /></el-icon>绑定</el-button
        >
      </div>
    </div>
    <div style="background-color: rgb(246, 247, 249); height: 95%">
      <el-table
        :data="resources"
        empty-text="暂无数据"
        border
        style="width: 100%"
        class="resource-table"
        v-loading="loading"
      >
        <el-table-column
          label="序号"
          width="150"
          align="center"
        >
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column
          prop="realName"
          label="姓名"
          width="200"
          align="left"
        />
        <el-table-column
          prop="workId"
          label="学工号"
          width="300"
          align="left"
        />
        <el-table-column
          prop="schoolName"
          label="学校"
          width="250"
          align="right"
        />
        <el-table-column
          prop="majorName"
          label="专业"
          width="250"
          align="right"
        />
        <el-table-column
          label="操作"
          align="right"
        >
          <template #default="{ row }">
            <el-button
              type="text"
              size="16"
              style="
                background: rgb(196, 235, 252);
                width: 112px;
                height: 30px;
                border-radius: 30px;
              "
              @click="handleUnbind(row)"
            >
              取消绑定
            </el-button>
          </template>
        </el-table-column>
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

  <!-- //绑定弹窗 -->
  <el-dialog
    v-model="bangdingDialogVisible"
    title="修改"
    width="500px"
    style="background-color: rgb(246, 247, 249)"
    class="bangding-dialog"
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
        >绑定
      </div>
    </template>
    <div style="display: flex; margin-bottom: 20px">
      <el-input
        v-model="bangdingForm.workId"
        placeholder="请输入学工号"
        :prefix-icon="Search"
        style="flex: 1; margin-right: 10px"
      />
      <el-button
        type="primary"
        color="rgb(2, 102, 203)"
        @click="handleSearchStudent"
        :loading="loadingSearch"
      >
        搜索
      </el-button>
      <el-button
        class="reset-btn"
        color="rgb(255, 255, 255)"
        style="border: 1px solid rgb(227, 226, 232)"
        @click="handleResetBind"
        >重置</el-button
      >
    </div>

    <el-table
      :data="searchResult"
      border
      style="width: 100%"
      v-loading="loadingSearch"
      empty-text="暂无搜索结果"
      @click="handleSubmitBind()"
      @row-click="handleRowClick"
      :row-class-name="getRowClassName"
    >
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
        align="center"
      />
      <el-table-column
        prop="majorName"
        label="专业"
        align="center"
      />
    </el-table>
    <div style="margin-top: 20px; display: flex; justify-content: flex-end">
      <el-button
        class="reset-btn"
        color="rgb(2, 102, 203)"
        @click="handleSubmitBind()"
      >
        确定
      </el-button>
    </div>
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

      :deep(.el-table__cell) {
        .cell {
          padding-left: 10px;
          padding-right: 10px;
        }
      }
    }

    :deep(.el-table) {
      .el-button.el-button--text {
        color: rgb(2, 102, 203);
        &:hover {
          color: adjust-color(rgb(2, 102, 203), $lightness: -10%);
        }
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
  }
</style>
