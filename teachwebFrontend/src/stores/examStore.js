import { defineStore } from "pinia";
import { ref } from "vue";

export const useExamStore = defineStore(
  "exam",
  () => {
    const answers = ref({});

    const saveAnswer = (questionId, answer) => {
      answers.value[questionId] = answer;
    };

    const clearAnswers = () => {
      answers.value = {};
    };

    return { answers, saveAnswer, clearAnswers };
  },
  {
    persist: {
      key: "exam-answers", // 指定存储键名
      storage: localStorage, // 明确使用localStorage
    },
  }
);
