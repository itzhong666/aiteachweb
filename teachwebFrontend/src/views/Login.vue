<script setup>
  import {
    User,
    Cellphone,
    Lock,
    Position,
    Hide,
  } from "@element-plus/icons-vue";
  import { ElMessage } from "element-plus";
  import { ref } from "vue";
  //控制注册与登录表单的显示， 默认显示注册
  const formState = ref("login");
  const form = ref("");
  const value = ref("");

  const options = [
    {
      value: "teacher",
      label: "我是老师",
      id: 1,
    },
    {
      value: "student",
      label: "我是学生",
      id: 2,
    },
  ];
  // 处理选择变化时
  const handleRoleChange = (value) => {
    // 根据选择的值找到对应的选项
    const selectedOption = options.find((option) => option.value === value);
    // 如果找到了对应的选项，则更新角色ID
    if (selectedOption) {
      registerData.value.roleId = selectedOption.id;
    }
  };

  //用于注册的数据模型
  const registerData = ref({
    roleId: null,
    phone: "",
    passwordHash: "",
    rePasswordHash: "",
    key: "",
  });

  //校验密码
  const checkRepassword = (rule, value, callback) => {
    if (value === "") {
      callback(new Error("请输入密码"));
    } else if (value !== registerData.value.passwordHash) {
      callback(new Error("两次输入密码不一致"));
    } else {
      callback();
    }
  };

  //表单校验规则
  const rules = {
    phone: [
      {
        required: true,
        message: "请输入手机号码",
        trigger: "blur",
      },
      {
        min: 11,
        max: 11,
        message: "请输入正确的手机号",
        trigger: ["blur", "change"],
      },
    ],
    passwordHash: [
      { required: true, message: "请输入密码", trigger: ["blur", "change"] },
      {
        min: 6,
        max: 16,
        message: "请输入长度为6~16位密码",
        trigger: ["blur", "change"],
      },
    ],
    rePasswordHash: [
      {
        validator: checkRepassword,
        trigger: ["blur", "change"],
      },
    ],
    code: [
      {
        required: true,
        message: "请输入验证码",
        trigger: ["blur", "change"],
      },
    ],
    roleId: [
      {
        required: true,
        message: "请选择身份",
        trigger: ["blur", "change"],
      },
    ],
    captchaKey: [
      {
        required: true,
        message: "请输入验证码",
        trigger: ["blur", "change"],
      },
    ],
  };

  const loginRules = {
    phone: [
      {
        required: true,
        message: "请输入手机号码",
        trigger: "blur",
      },
      {
        min: 11,
        max: 11,
        message: "请输入正确的手机号",
        trigger: ["blur", "change"],
      },
    ],
    password: [
      { required: true, message: "请输入密码", trigger: ["blur", "change"] },
    ],
    captchaKey: [{ required: true, message: "请输入验证码", trigger: "blur" }],
  };

  //调用后台接口完成注册
  import {
    userRegisterService,
    userLoginService,
    userInfoService,
    userCaptchaService,
  } from "@/api/user.js";
  const register = async () => {
    let result = await userRegisterService(registerData.value);
    ElMessage.success(result.message ? result.message : "注册成功");
  };
  //登录的数据模型复用注册的
  const loginData = ref({
    phone: "",
    password: "",
    captchaKey: "",
    captchaId: "",
  });
  //登录函数
  import { useTokenStore } from "@/stores/token";
  import { useRouter } from "vue-router";
  import { useUserInfoStore } from "@/stores/userInfo";
  const captchaImageUrl = ref("");
  const router = useRouter();
  const tokenStore = useTokenStore();
  // 添加获取验证码的方法
  const getCaptcha = async () => {
    try {
      const result = await userCaptchaService();
      // 确保直接使用完整的Base64字符串
      captchaImageUrl.value = result.data.data.image;
      loginData.value.captchaId = result.data.data.key;
    } catch (error) {
      console.error("获取验证码失败:", error);
      // ElMessage.error("获取验证码失败");
    }
  };
  import { onMounted } from "vue";
  onMounted(() => {
    getCaptcha();
  });
  const login = async () => {
    try {
      if (!loginData.value.captchaKey) {
        ElMessage.error("请输入验证码");
        return;
      }

      let result = await userLoginService(loginData.value);
      console.log("登录结果:", result);
      if (result.data.code === 200) {
        ElMessage.success(result.message ? result.message : "登录成功");
        //把token数据存储到pinia中
        tokenStore.setToken(result.data.data);
        console.log(result.data);
        //查询用户信息
        const userInfoResult = await userInfoService();
        console.log("用户信息:", userInfoResult);
        //储存用户信息
        const userInfoStore = useUserInfoStore();
        userInfoStore.setInfo(userInfoResult.data.data);
        //跳转不同首页
        const role = userInfoResult.data.data.roleId;
        console.log(role);
        if (role === 1) {
          console.log("即将跳转至 /teacher");
          router.push("/teacher");
        } else if (role === 2) {
          console.log("即将跳转至 /student");
          router.push("/student");
        }
      } else {
        getCaptcha();
      }
    } catch (error) {
      console.error("登录失败:", error);
      // ElMessage.error("登录失败，请检查用户名和密码");
    }
  };

  //清空表单的函数
  const clearRegisterData = () => {
    registerData.value = {
      phone: "",
      passwordHash: "",
      rePasswordHash: "",
      code: "",
      captchaKey: "",
    };
  };
  const clearLoginData = () => {
    loginData.value = {
      phone: "",
      password: "",
      captchaKey: "",
    };
  };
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
      <!-- 注册表单 -->
      <el-form
        ref="form"
        size="large"
        autocomplete="off"
        v-if="formState === 'register'"
        :model="registerData"
        :rules="rules"
      >
        <el-form-item>
          <h1>
            注册用户<span
              style="
                font-size: small;
                font-weight: normal;
                color: rgb(176, 175, 183);
                margin-left: 16px;
              "
              >成为新用户</span
            >
          </h1>
        </el-form-item>

        <el-form-item prop="roleId">
          <el-select
            v-model="value"
            placeholder="请选择身份"
            style="width: 100%; margin-top: -30px"
            @change="handleRoleChange"
          >
            <template #prefix>
              <el-icon class="el-input__icon"><User /></el-icon>
            </template>
            <el-option
              v-for="item in options"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item prop="phone">
          <el-input
            :prefix-icon="Cellphone"
            type="tel"
            oninput="value=value.replace(/[^\d]/g,'')"
            placeholder="电话号码"
            v-model="registerData.phone"
          ></el-input
        ></el-form-item>
        <el-form-item prop="passwordHash">
          <el-input
            :prefix-icon="Lock"
            :suffix-icon="Hide"
            type="password"
            placeholder="密码"
            v-model="registerData.passwordHash"
          ></el-input>
        </el-form-item>

        <el-form-item
          prop="rePasswordHash"
          style="width: 100%"
        >
          <el-input
            :prefix-icon="Lock"
            :suffix-icon="Hide"
            type="password"
            placeholder="再次输入密码"
            v-model="registerData.rePasswordHash"
          ></el-input>
        </el-form-item>
        <el-form-item prop="code">
          <el-input
            placeholder="验证码"
            :prefix-icon="Position"
            style="flex: 1"
            v-model="registerData.code"
          />
          <el-button style="width: 40%; margin-left: 20px">
            获取验证码
          </el-button>
        </el-form-item>

        <!-- 注册按钮 -->
        <el-form-item>
          <el-button
            class="button"
            type="primary"
            auto-insert-space
            style="background-color: rgb(2, 102, 203)"
            @click="register"
          >
            注册
          </el-button>
        </el-form-item>
        <div style="text-align: center; margin-top: 20px; display: flex">
          已有账号？
          <el-link
            class="=liji"
            @click="
              formState = 'login';
              clearRegisterData();
              clearLoginData();
            "
            style="color: rgb(2, 102, 203)"
            >立即登录</el-link
          >
        </div>
      </el-form>
      <!-- 登录表单 -->
      <el-form
        v-else-if="formState === 'login'"
        size="large"
        autocomplete="off"
        :model="loginData"
        :rules="loginRules"
      >
        <el-form-item>
          <h1>
            用户登录
            <span
              type="info"
              :underline="false"
              @click="clearRegisterData()"
              style="
                font-size: small;
                font-weight: normal;
                margin-left: 16px;
                cursor: pointer;
              "
            >
              没有账号？<span
                @click="formState = 'register'"
                style="
                  color: rgb(2, 102, 203);
                  text-decoration: underline;
                  text-underline-offset: 2px;
                "
                >立即注册</span
              >
            </span>
          </h1>
        </el-form-item>
        <el-form-item
          prop="phone"
          style="margin-top: -20px"
        >
          <el-input
            :prefix-icon="Cellphone"
            placeholder="手机号码"
            v-model="loginData.phone"
            maxlength="11"
          ></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            name="password"
            :prefix-icon="Lock"
            :suffix-icon="Hide"
            type="password"
            placeholder="密码"
            v-model="loginData.password"
          ></el-input>
        </el-form-item>
        <el-form-item prop="captchaKey">
          <div style="display: flex; align-items: center; gap: 10px; gap: 10px">
            <el-input
              style="flex: 1"
              name="yanzhengma"
              :prefix-icon="Position"
              placeholder="验证码"
              v-model="loginData.captchaKey"
              maxlength="4"
            ></el-input>
            <img
              :src="captchaImageUrl"
              style="
                width: 120px;
                height: 40px;
                object-fit: contain;
                cursor: pointer;
              "
              @click="getCaptcha"
              title="点击刷新验证码"
              alt="验证码图片"
            />
          </div>
        </el-form-item>

        <el-form-item class="flex">
          <div
            class="flex remember-forgot"
            style="width: 100%; margin-bottom: 40px; margin-top: -20px"
          >
            <el-checkbox>记住账号</el-checkbox>
            <el-link
              type="primary"
              :underline="false"
              @click="
                formState = 'forgot';
                clearRegisterData();
              "
              style="margin-left: auto; color: rgb(2, 102, 203)"
              >忘记密码？</el-link
            >
          </div>
        </el-form-item>
        <!-- 登录按钮 -->
        <el-form-item>
          <el-button
            class="button"
            type="primary"
            auto-insert-space
            style="background-color: rgb(2, 102, 203); margin-top: -30px"
            @click="login"
            >登录</el-button
          >
        </el-form-item>
      </el-form>
      <!-- 忘记密码 -->
      <el-form
        v-else-if="formState === 'forgot'"
        size="large"
      >
        <el-form-item>
          <h1 style="margin-bottom: 12px">
            忘记密码<span
              style="
                font-size: small;
                font-weight: normal;
                color: rgb(176, 175, 183);
                margin-left: 16px;
              "
              >成为新用户</span
            >
          </h1>
        </el-form-item>

        <!-- 电话输入 -->
        <el-form-item>
          <el-input
            :prefix-icon="Cellphone"
            placeholder="电话号码"
          ></el-input>
        </el-form-item>

        <!-- 验证码 -->
        <el-form-item>
          <div class="captcha-container">
            <el-input
              v-model="captcha"
              placeholder="验证码"
              :prefix-icon="Position"
              style="flex: 1"
            />
            <el-button style="width: 140px"> 获取验证码 </el-button>
          </div>
        </el-form-item>

        <!-- 登录按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            style="
              width: 100%;
              background-color: rgb(2, 102, 203);
              margin-top: 18px;
            "
            @click="login"
          >
            登录
          </el-button>
        </el-form-item>

        <!-- 返回链接 -->
        <el-form-item>
          <div style="text-align: center; margin-top: -10px">
            <span
              @click="
                formState = 'login';
                clearRegisterData();
              "
              :uderline="false"
              style="
                color: rgb(2, 102, 203);
                text-underline-offset: 2 px;
                cursor: pointer;
              "
            >
              ← 返回登录
            </span>
          </div>
        </el-form-item>
      </el-form>
    </el-col>
  </el-row>
</template>

<style lang="scss" scoped>
  .login-page {
    height: 100vh;
    width: 100%;
    margin: 0px;
    background: url("@/assets/背景.jpg") no-repeat center;
    background-size: cover;
    // height: 100%;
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

      // .el-input {
      //   margin-bottom: 28px;
      // }

      .el-form-item {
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
      .flex.remember-forgot {
        width: 100%;
        display: flex;
        align-items: center;
      }
      .captcha-container {
        display: flex;
        align-items: center;
        gap: 10px;
        width: 100%;
      }
    }
  }
</style>
