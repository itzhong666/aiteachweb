<script setup>
  import { ref } from "vue";
  import {
    userInfoService,
    userAvatarUpdateService,
    userInfoUpdateService,
    userSchoolService,
    userSubjectService,
    userTitleService,
  } from "@/api/user.js";
  import { useUserInfoStore } from "@/stores/userInfo.js";
  import { ElMessage } from "element-plus";
  import { Search } from "@element-plus/icons-vue";
  import { useTokenStore } from "@/stores/token.js";
  const useInfoStore = useUserInfoStore();

  const tokenStore = useTokenStore();
  // 获取用户数据模型
  const userInfo = ref({
    username: "",
    realName: "",
    workId: "",
    roleId: null,
    email: "",
    phone: "",
    genderId: null,
    avatarUrl: "",
    subjectName: "",
    schoolName: "",
    teacherTitleName: "",
  });

  // 获取用户信息
  const fetchUserInfo = async () => {
    try {
      const response = await userInfoService();
      userInfo.value = response.data.data;
      if (response.data.data.subjectId) {
        userInfo.value.subjectId = response.data.data.subjectId;
        userInfoUpdate.value.subjectId = response.data.data.subjectId; // 修改处：同时更新 userInfoUpdate
      }
      // 确保职称名称正确赋值
      if (response.data.data.teacherTitleName) {
        userInfo.value.teacherTitleName = response.data.data.teacherTitleName;
        // 如果需要兼容旧字段（studentClass）
        userInfo.value.studentClass = response.data.data.teacherTitleName;
      }
    } catch (error) {
      console.error("获取用户信息失败", error);
    }
  };
  // 性别ID转文本
  const genderIdToText = (id) => {
    const genders = { 0: "男", 1: "女", 2: "未知" };
    return genders[id] || "未知";
  };

  // 性别文本转ID
  const genderTextToId = (text) => {
    const genderMap = { 男: 0, 女: 1, 未知: 2 };
    return genderMap[text] || 0;
  };
  const roleText = () => {
    const roles = ["管理员", "老师", "学生"];
    return roles[userInfo.value.roleId] || "未知";
  };
  fetchUserInfo();

  //修改用户信息模型
  const userInfoUpdate = ref({
    username: "",
    realId: "",
    workId: "",
    email: "",
    genderId: null,
    avatarUrl: "",
    subjectId: "",
    majorId: "",
    schoolId: "",
    gradeId: "",
    schoolName: "",
    teacherTitleId: "",
    subjectId: "",
  });

  // 修改用户信息
  const updateUserInfo = async () => {
    try {
      // 调用更新接口
      const response = await userInfoUpdateService(userInfoUpdate);

      // 更新成功处理
      if (response.data.code === 200) {
        ElMessage.success("修改成功");
        // 更新本地存储的用户信息
        userInfo.value[editingField.value] = tempValue.value;
        // 更新用户信息存储
        useInfoStore.setInfo(userInfo.value);
      } else {
        // ElMessage.error(response.data.msg || "修改失败");
      }
    } catch (error) {
      console.error("修改用户信息失败", error);
      // ElMessage.error("修改失败，请稍后重试");
    } finally {
      // 重置编辑状态
      editingField.value = "";
    }
  };

  // 弹窗控制
  const avatarDialogVisible = ref(false);
  // 编辑状态
  const editingField = ref("");
  const tempValue = ref("");

  // 开始编辑
  const startEdit = (field) => {
    editingField.value = field;
    tempValue.value = userInfo.value[field];
  };

  // 保存编辑
  const saveEdit = async () => {
    if (!tempValue.value) {
      ElMessage.warning("请输入有效内容");
      return;
    }

    // 性别字段文字转ID
    if (editingField.value === "genderId") {
      const genderId = genderTextToId(tempValue.value);
      userInfo.value.genderId = genderId; // 更新本地数据为数字ID
      var updateData = { genderId: genderId }; // 构建传给后端的数字ID
    }
    // 普通字段（邮箱、用户名等）
    else {
      userInfo.value[editingField.value] = tempValue.value; // 直接更新本地数据
      var updateData = { [editingField.value]: tempValue.value }; // 构建更新数据
    }
    try {
      updateUserInfo();
      //调用更新接口
      const response = await userInfoUpdateService(updateData);

      if (response.data.code === 200) {
        ElMessage.success("修改成功");
        // 更新Pinia存储
        useInfoStore.setInfo(userInfo.value);
      } else {
        // ElMessage.error(response.data.msg || "修改失败");
        // 失败时恢复原值（可选）
      }
    } catch (error) {
      console.error("修改失败", error);
      // ElMessage.error("修改失败，请稍后重试");
    } finally {
      editingField.value = ""; // 重置编辑状态
    }
  };

  // 取消编辑
  const cancelEdit = () => {
    editingField.value = "";
  };

  // 头像上传相关
  const uploadHeaders = ref({
    "Access-Token": tokenStore.token,
  });
  const selectedAvatarUrl = ref(useInfoStore.info.avatarUrl);
  const fileRaw = ref(null);
  const uploadedAvatarUrl = ref("");
  const isUploading = ref(false); //上传状态标志
  const handleAvatarChange = async (file) => {
    if (!file || isUploading.value) return; // 如果正在上传，直接返回

    fileRaw.value = file.raw;
    selectedAvatarUrl.value = URL.createObjectURL(file.raw);
    isUploading.value = true; // 开始上传

    try {
      const formData = new FormData();
      formData.append("file", file.raw);

      const uploadResponse = await userAvatarUpdateService(formData);
      if (uploadResponse.data.code === 200) {
        uploadedAvatarUrl.value = uploadResponse.data.data;
        ElMessage.success("头像上传成功");
      } else {
        // ElMessage.error(uploadResponse.data.msg || "头像上传失败");
      }
    } catch (error) {
      console.error("头像上传失败", error);
      // ElMessage.error("头像上传失败");
    } finally {
      isUploading.value = false; // 上传结束
    }
  };

  // 更新头像函数
  const updateAvatar = async () => {
    if (!uploadedAvatarUrl.value) {
      ElMessage.warning("请先上传头像");
      return;
    }

    try {
      // 更新用户信息中的头像URL
      const updateResponse = await userInfoUpdateService({
        ...userInfo.value,
        avatarUrl: uploadedAvatarUrl.value,
      });

      if (updateResponse.data.code === 200) {
        // 更新前端状态
        userInfo.value.avatarUrl = uploadedAvatarUrl.value;
        useInfoStore.setInfo(userInfo.value);
        ElMessage.success("头像更新成功");
        avatarDialogVisible.value = false;
      } else {
        // ElMessage.error(updateResponse.data.msg || "头像更新失败");
      }
    } catch (error) {
      console.error("头像更新失败", error);
      // ElMessage.error("头像更新失败");
    }
  };
  console.log(tokenStore.token);

  //修改性别
  const startEditGender = () => {
    editingField.value = "genderId";
    // 将当前genderId转换为文本格式显示在下拉框中
    tempValue.value = genderIdToText(userInfo.value.genderId);
  };

  // 保存性别修改
  const saveGenderEdit = async () => {
    if (!tempValue.value) {
      ElMessage.warning("请选择性别");
      return;
    }

    // 将文本值转换为ID
    const genderId = genderTextToId(tempValue.value);

    try {
      // 调用更新接口
      const response = await userInfoUpdateService({
        genderId: genderId,
      });

      if (response.data.code === 200) {
        ElMessage.success("性别修改成功");
        // 更新本地数据
        userInfo.value.genderId = genderId;
        // 更新存储
        useInfoStore.setInfo(userInfo.value);
      } else {
        // ElMessage.error(response.data.msg || "修改失败");
      }
    } catch (error) {
      console.error("修改性别失败", error);
      // ElMessage.error("修改失败，请稍后重试");
    } finally {
      editingField.value = "";
    }
  };

  //学校弹窗
  const schoolDialogVisible = ref(false);
  const searchText = ref("");
  const schoolList = ref([]);
  const filteredSchools = ref([]);
  const currentPage = ref(0); // 修改处：添加当前页码
  const pageSize = 10; // 修改处：每页显示数量
  const loading = ref(false); // 修改处：加载状态

  // 修改处：获取学校数据
  const fetchSchools = async () => {
    loading.value = true;
    try {
      const response = await userSchoolService({
        name: searchText.value,
        currentPage: currentPage.value,
        pageSize,
      });
      console.log();

      schoolList.value = response.data.data.slice(0, 10) || [];
      filteredSchools.value = schoolList.value;
    } catch (error) {
      console.error("获取学校列表失败", error);
      ElMessage.error("获取学校列表失败");
    } finally {
      loading.value = false;
    }
  };

  // 添加自动补全相关方法
  const querySearch = (queryString, cb) => {
    const results = queryString
      ? schoolList.value.filter((school) =>
          school.schoolName.toLowerCase().includes(queryString.toLowerCase())
        )
      : schoolList.value;
    // 确保返回的数据包含id
    const formattedResults = results.map((item) => ({
      value: item.schoolName,
      id: item.id, // 确保包含id
      ...item,
    }));
    cb(formattedResults.slice(0, 5));
  };

  const handleSelect = (item) => {
    selectSchool(item); // 选择后直接选中该学校
  };

  // 修改处：选择学校
  const selectSchool = async (school) => {
    userInfo.value.schoolName = school.schoolName;
    userInfoUpdate.value.schoolId = school.id; // 设置schoolId
    console.log("id:" + userInfoUpdate.value.schoolId);

    schoolDialogVisible.value = false;
    try {
      // 调用更新接口，只传递schoolId
      const response = await userInfoUpdateService({
        schoolId: school.id,
      });

      if (response.data.code === 200) {
        ElMessage.success("学校修改成功");
        // 更新本地数据
        userInfo.value.schoolName = school.schoolName;
        // 更新存储
        useInfoStore.setInfo(userInfo.value);
      } else {
        // ElMessage.error(response.data.msg || "修改失败");
      }
    } catch (error) {
      console.error("修改学校失败", error);
      // ElMessage.error("修改失败，请稍后重试");
    }
  };

  const handleEditSchool = () => {
    schoolDialogVisible.value = true;
    currentPage.value = 0;
    searchText.value = "";
    fetchSchools();
  };

  // 学院弹窗相关
  const subjectDialogVisible = ref(false);
  const subjectSearchText = ref("");
  const subjectList = ref([]);
  const filteredSubjects = ref([]);
  const subjectCurrentPage = ref(0);
  const subjectLoading = ref(false);

  // 获取学院数据
  const fetchSubjects = async () => {
    subjectLoading.value = true;
    try {
      const response = await userSubjectService({
        name: subjectSearchText.value,
        currentPage: subjectCurrentPage.value,
        pageSize,
      });
      subjectList.value = response.data.data.slice(0, 10) || [];
      filteredSubjects.value = subjectList.value;
    } catch (error) {
      console.error("获取学院列表失败", error);
      ElMessage.error("获取学院列表失败");
    } finally {
      subjectLoading.value = false;
    }
  };

  // 学院自动补全
  const querySubjectSearch = (queryString, cb) => {
    const results = queryString
      ? subjectList.value.filter((subject) =>
          subject.subjectName.toLowerCase().includes(queryString.toLowerCase())
        )
      : subjectList.value;
    const formattedResults = results.map((item) => ({
      value: item.subjectName,
      id: item.id,
      ...item,
    }));
    cb(formattedResults.slice(0, 5));
  };

  const handleSubjectSelect = (item) => {
    selectSubject(item);
  };

  // 选择学院
  const selectSubject = async (subject) => {
    userInfo.value.subjectName = subject.subjectName;
    userInfoUpdate.value.subjectId = subject.id;
    subjectDialogVisible.value = false;

    try {
      const response = await userInfoUpdateService({
        subjectId: subject.id,
      });
      console.log("学科" + response);

      if (response.data.code === 200) {
        ElMessage.success("学科修改成功");
        userInfo.value.subjectName = subject.subjectName;
        useInfoStore.setInfo(userInfo.value);
      } else {
        // ElMessage.error(response.data.msg || "修改失败");
      }
    } catch (error) {
      console.error("修改失败", error);
      // ElMessage.error("修改失败，请稍后重试");
    }
  };

  // 处理学院滚动
  const handleSubjectScroll = ({ scrollTop, scrollHeight, clientHeight }) => {
    if (
      scrollTop + clientHeight >= scrollHeight - 10 &&
      !subjectLoading.value
    ) {
      subjectCurrentPage.value += 1;
      fetchSubjectments();
    }
  };

  // 编辑学院
  const handleEditSubject = () => {
    subjectDialogVisible.value = true;
    subjectCurrentPage.value = 0;
    subjectSearchText.value = "";
    fetchSubjects();
  };

  //职称
  const titleOptions = ref([]); // 职称选项
  // 获取职称列表
  const fetchTitles = async () => {
    try {
      const response = await userTitleService({
        titleName: titleOptions.value,
        currentPage: 0,
        pageSize: 10, // 获取足够多的职称数据
      });
      titleOptions.value = response.data.data.map((item) => ({
        label: item.titleName,
        value: item.titleName,
        id: item.id,
      }));
    } catch (error) {
      console.error("获取职称列表失败", error);
      // ElMessage.error("获取职称列表失败");
    }
  };

  // 在适当的位置调用获取职称
  fetchTitles();

  // 修改保存职称的逻辑
  const saveTitleEdit = async () => {
    if (!tempValue.value) {
      ElMessage.warning("请选择职称");
      return;
    }

    const selectedTitle = titleOptions.value.find(
      (item) => item.value === tempValue.value
    );
    if (!selectedTitle) {
      ElMessage.error("选择的职称无效");
      return;
    }

    try {
      const response = await userInfoUpdateService({
        teacherTitleId: selectedTitle.id,
      });
      console.log(response);

      if (response.data.code === 200) {
        ElMessage.success("职称修改成功");
        userInfo.value.teacherTitleName = selectedTitle.label;
        useInfoStore.setInfo(userInfo.value);
        editingField.value = "";
        return;
      } else {
        console.warn("尝试失败:", response.data);
        // ElMessage.error(`修改失败: ${response.data.message}`);
      }
    } catch (error) {
      console.error("修改职称失败:", error);
      // ElMessage.error(`修改失败: ${error.message}`);
    } finally {
      editingField.value = "";
    }
  };

  //性别选项
  const genderOptions = [
    { label: "男", value: "男" },
    { label: "女", value: "女" },
    { label: "未知", value: "未知" },
  ];
