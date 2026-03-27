<template>
  <div>
    <el-dialog :visible.sync="DialogVisible" :modal-append-to-body="false" :close-on-click-modal="false"
      :close-on-press-escape="false" top="2vh" width="1000px" style="height: 100vh; overflow: auto" :title="dialogTitle"
      class="add_prototype">
      <div style="
          min-height: 76vh;
          overflow: auto;
          background: #fff;
          padding: 20px 20px;
          border-radius: 6px;
        ">
        <el-form :model="ruleForm" :rules="rules" ref="ruleForm" label-width="150px" class="demo-ruleForm">
          <div v-if="dialogTitle == '新增事件'">
            <el-form-item label="事件显示名" prop="displayName">
              <el-input v-model="ruleForm.displayName" placeholder="请输入属性名称" style="font-size: 12px"></el-input>
            </el-form-item>
            <el-form-item label="事件英文名" prop="name">
              <el-input :disabled="dialogTitle != '新增事件'" v-model="ruleForm.name" style="font-size: 12px"
                placeholder="只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾"></el-input>
            </el-form-item>
          </div>
          <div v-else>
            <el-form-item label="事件英文名" prop="name">
              <el-input :disabled="dialogTitle != '新增事件'" v-model="ruleForm.name" style="font-size: 12px"
                placeholder="只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾"></el-input>
            </el-form-item>
            <el-form-item label="事件显示名" prop="displayName">
              <el-input v-model="ruleForm.displayName" placeholder="请输入属性名称" style="font-size: 12px"></el-input>
            </el-form-item>
          </div>

          <el-form-item label="应埋点平台" prop="channel">
            <div style="display: flex; justify-content: space-between">
              <!-- 多选的情况下进行禁用操作 -->
              <!-- :disabled="dialogTitle != '新增事件'" -->
              <!-- :class="dialogTitle != '新增事件' ? 'custom-checkbox-group' : ''" -->
              <el-checkbox-group v-model="ruleForm.channel" @change="handleCheckboxChange">
                <el-checkbox-button v-for="(item, index) in platformList" :key="index" :label="item.value"
                  :value="item.value">{{ item.label }}</el-checkbox-button>
              </el-checkbox-group>
            </div>
          </el-form-item>
          <el-form-item label="触发时机">
            <el-input v-model="ruleForm.triggerOpportunity" style="font-size: 12px" placeholder="属性事例或说明"></el-input>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="ruleForm.remark" style="font-size: 12px" placeholder="属性事例或说明"></el-input>
          </el-form-item>
          <el-form-item label="排序号" prop="orderNum">
            <el-input v-model="ruleForm.orderNum" style="font-size: 12px" placeholder="必填"></el-input>
          </el-form-item>

          <el-form-item label="事件分组">
            <el-select v-model="ruleForm.groupName" placeholder="请选择" style="width: 100%" ref="template" clearable
              @visible-change="(v) => visibleChange(v, 'template')">
              <el-option v-for="item in groupList" :key="item.value" :label="item.label" :value="item.value">
                {{ item.label }}
                <div class="flag" @click="showShipTemplate(item.code, true)"></div>
              </el-option>
            </el-select>
          </el-form-item>
          <!-- <el-form-item label="是否预置	">
            <el-radio v-model="ruleForm.isPreset" :label="true">是</el-radio>
            <el-radio v-model="ruleForm.isPreset" :label="false">否</el-radio>
          </el-form-item> -->
          <el-form-item label="显示状态">
            <el-radio v-model="ruleForm.display" :label="true">显示</el-radio>
            <el-radio v-model="ruleForm.display" :label="false">隐藏</el-radio>
          </el-form-item>
          <el-form-item label="是否接收">
            <el-radio-group v-model="ruleForm.isAccept">
              <el-radio :label="true">是</el-radio>
              <el-radio :label="false">否</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="关联自定义属性" prop="propertyIds">
            <el-cascader :key="propertyList.length" v-model="ruleForm.propertyIds" style="width: 100%"
              placeholder="条件搜索" :options="propertyList" :show-all-levels="false" :props="{
                value: 'normalPropertyId',
                label: 'displayName',
                children: 'propertyList',
                multiple: true,
                emitPath: false,
              }" ref="cascader" @change="fileterCascader" filterable collapse-tags>
            </el-cascader>
          </el-form-item>
          <div class="">
            <el-table row-key="propertyId" :data="tableList" class="zcDrag public-radius" ref="draggableTable"
              :header-cell-style="{
                textAlign: 'center',
                background: '#f7fafe ',
              }" max-height="405px" :cell-style="{ textAlign: 'center' }" style="width: 100%" border>
              <el-table-column label="序号" width="80">
                <template slot-scope="scope">
                  {{ scope.$index + 1 }}
                </template>
              </el-table-column>
              <el-table-column label="分组" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  {{ row.groupName }}
                </template>
              </el-table-column>
              <el-table-column :show-overflow-tooltip="true" label="属性名" width="190">
                <template slot-scope="{ row }">
                  {{ row.displayName }}
                </template>
              </el-table-column>
              <el-table-column label="事件英文名" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  {{ row.name }}
                </template>
              </el-table-column>
              <el-table-column label="类型" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  {{ row.dataType }}
                </template>
              </el-table-column>
              <el-table-column label="属性类型" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  {{ row.type }}
                </template>
              </el-table-column>
              <el-table-column label="说明" :show-overflow-tooltip="true">
                <template slot-scope="{ row }">
                  {{ row.remark }}
                </template>
              </el-table-column>

              <el-table-column prop="pv" label="操作" align="left" width="130">
                <template slot-scope="{ row }">
                  <div class="zc_delete" @click="deletePrototype(row)">
                    删除
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- <div>
            <div class="ad-h1">网页代码示例</div>
            <el-input
              id="copyText"
              rows="10"
              type="textarea"
              placeholder="请输入内容"
              v-model="textareaValue"
              maxlength="1000"
              show-word-limit
            >
            </el-input>
            <el-button class="copy_button" @click="copy">复制代码</el-button>
          </div> -->
        </el-form>
      </div>
      <div style="
          display: flex;
          justify-content: center;
          padding: 0 20px;
          height: 50px;
          background: #fff;
          box-sizing: border-box;
          border-radius: 0 0 6px 6px;
        ">
        <el-button class="custom_button" @click="saveForm">保存</el-button>
        <el-button class="zc_btn_default" style="margin-left: 20px" @click="cancleForm">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import Sortable from "sortablejs";
