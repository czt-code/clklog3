<template>
  <div :class="classObj" class="app-wrapper">
    <div
      v-if="device === 'mobile' && sidebar.opened"
      class="drawer-bg"
      @click="handleClickOutside"
    />
    <sidebar class="sidebar-container" />
    <div class="main-container">
      <div :class="{ hasTagsView: needTagsView }" class="main-container">
        <div :class="{ 'fixed-header': fixedHeader }">
          <navbar />
        </div>
      </div>
      <app-main />
      <right-panel v-if="showSettings">
        <settings />
      </right-panel>
    </div>
    <div v-if="device != 'mobile'" class="logoConItem">
      <div class="logoName">POWERED BY</div>
      <img class="logoImg" @click="openClklog" :src="poweredBySrc" />
      <!-- <img
        class="logoImg"
        @click="openClklog"
        :src="`${appPath}image/poweredBy.png`"
      /> -->
    </div>
  </div>
</template>

<script>
import RightPanel from "@/components/RightPanel";
import { AppMain, Navbar, Settings, Sidebar, TagsView } from "./components";
import ResizeMixin from "./mixin/ResizeHandler";
import { mapState } from "vuex";

export default {
  name: "Layout",
  components: {
    AppMain,
    Navbar,
    RightPanel,
    Settings,
    Sidebar,
    TagsView,
  },
  mixins: [ResizeMixin],
  computed: {
    ...mapState({
      sidebar: (state) => state.app.sidebar,
      device: (state) => state.app.device,
      showSettings: (state) => state.settings.showSettings,
      needTagsView: (state) => state.settings.tagsView,
      fixedHeader: (state) => state.settings.fixedHeader,
    }),
    classObj() {
      return {
        hideSidebar: !this.sidebar.opened,
        openSidebar: this.sidebar.opened,
        withoutAnimation: this.sidebar.withoutAnimation,
        mobile: this.device === "mobile",
      };
    },
    appPath() {
      return window.globalConfig.appPath || "/";
    },
    poweredBySrc() {
      return window.globalConfig.appPath
        ? `${this.appPath}image/poweredBy.png`
        : require("@/assets/images/image/poweredBy.png");
    },
  },
  methods: {
    handleClickOutside() {
      this.$store.dispatch("app/closeSideBar", { withoutAnimation: false });
    },
    openClklog() {
      let url = "";
      if (window.globalConfig.copyRightUrl) {
        url = window.globalConfig.copyRightUrl;
      } else {
        url = "https://clklog.com/#/introduce";
      }
      window.open(url);
    },
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/mixin.scss";
@import "~@/styles/variables.scss";
.logoConItem {
  position: fixed;
  left: 16px;
  bottom: 5px;
  display: flex;
  z-index: 2000;
  .logoImg {
    height: 16px;
    object-fit: cover;
    cursor: pointer;
  }
  .logoName {
    padding-right: 5px;
    font-size: 12px;
    color: #909399;
    line-height: 22px;
  }
}
.app-wrapper {
  @include clearfix;
  position: relative;
  height: 100%;
  width: 100%;

  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }
}

.drawer-bg {
  background: #000;
  opacity: 0.3;
  width: 100%;
  top: 0;
  height: 100%;
  position: absolute;
  z-index: 999;
}

.fixed-header {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 9;
  width: calc(100% - #{$sideBarWidth});
  transition: width 0.28s;
}

.hideSidebar .fixed-header {
  width: calc(100% - 54px);
}

.mobile .fixed-header {
  width: 100%;
}
</style>
