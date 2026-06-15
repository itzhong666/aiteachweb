<script setup>
  import { ref, onMounted } from "vue";
  import { Search, Download } from "@element-plus/icons-vue";
  import { userCourseService, userSubjectService } from "@/api/user";
  import { ElMessage } from "element-plus";

  const selectedSubject = ref("");
  const searchText = ref("");
  const pageSize = ref(13);
  const pageSizes = ref([10, 13, 20, 50, 100]); // 可选的每页条数
  const current = ref(1);
  const loading = ref(false);
  const total = ref(0);

  // 学科选择数据
  const subjects = ref([]);

  // 资源数据
  const resources = ref([]);

  // 获取学科数据
  const fetchSubjects = async () => {
    try {
      const res = await userSubjectService({
        currentPage: 1,
        pageSize: 10000,
      });
      if (res.data.code === 200) {
        subjects.value = res.data.data.map((item) => ({
          value: item.id,
          label: item.subjectName,
        }));
      }
    } catch (error) {
      console.error("获取学科数据失败", error);
      // ElMessage.error("获取学科数据失败");
    }
  };
  //获取课程
  const fetchCourse = async () => {
    loading.value = true;
    try {
      const res = await userCourseService({
        name: searchText.value,
        subjectId: selectedSubject.value,
        current: current.value,
        size: pageSize.value,
      });

      if (res.data.code === 200) {
        resources.value = res.data.data;
        total.value = res.data.data.total || 0;
      }
    } catch (error) {
      console.error("获取课程失败", error);
      // ElMessage.error("获取课程失败");
    } finally {
      loading.value = false;
    }
  };
  onMounted(() => {
    fetchSubjects();
    fetchCourse();
  });
  //下载
  const handleDownload = (row) => {
    if (row.docUrl) {
      window.open(row.docUrl, "_blank");
    }
  };

  //分页
  const handleCurrentChange = (val) => {
    current.value = val;
    fetchCourse();
  };
  // 页面大小变化处理
  const handleSizeChange = (size) => {
    pageSize.value = size;
    fetchCourse();
  };
  //搜索
  const handleSearch = () => {
    current.value = 1;
    fetchCourse();
  };

  // 处理选择建议项
  const handleSelect = (item) => {
    searchText.value = item.name;
    handleSearch();
  };

  //重置
  const handleReset = () => {
    searchText.value = "";
    selectedSubject.value = "";
    current.value = 0;
    fetchCourse();
    handleCurrentChange();
  };
</script>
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
          <div style="width: 180px">
            <el-select
              v-model="selectedSubject"
              placeholder="选择学科"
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
          <el-autocomplete
            v-model="searchText"
            placeholder="搜索名称"
            class="search-input"
            @select="handleSelect"
            clearable
            :prefix-icon="Search"
            @keyup.enter.native="handleSearch"
            style="margin-right: 10px; margin-left: 10px; width: 200px"
            :trigger-on-focus="false"
            ><template #default="{ item }">
              <div>{{ item.name }}</div>
            </template></el-autocomplete
          >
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
        empty-text="暂无数据"
        border
        style="width: 100%"
        class="resource-table"
        v-loading="loading"
      >
        <el-table-column
          label="序号"
          width="100"
          align="center"
        >
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column
          prop="subjectName"
          label="学科"
          width="250"
          align="left"
        />
        <el-table-column
          prop="name"
          label="名称"
          width="300"
          align="left"
        />
        <el-table-column
          prop="description"
          label="描述"
          align="left"
        />
        <el-table-column
          prop="docUrl"
          label="操作"
          width="190"
          align="right"
        >
          <template #default="{ row }">
            <el-button
              type="text"
              size="small"
              style="
                cursor: pointer;
                color: rgb(2, 102, 203);
                background: rgb(196, 235, 252);
                width: 28px;
                height: 28px;
                border-radius: 14px;
              "
              @click="handleDownload(row)"
            >
              <el-icon><Download /></el-icon>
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
</template>
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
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
          width: 300px;
          margin-right: 10px;

          :deep(.el-input__inner) {
            padding-left: 30px;
          }

          :deep(.el-icon) {
            left: 8px;
          }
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
              padding-right:16px;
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

    :deep(.el-table) {
      .el-button.el-button--text {
        padding: 0;
        .el-icon {
          font-size: 18px;
          color: rgb(2, 102, 203);
          &:hover {
            color: adjust-color(rgb(2, 102, 203), $lightness: -10%);
          }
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
            // background-color: rgb(2, 102, 203);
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
