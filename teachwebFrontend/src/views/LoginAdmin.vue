<script setup>
  import { User, Lock, Position, Hide } from "@element-plus/icons-vue";
  import { ref } from "vue";
  import { ElMessage } from "element-plus";

  const formData = ref({
    phone: "",
    password: "",
    captchaKey: "",
    captchaId: "",
  });

  const loginRules = {
    phone: [
      {
        required: true,
        trigger: "blur",
      },
      {
        min: 11,
        max: 11,
        trigger: ["blur", "change"],
      },
    ],
    password: [{ required: true, trigger: ["blur", "change"] }],
    captchaKey: [{ required: true, message: "请输入验证码", trigger: "blur" }],
  };

  //登录函数
  import { useTokenStore } from "@/stores/token";
  import { useRouter } from "vue-router";
  import { useUserInfoStore } from "@/stores/userInfo";
  import {
    userLoginService,
    userInfoService,
    userCaptchaService,
  } from "@/api/user";

  const router = useRouter();
  const tokenStore = useTokenStore();
  const login = async () => {
    try {
      let result = await userLoginService(formData.value);
      if (result.data.code === 200) {
        console.log("登录结果:", result);
        ElMessage.success(result.message ? result.message : "登录成功");
        //把token数据存储到pinia中
        tokenStore.setToken(result.data.data);
        router.push("/admin/ziyuanA");
      } else {
        getCaptcha();
      }
    } catch (error) {
      console.error("登录失败:", error);
      // ElMessage.error("登录失败，请检查用户名和密码");
    }
  };
  const captchaImageUrl = ref("");
  // 添加获取验证码的方法
  const getCaptcha = async () => {
    try {
      const result = await userCaptchaService();
      // 确保直接使用完整的Base64字符串
      captchaImageUrl.value = result.data.data.image;
      formData.value.captchaId = result.data.data.key;
      formData.value.captchaKey = "";
    } catch (error) {
      console.error("获取验证码失败:", error);
      // ElMessage.error("获取验证码失败");
    }
  };
  import { onMounted } from "vue";
  onMounted(() => {
    getCaptcha();
  });
</script>

<template>
  <el-row class="login-page">
    <el-col
      :span="12"
      class="bg"
    ></el-col>
    <el-col
      :span="6"
      :offset="3"
      class="form"
    >
      <!-- 移动登录表单到这里开始 -->
      <el-form
        size="large"
        autocomplete="off"
        :rules="loginRules"
        :model="formData"
      >
        <el-form-item>
          <h1>管理员登录</h1>
        </el-form-item>
        <el-form-item prop="phone">
          <el-input
            v-model="formData.phone"
            :prefix-icon="User"
            placeholder="账号"
          ></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="formData.password"
            name="password"
            :prefix-icon="Lock"
            :suffix-icon="Hide"
            type="password"
            placeholder="密码"
          ></el-input>
        </el-form-item>
        <div>
          <el-form-item prop="captchaKey">
            <div
              style="display: flex; align-items: center; gap: 10px; width: 100%"
            >
              <el-input
                v-model="formData.captchaKey"
                style="flex: 1"
                name="yanzhengma"
                :prefix-icon="Position"
                placeholder="验证码"
              ></el-input>
              <img
                :src="captchaImageUrl"
                style="
                  width: 120px;
                  height: 40px;
                  object-fit: contain;
                  margin-bottom: 30px;
                "
                @click="getCaptcha"
                title="点击刷新验证码"
                alt="验证码图片"
              />
            </div>
          </el-form-item>
        </div>

        <el-form-item class="flex">
          <div
            class="flex remember-forgot"
            style="margin-bottom: 40px; margin-top: -30px"
          >
            <el-checkbox>记住账号</el-checkbox>
          </div>
        </el-form-item>
        <!-- 登录按钮 -->
        <el-form-item>
          <el-button
            class="button"
            type="primary"
            auto-insert-space
            style="background-color: rgb(2, 102, 203)"
            @click="login"
            >登录</el-button
          >
        </el-form-item>
      </el-form>
      <!-- 移动登录表单到这里结束 -->
    </el-col>
  </el-row>
</template>

<style scoped>
  * {
    margin: 0px;
    padding: 0px;
  }
  .login-page {
    height: 100vh;
    width: 100%;
    margin: 0px;
    background: url("@/assets/背景.jpg") no-repeat center;
    background-size: cover;
    position: relative;

    .bg {
      width: 842px;
      height: 100%;
    }

    .form {
      position: absolute;
      right: 100px;
      padding: 40px;
      border-radius: 8px;
      height: 100%;
      width: 460px;
      display: flex;
      flex-direction: column;
      justify-content: center;

      h1 {
        text-align: center;
        margin-bottom: 40px;
      }

      .el-input {
        margin-bottom: 28px;
      }

      .button {
        width: 100%;
      }

      .flex {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
    }
  }
  :deep(.el-form-item__content) {
    display: flex;
    align-items: center;
    width: 100%;
  }
</style>
