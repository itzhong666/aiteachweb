<script setup>
  import * as echarts from "echarts";
  import {
    getTeacherOperationLog,
    getStudentOperationLog,
  } from "../../api/admin";
  import { ref, onMounted } from "vue";
  // 时间范围
  const teacherTimeRange = ref(1);
  const studentTimeRange = ref(1);
  const toggleTeacherTimeRange = () => {
    teacherTimeRange.value = teacherTimeRange.value === 1 ? 2 : 1;
    teacherOperationLog();
  };

  const toggleStudentTimeRange = () => {
    studentTimeRange.value = studentTimeRange.value === 1 ? 2 : 1;
    studentOperationLog();
  };
  //老师
  const teacherOperationLog = async () => {
    try {
      const res = await getTeacherOperationLog(teacherTimeRange.value);

      if (res.data.code === 200) {
        initTeacherChart(res.data.data);
      }
    } catch (error) {
      console.error("获取老师操作日志失败:", error);
    }
  };
  onMounted(() => {
    teacherOperationLog();
  });
  // 初始化老师图表
  const initTeacherChart = (data) => {
    const chartDom = document.getElementById("teacherChart");
    if (!chartDom) return;

    const myChart = echarts.init(chartDom);

    // 提取操作名称和数量
    const operations = data.map((item) => item.operation);
    const nums = data.map((item) => item.num);

    const option = {
      tooltip: {
        trigger: "axis",
        axisPointer: {
          type: "shadow",
        },
      },
      xAxis: {
        type: "category",
        data: operations,
        axisLabel: {
          rotate: 30, // 如果名称太长可以旋转
          interval: 0, // 显示所有标签
        },
      },
      yAxis: {
        type: "value",
        name: "使用次数",
      },
      series: [
        {
          data: nums,
          type: "bar",
          itemStyle: {
            color: "rgb(2, 102, 203)", // 自定义柱状图颜色
          },
          barWidth: "40%", // 控制柱条宽度
        },
      ],
      grid: {
        left: "10%",
        right: "10%",
        bottom: "10%",
        top: "20%",
        containLabel: true,
      },
    };

    myChart.setOption(option);

    // 响应式调整
    window.addEventListener("resize", function () {
      myChart.resize();
    });
  };
  //学生
  const studentOperationLog = async () => {
    try {
      const res = await getStudentOperationLog(studentTimeRange.value);

      if (res.data.code === 200) {
        initStudentChart(res.data.data);
      }
    } catch (error) {
      console.error("获取学生操作日志失败:", error);
    }
  };

  // 初始化学生图表
  const initStudentChart = (data) => {
    const chartDom = document.getElementById("studentChart");
    if (!chartDom) return;

    const myChart = echarts.init(chartDom);

    // 提取操作名称和数量
    const operations = data.map((item) => item.operation);
    const nums = data.map((item) => item.num);

    const option = {
      tooltip: {
        trigger: "axis",
        axisPointer: {
          type: "shadow",
        },
      },
      xAxis: {
        type: "category",
        data: operations,
        axisLabel: {
          rotate: 30,
          interval: 0,
        },
      },
      yAxis: {
        type: "value",
        name: "使用次数",
      },
      series: [
        {
          data: nums,
          type: "bar",
          itemStyle: {
            color: "rgb(2, 102, 203)", // 使用不同颜色区分学生图表
          },
          barWidth: "40%",
        },
      ],
      grid: {
        left: "10%",
        right: "10%",
        bottom: "10%",
        top: "20%",
        containLabel: true,
      },
    };

    myChart.setOption(option);

    window.addEventListener("resize", function () {
      myChart.resize();
    });
  };

  onMounted(() => {
    teacherOperationLog();
    studentOperationLog();
  });
