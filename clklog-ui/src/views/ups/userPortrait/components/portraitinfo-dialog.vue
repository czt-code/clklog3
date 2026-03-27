<template>
  <div>
    <el-dialog
      style="z-index: 1000"
      :visible.sync="dialogVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="1100px"
      class="prototype_dialog"
      :title="portraitEditId ? '编辑画像信息' : '添加画像信息'"
      top="4vh"
    >
      <div
        style="
          background: #fff;
          border-radius: 6px;
          min-height: 460px;
          padding: 25px;
          box-sizing: border-box;
        "
      >
        <div class="public-firstHead">选择画像信息类型</div>

        <div
          style="
            display: flex;
            margin-top: 20px;
            justify-content: space-between;
          "
        >
          <div
            class="tagsItem public-hoverItem"
            @click="createTagType(1)"
            :style="tabChecked == 1 ? 'border: 1px solid #2c7be5' : ''"
          >
            <div class="title">
              用户属性分布
              <i
                v-if="tabChecked == 1"
                class="el-icon-check"
                style="color: #2c7be5"
              ></i>
            </div>
            <div class="content">
              举例：用户属性选择「性别」，则可以分析画像人群中“男”、“女”的比例
            </div>
          </div>

          <div
            class="tagsItem public-hoverItem"
            :style="tabChecked == 2 ? 'border: 1px solid #2c7be5' : ''"
            @click="createTagType(2)"
          >
            <div class="title">
              用户行为分布
              <i
                v-if="tabChecked == 2"
                class="el-icon-check"
                style="color: #2c7be5"
              ></i>
            </div>
            <div class="content">
              举例：可以分析画像人群「在双十一期间，支付订单总次数」的人数分布
            </div>
          </div>
        </div>

        <div class="public-firstHead" style="margin: 25px 0">设置画像信息</div>
        <div class="rules_block">
          <p style="margin-top: 15px">画像内容</p>
          <!-- 新增 -->
          <behaviorRules
            v-show="tabChecked == 2"
            ref="behaviorRulesRef"
            :pointProtoList="pointProtoList"
            :cascaderList="cascaderList"
            :pointTypeList="pointTypeList"
            :propertyList="propertyList"
          ></behaviorRules>
          <div v-show="tabChecked == 1">
            <treeSelect
              ref="treeSelectRef"
              :pointProtoList="pointProtoList"
              :pointTypeList="pointTypeList"
              :propertyList="propertyList"
              style="margin-top: 10px"
            ></treeSelect>
          </div>
        </div>

        <div style="display: flex; justify-content: right; margin-top: 60px">
          <el-button class="zc_btn" @click="handleSave">保存</el-button>
          <el-button class="zc_btn_default" @click="handleCancle"
            >取消</el-button
          >
          <el-button
            v-if="isDebug"
            class="zc_btn_default"
            @click="handleSave('打印')"
            >打印</el-button
          >
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  getGroupedPropertiesApi,
  getListNoGroupEventApi,
  getCommonPropertyListApi,
} from "@/api/sysmanage/manageEvent";
import { addportrait, editportrait } from "@/api/upsapi/groupportrait";
import { getlistpage } from "@/api/upsapi/usergroup";
import { getTreeList } from "@/api/upsapi/categorymanage";
import behaviorRules from "./behaviorRules.vue";
import treeSelect from "./tree-select.vue";
import { copyObj } from "@/utils/copy";
import { cascaderList } from "@/utils/modelOptions/custom";
import { mergeCommonPropertiesToEvents } from '@/utils/mergeEventProperties';
export default {
  components: {
    behaviorRules,
    treeSelect,
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  mounted() {
    // 初始调用
    this.getTreeListApi();
    this.getPrototype();
  },
  data() {
    return {
      isDebug: window.globalConfig.isDebug,
      radioOptions: [
        { label: "事件属性", value: "event_property" },
        { label: "用户属性", value: "user_property" },
        { label: "用户分群", value: "user_group" },
        { label: "用户标签", value: "user_tag" },
      ],
      pointTypeList: {
        //全部属性
        //用户/事件/分群
        userProtoList: [],
        eventProtoList: [],
        userGroupList: [],
      },
      pointProtoList: [], //全部指标
      propertyList: {
        //公用属性
        commonPropertySum: [], //共用事件属性
        userProperties: [], //共用用户属性
        userGroupList: [], //用户分群
        userTagList: [], //用户标签
      },
      tabChecked: 1,
      portraitName: "", //画像名称
      dialogVisible: false,
      handleCreateMet: false,
      //日历
      cascaderList: cascaderList,
      portraitEditId: "", //画像信息编辑id
      userGroupList: [],
      portrait_Id: [],
      portraitInfoList: [],
    };
  },
  methods: {
    getTreeListApi() {
      getTreeList({ projectName: this.projectName }).then((response) => {
        if (response.data) {
          const transform = (arr) => {
            return arr.map((item) => {
              let newItem = {
                name: item.tableName ? item.tableName : item.id, // 把 id 改为 name
                displayName: item.displayName,
                tableName: item.tableName,
                dataType: item.valueType,
              };
              if (!item.tag && item.children) {
                newItem.children = transform(item.children);
              }
              return newItem;
            });
          };
          // 转换结果
          let result = transform(response.data);
          this.propertyList.userTagList = result;

          this.userGroupInit();
        }
      });
    },
    userGroupInit() {
      let params = {
        pageSize: 100,
        pageIndex: 1,
        projectName: this.projectName,
        updateType: "",
        status: "",
        endMatchTime: "",
        createType: "",
        search: "",
      };
      getlistpage(params).then((res) => {
        if (res.code == 200) {
          this.propertyList.userGroupList = res.data.rows;
          // 设置渲染名
          this.propertyList.userGroupList.map((item) => {
            item.displayName = item.displayName;
          });
          this.getCommonPropertyList();
          this.getListEventPrototype("事件"); //获取指标属性
        }
      });
    },

    openDialog(updateItem, portraitInfoList) {
      this.portraitInfoList = portraitInfoList || [];
      this.dialogVisible = true;
      if (updateItem) {
        this.portraitName = updateItem.name;
        this.portraitEditId = updateItem.id;
        // 编辑
        if (updateItem.type == "用户行为分布") {
          this.tabChecked = 2;
          this.$nextTick(() => {
            this.$refs.behaviorRulesRef.editPortraitEvent(updateItem);
          });
        } else {
          this.tabChecked = 1;
          this.$nextTick(() => {
            this.$refs.treeSelectRef.editPortraitEvent(updateItem);
          });
        }
      } else {
        this.portraitEditId = "";
        // 新增-- 清空历史值
        this.portraitName = "";
        this.$nextTick(() => {
          if (this.tabChecked == 1) {
            this.$refs.treeSelectRef.editPortraitEvent();
          } else {
            this.$refs.behaviorRulesRef.editPortraitEvent();
          }
        });
      }
    },
    handleSave(flag) {
      // 清空历史画像ID
      // console.log(this.portraitInfoList.length, "个数");
      // if (this.portraitInfoList.length > 3)
      //   return this.$message.error("画像信息个数目前只支持添加10个");

      this.portrait_Id = [];
      let query = this.$route.query;
      let JosnItem, typeName;
      if (this.tabChecked == 1) {
        JosnItem = copyObj(this.$refs.treeSelectRef.modelObject);
        typeName = "标签属性分布";
      } else {
        JosnItem = copyObj(this.$refs.behaviorRulesRef.modelObject.behavior);
        typeName = "用户行为分布";
        if (JosnItem.measures.length > 0) {
          console.log("执行了", JosnItem);

          JosnItem.measures[0].echoObj.cascaderList =
            copyObj(this.$refs.behaviorRulesRef._props.cascaderList) || [];
        }
      }
      if (flag == "打印") return console.log(JosnItem, typeName + "-规则");

      if (JosnItem.measures.length > 0) {
        let params = {
          id: query.id,
          type: typeName,
          name: this.portraitName || true, //和标签规则区分
          formula: JosnItem,
        };
        if (this.portraitEditId) {
          // 编辑
          params.id = this.portraitEditId;
          params.formula = JSON.stringify(JosnItem);
          editportrait(params)
            .then((res) => {
              let portrait_update = {
                type: "edit",
                id: [params.id],
              };
              this.$emit("updatePortraitInfoAPi", portrait_update);
              this.dialogVisible = false;
            })
            .catch((err) => {
              console.log(err, "报错信息");
            });
        } else {
          // 批量新增
          this.multipleIssue(JosnItem.measures, params, "新增");
        }
      } else {
        this.$message.error("请添加画像内容");
      }
    },
    // 批量下发
    multipleIssue(arr, params, method) {
      var that = this;
      function callPromise(item) {
        return new Promise((resolve, reject) => {
          let newParams = copyObj(params);
          if (method == "新增") {
            newParams.formula.measures = [item];
            newParams.formula = JSON.stringify(newParams.formula);
            addportrait(newParams)
              .then((res) => {
                if (res.code == 200) {
                  that.portrait_Id.push(res.data.id);
                  resolve();
                }
              })
              .catch((err) => {
                that.$message.error("添加失败");
              });
          }
        });
      }

      const result = arr.reduce((accumulatorPromise, next) => {
        return accumulatorPromise.then(() => {
          // 上一个接口执行完毕再执行下一个
          return callPromise(next);
        });
      }, Promise.resolve());

      // 1.批量增加
      result.then((e) => {
        this.$nextTick(() => {
          console.log("All Promises Resolved");
          setTimeout(() => {
            that.dialogVisible = false;
            let sortedIds = [...this.portrait_Id].sort((a, b) => a - b);
            let portrait_update = {
              type: "add",
              id: sortedIds,
            };
            this.$emit("updatePortraitInfoAPi", portrait_update);
          });
        });
      });
    },
    //事件属性
    getListEventPrototype(type) {
      let params = {
        projectName: this.projectName,
        type: type,
      };
      getListNoGroupEventApi(params).then((res) => {
        if (res.code == 200) {
          if (type == "用户") {
            this.pointTypeList.userProtoList = res.data;
          } else {
            this.pointTypeList.eventProtoList = res.data;
          }
          // 设置treeSelect 渲染数据源
          let setDataList = {
            commonPropertySum: this.pointTypeList.eventProtoList || [],
            userGroupList: this.propertyList.userGroupList,
            userProperties: this.propertyList.userProperties,
            userTagList: this.propertyList.userTagList,
          };
          this.$store.dispatch("tracking/setPropertyList", setDataList);
          localStorage.setItem("propertyList", JSON.stringify(setDataList));
        }
      });
    },
    // 通用属性
    getCommonPropertyList() {
      getCommonPropertyListApi({
        projectName: this.projectName,
      }).then((res) => {
        if (res.code == 200) {
          this.propertyList.commonPropertySum = [
            ...res.data.commonProperties,
            ...res.data.commonPresetProperties,
          ];
          this.propertyList.userProperties = res.data.userProperties;
        }
      });
    },
    // 指标联级事件
    getPrototype() {
      getGroupedPropertiesApi({
        projectName: this.projectName,
      }).then((res) => {
        if (res.code == 200) {
          if (res.data) {
            // res.data.map((item, index) => {
            //   item.displayName = item.groupName;
            //   item.name = item.groupName;
            //   item.events.map((sub, sub_index) => {
            //     if (sub_index == 0 && index == 0) {
            //       this.eventType = sub.name;
            //     }
            //   });
            // });
            // this.pointProtoList = res.data;
            const mergedData = mergeCommonPropertiesToEvents(res.data);
            this.pointProtoList = mergedData && mergedData.events;
          }
        }
      });
    },
    // end
    filterTabBtn(tabChecked) {
      if (tabChecked == 1) {
        return "添加属性标签";
      } else if (tabChecked == 2) {
        return "添加行为偏好";
      }
    },
    handleCancle() {
      this.dialogVisible = false;
      this.portraitEditId = "";
    },

    createTagType(val) {
      this.tabChecked = val;
    },
  },
};
</script>
<style>
.el-dialog {
  border-radius: 6px;
  z-index: 1111 !important;
  position: relative;
}
</style>

<style lang="scss" scoped>
// 设置卡片单独hover样式
.public-hoverItem {
  box-shadow: 0 0 0 0;
}
.public-hoverItem:hover {
  // border: 1px solid #d8e2ef !important;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.2);
}
::v-deep {
  .prototype_dialog .el-dialog__body {
    min-height: 500px;
    padding-top: 20px;
  }
  .el-dialog {
    border-radius: 6px;
    z-index: 1111 !important;
    position: relative;
  }
  .el-dialog__headerbtn {
    top: 15px;
  }
  .el-dialog__header {
    padding: 0 !important;
    border-radius: 6px;
    height: 60px;
    line-height: 60px;
    background: #fbfcfe;
  }
  .el-dialog__title {
    margin-left: 16px;
    font-size: 15px;
    line-height: 30px;
    color: #4d4d4d;
    font-weight: 600px;
  }
  .el-dialog__body {
    padding: 20px;
    background-color: #eef4fd;
    border-radius: 6px;
  }
  .el-dialog__headerbtn .el-dialog__close {
    margin-top: 10px;
    font-size: 18px;
  }
  .el-input--medium .el-input__inner {
    height: 30px;
    line-height: 30px;
  }
}
.tagsItem {
  background: #fbfcfe;
  border: 1px solid #d8e2ef;
  width: calc(50% - 10px); //2 * ?
  min-height: 100px;
  border-radius: 6px;
  padding: 20px;
  cursor: pointer;
  .title {
    display: flex;
    justify-content: space-between;
  }
  .content {
    margin-top: 20px;
    font-size: 15px;
    font-weight: 500;
    line-height: 20px;
    color: #4d4d4d;
  }
}
.rules_block {
  display: flex;
  // align-items: center;
  margin-top: 20px;
  p {
    width: 80px;
  }
}
</style>
