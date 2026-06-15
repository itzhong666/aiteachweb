<script setup>
  import { Back, Right, Plus } from "@element-plus/icons-vue";
  import { ref, onMounted } from "vue";
  import { ElMessage } from "element-plus";
  import { useRoute, useRouter } from "vue-router";
  import {
    queryAnswerRecord,
    queryAnswerAnalysis,
    addErrorQuestion,
  } from "@/api/student";
  import { queryQuestion, queryQuestionId } from "@/api/user";

  const route = useRoute();
  const router = useRouter();

  // 题目数据
  const questions = ref([]);
  // 题目ID列表
  const questionIds = ref([]);
  // 当前显示的题目索引
  const currentQuestionIndex = ref(0);
  // 答题记录数据
  const answerRecords = ref([]);
  // 控制解析显示状态
  const aiDialogVisible = ref(false);
  // 新增智能解析内容
  const analysisContent = ref("");

  // 获取题目ID列表
  const fetchQuestionIds = async () => {
    try {
      const id = route.query.id;
      const res = await queryQuestionId(id);
      if (res.data.code === 200) {
        questionIds.value = res.data.data;
      } else {
        ElMessage.error(res.data.message);
      }
    } catch (error) {
      // ElMessage.error("获取题目ID列表失败:", error);
    }
  };

  // 获取题目数据
  const fetchQuestions = async () => {
    try {
      const id = route.query.id;
      const res = await queryQuestion(id);
      if (res.data.code === 200) {
        questions.value = res.data.data;
      }
    } catch (error) {
      // ElMessage.error("获取题目失败:", error);
    }
  };
  // 获取答题记录
  const fetchAnswerRecords = async () => {
    try {
      const id = route.query.id;
      const res = await queryAnswerRecord(id);
      if (res.data.code === 200) {
        answerRecords.value = res.data.data;
      }
    } catch (error) {
      // ElMessage.error("获取答题记录失败:", error);
    }
  };
  onMounted(async () => {
    await fetchQuestionIds();
    await fetchQuestions();
    await fetchAnswerRecords();
  });

  // 获取当前题目的答题记录
  const getCurrentAnswerRecord = () => {
    if (
      !questions.value[currentQuestionIndex.value] ||
      !answerRecords.value.length
    )
      return null;
    return answerRecords.value.find(
      (record) =>
        record.questionId === questions.value[currentQuestionIndex.value].id
    );
  };

  // 跳转到指定题目
  const goToQuestion = (index) => {
    currentQuestionIndex.value = index;
    showAnalysis.value = false;
  };

  //添加错题
  const addToErrorQuestion = async () => {
    console.log(questions.value[currentQuestionIndex.value].id);

    try {
      const currentQuestionId = questions.value[currentQuestionIndex.value].id;
      const res = await addErrorQuestion(currentQuestionId);
      if (res.data.code === 200) {
        ElMessage.success("已加入错题本");
      } else {
        // ElMessage.error(res.data.message);
      }
    } catch (error) {
      // ElMessage.error("加入错题本失败:", error);
    }
  };

  // 退出考试
  const exitExam = () => {
    router.push("/student/myExam");
    console.log("已退出考试");
  };

  //解析
  const showAnalysis = async () => {
    const currentRecord = getCurrentAnswerRecord();
    if (!currentRecord || !currentRecord.questionId) {
      ElMessage.warning("无法获取题目ID");
      return;
    }

    try {
      analysisContent.value = "正在生成解析...";
      aiDialogVisible.value = true;

      // 修改3：调用接口并处理响应
      const response = await queryAnswerAnalysis(currentRecord.questionId);

      if (!response.ok) {
        throw new Error(`请求失败: ${response.status}`);
      }

      // 处理流式数据
      const reader = response.body.getReader();
      const decoder = new TextDecoder("utf-8");
      analysisContent.value = "";

      while (true) {
        const { done, value } = await reader.read();
        if (done) break;

        const chunk = decoder.decode(value, { stream: true });
        analysisContent.value += chunk;
      }
    } catch (error) {
      console.error("获取解析失败:", error);
      analysisContent.value = "获取解析失败，请稍后再试";
      // ElMessage.error("获取解析失败");
    }
  };
</script>