import draggable from "vuedraggable";
import { copyObj } from "@/utils/copy";
import {
  getEventApi,
  addEventApi,
  editEventApi,
  getListNoGroupEventApi,
} from "@/api/sysmanage/manageEvent";
export default {
  components: {
    draggable,
  },
  data() {
    return {
      preValue: [], //上次所选值
      echoTag: true, //是否尚未回显过远程数据
      clickSetTimeout: "",
      isResouceShow: 0,
      selectedIds: [],
      dialogTitle: "新增事件",
      text: "",
      textareaValue: "",
      tableList: [],
      pageNum: 1,
      pageSize: 5,
      total: 0,
      tagList: [
        {
          value: "HTML",
          label: "HTML",
        },
        {
          value: "CSS",
          label: "CSS",
        },
        {
          value: "Web",
          label: "Web",
        },
      ],
      ruleFormTags: {
        eventType: "",
      },
      platformList: [
        { label: "IOS", value: "IOS" },
        { value: "ANDROID", label: "Android" },
        { label: "Web", value: "WEB" },
        { label: "小程序", value: "MINI_APP" },
        { label: "服务端", value: "SERVER" },
        { label: "Other", value: "OTHER" },
      ],
      DialogVisible: false,
      propertyList: [],
      ruleForm: {
        orderNum: 0,
        propertyIds: [],
        // status: "启用",
        groupName: "",
        unit: "",
        accuracy: "",
        channel: ["WEB"],
        triggerOpportunity: "",
        remark: "",
        displayName: "",
        name: "",
        isPreset: false,
        display: true,
        isAccept: true,
        tag: [],
        projectName: this.$store.getters.projectName,
      },
      rules: {
        displayName: [
          { required: true, message: "属性名称不能为空", trigger: "blur" },
        ],
        name: [
          { required: true, message: "事件英文名不能为空", trigger: "blur" },
        ],
        channel: [
          { required: true, message: "应用平台不能为空", trigger: "blur" },
        ],
        propertyIds: [
          {
            required: true,
            message: "关联自定义属性不能为空",
            trigger: "blur",
          },
        ],
        orderNum: [
          { required: true, message: "排序号不能为空", trigger: "blur" },
        ],
      },
      groupList: [],
      tagList: [],
      protoList: [],
      selectedValues: [],
      oldCheckIds: [], //记录上一次练级数据
    };
  },
  mounted() { },
  methods: {
    handleCheckboxChange(val) { },
    initSort(flag) {
      if (flag) {
        // 添加或删除进行重新排序
        this.$nextTick(() => {
          const rows = document.querySelectorAll(
            ".zcDrag .el-table__body tr.el-table__row"
          );
          rows.forEach((row, index) => {
            const cell = row.querySelector(".el-table__row .cell");
            cell.textContent = index + 1;
          });
        });
      } else {
        const tbody = document.querySelector(
          ".zcDrag .el-table__body-wrapper tbody"
        );
        const _this = this;
        Sortable.create(tbody, {
          ghostClass: "sortable-ghost", //拖拽样式
          chosenClass: "sortable-chosen", // 被选中项的css 类名
          dragClass: "sortable-drag", // 正在被拖拽中的css类名
          animation: 360, // 拖拽延时，效果更好看
          disabled: false, // 是否开启拖拽
          group: {
            // 是否开启跨表拖拽
            pull: false,
            put: false,
          },
          onEnd({ newIndex, oldIndex }) {
            const currRow = _this.tableList.splice(oldIndex, 1)[0];
            _this.tableList.splice(newIndex, 0, currRow);
            // 重新写入序号
            const rows = document.querySelectorAll(
              ".zcDrag .el-table__body tr.el-table__row"
            );
            rows.forEach((row, index) => {
              const cell = row.querySelector(".el-table__row .cell");
              cell.textContent = index + 1;
            });
            let abc = [];
            _this.tableList.map((item) => abc.push(item.propertyId));
            _this.selectedIds = abc;
          },
        });
      }
    },
    handleDemoEvent() {
      this.$bus.$emit("$demo_event");
    },
    handleChoice(e) {
      this.clickSetTimeout = setTimeout(() => {
        e.target.parentElement.previousElementSibling.click();
      }, 300);
    },
    protoTypeEvent(list) {
      this.propertyList = list;
    },

    subtract(num1, num2) {
      return Math.abs(num1 - num2) > 1;
    },

    diffArray(arr1, arr2) {
      return arr1.filter((item) => arr2.includes(item));
    },

    fileterCascader(val, flag) {
      if (val) {
        if (this.subtract(val.length, this.oldCheckIds.length)) {
          this.oldCheckIds = val;
        } else {
          if (
            this.oldCheckIds.length > 0 &&
            this.oldCheckIds.length < val.length
          ) {
            val.forEach((item) => {
              if (this.oldCheckIds.indexOf(item) == -1) {
                this.oldCheckIds.push(item);
              }
            });
          } else if (0 < val.length && this.oldCheckIds.length > val.length) {
            this.oldCheckIds.forEach((item, index) => {
              if (val.indexOf(item) == -1) {
                this.oldCheckIds.splice(index, 1);
              }
            });
          } else {
            this.oldCheckIds = JSON.parse(JSON.stringify(val));
          }
        }
        let mergeIds = copyObj(this.oldCheckIds);
        let newArray = [];
        if (mergeIds && mergeIds.length > 0) {
          this.selectedIds = mergeIds;
          mergeIds.map((item) => {
            this.propertyList.map((child) => {
              child.propertyList.map((subChild) => {
                if (item == subChild.normalPropertyId) {
                  subChild.propertyId = subChild.normalPropertyId;
                  newArray.push(subChild);
                }
              });
            });
          });
        }
        this.tableList = newArray;
        this.initSort(true);
      }
    },
    deletePrototype(row) {
      let propertyId = row.propertyId;
      this.ruleForm.propertyIds = this.ruleForm.propertyIds.filter(
        (item) => item !== propertyId
      );
      this.fileterCascader(this.ruleForm.propertyIds);
    },
    showShipTemplateTag() {
      this.$prompt(`请输入新的类型`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        customClass: "reset-message-box",
        inputValidator: (value) => {
          //非空验证
          if (!value) {
            return "请输入内容";
          }
        },
      })
        .then(({ value }) => {
          this.tagList.push({
            value: value,
            label: value,
          });
          this.ruleForm.tag = [];
          this.ruleForm.tag.push(value);
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "取消输入",
          });
        });
    },
    visibleChangeTag(visible, refName) {
      this.$nextTick(() => {
        if (visible) {
          const ref = this.$refs[refName];
          let popper = ref.$refs.popper;
          if (popper.$el) popper = popper.$el;
          if (
            !Array.from(popper.children).some(
              (v) => v.className === "el-template-menu__list"
            )
          ) {
            const el = document.createElement("ul");
            el.className = "el-template-menu__list";
            el.style =
              "border-bottom:2px solid rgb(219 225 241); padding:0; color:rgb(64 158 255);font-size: 13px;margin: 0px;text-align: center; ";
            el.innerHTML = `<li class="el-cascader-node text-center" style="height:36px;line-height: 36px;">
            <span class="el-cascader-node__label"><i class="font-blue el-icon-plus"></i>新增类型</span>
            </li>`;
            if (this.isUp) {
              popper.insertBefore(el, popper.children[0]);
            } else {
              popper.appendChild(el);
            }
            el.onclick = () => {
              this.showShipTemplateTag(null, false);
            };
          }
        }
      });
    },
    showShipTemplate() {
      this.$prompt(`请输入新的类型`, "提示", {
        cancelButtonText: "取消",
        confirmButtonText: "确定",
        customClass: "reset-message-box",
        inputValidator: (value) => {
          //非空验证
          if (!value) {
            return "请输入内容";
          }
        },
      })
        .then(({ value }) => {
          this.ruleForm.groupName = value;
          this.groupList.push({
            value: value,
            label: value,
          });
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "取消输入",
          });
        });
    },
    visibleChange(visible, refName) {
      this.$nextTick(() => {
        if (visible) {
          const ref = this.$refs[refName];
          let popper = ref.$refs.popper;
          if (popper.$el) popper = popper.$el;
          if (
            !Array.from(popper.children).some(
              (v) => v.className === "el-template-menu__list"
            )
          ) {
            const el = document.createElement("ul");
            el.className = "el-template-menu__list";
            el.style =
              "border-bottom:2px solid rgb(219 225 241); padding:0; color:rgb(64 158 255);font-size: 13px;margin: 0px;text-align: center; ";
            el.innerHTML = `<li class="el-cascader-node text-center" style="height:36px;line-height: 36px;">
            <span class="el-cascader-node__label"><i class="font-blue el-icon-plus"></i>新增类型</span>
            </li>`;
            if (this.isUp) {
              popper.insertBefore(el, popper.children[0]);
            } else {
              popper.appendChild(el);
            }
            el.onclick = () => {
              this.showShipTemplate(null, false);
            };
          }
        }
      });
    },
    copy() {
      if (this.textareaValue) {
        let copyCon = document.getElementById("copyText");
        copyCon.select(); // 选中文本
        document.execCommand("copy"); // 执行浏览器复制命令
        this.$message.success("复制成功！");
      } else {
        this.$message.error("请输入内容");
      }
    },
    openDialog(title, filerList, data) {
      this.DialogVisible = true;
      if (this.$refs.ruleForm) {
        this.$refs.ruleForm.resetFields();
      }
      this.groupList = copyObj(filerList[0]).filter(
        (item) => item.label != "全部"
      );
      this.tagList = copyObj(filerList[1]).filter(
        (item) => item.label != "全部"
      );
      this.dialogTitle = title;

      if (title == "修改事件") {
        this.ruleForm = copyObj(data);
        if (data.channel) {
          if (data.channel && typeof data.channel === "string") {
            if (data.channel.indexOf("/") !== -1) {
              this.ruleForm.channel = data.channel.split("/");
            } else {
              this.ruleForm.channel = data.channel.split(",");
            }
          }
        } else {
          this.ruleForm.channel = [];
        }
        this.ruleForm.channel = this.ruleForm.channel.filter(
          (item) => item != "Web"
        );
        this.detaiApiEvent(data.metaEventId);
      } else {
        // 新增事件
        this.reset();
      }

      this.tableList = [];
      this.$nextTick(() => {
        this.initSort();
      });
    },
    saveForm() {
      if (window.globalConfig.is_clklog_demo_environment) {
        return this.handleDemoEvent();
      }
      this.$refs["ruleForm"].validate((valid) => {
        if (valid) {
          this.ruleForm.propertyIds = this.selectedIds;
          if (!this.ruleForm.tag) {
            this.ruleForm.tag = [];
          }
          if (this.dialogTitle == "修改事件") {
            //编辑事件
            // this.ruleForm.channel = this.ruleForm.channel.filter(
            //   (item) => item != "WEB"
            // );
            if (typeof this.ruleForm.channel != "string") {
              this.ruleForm.channel = this.ruleForm.channel
                .toString()
                .replace(/,/g, "/");
            } else {
              this.ruleForm.channel = this.ruleForm.channel.replace(/,/g, "/");
            }
            editEventApi(this.ruleForm).then(() => {
              this.$message({
                message: "修改成功",
                type: "success",
              });
              this.pageNum = 1;
              this.DialogVisible = false;
              this.$emit("refreshTableList");
            });
          } else {
            // 新增事件
            if (typeof this.ruleForm.channel != "string") {
              this.ruleForm.channel = this.ruleForm.channel
                .toString()
                .replace(/,/g, "/");
            } else {
              this.ruleForm.channel = this.ruleForm.channel.replace(/,/g, "/");
            }
            addEventApi(this.ruleForm).then((res) => {
              if (res.code == 200) {
                this.$message({
                  message: "保存成功",
                  type: "success",
                  duration: 1000,
                });
                this.DialogVisible = false;
                this.pageNum = 1;
                this.$emit("refreshTableList");
              } else {
                this.$message({
                  message: "保存失败",
                  type: "error",
                  duration: 1000,
                });
              }
            });
          }
        } else {
        }
      });
    },
    cancleForm() {
      this.DialogVisible = false;
      this.reset();
    },

    detaiApiEvent(id) {
      getEventApi({ metaEventId: id }).then((res) => {
        if (res.code == 200) {
          this.tableList = [];
          this.$nextTick(() => {
            if (
              res.data &&
              res.data.eventPropertyExtendList &&
              res.data.eventPropertyExtendList.length > 0
            ) {
              this.tableList = res.data.eventPropertyExtendList || [];
              let properid = [];
              this.tableList.map((item) => {
                properid.push(item.propertyId);
              });
              let news = [];
              let newArray = [];
              this.selectedIds = properid;

              for (let i = 0; i < this.tableList.length; i++) {
                newArray.push(this.tableList[i].propertyId);
              }
              this.oldCheckIds = copyObj(newArray);
              this.$set(this.ruleForm, "propertyIds", newArray);
            } else {
              this.ruleForm.propertyIds = [];
            }
          });
        }
      });
    },
    reset() {
      this.ruleForm = {
        orderNum: 0,
        propertyIds: "",
        // status: "启用",
        groupName: "",
        unit: "",
        accuracy: "",
        channel: ["WEB"],
        triggerOpportunity: "",
        remark: "",
        displayName: "",
        name: "",
        isAccept: true,
        isPreset: false,
        display: true,
        tag: [],
        projectName: this.$store.getters.projectName,
      };
    },
  },
};
</script>
<style>
.el-cascader-node__label {
  margin-left: 10px;
}

