<template>
  <div>
    <fiterbar
      ByGrop
      ByTag
      ByDataType
      BySearchWord
      ByCommon
      @setFilterBarParams="setFilterBarParams"
      ref="prototypeBar"
    ></fiterbar>
    <div class="public-block">
      <div
        v-loading="loadingRefresh"
        class="block_online block-main public-hoverItem"
      >
        <div class="public-tableHead">事件属性</div>
        <div
          style="
            display: flex;
            margin-bottom: 20px;
            justify-content: space-between;
          "
        >
          <el-button class="zc_btn_default" @click="batchDelete()"
            >批量删除</el-button
          >
          <div style="display: flex">
            <el-button
              class="zc_btn_default"
              @click="handleAddPrototype"
              icon="el-icon-plus"
              >新增属性</el-button
            >
            <el-button
              class="zc_btn_default"
              icon="el-icon-plus"
              @click="uploadDialog"
              >事件属性批量上传</el-button
            >
          </div>
        </div>

        <el-table
          :data="tableList"
          class="public-radius"
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe ',
          }"
          :cell-style="tableHeaderColor"
          @selection-change="handleSelectionChange"
          style="width: 100%; min-height: 400px"
          @sort-change="sortChange($event)"
          border
        >
          <el-table-column type="selection" fixed width="40"> </el-table-column>
          <el-table-column type="index" fixed label="序号" width="50px">
            <template slot-scope="scope">
              <div>
                <span v-text="getIndex(scope.$index)"></span>
              </div>
            </template>
          </el-table-column>
          <el-table-column
            width="200"
            prop="displayName"
            sortable="custom"
            fixed
            label="属性显示名"
          >
            <template slot-scope="{ row }">
              {{ row.displayName }}
            </template>
          </el-table-column>
          <el-table-column
            width="200"
            fixed
            sortable="custom"
            prop="name"
            label="属性英文名"
          />
          <el-table-column
            sortable="custom"
            prop="groupName"
            label="属性分组"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            prop="display"
            label="显示状态"
            sortable="custom"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="{ row }">
              {{ row.display | isNoFilterShow }}
            </template>
          </el-table-column>
          <el-table-column
            sortable="custom"
            prop="dataType"
            label="数据类型"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="{ row }">
              {{ row.dataType | filterText }}
            </template>
          </el-table-column>
          <el-table-column
            sortable="custom"
            prop="unit"
            label="单位/格式"
            :show-overflow-tooltip="true"
          />
          <el-table-column prop="isPreset" sortable="custom" label="预置属性">
            <template slot-scope="{ row }">
              {{ row.isPreset | isNoFilter }}
            </template>
          </el-table-column>
          <!-- 增加公共判断 -->
          <el-table-column prop="isCommon" sortable="custom" label="公共属性">
            <template slot-scope="{ row }">
              {{ filterIsCommon(row) }}
            </template>
          </el-table-column>
          <!-- <el-table-column
            label="标签"
            sortable="custom"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="{ row }">{{
              row.tag ? row.tag.toString() : ""
            }}</template>
          </el-table-column> -->
          <el-table-column
            sortable="custom"
            prop="remark"
            align="left"
            label="属性值或示例说明"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            sortable="custom"
            prop="orderNum"
            label="排序号"
            width="100px"
          >
            <template slot-scope="{ row }">
              {{ row.orderNum || "0" }}
            </template>
          </el-table-column>
          <el-table-column
            sortable="custom"
            prop="createTime"
            :show-overflow-tooltip="true"
            label="创建时间"
          ></el-table-column>
          <el-table-column
            prop="updateTime"
            sortable="custom"
            label="修改时间"
            :show-overflow-tooltip="true"
          >
            <template slot-scope="{ row }">
              {{ row.updateTime || "--" }}
            </template>
          </el-table-column>

          <el-table-column
            prop="creator"
            sortable="custom"
            label="创建人"
            :show-overflow-tooltip="true"
          />
          <el-table-column
            prop="pv"
            fixed="right"
            label="操作"
            align="left"
            width="130"
          >
            <template slot-scope="scope">
              <div style="display: flex; justify-content: center">
                <i
                  class="el-icon-edit edit_btn"
                  @click="handleUpdate(scope.row)"
                ></i>
                <i
                  class="el-icon-delete delete_btn"
                  @click="handleDelete(scope.row)"
                ></i>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <div class="block">
          <el-pagination
            next-text="下一页"
            :current-page.sync="pageNum"
            :page-sizes="[10, 20, 30, 40]"
            :page-size="pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </div>

    <el-dialog
      :visible.sync="DialogVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="800px"
      :title="tableHeader"
      class="add_prototype"
    >
      <div
        style="
          overflow: auto;
          background: #fff;
          padding: 20px 20px;
          border-radius: 6px;
        "
      >
        <el-form
          :model="ruleForm"
          :rules="rules"
          ref="ruleForm"
          label-width="120px"
          class="demo-ruleForm"
        >
          <div v-if="tableHeader == '新增事件属性'">
            <el-form-item label="属性显示名" prop="displayName">
              <el-input
                v-model="ruleForm.displayName"
                placeholder="请输入属性名称"
                style="font-size: 12px"
              ></el-input>
            </el-form-item>
            <el-form-item label="属性英文名" prop="name">
              <el-input
                :disabled="tableHeader != '新增事件属性'"
                v-model="ruleForm.name"
                style="font-size: 12px"
                placeholder="只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾"
              ></el-input>
            </el-form-item>
          </div>
          <div v-else>
            <el-form-item label="属性英文名" prop="name">
              <el-input
                :disabled="tableHeader != '新增事件属性'"
                v-model="ruleForm.name"
                style="font-size: 12px"
                placeholder="只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾"
              ></el-input>
            </el-form-item>
            <el-form-item label="属性显示名" prop="displayName">
              <el-input
                v-model="ruleForm.displayName"
                placeholder="请输入属性名称"
                style="font-size: 12px"
              ></el-input>
            </el-form-item>
          </div>

          <el-form-item label="属性事例或说明">
            <el-input
              v-model="ruleForm.remark"
              style="font-size: 12px"
              placeholder="属性事例或说明"
            ></el-input>
          </el-form-item>
          <el-form-item label="属性值类型">
            <div style="display: flex; justify-content: space-between">
              <el-radio-group
                v-model="ruleForm.dataType"
                @change="dataTypeEvent"
                 :disabled="tableHeader != '新增事件属性'"
              >
                <el-radio-button label="STRING">文本</el-radio-button>
                <el-radio-button label="NUMBER">数值</el-radio-button>
                <el-radio-button label="DATETIME">时间</el-radio-button>
                <el-radio-button label="BOOL">是非</el-radio-button>
                <el-radio-button label="LIST">LIST</el-radio-button>
              </el-radio-group>
            </div>
          </el-form-item>
          <el-form-item label="单位" v-if="inflag">
            <div style="display: flex">
              <el-input
                v-model="ruleForm.unit"
                style="font-size: 12px; width: 100px"
                placeholder="请输入单位"
              ></el-input>
              <div style="display: flex" v-if="inflag">
                <div class="gp-item-title" style="margin: 0 15px">精度</div>
                <el-select
                  v-model="ruleForm.precisions"
                  placeholder="请选择"
                  style="width: 100px; font-size: 12px"
                >
                  <el-option
                    v-for="item in intList"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  >
                  </el-option>
                </el-select>
              </div>
            </div>
          </el-form-item>
          <!-- 新增预制和公共 -->

          <el-form-item label="是否预置	">
            <div>
              <!-- <el-radio-group v-model="ruleForm.isPreset">
              <el-radio-button :label="true">是</el-radio-button>
              <el-radio-button :label="false">否</el-radio-button>
            </el-radio-group> -->
              <el-radio-group
                v-model="ruleForm.isPreset"
                @change="checkIsPreset"
              >
                <el-radio :label="true">是</el-radio>
                <el-radio :label="false">否</el-radio>
              </el-radio-group>
            </div>
          </el-form-item>
          <el-form-item :label="isCommonLable">
            <div>
              <!-- v-model="ruleForm.isCommon" -->
              <el-radio-group v-model="ruleForm.isCommon">
                <el-radio :label="true">是</el-radio>
                <el-radio :label="false">否</el-radio>
              </el-radio-group>
            </div>
          </el-form-item>

          <el-form-item label="显示状态">
            <el-radio-group v-model="ruleForm.display">
              <el-radio :label="true">显示</el-radio>
              <el-radio :label="false">隐藏</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="属性分组">
            <!-- <el-input
            v-model="ruleForm.groupName"
            style="font-size: 12px"
            placeholder="必填"
          ></el-input> -->
            <el-select
              v-model="ruleForm.groupName"
              placeholder="请选择"
              style="width: 100%"
              ref="template"
              clearable
              @visible-change="(v) => visibleChange(v, 'template')"
            >
              <el-option
                v-for="item in groupList"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
                {{ item.label }}
                <div
                  class="flag"
                  @click="showShipTemplate(item.code, true)"
                ></div>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="排序号" prop="orderNum">
            <el-input
              v-model="ruleForm.orderNum"
              style="font-size: 12px"
              placeholder="必填"
            ></el-input>
          </el-form-item>
          <!-- <el-form-item label="标签">
          <el-select
            v-model="ruleForm.tag"
            placeholder="请选择"
            style="width: 100%"
            multiple
            ref="templateTag"
            clearable
            @visible-change="(v) => visibleChangeTag(v, 'templateTag')"
          >
            <el-option
              v-for="item in tagList"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            >
              {{ item.label }}
              <div
                class="flag"
                @click="showShipTemplateTag(item.code, true)"
              ></div>
            </el-option>
          </el-select>
        </el-form-item> -->
          <div style="display: flex; justify-content: center; margin: 30px 0">
            <!-- <el-button class="custom_button" @click="handleDemoEvent">保存</el-button> -->
            <el-button class="custom_button" @click="saveForm">保存</el-button>
            <el-button
              class="zc_btn_default"
              style="margin-left: 20px"
              @click="cancleForm"
              >取消</el-button
            >
          </div>
        </el-form>
      </div>
    </el-dialog>
    <upload-dialog
      @refreshTableList="refreshTableList"
      ref="uploadDialog"
    ></upload-dialog>
  </div>
