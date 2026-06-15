<script setup>
  import { ref, onMounted } from "vue";
  import { Management, Close } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { userSubjectService } from "@/api/user";
  import {
    exportQuestionService,
    queryAssessmentPageService,
    queryCoursewareService,
    deleteQuestionService,
  } from "@/api/admin.js";
  import { useRouter } from "vue-router";
  const router = useRouter();
  const subjects = ref([{ value: "", label: "所有学科" }]);
  const selectedSubject = ref("");
  const examList = ref([]);
  const pageSize = ref(16);
  const current = ref(1);
  const total = ref(0);

  const handleCurrentChange = (val) => {
    current.value = val;
    fetchData();
  };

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
        total.value = res.data.total || examList.value.length;
      }
    } catch (error) {
      console.error("获取学科数据失败", error);
      // ElMessage.error("获取学科数据失败");
    }
  };

  // 获取数据
  const fetchData = async () => {
    try {
      const res = await queryAssessmentPageService({
        current: 1,
        size: 16,
        subjectId: selectedSubject.value,
      });

      if (res.data.code === 200) {
        examList.value = res.data.data.records || res.data.data || [];
        total.value = res.data.data.total || res.data.total || 0;
      } else {
        // ElMessage.error(res.data.message || "获取课件列表失败");
      }
    } catch (error) {
      console.error("获取考核列表失败:", error);
    }
  };
  onMounted(() => {
    fetchData();
    fetchSubjects();
  });
  // 搜索
  const handleSearch = () => {
    current.value = 1;
    fetchData();
  };

  // 重置
  const handleReset = () => {
    selectedSubject.value = "";
    current.value = 1;
    fetchData();
  };

  // 删除
  const deleteExam = async (exam) => {
    try {
      const id = exam.id;
      const res = await deleteQuestionService(id);
      if (res.data.code === 200) {
        fetchData();
      }
    } catch (error) {
      console.error("删除失败:", error);
    }
  };

  //查看
  const check = async (exam) => {
    router.push({
      path: "/admin/viewQuestion",
      query: {
        id: exam.id,
      },
    });
  };
  //导出
  const exportQuestion = async (exam) => {
    try {
      const id = exam.id;
      const res = await exportQuestionService(id);
      if (res.data.code === 200) {
        const link = document.createElement("a");
        link.href = res.data.data;
        link.download = `题目导出_${exam.name || id}.xlsx`;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        ElMessage.success("导出成功");
      } else {
        // ElMessage.error(res.data.message || "导出失败");
      }
    } catch (error) {
      console.error("导出失败:", error);
      // ElMessage.error("导出失败");
    }
  };
</script>

<template>
  <div class="exam-list-container">
    <div class="top-area">
      <div class="filter-area">
        <span class="show-text">搜索：</span>

        <div style="width: 180px; margin-right: 12px">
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
    <div class="container">
      <div class="exam-list">
        <el-card
          v-for="(exam, index) in examList"
          :key="index"
          class="exam-card"
          shadow="hover"
          empty-text="暂无数据"
        >
          <el-icon
            class="close-btn"
            @click.stop="deleteExam(exam)"
            ><Close
          /></el-icon>
          <!-- 卡片内容 -->
          <div class="card-wrapper">
            <div class="management-icon">
              <el-icon :size="70"><Management /></el-icon>
            </div>

            <div class="card-content">
              <h3 style="cursor: pointer">
                {{ exam.name }}
              </h3>
              <p>{{ exam.subjectName }}</p>
              <div
                style="
                  display: flex;
                  justify-content: space-between;
                  margin-top: 5px;
                "
              >
                <div class="action-buttons">
                  <el-button
                    type="text"
                    @click="check(exam)"
                    >查看题目</el-button
                  >
                  <el-button
                    type="text"
                    @click="exportQuestion(exam)"
                    >导出题目</el-button
                  >
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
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

<style lang="scss" scoped>
  .exam-list-container {
    padding: 20px;
    display: flex;
    flex-direction: column;
    height: 100%;
    box-sizing: border-box;
    .container {
      position: relative;
      background-color: rgb(246, 247, 249);
      padding: 20px;
      margin-top: 10px;
      height: 100%;
      flex: 1;
      overflow-y: auto;
      .exam-list {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
        gap: 10px;

        .exam-card {
          position: relative;
          //   height: 160px;
          background: url("@/assets/背景.png") no-repeat center center;
          background-size: cover;
          border-radius: 4px;
          border-color: transparent;
          transition: all 0.3s;
          :deep(.el-card__body) {
            padding: 10px !important;
          }
          .close-btn {
            position: absolute;
            top: 5px;
            right: 5px;
            color: red;
            cursor: pointer;
            font-size: 16px;
            z-index: 1;
            background-color: rgb(252, 211, 222);
            &:hover {
              color: darkred;
            }
          }

          .card-wrapper {
            display: flex;
            height: 100%;
            align-items: center;

            .management-icon {
              display: flex;
              align-items: center;
              justify-content: center;
              width: 40px;
              margin-right: 15px;
              margin-left: 10px;
              color: rgb(85, 169, 253);
            }

            &:hover {
              transform: translateY(-5px);
            }

            .card-content {
              flex: 1;
              padding: 10px 15px;
              height: 100%;
              display: flex;
              flex-direction: column;
              justify-content: center;

              h3 {
                margin: 0 0 5px 0;
                font-size: 16px;
                color: #333;
              }

              p {
                margin: 0 0 10px 0;
                font-size: 14px;
                color: #666;
              }

              .exam-info {
                font-size: 13px;
                margin: 10px 0;
              }
            }
          }
        }
      }
    }
  }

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
      margin-right: 10px;
    }
  }
  .top-area {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .action-buttons {
    text-decoration: underline #0266cb;
    :deep(.el-button) {
      color: #0266cb !important;
    }
    display: flex;
    margin-top: 5px;
  }

  .pagination-area {
    position: absolute;
    bottom: 50px;
    left: 43%;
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