/* 这个样式针对IE有用，不考虑IE的可以不用管*/
.el-cascader-panel .el-cascader-node__postfix {
  top: 10px;
}

.el-scrollbar__wrap {
  overflow: initial !important;
  overflow-y: auto !important;
}

.el-cascader-menu {
  min-width: 300px !important;
}
</style>

<style lang="scss" scoped>
/* 被选中项的css 类名 */
.sortable-chosen {
  background-color: #7aa4e0 !important;
}

.sortable-drag {
  background-color: #7aa4e0 !important;
}

.sortable-ghost {
  opacity: 0.4;
  box-shadow: 10px 0px 12px 0 rgba(0, 0, 0, 0.7);
}

::v-deep {
  .el-table--enable-row-transition .el-table__body td {
    cursor: move;
  }

  .el-cascader-panel {
    height: 315px;
    border-radius: 4px;
  }

  .el-scrollbar__wrap {
    overflow: initial !important;
  }

  .el-dialog {
    border-radius: 6px;
  }

  .el-dialog__body {
    padding: 30px 50px;
  }

  .el-dialog__title {
    font-size: 15px;
    font-weight: 600;
    line-height: 25px;
    color: #4d4d4d;
  }

  .el-form-item__label {
    font-size: 15px;
    font-weight: 500;
    color: #4d4d4d;
  }

  /* 禁用状态下的选中项样式 */
  .custom-checkbox-group {
    .el-checkbox-button.is-checked .el-checkbox-button__inner {
      background-color: #F2F6FC;
      color: #C0C4CC;
    }
  }
}



.zc_delete:hover {
  color: #6ba3ed;
}

.zc_delete {
  display: flex;
  justify-content: center;
  cursor: pointer;
  color: #2c7be5;
}

.ad-h1 {
  margin: 50px 0 30px 0;
  font-size: 15px;
  font-weight: 500;
  color: #4d4d4d;
}

.copy_button {
  height: 30px;
  color: #194580;
  font-size: 13px;
  background-color: #fff;
  margin-top: 20px;
  margin-bottom: 20px;
}

.add_prototype {
  .custom_button {
    height: 30px;
    color: #fff;
    font-size: 13px;
    background-color: #2c7be5;
  }

  .gp-item-title {
    font-size: 15px;
    font-weight: 500;
    color: #4d4d4d;
  }
}
</style>
