<template>
  <section>
    <el-row :gutter="24">
      <el-col :span="6">
        <el-aside width="300px" style="padding: 15px">
          <el-select
            v-model="appId"
            placeholder="请选择应用"
            @change="appSelectChange"
          >
            <el-option
              v-for="item in this.apps"
              :key="item.appId"
              :label="item.projectDisplayName"
              :value="item.appId"
            >
            </el-option>
          </el-select>
          <el-tree
            ref="menuCategoryTree"
            :data="menuCategoryTree"
            :props="defaultProps"
            node-key="menuId"
            highlight-current
            default-expand-all
            :render-content="renderContent"
            :expand-on-click-node="false"
          >
          </el-tree>
        </el-aside>
      </el-col>
      <el-col :span="18">
        <el-form
          ref="editMenuForm"
          label-width="80px"
          :model="editMenuForm"
          :rules="editMenuRules"
        >
          <el-form-item label="菜单名称" prop="name">
            <el-input v-model="editMenuForm.name"></el-input>
          </el-form-item>
          <el-form-item label="组件名称" prop="component">
            <el-input v-model="editMenuForm.component"></el-input>
          </el-form-item>
          <el-form-item label="组件地址" prop="componentUri">
            <el-input v-model="editMenuForm.componentUri"></el-input>
          </el-form-item>
          <el-form-item label="访问地址" prop="path">
            <el-input v-model="editMenuForm.path"></el-input>
          </el-form-item>
          <el-form-item label="是否隐藏">
            <el-radio v-model="editMenuForm.hidden" :label="true">是</el-radio>
            <el-radio v-model="editMenuForm.hidden" :label="false">否</el-radio>
          </el-form-item>
          <el-form-item label="顺序号" prop="path">
            <el-input v-model="editMenuForm.orderNumber"></el-input>
          </el-form-item>
          <el-form-item label="访问权限">
            <el-checkbox-group v-model="editMenuForm.roles">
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
            type="primary"
            @click="editMenuFormSubmitBtn('editMenuForm')"
            >保存</el-button
          >
        </div>
      </el-col>
    </el-row>
    <!--新增事件节点分类弹窗-->
    <el-dialog
      title="新增菜单"
      class="add-menu-dialog"
      :visible.sync="addMenudialogVisible"
    >
      <el-form
        ref="addMenuForm"
        label-width="80px"
        :model="addMenuForm"
        :rules="addMenuRules"
      >
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="addMenuForm.name"></el-input>
        </el-form-item>
        <el-form-item label="组件名称" prop="component">
          <el-input v-model="addMenuForm.component"></el-input>
        </el-form-item>
        <el-form-item label="组件地址" prop="componentUri">
          <el-input v-model="addMenuForm.componentUri"></el-input>
        </el-form-item>
        <el-form-item label="访问地址" prop="path">
          <el-input v-model="addMenuForm.path"></el-input>
        </el-form-item>
        <el-form-item label="是否隐藏">
          <el-radio v-model="addMenuForm.hidden" :label="true">是</el-radio>
          <el-radio v-model="addMenuForm.hidden" :label="false">否</el-radio>
        </el-form-item>
        <el-form-item label="顺序号" prop="path">
          <el-input v-model="addMenuForm.orderNumber"></el-input>
        </el-form-item>
        <el-form-item label="访问权限">
          <el-checkbox-group v-model="addMenuForm.roles">
            <el-checkbox
              v-for="role in allRoles"
              :label="role.roleId"
              :key="role.roleId"
              >{{ role.displayName }}</el-checkbox
            >
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="addMenuFormSubmitBtn('addMenuForm')"
          >确 定</el-button
        >
        <el-button @click.native="addMenudialogVisible = false"
          >取 消</el-button
        >
      </span>
    </el-dialog>
  </section>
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
        path: "",
        appId: "",
        parentMenuId: "",
        roles: [],
        hidden: false,
        orderNumber: 0,
      },
      editMenuForm: {
        menuId: "",
        name: "",
        componentUri: "",
        component: "",
        path: "",
        appId: "",
        parentMenuId: "",
        roles: [],
        hidden: false,
        orderNumber: 0,
      },
      addMenuRules: {
        name: [{ required: true, message: "请输入菜单", trigger: "blur" }],
      },
      editMenuRules: {
        name: [{ required: true, message: "请输入菜单", trigger: "blur" }],
      },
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
      this.loading = true;
      loadMenu(para).then((res) => {
        this.menuCategoryTree = res.data;
      });
      this.loadRoles();
    },
    loadRoles() {
      getRoleList({}).then((res) => {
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
            type: "warning",
          }).then(() => {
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
                  menuId: res.data,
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
            this.loading = true;
            let para = Object.assign({}, this.editMenuForm);
            editMenu(para).then((res) => {
              this.loading = false;
              let msg = res.data ? "编辑成功" : res.msg;
              let type = res.data ? "success" : "warning";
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
};
</script>
