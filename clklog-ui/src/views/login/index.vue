<template>
  <div>
    <div v-if="device == 'desktop'" class="login-container">
      <div style="width: 60vw; box-sizing: border-box; height: 100vh">
        <img :src="loginBgSrc" style="height: 100vh; object-fit: contain" />
      </div>
      <div style="
          width: 40vw;
          background-color: #f7faff;
          height: 100vh;
          display: flex;
          align-items: center;
          box-sizing: border-box;
        ">
        <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form" autocomplete="on"
          label-position="left">
          <div class="title-container">
            <h3 class="title">
              <img class="logo_head" :src="logoSrc" />
            </h3>
          </div>
          <div style="
              font-size: 14px;
              font-weight: 400;
              line-height: 21px;
              color: #4d4d4d;
              margin-bottom: 8px;
              box-sizing: border-box;
            ">
            账号
          </div>
          <el-form-item prop="username" style="margin-bottom: 25px">
            <el-input ref="username" v-model="loginForm.username" placeholder="请输入账号" name="username" type="text"
              tabindex="1" autocomplete="on" />
          </el-form-item>
          <div style="
              font-size: 14px;
              font-weight: 400;
              line-height: 21px;
              color: #4d4d4d;
              margin-bottom: 8px;
            ">
            密码
          </div>
          <el-tooltip v-model="capsTooltip" content="Caps lock is On" placement="right" manual>
            <el-form-item prop="password" style="margin-bottom: 25px">
              <el-input :key="passwordType" ref="password" v-model="loginForm.password" :type="passwordType"
                placeholder="请输入密码" name="password" tabindex="2" autocomplete="on" @keyup.native="checkCapslock"
                @blur="capsTooltip = false" @keyup.enter.native="handleLogin" />
              <span style="cursor: pointer" :class="passwordType === 'password'
                  ? 'el-icon-lock'
                  : 'el-icon-unlock'
                " @click="showPwd">
                <svg-icon :icon-class="passwordType === 'password' ? 'eye' : 'eye-open'" />
              </span>
            </el-form-item>
          </el-tooltip>

          <div v-if="!is_clklog_demo_experience_account" style="display: flex; justify-content: space-between">
            <el-button :loading="loading" type="primary" style="width: 100%; height: 46px; margin-bottom: 30px"
              @click.native.prevent="handleLogin">登录</el-button>
          </div>
          <div v-else style="display: flex; justify-content: space-between">
            <el-button :loading="loading" type="primary"
              style="width: calc(50% - 10px); height: 46px; margin-bottom: 30px;font-size: 16px;"
              @click.native.prevent="handleLogin">登录</el-button>
            <el-button
              style="width: calc(50% - 10px); height: 46px; margin-bottom: 30px;background-color: #FD9843;color: #fff;font-size: 16px;"
              @click="checkLoginEvent">获取体验账号</el-button>
          </div>
        </el-form>
      </div>
    </div>
    <!-- 移动端 -->
    <div class="login-container" v-else style="width: 100vw; height: 100vh">
      <div style="
          background-color: #f7faff;
          box-sizing: border-box;
          width: 100%;
          height: 100%;
        ">
        <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form" style="
            height: 100vh;
            display: flex;
            flex-direction: column;
            justify-content: center;
            padding: 0;
          " autocomplete="on" label-position="left">
          <div class="title-container">
            <h3 class="title">
              <!-- <img class="logo_head" src="@/assets/images/logo.png" /> -->
              <!-- <img class="logo_head" :src="`${appPath}image/logo.png`" /> -->
              <img class="logo_head" :src="logoSrc" />
            </h3>
          </div>
          <div style="
              font-size: 14px;
              font-weight: 400;
              line-height: 21px;
              color: #4d4d4d;
              margin-bottom: 8px;
            ">
            账号
          </div>
          <el-form-item prop="username" style="margin-bottom: 25px">
            <el-input ref="username" v-model="loginForm.username" placeholder="请输入账号" name="username" type="text"
              tabindex="1" autocomplete="on" />
          </el-form-item>
          <div style="
              font-size: 14px;
              font-weight: 400;
              line-height: 21px;
              color: #4d4d4d;
              margin-bottom: 8px;
            ">
            密码
          </div>
          <el-tooltip v-model="capsTooltip" content="Caps lock is On" placement="right" manual>
            <el-form-item prop="password" style="margin-bottom: 25px">
              <el-input :key="passwordType" ref="password" v-model="loginForm.password" :type="passwordType"
                placeholder="请输入密码" name="password" tabindex="2" autocomplete="on" @keyup.native="checkCapslock"
                @blur="capsTooltip = false" @keyup.enter.native="handleLogin" />
              <span style="cursor: pointer" :class="passwordType === 'password'
                  ? 'el-icon-lock'
                  : 'el-icon-unlock'
                " @click="showPwd">
                <svg-icon :icon-class="passwordType === 'password' ? 'eye' : 'eye-open'" />
              </span>
            </el-form-item>
          </el-tooltip>

          <div v-if="!is_clklog_demo_experience_account" style="display: flex; justify-content: space-between">
            <el-button :loading="loading" type="primary" style="width: 100%; height: 46px; margin-bottom: 30px"
              @click.native.prevent="handleLogin">登录</el-button>
          </div>
          <div v-else style="display: flex; justify-content: space-between">
            <el-button :loading="loading" type="primary"
              style="width: calc(50% - 10px); height: 46px; margin-bottom: 30px;font-size: 16px;"
              @click.native.prevent="handleLogin">登录</el-button>
            <el-button
              style="width: calc(50% - 10px); height: 46px; margin-bottom: 30px;background-color: #FD9843;color: #fff;font-size: 16px;"
              @click="checkLoginEvent">获取体验账号</el-button>
          </div>
        </el-form>
      </div>
    </div>

    <el-dialog :visible.sync="dialogVisible" width="400px" center>
      <div style="
          display: flex;
          flex-direction: column;
          align-items: center;
          font-size: 15px;
          font-weight: 500;
        ">
        <div>微信扫描下方二维码</div>
        <div style="margin: 20px 0">关注公众号获取体验账号</div>
        <img src="@/assets/images/qrcode.png" style="width: 200px; height: 200px; object-fit: cover" />
        <el-button :loading="loading" type="primary" style="width: 100px; height: 35px; margin-top: 40px"
          @click.native.prevent="dialogVisible = false">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { login, logout, getInfo, getMenuList } from "@/api/user";
