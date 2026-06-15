<script setup>
  import { useRouter } from "vue-router";
  import { ref, onMounted } from "vue";
  import { Search, Management, Close } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { queryErrorQuestionPage, deleteErrorQuestion } from "@/api/student";
  import { userSubjectService } from "@/api/user";

  const router = useRouter();
  // 搜索表单数据
  const searchForm = ref({
    subjectId: "",
    homeworkName: "",
    days: "",
  });
  // 分页数据
  const pagination = ref({
    current: 1,
    pageSize: 10,
    total: 0,
  });
  // 列表数据
  const examList = ref([]);
  // 学科选项
  const subjects = ref([]);
  // 时间选项
  const daysOptions = ref([
    { value: "", label: "全部时间" },
    { value: "7", label: "最近7天" },
    { value: "30", label: "最近30天" },
  ]);
  const selectedSubject = ref("");

  // 搜索方法
  const handleSearch = () => {
    searchForm.value.subjectId = selectedSubject.value;
    pagination.value.current = 1;
    fetchData();
  };

  // 重置方法
  const handleReset = () => {
    searchForm.value = {
      homeworkName: "",
      days: "",
    };
    selectedSubject.value = "";
    pagination.value.current = 1;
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
      }
    } catch (error) {
      console.error("获取学科数据失败", error);
      // ElMessage.error("获取学科数据失败");
    }
  };

  // 获取错题列表
  const fetchData = async () => {
    try {
      const res = await queryErrorQuestionPage({
        current: pagination.value.current,
        pageSize: pagination.value.pageSize,
        subjectId: searchForm.value.subjectId,
        homeworkName: searchForm.value.homeworkName,
        days: searchForm.value.days,
      });

      if (res.data.code === 200) {
        examList.value = res.data.data;
      }
    } catch (error) {
      console.error("获取错题列表失败:", error);
      // ElMessage.error("获取错题列表失败");
    }
  };
  onMounted(async () => {
    await fetchData();
    await fetchSubjects();
  });
  //删除
  const handleClose = async (exam) => {
    try {
      const id = exam.questionId;
      const res = await deleteErrorQuestion(id);
      console.log(exam.questionId);

      if (res.data.code === 200) {
        ElMessage.success("删除成功");
        await fetchData();
      }
    } catch (error) {
      console.error("删除失败", error);
      // ElMessage.error("删除失败");
    }
  };
  // 查看题目
  const checkAnswer = (exam) => {
    router.push({
      path: "/student/wrongAnswer",
      query: {
        id: exam.questionId,
      },
    });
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
        v-model="searchForm.homeworkName"
        placeholder="搜索考核名称"
        class="search-input"
        :prefix-icon="Search"
        clearable
        style="margin-right: 10px; margin-left: 10px; width: 280px"
      />
      <div style="width: 180px">
        <el-select
          v-model="searchForm.days"
          placeholder="选择时间"
          class="time-select"
        >
          <el-option
            v-for="item in daysOptions"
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
        style="margin-left: 10px"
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
          <el-icon
            class="close-btn"
            @click.stop="handleClose(exam)"
            ><Close
          /></el-icon>
          <!-- 卡片内容 -->
          <div class="card-wrapper">
            <div class="management-icon">
              <el-icon :size="70"><Management /></el-icon>
            </div>

            <div class="card-content">
              <h3>
                {{ exam.homeworkName }}·{{
                  exam.questionType === 1
                    ? "选择题"
                    : exam.questionType === 2
                    ? "判断题"
                    : exam.questionType === 3
                    ? "简答题"
                    : "填空题"
                }}{{ exam.innerId }}
              </h3>
              <p>{{ exam.subjectName }}</p>
              <div class="action-buttons">
                <span
                  class="create-time"
                  style="font-size: 13px; margin-top: 5px"
                >
                  创建时间：{{ exam.createdAt.split(" ")[0] }}
                </span>
                <el-button @click="checkAnswer(exam)"> 查看题目 </el-button>
              </div>
            </div>
          </div>
        </el-card>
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
          position: relative;
          height: 130px;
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

              .action-buttons {
                :deep(.el-button) {
                  background-color: rgb(196, 235, 252);
                  border-color: rgb(196, 235, 252);
                  border-radius: 34px;
                  color: #0266cb;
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
    .time-select {
      width: 180px;
    }
  }
</style>
