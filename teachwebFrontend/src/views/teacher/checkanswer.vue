<script setup>
  import { Switch, Back, Right } from "@element-plus/icons-vue";
  import { ref, onMounted } from "vue";
  import { useRoute, useRouter } from "vue-router";
  import { queryQuestion, queryQuestionId } from "@/api/user";

  const route = useRoute();
  const router = useRouter();

  // 题目数据
  const questions = ref([]);
  // 当前显示的题目索引
  const currentQuestionIndex = ref(0);
  // 控制全卷预览状态
  const showFullPreview = ref(false);
  // 答题卡题号
  const questionIds = ref([]);

  // 获取题目ID列表
  const fetchQuestionIds = async () => {
    try {
      const id = route.query.id;
      const res = await queryQuestionId(id);
      if (res.data.code === 200) {
        questionIds.value = res.data.data;
      }
    } catch (error) {
      console.error("获取题目ID列表失败:", error);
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
      console.error("获取题目失败:", error);
    }
  };

  onMounted(async () => {
    await fetchQuestionIds();
    await fetchQuestions();
  });

  //选择题号
  const goToQuestion = (index) => {
    currentQuestionIndex.value = index;
    showFullPreview.value = false;
  };
  // 退出考试
  const exitExam = () => {
    router.push("/teacher/examReview");
  };

  const parseBlankAnswers = (answersStr) => {
    if (!answersStr) return [];
    const cleaned = answersStr.replace(/["()]/g, "");
    return cleaned.split(",").map((item) => item.trim());
  };
  const parseMarkdown = (content) => {
    if (!content) return "";
    return marked.parse(content);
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
    <!-- 单题目预览 -->
    <div
      class="question-area"
      v-if="!showFullPreview"
      style="overflow-y: auto"
    >
      <div
        class="question-content"
        v-if="questions.length > 0"
      >
        <p v-html="processContent(questions[currentQuestionIndex].content)"></p>

        <!-- 选择题 -->
        <div
          class="options"
          v-if="questions[currentQuestionIndex]?.questionType === 1"
        >
          <el-radio-group
            v-model="currentAnswer"
            @change="saveCurrentAnswer"
            class="radio-group"
          >
            <el-radio
              label="A"
              class="radio-option"
            >
              <div class="option-content">
                <span class="option-prefix">A.</span>
                <div
                  class="option-text"
                  v-html="
                    processContent(questions[currentQuestionIndex].optionA)
                  "
                ></div>
              </div>
            </el-radio>
            <el-radio
              label="B"
              class="radio-option"
            >
              <div class="option-content">
                <span class="option-prefix">B.</span>
                <div
                  class="option-text"
                  v-html="
                    processContent(questions[currentQuestionIndex].optionB)
                  "
                ></div>
              </div>
            </el-radio>
            <el-radio
              label="C"
              class="radio-option"
            >
              <div class="option-content">
                <span class="option-prefix">C.</span>
                <div
                  class="option-text"
                  v-html="
                    processContent(questions[currentQuestionIndex].optionC)
                  "
                ></div>
              </div>
            </el-radio>
            <el-radio
              label="D"
              class="radio-option"
            >
              <div class="option-content">
                <span class="option-prefix">D.</span>
                <div
                  class="option-text"
                  v-html="
                    processContent(questions[currentQuestionIndex].optionD)
                  "
                ></div>
              </div>
            </el-radio>
          </el-radio-group>
        </div>

        <!-- 判断题 -->
        <div
          class="options"
          v-else-if="questions[currentQuestionIndex].questionType === 2"
        >
          <div class="option">正确</div>
          <div class="option">错误</div>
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
        >
          <div
            v-for="n in questions[currentQuestionIndex].blankCount"
            :key="n"
            class="blank-input"
          ></div>
        </div>
        <!-- 正确答案和难度显示 -->
        <div class="answer-info">
          <div class="correct-answer">
            正确答案:
            <span v-if="questions[currentQuestionIndex].questionType === 1">
              {{ questions[currentQuestionIndex].correctAnswer }}
            </span>
            <span
              v-else-if="questions[currentQuestionIndex].questionType === 2"
            >
              {{
                questions[currentQuestionIndex].correctAnswer === 1
                  ? "正确"
                  : "错误"
              }}
            </span>
            <span
              v-else-if="questions[currentQuestionIndex].questionType === 3"
            >
              <span
                v-html="
                  processContent(questions[currentQuestionIndex].sampleAnswer)
                "
              ></span>
              <!-- {{ questions[currentQuestionIndex].sampleAnswer }} -->
            </span>
            <span
              v-else-if="questions[currentQuestionIndex].questionType === 4"
            >
              <span
                v-for="(answer, index) in parseBlankAnswers(
                  questions[currentQuestionIndex].answers
                )"
                :key="index"
                class="blank-answer"
              >
                第{{ index + 1 }}空答案: {{ answer }}
                ;
              </span>
            </span>
          </div>
          <div class="difficulty">
            本题难度:
            {{ questions[currentQuestionIndex].difficulty }}
          </div>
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

    <!-- 全卷预览 -->
    <div
      class="question-area"
      v-if="showFullPreview"
      style="overflow-y: auto"
    >
      <div class="question-content">
        <div
          v-for="(question, index) in questions"
          :key="index"
          style="margin-bottom: 30px"
        >
          <p v-html="question.content"></p>

          <!-- 选择题 -->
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
            <div class="option">正确</div>
            <div class="option">错误</div>
          </div>

          <!-- 简答题 -->
          <div
            class="answer-area"
            v-else-if="question.questionType === 3"
          ></div>

          <!-- 填空题 -->
          <div
            class="answer-area"
            v-else-if="question.questionType === 4"
          >
            <div
              v-for="n in question.blankCount"
              :key="n"
              class="blank-input"
            ></div>
          </div>
        </div>
      </div>
      <!-- 正确答案和难度显示 -->
      <div class="answer-info">
        <div class="correct-answer">
          正确答案:
          <span v-if="questions[currentQuestionIndex].correctAnswer !== null">
            {{ questions[currentQuestionIndex].correctAnswer }}
          </span>
          <span v-if="questions[currentQuestionIndex].correctAnswer !== null">
            {{
              questions[currentQuestionIndex].correctAnswer === 1
                ? "正确"
                : "错误"
            }}
          </span>
          <span v-if="questions[currentQuestionIndex].sampleAnswer !== null">
            {{ questions[currentQuestionIndex].sampleAnswer }}
          </span>
          <span v-if="questions[currentQuestionIndex].answers !== null">
            <span
              v-for="(answer, index) in parseBlankAnswers(
                questions[currentQuestionIndex].answers
              )"
              :key="index"
              class="blank-answer"
            >
              第{{ index + 1 }}空答案: {{ answer }};
            </span>
          </span>
        </div>
        <div class="difficulty">
          本题难度:
          {{ questions[currentQuestionIndex].difficulty }}
        </div>
      </div>
    </div>

    <!-- 右侧答题卡 -->
    <div class="answer-card">
      <div class="card-header">
        <span
          class="card-gaibian"
          @click="showFullPreview = !showFullPreview"
          ><span>{{ showFullPreview ? "单题预览" : "全卷预览" }}</span>
          <el-icon><Switch /></el-icon>
        </span>
      </div>
      <div class="card-title">答题卡</div>

      <div class="card-section">
        <div class="section-title">题号</div>
        <div class="question-grid">
          <div
            v-for="(id, index) in questionIds"
            :key="id"
            class="question-number"
            :class="{
              'current-question': currentQuestionIndex === index,
            }"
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
          >退出试题</el-button
        >
      </div>
    </div>
  </div>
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
    margin-left: 0px;
    margin-top: 20px;
  }

  .option {
    margin-bottom: 12px;
    font-size: 15px;
    line-height: 1.5;
  }

  .question-navigation {
    display: flex;
    justify-content: space-between;
    margin-top: 80px;
    padding: 120px;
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
    justify-content: flex-end;
    align-items: center;
    margin-bottom: 15px;
    padding: 0px;
  }

  .card-gaibian {
    text-align: center;
    font-size: 22px;
    color: rgb(2, 102, 203);
    cursor: pointer;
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
    border: 2px solid transparent;
    box-sizing: border-box;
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

  .blank-input {
    margin-bottom: 15px;
  }

  .blank-input:last-child {
    margin-bottom: 0;
  }

  .answer-info {
    margin-top: 30px;
    padding: 15px;
    background-color: #f5f5f5;
    border-radius: 4px;
    font-size: 14px;
  }

  .correct-answer {
    margin-bottom: 10px;
    font-weight: bold;
  }

  .difficulty {
    font-weight: bold;
  }

  .sample-answer {
    padding: 10px;
    background-color: #f5f5f5;
    border-radius: 4px;
    margin-top: 10px;
    white-space: pre-wrap;
  }

  .blank-answer {
    padding: 8px;
    background-color: #f5f5f5;
    border-radius: 4px;
    margin-bottom: 10px;
  }

  .radio-group {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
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

  .question-area .options {
    margin-left: 0px;
    margin-top: 20px;
  }

  .question-area .answer-area {
    margin-top: 20px;
  }
  .option-content {
    display: inline-flex;
    align-items: center;
  }

  .option-prefix {
    margin-right: 8px;
  }

  .option-text {
    display: inline-block;
    vertical-align: middle;
    line-height: normal;
  }
</style>
