<script setup>
  import { ref, onMounted } from "vue";
  import { CirclePlus, Search, Edit, Delete } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { userSubjectService, userCourseService } from "@/api/user";
  import {
    viewAssessmentService,
    addAssessmentService,
    updateAssessmentService,
    deleteAssessmentService,
    releaseAssessmentService,
    generateTestService,
  } from "../../api/teacher";
  const selectedSubject = ref("");
  const searchText = ref("");
  const pageSize = ref(13);
  const pageSizes = ref([10, 13, 20, 50, 100]); // 可选的每页条数
  const current = ref(1);
  const loading = ref(false);
  const total = ref(13);

  const subjects = ref([{ value: "all", label: "全部学科" }]);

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

  // 自动补全数据
  const searchSuggestions = ref([]);

  // 获取搜索建议
  const fetchSuggestions = async (query) => {
    if (!query) {
      return [];
    }
    try {
      const res = await viewAssessmentService({
        name: query,
        subjectId: selectedSubject.value === "all" ? "" : selectedSubject.value,
        size: 5,
      });
      if (res.data.code === 200) {
        searchSuggestions.value = res.data.data.map((item) => ({
          value: item.name,
          ...item,
        }));
      } else {
        searchSuggestions.value = []; // 确保失败时清空建议
      }
    } catch (error) {
      console.error("获取搜索建议失败", error);
      return [];
    }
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
  //获取分页
  const fetchData = async () => {
    loading.value = true;
    try {
      const res = await viewAssessmentService({
        name: searchText.value,
        subjectId: selectedSubject.value,
        current: current.value,
        size: pageSize.value,
      });

      if (res.data.code === 200) {
        resources.value = res.data.data;
        total.value = res.data.data.total || 0;
      }
      else {
        // ElMessage.error(res.message || "获取失败");
      }
    } catch (error) {
      console.error("获取失败", error);
      // ElMessage.error("获取失败");
    } finally {
      loading.value = false;
    }
  };
  onMounted(async () => {
    await fetchSubjects();
    await fetchData();
  });

  // 发布处理
  const handleRelease = async (row) => {
    try {
      loading.value = true;
      const newStatus = row.status === 1 ? 0 : 1;
      const actionText = newStatus === 1 ? "发布" : "取消发布";

      const res = await releaseAssessmentService(row.id);

      if (res.data.code === 200) {
        ElMessage.success(`已${actionText}`);
        // 更新本地数据状态
        const index = resources.value.findIndex((item) => item.id === row.id);
        if (index !== -1) {
          resources.value[index].status = newStatus;
          resources.value = [...resources.value];
        }
      } else {
        throw new Error(res.data.message || `${actionText}失败`);
      }
    } catch (error) {
      console.error("操作失败", error);
      // ElMessage.error(error.message || "操作失败");
    } finally {
      loading.value = false;
    }
  };

  //生成考题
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
      const res = await generateTestService({
        homeworkId: currentExamId.value,
        userNeed: userNeed.value,
      });

      if (res.data.code === 200) {
        ElMessage.success("题目生成成功");
        generateDialogVisible.value = false;
      } else {
        // ElMessage.error(res.data.message || "题目生成失败");
      }
    } catch (error) {
      console.error("题目生成失败", error);
      // ElMessage.error("题目生成失败");
    } finally {
      generateLoading.value = false;
    }
  };

  //添加弹窗
  const form = ref({
    name: "",
    subjectId: "",
    score: "",
    time: "",
    description: "",
  });
  const courses = ref([]);
  const selectedCourseId = ref("");

  const dialogVisible = ref(false);
  // 获取用户课程列表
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
  const openDialog = async () => {
    fetchUserCourses();
    dialogVisible.value = true;
  };

  //确定添加
  const handleAdd = async () => {
    // 添加表单验证
    if (
      !form.value.name ||
      !form.value.subjectId ||
      !form.value.score ||
      !form.value.time ||
      !selectedCourseId.value
    ) {
      ElMessage.error("请填写所有必填字段");
      return;
    }
    try {
      loading.value = true;
      const saveRes = await addAssessmentService({
        name: form.value.name,
        subjectId: form.value.subjectId,
        score: form.value.score,
        time: form.value.time,
        description: form.value.description,
        documentId: selectedCourseId.value,
      });
      console.log("保存", saveRes);

      if (saveRes.data.code === 200) {
        ElMessage.success("添加成功");
        dialogVisible.value = false;
        fetchData();

        // 重置表单
        form.value = {
          name: "",
          subject: "",
          score: "",
          time: "",
          description: "",
        };
        selectedCourseId.value = null;
      } else {
        throw new Error(saveRes.data.message || "保存失败");
      }
    } catch (error) {
      console.error("完整错误响应：", error.response?.data || error);
      // ElMessage.error(
        // `添加失败：${error.response?.data?.message || error.message}`
      // );
    } finally {
      loading.value = false;
    }
  };
  //修改弹窗
  const editDialogVisible = ref(false);
  const editForm = ref({
    name: "",
    subjectId: "",
    score: "",
    time: "",
    description: "",
  });

  // 打开弹窗
  const handleEdit = (row) => {
    editForm.value = {
      id: row.id,
      name: row.name,
      subjectId: row.subjectName || "",
      description: row.description || "",
      score: row.score,
      time: row.time,
    };
    editDialogVisible.value = true;
  };
  // 添加编辑提交
  const handleEditSubmit = async () => {
    try {
      loading.value = true;
      const editParams = {
        id: editForm.value.id,
        name: editForm.value.name,
        description: editForm.value.description,
        subjectId: editForm.value.subjectId,
        score: editForm.value.score,
        time: editForm.value.time,
      };

      const res = await updateAssessmentService(editParams);

      if (res.data.code === 200) {
        ElMessage.success("修改成功");
        editDialogVisible.value = false;
        // 找到对应的学科名称
        const subjectObj = subjects.value.find(
          (sub) => sub.value === editForm.value.subjectId
        );
        const subjectName = subjectObj ? subjectObj.label : "未知学科";

        // 更新本地数据
        const index = resources.value.findIndex(
          (item) => item.id === editForm.value.id
        );
        if (index !== -1) {
          resources.value[index] = {
            ...resources.value[index],
            name: editForm.value.name,
            description: editForm.value.description,
            subjectId: editForm.value.subjectId,
            subjectName: subjectName,
            score: editForm.value.score,
            time: editForm.value.time,
          };

          // 强制触发响应式更新
          resources.value = [...resources.value];
        }
      } else {
        throw new Error(res.data.message || "修改失败");
      }
    } catch (error) {
      console.error("修改失败", error);
      // ElMessage.error(error.message || "修改失败");
    } finally {
      loading.value = false;
    }
  };

  //删除
  const handleDelete = async (row) => {
    try {
      await deleteAssessmentService(row.id);
      ElMessage.success("删除成功");
      fetchData();
    } catch (error) {
      console.error("删除失败", error);
      // ElMessage.error("删除失败");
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
            placeholder="搜索文档名字"
            class="search-input"
            clearable
            :prefix-icon="Search"
            style="margin-right: 10px; margin-left: 10px"
            :fetch-suggestions="fetchSuggestions"
            @select="handleSelect"
            @keyup.enter.native="handleSearch"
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
          prop="subjectName"
          label="学科"
          width="200"
          align="left"
        />
        <el-table-column
          prop="name"
          label="名称"
          width="300"
          align="left"
        />
        <el-table-column
          prop="time"
          label="时长"
          width="200"
          align="right"
        />
        <el-table-column
          prop="score"
          label="分数"
          width="250"
          align="right"
        />
        <el-table-column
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
                  width: 80px;
                  height: 30px;
                  border-radius: 30px;
                  margin-right: 0px;
                "
                @click="handleRelease(row)"
              >
                {{ row.status === 1 ? "已发布" : "发布" }}
              </el-button>
              <el-button
                type="text"
                size="16"
                style="
                  background: rgb(196, 235, 252);
                  width: 80px;
                  height: 30px;
                  border-radius: 30px;
                  margin-left: 0px;
                "
                @click="generateQuestions(row)"
              >
                生成题目
              </el-button>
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
                @click="handleEdit(row)"
              >
                <Edit />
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
          :pager-count="10"
          layout="prev, pager, next,jumper"
          background
          class="custom-pagination"
          @current-change="handleCurrentChange"
        />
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
            v-for="item in subjects.filter((sub) => sub.value !== 'all')"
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
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>选择课程
        </template>
        <el-select
          v-model="selectedCourseId"
          placeholder="请选择课程"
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

  <!-- 修改弹窗 -->
  <el-dialog
    v-model="editDialogVisible"
    title="修改"
    width="500px"
    :close-on-click-modal="false"
  >
    <template #title>
      <div class="dialog-title">
        <span
          class="lantiao"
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
        >修改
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
            v-for="item in subjects.filter((sub) => sub.value !== 'all')"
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
        />
      </el-form-item>

      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>时长
        </template>
        <el-input
          v-model="editForm.time"
          placeholder="请输入"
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
        color="rgb(2, 102, 203)"
        @click="handleEditSubmit"
        >确定</el-button
      >
    </template>
  </el-dialog>
  <!-- 生成题目弹窗 -->
  <el-dialog
    v-model="generateDialogVisible"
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
        >生成题目
      </div>
    </template>
    <el-form
      :data="form"
      label-width="80px"
    >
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

  //弹窗
  .upload-demo {
    width: 100%;

    :deep(.el-upload) {
      width: 100%;
    }
  }

  .upload-area {
    width: 100%;
    padding: 20px;
    border: 1px dashed #dcdfe6;
    border-radius: 4px;
    text-align: center;
    cursor: pointer;
    transition: border-color 0.3s;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 100px;

    &:hover {
      border-color: #409eff;
    }

    .el-icon {
      font-size: 24px;
      color: #909399;
      margin-bottom: 8px;
    }

    .upload-text {
      font-size: 14px;
      color: #606266;

      .upload-hint {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }

  .file-item {
    display: flex;
    align-items: center;
    padding: 8px;
    border: 1px solid #ebeef5;
    border-radius: 4px;
    margin-top: 8px;
    background-color: #f5f7fa;

    .el-icon {
      margin-right: 8px;
      color: #909399;
    }

    .file-name {
      flex: 1;
      font-size: 14px;
      color: #606266;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .delete-icon {
      margin-left: 8px;
      cursor: pointer;

      &:hover {
        color: #f56c6c;
      }
    }
  }
</style>
