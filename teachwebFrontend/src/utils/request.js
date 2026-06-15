//定制请求的实例

//导入axios  npm install axios
import axios from "axios";
import { ElMessage } from "element-plus";
import { useTokenStore } from "@/stores/token.js";
//定义一个变量,记录公共的前缀  ,  baseURL
// const baseURL = 'http://localhost:8080';
const baseURL = "/api";
const instance = axios.create({ baseURL });

//添加请求拦截器
instance.interceptors.request.use(
  (config) => {
    //添加token
    const tokenStore = useTokenStore();
    // console.log(tokenStore.token);

    //判断有没有
    if (tokenStore.token) {
      //添加请求头
      config.headers["Access-Token"] = tokenStore.token;
    }
    return config;
  },
  (err) => {
    //请求失败的回调
    return Promise.reject(err);
  }
);

//添加响应拦截器

// 添加响应拦截器
instance.interceptors.response.use(
  (response) => {
    // 对响应数据做点什么
    const res = response;

    if (res.data.code !== 200) {
      // 非200状态码，显示错误消息
      ElMessage({
        message: res.data.message || "请求出错",
        type: "error",
        duration: 5 * 1000,
      });

      // 返回一个rejected的Promise，这样可以在具体请求中catch到错误
      return Promise.reject(new Error(res.data.message || "Error"));
    }

    // 如果是200状态码，直接返回数据部分
    return res;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// import router from "@/router";

// instance.interceptors.response.use(
//   (result) => {
//     if (result.data.code === 200) {
//       // alert(result.data.message);
//       return result.data;
//     }
//   },
//   (err) => {
//     if (err.response.status === 401) {
//       ElMessage.error("请重新登录");
//       //移除token
//       useTokenStore().removeToken();
//       //跳转到登录页面
//       router.push("/login");
//     } else {
//       ElMessage.error("服务异常");
//     }
//     return Promise.reject(err); //异步的状态转化成失败的状态
//   }
// );

// instance.interceptors.response.use(
//   (result) => {
//     //判断状态
//     if (result.data.code === 200) {
//       return result.data;
//     }
//     //操作失败
//     //alert(result.data.msg?result.data.msg : '服务异常')
//     ElMessage.error(result.data.message ? result.data.message : "服务异常");
//     //异步的状态转化成失败的状态
//     return Promise.reject(result.data);
//   },
//   (err) => {
//     // 判断状态，若为401，则用户未登录，跳转至登录界面
//     if (err.response.status === 401) {
//       ElMessage.error("请先登录");
//       //跳转至登录界面
//       router.push("/login");
//     }
//     if (err.response.status === 403) {
//       ElMessage.error("您的权限不足");
//       router.push("/mess");
//     } else {
//       ElMessage.error("服务异常");
//     }

//     return Promise.reject(err); //异步的状态转化成失败的状态
//   }
// );

export default instance;
