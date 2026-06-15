<script setup>
  import { Plus, Picture, Upload } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { ref, computed } from "vue";
  import {
    savePPTService,
    generatePPTService,
    generatePPTDocService,
  } from "@/api/teacher";
  import { useRoute, useRouter } from "vue-router";

  const route = useRoute();
  const router = useRouter();
  // 生成文档
  const courseId = route.query.courseId;
  const docLoading = ref(false);


  const docDialogVisible = ref(false);
  const form = ref({
    need: "",
  });
  const documentContent = ref("");
  //打开弹窗
  const generateDocument = () => {
    docDialogVisible.value = true;
  };
  // 调用生成文档接口
  const generatePPTDoc = async () => {
    try {
      docLoading.value = true;
      documentContent.value = "正在生成文档...";

      const response = await generatePPTDocService(courseId, form.value.need);

      if (!response.ok) {
        throw new Error(`请求失败: ${response.status}`);
      }

      // 清空现有内容
      documentContent.value = "";

      // 处理流式数据
      const reader = response.body.getReader();
      const decoder = new TextDecoder("utf-8");

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        const chunk = decoder.decode(value, { stream: true });
        documentContent.value += chunk;
      }

      ElMessage.success("文档生成完成");
      docDialogVisible.value = false;
      return true;
    } catch (error) {
      console.error("生成失败:", error);
      documentContent.value = "文档生成失败: " + error.message;
      ElMessage.error("生成失败");
      return false;
    } finally {
      docLoading.value = false;
    }
  };

  const handleAdd = async () => {
    try {
      if (!form.value.need) {
        ElMessage.warning("请输入需求");
        return;
      }
      const success = await generatePPTDoc();
      if (success) {
        docDialogVisible.value = false;
      }
    } catch (error) {
      console.error("生成失败:", error);
      ElMessage.error("生成失败");
    }
  };

  // 生成PPT
  const pptDialogVisible = ref(false);
  const pptForm = ref({
    need: "",
  });
  const pptLoading = ref(false);
  const previewContentA = ref("");
  // 打开PPT生成弹窗
  const generatePPT = () => {
    pptDialogVisible.value = true;
  };
  const handleGeneratePPT = async () => {
    try {
      if (!pptForm.value.need) {
        ElMessage.warning("请输入需求");
        return;
      }

      pptLoading.value = true;

      const response = await generatePPTService({
        document: documentContent.value,
        need: pptForm.value.need,
      });

      previewContentA.value = response.data.data;

      ElMessage.success("PPT生成成功");
      pptDialogVisible.value = false;
    } catch (error) {
      console.error("生成PPT失败:", error);
      ElMessage.error("PPT生成失败");
    } finally {
      pptLoading.value = false;
    }
  };
  const renderedPPTContent = computed(() => {
    return previewContentA.value ? marked(previewContentA.value) : "";
  });

  //保存ppt
  const name = route.query.name;
  const savePPT = async () => {
    try {
      if (!previewContentA.value) {
        ElMessage.warning("请先生成PPT内容");
        return;
      }

      const response = await savePPTService({
        name: name,
        courseId: courseId,
        pptUrl: previewContentA.value,
      });

      if (response.data.code === 200) {
        ElMessage.success("PPT保存成功");
        router.push("/teacher/courseware");
      } else {
        // ElMessage.error(response.message || "PPT保存失败");
      }
    } catch (error) {
      console.error("保存PPT失败:", error);
      // ElMessage.error("PPT保存失败");
    }
  };

  import { marked } from "marked";
  import katex from "katex";
  import "katex/dist/katex.min.css";
  const renderMath = (content) => {
    content = content.replace(/\$(.*?)\$/g, (_, math) => {
      try {
        return katex.renderToString(math, { throwOnError: false });
      } catch (e) {
        console.error("KaTeX 渲染失败（行内公式）:", e);
        return `$${math}$`;
      }
    });

    content = content.replace(/\$\$(.*?)\$\$/gs, (_, math) => {
      try {
        return katex.renderToString(math, {
          displayMode: true,
          throwOnError: false,
        });
      } catch (e) {
        console.error("KaTeX 渲染失败（块公式）:", e);
        return `$$${math}$$`;
      }
    });

    return content;
  };

  marked.setOptions({
    breaks: true,
    sanitize: false,
  });

  const processContent = (content) => {
    return marked(renderMath(content));
  };