import { validUsername } from "@/utils/validate";
import SocialSign from "./components/SocialSignin";
import Cookies from "js-cookie";
import { getAppMyList } from "@/api/sysmanage/appmanage";
import ResizeMixin from "@/layout/mixin/ResizeHandler";
import { mapState } from "vuex";
export default {
  name: "Login",
  components: { SocialSign },
  data() {
    const validateUsername = (rule, value, callback) => {
      if (!value) {
        callback(new Error("请输入账号"));
      } else {
        callback();
      }
    };
    const validatePassword = (rule, value, callback) => {
      if (value.length < 6) {
        callback(new Error("密码不能少于6位"));
      } else {
        callback();
      }
    };
    return {
      appPath: window.globalConfig.appPath || "/",

      queryParams: {
        pageNum: 1,
        pageSize: 10,
      },
      loginForm: {
        username: "",
        password: "",
      },
      dialogVisible: false,
      loginRules: {
        username: [
          { required: true, trigger: "blur", validator: validateUsername },
        ],
        password: [
          { required: true, trigger: "blur", validator: validatePassword },
        ],
      },
      passwordType: "password",
      capsTooltip: false,
      loading: false,
      showDialog: false,
      redirect: undefined,
      otherQuery: {},
      validatePassword: this.$store.getters.password,
      is_clklog_demo_experience_account: false,
    };
  },
  mixins: [ResizeMixin],
  computed: {
    ...mapState({
      device: (state) => state.app.device,
    }),
    loginBgSrc() {
      return window.globalConfig.appPath
        ? `${this.appPath}image/loginBg.png`
        : require("@/assets/images/image/loginBg.png");
    },
    logoSrc() {
      return window.globalConfig.appPath
        ? `${this.appPath}image/logo.png`
        : require("@/assets/images/image/logo.png");
    },
  },
  watch: {
    $route: {
      handler: function (route) {
        const query = route.query;
        if (query) {
          this.redirect = query.redirect;
          this.otherQuery = this.getOtherQuery(query);
        }
      },
      immediate: true,
    },
  },
  created() {
    let userInfo = Cookies.get("userInfo")
      ? JSON.parse(Cookies.get("userInfo"))
      : "";
    if (userInfo) {
      this.loginForm.username = userInfo.username;
    }
    if (window.globalConfig.is_clklog_demo_experience_account) {
      this.is_clklog_demo_experience_account =
        window.globalConfig.is_clklog_demo_experience_account;
    }
  },
  mounted() {
    if (this.loginForm.username === "") {
      this.$refs.username.focus();
    } else if (this.loginForm.password === "") {
      this.$refs.password.focus();
    }
  },
  destroyed() { },
  methods: {
    checkLoginEvent() {
      this.dialogVisible = true;
    },
    checkCapslock(e) {
      const { key } = e;
      this.capsTooltip = key && key.length === 1 && key >= "A" && key <= "Z";
    },
    showPwd() {
      if (this.passwordType === "password") {
        this.passwordType = "";
      } else {
        this.passwordType = "password";
      }
      this.$nextTick(() => {
        this.$refs.password.focus();
      });
    },
    handleLogin() {
      this.$refs.loginForm.validate((valid) => {
        if (valid) {
          this.loading = true;
          //调用登录接口
          login({
            username: this.loginForm.username.trim(),
            password: this.loginForm.password,
          })
            .then((response) => {
              if (response.code === 200) {
                let userInfo = {
                  username: this.loginForm.username,
                };
                Cookies.set("userInfo", JSON.stringify(userInfo));
                this.$store.dispatch("user/login", response);
                //调用获取项目列表接口
                getAppMyList().then((response1) => {
                  if (response1.code && response1.code === 200) {
                    let projectArray;
                    let adminNameList = ["admin", "clklog"];
                    if (
                      adminNameList.includes(this.loginForm.username.trim())
                    ) {
                      projectArray = response1.data;
                    } else {
                      const projectNameList = response.data.projectNameList;
                      projectArray = response1.data.filter((item) => {
                        return projectNameList.includes(item.projectName);
                      }) || [];
                    }
                    // 将项目列表存储到 Vuex store
                    this.$store.dispatch(
                      "tracking/setProjectArray",
                      projectArray
                    );
                    // 将项目列表存储到 localStorage
                    localStorage.setItem(
                      "projectList",
                      JSON.stringify(projectArray)
                    );
                    //调用获取菜单列表接口
                    window.menuListLoaded = true; // 设置标志位避免重复调用
                    //调用获取菜单列表接口
                    getMenuList({
                      projectName: projectArray[0] && projectArray[0].projectName || '',
                    }).then((response2) => {
                      if (response2.code === 200) {
                        this.$store.dispatch(
                          "user/setMenuList",
                          response2.data
                        );

                        // 等待generateAsyncRoutes完成
                        this.$store
                          .dispatch(
                            "permission/generateAsyncRoutes",
                            response2.data
                          )
                          .then((accessRoutes) => {
                            this.loading = false;
                            if (this.device == "desktop") {
                              this.$router.push({
                                path: this.redirect || "/",
                                query: this.otherQuery,
                              });
                            } else {
                              this.$router.push(`/record/summary`);
                            }
                          })
                          .catch((error) => {
                            // 处理错误情况
                            this.loading = false;
                            this.$message({
                              message: "生成路由时出错: " + error.message,
                              type: "error",
                              duration: 5 * 1000,
                            });
                          });
                      } else {
                        this.loading = false;
                        this.$message({
                          message: response2.msg,
                          type: "error",
                          duration: 5 * 1000,
                        });
                      }
                    });
                  } else {
                    this.loading = false;
                    this.$message({
                      message: response1.msg,
                      type: "error",
                      duration: 5 * 1000,
                    });
                  }
                });
              } else {
                this.loading = false;
                this.$message({
                  message: response.msg,
                  type: "error",
                  duration: 5 * 1000,
                });
              }
            })
            .catch((error) => {
              this.loading = false;
            });
        } else {
          this.loading = false;
          console.log("error submit!!");
          return false;
        }
      });
    },
    channelTypeList() { },
    getOtherQuery(query) {
      return Object.keys(query).reduce((acc, cur) => {
        if (cur !== "redirect") {
          acc[cur] = query[cur];
        }
        return acc;
      }, {});
    },
  },
};
</script>

