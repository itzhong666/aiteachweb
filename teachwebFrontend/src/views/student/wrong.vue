<script setup>
  import { ElMessage } from "element-plus";
  import { useRoute, useRouter } from "vue-router";
  import { ref, onMounted } from "vue";
  import { queryErrorQuestion, queryAnswerAnalysis } from "@/api/student";

  const route = useRoute();
  const router = useRouter();

  // 题目数据
  const question = ref(null);
  // 控制解析显示状态
  const aiDialogVisible = ref(false);
  // 智能解析内容
  const analysisContent = ref("");

  // 获取题目数据
  const fetchQuestions = async () => {
    try {
      const id = route.query.id;
      const res = await queryErrorQuestion(id);

      if (res.data.code === 200) {
        question.value = res.data.data;
      }
    } catch (error) {
      console.log(error);

      // ElMessage.error("获取题目失败");
    }
  };
  onMounted(() => {
    fetchQuestions();
  });

  // 退出
  const exit = () => {
    router.push("/student/wrongAnswerBook");
    console.log("已退出考试");
  };

  //解析
  const showAnalysis = async () => {
    try {
      analysisContent.value = "正在生成解析...";
      aiDialogVisible.value = true;
      const id = route.query.id;
      const response = await queryAnswerAnalysis(id);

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
  // 解析填空题答案
  const parseBlankAnswers = (answers, blankCount) => {
    if (!answers || typeof answers !== "string") {
      return Array(blankCount || 2).fill("暂无答案");
    }

    try {
      // 去除引号和括号
      const cleaned = answers.replace(/^["'\(]+|["'\)]+$/g, "");
      // 分割答案并过滤空值
      return cleaned
        .split(",")
        .map((a) => a.trim())
        .filter(Boolean);
    } catch (e) {
      console.error("解析答案失败:", e);
      return Array(blankCount || 2).fill("解析错误");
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
  <div class="exam-container">
    <div class="question-area">
      <div
        class="question-content"
        v-if="question"
      >
        <!-- 题目内容 -->
        <p
          v-html="question.content"
          style="display: inline-block; margin-right: 20px"
        ></p>
        <div
          class="options"
          v-if="question.questionType === 1"
        >
          <div class="option">A. {{ question.optionA }}</div>
          <div class="option">B. {{ question.optionB }}</div>
          <div class="option">C. {{ question.optionC }}</div>
          <div class="option">D. {{ question.optionD }}</div>
        </div>

        <!-- 判断题 -->
        <div
          class="options"
          v-else-if="question.questionType === 2"
        >
          <el-radio-group>
            <el-radio label="正确">正确</el-radio>
            <el-radio label="错误">错误</el-radio>
          </el-radio-group>
        </div>

        <!-- 简答题 -->
        <div
          class="answer-area"
          v-else-if="question.questionType === 3"
        ></div>

        <!-- 填空题 -->
        <div
          class="blank-answers"
          v-else-if="question.questionType === 4"
        ></div>
      </div>
      <div
        v-else
        class="no-data"
      >
        {{ question === null ? "正在加载..." : "暂无题目数据" }}
      </div>
    </div>
    <!-- 答案解析 -->
    <div class="answer-card">
      <div class="answer-info">
        <div class="answer-item">
          <span class="label">正确答案：</span>
          <span class="value">
            <!-- 单选题 -->
            <template v-if="question?.questionType === 1">
              {{ question?.correctAnswer }}
            </template>
            <!-- 判断题 -->
            <template v-else-if="question?.questionType === 2">
              {{ question?.correctAnswer === "1" ? "正确" : "错误" }}
            </template>
            <!-- 简答题 -->
            <template v-else-if="question?.questionType === 3">
              <span v-html="processContent(question?.sampleAnswer)"></span>
            </template>
            <!-- 填空题 -->
            <template v-else-if="question?.questionType === 4">
              <div>
                <template v-if="question?.answers">
                  <div
                    v-for="(ans, index) in parseBlankAnswers(
                      question.answers,
                      question.blankCount
                    )"
                    :key="index"
                  >
                    空{{ index + 1 }}: {{ ans }}
                  </div>
                </template>
                <div v-else>暂无答案</div>
              </div>
            </template>
          </span>
        </div>
        <div class="answer-item">
          <span class="label">本题难度：</span>
          <span class="value">
            {{ question?.difficulty }}
          </span>
        </div>
        <el-button
          type="text"
          @click="showAnalysis()"
          class="analysis-btn"
        >
          AI智能解析
        </el-button>
      </div>
      <div class="action-buttons">
        <el-button
          type="danger"
          plain
          class="action-btn"
          @click="exit"
          >返回错题本</el-button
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
        <pre
          v-if="analysisContent"
          v-html="processContent(analysisContent)"
        ></pre>
        <!-- <pre v-if="analysisContent">{{ analysisContent }}</pre> -->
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

  .options {
    margin-left: 30px;
  }

  .option {
    margin-bottom: 12px;
    font-size: 15px;
    line-height: 4;
  }

  .nav-btn {
    font-size: 16px;
    color: white;
    background-color: rgb(2, 102, 203);
    width: 122px;
    border-radius: 50px;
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
    background-color: #f0f0f0;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
  }

  .question-number:hover {
    background-color: rgb(235, 249, 255);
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

  /* 学生答案信息样式 */
  .answer-info {
    font-size: 16px;
    margin: 20px 0;
    border-radius: 4px;
  }

  .answer-item {
    margin: 10px;
    display: flex;
    font-size: 16px;
    margin-bottom: 20px;
  }

  .answer-item .label {
    font-weight: 500;
    margin-right: 10px;
    min-width: 80px;
  }

  .analysis-btn {
    font-size: 16px;
    display: flex;
    justify-content: left;
    text-decoration: underline;
    width: 100%;
    margin: 10px;
    border-radius: 4px;
    color: rgb(2, 102, 203);
  }
  .analysis-btn:hover {
    color: rgb(2, 102, 203);
  }
  .no-data {
    padding: 50px;
    text-align: center;
    color: #999;
  }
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
</style>
