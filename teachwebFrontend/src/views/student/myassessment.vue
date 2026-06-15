<script setup>
  import { ref, onMounted, watch } from "vue";
  import { AlarmClock, Switch, Back, Right } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { useRoute, useRouter } from "vue-router";
  import { queryQuestion, queryQuestionId } from "@/api/user";
  import { useExamStore } from "@/stores/examStore";
  import { gradePaper, saveAnswer } from "@/api/student";

  const examStore = useExamStore();
  const route = useRoute();
  const router = useRouter();

  // 题目数据
  const questions = ref([]);
  // 当前显示的题目索引
  const currentQuestionIndex = ref(0);
  // 当前题目的答案
  const currentAnswer = ref("");
  // 控制全卷预览状态
  const showFullPreview = ref(false);
  // 答题卡
  const questionIds = ref([]);

  // 获取题目ID列表
  const fetchQuestionIds = async () => {
    try {
      const id = route.query.id;
      const res = await queryQuestionId(id);
      if (res.data.code === 200) {
        questionIds.value = res.data.data;
      } else {
        // ElMessage.error(res.data.message);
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
        // 初始化当前题目的答案
        if (questions.value.length > 0) {
          const storedAnswer = examStore.answers[questions.value[0].id];
          currentAnswer.value = storedAnswer || "";
        }
      } else {
        // ElMessage.error(res.data.message);
      }
    } catch (error) {
      // ElMessage.error("获取题目失败:", error);
    }
  };

  // 保存当前答案
  const saveCurrentAnswer = () => {
    if (questions.value[currentQuestionIndex.value]) {
      const question = questions.value[currentQuestionIndex.value];
      examStore.saveAnswer(question.id, currentAnswer.value);
    }
  };
  const blankAnswers = ref([]);
  // 监听当前题目变化
  watch(currentQuestionIndex, (newIndex) => {
    if (questions.value[newIndex]) {
      const question = questions.value[newIndex];
      const storedAnswer = examStore.answers[question.id];

      if (question.questionType === 4) {
        // 填空题初始化
        blankAnswers.value = Array(question.blankCount).fill("");
        if (storedAnswer) {
          currentAnswer.value = storedAnswer;
          // 如果有保存的答案，分割到各个输入框
          const answers = storedAnswer.split("|");
          answers.forEach((ans, i) => {
            if (i < blankAnswers.value.length) {
              blankAnswers.value[i] = ans;
            }
          });
        }
      } else {
        currentAnswer.value = storedAnswer || "";
      }
    }
  });

  const saveBlankAnswer = () => {
    if (questions.value[currentQuestionIndex.value]?.questionType === 4) {
      // 用"|"连接多个填空答案
      currentAnswer.value = blankAnswers.value.join("|");
      saveCurrentAnswer();
    }
  };

  // 计时器相关代码保持不变...
  const examTime = ref("00:00:00");
  const timer = ref(null);
  const seconds = ref(0);

  // 开始计时
  const startTimer = () => {
    seconds.value = 0;
    timer.value = setInterval(() => {
      seconds.value++;
      updateTimeDisplay();
    }, 1000);
  };

  // 更新显示时间
  const updateTimeDisplay = () => {
    const hours = Math.floor(seconds.value / 3600);
    const minutes = Math.floor((seconds.value % 3600) / 60);
    const secs = seconds.value % 60;
    examTime.value = `${hours.toString().padStart(2, "0")}:${minutes
      .toString()
      .padStart(2, "0")}:${secs.toString().padStart(2, "0")}`;
  };

  // 停止计时
  const stopTimer = () => {
    if (timer.value) {
      clearInterval(timer.value);
      timer.value = null;
    }
  };

  onMounted(async () => {
    await fetchQuestionIds();
    await fetchQuestions();
    startTimer();
  });

  //选择题号
  const goToQuestion = (index) => {
    saveCurrentAnswer(); // 切换题目前保存当前答案
    currentQuestionIndex.value = index;
    showFullPreview.value = false;
  };

  //已做的题目
  const hasAnswer = (index) => {
    if (!questions.value[index]) return false;
    const questionId = questions.value[index].id;
    const answer = examStore.answers[questionId];

    // 所有题型统一判断
    return answer !== undefined && answer !== "";
  };

  // 退出考试
  const exitExam = () => {
    stopTimer();
    router.push("/student/myExam");
    console.log("考试已结束，用时:", examTime.value);
  };

  // 提交考试函数
  const submitExam = async () => {
    try {
      stopTimer();

      // 检查是否所有题目都有答案
      const unansweredQuestions = questions.value.filter(
        (q, index) => !hasAnswer(index)
      );
      if (unansweredQuestions.length > 0) {
        ElMessage.error(
          `还有${unansweredQuestions.length}题未作答，请完成所有题目后再提交！`
        );
        return;
      }

      // 获取试卷ID
      const homeworkId = questions.value[0]?.homeworkId;
      if (!homeworkId) {
        ElMessage.error("获取试卷ID失败");
        return;
      }

      // 按照接口要求构建请求数据
      const submitData = questions.value.map((question) => {
        let answer = examStore.answers[question.id] || "";

        // 如果是判断题(类型2)，转换答案格式
        if (question.questionType === 2) {
          answer = answer === "正确" ? true : false;
        }

        return {
          questionId: question.id,
          submittedAnswer: answer,
        };
      });

      // 先保存答案
      const saveRes = await saveAnswer(submitData);
      if (saveRes.data.code !== 200) {
        // ElMessage.error("答案保存失败：" + saveRes.data.message);
        return;
      }
      console.log(homeworkId);

      // 然后评分
      const gradeRes = await gradePaper(homeworkId);
      if (gradeRes.data.code === 200) {
        ElMessage.success("试卷提交成功！");
        console.log("考试已提交，用时:", examTime.value);
        router.push("/student/myExam");
      } else {
        // ElMessage.error("评分失败：" + gradeRes.data.message);
      }
    } catch (error) {
      // ElMessage.error("提交过程中出错：" + error.message);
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
          <el-radio-group
            v-model="currentAnswer"
            @change="saveCurrentAnswer"
            class="judge-group"
          >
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
        >
          <el-input
            type="textarea"
            :rows="5"
            placeholder="请输入您的答案"
            v-model="currentAnswer"
            @blur="saveCurrentAnswer"
          ></el-input>
        </div>

        <!-- 填空题 -->
        <div
          class="answer-area"
          v-else-if="questions[currentQuestionIndex].questionType === 4"
        >
          <div
            v-for="n in questions[currentQuestionIndex].blankCount"
            :key="n"
            class="blank-input"
          >
            <el-input
              type="text"
              :placeholder="`请输入第${n}空答案`"
              v-model="blankAnswers[n - 1]"
              @blur="saveBlankAnswer"
            ></el-input>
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
          <p
            v-html="processContent(questions[currentQuestionIndex].content)"
          ></p>

          <!-- 选择题 -->
          <div
            class="options"
            v-if="question.questionType === 1"
          >
            <el-radio-group
              :model-value="examStore.answers[question.id] || ''"
              @change="
                (val) => {
                  examStore.saveAnswer(question.id, val);
                }
              "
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
            v-else-if="question.questionType === 2"
          >
            <el-radio-group
              :model-value="examStore.answers[question.id] || ''"
              @change="
                (val) => {
                  examStore.saveAnswer(question.id, val);
                }
              "
              class="judge-group"
            >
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
            v-else-if="question.questionType === 3"
          >
            <el-input
              type="textarea"
              :rows="5"
              placeholder="请输入您的答案"
              :model-value="examStore.answers[question.id] || ''"
              @blur="
                (e) => {
                  examStore.saveAnswer(question.id, e.target.value);
                }
              "
            ></el-input>
          </div>

          <!-- 填空题 -->
          <div
            class="answer-area"
            v-else-if="question.questionType === 4"
          >
            <div
              v-for="n in question.blankCount"
              :key="n"
              class="blank-input"
            >
              <el-input
                type="text"
                :placeholder="`请输入第${n}空答案`"
                :model-value="
                  (examStore.answers[question.id] || '').split('|')[n - 1] || ''
                "
                @blur="
                  (e) => {
                    const answers = (
                      examStore.answers[question.id] || ''
                    ).split('|');
                    answers[n - 1] = e.target.value;
                    examStore.saveAnswer(question.id, answers.join('|'));
                  }
                "
              ></el-input>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 右侧答题卡 -->
    <div class="answer-card">
      <div class="card-header">
        <span class="card-time">
          <el-icon><AlarmClock /></el-icon><span>{{ examTime }}</span>
        </span>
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
              'answered-question': hasAnswer(index),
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
          >退出考试</el-button
        >
        <el-button
          type="primary"
          plain
          class="action-btn"
          @click="submitExam"
          >提交</el-button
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
    justify-content: space-between;
    margin-top: 20px;
    margin-top: auto;
  }

  .action-btn {
    width: 48%;
  }

  .answered-question {
    background-color: rgb(196, 235, 252);
    color: rgb(2, 102, 203);
  }

  .blank-input {
    margin-bottom: 15px;
  }

  .blank-input:last-child {
    margin-bottom: 0;
  }

  /* 确保全卷预览中的选项样式一致 */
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
