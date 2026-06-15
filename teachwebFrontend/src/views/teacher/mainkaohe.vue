<script setup>
  import { ref, onMounted } from "vue";
  import { Search, Management } from "@element-plus/icons-vue";
  import {
    viewAssessmentService,
    getStudentRecordService,
    evaluateAssessmentService,
    getEvaluationAssessmentService,
  } from "@/api/teacher";
  import { userSubjectService } from "@/api/user";
  import { ElMessage } from "element-plus";
  import { useRoute, useRouter } from "vue-router";

  const route = useRoute();
  const router = useRouter();

  // 考核列表数据
  const examList = ref([]);

  // 学科选项
  const subjects = ref([]);

  const selectedSubject = ref("");
  const searchText = ref("");
  const dialogVisible = ref(false);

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
  //考核信息
  const fetchData = async () => {
    try {
      const res = await viewAssessmentService({
        name: searchText.value,
        subjectId: selectedSubject.value,
      });

      if (res.data.code === 200) {
        examList.value = res.data.data;
      }
    } catch (error) {
      console.error("获取考核列表失败:", error);
    }
  };

  // 初始化时调用
  onMounted(async () => {
    await fetchData();
    await fetchSubjects();
  });

  // 搜索方法
  const handleSearch = () => {
    fetchData();
  };

  // 重置方法
  const handleReset = () => {
    searchText.value = "";
    selectedSubject.value = "";
    fetchData();
  };

  // 查看试题
  const viewQuestions = (exam) => {
    console.log("查看试题:", exam);
    router.push({
      path: "/teacher/checkAnswer",
      query: {
        id: exam.id,
      },
    });
  };

  // 查看学生做题情况
  const searchResult = ref([]);
  const loadingSearch = ref(false);
  const viewStudentStats = async (exam) => {
    dialogVisible.value = true;
    loadingSearch.value = true;
    try {
      const id = exam.id;
      const res = await getStudentRecordService(id);
      if (res.data.code === 200) {
        searchResult.value = res.data.data.map((item) => ({
          realName: item.realName,
          majorName: item.majorName,
          className: item.className,
          homeworkId: item.homeworkId,
          score: item.score,
        }));
      }
    } catch (error) {
      console.error("获取学生记录失败:", error);
      // ElMessage.error("获取学生记录失败");
    } finally {
      loadingSearch.value = false;
    }
  };

  // 生成评语
  const commentDialogVisible = ref(false);
  const commentText = ref("");
  const hasComment = ref(false);
  const currentExamId = ref(null);

  // 查看评语
  const generateComments = async (exam) => {
    currentExamId.value = exam.id;
    commentDialogVisible.value = true;
    try {
      const id = currentExamId.value;
      const res = await getEvaluationAssessmentService(id);
      if (res.data.code === 200 && res.data.data) {
        commentText.value = res.data.data;
        hasComment.value = true;
      } else {
        commentText.value = "";
        hasComment.value = false;
      }
    } catch (error) {
      console.error("获取评语失败:", error);
    }
  };

  //生成评语
  const handleGenerateComment = async () => {
    if (!currentExamId.value) {
      ElMessage.warning("请选择考核");
      return;
    }

    try {
      const res = await evaluateAssessmentService({
        homeworkId: currentExamId.value,
      });

      if (res.data.code === 200) {
        ElMessage.success("评语生成中，请稍后刷新查看");
        // 设置轮询获取评语
        const pollComment = async () => {
          try {
            const getRes = await getEvaluationAssessmentService(
              currentExamId.value
            );
            if (getRes.data.code === 200 && getRes.data.data) {
              commentText.value = getRes.data.data;
              hasComment.value = true;
              return true;
            }
            return false;
          } catch (error) {
            console.error("获取评语失败:", error);
            return false;
          }
        };

        // 每2秒检查一次，最多检查5次
        let attempts = 0;
        const interval = setInterval(async () => {
          attempts++;
          const success = await pollComment();
          if (success || attempts >= 5) {
            clearInterval(interval);
            if (!success) {
              ElMessage.info("评语生成可能需要更多时间，请稍后手动刷新");
            }
          }
        }, 2000);
      } else {
        // ElMessage.info(res.data.message || "生成评语失败");
      }
    } catch (error) {
      console.error("生成评语失败:", error);
      // ElMessage.error("生成评语失败，请稍后重试");
    }
  };
