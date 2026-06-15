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
  import { userSubjectService, userCourseService } from "@/api/user";
  import {
    updateCoursewareService,
    generateCoursewareService,
    queryCoursewarePageService,
    queryCoursewareService,
    deleteCoursewareService,
  } from "@/api/teacher";
  import { useRouter } from "vue-router";
  const router = useRouter();

  const subjects = ref([{ value: "", label: "所有学科" }]);
  const selectedSubject = ref("");
  const searchText = ref("");
  const examList = ref([]);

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

  // 获取考核数据
  const fetchData = async () => {
    try {
      const res = await queryCoursewarePageService({
        name: searchText.value,
        subjectId: selectedSubject.value,
        current: 1,
        size: 1000000,
      });

      if (res.data.code === 200) {
        examList.value = res.data.data;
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
      const res = await deleteCoursewareService(id);
      if (res.data.code === 200) {
        fetchData();
      }
    } catch (error) {
      console.error("删除失败:", error);
    }
  };
  //生成弹窗
  // 获取资源列表
  const fetchUserCourses = async () => {
    try {
      const res = await userCourseService({
        current: 1,
        size: 1000,
      });
      if (res.data.code === 200) {
        courses.value = res.data.data;
      }
    } catch (error) {
      console.error("获取课程列表失败:", error);
      // ElMessage.error("获取课程列表失败");
    }
  };
  const form = ref({
    need: "",
    name: "",
    subjectId: "",
    need: "",
  });
  const dialogVisible = ref(false);
  const dialogSubjects = ref([]);
  const courses = ref([]);
  const selectedCourseId = ref("");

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
      fetchUserCourses();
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
        !selectedCourseId.value ||
        !form.value.need
      ) {
        ElMessage.warning("请填写所有必填字段");
        return;
      }

      // 调用创建接口
      const res = await generateCoursewareService({
        name: form.value.name,
        need: form.value.need,
        documentId: selectedCourseId.value,
        subject_id: form.value.subjectId,
      });

      if (res.data.code === 200) {
        ElMessage.success("生成成功");
        dialogVisible.value = false;
        form.value = {
          need: "",
          name: "",
          subjectId: "",
        };
        selectedSubject.value = "";
        searchText.value = "";
        selectedCourseId.value = null;
        await fetchData();
      } else {
        // ElMessage.error(res.data.messge || "生成失败");
      }
    } catch (error) {
      console.error("生成失败:", error);
      // ElMessage.error(res.data.messge || "生成失败");
    }
  };

  //编辑弹窗
  const editForm = ref({
    id: "",
    teachingGoals: "",
    contentStructure: "",
    timeDistribution: "",
    projectTasks: "",
  });
  const editDialogVisible = ref(false);
  const loading = ref(false);

  // 打开编辑弹窗
  const editExam = async (exam) => {
    try {
      const res = await queryCoursewareService(exam.id);
      if (res.data.code === 200) {
        const detail = res.data.data;
        editForm.value = {
          id: detail.id,
          teachingGoals: detail.teachingGoals,
          contentStructure: detail.contentStructure,
          timeDistribution: detail.timeDistribution || "",
          projectTasks: detail.projectTasks,
        };
        editDialogVisible.value = true;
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
      const res = await updateCoursewareService({
        id: editForm.value.id,
        teachingGoals: editForm.value.teachingGoals,
        contentStructure: editForm.value.contentStructure,
        timeDistribution: editForm.value.timeDistribution,
        projectTasks: editForm.value.projectTasks,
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
            teachingGoals: editForm.value.teachingGoals,
            contentStructure: editForm.value.contentStructure,
            timeDistribution: editForm.value.timeDistribution,
            projectTasks: editForm.value.projectTasks,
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
      const res = await queryCoursewareService(id);
      if (res.data.code === 200) {
        detailForm.value = Array.isArray(res.data.data)
          ? res.data.data[0]
          : res.data.data;
      }
    } catch (error) {
      console.error("获取题库查看失败:", error);
      // ElMessage.error("获取题库查看失败");
    }
  };

  //生成题目

  const generateQuestions = async (exam) => {
    router.push({
      path: "/teacher/pptDocument",
      query: {
        courseId: exam.id,
        name: exam.name,
      },
    });
    // router.push("/teacher/pptDocument");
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
          ><el-icon><CirclePlus /></el-icon>生成</el-button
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
              <h3
                @click="check(exam)"
                style="cursor: pointer"
              >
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
                <div class="exam-info">
                  <span>来自：{{ exam.documentName }}</span>
                </div>
                <el-button
                  class="action-btn"
                  @click="check(exam)"
                  style="
                    background-color: rgb(196, 235, 252);
                    border-color: rgb(196, 235, 252);
                    border-radius: 34px;
                    color: #0266cb;
                  "
                  >去查看 →</el-button
                >
              </div>
              <div class="secondary-actions">
                <el-button
                  type="text"
                  @click="deleteExam(exam)"
                  style="
                    padding-right: 15px;
                    border-right: rgb(196, 235, 252) 1px solid;
                    font-size: 14px;
                  "
                  ><el-icon><Close /></el-icon>删除</el-button
                >
                <el-button
                  type="text"
                  @click="editExam(exam)"
                  style="
                    padding-right: 15px;
                    border-right: rgb(196, 235, 252) 1px solid;
                    font-size: 14px;
                  "
                  ><el-icon><EditPen /></el-icon>编辑</el-button
                >
                <el-button
                  type="text"
                  @click="generateQuestions(exam)"
                  style="font-size: 14px"
                  ><el-icon><Plus /></el-icon>生成PPT</el-button
                >
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>

  <!-- 生成弹窗 -->
  <el-dialog
    v-model="dialogVisible"
    title="生成"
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
        >生成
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
          <span style="color: red; margin-right: 5px">*</span>文件
        </template>
        <el-select
          v-model="selectedCourseId"
          placeholder="请选择文件"
          style="width: 100%"
        >
          <el-option
            v-for="course in courses"
            :key="course.id"
            :label="course.name"
            :value="course.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>需求
        </template>
        <el-input
          v-model="form.need"
          type="textarea"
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
      <el-form-item style="height: 40px">
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>教学目标
        </template>
        <el-input
          v-model="editForm.teachingGoals"
          placeholder="请输入"
        />
      </el-form-item>

      <el-form-item style="height: 50px">
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>教学内容结构
        </template>
        <el-input
          v-model="editForm.contentStructure"
          placeholder="请输入"
        />
      </el-form-item>

      <el-form-item style="height: 50px">
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>时间分布建议
        </template>
        <el-input
          v-model="editForm.timeDistribution"
          placeholder="请输入"
        />
      </el-form-item>

      <el-form-item style="height: 50px">
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>项目任务建议
        </template>
        <el-input
          v-model="editForm.projectTasks"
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
  <!-- 查看弹窗 -->
  <el-dialog
    v-model="checkDialogVisible"
    title="查看"
    width="500px"
    style="height: 600"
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
        >查看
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
        <template #label> 文件名称</template>
        <span style="color: black; font-weight: 400">{{
          detailForm.documentName
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 教学目标 </template>
        <span style="color: black; font-weight: 400">{{
          detailForm.teachingGoals
        }}</span>
      </el-form-item>

      <el-form-item>
        <template #label> 教学内容结构</template>
        <span style="color: black; font-weight: 400">{{
          detailForm.contentStructure
        }}</span>
      </el-form-item>
      <div>&nbsp;</div>
      <el-form-item>
        <template #label> 时间分布建议</template>
        <span style="color: black; font-weight: 400">{{
          detailForm.timeDistribution
        }}</span>
      </el-form-item>
      <div>&nbsp;</div>
      <el-form-item>
        <template #label> 项目任务建议</template>
        <span style="color: black; font-weight: 400">{{
          detailForm.projectTasks
        }}</span>
      </el-form-item>
      <div>&nbsp;</div>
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
