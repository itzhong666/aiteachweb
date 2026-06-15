<script setup>
  import { useRouter } from "vue-router";
  import { ref, onMounted } from "vue";
  import { Search, Management } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { queryAssessment } from "@/api/student";
  import { userSubjectService, queryHomework } from "@/api/user";

  const router = useRouter();
  // 考核列表数据
  const examList = ref([]);

  // 学科选项
  const subjects = ref([]);

  const selectedSubject = ref("");
  const searchText = ref("");
  //考核信息
  const fetchData = async () => {
    try {
      const reponse = await userSubjectService({
        subjectName: selectedSubject.value,
      });
      const res = await queryAssessment({
        name: searchText.value,
        subjectId: reponse.data.data[0].id,
      });
      if (res.data.code === 200) {
        examList.value = res.data.data.map((item) => ({
          ...item,
          id: item.id,
          status: item.status || 0,
        }));
        console.log(res.data.data);

        const uniqueSubjects = new Set();
        res.data.data.forEach((item) => {
          if (item.subjectName) {
            uniqueSubjects.add(item.subjectName);
          }
        });
        // 更新学科选项
        subjects.value = Array.from(uniqueSubjects).map((subject) => ({
          value: subject,
          label: subject,
        }));
      }
    } catch (error) {
      console.error("获取考核列表失败:", error);
    }
  };

  // 初始化时调用
  onMounted(() => {
    fetchData();
  });

  // 确定
  const handleSearch = async () => {
    fetchData();
  };

  // 重置
  const handleReset = () => {
    searchText.value = "";
    selectedSubject.value = "";
    fetchData();
  };

  // 查看结果
  const resultDialogVisible = ref(false);
  const resultData = ref({
    publisherName: "",
    score: "",
    comment: "",
  });

  const viewQuestions = async (exam) => {
    try {
      const res = await queryHomework(exam.id);
      if (res.data.code === 200) {
        resultData.value = {
          score: res.data.data.score || "暂无",
          comment: res.data.data.comment || "暂无评价",
          publisherName: res.data.data.publisherName || "暂无",
        };
        resultDialogVisible.value = true;
      }
    } catch (error) {
      console.error("获取考核结果失败:", error);
      // ElMessage.error("获取考核结果失败");
    }
  };

  // 查看学生做题情况
  const viewStudentStats = (exam) => {
    console.log("学生做题情况:", exam);
    router.push({
      path: "/student/anwserRecord",
      query: {
        id: exam.id,
      },
    });
  };

  //去考试
  const startExam = (exam) => {
    console.log("去考试:", exam);
    router.push({
      path: "/student/exam",
      query: {
        id: exam.id,
      },
    });
  };

  //查看弹窗
  const dialogVisible = ref(false);
  const form = ref({});

  const check = async (exam) => {
    dialogVisible.value = true;
    try {
      console.log(exam.id);

      const res = await queryHomework(exam.id);
      if (res.data.code === 200) {
        form.value = res.data.data;
      }
    } catch (error) {
      console.error("获取考核详情失败:", error);
      // ElMessage.error("获取考核详情失败");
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
        style="margin-right: 10px; margin-left: 10px"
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
              <h3
                @click="check(exam)"
                prop="name"
                style="cursor: pointer"
              >
                {{ exam.name }}
              </h3>
              <p prop="subjectName">{{ exam.subjectName }}</p>
              <div
                class="action-buttons"
                v-if="exam.status === 0"
              >
                <div class="action-buttons">
                  <el-button
                    type="text"
                    @click="viewQuestions(exam)"
                    >查看结果</el-button
                  >
                  <el-button
                    type="text"
                    @click="viewStudentStats(exam)"
                    >查看做题情况</el-button
                  >
                </div>
              </div>
              <div
                class="a-action-buttons"
                v-else-if="exam.status === 1"
              >
                <div class="a-action-buttons"></div>
                <span
                  class="score"
                  prop="score"
                  style="font-size: 14px"
                  >总分{{ exam.score }}分</span
                >
                <span
                  class="time"
                  prop="time"
                  style="font-size: 14px"
                  >{{ exam.time }}分钟</span
                >
                <el-button @click="startExam(exam)">去考试→</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>

  <!-- 查看详情 -->
  <el-dialog
    v-model="dialogVisible"
    title="添加"
    width="500px"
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
        >详情
      </div>
    </template>
    <el-form
      :data="form"
      label-width="80px"
    >
      <el-form-item>
        <template #label> 名称 </template>
        <span style="color: black; font-weight: 400">{{ form.name }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 学科 </template>
        <span style="color: black; font-weight: 400">{{
          form.subjectName
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 总分 </template>
        <span style="color: black; font-weight: 400">{{ form.score }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 时长 </template>
        <span style="color: black; font-weight: 400">{{ form.time }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 描述 </template>
        <span style="color: black; font-weight: 400">{{
          form.description
        }}</span>
      </el-form-item>
    </el-form>
  </el-dialog>
  <!-- 查看结果弹窗 -->
  <el-dialog
    v-model="resultDialogVisible"
    title="考核结果"
    width="500px"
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
        考核结果详情
      </div>
    </template>
    <el-form label-width="80px">
      <el-form-item label="得分">
        <span style="color: black; font-weight: 400">{{
          resultData.score
        }}</span>
      </el-form-item>
      <el-form-item label="评价">
        <span style="color: black; font-weight: 400">{{
          resultData.comment
        }}</span>
      </el-form-item>
      <el-form-item label="老师">
        <span style="color: black; font-weight: 400">{{
          resultData.publisherName
        }}</span>
      </el-form-item>
    </el-form>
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
                margin-top: 5px;
              }
              .a-action-buttons {
                display: flex;
                justify-content: space-between;
                margin-top: 5px;
                :deep(.el-button) {
                  background-color: rgb(196, 235, 252);
                  border-color: rgb(196, 235, 252);
                  border-radius: 34px;
                  color: #0266cb;
                }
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
</style>