<style lang="scss">
$bg: #fff;
$light_gray: #7b7a7b;
$cursor: #7b7a7b;
@supports (-webkit-mask: none) and (not (cater-color: $cursor)) {
  .login-container .el-input input {
    color: #7b7a7b;
  }
}

.login-container {
  display: flex;

  .el-input {
    display: inline-block;
    height: 46px;
    width: 85%;

    input {
      background: transparent;
      border: 0px;
      -webkit-appearance: none;
      border-radius: 0px;
      padding: 12px 5px 12px 14px;
      color: $light_gray;
      height: 46px;
      caret-color: $cursor;
    }
  }

  .el-form-item {
    border: 1px solid #ddeafb;
    background: #fff !important;
    border-radius: 6px;
    color: #454545;
  }
}
</style>

<style lang="scss" scoped>
$bg: #fff;
$dark_gray: #889aa4;
$light_gray: #eee;

.el-dialog__body {
  padding: 0 30px 30px;
}

.el-dialog__headerbtn {
  top: 14px !important;
}

.login-container {
  min-height: 100%;
  width: 100%;
  background-color: $bg;
  overflow: hidden;
  display: flex;

  .login-form {
    position: relative;
    width: 80%;
    margin: 0 auto;
    overflow: hidden;
  }

  .tips {
    font-size: 14px;
    color: #7b7a7b;
    margin-bottom: 10px;

    span {
      &:first-of-type {
        margin-right: 16px;
      }
    }
  }

  .svg-container {
    padding: 6px 5px 6px 0px;
    color: $dark_gray;
    vertical-align: middle;
    display: inline-block;
  }

  .title-container {
    position: relative;

    .title {
      font-size: 26px;
      color: $light_gray;
      margin: 0px auto 40px auto;
      text-align: center;
      font-weight: bold;

      .logo_head {
        height: 66px;
        object-fit: cover;
      }
    }
  }

  .el-icon-view {
    font-size: 16px;
    cursor: pointer;
  }

  .show-pwd {
    position: absolute;
    right: 10px;
    top: 7px;
    font-size: 16px;
    color: $dark_gray;
    cursor: pointer;
    user-select: none;
  }

  .thirdparty-button {
    position: absolute;
    right: 0;
    bottom: 6px;
  }

  @media only screen and (max-width: 470px) {
    .thirdparty-button {
      display: none;
    }
  }
}
</style>
