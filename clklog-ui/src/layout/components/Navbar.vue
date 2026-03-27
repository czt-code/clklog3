<template>
  <div>
    <div class="navbar">
      <div class="burying_point" v-if="device == 'desktop'">
        <div style="display: flex; align-items: center">
          <div class="logoFlag">
            <img class="imgLogo" :src="logoSrc" />
            <div style="
                margin-left: 20px;
                font-size: 12px;
                color: rgba(76, 81, 86, 0.657);
                margin-top: 6px;
              ">
              商业版
            </div>
          </div>
          <el-select v-show="projectIsNotShow" v-model="prejectCode" placeholder="请选择" class="custom_select"
            @change="handleChangeProject">
            <el-option v-for="item in options" :key="item.projectName" :label="item.projectDisplayName"
              :value="item.projectName" />
          </el-select>
        </div>

        <div class="right-menu">
          <!-- pc端下载事件 -->
          <div v-if="downPageFlag" class="btnEvent" style="margin-right: 20px; background: #2c7be5; color: #fff"
            @click="onSaveCanvas">
            <i class="el-icon-download" style="font-size: 14px"></i>下载
          </div>

          <div class="dataTime">{{ dateTime }}&nbsp;&nbsp;{{ dateWeek }}</div>
          <el-dropdown class="avatar-container right-menu-item hover-effect">
            <div class="avatar-wrapper">
              <img src="@/assets/images/avator.png" class="user-avatar" @click="clickImg" />
              <i class="el-icon-caret-bottom" />
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item>
                <span style="display: block"> {{ userName }}</span>
              </el-dropdown-item>
              <el-dropdown-item v-if="!is_clklog_demo_environment" @click.native="modifyPsw()">
                <span style="display: block">修改密码</span>
              </el-dropdown-item>
              <el-dropdown-item @click.native="logout">
                <span style="display: block">退出</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
      <!-- 移动端 -->
      <div v-else class="burying_point" style="
          display: flex;
          justify-content: flex-start;
          align-items: center;
          line-height: 50px;
        ">
        <img src="@/assets/images/image/icon.png" alt="" style="width: 36px" />

        <el-select v-model="prejectCode" placeholder="请选择" class="custom_select" @change="handleChangeProject">
          <el-option v-for="item in options" :key="item.projectName" :label="item.projectDisplayName"
            :value="item.projectName" />
        </el-select>

        <div style="margin-left: 15px" v-if="downPageFlag">
          <div class="btnEvent" @click="onSaveCanvas" style="background: #2c7be5; color: #fff">
            <i class="el-icon-download" style="font-size: 14px"></i>下载
          </div>
        </div>

        <div class="right-menu" style="position: absolute; right: 0">
          <img src="@/assets/images/avator.png" class="user-avatar" @click="clickImg" />
          <el-dropdown class="avatar-container right-menu-item hover-effect" trigger="click">
            <div class="avatar-wrapper">
              <i class="el-icon-caret-bottom" />
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item @click.native="logout">
                <span style="display: block">退出</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters, mapState } from "vuex";
import ErrorLog from "@/components/ErrorLog";
import Screenfull from "@/components/Screenfull";
import SizeSelect from "@/components/SizeSelect";
import Search from "@/components/HeaderSearch";
import Hamburger from "@/components/Hamburger";
import { getMenuList } from "@/api/user";
import Cookies from "js-cookie";
import { getChannelListApi } from "@/api/trackingapi/channel";
import { getLocalStorage, setLocalStorage } from "@/utils/localStorage";
import { copyObj } from "@/utils/copy";
import store from "@/store";

