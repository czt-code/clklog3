<template>
  <div>
    <div class="documentation-container">
      <div class="search-area">
        <el-form size="small" :inline="true" label-width="68px">
          <el-select
            v-model="appId"
            placeholder="请选择应用"
            @change="appSelectChange"
            size="small"
          >
            <el-option
              v-for="item in this.apps"
              :key="item.appId"
              :label="item.appName"
              :value="item.appId"
              size="small"
            >
            </el-option>
          </el-select>
        </el-form>
      </div>
    </div>
    <div class="public-block">
      <div class="block-main public-hoverItem logCon" style="min-height: 200px">
        <el-row :gutter="24">
          <el-col :span="6">
            <div style="display: flex; justify-content: space-between">
              <div class="public-tableHead">菜单管理</div>
            </div>
            <div style="max-height: 800px; overflow-y: auto">
              <el-tree
                ref="menuCategoryTree"
                :data="menuCategoryTree"
                :props="defaultProps"
                node-key="menuId"
                highlight-current
                :render-content="renderContent"
                :expand-on-click-node="false"
                :default-expanded-keys="defaultExpandedKeys"
              >
              </el-tree>
            </div>
          </el-col>
          <el-col
            :span="18"
            v-loading="loading"
            style="max-height: 800px; overflow-y: auto"
          >
            <el-form
              class="dialog-form"
              ref="editMenuForm"
              label-width="110px"
              :model="editMenuForm"
              :rules="editMenuRules"
            >
              <el-form-item label="菜单名称" prop="name">
                <el-input size="mini" v-model="editMenuForm.name"></el-input>
              </el-form-item>
              <el-form-item label="路由地址" prop="path">
                <el-input size="mini" v-model="editMenuForm.path"></el-input>
              </el-form-item>
              <el-form-item label="组件地址" prop="componentUri">
                <el-input
                  size="mini"
                  v-model="editMenuForm.componentUri"
                ></el-input>
              </el-form-item>
              <el-form-item label="组件名称" prop="component">
                <el-input
                  size="mini"
                  v-model="editMenuForm.component"
                ></el-input>
              </el-form-item>
              <el-form-item label="权限标识" prop="perms">
                <el-input size="mini" v-model="editMenuForm.perms"></el-input>
              </el-form-item>
              <el-form-item label="svg图标名" prop="icon">
                <el-input size="mini" v-model="editMenuForm.icon"></el-input>
              </el-form-item>
              <el-form-item label="是否隐藏">
                <el-radio
                  size="mini"
                  v-model="editMenuForm.hidden"
                  :label="true"
                  >是</el-radio
                >
                <el-radio
                  size="mini"
                  v-model="editMenuForm.hidden"
                  :label="false"
                  >否</el-radio
                >
              </el-form-item>
              <el-form-item label="是否打开新窗口">
                <el-radio
                  size="mini"
                  v-model="editMenuForm.externalLink"
                  :label="true"
                  >是</el-radio
                >
                <el-radio
                  size="mini"
                  v-model="editMenuForm.externalLink"
                  :label="false"
                  >否</el-radio
                >
              </el-form-item>
              <el-form-item label="顺序号" prop="path">
                <el-input
                  size="mini"
                  v-model="editMenuForm.orderNumber"
                ></el-input>
              </el-form-item>
              <el-form-item label="访问权限">
                <el-checkbox-group v-model="editMenuForm.roles" size="mini">
                  <el-checkbox
                    v-for="role in allRoles"
                    :label="role.roleId"
                    :key="role.roleId"
                    >{{ role.displayName }}</el-checkbox
                  >
                </el-checkbox-group>
              </el-form-item>
            </el-form>
            <div style="float: right">
              <el-button
                class="zc_btn"
                @click="editMenuFormSubmitBtn('editMenuForm')"
                >保存</el-button
              >
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
    <!--新增事件节点分类弹窗-->
    <el-dialog
      title="新增菜单"
      class="add-menu-dialog"
      :visible.sync="addMenudialogVisible"
    >
      <div style="background: #fff; padding: 20px 20px; border-radius: 4px">
        <el-form
          class="dialog-form"
          ref="addMenuForm"
          label-width="110px"
          :model="addMenuForm"
          :rules="addMenuRules"
        >
          <el-form-item label="菜单名称" prop="name">
            <el-input size="mini" v-model="addMenuForm.name"></el-input>
          </el-form-item>
          <el-form-item label="路由地址" prop="path">
            <el-input size="mini" v-model="addMenuForm.path"></el-input>
          </el-form-item>
          <el-form-item label="组件路径" prop="componentUri">
            <el-input size="mini" v-model="addMenuForm.componentUri"></el-input>
          </el-form-item>
          <el-form-item label="组件名称" prop="component">
            <el-input size="mini" v-model="addMenuForm.component"></el-input>
          </el-form-item>
          <el-form-item label="权限标识" prop="perms">
            <el-input size="mini" v-model="addMenuForm.perms"></el-input>
          </el-form-item>
          <el-form-item label="svg图标名" prop="icon">
            <el-input size="mini" v-model="addMenuForm.icon"></el-input>
          </el-form-item>
          <el-form-item label="是否隐藏">
            <el-radio size="mini" v-model="addMenuForm.hidden" :label="true"
              >是</el-radio
            >
            <el-radio size="mini" v-model="addMenuForm.hidden" :label="false"
              >否</el-radio
            >
          </el-form-item>
          <el-form-item label="是否打开新窗口">
            <el-radio
              size="mini"
              v-model="editMenuForm.externalLink"
              :label="true"
              >是</el-radio
            >
            <el-radio
              size="mini"
              v-model="editMenuForm.externalLink"
              :label="false"
              >否</el-radio
            >
          </el-form-item>
          <el-form-item label="顺序号" prop="path">
            <el-input size="mini" v-model="addMenuForm.orderNumber"></el-input>
          </el-form-item>
          <el-form-item label="访问权限">
            <el-checkbox-group v-model="addMenuForm.roles">
              <el-checkbox
                size="mini"
                v-for="role in allRoles"
                :label="role.roleId"
                :key="role.roleId"
                >{{ role.displayName }}</el-checkbox
              >
            </el-checkbox-group>
          </el-form-item>
        </el-form>
        <span slot="footer" class="dialog-footer" style="display: flex">
          <el-button class="zc_btn" @click="addMenuFormSubmitBtn('addMenuForm')"
            >确 定</el-button
          >
          <el-button
            class="zc_btn_default"
            style="margin-left: 20px"
            @click.native="addMenudialogVisible = false"
            >取 消</el-button
          >
        </span>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  loadMenu,
  deleteMenu,
  editMenu,
  addMenu,
  getMenu,
} from "@/api/authmanage/menu";
import { getRoleList } from "@/api/authmanage/role";
import { getAppListPage } from "@/api/authmanage/application";
import TreeRender from "./TreeRender.vue";