</script>
<template>
  <div class="dashboard-overview-container">
    <!-- 左边 -->
    <div class="dashboard-left-column">
      <!-- 左上 -->
      <div class="dashboard-left-top">
        <!-- 统计卡片区域 -->
        <div class="dashboard-stats-cards">
          <div class="stats-card prep-time">
            <h3 style="color: rgb(113, 110, 117)">备课与修正平均耗时</h3>
            <p
              class="stat-value"
              style="color: black"
            >
              4.2 <span class="unit">小时/课时</span>
            </p>
            <p class="stat-change positive">
              8.3% <span style="color: rgb(113, 110, 117)">较上学期</span>
            </p>
            <div class="stat-progress">
              <span>平均耗时</span>
              <span class="stat-target">目标：6小时</span>
            </div>
            <div
              style="
                width: 100%;
                height: 8px;
                background: linear-gradient(
                  to right,
                  rgb(2, 102, 203) 70%,
                  rgb(227, 226, 232) 30%
                );
                margin-top: 5px;
                border-radius: 7px;
              "
            ></div>
          </div>
          <div class="stats-card exam-design-time">
            <h3 style="color: rgb(113, 110, 117)">考核设计平均耗时</h3>
            <p
              class="stat-value"
              style="color: black"
            >
              2.8 <span class="unit">小时/课时</span>
            </p>
            <p class="stat-change negative">
              -1.2% <span style="color: rgb(113, 110, 117)">较上学期</span>
            </p>
            <div class="stat-progress">
              <span>平均耗时</span>
              <span class="stat-target">目标：5小时</span>
            </div>
            <div
              style="
                width: 100%;
                height: 8px;
                background: linear-gradient(
                  to right,
                  rgb(2, 102, 203) 55%,
                  rgb(227, 226, 232) 45%
                );
                margin-top: 5px;
                border-radius: 7px;
              "
            ></div>
          </div>
        </div>

        <!-- 课程优化方向 -->
        <div class="dashboard-optimization">
          <div class="optimization-card">
            <h2>课程优化方向</h2>
            <div class="optimization-content">
              <div class="optimization-section math-optimization">
                <h3 style="color: rgb(2, 102, 203)">
                  数学：提升基础题型掌握程度
                </h3>
                <p>近三次考核题中函数模块通过率仅57%，需加强基础概念的讲解。</p>
              </div>
              <div class="optimization-section chinese-optimization">
                <h3 style="color: rgb(255, 141, 40)">
                  语文：提升古诗词背诵准确度
                </h3>
                <p>近次考核题中古诗模块通过率仅44%，需着重背诵准确熟练。</p>
              </div>
              <div class="optimization-section english-optimization">
                <h3 style="color: rgb(52, 199, 89)">英语：着重作文</h3>
                <p>近次考核题中作文模块平均得分仅8分，需重点积累好词好句。</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 左下 -->
      <div class="dashboard-left-bottom">
        <div class="learning-outcome-card">
          <h2>学生学习效果</h2>
          <div class="images-row">
            <div class="knowledge-mastery">
              <img src="@/assets/知识点掌握情况.png" />
            </div>
            <div class="error-knowledge">
              <img src="@/assets/高频错误.png" />
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右边 -->
    <div class="dashboard-right-column">
      <!-- 学生使用概览 -->
      <div class="student-usage-card">
        <h2>学生使用概览</h2>
        <div class="student-usage-content">
          <!-- 切换按钮 -->
          <div class="time-range-toggle">
            <button
              @click="toggleStudentTimeRange"
              :class="{ active: studentTimeRange === 1 }"
            >
              当天
            </button>
            <button
              @click="toggleStudentTimeRange"
              :class="{ active: studentTimeRange === 2 }"
            >
              当周
            </button>
          </div>
          <div
            id="studentChart"
            style="height: 100%"
          ></div>
        </div>
      </div>

      <!-- 老师使用概览 -->
      <div class="teacher-usage-card">
        <h2>老师使用概览</h2>
        <div class="teacher-usage-content">
          <!-- 切换按钮 -->
          <div class="time-range-toggle">
            <button
              @click="toggleTeacherTimeRange"
              :class="{ active: teacherTimeRange === 1 }"
            >
              当天
            </button>
            <button
              @click="toggleTeacherTimeRange"
              :class="{ active: teacherTimeRange === 2 }"
            >
              当周
            </button>
          </div>
          <div
            id="teacherChart"
            style="height: 100%"
          ></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
  /* 基础布局样式 */
  .dashboard-overview-container {
    display: flex;
    height: 100%;
    width: 100%;
    padding: 20px;
    box-sizing: border-box;
    font-family: Arial, sans-serif;
    background-color: rgb(240, 240, 240);
    gap: 15px;
  }

  /* 左侧列样式 */
  .dashboard-left-column {
    flex: 2;
    display: flex;
    flex-direction: column;
    gap: 15px;
    min-width: 0;
  }

  /* 右侧列样式 */
  .dashboard-right-column {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 15px;
    min-width: 0;
  }

  /* 左上区域 */
  .dashboard-left-top {
    display: flex;
    gap: 15px;
    flex: 1;
  }

  /* 统计卡片区域 */
  .dashboard-stats-cards {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 15px;
  }

  /* 左下区域 */
  .dashboard-left-bottom {
    flex: 1.5;
    display: flex;
  }

  /* 卡片基础样式 */
  .stats-card,
  .optimization-card,
  .learning-outcome-card,
  .student-usage-card,
  .teacher-usage-card {
    background: white;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    padding: 20px;
    display: flex;
    flex-direction: column;
  }

  /* 统计卡片特定样式 */
  .stats-card {
    flex: 1;
    padding: 15px;
  }

  .stats-card h3 {
    margin: 0 0 10px;
    font-size: 16px;
    color: #333;
  }

  .stat-value {
    font-size: 28px;
    font-weight: bold;
    margin: 5px 0;
    color: #333;
  }

  .stat-value .unit {
    font-size: 14px;
    font-weight: normal;
    color: #666;
  }

  .stat-change {
    font-size: 14px;
    margin: 5px 0;
  }

  .stat-change.positive {
    color: #52c41a;
  }

  .stat-change.negative {
    color: #f5222d;
  }

  .stat-progress {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: #666;
    padding-top: 8px;
  }

  .stat-target {
    color: #666;
  }

  /* 课程优化区域 */
  .dashboard-optimization {
    flex: 2;
    display: flex;
    min-width: 0;
  }

  .optimization-card {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;
  }

  .optimization-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 15px;
    overflow: auto;
  }

  .optimization-section {
    flex: 1;
    padding: 15px;
    border-radius: 5px;
    min-height: 0;
  }

  .optimization-section.math-optimization {
    background-color: rgb(235, 249, 255);
    border: 1.5px solid rgb(85, 169, 253);
  }
  .optimization-section.chinese-optimization {
    background-color: rgb(255, 243, 232);
    border: 1.5px solid rgb(255, 141, 40);
  }
  .optimization-section.english-optimization {
    background-color: rgb(235, 255, 240);
    border: 1.5px solid rgb(52, 199, 89);
  }

  /* 学习效果区域 */
  .learning-outcome-card {
    flex: 1;
    width: 100%;
  }

  .images-row {
    display: flex;
    margin-top: 15px;
    margin-left: 50px;
  }

  .knowledge-mastery,
  .error-knowledge {
    flex: 1;
    border-radius: 8px;
    display: flex;
    justify-content: space-between;
  }

  .knowledge-mastery img,
  .error-knowledge img {
    width: 78%;
    height: auto;
    object-fit: contain;
  }

  /* 使用概览卡片 */
  .student-usage-card,
  .teacher-usage-card {
    flex: 1;
  }
  .student-usage-content,
  .teacher-usage-content {
    flex: 1;
    display: flex;
    flex-direction: column;
  }

  /* 文字样式 */
  h2 {
    margin-top: 0;
    color: #333;
    padding-bottom: 10px;
    font-size: 20px;
  }
  h3 {
    margin: 0 0 10px;
    color: #444;
    font-size: 16px;
  }
  p {
    margin: 5px 0;
    color: #666;
    font-size: 14px;
  }
  .stat-value {
    font-size: 24px;
    font-weight: bold;
    margin: 10px 0 0;
    color: rgb(113, 110, 117);
  }
  .date-tag {
    color: #666;
    font-style: italic;
    margin: 5px 0;
  }
  ul {
    padding-left: 20px;
  }
  /* 图表容器 */
  #studentChart,
  #teacherChart {
    flex: 1;
    min-height: 200px;
  }
  /* 时间范围切换按钮样式 */
  .time-range-toggle {
    display: flex;
    margin: 10px 0;
    gap: 5px;
  }

  .time-range-toggle button {
    flex: 1;
    padding: 5px 10px;
    border: 1px solid #ddd;
    background: #f5f5f5;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.3s;
  }

  .time-range-toggle button.active {
    background: rgb(235, 249, 255);
    color: rgb(2, 102, 203);
    border-color: rgb(85, 169, 253);
  }
</style>