</script>

<template>
  <el-card class="page-container">
    <template #header>
      <div class="header">
        <span> <span class="lantiao"></span>个人信息</span>
      </div>
    </template>

    <el-descriptions
      :column="1"
      border
    >
      <!-- 头像行 -->
      <el-descriptions-item label="头像">
        <div class="avatar-container">
          <el-avatar
            :size="60"
            :src="userInfo.avatarUrl"
            v-if="userInfo.avatarUrl"
          />
          <el-avatar
            :size="60"
            v-else
            >{{ userInfo.username.charAt(0) }}</el-avatar
          >
          <el-button
            type="primary"
            size="small"
            @click="avatarDialogVisible = true"
            style="margin-left: 20px"
          >
            修改
          </el-button>
        </div>
      </el-descriptions-item>

      <el-descriptions-item label="昵称">
        <div class="info-item">
          <span v-if="editingField !== 'username'">{{
            userInfo.username
          }}</span>
          <el-input
            v-else
            v-model="tempValue"
            size="large"
            style="width: 150px; height: 32px; border-color: rgb(2, 102, 203)"
          />
          <div style="margin-left: 20px">
            <el-button
              v-if="editingField !== 'username'"
              type="primary"
              size="small"
              @click="startEdit('username')"
              >修改</el-button
            >
            <template v-else>
              <el-button
                size="small"
                style="font-size: 16px; border-color: white"
                @click="cancelEdit"
                >取消</el-button
              >
              <el-button
                type="primary"
                size="small"
                @click="saveEdit"
                >完成</el-button
              >
            </template>
          </div>
        </div>
      </el-descriptions-item>

      <el-descriptions-item label="姓名">
        <div class="info-item">
          <span v-if="editingField !== 'realName'">{{
            userInfo.realName
          }}</span>
          <el-input
            v-else
            v-model="tempValue"
            size="large"
            style="width: 150px; height: 32px; border-color: rgb(2, 102, 203)"
          />
          <div style="margin-left: 20px">
            <el-button
              v-if="editingField !== 'realName'"
              type="primary"
              size="small"
              @click="startEdit('realName')"
              >修改</el-button
            >
            <template v-else>
              <el-button
                size="small"
                style="font-size: 16px; border-color: white"
                @click="cancelEdit"
                >取消</el-button
              >
              <el-button
                type="primary"
                size="small"
                @click="saveEdit"
                >完成</el-button
              >
            </template>
          </div>
        </div>
      </el-descriptions-item>

      <el-descriptions-item label="学工号">
        <div class="info-item">
          <span v-if="editingField !== 'workId'">{{ userInfo.workId }}</span>
          <el-input
            v-else
            v-model="tempValue"
            size="large"
            style="width: 150px; height: 32px; border-color: rgb(2, 102, 203)"
          />
          <div style="margin-left: 20px">
            <el-button
              v-if="editingField !== 'workId'"
              type="primary"
              size="small"
              @click="startEdit('workId')"
              >修改</el-button
            >
            <template v-else>
              <el-button
                size="small"
                style="font-size: 16px; border-color: white"
                @click="cancelEdit"
                >取消</el-button
              >
              <el-button
                type="primary"
                size="small"
                @click="saveEdit"
                >完成</el-button
              >
            </template>
          </div>
        </div>
      </el-descriptions-item>

      <el-descriptions-item label="性别">
        <div class="info-item">
          <span v-if="editingField !== 'genderId'">{{
            genderIdToText(userInfo.genderId)
          }}</span>
          <el-select
            v-else
            v-model="tempValue"
            placeholder="请选择性别"
            size="small"
            style="width: 150px; font-size: 16px"
            :popper-append-to-body="false"
          >
            <template #prefix>
              <div
                style="height: 32px; display: flex; align-items: center"
              ></div>
            </template>
            <el-option
              v-for="item in genderOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
              font-size="16px"
            />
          </el-select>
          <div style="margin-left: 20px">
            <el-button
              v-if="editingField !== 'genderId'"
              type="primary"
              size="small"
              @click="startEditGender"
              >修改</el-button
            >
            <template v-else>
              <el-button
                size="small"
                style="font-size: 16px; border-color: white"
                @click="cancelEdit"
                >取消</el-button
              >
              <el-button
                type="primary"
                size="small"
                @click="saveGenderEdit"
                >完成</el-button
              >
            </template>
          </div>
        </div>
      </el-descriptions-item>

      <el-descriptions-item label="身份">
        {{ roleText() }}
      </el-descriptions-item>

      <el-descriptions-item label="电子邮箱">
        <div class="info-item">
          <span v-if="editingField !== 'email'">{{ userInfo.email }}</span>
          <el-input
            v-else
            v-model="tempValue"
            size="large"
            style="width: 150px; height: 32px; border-color: rgb(2, 102, 203)"
          />
          <div style="margin-left: 20px">
            <el-button
              v-if="editingField !== 'email'"
              type="primary"
              size="small"
              @click="startEdit('email')"
              >修改</el-button
            >
            <template v-else>
              <el-button
                size="small"
                style="font-size: 16px; border-color: white"
                @click="cancelEdit"
                >取消</el-button
              >
              <el-button
                type="primary"
                size="small"
                @click="saveEdit"
                >完成</el-button
              >
            </template>
          </div>
        </div>
      </el-descriptions-item>

      <el-descriptions-item label="手机号码">
        {{ userInfo.phone }}
      </el-descriptions-item>

      <el-descriptions-item label="学校名称">
        <div class="info-item">
          <span>{{ userInfo.schoolName }}</span>
          <el-button
            type="primary"
            size="small"
            @click="handleEditSchool"
            style="margin-left: 20px"
            >修改</el-button
          >
        </div>
      </el-descriptions-item>

      <el-descriptions-item label="学科">
        <div class="info-item">
          <span>{{ userInfo.subjectName }}</span>
          <el-button
            type="primary"
            size="small"
            @click="handleEditSubject"
            style="margin-left: 20px"
            >修改</el-button
          >
        </div>
      </el-descriptions-item>

      <el-descriptions-item label="职称">
        <div class="info-item">
          <span v-if="editingField !== 'teacherTitleName'">{{
            userInfo.teacherTitleName
          }}</span>
          <el-select
            v-else
            v-model="tempValue"
            placeholder="请选择职称"
            size="large"
            style="width: 150px"
          >
            <el-option
              v-for="item in titleOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
          <div style="margin-left: 20px">
            <el-button
              v-if="editingField !== 'teacherTitleName'"
              type="primary"
              size="small"
              @click="startEdit('teacherTitleName')"
              >修改</el-button
            >
            <template v-else>
              <el-button
                size="small"
                style="font-size: 16px; border-color: white"
                @click="cancelEdit"
                >取消</el-button
              >
              <el-button
                type="primary"
                size="small"
                @click="saveTitleEdit"
                >完成</el-button
              >
            </template>
          </div>
        </div>
      </el-descriptions-item>
    </el-descriptions>
  </el-card>
  <!-- 头像弹窗 -->
  <el-dialog
    v-model="avatarDialogVisible"
    title=""
    width="600px"
  >
    <div class="avatar-select-container">
      <!-- 左侧16个小头像网格 -->
      <div
        class="avatar-grid"
        style="display: inline-block; margin-bottom: 15px"
      >
        <div>
          <img
            src="@/assets/本地头像.png"
            width="276px"
            alt="头像"
          />
        </div>
      </div>

      <!-- 右侧当前头像和按钮 -->
      <div
        class="avatar-preview-section"
        style="display: inline-block; vertical-align: top; margin-top: 30px"
      >
        <div class="current-avatar-preview">
          <img
            v-if="selectedAvatarUrl"
            :src="selectedAvatarUrl"
            alt="当前头像"
          />
          <span v-else>预览</span>
        </div>
        <div class="avatar-actions">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :on-change="handleAvatarChange"
            :auto-upload="true"
            name="file"
            :http-request="handleAvatarChange"
            action="/api/common/upload"
            :headers="uploadHeaders"
            accept="image/*"
          >
            <el-button
              type="primary"
              style="width: 200px; margin-bottom: 10px"
              >本地上传</el-button
            >
          </el-upload>
          <el-button
            type="primary"
            @click="updateAvatar"
          >
            确定
          </el-button>
        </div>
      </div>
    </div>
  </el-dialog>
  <!-- 学校弹窗 -->
  <el-dialog
    v-model="schoolDialogVisible"
    title=""
    width="600px"
    align-center
  >
    <div class="school-select-container">
      <!-- 修改处：搜索框 -->
      <el-autocomplete
        v-model="searchText"
        placeholder="搜索学校名称"
        clearable
        class="search-input"
        :fetch-suggestions="querySearch"
        :trigger-on-focus="false"
        @select="handleSelect"
        style="margin-bottom: 20px; height: 36px"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-autocomplete>

      <div class="school-list">
        <el-scrollbar
          max-height="300px"
          @scroll="handleScroll"
        >
          <div
            v-for="school in filteredSchools"
            :key="school.id"
            class="school-item"
            @click="selectSchool(school)"
          >
            {{ school.schoolName }}
          </div>

          <!-- 修改处：加载更多 -->
          <div
            v-if="filteredSchools.length >= 5"
            class="load-more"
          >
            ......
          </div>

          <div
            v-if="filteredSchools.length === 0 && !loading"
            class="empty-tip"
          >
            暂无学校数据
          </div>
        </el-scrollbar>
      </div>
    </div>
  </el-dialog>
  <!-- 学院弹窗 -->
  <el-dialog
    v-model="subjectDialogVisible"
    title=""
    width="600px"
    align-center
  >
    <div class="department-select-container">
      <!-- 搜索框 -->
      <el-autocomplete
        v-model="subjectSearchText"
        placeholder="搜索学科名称"
        clearable
        class="search-input"
        :fetch-suggestions="querySubjectSearch"
        :trigger-on-focus="false"
        @select="handleSubjectSelect"
        style="margin-bottom: 20px; height: 36px"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-autocomplete>

      <div class="department-list">
        <el-scrollbar
          max-height="300px"
          @scroll="handleSubjectScroll"
        >
          <div
            v-for="subject in filteredSubjects"
            :key="subject.id"
            class="department-item"
            @click="selectSubject(subject)"
          >
            {{ subject.subjectName }}
          </div>

          <!-- 加载更多 -->
          <div
            v-if="filteredSubjects.length >= 5"
            class="load-more"
          >
            ......
          </div>

          <div
            v-if="filteredSubjects.length === 0 && !subjectLoading"
            class="empty-tip"
          >
            暂无学科数据
          </div>
        </el-scrollbar>
      </div>
    </div>
  </el-dialog>