</script>

<template>
  <div class="exam-list-container">
    <div class="filter-area">
      <span class="show-text">搜索：</span>

      <div style="width: 180px">
        <el-select
          v-model="selectedSubject"
          placeholder="选择学科"
          class="subject-select"
          @change="fetchData"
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
        placeholder="搜索考核名称"
        class="search-input"
        :prefix-icon="Search"
        clearable
        style="margin-right: 10px; margin-left: 10px; width: 280px"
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
    <div class="container">
      <div class="exam-list">
        <el-card
          v-for="(exam, index) in examList"
          :key="index"
          class="exam-card"
          shadow="hover"
        >
          <!-- 卡片内容 -->
          <div class="card-wrapper">
            <div class="management-icon">
              <el-icon :size="70"><Management /></el-icon>
            </div>

            <div
              class="card-content"
              :data="examList"
            >
              <h3 prop="name">{{ exam.name }}</h3>
              <p prop="subjectame">{{ exam.subjectName }}</p>
              <div class="action-buttons">
                <el-button
                  type="text"
                  @click="viewQuestions(exam)"
                  >查看试题</el-button
                >
                <el-button
                  type="text"
                  @click="viewStudentStats(exam)"
                  >学生做题情况</el-button
                >
                <el-button
                  type="text"
                  @click="generateComments(exam)"
                  >生成评语</el-button
                >
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>

  <!-- 学生做题情况弹窗 -->
  <el-dialog
    v-model="dialogVisible"
    title="学生做题情况"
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
        >学生做题情况
      </div>
    </template>

    <el-table
      :data="searchResult"
      style="width: 100%"
      border
      v-loading="loadingSearch"
      empty-text="暂无搜索结果"
      @click="handleSubmitBind()"
      @row-click="handleRowClick"
      :row-class-name="getRowClassName"
    >
      <el-table-column
        prop="realName"
        label="姓名"
        width="120"
        align="left"
      />

      <el-table-column
        prop="majorName"
        label="专业"
        width="120"
        align="left"
      />
      <el-table-column
        prop="className"
        label="班级"
        width="120"
        align="left"
      />
      <el-table-column
        prop="score"
        label="分数"
        align="left"
      />
    </el-table>
  </el-dialog>

  <!-- 评语弹窗 -->
  <el-dialog
    v-model="commentDialogVisible"
    title="考核评语"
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
        ></span>
        考核评语
      </div>
    </template>

    <div
      v-if="hasComment"
      class="comment-content"
    >
      {{ commentText }}
    </div>
    <div
      v-else
      class="no-comment"
    >
      <p>暂无评语</p>
      <el-button
        type="primary"
        style="background-color: rgb(2, 102, 203)"
        @click="handleGenerateComment"
        :loading="loadingGenerateComment"
      >
        生成评语
      </el-button>
    </div>
  </el-dialog>
</template>

<style lang="scss" scoped>
  .exam-list-container {
    padding: 20px;
    display: flex;
    flex-direction: column;
    height: 100%;
    box-sizing: border-box;

    .search-area {
      margin-bottom: 20px;
    }
    .container {
      background-color: rgb(246, 247, 249);
      padding: 20px;
      margin-top: 20px;
      height: 100%;
      flex: 1;
      overflow-y: auto;
      .exam-list {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
        gap: 10px;

        .exam-card {
          height: 130px;
          background: url("@/assets/背景.png") no-repeat center center;
          background-size: cover;
          border-radius: 4px;
          border-color: transparent;
          transition: all 0.3s;
          :deep(.el-card__body) {
            padding: 10px !important;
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

              .action-buttons {
                text-decoration: underline #0266cb;
                :deep(.el-button) {
                  color: #0266cb !important;
                }
                display: flex;
                justify-content: space-between;
                margin-top: 5px;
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
    }
  }
  .comment-content {
    padding: 20px;
    background: #fff;
    border-radius: 4px;
    line-height: 1.6;
  }

  .no-comment {
    text-align: center;
    padding: 20px;

    p {
      margin-bottom: 20px;
      color: #666;
    }
  }
</style>
