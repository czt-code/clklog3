<template>
  <div :class="{ 'has-logo': showLogo }">
    <logo v-if="showLogo" :collapse="isCollapse" />
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu background-color="#fff" text-color="#4D4D4D" active-text-color="#000000" :unique-opened="false"
        :collapse-transition="false" :collapse="isCollapse" mode="vertical" :default-active="activeMenu"
        :default-openeds="defaultOpen" @open="handleOpen" @close="handleClose" @select="handleCheckItem">
        <sidebar-item v-for="route in permission_routes" :key="route.path" :item="route" :base-path="route.path" />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import Logo from "./Logo";
import SidebarItem from "./SidebarItem";
import variables from "@/styles/variables.scss";

export default {
  components: { SidebarItem, Logo },
  computed: {
    ...mapGetters(["permission_routes", "sidebar"]),
    activeMenu() {
      const route = this.$route;
      const { meta, path } = route;
      if (meta && meta.activeMenu) {
        return meta.activeMenu;
      }
      // 定义一个映射对象，用于将特定路径映射到菜单项路径
      const pathToMenuMapping = {
        "/ups/userGroup/list": "/ups/userGroup",
        "/ups/userTag/list": "/ups/userTag",
        "/ups/userportrait/list": "/ups/userportrait",
      };
      const currentPath = pathToMenuMapping[path] || path;
      return currentPath;
    },
    showLogo() {
      return this.$store.state.settings.sidebarLogo;
    },
    variables() {
      return variables;
    },
    isCollapse() {
      return !this.sidebar.opened;
    },
  },
  data() {
    return {
      defaultOpen: [],
    };
  },
  methods: {
    handleCheckItem(event) {
    },
    handleOpen(key, keyPath) {
      if (keyPath.length == 1) {
        this.defaultOpen = [key];
      }
    },
    handleClose(key, keyPath) { },
  },
};
</script>
<style>
#app .sidebar-container .el-submenu__title:hover {
  background: linear-gradient(to right, #d5e5fa, #fff) !important;
}

#app .sidebar-container .submenu-title-noDropdown:hover {
  background: linear-gradient(to right, #d5e5fa, #fff) !important;
}
</style>
<style lang="scss" scoped>
// .el-scrollbar {
//       height: 100%;
//     }

//   .el-scrollbar__view{
//       height: 200px;
//   }
::v-deep {
  #app .sidebar-container .el-submenu .el-menu-item.is-active {
    background: linear-gradient(to right, #d5e5fa, #fff) !important;
  }

  .el-menu-item.is-active {
    background: linear-gradient(to right, #d5e5fa, #fff) !important;
  }
}
</style>