</template>

<style lang="scss" scoped>
  .page-container {
    min-height: 100%;
    box-sizing: border-box;
    background-color: rgb(240, 240, 240);

    .header {
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
    .lantiao {
      display: inline-block;
      height: 16px;
      width: 3px;
      border-radius: 3px;
      background-color: rgb(2, 102, 203);
      vertical-align: middle;
      margin-right: 4px;
    }

    .avatar-container {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding-right: 250px;
    }

    .info-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding-right: 250px;
    }

    .el-button--primary {
      background-color: white !important;
      color: rgb(2, 102, 203);
      border-color: #fff !important;
      font-size: 16px;
    }

    :deep(.el-descriptions__body) {
      background-color: #fff;
    }

    :deep(.el-descriptions__cell) {
      font-size: 16px;
    }

    :deep(.el-descriptions__label) {
      width: 250px;
      height: 115px;
      text-align: center;
      background-color: #fff;
      font-weight: normal;
    }

    // 新的下边框样式
    :deep(.el-descriptions__content) {
      position: relative;
      color: black;

      &::after {
        content: "";
        position: absolute;
        bottom: 0;
        left: 0;
        right: 250px;
        height: 2px;
        background-color: rgb(227, 226, 232);
      }
    }

    // 移除原有的下边框
    :deep(
        .el-descriptions__body
          .el-descriptions__table.is-bordered
          .el-descriptions__content
      ) {
      border-bottom: 1px solid white;
    }

    :deep(
        .el-descriptions__body
          .el-descriptions__table.is-bordered
          .el-descriptions__label
      ) {
      border-bottom: 1px solid white;
      border-right: 1px solid #fff;
    }

    :deep(.el-card__body) {
      margin-left: -4px;
      margin-right: -4px;
      margin-top: -28px;
    }

    /* 头像上传样式 */
    .avatar-upload-container {
      display: flex;
      flex-direction: column;
      align-items: center;
    }

    .avatar-uploader {
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      width: 100%;
      height: 150px;
      margin-bottom: 20px;
    }

    .avatar-uploader:hover {
      border-color: #409eff;
    }

    .avatar {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .upload-actions {
      display: flex;
      justify-content: center;
      gap: 20px;
      width: 100%;
    }
  }
  avatar-select-container {
    display: flex;
    gap: 20px;
    justify-content: space-between;
  }

  .avatar-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 10px;
    width: 300px;
  }

  .avatar-preview-section {
    // display: flex;
    // flex-direction: column;
    // align-items: center;
    // gap: 20px;
    width: 200px;
    margin-left: 20px;

    .current-avatar-preview {
      width: 160px;
      height: 160px;
      border-radius: 50%;
      background: #f5f7fa;
      display: flex;
      align-items: center;
      justify-content: center;
      overflow: hidden;
      margin-left: 19px;
      margin-bottom: 25px;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }

    .avatar-actions {
      display: flex;
      flex-direction: column;
      gap: 10px;
      width: 100%;
    }
  }

  //学校弹窗
  .school-select-container {
    padding: 20px;

    .search-input {
      margin-bottom: 20px;
      width: 100%;

      :deep(.el-input__inner) {
        height: 40px;
        font-size: 16px;
        padding-left: 35px;
      }

      :deep(.el-input__prefix) {
        left: 10px;
        display: flex;
        align-items: center;

        .el-icon {
          color: #c0c4cc;
          font-size: 16px;
        }
      }
    }
    .school-list {
      border: 1px solid #ebeef5;
      border-radius: 4px;
      min-height: 200px;

      .school-item {
        padding: 12px 15px;
        cursor: pointer;
        transition: all 0.2s;
        border-bottom: 1px solid #f5f7fa;

        &:hover {
          background-color: #f5f7fa;
          color: #0266cb;
        }

        &:last-child {
          border-bottom: none;
        }
      }
      .load-more {
        text-align: center;
        padding: 10px;
        color: #909399;
        font-size: 20px;
      }

      .empty-tip {
        padding: 20px;
        text-align: center;
        color: #909399;
      }
    }
  }
  // 在style部分添加学院弹窗样式
  .department-select-container {
    padding: 20px;

    .search-input {
      margin-bottom: 20px;
      width: 100%;

      :deep(.el-input__inner) {
        height: 40px;
        font-size: 16px;
        padding-left: 35px;
      }

      :deep(.el-input__prefix) {
        left: 10px;
        display: flex;
        align-items: center;

        .el-icon {
          color: #c0c4cc;
          font-size: 16px;
        }
      }
    }

    .department-list {
      border: 1px solid #ebeef5;
      border-radius: 4px;
      min-height: 200px;

      .department-item {
        padding: 12px 15px;
        cursor: pointer;
        transition: all 0.2s;
        border-bottom: 1px solid #f5f7fa;

        &:hover {
          background-color: #f5f7fa;
          color: #0266cb;
        }

        &:last-child {
          border-bottom: none;
        }
      }

      .load-more {
        text-align: center;
        padding: 10px;
        color: #909399;
        font-size: 20px;
      }

      .empty-tip {
        padding: 20px;
        text-align: center;
        color: #909399;
      }
    }
  }

  // 在style部分添加专业弹窗样式
  .major-select-container {
    padding: 20px;

    .search-input {
      margin-bottom: 20px;
      width: 100%;

      :deep(.el-input__inner) {
        height: 40px;
        font-size: 16px;
        padding-left: 35px;
      }

      :deep(.el-input__prefix) {
        left: 10px;
        display: flex;
        align-items: center;

        .el-icon {
          color: #c0c4cc;
          font-size: 16px;
        }
      }
    }

    .major-list {
      border: 1px solid #ebeef5;
      border-radius: 4px;
      min-height: 200px;

      .major-item {
        padding: 12px 15px;
        cursor: pointer;
        transition: all 0.2s;
        border-bottom: 1px solid #f5f7fa;

        &:hover {
          background-color: #f5f7fa;
          color: #0266cb;
        }

        &:last-child {
          border-bottom: none;
        }
      }

      .load-more {
        text-align: center;
        padding: 10px;
        color: #909399;
        font-size: 20px;
      }

      .empty-tip {
        padding: 20px;
        text-align: center;
        color: #909399;
      }
    }
  }
</style>