<template>
  <div class="exam-container">
    <div
      class="question-area"
      style="overflow-y: auto"
    >
      <div
        class="question-content"
        v-if="questions.length > 0"
      >
        <p
          v-html="questions[currentQuestionIndex].content"
          style="display: inline-block; margin-right: 20px"
        ></p>
        <el-button
          style="
            border-color: transparent;
            background-color: rgb(218, 237, 246);
            color: rgb(2, 102, 203);
            border-radius: 40px;
          "
          @click="addToErrorQuestion()"
        >
          加入错题本&nbsp;&nbsp;<el-icon><Plus /></el-icon>
        </el-button>
        <!-- 选择题 -->
        <div
          class="options"
          v-if="questions[currentQuestionIndex].questionType === 1"
        >
          <div class="option">
            A. {{ questions[currentQuestionIndex].optionA }}
          </div>
          <div class="option">
            B. {{ questions[currentQuestionIndex].optionB }}
          </div>
          <div class="option">
            C. {{ questions[currentQuestionIndex].optionC }}
          </div>
          <div class="option">
            D. {{ questions[currentQuestionIndex].optionD }}
          </div>
        </div>
        <!-- 判断题 -->
        <div
          class="options"
          v-else-if="questions[currentQuestionIndex].questionType === 2"
        >
          <el-radio-group class="judge-group">
            <el-radio
              label="正确"
              class="judge-option"
              >正确</el-radio
            >
            <el-radio
              label="错误"
              class="judge-option"
              >错误</el-radio
            >
          </el-radio-group>
        </div>
        <!-- 简答题 -->
        <div
          class="answer-area"
          v-else-if="questions[currentQuestionIndex].questionType === 3"
        ></div>

        <!-- 填空题 -->
        <div
          class="answer-area"
          v-else-if="questions[currentQuestionIndex].questionType === 4"
        ></div>
        <!-- 答案解析 -->
        <div
          class="answer-info"
          v-if="getCurrentAnswerRecord()"
        >
          <div class="answer-item">
            <span class="label">你的答案：</span>
            <span class="value">{{
              getCurrentAnswerRecord().submittedAnswer
            }}</span>
          </div>
          <div class="answer-item">
            <span class="label">本题得分：</span>
            <span class="value"
              >{{ getCurrentAnswerRecord().score || "暂无得" }}分/{{
                questions[currentQuestionIndex].score
              }}分</span
            >
          </div>
          <div class="answer-item">
            <span class="label">本题难度：</span>
            <span class="value">{{
              questions[currentQuestionIndex].difficulty
            }}</span>
          </div>
          <el-button
            type="text"
            @click="showAnalysis()"
            class="analysis-btn"
          >
            点击查看AI智能解析
          </el-button>
        </div>
      </div>

      <div class="question-navigation">
        <el-button
          type="text"
          class="nav-btn"
          @click="currentQuestionIndex = Math.max(0, currentQuestionIndex - 1)"
          ><el-icon><Back /></el-icon>上一题</el-button
        >
        <el-button
          type="text"
          class="nav-btn"
          @click="
            currentQuestionIndex = Math.min(
              questions.length - 1,
              currentQuestionIndex + 1
            )
          "
          >下一题<el-icon><right /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="answer-card">
      <div class="card-title">答题卡</div>

      <div class="card-section">
        <div class="section-title">题号</div>
        <div class="question-grid">
          <div
            v-for="(id, index) in questionIds"
            :key="id"
            class="question-number"
            :class="{ 'current-question': currentQuestionIndex === index }"
            @click="goToQuestion(index)"
          >
            {{ index + 1 }}
          </div>
        </div>
      </div>
      <div class="action-buttons">
        <el-button
          type="danger"
          plain
          class="action-btn"
          @click="exitExam"
          >退出</el-button
        >
      </div>
    </div>
  </div>

  <!-- 智能解析弹窗 -->
  <el-dialog
    v-model="aiDialogVisible"
    title="解析"
    width="500px"
    style="background-color: rgb(246, 247, 249)"
    class="bangding-dialog"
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
        >智能解析
      </div>
    </template>
    <div class="dialog-content">
      <div v-if="analysisContent">
        <pre v-if="analysisContent">{{ analysisContent }}</pre>
        <div v-else>正在生成解析，请稍候...</div>
      </div>
    </div>
  </el-dialog>
</template>

