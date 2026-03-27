<template>
  <div class="public-block">
    <div class="Overview public-hoverItem" style="padding: 25px">
      <div style="display: flex; justify-content: space-between">
        <div class="public-tableHead">标签分类</div>
        <el-button
          class="addProject"
          icon="el-icon-plus"
          @click="addRootCategory"
          >新建分类</el-button
        >
      </div>
      <div class="pageContent">
        <div class="page-left">
          <el-row>
            <el-tree
              ref="tree"
              :data="tagTree"
              :props="defaultProps"
              highlight-current
              node-key="id"
              :render-content="renderContent"
              :expand-on-click-node="false"
              :default-expanded-keys="defaultExpandedKeys"
              @node-expand="handleNodeExpand"
              @node-collapse="handleNodeCollapse"
              draggable
              @node-click="nodeClick"
              @node-drag="handleDragStart"
              @node-drag-enter="handleDragEnter"
              @node-drag-leave="handleDragLeave"
              @node-drag-over="handleDragOver"
              @node-drag-end="handleDragEnd"
              @node-drop="handleDrop"
              :allow-drop="allowDrop"
              :allow-drag="allowDrag"
            />
          </el-row>
        </div>
        <div class="page-right" style="height: 100%">
          <div class="node-info">
            <el-form ref="formrefV2" :model="editForm" :rules="rules">
              <el-form-item label="分类显示名" prop="name">
                <el-input
                  v-model="editForm.name"
                  placeholder="请输入分类显示名"
                  :readonly="false"
                />
              </el-form-item>
              <el-form-item label="顺序号" style="font-weight: 400" prop="sort">
                <el-input
                  v-model="editForm.sort"
                  placeholder="请输入排序值"
                  :readonly="false"
                />
              </el-form-item>
              <el-form-item label="描述" style="font-weight: 400" prop="remark">
                <el-input
                  v-model="editForm.remark"
                  type="textarea"
                  placeholder="请输入描述"
                  :readonly="false"
                />
              </el-form-item>
            </el-form>
            <el-button
              type="primary"
              style="float: right; margin-top: 20px"
              :loading="submitloading"
              @click="submitSaveFormOne"
              >保存</el-button
            >
          </div>
        </div>
      </div>
    </div>
    <el-dialog
      :visible.sync="centerDialogVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :before-close="beforeClose"
      width="50%"
      top="5vh"
      :title="title"
    >
      <div class="dialog-container">
        <el-form
          ref="formref"
          :model="form"
          size="small"
          :rules="rules"
          label-width="100px"
        >
          <el-form-item label="分类显示名" prop="name">
            <el-input v-model="form.name" placeholder="请输入分类显示名" />
          </el-form-item>
          <el-form-item label="排序" style="font-weight: 400" prop="sort">
            <el-input-number v-model="form.sort" placeholder="请输入排序值" />
          </el-form-item>
          <el-form-item label="描述" style="font-weight: 400" prop="remark">
            <el-input
              v-model="form.remark"
              type="textarea"
              placeholder="请输入描述"
            />
          </el-form-item>
        </el-form>
        <el-button
          type="primary"
          :loading="submitloading"
          @click="submitSaveForm"
          >保存</el-button
        >
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  addCategory,
  getCategory,
  editCategory,
  dragCategory,
  deleteCategory,
  getListCategory,
} from "@/api/upsapi/categorymanage";
import { copyObj } from "@/utils/copy";
import { handleTree } from "@/utils/index";
export default {
  name: "CategoryConfig",
  components: {},
  data() {
    return {
      tagTree: [],
      defaultProps: {
        children: "children",
        label: "name",
      },
      formView: null, //resdata
      editForm: {
        //用于编辑保存
        id: "",
        name: "",
        sort: 0,
        parent: "0",
        remark: "",
      },
      form: {
        id: "",
        name: "",
        sort: 0,
        parent: "0",
        remark: "",
      },
      queryParams: {
        projectName: null,
      },
      rules: {
        name: [
          { required: true, message: "分类显示名不能为空", trigger: "blur" },
          {
            min: 2,
            max: 30,
            message: "显示名长度必须介于 2 和 30 之间",
            trigger: "blur",
          },
        ],
        sort: [{ required: true, message: "排序值不能为空", trigger: "blur" }],
        remark: [
          { required: false, message: "分类显示名不能为空", trigger: "blur" },
          {
            min: 0,
            max: 150,
            message: "显示名长度必须介于 2 和 150 之间",
            trigger: "blur",
          },
        ],
      },
      centerDialogVisible: false,
      submitloading: false,
      title: "",
      defaultExpandedKeys: [],
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  watch: {
    projectName: {
      handler: function (newVal, oldVal) {
        this.editForm = {
          //用于编辑保存
          id: "",
          name: "",
          sort: 0,
          parent: "0",
          remark: "",
        };
        this.getList();
      },
      deep: true,
    },
  },
  mounted() {
    this.getList();
  },

  methods: {
    handleNodeExpand(data, node, instance) {
      this.defaultExpandedKeys.push(node.key);
    },
    removeNodeAndChildrenIds(node) {
      this.defaultExpandedKeys = this.defaultExpandedKeys.filter(
        (id) => id !== node.id
      );
      // 如果节点有子节点，递归删除子节点的 ID
      if (node.children) {
        node.children.forEach((child) => {
          this.removeNodeAndChildrenIds(child);
        });
      }
    },
    handleNodeCollapse(data, node, instance) {
      this.removeNodeAndChildrenIds(data);
    },

    getList() {
      this.queryParams.projectName = this.projectName;
      getListCategory(this.queryParams).then((response) => {
        this.formView = null;
        if (response.data) {
          this.tagTree = handleTree(response.data, "id", "parent");
        }
      });
    },

    submitSaveFormOne() {
      this.form.projectName = this.projectName;
      this.$refs["formrefV2"].validate((valid) => {
        if (valid) {
          this.submitloading = true;
          if (this.editForm.children) {
            delete this.editForm.children;
          }
          console.log(this.editForm, " this.editForm");

          if (this.editForm.id) {
            editCategory(this.editForm)
              .then((response) => {
                this.$message({
                  message: "保存成功",
                  type: "success",
                  duration: 2000,
                });
                this.getList();
                this.reset();
                this.centerDialogVisible = false;
                this.submitloading = false;
              })
              .catch(() => {
                this.submitloading = false;
              });
          } else {
            let params = copyObj(this.editForm);
            delete params.id;
            params.projectName = this.projectName;
            addCategory(params)
              .then((response) => {
                this.$message({
                  message: "保存成功",
                  type: "success",
                  duration: 2000,
                });

                this.getList();
                this.centerDialogVisible = false;
                this.submitloading = false;
              })
              .catch(() => {
                this.submitloading = false;
              });
          }
        }
      });
    },
    submitSaveForm() {
      this.form.projectName = this.projectName;
      this.$refs["formref"].validate((valid) => {
        if (valid) {
          this.submitloading = true;
          if (this.form.id) {
            editCategory(this.form)
              .then((response) => {
                this.$message({
                  message: "保存成功",
                  type: "success",
                  duration: 2000,
                });
                this.editForm = copyObj(this.form);
                this.getList();
                this.reset();
                this.centerDialogVisible = false;
                this.submitloading = false;
              })
              .catch(() => {
                this.submitloading = false;
              });
          } else {
            // return;
            let params = copyObj(this.form);
            delete params.id;
            addCategory(params)
              .then((response) => {
                this.$message({
                  message: "保存成功",
                  type: "success",
                  duration: 2000,
                });

                this.getList();
                this.reset();
                this.centerDialogVisible = false;
                this.submitloading = false;
              })
              .catch(() => {
                this.submitloading = false;
              });
          }
        }
      });
    },
    reset() {
      this.form = {
        id: "",
        name: "",
        parent: "0",
        sort: 0,
        remark: "",
      };
      this.$refs["formref"].resetFields();
    },
    handleDragStart(node, ev) {
      // console.log('drag start', node)
    },
    handleDragEnter(draggingNode, dropNode, ev) {
      // console.log('tree drag enter: ', dropNode.label)
    },
    handleDragLeave(draggingNode, dropNode, ev) {
      // console.log('tree drag leave: ', dropNode.label)
    },
    handleDragOver(draggingNode, dropNode, ev) {
      // console.log('tree drag over: ', dropNode.label)
    },
    handleDragEnd(draggingNode, dropNode, dropType, ev) {
      // console.log('tree drag end: ', dropNode && dropNode.label, dropType)
    },
    handleDrop(draggingNode, dropNode, dropType, ev) {
      const form = {
        id: draggingNode.data.id,
        parent: dropNode.data.parent,
        dropType: dropType,
        dropId: dropNode.data.id,
        projectName: this.projectName,
      };
      if (dropType === "inner") {
        form.parent = dropNode.data.id;
      }
      dragCategory(form)
        .then((response) => {
          this.getList();
        })
        .catch(() => {
          this.getList();
        });
    },
    allowDrop(draggingNode, dropNode, type) {
      return true;
    },
    allowDrag(draggingNode) {
      return true;
    },

    renderContent(h, { node, data, store }) {
      const canAddSubCategory = node.level < 2;
      return (
        <span class="custom-tree-node">
          <span class="custom-content">{node.label}</span>
          <span class="extra-content" style="width:60px;margin-left:15px;">
            {canAddSubCategory && (
              <el-tooltip content="添加子分类" placement="top">
                <el-button
                  style="font-size: 15px;"
                  type="text"
                  on-click={() => this.append(data)}
                >
                  <i class="el-icon-plus" />
                </el-button>
              </el-tooltip>
            )}

            <el-tooltip content="删除此分类" placement="top">
              <el-button
                style="font-size: 15px;color: #f56c6c;"
                type="text"
                on-click={(e) => this.isRemove(node, data, e)}
              >
                <i class="el-icon-delete" />
              </el-button>
            </el-tooltip>
            {
              <el-tooltip content="可拖拽排序" placement="top">
                <el-button style="font-size: 15px;color: #2c7be5;" type="text">
                  <i class="el-icon-sort" />
                </el-button>
              </el-tooltip>
            }
            {/* <el-tooltip content="编辑此分类" placement="top">
              <el-button
                style="font-size: 15px;"
                type="text"
                on-click={() => this.update(data)}
              >
                <i class="el-icon-edit" />
              </el-button>
            </el-tooltip> */}
          </span>
        </span>
      );
    },
    addRootCategory() {
      this.title = "新建分类";
      this.form = {
        id: "",
        name: "",
        parent: "0",
        sort: 0,
        remark: "",
      };
      this.form.id = null;
      this.form.parent = "0";
      this.centerDialogVisible = true;
    },
    append(data) {
      this.title = "新建分类";
      this.form = {
        id: "",
        name: "",
        parent: "0",
        sort: 0,
        remark: "",
      };
      this.form.id = null;
      this.form.parent = data.id;
      this.centerDialogVisible = true;
    },
    update(data) {
      const id = data.id;
      this.title = "编辑分类";
      getCategory({ id: id }).then((response) => {
        this.form = response.data;
        this.centerDialogVisible = true;
      });
    },
    isRemove(node, data, e) {
      this.$confirm("确认删除?,若当前节点存在子节点将会一并删除", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      })
        .then(() => {
          this.remove(node, data, e);
        })
        .catch(() => {});
    },
    remove(node, data, e) {
      e.stopPropagation(); // 阻止冒泡
      const parent = node.parent;
      const children = parent.data.children || parent.data;
      const index = children.findIndex((d) => d.id === data.id);

      const ids = [];
      this.getChildId(data, ids);

      deleteCategory({ ids: ids }).then(
        (res) => {
          children.splice(index, 1);
          this.getList();
          this.$message({ message: "删除成功", type: "success" });
        },
        (err) => {
          console.log(err);
        }
      );
    },
    nodeClick(val, node, data) {
      this.formView = copyObj(val); // 触发显示
      Object.keys(val).forEach((key) => {
        this.editForm[key] = val[key];
      });
    },
    getChildId(data, ids) {
      ids.push(data.id);
      if (data.children) {
        for (let i = 0; i < data.children.length; i++) {
          this.getChildId(data.children[i], ids);
        }
      }
    },
    beforeClose(done) {
      this.reset();
      done();
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-input--medium .el-input__inner {
    height: 28px;
    line-height: 28px;
  }
  .el-form-item--medium .el-form-item__label {
    line-height: 30px;
  }
  .el-form-item {
    margin-bottom: 22px;
  }
  .extra-content {
    display: none;
    margin-left: 10px;
  }
  .el-form-item__label {
    font-size: 13px;
  }
  .el-tree-node__content {
    font-size: 14px;
  }
  .el-tree-node__content:hover .extra-content {
    display: inline !important;
  }
  .el-dialog {
    border-radius: 6px;
  }
}

.pageContent {
  overflow: hidden;
  height: calc(100vh - 50px);
  padding: 8px;
  .page-left {
    float: left;
    width: 300px;
    height: 100%;
    border-radius: 6px;
    background: #fff;
  }
  .page-right {
    border-radius: 6px;
    float: left;
    height: 100%;
    width: calc(100% - 300px - 10px);
    margin-left: 10px;
    left: 231px;
    background-color: #fff;
    box-sizing: border-box;
    .node-info {
      height: 100%;
      width: 100%;
      padding: 0px 25px 0 25px;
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
.addProject.el-button {
  color: #2c7be5;
  border: 1px solid #2c7be5;
  margin-bottom: 15px;
}
</style>
