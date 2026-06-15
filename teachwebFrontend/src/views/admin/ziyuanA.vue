<script setup>
  import { ref, onMounted } from "vue";
  import {
    Search,
    CirclePlus,
    Download,
    Upload,
    Document,
    Close,
    Delete,
    Edit,
  } from "@element-plus/icons-vue";
  import { userCourseService, userSubjectService } from "@/api/user";
  import { ElMessage } from "element-plus";
  import {
    uploadCourseService,
    saveCourseService,
    editCourseService,
    vectorCourseService,
    deleteCourseService,
  } from "@/api/admin";

  const selectedSubject = ref("");
  const searchText = ref("");
  const pageSize = ref(13);
  const pageSizes = ref([10, 13, 20, 50, 100]); // 可选的每页条数
  const current = ref(1);
  const loading = ref(false);
  const total = ref(0);

  // 学科选择数据
  const subjects = ref([{ value: "all", label: "全部学科" }]);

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
        subjectId: selectedSubject.value === "all" ? "" : selectedSubject.value,
        current: current.value,
        size: pageSize.value,
      });

      if (res.data.code === 200) {
        resources.value = res.data.data;
        if (res.data.data.length === pageSize.value) {
          total.value = current.value * pageSize.value + 1; // 假设还有数据
        } else {
          total.value =
            (current.value - 1) * pageSize.value + res.data.data.length;
        }
      }
    } catch (error) {
      console.error("获取课程失败", error);
      // ElMessage.error("获取课程失败");
    } finally {
      loading.value = false;
    }
  };

  fetchCourse();
  fetchSubjects();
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
    current.value = 1;
    fetchCourse();
  };
  //搜索
  const handleSearch = () => {
    current.value = 1;
    fetchCourse();
  };

  // 自动补全数据
  const searchSuggestions = ref([]);

  // 获取搜索建议
  const fetchSuggestions = async (query) => {
    if (!query) {
      return [];
    }
    try {
      const res = await userCourseService({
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

  //添加弹窗
  const dialogVisible = ref(false);
  const form = ref({
    name: "",
    subject: "",
    description: "",
    file: null,
  });

  const openDialog = () => {
    dialogVisible.value = true;
  };

  const handleSubmit = async () => {
    // 添加表单验证
    if (!form.value.name || !form.value.subject || !form.value.description) {
      ElMessage.error("请填写所有必填字段");
      return;
    }

    try {
      loading.value = true;
      let fileUrl = "";
      if (form.value.file) {
        const uploadFormData = new FormData();
        uploadFormData.append("file", form.value.file.raw);
        const uploadRes = await uploadCourseService(uploadFormData);
        console.log(form.value.file);

        if (uploadRes.data.code !== 200) {
          throw new Error(uploadRes.data.message || "文件上传失败");
        }
        fileUrl = uploadRes.data.data;
      }

      // 3. 保存课程信息
      const saveRes = await saveCourseService({
        name: form.value.name,
        subjectId: form.value.subject,
        fileUrl: fileUrl,
        description: form.value.description,
      });
      console.log("保存", saveRes);
      const uploadFormData = new FormData();
      uploadFormData.append("file", form.value.file.raw);
      const vectorRes = await vectorCourseService(
        saveRes.data.data,
        uploadFormData
      );
      if (vectorRes.data.code !== 200) {
        throw new Error(vectorRes.data.message || "文件向量化失败");
      }
      console.log("保存", saveRes);
      if (saveRes.data.code === 200) {
        ElMessage.success("添加成功");
        dialogVisible.value = false;
        fetchCourse();

        // 重置表单
        form.value = {
          name: "",
          subject: "",
          description: "",
          file: null,
        };
      } else {
        throw new Error(saveRes.data.message || "保存失败");
      }
    } catch (error) {
      console.error("添加课程失败", error);
      // ElMessage.error(error.message || "添加课程失败");
    } finally {
      loading.value = false;
    }
  };

  //修改弹窗
  const editDialogVisible = ref(false);
  const editForm = ref({
    name: "",
    subject: "",
    description: "",
    file: null,
  });

  // 修改 handleEdit 函数
  const handleEdit = (row) => {
    editForm.value = {
      id: row.id,
      name: row.name,
      subject: row.subjectName,
      description: row.description,
    };
    editDialogVisible.value = true;
  };

  // 编辑提交函数
  const handleEditSubmit = async () => {
    try {
      loading.value = true;
      // 准备编辑参数
      const editParams = {
        id: editForm.value.id,
        name: editForm.value.name,
        description: editForm.value.description,
        subject_id: editForm.value.subject,
      };

      // 调用编辑接口
      const res = await editCourseService(editParams);

      if (res.data.code === 200) {
        ElMessage.success("修改成功");
        editDialogVisible.value = false;

        // 找到对应的学科名称
        const subjectObj = subjects.value.find(
          (sub) => sub.value === editForm.value.subject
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
            subjectId: editForm.value.subject, // 确保ID正确
            subjectName: subjectName, // 更新显示名称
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

  //删除课程
  const handleDelete = async (row) => {
    try {
      await deleteCourseService(row.id);
      ElMessage.success("删除成功");
      fetchCourse();
    } catch (error) {
      console.error("删除失败", error);
      // ElMessage.error("删除失败");
    }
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
          <div style="width: 200px">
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
            :fetch-suggestions="fetchSuggestions"
            @select="handleSelect"
            clearable
            :prefix-icon="Search"
            @keyup.enter.native="handleSearch"
            style="margin-right: 10px; margin-left: 10px"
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
            <div
              style="
                display: flex;
                justify-content: flex-end;
                gap: 12px;
                align-items: cente;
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
          v-model="form.subject"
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

      <el-divider />

      <el-form-item label="文件">
        <el-upload
          class="upload-demo"
          action="#"
          :auto-upload="false"
          :on-change="(file) => (form.file = file)"
        >
          <div class="upload-area">
            <el-icon><Upload /></el-icon>
            <div class="upload-text">
              <div>点击或拖拽文件到此处上传</div>
              <div class="upload-hint">支持PDF、Word、Excel等文档格式</div>
            </div>
          </div>
          <template #file="{ file }">
            <div class="file-item">
              <el-icon><Document /></el-icon>
              <span class="file-name">{{ file.name }}</span>
              <el-icon
                class="delete-icon"
                @click.stop="form.file = null"
                ><Close
              /></el-icon>
            </div>
          </template>
        </el-upload>
      </el-form-item>

      <el-divider />

      <el-form-item label="描述">
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>描述
        </template>
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          placeholder="请输入"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button
        type="primary"
        @click="handleSubmit"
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
          v-model="editForm.subject"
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

      <el-form-item label="描述">
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>描述
        </template>
        <el-input
          v-model="editForm.description"
          type="textarea"
          :rows="3"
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