export default {
  name: "MenuPage",
  data() {
    return {
      allRoles: [],
      appId: "",
      apps: [],
      menuCategoryTree: [],
      defaultExpandedKeys: [""],
      defaultProps: {
        children: "children",
        label: "name",
      },
      /*触发的当前的节点，放到全局，方便调用*/
      triggerCurrenNodeData: {},
      /*触发的当前节点*/
      triggerCurrenNode: {},
      /*新增事件弹窗的输入框数据*/
      addMenudialogVisible: false,
      addMenuForm: {
        name: "",
        componentUri: "",
        component: "",
        icon: "",
        path: "",
        appId: "",
        parentMenuId: "",
        roles: [],
        hidden: false,
        externalLink: false,
        orderNumber: 0,
        perms: "",
      },
      editMenuForm: {
        menuId: "",
        name: "",
        componentUri: "",
        component: "",
        icon: "",
        path: "",
        appId: "",
        parentMenuId: "",
        roles: [],
        hidden: false,
        orderNumber: 0,
        perms: "",
        externalLink: false,
      },
      addMenuRules: {
        name: [{ required: true, message: "请输入菜单", trigger: "blur" }],
      },
      editMenuRules: {
        name: [{ required: true, message: "请输入菜单", trigger: "blur" }],
      },
      loading: false,
    };
  },
  methods: {
    setAppId(appId) {
      this.appId = appId;
      this.addMenuForm.appId = appId;
      this.editMenuForm.appId = appId;
    },
    appSelectChange(item) {
      this.setAppId(item);
      this.loadTreeData();
    },
    loadTreeData() {
      let para = {
        appId: this.appId,
      };
      loadMenu(para).then((res) => {
        this.menuCategoryTree = res.data;
      });
      this.loadRoles();
    },
    loadRoles() {
      getRoleList({ includeSysAdmin: true }).then((res) => {
        this.allRoles = res.data;
      });
    },
    loadApp() {
      let para = {
        pageSize: 100,
        pageIndex: 1,
      };
      getAppListPage(para).then((res) => {
        this.apps = res.data.rows;
        if (this.apps.length > 0) {
          this.setAppId(this.apps[0].appId);
          this.loadTreeData();
        }
      });
    },
    renderContent(h, { node, data, store }) {
      let that = this; //指向vue
      return h(TreeRender, {
        props: {
          NODE: node,
          DATA: data,
          STORE: store,
        },
        on: {
          //新增
          Append: (s, d, n) => that.appendMenu(s, d, n),
          //删除节点
          Delete: (s, d, n) => that.removeMenu(s, d, n),
          //查看
          WatchInfo: (s, d, n) => that.getMenu(s, d, n),
        },
      });
    },
    /*树形控件添加节点，添加弹窗出现*/
    appendMenu(s, d, n) {
      this.addMenudialogVisible = true;
      this.triggerCurrenNodeData = d;
      this.triggerCurrenNode = n;
      this.addMenuForm.roles = [];
      this.addMenuForm.parentMenuId = d.menuId;
    },
    getMenu(s, d, n) {
      if (d.menuId != "") {
        this.loading = true;
        let para = { menuId: d.menuId };

        getMenu(para).then((res) => {
          this.loading = false;

          if (res.code == 200) {
            this.editMenuForm = res.data;
            this.triggerCurrenNodeData = d;
            this.triggerCurrenNode = n;
          } else {
            let msg = res.code == 200 ? "成功" : res.msg;
            let type = res.code == 200 ? "success" : "warning";
            this.$message({
              message: msg,
              type: type,
            });
          }
        });
      } else {
        this.$refs["editMenuForm"].resetFields();
      }
    },
    /*树形控件删除节点*/
    removeMenu(s, d, n) {
      const parent = n.parent;
      const children = parent.data.children || parent.data;
      const index = children.findIndex((data) => data.menuId === d.menuId);

      this.$confirm("确定要删除该节点吗？", "温馨提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      }).then(() => {
        deleteMenu({ menuId: d.menuId }).then((res) => {
          if (res.data) {
            children.splice(index, 1);
            this.$bus.$emit("$updateMenu");
            this.$message({
              message: "删除成功",
              type: "success",
            });
          } else {
            this.$message({
              type: "info",
              message: "删除失败",
            });
          }
        });
      });
    },

    /*节点新增，新增树形菜单事件分类弹窗，提交按钮*/
    addMenuFormSubmitBtn(formname) {
      this.$refs.addMenuForm.validate((valid) => {
        if (valid) {
          this.$confirm("确认提交吗？", "提示", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            cancelButtonClass: "custom-cancel-button",
          }).then(() => {
            if (window.globalConfig.is_clklog_demo_environment) {
              return this.$bus.$emit("$demo_event");
            }
            this.loading = true;
            let para = Object.assign({}, this.addMenuForm);
            addMenu(para).then((res) => {
              this.loading = false;
              let msg = res.data ? "添加成功" : res.msg;
              let type = res.data ? "success" : "warning";
              this.$message({
                message: msg,
                type: type,
              });
              if (res.code == 200) {
                let result = {
                  menuId: res.data.id,
                  name: this.addMenuForm.name,
                  children: [],
                  parentMenuId: this.addMenuForm.parentMenuId,
                };
                /*点击弹窗的确定按钮可以得到输入的数据，作为新的节点名称插入*/
                /*如果没有子节点，就创建一个子节点插入*/
                if (!this.triggerCurrenNodeData.children) {
                  this.$set(this.triggerCurrenNodeData, "children", []);
                }
                //如果已有子节点，就把返回的数据push进去，插入到树形数据中
                this.triggerCurrenNodeData.children.push(result);
              }
              /*关闭弹窗，重置输入框*/
              this.addMenudialogVisible = false;
              this.$refs[formname].resetFields();

              this.$bus.$emit("$updateMenu");
            });
          });
        }
      });
    },
    editMenuFormSubmitBtn() {
      this.$refs.editMenuForm.validate((valid) => {
        if (valid) {
          this.$confirm("确认提交吗？", "提示", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            cancelButtonClass: "custom-cancel-button",
            type: "warning",
          }).then(() => {
            if (window.globalConfig.is_clklog_demo_environment) {
              return this.$bus.$emit("$demo_event");
            }
            this.loading = true;
            let para = Object.assign({}, this.editMenuForm);
            editMenu(para).then((res) => {
              this.loading = false;
              let msg = res.data ? "编辑成功" : res.msg;
              let type = res.data ? "success" : "warning";
              this.$bus.$emit("$updateMenu");
              this.$message({
                message: msg,
                type: type,
              });
              if (res.data) {
                this.triggerCurrenNodeData.name = this.editMenuForm.name;
              }
            });
          });
        }
      });
    },
  },
  mounted() {
    this.loadApp();
  },
  beforeDestroy() {
    this.$bus.$off(["$updateMenu"]); // 同时关闭多个用数组形式放进去
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-checkbox.scss";
  @import "~@/styles/components/el-pagination.scss";

  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__headerbtn {
    top: 15px;
  }
  .el-dialog__header {
    padding: 0 !important;
    border-radius: 6px;
    height: 44px;
    line-height: 44px;
    background: #fbfcfe;
  }
  .el-dialog__title {
    margin-left: 16px;
    font-size: 15px;
    color: #4d4d4d;
    font-weight: bold;
  }
  .el-dialog__body {
    padding: 20px;
    background-color: #eef4fd;
    border-radius: 6px;
  }
}

.documentation-container {
  box-sizing: border-box;
  min-height: 66px;
  padding-bottom: 20px;
  width: 100%;
  .search-area {
    position: fixed;
    padding: 15px 15px;
    display: flex;
    border-bottom: 1px solid #eee;
    width: 100%;
    z-index: 200;
    background: #fff;
    overflow: auto;
    white-space: nowrap;
    min-height: 66px;

    ::v-deep {
      .el-form-item {
        margin-bottom: 0px;
      }
      .el-form-item__label {
        font-size: 13px;
      }
    }
  }
}

.dialog-form {
  ::v-deep {
    .el-form-item__label {
      font-size: 13px;
    }
  }
}

.edit_btn {
  width: 20px;
  height: 20px;
  line-height: 20px;
  border-radius: 2px;
  background: #dde4ed;
  color: #2c7be5;
  cursor: pointer;
}

.delete_btn {
  width: 20px;
  height: 20px;
  line-height: 20px;
  border-radius: 2px;
  background: #f3e2d0;
  color: #de6210;
  margin-left: 20px;
  cursor: pointer;
}
</style>
