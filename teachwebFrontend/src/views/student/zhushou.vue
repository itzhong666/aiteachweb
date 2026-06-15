<script setup>
  import { ref, onMounted, nextTick } from "vue";
  import {
    Plus,
    ChatLineRound,
    Promotion,
    Search,
    Delete,
  } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import {
    aiLearnService,
    aiLearnHistoryService,
    aiLearnAssistantService,
    aiLearnAllIdService,
    deleteChat,
  } from "@/api/student";
  import { userCourseService } from "@/api/user";
  const inputMessage = ref("");
  // 添加自动滚动到底部的函数
  const scrollToBottom = () => {
    nextTick(() => {
      const container = document.querySelector(".message-container");
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    });
  };

  const loading = ref(false); // 添加加载状态

  //新对话
  const xinDialogVisible = ref(false);
  const searchText = ref("");
  const ziyuanList = ref([]); // 资源列表
  const filteredZiyuan = ref([]); // 过滤后的资源列表
  const current = ref(0);
  const size = ref(10);

  // 获取资源列表
  const fetchZiyuan = async () => {
    loading.value = true;
    try {
      const res = await userCourseService({
        current: current.value,
        size: size.value,
      });

      if (res.data.code === 200) {
        const data = res.data.records || res.data.data || [];
        console.log("ziyuan", data);
        ziyuanList.value = Array.isArray(data) ? data.slice(0, 10) : [];
        filteredZiyuan.value = ziyuanList.value;
        // xinDialogVisible.value = false;
      }
    } catch (error) {
      console.error("获取资源失败:", error);
      // ElMessage.error("获取资源失败");
    } finally {
      loading.value = false;
    }
  };

  // 搜索建议
  const querySearch = (queryString, cb) => {
    const results = queryString
      ? ziyuanList.value.filter((item) => item.name.includes(queryString))
      : ziyuanList.value;
    cb(
      results.map((item) => ({
        value: item.name,
        ...item,
      }))
    );
  };

  // 选择资源
  const selectZiyuan = async (item) => {
    try {
      loading.value = true;

      const response = await aiLearnService(item.id);
      if (response.data.code === 200) {
        const newChatId = response.data.data;

        currentChatId.value = newChatId;
        selectedChatId.value = newChatId;
        messages.value = [];
        await fetchHistory();

        await loadChatHistory(newChatId);

        ElMessage.success("创建对话成功");
      }
    } catch (error) {
      // ElMessage.error("创建对话失败");
      console.error(error);
    } finally {
      loading.value = false;
      xinDialogVisible.value = false;
      searchText.value = "";
    }
  };

  const handleEditXin = () => {
    xinDialogVisible.value = true;
    searchText.value = "";
    fetchZiyuan();
  };

  //学习助手
  const currentChatId = ref(null);
  const messages = ref([]); // 存储对话消息
  const isSending = ref(false); // 发送状态
  //选中样式
  const selectedChatId = ref(null); // 存储当前选中的对话ID
  const loadingSend = ref(false);
  // 发送消息
  const sendMessage = async () => {
    if (!inputMessage.value) {
      inputMessage.value = "";
      ElMessage.warning("问题不能为空");
      return;
    }
    if (isSending.value) return;
    loadingSend.value = true;
    isSending.value = true;
    const question = inputMessage.value;

    try {
      console.log("当前对话ID:", currentChatId.value);

      if (!currentChatId.value) {
        fetchZiyuan(docId);
        if (res.data.code === 200) {
          selectedChatId.value = currentChatId.value;
        }
      }

      messages.value.push({
        id: Date.now(),
        content: question,
        isUser: true,
        time: new Date().toLocaleTimeString(),
      });
      scrollToBottom();

      // 使用 Fetch API 处理流式响应
      const response = await aiLearnAssistantService({
        question: question,
        chatId: currentChatId.value,
      });

      if (!response.ok) {
        throw new Error(`请求失败: ${response.status}`);
      }

      // 创建AI回复消息对象
      const aiMessage = {
        id: Date.now() + 1,
        content: "",
        isUser: false,
        time: new Date().toLocaleTimeString(),
      };
      messages.value.push(aiMessage);
      scrollToBottom();

      // 读取流式数据
      const reader = response.body.getReader();
      const decoder = new TextDecoder("utf-8");

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        const chunk = decoder.decode(value, { stream: true });
        aiMessage.content += chunk;
        // 触发响应式更新
        messages.value = [...messages.value];
        scrollToBottom();
      }
    } catch (error) {
      ElMessage.error("发送失败: " + error.message);
      console.error("发送失败:", error);
    } finally {
      inputMessage.value = "";
      isSending.value = false;
      loadingSend.value = false;
    }
  };
  //历史记录
  const historyList = ref([]); // 改为响应式数组
  // 获取历史记录
  const fetchHistory = async () => {
    try {
      loading.value = true;
      const res = await aiLearnAllIdService();
      console.log("history", res);
      if (res.data.code === 200) {
        historyList.value = res.data.data;
        if (res.data.data.length > 0) {
          selectedChatId.value = res.data.data[0].id;
          await loadChatHistory(res.data.data[0].id); // 加载第一条历史记录
        }
      }
    } catch (error) {
      console.error("获取历史记录失败:", error);
    } finally {
      loading.value = false;
    }
  };
  onMounted(() => {
    fetchHistory();
  });
  //加载历史对话
  const loadChatHistory = async (chatId) => {
    selectedChatId.value = chatId;
    currentChatId.value = chatId;
    try {
      loading.value = true;
      const res = await aiLearnHistoryService(chatId);
      if (res[0].code === 200) {
        messages.value = res[0].data.map((item) => ({
          id: Date.now() + Math.random(),
          content: item.content,
          isUser: item.role === "user",
        }));
        currentChatId.value = chatId;
        scrollToBottom();
      }
    } catch (error) {
      console.error("加载对话历史失败:", error);
      // ElMessage.error("加载对话历史失败");
    } finally {
      loading.value = false;
    }
  };

  //删除对话
  const deleteChatItem = async (chatId, event) => {
    event.stopPropagation(); // 阻止事件冒泡，避免触发loadChatHistory
    try {
      const res = await deleteChat(chatId);
      if (res.data.code === 200) {
        ElMessage.success("删除成功");
        await fetchHistory(); // 刷新历史记录列表
        if (currentChatId.value === chatId) {
          // 如果删除的是当前对话，清空消息
          messages.value = [];
          currentChatId.value = null;
          selectedChatId.value = null;
        }
      }
    } catch (error) {
      // ElMessage.error("删除失败");
      console.error("删除失败:", error);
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
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<template>
  <div class="main-container">
    <!-- 左侧历史记录面板 -->
    <div class="left-panel">
      <div class="history-header">
        <h2 style="font-size: 24px">历史记录</h2>
        <el-button
          type="primary"
          color="rgb(2, 102, 203)"
          @click="handleEditXin"
        >
          <el-icon><Plus /></el-icon>新对话
        </el-button>
      </div>

      <div class="history-list">
        <el-skeleton
          :rows="5"
          animated
          v-if="loading"
        />
        <template v-else-if="historyList.length > 0">
          <div
            class="history-date-group"
            v-for="item in historyList"
            :key="item.id"
          >
            <div
              @click="loadChatHistory(item.id)"
              class="history-item"
              :class="{ active: selectedChatId === item.id }"
            >
              对话{{ item.id }}：{{ item.name }}
              <el-button
                size="size"
                @click.stop="deleteChatItem(item.id, $event)"
                class="delete-button"
                ><el-icon><Delete /></el-icon
              ></el-button>
            </div>
          </div>
        </template>
        <div
          v-else
          class="empty-history"
          style=""
        >
          <div style="text-align: center; color: #999">暂无历史记录</div>
        </div>
      </div>
    </div>
    <!-- 右侧内容展示面板 -->
    <div class="right-panel">
      <div class="content-body">
        <div
          v-if="messages.length > 0"
          class="message-container"
        >
          <div
            v-for="msg in messages"
            :key="msg.id"
            class="message"
            :class="{ 'user-message': msg.isUser }"
          >
            <div
              class="message-content"
              v-html="msg.isUser ? msg.content : processContent(msg.content)"
            ></div>
          </div>
        </div>
        <div
          v-else
          class="empty-state"
        >
          <el-icon :size="60"><ChatLineRound /></el-icon>
          <p>暂无内容，请输入问题开始对话</p>
        </div>
      </div>

      <div class="input-area">
        <el-input
          type="textarea"
          :rows="3"
          placeholder="请输入你的问题"
          v-model="inputMessage"
          @keyup.enter.native="sendMessage"
        />
        <div class="input-actions">
          <el-button
            type="primary"
            class="send-btn"
            @click="sendMessage"
            :loading="isSending"
          >
            <el-icon><Promotion /></el-icon>发送
          </el-button>
        </div>
      </div>
    </div>
  </div>

  <!-- 新对话弹窗 -->
  <el-dialog
    v-model="xinDialogVisible"
    title=""
    width="400px"
    align-center
  >
    <div class="ziyuan-select-container">
      <el-autocomplete
        v-model="searchText"
        placeholder="搜索资源名称"
        clearable
        class="search-input"
        :fetch-suggestions="querySearch"
        :trigger-on-focus="false"
        @select="selectZiyuan"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-autocomplete>

      <div class="ziyuan-list">
        <el-scrollbar max-height="300px">
          <div
            v-for="item in filteredZiyuan"
            :key="item"
            class="ziyuan-item"
            @click="selectZiyuan(item)"
          >
            {{ item.name }}
          </div>

          <div
            v-if="filteredZiyuan.length === 0 && !loading"
            class="empty-tip"
          >
            暂无资源数据
          </div>
        </el-scrollbar>
      </div>
    </div>
  </el-dialog>
</template>
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<!--  -->
<style lang="scss" scoped>
  // 选中样式
  .history-item {
    padding: 12px 15px;
    margin-bottom: 8px;
    background-color: #f6f7f9;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.3s;
    font-size: 14px;
    position: relative;

    &:hover {
      background-color: #f0f7ff;
      color: rgb(2, 102, 203);
    }

    &.active {
      background-color: #e1f0ff; /* 选中时的背景色 */
      color: #0266cb; /* 选中时的文字颜色 */
      font-weight: 500; /* 可选：加粗文本 */
      border-left: 3px solid #0266cb; /* 可选：左侧边框高亮 */
    }

    .delete-button {
      position: absolute;
      right: 0px;
      top: 7px;
      border: none;
      background-color: transparent;
      color: rgb(2, 102, 203);
    }
    .delete-button:hover {
      color: rgb(223, 59, 59) !important;
    }
  }

  /* 消息样式 */
  .message-container {
    max-width: 100%;
    padding: 20px;
    overflow-y: auto;
    flex: 1;
    max-height: calc(100vh - 250px);
    height: 100%;

    .message {
      margin-bottom: 20px;
      max-width: 80%;

      .message-content {
        padding: 12px 16px;
        border-radius: 8px;
        background: #f5f7fa;
        word-break: break-word;
        display: inline-block;
        max-width: 100%;
      }

      .message-time {
        font-size: 12px;
        color: #999;
        margin-top: 4px;
      }

      &.user-message {
        margin-left: auto;
        text-align: right;

        .message-content {
          background: #e1f0ff;
          color: #0266cb;
        }
      }
    }
  }

  .ziyuan-select-container {
    padding: 20px;

    .search-input {
      margin-bottom: 20px;
      width: 100%;
    }

    .ziyuan-list {
      border: 1px solid #ebeef5;
      border-radius: 4px;
      margin-top: 20px;

      .ziyuan-item {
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

      .empty-tip {
        padding: 20px;
        text-align: center;
        color: #909399;
      }
    }
  }
  .main-container {
    display: flex;
    height: 95%;
    background-color: rgb(240, 240, 240);
    padding: 20px;

    /* 左侧面板样式 */
    .left-panel {
      width: 300px;
      padding: 20px;
      border-right: 1px solid #eaeaea;
      display: flex;
      flex-direction: column;
      background-color: white;
      box-shadow: 4px 0 6px 4px rgba(0, 0, 0, 0.05);
      .history-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;

        h2 {
          font-size: 18px;
          font-weight: 500;
        }

        .el-button {
          padding: 8px 15px;
        }
      }

      .history-list {
        flex: 1;
        overflow-y: auto;
        margin-bottom: 20px;

        .history-date-group {
          margin-bottom: 20px;

          .history-item {
            padding: 12px 15px;
            margin-bottom: 8px;
            background-color: #f6f7f9;
            border-radius: 4px;
            cursor: pointer;
            transition: all 0.3s;
            font-size: 14px;

            &:hover {
              background-color: #f0f7ff;
              color: rgb(2, 102, 203);
            }
          }
        }
      }

      .search-area {
        .el-input {
          :deep(.el-input-group__append) {
            background-color: rgb(2, 102, 203);
            color: white;
            border: none;
          }
        }
      }
    }

    /* 右侧面板样式 */
    .right-panel {
      flex: 1;
      display: flex;
      flex-direction: column;
      padding: 20px;
      background-color: #fff;
      margin-left: 16px;
      min-height: 0;
      overflow: hidden;

      .content-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
        padding-bottom: 15px;
        border-bottom: 1px solid #eaeaea;

        h3 {
          font-size: 16px;
          font-weight: 500;
        }

        .action-buttons {
          .el-button {
            margin-left: 10px;
          }
        }
      }

      .content-body {
        flex: 1;
        display: flex;
        justify-content: center;
        align-items: center;
        overflow-y: auto;
        overflow: hidden;

        .empty-state {
          text-align: center;
          color: #999;

          .el-icon {
            margin-bottom: 10px;
          }

          p {
            font-size: 14px;
          }
        }
      }

      .input-area {
        margin-top: 20px;
        position: relative;
        flex-shrink: 0; /* 禁止输入框压缩 */
        margin-top: auto; /* 贴底部 */

        .input-wrapper {
          position: relative;
        }

        .file-preview-below {
          margin-top: 8px;
          padding: 8px 12px;
          background-color: #f5f7fa;
          border: 1px solid #ebeef5;
          border-radius: 4px;
          display: flex;
          align-items: center;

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
            color: #909399;

            &:hover {
              color: #f56c6c;
            }
          }
        }
      }

      .el-textarea {
        margin-bottom: 10px;
        :deep(.el-textarea__inner) {
          padding-right: 90px;
          padding-bottom: 40px;
        }
      }

      .upload-btn {
        position: absolute;
        left: 10px;
        bottom: 20px;
        z-index: 2;

        .el-button {
          padding: 8px;
          color: #666;
          font-size: 30px;

          &:hover {
            color: rgb(2, 102, 203);
          }
        }
      }

      .send-btn {
        position: absolute;
        right: 10px;
        top: 10px;
        width: auto;
        padding: 8px 15px;
        z-index: 1;
        background-color: rgb(2, 102, 203);
      }
    }
  }
</style>
