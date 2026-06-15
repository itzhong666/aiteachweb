import { defineStore } from "pinia";
import { ref } from "vue";

export const useUserInfoStore = defineStore(
  "userInfo",
  () => {
    // 定义状态
    const info = ref({});

    const setInfo = (newInfo) => {
      info.value = newInfo;
    };

    const updateUserInfo = (partialInfo) => {
      info.value = { ...info.value, ...partialInfo };
    };

    const removeInfo = () => {
      info.value = {};
    };

    return { info, setInfo, updateUserInfo, removeInfo };
  },
  { persist: true }
);