</template>

<script>
import upload_dialog_tip from "@/views/meteData/components/upload_dialog_tip.vue";
import fiterbar from "../components/fiterbar.vue";
import uploadDialog from "./components/uploadDialog";
import {
  getPageListApi,
  addApi,
  deleteApi,
  editApi,
  getApi,
} from "@/api/sysmanage/manageAttribute";
import { copyObj } from "@/utils/copy";

export default {
  components: {
    fiterbar,
    uploadDialog,
  },
  data() {
    return {
      isCommonLable: "是否公共",
      inflag: false,
      tableHeader: "新增属性",
      filterBarParams: {},
      ruleForm: {
        display: true,
        groupName: "",
        unit: "",
        precisions: 0,
        dataType: "STRING",
        remark: "",
        displayName: "",
        name: "",
        type: "事件",
        tag: [],
        orderNum: 0,
        isPreset: false,
        projectName: this.$store.getters.projectName,
        isCommon: false,
      },
      intList: [
        {
          value: 0,
          label: "整数",
        },
        {
          value: 1,
          label: "小数点后1位",
        },
        {
          value: 2,
          label: "小数点后2位",
        },
        {
          value: 3,
          label: "小数点后3位",
        },
        {
          value: 4,
          label: "小数点后4位",
        },
        {
          value: 5,
          label: "小数点后5位",
        },
        {
          value: 6,
          label: "小数点后6位",
        },
        {
          value: 7,
          label: "小数点后7位",
        },
      ],
      rules: {
        displayName: [
          { required: true, message: "属性名称不能为空", trigger: "blur" },
        ],
        name: [{ required: true, message: "标识符不能为空", trigger: "blur" }],
        orderNum: [
          { required: true, message: "排序号不能为空", trigger: "blur" },
        ],
      },
      loadingRefresh: false,
      tableList: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      DialogVisible: false,
      groupList: [],
      tagList: [],
      normalPropertyIds: "",
      current: {
        sortName: null,
        sortOrder: null,
      },
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
    commonParams() {
      const { projectName } = this;
      return Object.assign({ projectName }, this.filterBarParams);
    },
  },
  watch: {
    commonParams(val) {
      this.pageNum = 1;
      this.protoTypeApiEvent();
    },
  },
  methods: {
    filterIsCommon(row) {
      if (!row.isPreset && row.isCommon) {
        return "是";
      } else {
        return "否";
      }
    },
    checkIsPreset(val) {
      this.filterIsPreset(val);
    },
    filterIsPreset(val) {
      if (val) {
        this.isCommonLable = "是否通用预置";
      } else {
        this.isCommonLable = "是否公共";
      }
    },
    uploadDialog() {
      this.$refs.uploadDialog.openDialogEvent("user");
    },
    refreshTableList(val) {
      this.pageNum = 1;
      this.protoTypeApiEvent();
    },
    handleDemoEvent() {
      this.$bus.$emit("$demo_event");
    },
    batchImport() {},
    sortChange(e) {
      if (e.order && e.order == "ascending") {
        this.current.sortName = e.prop;
        this.current.sortOrder = "asc";
      } else if (e.order && e.order == "descending") {
        this.current.sortName = e.prop;
        this.current.sortOrder = "desc";
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
      }
      this.protoTypeApiEvent(this.commonParams);
    },
    handleSelectionChange(val) {
      let metaEventIdArray = [];
      val.map((item) => {
        metaEventIdArray.push(item.normalPropertyId);
      });
      this.normalPropertyIds = metaEventIdArray.toString();
    },
    batchDelete() {
      if (window.globalConfig.is_clklog_demo_environment) {
        return this.handleDemoEvent();
      }
      if (!this.normalPropertyIds) {
        this.$message({ message: "请选择需要删除的内容", type: "error" });
        return;
      }
      this.deleteTableApi();
    },
    handleDelete(val) {
      if (window.globalConfig.is_clklog_demo_environment) {
        return this.handleDemoEvent();
      }
      this.normalPropertyIds = val.normalPropertyId;
      this.deleteTableApi();
    },
    deleteTableApi() {
      let _that = this;
      this.$confirm("是否确认删除？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        cancelButtonClass: "custom-cancel-button",
        type: "warning",
      })
        .then(function () {
          return deleteApi({ normalPropertyIds: _that.normalPropertyIds });
        })
        .then(() => {
          this.pageNum = 1;
          this.protoTypeApiEvent();
          this.normalPropertyIds = "";
          this.$message({ message: "删除成功", type: "success" });
        })
        .catch(() => {});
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
            <span class="el-cascader-node__label"><i class="font-blue el-icon-plus"></i>新增标签</span>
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
            <span class="el-cascader-node__label"><i class="font-blue el-icon-plus"></i>新增分组</span>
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
    dataTypeEvent() {
      this.intRefresh();
    },
    setFilterBarParams(val, filerList) {
      this.groupList = copyObj(filerList[0]).filter(
        (item) => item.label != "全部"
      );
      this.tagList = copyObj(filerList[1]).filter(
        (item) => item.label != "全部"
      );
      this.filterBarParams = copyObj(val);
    },
    protoTypeApiEvent() {
      let params = copyObj(this.commonParams);
      params.pageNum = this.pageNum;
      params.pageSize = this.pageSize;
      params.type = this.ruleForm.type;
      params.sortName = this.current.sortName;
      params.sortOrder = this.current.sortOrder;
      this.loadingRefresh = true;
      getPageListApi(params)
        .then((res) => {
          if (res.code == 200) {
            this.loadingRefresh = false;
            this.tableList = res.data.rows;
            this.total = res.data.total;
          }
        })
        .catch(() => {
          this.loadingRefresh = false;
        });
    },
    saveForm() {
      if (window.globalConfig.is_clklog_demo_environment) {
        return this.handleDemoEvent();
      }
      this.$refs["ruleForm"].validate((valid) => {
        if (valid) {
          if (this.ruleForm.orderNum) {
            this.ruleForm.orderNum = Number(this.ruleForm.orderNum);
          }
          if (this.tableHeader == "新增事件属性") {
            addApi(this.ruleForm).then((res) => {
              if (res.code == 200) {
                this.$message({
                  message: "保存成功",
                  type: "success",
                  duration: 1000,
                });
                this.DialogVisible = false;
                this.pageNum = 1;
                this.protoTypeApiEvent();
              } else {
                this.$message({
                  message: "保存失败",
                  type: "error",
                  duration: 1000,
                });
              }
            });
          } else {
            if (!this.ruleForm.tag) {
              this.ruleForm.tag = [];
            }
            editApi(this.ruleForm).then(() => {
              this.$message({
                message: "修改成功",
                type: "success",
              });
              this.pageNum = 1;
              this.DialogVisible = false;
              this.protoTypeApiEvent();
            });
          }
        } else {
          // 空值
        }
      });
    },
    cancleForm() {
      this.DialogVisible = false;
    },
    handleAddPrototype() {
      this.tableHeader = "新增事件属性";
      this.reset();
      this.intRefresh();
      this.DialogVisible = true;
      if (this.$refs.ruleForm) {
        this.$refs.ruleForm.resetFields();
      }
    },
    intRefresh(val) {
      if (this.ruleForm.dataType == "NUMBER") {
        if (!this.ruleForm.precisions) {
          this.ruleForm.precisions = 0;
        }
        this.inflag = true;
      } else {
        this.inflag = false;
        this.ruleForm.precisions = "";
      }
      if (this.ruleForm.dataType == "string") {
        this.ruleForm.dataType = "STRING";
      }
      if (!this.ruleForm.isPreset) {
        this.ruleForm.isPreset = false;
      }
      if (!this.ruleForm.isCommon) {
        this.ruleForm.isCommon = false;
      }
    },
    // 是否预
    handleUpdate(val) {
      this.tableHeader = "修改事件属性";
      if (this.$refs.ruleForm) {
        this.$refs.ruleForm.resetFields();
      }
      this.DialogVisible = true;
      this.getApiEvent(val.normalPropertyId);
    },
    getApiEvent(normalPropertyId) {
      getApi({ normalPropertyId: normalPropertyId }).then((res) => {
        if (!res.data.isCommon) {
          res.data.isCommon = "";
        }
        this.ruleForm = copyObj(res.data) || {};
        this.filterIsPreset(res.data.isPreset);
        this.intRefresh();
      });
    },
    getIndex($index) {
      return (this.pageNum - 1) * this.pageSize + $index + 1;
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (
        columnIndex == 2 ||
        columnIndex == 3 ||
        columnIndex == 10 ||
        columnIndex == 12
      ) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },

    handleSizeChange(val) {
      this.pageSize = val;
      this.protoTypeApiEvent();
    },
    handleCurrentChange(val) {
      this.pageNum = val;
      this.protoTypeApiEvent();
    },
    reset() {
      this.ruleForm = {
        display: true,
        groupName: "",
        unit: "",
        precisions: 0,
        dataType: "STRING",
        remark: "",
        displayName: "",
        name: "",
        type: "事件",
        tag: [],
        orderNum: 0,
        isPreset: false,
        projectName: this.$store.getters.projectName,
        isCommon: false,
      };
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .reset-message-box .el-message-box__btns button:nth-child(2) {
    margin-left: 50px !important;
  }

  @import "~@/styles/components/el-pagination.scss";
  .custom_button.el-button--medium {
    padding: 0 20px;
  }
  .el-dialog {
    border-radius: 6px;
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
  .el-form-item__label {
    font-size: 15px;
    font-weight: 500;
    color: #4d4d4d;
  }
}
//dialog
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
.public-block {
  .block_online {
    width: 100%;
    justify-content: space-between;
    min-height: 700px;
  }
}
</style>