</script>
<template>
  <div class="ppt-container">
    <div class="ppt-main">
      <!-- 左侧文档生成区域 -->
      <div class="left-panel">
        <div class="generate-section">
          <div class="ppt-header">
            <h2>PPT文档</h2>
          </div>
          <el-button
            type="primary"
            class="generate-btn"
            @click="generateDocument"
          >
            <el-icon size="large"><Plus /></el-icon>&nbsp; 生成文档
          </el-button>
        </div>

        <div class="document-content">
          <div
            v-if="documentContent"
            class="content-display"
            style="
              white-space: pre-wrap;
              padding: 30px;
              width: 100%;
              height: 100%;
              max-height: 600px;
              overflow-y: auto;
              word-break: break-word;
            "
            v-html="processContent(documentContent)"
          ></div>
          <div
            v-else
            class="empty-content"
          >
            <el-icon :size="60"><Document /></el-icon>
            <p>暂无文档内容</p>
          </div>
        </div>

        <div class="action-buttons">
          <el-button
            class="regenerate-btn"
            @click="generateDocument"
            >重新生成</el-button
          >
          <el-button
            type="primary"
            class="generate-ppt-btn"
            @click="generatePPT"
            ><el-icon size="large"><Upload /></el-icon>
            生成PPT
          </el-button>
        </div>
      </div>

      <!-- 右侧PPT预览区域 -->
      <div class="right-panel">
        <div class="ppt-preview">
          <div class="preview-contentA">
            <template v-if="previewContentA">
              <div
                class="ppt-content-display"
                style="
                  white-space: pre-wrap;
                  padding: 30px;
                  width: 100%;
                  max-width: 770px;
                  height: 100%;
                  max-height: 680px;
                  overflow-y: auto;
                  word-break: break-word;
                  color: black;
                "
                v-html="renderedPPTContent"
              ></div>
            </template>
            <template v-else>
              <el-icon :size="60"><Picture /></el-icon>
              <p>暂无PPT预览</p>
            </template>
          </div>
        </div>
        <div style="display: flex; justify-content: flex-end">
          <el-button
            type="primary"
            style="
              background-color: #0266cb;
              border-color: #0266cb;
              padding: 10px 20px;
            "
            @click="savePPT"
          >
            保存PPT
          </el-button>
        </div>
      </div>
    </div>
  </div>

  <!-- 生成文档 -->
  <el-dialog
    v-model="docDialogVisible"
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
        >生成文档
      </div>
    </template>
    <el-form
      :model="form"
      label-width="60px"
    >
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
        :loading="docLoading"
        >确定</el-button
      >
    </template>
  </el-dialog>

  <!-- 生成PPT -->
  <el-dialog
    v-model="pptDialogVisible"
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
        >生成PPT
      </div>
    </template>
    <el-form
      :model="pptForm"
      label-width="60px"
    >
      <el-form-item>
        <template #label>
          <span style="color: red; margin-right: 5px">*</span>需求
        </template>
        <el-input
          v-model="pptForm.need"
          type="textarea"
          placeholder="请输入"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button
        type="primary"
        @click="handleGeneratePPT"
        color="rgb(2,102,203)"
        :loading="pptLoading"
        >确定</el-button
      >
    </template>
  </el-dialog>
</template>

<style lang="scss" scoped>
  .ppt-content-display {
    :deep(img) {
      max-width: 100%;
    }
    :deep(pre) {
      background-color: #f5f5f5;
      padding: 10px;
      border-radius: 4px;
      overflow-x: auto;
    }
    :deep(code) {
      font-family: monospace;
    }
    :deep(table) {
      border-collapse: collapse;
      width: 100%;
      margin: 10px 0;
      th,
      td {
        border: 1px solid #ddd;
        padding: 8px;
      }
      th {
        background-color: #f2f2f2;
      }
    }
  }
  .ppt-container {
    padding: 20px;
    height: 95%;
    display: flex;
    flex-direction: column;

    .ppt-header {
      h2 {
        margin: 0;
        font-size: 24px;
        color: #333;
      }
    }

    .ppt-main {
      display: flex;
      flex: 1;
      gap: 20px;

      .left-panel {
        flex: 2;
        display: flex;
        flex-direction: column;
        background-color: #fff;
        border-radius: 8px;
        padding: 20px;
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

        .generate-section {
          margin-bottom: 20px;
          display: flex;
          justify-content: space-between;

          .generate-btn {
            font-size: 16px;
            background-color: #0266cb;
            border-color: #0266cb;
            padding: 10px 20px;
            height: 40px;
          }
        }

        .document-content {
          flex: 1;

          border-radius: 4px;
          display: flex;
          justify-content: center;
          align-items: center;
          margin-bottom: 20px;

          .empty-content {
            text-align: center;
            color: #909399;

            p {
              margin-top: 10px;
            }
          }
        }

        .action-buttons {
          display: flex;
          justify-content: flex-end;
          gap: 10px;

          .regenerate-btn {
            color: rgb(2, 102, 203);
            border: rgb(85, 169, 253) 1.5px solid;
            padding: 10px 20px;
          }

          .generate-ppt-btn {
            background-color: #0266cb;
            border-color: #0266cb;
            padding: 10px 20px;
          }
        }
      }

      .right-panel {
        flex: 3;
        display: flex;
        width: 40%;
        background-color: #fff;
        border-radius: 8px;
        padding: 20px;
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
        flex-direction: column;

        .ppt-preview {
          display: flex;
          flex: 1px;
          height: 100%;
          display: flex;
          flex-direction: column;
          gap: 16px;

          .preview-contentA {
            flex: 1;
            border-radius: 4px;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            color: #909399;
          }
        }
      }
    }
  }
</style>
