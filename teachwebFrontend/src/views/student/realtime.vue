<script setup>
  import { ref, onMounted } from "vue";
  import {
    Search,
    Management,
    CirclePlus,
    Close,
    EditPen,
    Plus,
  } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { userSubjectService } from "@/api/user";
  import {
    queryQuestionBank,
    generateTest,
    createQuestionBank,
    updateQuestionBank,
    deleteQuestionBank,
  } from "@/api/student";
  import { queryHomework } from "@/api/user";
  import { useRouter } from "vue-router";
  const router = useRouter();

  const subjects = ref([{ value: "", label: "所有学科" }]);
  const selectedSubject = ref("");
  const searchText = ref("");
  const examList = ref([]);

  const fetchSubjects = async () => {
    try {
      const res = await userSubjectService({
        currentPage: 1,
        pageSize: 100,
      });
      if (res.data.code === 200) {
        subjects.value = [
          { value: "", label: "所有学科" },
          ...res.data.data.map((item) => ({
            value: item.subjectName,
            label: item.subjectName,
          })),
        ];
      }
    } catch (error) {
      console.error("获取学科列表失败:", error);
      // ElMessage.error("获取学科列表失败");
    }
  };
  // 获取考核数据

  const fetchData = async () => {
    try {
      let subjectId = "";
      if (selectedSubject.value) {
        const response = await userSubjectService({
          subjectName: selectedSubject.value,
        });
        if (response.data.code === 200 && response.data.data.length > 0) {
          subjectId = response.data.data[0].id;
        }
      }

      const res = await queryQuestionBank({
        current: 1,
        pageSize: 1000000,
        name: searchText.value,
        // subjectId: reponse.data.data[0].id,
        subjectId: subjectId,
      });

      if (res.data.code === 200) {
        examList.value = res.data.data.map((item) => ({
          ...item,
          id: item.id,
          status: item.status || 0,
        }));

        const uniqueSubjects = new Set();
        res.data.data.forEach((item) => {
          if (item.subjectName) {
            uniqueSubjects.add(item.subjectName);
          }
        });
        subjects.value = Array.from(uniqueSubjects).map((subject) => ({
          value: subject,
          label: subject,
        }));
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
    fetchData();
  };

  // 重置
  const handleReset = () => {
    selectedSubject.value = "";
    searchText.value = "";
    fetchData();
    fetchSubjects();
  };

  // 删除
  const deleteExam = async (exam) => {
    try {
      const id = exam.id;
      const res = await deleteQuestionBank(id);
      if (res.data.code === 200) {
        fetchData();
      }
    } catch (error) {
      console.error("删除失败:", error);
    }
  };
  //添加弹窗
  const form = ref({
    name: "",
    subjectId: "",
    description: "",
    score: "",
    time: "",
  });
  const dialogVisible = ref(false);
  const dialogSubjects = ref([]);

  const openDialog = async () => {
    dialogVisible.value = true;
    try {
      const res = await userSubjectService({
        currentPage: 1,
        pageSize: 10000,
      });
      if (res.data.code === 200) {
        dialogSubjects.value = res.data.data.map((item) => ({
          value: item.id,
          label: item.subjectName,
        }));
      }
    } catch (error) {
      console.error("获取学科列表失败:", error);
      // ElMessage.error("获取学科列表失败");
    }
  };
  const handleAdd = async () => {
    try {
      if (
        !form.value.name ||
        !form.value.subjectId ||
        !form.value.score ||
        !form.value.time
      ) {
        ElMessage.warning("请填写所有必填字段");
        return;
      }

      // 调用创建接口
      const res = await createQuestionBank({
        name: form.value.name,
        description: form.value.description,
        score: form.value.score,
        time: form.value.time,
        subjectId: form.value.subjectId,
      });

      if (res.data.code === 200) {
        ElMessage.success("添加成功");
        dialogVisible.value = false;
        form.value = {
          name: "",
          subjectId: "",
          score: "",
          time: "",
          description: "",
        };
        selectedSubject.value = "";
        searchText.value = "";
        await fetchData();
        console.log("Updated examList:", examList.value); // 调试
      } else {
        // ElMessage.error(res.data.msg || "添加失败");
      }
    } catch (error) {
      console.error("添加失败:", error);
      // ElMessage.error("添加失败");
    }
  };

  //编辑弹窗
  const editForm = ref({
    id: "",
    name: "",
    subjectId: "",
    description: "",
    score: "",
    time: "",
  });
  const editDialogVisible = ref(false);
  const loading = ref(false);
  const fetchDialogSubjects = async () => {
    try {
      const res = await userSubjectService({
        currentPage: 1,
        pageSize: 100,
      });
      if (res.data.code === 200) {
        dialogSubjects.value = res.data.data.map((item) => ({
          value: item.id,
          label: item.subjectName,
        }));
      }
    } catch (error) {
      console.error("获取学科列表失败:", error);
      // ElMessage.error("获取学科列表失败");
    }
  };

  // 打开编辑弹窗
  const editExam = async (exam) => {
    try {
      // 先获取当前卡片的 subject ID
      const response = await userSubjectService({
        subjectName: exam.subjectName,
      });

      if (response.data.code === 200 && response.data.data.length > 0) {
        const subjectId = response.data.data[0].id; // 获取 subjectId
        editForm.value = {
          id: exam.id,
          name: exam.name,
          subjectId: subjectId, // 设置 subjectId
          description: exam.description || "",
          score: exam.score,
          time: exam.time,
        };
        editDialogVisible.value = true;
        if (dialogSubjects.value.length === 0) {
          await fetchDialogSubjects(); // 确保学科列表加载完成
        }
      } else {
        // ElMessage.error("获取学科信息失败");
      }
    } catch (error) {
      console.error("获取学科信息失败:", error);
      // ElMessage.error("获取学科信息失败");
    }
  };

  // 提交编辑
  const handleEditSubmit = async () => {
    try {
      loading.value = true;
      const res = await updateQuestionBank({
        id: editForm.value.id,
        name: editForm.value.name,
        description: editForm.value.description,
        subjectId: editForm.value.subjectId, // 确保传了正确的 subjectId
        score: editForm.value.score,
        time: editForm.value.time,
      });

      if (res.data.code === 200) {
        ElMessage.success("修改成功");
        editDialogVisible.value = false;
        const index = examList.value.findIndex(
          (item) => item.id === editForm.value.id
        );
        if (index !== -1) {
          examList.value[index] = {
            ...examList.value[index],
            name: editForm.value.name,
            subjectId: editForm.value.subjectId,
            subjectName:
              dialogSubjects.value.find(
                (sub) => sub.value === editForm.value.subjectId
              )?.label || "", // 更新 subjectName
            description: editForm.value.description,
            score: editForm.value.score,
            time: editForm.value.time,
          };
        }
      } else {
        // ElMessage.error(res.data.msg || "修改失败");
      }
    } catch (error) {
      console.error("修改失败:", error);
      // ElMessage.error("修改失败");
    } finally {
      loading.value = false;
    }
  };
  //查看
  const checkDialogVisible = ref(false);
  const detailForm = ref({});

  const check = async (exam) => {
    checkDialogVisible.value = true;
    try {
      const id = exam.id;
      const res = await queryHomework(id);
      if (res.data.code === 200) {
        detailForm.value = Array.isArray(res.data.data)
          ? res.data.data[0]
          : res.data.data;
      }
    } catch (error) {
      console.error("获取题库详情失败:", error);
      // ElMessage.error("获取题库详情失败");
    }
  };

  //生成题目
  const generateDialogVisible = ref(false);
  const currentExamName = ref("");
  const currentExamSubject = ref("");
  const generateLoading = ref(false);
  const userNeed = ref("");
  const currentExamId = ref(0);
  const generateQuestions = async (row) => {
    currentExamId.value = row.id;
    currentExamName.value = row.name;
    currentExamSubject.value = row.subjectName;
    userNeed.value = ""; // 清空之前的输入
    generateDialogVisible.value = true;
  };

  const handleGenerateTest = async () => {
    if (!userNeed.value) {
      ElMessage.warning("请输入需求描述");
      return;
    }

    generateLoading.value = true;
    try {
      const res = await generateTest({
        need: userNeed.value,
        homeworkId: currentExamId.value,
      });

      if (res.data.code === 200) {
        ElMessage.success("正在生成题目，请稍后查看");
        generateDialogVisible.value = false;
        userNeed.value = ""; 
      } else {
        // ElMessage.error(res.data.message || "题目生成失败");
      }
    } catch (error) {
      // console.error("题目生成失败", error);
      if (
        error.response &&
        error.response.data.code === "GENERATE_TEST_ERROR"
      ) {
        ElMessage.warning("您已有正在生成的题目，请稍后再试");
      } else {
        // ElMessage.error("题目生成失败");
      }
    } finally {
      generateLoading.value = false;
    }
  };

  //去做题
  const startExam = async (exam) => {
    router.push({
      path: "/student/realTimeAssessment/question",
      query: {
        id: exam.id,
      },
    });
  };
</script>

<template>
  <div class="exam-list-container">
    <div class="top-area">
      <div class="filter-area">
        <span class="show-text">搜索：</span>

        <div style="width: 180px">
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
          placeholder="搜索题库名称"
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
      <div class="search-area">
        <el-button
          type="primary"
          class="add-btn"
          color="rgb(2, 102, 203)"
          @click="openDialog"
          ><el-icon><CirclePlus /></el-icon>添加</el-button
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
        >
          <!-- 卡片内容 -->
          <div class="card-wrapper">
            <div class="management-icon">
              <el-icon :size="70"><Management /></el-icon>
            </div>

            <div class="card-content">
              <h3
                @click="check(exam)"
                style="cursor: pointer"
              >
                {{ exam.name }}
              </h3>
              <p>{{ exam.subjectName }}</p>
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
                style="
                  display: flex;
                  justify-content: space-between;
                  margin-top: 5px;
                "
                v-else-if="exam.status === 1"
              >
                <div class="exam-info">
                  <span>总分{{ exam.score }}分·{{ exam.time }}分钟</span>
                </div>
                <el-button
                  class="action-btn"
                  @click="startExam(exam)"
                  style="
                    background-color: rgb(196, 235, 252);
                    border-color: rgb(196, 235, 252);
                    border-radius: 34px;
                    color: #0266cb;
                  "
                  >去做题 →</el-button
                >
              </div>
              <div class="secondary-actions">
                <el-button
                  type="text"
                  @click="deleteExam(exam)"
                  style="
                    padding-right: 25px;
                    border-right: rgb(196, 235, 252) 1px solid;
                    font-size: 14px;
                  "
                  ><el-icon><Close /></el-icon>删除</el-button
                >
                <el-button
                  type="text"
                  @click="editExam(exam)"
                  style="
                    padding-right: 25px;
                    border-right: rgb(196, 235, 252) 1px solid;
                    font-size: 14px;
                  "
                  ><el-icon><EditPen /></el-icon>编辑</el-button
                >
                <el-button
                  type="text"
                  @click="generateQuestions(exam)"
                  style="font-size: 14px"
                  ><el-icon><Plus /></el-icon>生成</el-button
                >
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>

  <!-- 添加弹窗 -->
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
        >添加
      </div>
    </template>
    <el-form
      :model="form"
      label-width="80px"
    >
      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>名称
        </template>
        <el-input
          v-model="form.name"
          placeholder="请输入"
        />
      </el-form-item>

      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>学科
        </template>
        <el-select
          v-model="form.subjectId"
          placeholder="请输入"
          style="width: 100%"
        >
          <el-option
            v-for="item in dialogSubjects"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>总分
        </template>
        <el-input
          v-model="form.score"
          placeholder="请输入"
        />
      </el-form-item>

      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>时长
        </template>
        <el-input
          v-model="form.time"
          placeholder="请输入"
        />
      </el-form-item>

      <el-form-item>
        <template #label> 描述 </template>
        <el-input
          v-model="form.description"
          type="textarea"
          rows="4"
          placeholder="请输入"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button
        type="primary"
        @click="handleAdd"
        color="rgb(2,102,203)"
        >确定</el-button
      >
    </template>
  </el-dialog>

  <!-- 编辑 -->
  <el-dialog
    v-model="editDialogVisible"
    title="编辑"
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
        >编辑
      </div>
    </template>
    <el-form
      :model="editForm"
      label-width="80px"
    >
      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>名称
        </template>
        <el-input
          v-model="editForm.name"
          placeholder="请输入"
        />
      </el-form-item>

      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>学科
        </template>
        <el-select
          v-model="editForm.subjectId"
          placeholder="请选择学科"
          style="width: 100%"
        >
          <el-option
            v-for="item in dialogSubjects.filter((sub) => sub.value !== 'all')"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>总分
        </template>
        <el-input
          v-model="editForm.score"
          placeholder="请输入"
          type="number"
        />
      </el-form-item>

      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>时长
        </template>
        <el-input
          v-model="editForm.time"
          placeholder="请输入"
          type="number"
        />
      </el-form-item>

      <el-form-item>
        <template #label> 描述 </template>
        <el-input
          v-model="editForm.description"
          type="textarea"
          rows="4"
          placeholder="请输入"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="editDialogVisible = false">取消</el-button>
      <el-button
        type="primary"
        @click="handleEditSubmit"
        color="rgb(2,102,203)"
        >确定</el-button
      >
    </template>
  </el-dialog>
  <!-- 详情弹窗 -->
  <el-dialog
    v-model="checkDialogVisible"
    title="详情"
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
      :model="detailForm"
      label-width="80px"
    >
      <el-form-item>
        <template #label> 名称 </template>
        <span style="color: black; font-weight: 400">{{
          detailForm.name
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 学科 </template>
        <span style="color: black; font-weight: 400">{{
          detailForm.subjectName
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 总分 </template>
        <span style="color: black; font-weight: 400">{{
          detailForm.score
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 时长 </template>
        <span style="color: black; font-weight: 400">{{
          detailForm.time
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 描述 </template>
        <span style="color: black; font-weight: 400">{{
          detailForm.description
        }}</span>
      </el-form-item>
    </el-form>
  </el-dialog>
  <!-- 生成题目弹窗 -->
  <el-dialog
    v-model="generateDialogVisible"
    title="生成题目"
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
        >生成题目
      </div>
    </template>
    <el-form label-width="80px">
      <el-form-item>
        <template #label> 名称 </template>
        <span style="color: black; font-weight: 400">{{
          currentExamName
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 学科 </template>
        <span style="color: black; font-weight: 400">{{
          currentExamSubject
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 需求描述 </template>
        <el-input
          v-model="userNeed"
          type="textarea"
          rows="4"
          placeholder="请输入题目生成需求描述"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="generateDialogVisible = false">取消</el-button>
      <el-button
        type="primary"
        color="rgb(2, 102, 203)"
        @click="handleGenerateTest"
        :loading="generateLoading"
        :disabled="generateLoading"
      >
        {{ generateLoading ? "生成中..." : "确定" }}
      </el-button>
    </template>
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
      margin-top: 10px;
      height: 100%;
      flex: 1;
      overflow-y: auto;
      .exam-list {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
        gap: 10px;

        .exam-card {
          //   height: 160px;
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

              .exam-info {
                font-size: 13px;
                margin: 10px 0;
              }
              .secondary-actions {
                display: flex;
                justify-content: space-between;
                margin-top: 5px;
                padding-top: 10px;
                :deep(.el-button) {
                  &:first-child {
                    color: rgb(255, 56, 60) !important;
                  }
                  display: flex;
                  color: rgb(2, 102, 203);
                  padding: 0 8px;
                  font-size: 13px;
                  &:hover {
                    color: rgb(85, 169, 253);
                  }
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
</style>