<style scoped>
  .exam-container {
    display: flex;
    height: 100%;
    font-family: Arial, sans-serif;
    background-color: rgb(240, 240, 240);
  }

  .question-area {
    flex: 1;
    padding: 20px;
    background-color: white;
    margin: 10px;
    border-radius: 5px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }

  .question-content {
    line-height: 3;
    margin-bottom: 20px;
    font-size: 16px;
    padding: 50px;
  }

  .radio-option {
    display: block;
    margin: 0;
    padding: 8px 0;
    white-space: nowrap;
    line-height: 1.5;
  }

  .el-radio :deep(.el-radio__label) {
    margin-left: 8px;
    vertical-align: middle;
  }

  .el-radio :deep(.el-radio__input) {
    vertical-align: middle;
  }

  .options {
    margin-left: 0px;
    margin-top: 20px;
  }

  .judge-group {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .judge-option {
    display: block;
    margin: 0;
    padding: 8px 0;
    white-space: nowrap;
    line-height: 1.5;
  }

  .option {
    margin-bottom: 12px;
    font-size: 15px;
    line-height: 4;
  }

  .question-navigation {
    display: flex;
    justify-content: space-between;
    padding-left: 120px;
    padding-right: 120px;
  }

  .nav-btn {
    font-size: 16px;
    color: white;
    background-color: rgb(2, 102, 203);
    width: 122px;
    border-radius: 50px;
  }
  .nav-btn:hover {
    background-color: rgb(2, 102, 203);
    color: white;
  }

  .nav-btn:active {
    background-color: rgb(2, 102, 203);
    color: white;
  }

  .answer-card {
    width: 300px;
    padding: 15px;
    background-color: white;
    margin: 10px;
    border-radius: 5px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    display: flex;
    flex-direction: column;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    padding: 0px;
  }

  .card-time {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 22px;
    color: rgb(2, 102, 203);
  }

  .card-gaibian {
    text-align: center;
    font-size: 22px;
    color: rgb(2, 102, 203);
    cursor: pointer;
  }

  .card-preview {
    font-size: 14px;
    color: #666;
    cursor: pointer;
  }

  .card-preview:hover {
    color: rgb(2, 102, 203);
    text-decoration: underline;
  }

  .card-title {
    font-size: 18px;
    font-weight: bold;
    margin-bottom: 15px;
    padding-bottom: 10px;
    border-bottom: 1px solid #eee;
    text-align: center;
  }

  .card-section {
    margin-bottom: 20px;
  }

  .section-title {
    font-size: 15px;
    font-weight: bold;
    margin-bottom: 10px;
  }

  .question-grid {
    display: grid;
    grid-template-columns: repeat(6, 1fr);
    gap: 8px;
  }

  .question-number {
    width: 30px;
    height: 30px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
    border: 2px solid transparent;
    box-sizing: border-box;
    background-color: rgb(196, 235, 252);
    color: rgb(2, 102, 203);
  }

  .question-number:hover {
    background-color: rgb(235, 249, 255);
    color: rgb(2, 102, 203);
  }
  .current-question {
    background-color: rgb(235, 249, 255);
    border: rgb(85, 169, 253) 2px solid;
    color: rgb(2, 102, 203);
  }
  .action-buttons {
    display: flex;
    justify-content: center;
    margin-top: 20px;
    margin-top: auto;
  }

  .action-btn {
    width: 48%;
  }

  .question-area .options {
    margin-left: 0px;
    margin-top: 20px;
  }

  .question-area .answer-area {
    margin-top: 20px;
  }

  /* 学生答案信息样式 */
  .answer-info {
    margin: 20px 0;
    border-radius: 4px;
  }

  .answer-item {
    margin-bottom: 10px;
    display: flex;
    font-size: 15px;
  }

  .answer-item .label {
    font-weight: 500;
    margin-right: 10px;
    min-width: 80px;
  }

  .analysis-btn {
    display: flex;
    justify-content: left;
    text-decoration: underline;
    width: 100%;
    margin-top: 20px;
    border-radius: 4px;
    color: rgb(2, 102, 203);
  }
  .analysis-btn:hover {
    color: rgb(2, 102, 203);
  }

  /* 弹窗内容样式 */
  .dialog-content {
    max-height: 400px;
    overflow-y: auto;
    padding: 10px;
    line-height: 1.6;
    white-space: pre-wrap;
    background-color: white;
    border-radius: 4px;
  }

  pre {
    margin: 0;
    font-family: inherit;
    white-space: pre-wrap;
    word-wrap: break-word;
  }
  /* 学生答案信息样式 */
  .answer-info {
    margin: 20px 0;
    border-radius: 4px;
  }

  .answer-item {
    margin-bottom: 10px;
    display: flex;
    font-size: 15px;
  }

  .answer-item .label {
    font-weight: 500;
    margin-right: 10px;
    min-width: 80px;
  }

  .analysis-btn {
    display: flex;
    justify-content: left;
    text-decoration: underline;
    width: 100%;
    margin-top: 20px;
    border-radius: 4px;
    color: rgb(2, 102, 203);
  }
  .analysis-btn:hover {
    color: rgb(2, 102, 203);
  }

  /* 弹窗内容样式 */
  .dialog-content {
    max-height: 400px;
    overflow-y: auto;
    padding: 10px;
    line-height: 1.6;
    white-space: pre-wrap;
    background-color: white;
    border-radius: 4px;
  }

  pre {
    margin: 0;
    font-family: inherit;
    white-space: pre-wrap;
    word-wrap: break-word;
  }
</style>
