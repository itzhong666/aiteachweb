<script setup>
  import { ref, onMounted } from "vue";
  import { Search, Download, Delete } from "@element-plus/icons-vue";
  import { userSubjectService } from "@/api/user";
  import { ElMessage } from "element-plus";
  import { queryPPTService, deletePPTService } from "@/api/teacher";

  const selectedSubject = ref("");
  const searchText = ref("");
  const pageSize = ref(13);
  const pageSizes = ref([10, 13, 20, 50, 100]);
  const current = ref(1);
  const loading = ref(false);
  const total = ref(0);

  const subjects = ref([{ value: "all", label: "全部学科" }]);
  const resources = ref([]);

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
      ElMessage.error("获取学科数据失败");
    }
  };
  // 分页查询PPT
  const fetchPPT = async () => {
    loading.value = true;
    try {
      const res = await queryPPTService({
        subjectId: selectedSubject.value,
        name: searchText.value,
        pageNum: current.value,
        pageSize: pageSize.value,
      });

      if (res.data.code === 200) {
        resources.value = res.data.data;
        total.value = res.data.data.total || 0;
      } else {
        // ElMessage.error("获取PPT失败");
      }
    } catch (error) {
      console.error("获取PPT失败", error);
      // ElMessage.error("获取PPT失败");
    } finally {
      loading.value = false;
    }
  };
  const formatDate = (dateString) => {
    if (!dateString) return "";
    return dateString.split(" ")[0];
  };

  onMounted(() => {
    fetchSubjects();
    fetchPPT();
  });
  //分页
  const handleCurrentChange = (val) => {
    current.value = val;
    fetchPPT();
  };

  // 页面大小变化处理
  const handleSizeChange = (size) => {
    pageSize.value = size;
    fetchPPT();
  };

  //搜索
  const handleSearch = () => {
    current.value = 1;
    fetchPPT();
  };

  //重置
  const handleReset = () => {
    searchText.value = "";
    selectedSubject.value = "";
    current.value = 1;
    fetchPPT();
  };

  //下载
  const handleDownload = (row) => {
    if (!row.pptUrl) {
      ElMessage.warning("该资源没有可下载的文件");
      return;
    }

    try {
      const link = document.createElement("a");
      link.href = row.pptUrl;
      link.download = row.name || "download";
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);

      ElMessage.success("开始下载");
    } catch (error) {
      console.error("下载失败", error);
      // ElMessage.error("下载失败");
    }
  };

  //删除
  // 删除PPT
  const handleDelete = async (row) => {
    try {
      const id = row.id;
      const res = await deletePPTService(id);

      if (res.data.code === 200) {
        ElMessage.success("删除成功");
        fetchPPT();
      }
    } catch (error) {
      console.error("删除PPT失败", error);
      // ElMessage.error("删除PPT失败");
    }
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
          <div style="width: 200px">
            <el-select
              v-model="selectedSubject"
              placeholder="选择学科"
              class="subject-select"
              @change="handleSearch"
            >
              <el-option
                v-for="item in subjects"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
          <el-input
            v-model="searchText"
            placeholder="搜索名称"
            class="search-input"
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
          />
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
        style="width: 100%"
        class="resource-table"
        v-loading="loading"
        empty-text="暂无数据"
      >
        <el-table-column
          label="序号"
          width="150"
          align="center"
        >
          <template #default="{ $index }">
            {{ $index + 1 + (current - 1) * pageSize }}
          </template>
        </el-table-column>
        <el-table-column
          prop="subjectName"
          label="学科"
          width="350"
          align="left"
        />
        <el-table-column
          prop="name"
          label="课程名称"
          width="370"
          align="left"
        />
        <el-table-column
          prop="createdAt"
          label="创建时间"
          align="left"
        >
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          width="230"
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
              <el-icon
                size="large"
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
                <Download />
              </el-icon>

              <el-icon
                size="large"
                style="
                  cursor: pointer;
                  color: rgb(255, 64, 66);
                  background: rgb(254, 200, 213);
                  width: 28px;
                  height: 28px;
                  border-radius: 14px;
                "
                @click="handleDelete(row)"
              >
                <Delete />
              </el-icon>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-area">
        <el-pagination
          :page-size="pageSize"
          :current-page="current"
          :total="total"
          layout="prev, pager, next,jumper"
          background
          class="custom-pagination"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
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
          width: 250px;
          margin-right: 10px;
        }

        .display-selector {
          display: flex;
          align-items: center;
          margin-right: 10px;
          width: 70px;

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

      :deep(.el-table__header) {
        th {
          font-weight: bold;
        }
      }

      :deep(.el-table__cell) {
        padding: 12px 0;
        .cell {
          padding-left: 10px;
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