export default {
  components: {
    ErrorLog,
    Screenfull,
    SizeSelect,
    Search,
    Hamburger,
  },
  data() {
    return {
      is_clklog_demo_environment: window.globalConfig.is_clklog_demo_environment || false,
      appPath: window.globalConfig.appPath || "/",
      projectIsNotShow: true,
      options: (getLocalStorage("projectList") && getLocalStorage("projectList").length > 0)
        ? getLocalStorage("projectList")
        : this.$store.getters.projectArray,
      prejectCode: this.$store.getters.projectName || "",
      dateTime: "",
      dateWeek: "",
      defaultProject: [
        {
          projectName: "clklogapp",
          projectDisplayName: "clklog",
        },
      ],
      userName: "",
      downPageFlag: false,
    };
  },
  created() {

    const projectList = getLocalStorage('projectList');
    if (!projectList || !Array.isArray(projectList)) {
      console.log("执行了NavBar退出");
      return store.dispatch("user/logout").then(() => {
        this.$router.push({
          path: "/login",
        });
      });
    }
    this.isOrNotRoute(this.$route);
    this.userName = JSON.parse(Cookies.get("userInfo")).username;
    const savedProjectCode = getLocalStorage('prejectCode');
    if (this.options.length > 0) {
      this.prejectCode = savedProjectCode || this.options[0].projectName;
    } else {
      this.options = this.defaultProject;
      this.prejectCode = savedProjectCode || this.options[0].projectName;
    }
    this.$store.dispatch("tracking/setProject", this.prejectCode);

    // 事件分析及漏斗分析刷新保存进度条及 projectCode 操作逻辑处理
    if (this.$route.query.query) {
      let query = JSON.parse(this.$route.query.query);
      this.prejectCode = copyObj(query.projectName);
      this.handleChangeProject(query.projectName);
    } else if (this.$route.query.projectName) {
      this.prejectCode = this.$route.query.projectName;
      this.handleChangeProject(this.$route.query.projectName);
    } else if (localStorage.getItem('prejectCode')) {
      this.prejectCode = localStorage.getItem('prejectCode');
      this.channelTypeList(this.prejectCode);
      // 使用标志位避免重复调用，同时支持页面刷新
      if (!window.menuListLoaded) {
        window.menuListLoaded = true;
        getMenuList({ projectName: this.prejectCode }).then((res) => {
          if (res.code == 200) {
            this.$store.dispatch("permission/generateAsyncRoutes", res.data);
          }
        });
      }
    } else {
      // 没有项目，则获取默认项目
      this.channelTypeList(this.prejectCode);
    }
    // 修改菜单实时更新菜单显示
    this.$bus.$off(["$updateMenu"]);
    this.$bus.$on("$updateMenu", (res) => {
      let params = {
        projectName: this.$store.getters.projectName,
      };
      getMenuList(params).then((res) => {
        if (res.code == 200) {
          this.$store.dispatch("permission/generateAsyncRoutes", res.data);
        }
      });
    });
    this.initDate();
    const _this = this;
    document.addEventListener("visibilitychange", function () {
      if (!document.hidden) {
        _this.initDate();
      }
    });
    this.showDownLoad(this.$route);
    // ***** 自定义分析 / 漏斗分析  根据标签中的 projectName 进行项目切换 *****
    this.$bus.$on("$CHECKPROJECT", (val) => {
      this.prejectCode = val;
      this.$store.dispatch("tracking/setProject", val);
    });
    this.$bus.$on("$loginOut", (val) => {
      this.logout();
    });


  },

  computed: {
    ...mapGetters(["sidebar", "avatar", "device"]),
    ...mapState({
      sidebar: (state) => state.app.sidebar,
      device: (state) => state.app.device,
      showSettings: (state) => state.settings.showSettings,
      needTagsView: (state) => state.settings.tagsView,
      fixedHeader: (state) => state.settings.fixedHeader,
    }),
    routes() {
      return this.$route;
    },
    logoSrc() {
      return window.globalConfig.appPath
        ? `${this.appPath}image/logo.png`
        : require("@/assets/images/image/logo.png");
    },
  },
  watch: {
    "$store.getters.projectArray": {
      handler: function (newVal, oldVal) {
        if (newVal && newVal.length > 0) {
          this.options = newVal;
          if (!this.prejectCode || !newVal.some(item => item.projectName === this.prejectCode)) {
            this.prejectCode = this.$store.getters.projectName || this.options[0].projectName;
            this.handleChangeProject(this.prejectCode);
          }
        } else {
          this.options = this.defaultProject;
          this.prejectCode = this.options[0].projectName;
          this.handleChangeProject(this.prejectCode);
        }
      },
      deep: true,
    },
    "$store.getters.projectName": {
      handler: function (newVal) {
        console.log("newVal-触发了刷新操作", newVal);
        if (newVal && newVal !== this.prejectCode) {
          this.prejectCode = newVal;
        }
      }
    },
    routes(val) {
      this.isOrNotRoute(val);
      this.showDownLoad(val);
    },
    deep: true,
  },
  methods: {
    showDownLoad(val) {
      this.downPageFlag = val.name === "summary";
    },
    isOrNotRoute(val) {
      const pathsToShowProject = [
        "/sysManage/sysLog",
        "/sysManage/globalSetting",
        "/sysManage/appManage",
        "/authManage/app",
        "/authManage/user",
        "/authManage/role",
        "/authManage/menu",
        "/ups/userportrait/analyze",
      ];
      this.projectIsNotShow = !pathsToShowProject.includes(val.path);
    },
    onSaveCanvas() {
      this.$bus.$emit("$downPage");
    },
    openClklog() {
      this.$router.push({
        path: "/index",
      });
    },
    initDate() {
      const date = new Date();
      const year = date.getFullYear();
      const month = date.getMonth() + 1;
      const day = date.getDate();
      const weekMap = [
        "星期日",
        "星期一",
        "星期二",
        "星期三",
        "星期四",
        "星期五",
        "星期六",
      ];
      this.dateWeek = weekMap[date.getDay()];
      this.dateTime = year + "年" + month + "月" + day + "日";
    },
    toggleSideBar() {
      this.$store.dispatch("app/toggleSideBar");
    },
    async logout() {
      await this.$store.dispatch("user/logout");
      this.$router.push(`/login`);
    },
    clickImg() { },
    handleChangeProject(val) {
      if (!val) return;
      // 更新并缓存 store 中的projectCode
      this.$store.dispatch("tracking/setProject", val);
      setLocalStorage('prejectCode', val);
      // 重置标志位，允许获取新项目的菜单
      window.menuListLoaded = false;
      // 获取菜单
      let params = {
        projectName: val,
      };
      getMenuList(params).then((res) => {
        if (res.code == 200) {
          this.$store.dispatch("permission/generateAsyncRoutes", res.data);
          window.menuListLoaded = true; // 设置标志位
        }
      });

      // 切换项目，渠道进行动态变化
      this.channelTypeList(val);
    },
    channelTypeList(prejectCode) {
      getChannelListApi({ projectName: prejectCode }).then((res) => {
        if (res.code == 200) {
          this.$store.dispatch("user/setChannelList", res.data);
        }
      });
    },
    modifyPsw() {
      this.$nextTick(() => {
        this.$bus.$emit("$modifyPsw");
      });
    },
  },
};
</script>
<style lang="scss" scoped>
::v-deep {
  .el-popover {
    background: #fff !important;
    min-width: 100px !important;
  }
}

.btnEvent {
  // line-height: 50px;
  cursor: pointer;
  width: 65px;
  height: 28px;
  color: #194580;
  font-weight: 600px;
  border: 1px solid #d8e2ef;
  border-radius: 4px;
  font-size: 12px;
  line-height: 28px;
  text-align: center;
}

.hamburger-container {
  line-height: 46px;
  height: 100%;
  float: left;
  cursor: pointer;
  transition: background 0.3s;
  -webkit-tap-highlight-color: transparent;

  &:hover {
    background: rgba(0, 0, 0, 0.025);
  }
}

.navbar {
  position: fixed;
  top: 0;
  bottom: 0;
  left: 0;
  height: 50px;
  overflow: hidden;
  width: 100%;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  z-index: 1002;

  .burying_point {
    overflow-x: auto;
    overflow-y: hidden;
    white-space: nowrap;
    display: flex;
    justify-content: space-between;
    height: 50px;
    margin-left: 20px;

    .custom_select {
      width: 128px;
      max-width: 128px;

      ::v-deep {
        .el-select .el-input.is-focus .el-input__inner {
          background-color: #fff !important;
        }

        .el-select:hover .el-input__inner {
          border-color: #fff;
        }

        .el-select .el-input.is-focus .el-input__inner {
          border-color: #fff;
        }

        .el-select .el-input__inner:focus {
          border-color: #fff;
        }

        .el-input__inner {
          border: none;
        }
      }
    }

    .logoFlag {
      margin-right: 70px;
      font-size: 15px;
      font-weight: bold;
      line-height: 17px;
      color: #4d4d4d;
      padding-top: 2px;
      display: flex;
      align-items: center;

      .imgLogo {
        height: 44px;
        cursor: pointer;
      }
    }
  }

  .breadcrumb-container {
    float: left;
  }

  .errLog-container {
    display: inline-block;
    vertical-align: top;
  }

  .right-menu {
    display: flex;
    align-items: center;
    height: 100%;
    line-height: 50px;
    margin-right: 7px;

    .dataTime {
      font-size: 13px;
      font-weight: 400;
      line-height: 14px;
      color: #656d92;
      margin-right: 29px;
    }

    .user-avatar {
      cursor: pointer;
      width: 40px;
      height: 40px;
      border-radius: 10px;
    }

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-block;
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    .avatar-container {
      margin-right: 30px;

      .avatar-wrapper {
        margin-top: 5px;
        left: 2px;
        top: 0px;
        position: relative;

        .el-icon-caret-bottom {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }
}
</style>
